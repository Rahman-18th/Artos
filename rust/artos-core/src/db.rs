use chrono::{Datelike, Days, NaiveDate};
use rusqlite::{params, Connection, OptionalExtension};

use crate::auth::{hash_password, verify_password};
use crate::models::{
    AuthSession, Budget, GoalDeposit, RecurringTransaction, SavingGoal, Transaction, UserProfile,
    Wallet, WalletOverview,
};
use crate::utils::{
    normalize_category, normalize_date, normalize_wallet_type, now_iso_utc, parse_date,
    validate_transaction, DEFAULT_BUDGET_AMOUNT, DEFAULT_WALLET_NAME, DEFAULT_WALLET_TYPE,
    TYPE_PEMASUKAN, TYPE_PENGELUARAN, TYPE_TRANSFER,
};

pub const CURRENT_DB_VERSION: i32 = 8;

pub struct ArtosDb {
    conn: Connection,
}

impl ArtosDb {
    pub fn open(path: &str) -> Result<Self, String> {
        let conn = Connection::open(path)
            .map_err(|e| format!("Gagal membuka database '{}': {}", path, e))?;
        let mut db = Self { conn };
        db.migrate()?;
        Ok(db)
    }

    pub fn open_in_memory() -> Result<Self, String> {
        let conn = Connection::open_in_memory()
            .map_err(|e| format!("Gagal membuka in-memory database: {}", e))?;
        let mut db = Self { conn };
        db.migrate()?;
        Ok(db)
    }

    /// Safe incremental schema migration up to v4 without ever dropping user data.
    pub fn migrate(&mut self) -> Result<(), String> {
        let version: i32 = self
            .conn
            .pragma_query_value(None, "user_version", |row| row.get(0))
            .map_err(|e| format!("Gagal membaca versi database: {}", e))?;

        if version >= CURRENT_DB_VERSION {
            return Ok(());
        }

        if version < 3 {
            self.migrate_to_v3()?;
        }

        if version < 4 {
            self.migrate_to_v4()?;
        }

        if version < 5 {
            self.migrate_to_v5()?;
        }

        if version < 6 {
            self.migrate_to_v6()?;
        }

        if version < 7 {
            self.migrate_to_v7()?;
        }

        if version < 8 {
            self.migrate_to_v8()?;
        }

        Ok(())
    }

    fn migrate_to_v3(&mut self) -> Result<(), String> {
        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi migrasi v3: {}", e))?;

        let has_transactions: bool = tx
            .query_row(
                "SELECT EXISTS(SELECT 1 FROM sqlite_master WHERE type='table' AND name='transactions')",
                [],
                |row| row.get(0),
            )
            .map_err(|e| format!("Gagal mengecek tabel transactions: {}", e))?;

        if !has_transactions {
            tx.execute(
                "CREATE TABLE transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    type TEXT NOT NULL,
                    amount INTEGER NOT NULL,
                    category TEXT NOT NULL DEFAULT '',
                    note TEXT NOT NULL DEFAULT '',
                    date TEXT NOT NULL DEFAULT ''
                )",
                [],
            )
            .map_err(|e| format!("Gagal membuat tabel transactions: {}", e))?;
        } else {
            let mut existing_rows: Vec<(i64, String, i64, String, String, String)> = Vec::new();
            {
                let mut stmt = tx
                    .prepare("SELECT id, type, amount, category, note, date FROM transactions ORDER BY id ASC")
                    .map_err(|e| format!("Gagal membaca transaksi lama saat migrasi: {}", e))?;

                let rows = stmt
                    .query_map([], |row| {
                        let id: i64 = row.get(0)?;
                        let tx_type: String = row.get::<_, Option<String>>(1)?.unwrap_or_default();
                        let amount_raw: f64 = row.get::<_, Option<f64>>(2)?.unwrap_or(0.0);
                        let category: String = row.get::<_, Option<String>>(3)?.unwrap_or_default();
                        let note: String = row.get::<_, Option<String>>(4)?.unwrap_or_default();
                        let date: String = row.get::<_, Option<String>>(5)?.unwrap_or_default();
                        Ok((id, tx_type, amount_raw.round() as i64, category, note, date))
                    })
                    .map_err(|e| format!("Gagal memproses transaksi lama: {}", e))?;

                for r in rows {
                    let (id, tx_type, amount, category, note, date) =
                        r.map_err(|e| format!("Gagal membaca baris transaksi lama: {}", e))?;
                    let normalized_date = normalize_date(&date).unwrap_or(date);
                    let normalized_cat = normalize_category(&category, &tx_type);
                    existing_rows.push((id, tx_type, amount, normalized_cat, note, normalized_date));
                }
            }

            tx.execute(
                "CREATE TABLE transactions_v3 (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    type TEXT NOT NULL,
                    amount INTEGER NOT NULL,
                    category TEXT NOT NULL DEFAULT '',
                    note TEXT NOT NULL DEFAULT '',
                    date TEXT NOT NULL DEFAULT ''
                )",
                [],
            )
            .map_err(|e| format!("Gagal membuat tabel transactions_v3: {}", e))?;

            for (id, tx_type, amount, category, note, date) in existing_rows {
                tx.execute(
                    "INSERT INTO transactions_v3 (id, type, amount, category, note, date)
                     VALUES (?1, ?2, ?3, ?4, ?5, ?6)",
                    params![id, tx_type, amount, category, note, date],
                )
                .map_err(|e| format!("Gagal menyalin data transaksi id {}: {}", id, e))?;
            }

