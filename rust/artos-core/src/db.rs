use rusqlite::{params, Connection, OptionalExtension};

use crate::auth::{hash_password, verify_password};
use crate::models::{AuthSession, Budget, Transaction};
use crate::utils::{
    normalize_category, normalize_date, now_iso_utc, validate_transaction, DEFAULT_BUDGET_AMOUNT,
};

pub const CURRENT_DB_VERSION: i32 = 3;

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

    /// Safe schema migration up to v3 without ever dropping user data.
    pub fn migrate(&mut self) -> Result<(), String> {
        let version: i32 = self
            .conn
            .pragma_query_value(None, "user_version", |row| row.get(0))
            .map_err(|e| format!("Gagal membaca versi database: {}", e))?;

        if version >= CURRENT_DB_VERSION {
            return Ok(());
        }

        let tx = self
            .conn
            .transaction()
            .map_err(|e| format!("Gagal memulai transaksi migrasi: {}", e))?;

        // 1. Check whether legacy `transactions` table already exists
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
            // Migrate existing rows safely: REAL -> INTEGER (rounded) and d/M/yyyy -> YYYY-MM-DD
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

        // 2. Create `budgets` table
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

        // 3. Create `users` & `sessions` tables (separated credentials from session state)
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

        tx.pragma_update(None, "user_version", CURRENT_DB_VERSION)
            .map_err(|e| format!("Gagal memperbarui user_version: {}", e))?;

        tx.commit()
            .map_err(|e| format!("Gagal commit migrasi database: {}", e))?;

        Ok(())
    }

    pub fn get_db_version(&self) -> Result<i32, String> {
        self.conn
            .pragma_query_value(None, "user_version", |row| row.get(0))
            .map_err(|e| format!("Gagal membaca user_version: {}", e))
    }

    // ==================== TRANSACTIONS ====================

    pub fn insert_transaction(
        &self,
        tx_type: &str,
        amount: i64,
        category: &str,
        note: &str,
        date: &str,
    ) -> Result<i64, String> {
        let (norm_type, norm_amount, norm_category, norm_date) =
            validate_transaction(tx_type, amount, category, date)?;
        let clean_note = note.trim();

        self.conn
            .execute(
                "INSERT INTO transactions (type, amount, category, note, date)
                 VALUES (?1, ?2, ?3, ?4, ?5)",
                params![norm_type, norm_amount, norm_category, clean_note, norm_date],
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
    ) -> Result<bool, String> {
        if id <= 0 {
            return Err("ID transaksi tidak valid".to_string());
        }
        let (norm_type, norm_amount, norm_category, norm_date) =
            validate_transaction(tx_type, amount, category, date)?;
        let clean_note = note.trim();

        let affected = self
            .conn
            .execute(
                "UPDATE transactions
                 SET type = ?1, amount = ?2, category = ?3, note = ?4, date = ?5
                 WHERE id = ?6",
                params![norm_type, norm_amount, norm_category, clean_note, norm_date, id],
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
                "SELECT id, type, amount, category, note, date FROM transactions WHERE id = ?1",
                params![id],
                |row| {
                    Ok(Transaction {
                        id: row.get(0)?,
                        tx_type: row.get(1)?,
                        amount: row.get(2)?,
                        category: row.get(3)?,
                        note: row.get(4)?,
                        date: row.get(5)?,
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
                "SELECT id, type, amount, category, note, date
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

    /// Returns budget amount for (month, year), falling back to latest configured budget or default.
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

    /// One-time migration from legacy Android SharedPreferences (`BudgetPrefs`) into SQLite.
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

    /// Logout ONLY clears session state; user credentials remain intact!
    pub fn logout_session(&self) -> Result<AuthSession, String> {
        self.set_session_state(None, false)?;
        self.get_auth_session()
    }

    /// Migrates legacy plain-text SharedPreferences credentials into hashed SQLite user once.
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