            tx.execute("DROP TABLE transactions", [])
                .map_err(|e| format!("Gagal mengganti tabel transactions lama: {}", e))?;
            tx.execute("ALTER TABLE transactions_v3 RENAME TO transactions", [])
                .map_err(|e| format!("Gagal rename transactions_v3: {}", e))?;
        }

        tx.execute(
            "CREATE TABLE IF NOT EXISTS budgets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month INTEGER NOT NULL,
                year INTEGER NOT NULL,
                amount INTEGER NOT NULL,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL,
                UNIQUE(month, year)
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel budgets: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel users: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS sessions (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                user_id INTEGER,
                is_logged_in INTEGER NOT NULL DEFAULT 0,
                updated_at TEXT NOT NULL,
                FOREIGN KEY(user_id) REFERENCES users(id)
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel sessions: {}", e))?;

        tx.pragma_update(None, "user_version", 3)
            .map_err(|e| format!("Gagal memperbarui user_version ke 3: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit migrasi v3: {}", e))?;

        Ok(())
    }

    fn migrate_to_v4(&mut self) -> Result<(), String> {
        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi migrasi v4: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS wallets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                wallet_type TEXT NOT NULL DEFAULT 'Cash',
                initial_balance INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel wallets: {}", e))?;

        let wallet_count: i64 = tx
            .query_row("SELECT COUNT(*) FROM wallets", [], |row| row.get(0))
            .map_err(|e| format!("Gagal mengecek jumlah wallet: {}", e))?;

        let default_wallet_id: i64 = if wallet_count == 0 {
            let now = now_iso_utc();
            tx.execute(
                "INSERT INTO wallets (name, wallet_type, initial_balance, created_at, updated_at)
                 VALUES (?1, ?2, 0, ?3, ?4)",
                params![DEFAULT_WALLET_NAME, DEFAULT_WALLET_TYPE, now, now],
            )
            .map_err(|e| format!("Gagal membuat wallet default: {}", e))?;
            tx.last_insert_rowid()
        } else {
            tx.query_row("SELECT id FROM wallets ORDER BY id ASC LIMIT 1", [], |row| {
                row.get(0)
            })
            .map_err(|e| format!("Gagal membaca default wallet id: {}", e))?
        };

        // Check existing columns in `transactions`
        let mut has_wallet_id = false;
        let mut has_dest_wallet_id = false;
        {
            let mut stmt = tx
                .prepare("PRAGMA table_info(transactions)")
                .map_err(|e| format!("Gagal membaca schema transactions: {}", e))?;
            let cols = stmt
                .query_map([], |row| row.get::<_, String>(1))
                .map_err(|e| format!("Gagal iterasi kolom transactions: {}", e))?;
            for c in cols {
                let name = c.map_err(|e| format!("Gagal membaca nama kolom: {}", e))?;
                if name == "wallet_id" {
                    has_wallet_id = true;
                } else if name == "destination_wallet_id" {
                    has_dest_wallet_id = true;
                }
            }
        }

        if !has_wallet_id {
            let sql = format!(
                "ALTER TABLE transactions ADD COLUMN wallet_id INTEGER NOT NULL DEFAULT {}",
                default_wallet_id
            );
            tx.execute(&sql, [])
                .map_err(|e| format!("Gagal menambah kolom wallet_id: {}", e))?;
        }

        if !has_dest_wallet_id {
            tx.execute(
                "ALTER TABLE transactions ADD COLUMN destination_wallet_id INTEGER",
                [],
            )
            .map_err(|e| format!("Gagal menambah kolom destination_wallet_id: {}", e))?;
        }

        tx.pragma_update(None, "user_version", 4)
            .map_err(|e| format!("Gagal memperbarui user_version ke 4: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit migrasi v4: {}", e))?;

        Ok(())
    }

    fn migrate_to_v5(&mut self) -> Result<(), String> {
        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi migrasi v5: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS category_budgets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month INTEGER NOT NULL,
                year INTEGER NOT NULL,
                category TEXT NOT NULL,
                amount INTEGER NOT NULL,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL,
                UNIQUE(month, year, category)
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel category_budgets: {}", e))?;

        tx.pragma_update(None, "user_version", 5)
            .map_err(|e| format!("Gagal memperbarui user_version ke 5: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit migrasi v5: {}", e))?;

        Ok(())
    }

    fn migrate_to_v6(&mut self) -> Result<(), String> {
        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi migrasi v6: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS saving_goals (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                target_amount INTEGER NOT NULL,
                current_amount INTEGER NOT NULL DEFAULT 0,
                target_date TEXT NOT NULL DEFAULT '',
                is_completed INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel saving_goals: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS goal_deposits (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                goal_id INTEGER NOT NULL,
                amount INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                date TEXT NOT NULL,
                created_at TEXT NOT NULL,
                FOREIGN KEY(goal_id) REFERENCES saving_goals(id) ON DELETE CASCADE
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel goal_deposits: {}", e))?;

        tx.pragma_update(None, "user_version", 6)
            .map_err(|e| format!("Gagal memperbarui user_version ke 6: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit migrasi v6: {}", e))?;

        Ok(())
    }

    fn migrate_to_v7(&mut self) -> Result<(), String> {
        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi migrasi v7: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS recurring_transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                type TEXT NOT NULL,
                amount INTEGER NOT NULL,
                category TEXT NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                wallet_id INTEGER NOT NULL DEFAULT 1,
                frequency TEXT NOT NULL,
                next_due_date TEXT NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel recurring_transactions: {}", e))?;

        tx.pragma_update(None, "user_version", 7)
            .map_err(|e| format!("Gagal memperbarui user_version ke 7: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit migrasi v7: {}", e))?;

        Ok(())
    }

    fn migrate_to_v8(&mut self) -> Result<(), String> {
        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi migrasi v8: {}", e))?;

        tx.execute(
            "CREATE TABLE IF NOT EXISTS user_profiles (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                full_name TEXT NOT NULL DEFAULT '',
                email TEXT NOT NULL DEFAULT '',
                phone TEXT NOT NULL DEFAULT '',
                occupation TEXT NOT NULL DEFAULT '',
                bio TEXT NOT NULL DEFAULT '',
                avatar_path TEXT NOT NULL DEFAULT '',
                updated_at TEXT NOT NULL
            )",
            [],
        )
        .map_err(|e| format!("Gagal membuat tabel user_profiles: {}", e))?;

        tx.pragma_update(None, "user_version", CURRENT_DB_VERSION)
            .map_err(|e| format!("Gagal memperbarui user_version ke 8: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit migrasi v8: {}", e))?;

        Ok(())
    }

    pub fn get_db_version(&self) -> Result<i32, String> {
        self.conn
            .pragma_query_value(None, "user_version", |row| row.get(0))
            .map_err(|e| format!("Gagal membaca user_version: {}", e))
    }

    // ==================== WALLETS ====================

    pub fn get_default_wallet_id(&self) -> Result<i64, String> {
        let existing: Option<i64> = self
            .conn
            .query_row("SELECT id FROM wallets ORDER BY id ASC LIMIT 1", [], |row| {
                row.get(0)
            })
            .optional()
            .map_err(|e| format!("Gagal membaca wallet default: {}", e))?;

        if let Some(id) = existing {
            return Ok(id);
        }

        let now = now_iso_utc();
        self.conn
            .execute(
                "INSERT INTO wallets (name, wallet_type, initial_balance, created_at, updated_at)
                 VALUES (?1, ?2, 0, ?3, ?4)",
                params![DEFAULT_WALLET_NAME, DEFAULT_WALLET_TYPE, now, now],
            )
            .map_err(|e| format!("Gagal membuat wallet default: {}", e))?;
        Ok(self.conn.last_insert_rowid())
    }

    fn resolve_wallet_id(&self, requested_wallet_id: i64) -> Result<i64, String> {
        if requested_wallet_id <= 0 {
            return self.get_default_wallet_id();
        }
        let exists: bool = self
            .conn
            .query_row(
                "SELECT EXISTS(SELECT 1 FROM wallets WHERE id = ?1)",
                params![requested_wallet_id],
                |row| row.get(0),
            )
            .map_err(|e| format!("Gagal memverifikasi wallet: {}", e))?;
        if !exists {
            return Err("Wallet tidak ditemukan".to_string());
        }
        Ok(requested_wallet_id)
    }

    pub fn create_wallet(
        &self,
        name: &str,
        wallet_type: &str,
        initial_balance: i64,
    ) -> Result<Wallet, String> {
        let clean_name = name.trim();
        if clean_name.is_empty() {
            return Err("Nama wallet wajib diisi".to_string());
        }
        let norm_type = normalize_wallet_type(wallet_type);
        let now = now_iso_utc();

        self.conn
            .execute(
                "INSERT INTO wallets (name, wallet_type, initial_balance, created_at, updated_at)
                 VALUES (?1, ?2, ?3, ?4, ?5)",
                params![clean_name, norm_type, initial_balance, now, now],
            )
            .map_err(|e| format!("Gagal membuat wallet (pastikan nama belum dipakai): {}", e))?;

        let id = self.conn.last_insert_rowid();
        self.get_wallet_by_id(id)?
            .ok_or_else(|| "Gagal membaca wallet setelah dibuat".to_string())
    }

    pub fn update_wallet(
        &self,
        id: i64,
        name: &str,
        wallet_type: &str,
        initial_balance: i64,
    ) -> Result<Wallet, String> {
        if id <= 0 {
            return Err("ID wallet tidak valid".to_string());
        }
        let clean_name = name.trim();
        if clean_name.is_empty() {
            return Err("Nama wallet wajib diisi".to_string());
        }
        let norm_type = normalize_wallet_type(wallet_type);
        let now = now_iso_utc();

        let affected = self
            .conn
            .execute(
                "UPDATE wallets
                 SET name = ?1, wallet_type = ?2, initial_balance = ?3, updated_at = ?4
                 WHERE id = ?5",
                params![clean_name, norm_type, initial_balance, now, id],
            )
            .map_err(|e| format!("Gagal memperbarui wallet: {}", e))?;

        if affected == 0 {
            return Err("Wallet tidak ditemukan".to_string());
        }

        self.get_wallet_by_id(id)?
            .ok_or_else(|| "Gagal membaca wallet setelah diperbarui".to_string())
    }

    pub fn delete_wallet(&self, id: i64) -> Result<bool, String> {
        if id <= 0 {
            return Err("ID wallet tidak valid".to_string());
        }

        let total_wallets: i64 = self
            .conn
            .query_row("SELECT COUNT(*) FROM wallets", [], |row| row.get(0))
            .map_err(|e| format!("Gagal mengecek jumlah wallet: {}", e))?;
        if total_wallets <= 1 {
            return Err("Minimal harus ada 1 wallet aktif".to_string());
        }

        let tx_count: i64 = self
            .conn
            .query_row(
                "SELECT COUNT(*) FROM transactions WHERE wallet_id = ?1 OR destination_wallet_id = ?1",
                params![id],
                |row| row.get(0),
            )
            .map_err(|e| format!("Gagal mengecek transaksi wallet: {}", e))?;
        if tx_count > 0 {
            return Err("Wallet masih memiliki riwayat transaksi dan tidak bisa dihapus".to_string());
        }

        let affected = self
            .conn
            .execute("DELETE FROM wallets WHERE id = ?1", params![id])
            .map_err(|e| format!("Gagal menghapus wallet: {}", e))?;
        Ok(affected > 0)
    }

    pub fn get_wallet_by_id(&self, id: i64) -> Result<Option<Wallet>, String> {
        let overview = self.get_wallet_overview()?;
        Ok(overview.wallets.into_iter().find(|w| w.id == id))
    }

    pub fn get_wallet_overview(&self) -> Result<WalletOverview, String> {
        let mut stmt = self
            .conn
            .prepare(
                "SELECT id, name, wallet_type, initial_balance, created_at, updated_at
                 FROM wallets
                 ORDER BY id ASC",
            )
            .map_err(|e| format!("Gagal menyiapkan query wallets: {}", e))?;

        let raw_wallets: Vec<(i64, String, String, i64, String, String)> = stmt
            .query_map([], |row| {
                Ok((
                    row.get(0)?,
                    row.get(1)?,
                    row.get(2)?,
                    row.get(3)?,
                    row.get(4)?,
                    row.get(5)?,
                ))
            })
            .map_err(|e| format!("Gagal membaca daftar wallets: {}", e))?
            .collect::<Result<Vec<_>, _>>()
            .map_err(|e| format!("Gagal parsing wallet: {}", e))?;

        let all_tx = self.get_all_transactions()?;
        let mut wallets = Vec::with_capacity(raw_wallets.len());
        let mut total_assets: i64 = 0;

        for (id, name, wallet_type, initial_balance, created_at, updated_at) in raw_wallets {
            let mut balance = initial_balance;
            for tx in &all_tx {
                if tx.tx_type.eq_ignore_ascii_case(TYPE_PEMASUKAN) && tx.wallet_id == id {
                    balance += tx.amount;
                } else if tx.tx_type.eq_ignore_ascii_case(TYPE_PENGELUARAN) && tx.wallet_id == id {
                    balance -= tx.amount;
                } else if tx.tx_type.eq_ignore_ascii_case(TYPE_TRANSFER) {
                    if tx.wallet_id == id {
                        balance -= tx.amount;
                    }
                    if tx.destination_wallet_id == Some(id) {
                        balance += tx.amount;
                    }
                }
            }
            total_assets += balance;
            wallets.push(Wallet {
                id,
                name,
                wallet_type,
                initial_balance,
                current_balance: balance,
                created_at,
                updated_at,
            });
        }

        Ok(WalletOverview {
            total_assets,
            wallets,
        })
    }

    /// Atomic transfer between two distinct wallets inside a single SQLite transaction.
    pub fn transfer_between_wallets(
        &mut self,
        source_wallet_id: i64,
        destination_wallet_id: i64,
        amount: i64,
        note: &str,
        date: &str,
    ) -> Result<i64, String> {
        if source_wallet_id <= 0 || destination_wallet_id <= 0 {
            return Err("Pilih wallet asal dan wallet tujuan".to_string());
        }
        if source_wallet_id == destination_wallet_id {
            return Err("Wallet asal dan tujuan tidak boleh sama".to_string());
        }
        if amount <= 0 {
            return Err("Nominal transfer harus lebih dari 0".to_string());
        }
        let norm_date = normalize_date(date)?;

        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi transfer: {}", e))?;

        let src_name: Option<String> = tx
            .query_row(
                "SELECT name FROM wallets WHERE id = ?1",
                params![source_wallet_id],
                |r| r.get(0),
            )
            .optional()
            .map_err(|e| format!("Gagal memverifikasi wallet asal: {}", e))?;
        let src_name = src_name.ok_or_else(|| "Wallet asal tidak ditemukan".to_string())?;

        let dst_name: Option<String> = tx
            .query_row(
                "SELECT name FROM wallets WHERE id = ?1",
                params![destination_wallet_id],
                |r| r.get(0),
            )
            .optional()
            .map_err(|e| format!("Gagal memverifikasi wallet tujuan: {}", e))?;
        let dst_name = dst_name.ok_or_else(|| "Wallet tujuan tidak ditemukan".to_string())?;

        let final_note = if note.trim().is_empty() {
            format!("Transfer {} → {}", src_name, dst_name)
        } else {
            note.trim().to_string()
        };

        tx.execute(
            "INSERT INTO transactions (type, amount, category, note, date, wallet_id, destination_wallet_id)
             VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7)",
            params![
                TYPE_TRANSFER,
                amount,
                TYPE_TRANSFER,
                final_note,
                norm_date,
                source_wallet_id,
                destination_wallet_id
            ],
        )
        .map_err(|e| format!("Gagal menyimpan transaksi transfer: {}", e))?;

        let id = tx.last_insert_rowid();
        tx.commit()
            .map_err(|e| format!("Gagal commit transaksi transfer: {}", e))?;
        Ok(id)
    }

    // ==================== TRANSACTIONS ====================

    pub fn insert_transaction(
        &self,
        tx_type: &str,
        amount: i64,
        category: &str,
        note: &str,
        date: &str,
        wallet_id: i64,
    ) -> Result<i64, String> {
        let (norm_type, norm_amount, norm_category, norm_date) =
            validate_transaction(tx_type, amount, category, date)?;
        let resolved_wallet_id = self.resolve_wallet_id(wallet_id)?;
        let clean_note = note.trim();

        self.conn
            .execute(
                "INSERT INTO transactions (type, amount, category, note, date, wallet_id, destination_wallet_id)
                 VALUES (?1, ?2, ?3, ?4, ?5, ?6, NULL)",
                params![
                    norm_type,
                    norm_amount,
                    norm_category,
                    clean_note,
                    norm_date,
                    resolved_wallet_id
                ],
            )
            .map_err(|e| format!("Gagal menyimpan transaksi: {}", e))?;

        Ok(self.conn.last_insert_rowid())
    }

    pub fn update_transaction(
        &self,
        id: i64,
        tx_type: &str,
        amount: i64,
        category: &str,
        note: &str,
        date: &str,
        wallet_id: i64,
    ) -> Result<bool, String> {
        if id <= 0 {
            return Err("ID transaksi tidak valid".to_string());
        }
        let (norm_type, norm_amount, norm_category, norm_date) =
            validate_transaction(tx_type, amount, category, date)?;
        let resolved_wallet_id = self.resolve_wallet_id(wallet_id)?;
        let clean_note = note.trim();

        let affected = self
            .conn
            .execute(
                "UPDATE transactions
                 SET type = ?1, amount = ?2, category = ?3, note = ?4, date = ?5, wallet_id = ?6
                 WHERE id = ?7",
                params![
                    norm_type,
                    norm_amount,
                    norm_category,
                    clean_note,
                    norm_date,
                    resolved_wallet_id,
                    id
                ],
            )
            .map_err(|e| format!("Gagal memperbarui transaksi: {}", e))?;

        Ok(affected > 0)
    }

    pub fn delete_transaction(&self, id: i64) -> Result<bool, String> {
        if id <= 0 {
            return Err("ID transaksi tidak valid".to_string());
        }
        let affected = self
            .conn
            .execute("DELETE FROM transactions WHERE id = ?1", params![id])
            .map_err(|e| format!("Gagal menghapus transaksi: {}", e))?;
        Ok(affected > 0)
    }

    pub fn get_transaction_by_id(&self, id: i64) -> Result<Option<Transaction>, String> {
        self.conn
            .query_row(
                "SELECT id, type, amount, category, note, date, wallet_id, destination_wallet_id
                 FROM transactions WHERE id = ?1",
                params![id],
                |row| {
                    Ok(Transaction {
                        id: row.get(0)?,
                        tx_type: row.get(1)?,
                        amount: row.get(2)?,
                        category: row.get(3)?,
                        note: row.get(4)?,
                        date: row.get(5)?,
                        wallet_id: row.get(6)?,
                        destination_wallet_id: row.get(7)?,
                    })
                },
            )
            .optional()
            .map_err(|e| format!("Gagal membaca transaksi: {}", e))
    }

    pub fn get_all_transactions(&self) -> Result<Vec<Transaction>, String> {
        let mut stmt = self
            .conn
            .prepare(
                "SELECT id, type, amount, category, note, date, wallet_id, destination_wallet_id
                 FROM transactions
                 ORDER BY date DESC, id DESC",
            )
            .map_err(|e| format!("Gagal menyiapkan query transaksi: {}", e))?;

        let rows = stmt
            .query_map([], |row| {
                Ok(Transaction {
                    id: row.get(0)?,
                    tx_type: row.get(1)?,
                    amount: row.get(2)?,
                    category: row.get(3)?,
                    note: row.get(4)?,
                    date: row.get(5)?,
                    wallet_id: row.get(6)?,
                    destination_wallet_id: row.get(7)?,
                })
            })
            .map_err(|e| format!("Gagal membaca daftar transaksi: {}", e))?;

        let mut list = Vec::new();
        for r in rows {
            list.push(r.map_err(|e| format!("Gagal parsing transaksi: {}", e))?);
        }
        Ok(list)
    }

    pub fn reset_transactions(&self) -> Result<(), String> {
        self.conn
            .execute("DELETE FROM transactions", [])
            .map_err(|e| format!("Gagal mereset transaksi: {}", e))?;
        Ok(())
    }

    // ==================== BUDGETS ====================

    pub fn set_budget(&self, month: i32, year: i32, amount: i64) -> Result<Budget, String> {
        if !(1..=12).contains(&month) {
            return Err("Bulan budget harus antara 1 dan 12".to_string());
        }
        if year < 1970 || year > 9999 {
            return Err("Tahun budget tidak valid".to_string());
        }
        if amount <= 0 {
            return Err("Nominal budget harus lebih dari 0".to_string());
        }

        let now = now_iso_utc();
        self.conn
            .execute(
                "INSERT INTO budgets (month, year, amount, created_at, updated_at)
                 VALUES (?1, ?2, ?3, ?4, ?5)
                 ON CONFLICT(month, year) DO UPDATE SET
                   amount = excluded.amount,
                   updated_at = excluded.updated_at",
                params![month, year, amount, now, now],
            )
            .map_err(|e| format!("Gagal menyimpan budget: {}", e))?;

        self.get_budget_record(month, year)?
            .ok_or_else(|| "Gagal membaca budget setelah disimpan".to_string())
    }

    pub fn get_budget_record(&self, month: i32, year: i32) -> Result<Option<Budget>, String> {
        self.conn
            .query_row(
                "SELECT id, month, year, amount, created_at, updated_at
                 FROM budgets
                 WHERE month = ?1 AND year = ?2",
                params![month, year],
                |row| {
                    Ok(Budget {
                        id: row.get(0)?,
                        month: row.get(1)?,
                        year: row.get(2)?,
                        amount: row.get(3)?,
                        created_at: row.get(4)?,
                        updated_at: row.get(5)?,
                    })
                },
            )
            .optional()
            .map_err(|e| format!("Gagal membaca budget: {}", e))
    }

    pub fn get_effective_budget_amount(&self, month: i32, year: i32) -> Result<i64, String> {
        if let Some(exact) = self.get_budget_record(month, year)? {
            return Ok(exact.amount);
        }

        let latest: Option<i64> = self
            .conn
            .query_row(
                "SELECT amount FROM budgets ORDER BY year DESC, month DESC LIMIT 1",
                [],
                |row| row.get(0),
            )
            .optional()
            .map_err(|e| format!("Gagal membaca budget terbaru: {}", e))?;

        Ok(latest.unwrap_or(DEFAULT_BUDGET_AMOUNT))
    }

    pub fn get_budget_history(&self) -> Result<Vec<Budget>, String> {
        let mut stmt = self
            .conn
            .prepare(
                "SELECT id, month, year, amount, created_at, updated_at
                 FROM budgets
                 ORDER BY year DESC, month DESC",
            )
            .map_err(|e| format!("Gagal menyiapkan query riwayat budget: {}", e))?;

        let rows = stmt
            .query_map([], |row| {
                Ok(Budget {
                    id: row.get(0)?,
                    month: row.get(1)?,
                    year: row.get(2)?,
                    amount: row.get(3)?,
                    created_at: row.get(4)?,
                    updated_at: row.get(5)?,
                })
            })
            .map_err(|e| format!("Gagal membaca riwayat budget: {}", e))?;

        let mut list = Vec::new();
        for r in rows {
            list.push(r.map_err(|e| format!("Gagal parsing budget: {}", e))?);
        }
        Ok(list)
    }

    pub fn migrate_legacy_budget(&self, month: i32, year: i32, legacy_amount: i64) -> Result<bool, String> {
        if legacy_amount <= 0 {
            return Ok(false);
        }
        let count: i64 = self
            .conn
            .query_row("SELECT COUNT(*) FROM budgets", [], |row| row.get(0))
            .map_err(|e| format!("Gagal mengecek tabel budgets: {}", e))?;
        if count > 0 {
            return Ok(false);
        }
        self.set_budget(month, year, legacy_amount)?;
        Ok(true)
    }

    // ==================== CATEGORY BUDGETS ====================

    pub fn set_category_budget(
        &self,
        month: i32,
        year: i32,
        category: &str,
        amount: i64,
    ) -> Result<i64, String> {
        if !(1..=12).contains(&month) {
            return Err("Bulan budget harus antara 1 dan 12".to_string());
        }
        if year < 1970 || year > 9999 {
            return Err("Tahun budget tidak valid".to_string());
        }
        if amount <= 0 {
            return Err("Nominal budget kategori harus lebih dari 0".to_string());
        }
        let norm_cat = normalize_category(category, TYPE_PENGELUARAN);
        let now = now_iso_utc();

        self.conn
            .execute(
                "INSERT INTO category_budgets (month, year, category, amount, created_at, updated_at)
                 VALUES (?1, ?2, ?3, ?4, ?5, ?6)
                 ON CONFLICT(month, year, category) DO UPDATE SET
                   amount = excluded.amount,
                   updated_at = excluded.updated_at",
                params![month, year, norm_cat, amount, now, now],
            )
            .map_err(|e| format!("Gagal menyimpan budget kategori: {}", e))?;

        let id: i64 = self
            .conn
            .query_row(
                "SELECT id FROM category_budgets WHERE month = ?1 AND year = ?2 AND category = ?3",
                params![month, year, norm_cat],
                |row| row.get(0),
            )
            .map_err(|e| format!("Gagal membaca id budget kategori: {}", e))?;
        Ok(id)
    }

    pub fn delete_category_budget(&self, id: i64) -> Result<bool, String> {
        if id <= 0 {
            return Err("ID budget kategori tidak valid".to_string());
        }
        let affected = self
            .conn
            .execute("DELETE FROM category_budgets WHERE id = ?1", params![id])
            .map_err(|e| format!("Gagal menghapus budget kategori: {}", e))?;
        Ok(affected > 0)
    }

    pub fn get_raw_category_budgets(&self, month: i32, year: i32) -> Result<Vec<(i64, String, i64)>, String> {
        let mut stmt = self
            .conn
            .prepare(
                "SELECT id, category, amount
                 FROM category_budgets
                 WHERE month = ?1 AND year = ?2
                 ORDER BY category ASC",
            )
            .map_err(|e| format!("Gagal menyiapkan query category_budgets: {}", e))?;

        let rows = stmt
            .query_map(params![month, year], |row| {
                Ok((row.get(0)?, row.get(1)?, row.get(2)?))
            })
            .map_err(|e| format!("Gagal membaca category_budgets: {}", e))?;

        let mut list = Vec::new();
        for r in rows {
            list.push(r.map_err(|e| format!("Gagal parsing category_budget: {}", e))?);
        }
        Ok(list)
    }

    // ==================== SAVING GOALS ====================

    pub fn create_saving_goal(
        &self,
        name: &str,
        target_amount: i64,
        target_date: &str,
    ) -> Result<SavingGoal, String> {
        let clean_name = name.trim();
        if clean_name.is_empty() {
            return Err("Nama target tabungan wajib diisi".to_string());
        }
        if target_amount <= 0 {
            return Err("Target nominal harus lebih dari 0".to_string());
        }
        let norm_date = if target_date.trim().is_empty() {
            String::new()
        } else {
            normalize_date(target_date)?
        };
        let now = now_iso_utc();

        self.conn
            .execute(
                "INSERT INTO saving_goals (name, target_amount, current_amount, target_date, is_completed, created_at, updated_at)
                 VALUES (?1, ?2, 0, ?3, 0, ?4, ?5)",
                params![clean_name, target_amount, norm_date, now, now],
            )
            .map_err(|e| format!("Gagal membuat target tabungan: {}", e))?;

        let id = self.conn.last_insert_rowid();
        self.get_saving_goals()?
            .into_iter()
            .find(|g| g.id == id)
            .ok_or_else(|| "Gagal membaca target tabungan setelah dibuat".to_string())
    }

    pub fn get_saving_goals(&self) -> Result<Vec<SavingGoal>, String> {
        let mut stmt = self
            .conn
            .prepare(
                "SELECT id, name, target_amount, current_amount, target_date, is_completed, created_at, updated_at
                 FROM saving_goals
                 ORDER BY is_completed ASC, id DESC",
            )
            .map_err(|e| format!("Gagal menyiapkan query saving_goals: {}", e))?;

        let rows = stmt
            .query_map([], |row| {
                let target_amount: i64 = row.get(2)?;
                let current_amount: i64 = row.get(3)?;
                let remaining_amount = (target_amount - current_amount).max(0);
                let progress_percent = if target_amount > 0 {
                    (((current_amount as f64 / target_amount as f64) * 100.0).round() as i32)
                        .clamp(0, 100)
                } else {
                    0
                };
                let is_completed_flag: i32 = row.get(5)?;
                Ok(SavingGoal {
                    id: row.get(0)?,
                    name: row.get(1)?,
                    target_amount,
                    current_amount,
                    remaining_amount,
                    progress_percent,
                    target_date: row.get(4)?,
                    is_completed: is_completed_flag != 0 || current_amount >= target_amount,
                    created_at: row.get(6)?,
                    updated_at: row.get(7)?,
                })
            })
            .map_err(|e| format!("Gagal membaca saving_goals: {}", e))?;

        let mut list = Vec::new();
        for r in rows {
            list.push(r.map_err(|e| format!("Gagal parsing saving_goal: {}", e))?);
        }
        Ok(list)
    }

    pub fn deposit_to_goal(
        &mut self,
        goal_id: i64,
        amount: i64,
        note: &str,
        date: &str,
    ) -> Result<SavingGoal, String> {
        if goal_id <= 0 {
            return Err("ID target tabungan tidak valid".to_string());
        }
        if amount <= 0 {
            return Err("Nominal setoran harus lebih dari 0".to_string());
        }
        let norm_date = normalize_date(date)?;
        let now = now_iso_utc();
        let clean_note = note.trim();

        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi setoran goal: {}", e))?;

        let goal_row: Option<(i64, i64)> = tx
            .query_row(
                "SELECT target_amount, current_amount FROM saving_goals WHERE id = ?1",
                params![goal_id],
                |r| Ok((r.get(0)?, r.get(1)?)),
            )
            .optional()
            .map_err(|e| format!("Gagal membaca target tabungan: {}", e))?;

        let (target_amount, current_amount) =
            goal_row.ok_or_else(|| "Target tabungan tidak ditemukan".to_string())?;

        let new_amount = current_amount + amount;
        let is_completed = if new_amount >= target_amount { 1 } else { 0 };

        tx.execute(
            "INSERT INTO goal_deposits (goal_id, amount, note, date, created_at)
             VALUES (?1, ?2, ?3, ?4, ?5)",
            params![goal_id, amount, clean_note, norm_date, now],
        )
        .map_err(|e| format!("Gagal menyimpan riwayat setoran: {}", e))?;

        tx.execute(
            "UPDATE saving_goals
             SET current_amount = ?1, is_completed = ?2, updated_at = ?3
             WHERE id = ?4",
            params![new_amount, is_completed, now, goal_id],
        )
        .map_err(|e| format!("Gagal memperbarui progress target tabungan: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit setoran target tabungan: {}", e))?;

        self.get_saving_goals()?
            .into_iter()
            .find(|g| g.id == goal_id)
            .ok_or_else(|| "Gagal membaca target tabungan setelah setor".to_string())
    }

    pub fn get_goal_deposits(&self, goal_id: i64) -> Result<Vec<GoalDeposit>, String> {
        let mut stmt = self
            .conn
            .prepare(
                "SELECT id, goal_id, amount, note, date, created_at
                 FROM goal_deposits
                 WHERE goal_id = ?1
                 ORDER BY date DESC, id DESC",
            )
            .map_err(|e| format!("Gagal menyiapkan query goal_deposits: {}", e))?;

        let rows = stmt
            .query_map(params![goal_id], |row| {
                Ok(GoalDeposit {
                    id: row.get(0)?,
                    goal_id: row.get(1)?,
                    amount: row.get(2)?,
                    note: row.get(3)?,
                    date: row.get(4)?,
                    created_at: row.get(5)?,
                })
            })
            .map_err(|e| format!("Gagal membaca goal_deposits: {}", e))?;

        let mut list = Vec::new();
        for r in rows {
            list.push(r.map_err(|e| format!("Gagal parsing goal_deposit: {}", e))?);
        }
        Ok(list)
    }

    pub fn delete_saving_goal(&mut self, goal_id: i64) -> Result<bool, String> {
        if goal_id <= 0 {
            return Err("ID target tabungan tidak valid".to_string());
        }
        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi hapus goal: {}", e))?;

        tx.execute("DELETE FROM goal_deposits WHERE goal_id = ?1", params![goal_id])
            .map_err(|e| format!("Gagal menghapus riwayat setoran: {}", e))?;
        let affected = tx
            .execute("DELETE FROM saving_goals WHERE id = ?1", params![goal_id])
            .map_err(|e| format!("Gagal menghapus target tabungan: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit hapus target tabungan: {}", e))?;
        Ok(affected > 0)
    }

    // ==================== RECURRING TRANSACTIONS ====================

    pub fn create_recurring_transaction(
        &self,
        tx_type: &str,
        amount: i64,
        category: &str,
        note: &str,
        wallet_id: i64,
        frequency: &str,
        next_due_date: &str,
    ) -> Result<RecurringTransaction, String> {
        let (norm_type, norm_amount, norm_category, norm_due) =
            validate_transaction(tx_type, amount, category, next_due_date)?;
        if norm_type.eq_ignore_ascii_case(TYPE_TRANSFER) {
            return Err("Transaksi berulang hanya mendukung Pemasukan atau Pengeluaran".to_string());
        }
        let norm_freq = normalize_frequency(frequency)?;
        let resolved_wallet_id = self.resolve_wallet_id(wallet_id)?;
        let now = now_iso_utc();
        let clean_note = note.trim();

        self.conn
            .execute(
                "INSERT INTO recurring_transactions
                 (type, amount, category, note, wallet_id, frequency, next_due_date, is_active, created_at, updated_at)
                 VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, 1, ?8, ?9)",
                params![
                    norm_type,
                    norm_amount,
                    norm_category,
                    clean_note,
                    resolved_wallet_id,
                    norm_freq,
                    norm_due,
                    now,
                    now
                ],
            )
            .map_err(|e| format!("Gagal membuat transaksi berulang: {}", e))?;

        let id = self.conn.last_insert_rowid();
        self.get_recurring_transactions()?
            .into_iter()
            .find(|r| r.id == id)
            .ok_or_else(|| "Gagal membaca transaksi berulang setelah dibuat".to_string())
    }

    pub fn get_recurring_transactions(&self) -> Result<Vec<RecurringTransaction>, String> {
        let mut stmt = self
            .conn
            .prepare(
                "SELECT id, type, amount, category, note, wallet_id, frequency, next_due_date, is_active, created_at, updated_at
                 FROM recurring_transactions
                 ORDER BY is_active DESC, next_due_date ASC, id DESC",
            )
            .map_err(|e| format!("Gagal menyiapkan query recurring_transactions: {}", e))?;

        let rows = stmt
            .query_map([], |row| {
                let active_flag: i32 = row.get(8)?;
                Ok(RecurringTransaction {
                    id: row.get(0)?,
                    tx_type: row.get(1)?,
                    amount: row.get(2)?,
                    category: row.get(3)?,
                    note: row.get(4)?,
                    wallet_id: row.get(5)?,
                    frequency: row.get(6)?,
                    next_due_date: row.get(7)?,
                    is_active: active_flag != 0,
                    created_at: row.get(9)?,
                    updated_at: row.get(10)?,
                })
            })
            .map_err(|e| format!("Gagal membaca recurring_transactions: {}", e))?;

        let mut list = Vec::new();
        for r in rows {
            list.push(r.map_err(|e| format!("Gagal parsing recurring_transaction: {}", e))?);
        }
        Ok(list)
    }

    pub fn toggle_recurring_transaction(&self, id: i64, is_active: bool) -> Result<bool, String> {
        if id <= 0 {
            return Err("ID transaksi berulang tidak valid".to_string());
        }
        let now = now_iso_utc();
        let flag = if is_active { 1 } else { 0 };
        let affected = self
            .conn
            .execute(
                "UPDATE recurring_transactions SET is_active = ?1, updated_at = ?2 WHERE id = ?3",
                params![flag, now, id],
            )
            .map_err(|e| format!("Gagal mengubah status transaksi berulang: {}", e))?;
        Ok(affected > 0)
    }

    pub fn delete_recurring_transaction(&self, id: i64) -> Result<bool, String> {
        if id <= 0 {
            return Err("ID transaksi berulang tidak valid".to_string());
        }
        let affected = self
            .conn
            .execute("DELETE FROM recurring_transactions WHERE id = ?1", params![id])
            .map_err(|e| format!("Gagal menghapus transaksi berulang: {}", e))?;
        Ok(affected > 0)
    }

    /// Generates all due active recurring transactions up to `today_iso` atomically.
    pub fn process_due_recurring_transactions(&mut self, today_iso: &str) -> Result<i32, String> {
        let today = parse_date(today_iso)
            .ok_or_else(|| format!("Tanggal hari ini tidak valid: '{}'", today_iso))?;
        let now = now_iso_utc();

        let items = self.get_recurring_transactions()?;
        let mut generated_count: i32 = 0;

        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi recurring processor: {}", e))?;

        for item in items {
            if !item.is_active {
                continue;
            }
            let mut due = match parse_date(&item.next_due_date) {
                Some(d) => d,
                None => continue,
            };

            let mut safety_guard = 0;
            while due <= today && safety_guard < 366 {
                let due_str = due.format("%Y-%m-%d").to_string();
                let note = if item.note.is_empty() {
                    format!("{} (Berulang)", item.category)
                } else {
                    item.note.clone()
                };

                tx.execute(
                    "INSERT INTO transactions (type, amount, category, note, date, wallet_id, destination_wallet_id)
                     VALUES (?1, ?2, ?3, ?4, ?5, ?6, NULL)",
                    params![
                        item.tx_type,
                        item.amount,
                        item.category,
                        note,
                        due_str,
                        item.wallet_id
                    ],
                )
                .map_err(|e| format!("Gagal generate transaksi berulang: {}", e))?;

                generated_count += 1;
                due = advance_due_date(due, &item.frequency);
                safety_guard += 1;
            }

            if safety_guard > 0 {
                let next_str = due.format("%Y-%m-%d").to_string();
                tx.execute(
                    "UPDATE recurring_transactions SET next_due_date = ?1, updated_at = ?2 WHERE id = ?3",
                    params![next_str, now, item.id],
                )
                .map_err(|e| format!("Gagal memperbarui tanggal jatuh tempo berikutnya: {}", e))?;
            }
        }

        tx.commit()
            .map_err(|e| format!("Gagal commit proses transaksi berulang: {}", e))?;

        Ok(generated_count)
    }

    // ==================== AUTH & SESSION ====================

    pub fn get_auth_session(&self) -> Result<AuthSession, String> {
        let user_row: Option<(i64, String)> = self
            .conn
            .query_row("SELECT id, username FROM users ORDER BY id ASC LIMIT 1", [], |row| {
                Ok((row.get(0)?, row.get(1)?))
            })
            .optional()
            .map_err(|e| format!("Gagal membaca data user: {}", e))?;

        let (is_registered, default_username) = match user_row {
            Some((_, uname)) => (true, uname),
            None => (false, String::new()),
        };

        let session_row: Option<(Option<i64>, i32)> = self
            .conn
            .query_row("SELECT user_id, is_logged_in FROM sessions WHERE id = 1", [], |row| {
                Ok((row.get(0)?, row.get(1)?))
            })
            .optional()
            .map_err(|e| format!("Gagal membaca session: {}", e))?;

        let (is_logged_in, username) = match session_row {
            Some((Some(uid), 1)) => {
                let uname: Option<String> = self
                    .conn
                    .query_row("SELECT username FROM users WHERE id = ?1", params![uid], |row| {
                        row.get(0)
                    })
                    .optional()
                    .map_err(|e| format!("Gagal membaca username session: {}", e))?;
                match uname {
                    Some(u) => (true, u),
                    None => (false, default_username),
                }
            }
            _ => (false, default_username),
        };

        Ok(AuthSession {
            is_registered,
            is_logged_in,
            username,
        })
    }

    pub fn register_user(&self, username: &str, password: &str) -> Result<AuthSession, String> {
        let clean_user = username.trim();
        if clean_user.is_empty() || password.trim().is_empty() {
            return Err("Masukkan Username dan Password".to_string());
        }

        let existing_count: i64 = self
            .conn
            .query_row("SELECT COUNT(*) FROM users", [], |row| row.get(0))
            .map_err(|e| format!("Gagal mengecek akun: {}", e))?;
        if existing_count > 0 {
            return Err("Akun sudah terdaftar".to_string());
        }

        let password_hash = hash_password(password)?;
        let now = now_iso_utc();

        self.conn
            .execute(
                "INSERT INTO users (username, password_hash, created_at, updated_at)
                 VALUES (?1, ?2, ?3, ?4)",
                params![clean_user, password_hash, now, now],
            )
            .map_err(|e| format!("Gagal membuat akun: {}", e))?;

        let user_id = self.conn.last_insert_rowid();
        self.set_session_state(Some(user_id), true)?;
        self.get_auth_session()
    }

    pub fn login_user(&self, username: &str, password: &str) -> Result<AuthSession, String> {
        let clean_user = username.trim();
        if clean_user.is_empty() || password.trim().is_empty() {
            return Err("Masukkan Username dan Password".to_string());
        }

        let row: Option<(i64, String)> = self
            .conn
            .query_row(
                "SELECT id, password_hash FROM users WHERE username = ?1",
                params![clean_user],
                |r| Ok((r.get(0)?, r.get(1)?)),
            )
            .optional()
            .map_err(|e| format!("Gagal memverifikasi akun: {}", e))?;

        let (user_id, password_hash) =
            row.ok_or_else(|| "Username atau Password salah".to_string())?;

        if !verify_password(password, &password_hash) {
            return Err("Username atau Password salah".to_string());
        }

        self.set_session_state(Some(user_id), true)?;
        self.get_auth_session()
    }

    pub fn logout_session(&self) -> Result<AuthSession, String> {
        self.set_session_state(None, false)?;
        self.get_auth_session()
    }

    // ==================== USER PROFILE ====================

    pub fn get_user_profile(&self) -> Result<UserProfile, String> {
        let account_username: String = self
            .conn
            .query_row("SELECT username FROM users ORDER BY id ASC LIMIT 1", [], |r| {
                r.get(0)
            })
            .optional()
            .map_err(|e| format!("Gagal membaca username akun: {}", e))?
            .unwrap_or_default();

        let profile_row: Option<(String, String, String, String, String, String, String)> = self
            .conn
            .query_row(
                "SELECT full_name, email, phone, occupation, bio, avatar_path, updated_at
                 FROM user_profiles WHERE id = 1",
                [],
                |r| {
                    Ok((
                        r.get(0)?,
                        r.get(1)?,
                        r.get(2)?,
                        r.get(3)?,
                        r.get(4)?,
                        r.get(5)?,
                        r.get(6)?,
                    ))
                },
            )
            .optional()
            .map_err(|e| format!("Gagal membaca user_profiles: {}", e))?;

        match profile_row {
            Some((full_name, email, phone, occupation, bio, avatar_path, updated_at)) => {
                let effective_name = if full_name.trim().is_empty() {
                    account_username.clone()
                } else {
                    full_name
                };
                Ok(UserProfile {
                    username: account_username,
                    full_name: effective_name,
                    email,
                    phone,
                    occupation,
                    bio,
                    avatar_path,
                    updated_at,
                })
            }
            None => Ok(UserProfile {
                full_name: account_username.clone(),
                username: account_username,
                email: String::new(),
                phone: String::new(),
                occupation: String::new(),
                bio: String::new(),
                avatar_path: String::new(),
                updated_at: String::new(),
            }),
        }
    }

    pub fn update_user_profile(
        &self,
        full_name: &str,
        email: &str,
        phone: &str,
        occupation: &str,
        bio: &str,
        avatar_path: &str,
    ) -> Result<UserProfile, String> {
        let now = now_iso_utc();
        self.conn
            .execute(
                "INSERT INTO user_profiles (id, full_name, email, phone, occupation, bio, avatar_path, updated_at)
                 VALUES (1, ?1, ?2, ?3, ?4, ?5, ?6, ?7)
                 ON CONFLICT(id) DO UPDATE SET
                   full_name = excluded.full_name,
                   email = excluded.email,
                   phone = excluded.phone,
                   occupation = excluded.occupation,
                   bio = excluded.bio,
                   avatar_path = excluded.avatar_path,
                   updated_at = excluded.updated_at",
                params![
                    full_name.trim(),
                    email.trim(),
                    phone.trim(),
                    occupation.trim(),
                    bio.trim(),
                    avatar_path.trim(),
                    now
                ],
            )
            .map_err(|e| format!("Gagal menyimpan profil pengguna: {}", e))?;

        self.get_user_profile()
    }

    pub fn migrate_legacy_user(
        &self,
        username: &str,
        plain_password: &str,
        was_logged_in: bool,
    ) -> Result<bool, String> {
        let clean_user = username.trim();
        if clean_user.is_empty() || plain_password.trim().is_empty() {
            return Ok(false);
        }

        let existing_count: i64 = self
            .conn
            .query_row("SELECT COUNT(*) FROM users", [], |row| row.get(0))
            .map_err(|e| format!("Gagal mengecek akun lama: {}", e))?;
        if existing_count > 0 {
            return Ok(false);
        }

        let password_hash = hash_password(plain_password)?;
        let now = now_iso_utc();
        self.conn
            .execute(
                "INSERT INTO users (username, password_hash, created_at, updated_at)
                 VALUES (?1, ?2, ?3, ?4)",
                params![clean_user, password_hash, now, now],
            )
            .map_err(|e| format!("Gagal migrasi akun lama: {}", e))?;

        let user_id = self.conn.last_insert_rowid();
        if was_logged_in {
            self.set_session_state(Some(user_id), true)?;
        } else {
            self.set_session_state(None, false)?;
        }
        Ok(true)
    }

    fn set_session_state(&self, user_id: Option<i64>, is_logged_in: bool) -> Result<(), String> {
        let now = now_iso_utc();
        let flag = if is_logged_in { 1 } else { 0 };
        self.conn
            .execute(
                "INSERT INTO sessions (id, user_id, is_logged_in, updated_at)
                 VALUES (1, ?1, ?2, ?3)
                 ON CONFLICT(id) DO UPDATE SET
                   user_id = excluded.user_id,
                   is_logged_in = excluded.is_logged_in,
                   updated_at = excluded.updated_at",
                params![user_id, flag, now],
            )
            .map_err(|e| format!("Gagal memperbarui session: {}", e))?;
        Ok(())
    }
}

fn normalize_frequency(raw: &str) -> Result<String, String> {
    let lower = raw.trim().to_lowercase();
    match lower.as_str() {
        "daily" | "harian" => Ok("daily".to_string()),
        "weekly" | "mingguan" => Ok("weekly".to_string()),
        "monthly" | "bulanan" => Ok("monthly".to_string()),
        _ => Err(format!("Frekuensi tidak valid: '{}'", raw)),
    }
}

fn advance_due_date(date: NaiveDate, frequency: &str) -> NaiveDate {
    match frequency {
        "daily" => date.checked_add_days(Days::new(1)).unwrap_or(date),
        "weekly" => date.checked_add_days(Days::new(7)).unwrap_or(date),
        _ => {
            // monthly: advance 1 month clamping day to last day of target month
            let (next_year, next_month) = if date.month() == 12 {
                (date.year() + 1, 1)
            } else {
                (date.year(), date.month() + 1)
            };
            let mut day = date.day();
            while day > 28 {
                if let Some(d) = NaiveDate::from_ymd_opt(next_year, next_month, day) {
                    return d;
                }
                day -= 1;
            }
            NaiveDate::from_ymd_opt(next_year, next_month, day).unwrap_or(date)
        }
    }
}
