pub mod auth;
pub mod db;
pub mod finance;
pub mod models;
pub mod utils;

use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jint, jlong, jstring};
use jni::JNIEnv;
use serde::Serialize;

use crate::db::ArtosDb;
use crate::models::CoreResult;

fn to_json_jstring<T: Serialize>(env: &mut JNIEnv, res: CoreResult<T>) -> jstring {
    let json = serde_json::to_string(&res)
        .unwrap_or_else(|_| r#"{"ok":false,"error":"Serialization error"}"#.to_string());
    match env.new_string(json) {
        Ok(s) => s.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}

fn get_str(env: &mut JNIEnv, input: JString) -> Result<String, String> {
    env.get_string(&input)
        .map(|s| s.into())
        .map_err(|e| format!("Gagal membaca JNI string: {}", e))
}

fn with_db<T, F>(db_path: &str, f: F) -> CoreResult<T>
where
    F: FnOnce(&ArtosDb) -> Result<T, String>,
{
    match ArtosDb::open(db_path) {
        Ok(db) => match f(&db) {
            Ok(data) => CoreResult::success(data),
            Err(err) => CoreResult::failure(err),
        },
        Err(err) => CoreResult::failure(err),
    }
}

// ==================== JNI EXPORTS ====================
// Package: com.java.kalkulatorkeuangan.core.ArtosCoreBridge

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeInitDb(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let result = get_str(&mut env, db_path).and_then(|p| {
        let db = ArtosDb::open(&p)?;
        db.get_db_version()
    });
    let wrapped = match result {
        Ok(v) => CoreResult::success(v),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeInsertTransaction(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    tx_type: JString,
    amount: jlong,
    category: JString,
    note: JString,
    date: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let t = get_str(&mut env, tx_type)?;
        let c = get_str(&mut env, category)?;
        let n = get_str(&mut env, note)?;
        let d = get_str(&mut env, date)?;
        Ok::<_, String>((p, t, c, n, d))
    })();

    let wrapped = match res {
        Ok((p, t, c, n, d)) => with_db(&p, |db| db.insert_transaction(&t, amount, &c, &n, &d)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeUpdateTransaction(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
    tx_type: JString,
    amount: jlong,
    category: JString,
    note: JString,
    date: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let t = get_str(&mut env, tx_type)?;
        let c = get_str(&mut env, category)?;
        let n = get_str(&mut env, note)?;
        let d = get_str(&mut env, date)?;
        Ok::<_, String>((p, t, c, n, d))
    })();

    let wrapped = match res {
        Ok((p, t, c, n, d)) => with_db(&p, |db| db.update_transaction(id, &t, amount, &c, &n, &d)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeDeleteTransaction(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.delete_transaction(id)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetTransactionById(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.get_transaction_by_id(id)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeFilterTransactions(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    category_filter: JString,
    search_query: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let cf = get_str(&mut env, category_filter)?;
        let sq = get_str(&mut env, search_query)?;
        Ok::<_, String>((p, cf, sq))
    })();

    let wrapped = match res {
        Ok((p, cf, sq)) => with_db(&p, |db| finance::filter_transactions(db, &cf, &sq)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeResetTransactions(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.reset_transactions().map(|_| true)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetDashboardSummary(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| finance::calculate_dashboard_summary(db, month, year)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetBudgetSummary(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| finance::calculate_budget_summary(db, month, year)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeSetBudget(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
    amount: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.set_budget(month, year, amount)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeMigrateLegacyBudget(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
    amount: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.migrate_legacy_budget(month, year, amount)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetExpenseAnalysis(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| finance::calculate_expense_analysis(db, month, year)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetAuthSession(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.get_auth_session()),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeRegisterUser(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    username: JString,
    password: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let u = get_str(&mut env, username)?;
        let pw = get_str(&mut env, password)?;
        Ok::<_, String>((p, u, pw))
    })();

    let wrapped = match res {
        Ok((p, u, pw)) => with_db(&p, |db| db.register_user(&u, &pw)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeLoginUser(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    username: JString,
    password: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let u = get_str(&mut env, username)?;
        let pw = get_str(&mut env, password)?;
        Ok::<_, String>((p, u, pw))
    })();

    let wrapped = match res {
        Ok((p, u, pw)) => with_db(&p, |db| db.login_user(&u, &pw)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeLogoutSession(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.logout_session()),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeMigrateLegacyUser(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    username: JString,
    password: JString,
    was_logged_in: jboolean,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let u = get_str(&mut env, username)?;
        let pw = get_str(&mut env, password)?;
        Ok::<_, String>((p, u, pw))
    })();

    let wrapped = match res {
        Ok((p, u, pw)) => with_db(&p, |db| db.migrate_legacy_user(&u, &pw, was_logged_in != 0)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetCategories(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let wrapped = CoreResult::success(utils::list_categories());
    to_json_jstring(&mut env, wrapped)
}

#[cfg(test)]
mod tests {
    use super::*;
    use rusqlite::Connection;
    use std::fs;
    use std::time::{SystemTime, UNIX_EPOCH};

    fn temp_db_path(tag: &str) -> String {
        let ts = SystemTime::now()
            .duration_since(UNIX_EPOCH)
            .unwrap()
            .as_nanos();
        std::env::temp_dir()
            .join(format!("artos_test_{}_{}.db", tag, ts))
            .to_string_lossy()
            .into_owned()
    }

    #[test]
    fn test_date_normalization_and_validation() {
        assert_eq!(utils::normalize_date("5/4/2026").unwrap(), "2026-04-05");
        assert_eq!(utils::normalize_date("2026-12-16").unwrap(), "2026-12-16");
        assert!(utils::normalize_date("31/2/2026").is_err());
        assert!(utils::normalize_date("").is_err());
    }

    #[test]
    fn test_currency_formatter() {
        assert_eq!(utils::format_rupiah(0), "Rp 0");
        assert_eq!(utils::format_rupiah(5_000_000), "Rp 5.000.000");
        assert_eq!(utils::format_rupiah(-125_000), "- Rp 125.000");
    }

    #[test]
    fn test_transaction_validation_and_crud() {
        let db = ArtosDb::open_in_memory().unwrap();
        assert!(db.insert_transaction("Pengeluaran", 0, "Makanan", "Zero", "2026-04-05").is_err());
        assert!(db.insert_transaction("InvalidType", 1000, "Makanan", "Bad", "2026-04-05").is_err());

        let id = db
            .insert_transaction("Pengeluaran", 25_000, "makanan", "Nasi Padang", "5/4/2026")
            .unwrap();
        let tx = db.get_transaction_by_id(id).unwrap().unwrap();
        assert_eq!(tx.amount, 25_000);
        assert_eq!(tx.category, "Makanan");
        assert_eq!(tx.date, "2026-04-05");

        assert!(db
            .update_transaction(id, "Pengeluaran", 30_000, "Camilan", "Kopi", "2026-04-06")
            .unwrap());
        let updated = db.get_transaction_by_id(id).unwrap().unwrap();
        assert_eq!(updated.amount, 30_000);
        assert_eq!(updated.category, "Camilan");

        assert!(db.delete_transaction(id).unwrap());
        assert!(db.get_transaction_by_id(id).unwrap().is_none());
    }

    #[test]
    fn test_balance_budget_and_monthly_analysis() {
        let db = ArtosDb::open_in_memory().unwrap();
        db.set_budget(4, 2026, 2_000_000).unwrap();
        db.insert_transaction("Pemasukan", 5_000_000, "Pemasukan", "Gaji", "2026-04-01")
            .unwrap();
        db.insert_transaction("Pengeluaran", 500_000, "Makanan", "Makan", "2026-04-02")
            .unwrap();
        db.insert_transaction("Pengeluaran", 1_200_000, "Sewa Kos", "Kos", "2026-04-03")
            .unwrap();
        db.insert_transaction("Pengeluaran", 300_000, "Makanan", "Bulan lalu", "2026-03-15")
            .unwrap();

        let dash = finance::calculate_dashboard_summary(&db, 4, 2026).unwrap();
        assert_eq!(dash.total_income, 5_000_000);
        assert_eq!(dash.total_expense, 2_000_000);
        assert_eq!(dash.total_balance, 3_000_000);
        assert_eq!(dash.monthly_income, 5_000_000);
        assert_eq!(dash.monthly_expense, 1_700_000);
        assert_eq!(dash.monthly_balance, 3_300_000);
        assert_eq!(dash.budget_target, 2_000_000);
        assert_eq!(dash.budget_remaining, 300_000);
        assert_eq!(dash.budget_percent_capped, 85);

        let budget = finance::calculate_budget_summary(&db, 4, 2026).unwrap();
        assert_eq!(budget.used_amount, 1_700_000);
        assert_eq!(budget.remaining_budget, 300_000);
        assert_eq!(budget.status, "warning");

        let analysis = finance::calculate_expense_analysis(&db, 4, 2026).unwrap();
        assert_eq!(analysis.monthly_total, 1_700_000);
        assert_eq!(analysis.categories.len(), 2);
        assert_eq!(analysis.categories[0].category, "Sewa Kos");
        assert_eq!(analysis.categories[0].total, 1_200_000);
        assert_eq!(analysis.chart.monthly_totals[4], 300_000); // Mar 26
        assert_eq!(analysis.chart.monthly_totals[5], 1_700_000); // Apr 26
    }

    #[test]
    fn test_auth_hashing_and_session_separation() {
        let db = ArtosDb::open_in_memory().unwrap();
        let initial = db.get_auth_session().unwrap();
        assert!(!initial.is_registered);
        assert!(!initial.is_logged_in);

        let reg = db.register_user("rahman", "rahasia123").unwrap();
        assert!(reg.is_registered);
        assert!(reg.is_logged_in);
        assert_eq!(reg.username, "rahman");

        // Logout MUST NOT delete user credentials
        let after_logout = db.logout_session().unwrap();
        assert!(after_logout.is_registered);
        assert!(!after_logout.is_logged_in);

        // Wrong password rejected
        assert!(db.login_user("rahman", "salah").is_err());

        // Right password succeeds
        let after_login = db.login_user("rahman", "rahasia123").unwrap();
        assert!(after_login.is_logged_in);
        assert_eq!(after_login.username, "rahman");
    }

    #[test]
    fn test_safe_database_migration_v2_to_v3_preserves_data() {
        let path = temp_db_path("migrate_v2_v3");
        {
            // Simulate legacy Artos v1.0 SQLite DB (version 2, REAL amount, d/M/yyyy date)
            let legacy = Connection::open(&path).unwrap();
            legacy
                .execute(
                    "CREATE TABLE transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        type TEXT,
                        amount REAL,
                        category TEXT,
                        note TEXT,
                        date TEXT
                    )",
                    [],
                )
                .unwrap();
            legacy
                .execute(
                    "INSERT INTO transactions (type, amount, category, note, date)
                     VALUES ('Pengeluaran', 45000.0, 'Makanan', 'Bakso', '5/4/2026')",
                    [],
                )
                .unwrap();
            legacy.pragma_update(None, "user_version", 2).unwrap();
        }

        // Open with ArtosDb -> triggers safe v2 -> v3 migration
        let db = ArtosDb::open(&path).unwrap();
        assert_eq!(db.get_db_version().unwrap(), db::CURRENT_DB_VERSION);

        let all = db.get_all_transactions().unwrap();
        assert_eq!(all.len(), 1);
        assert_eq!(all[0].amount, 45_000);
        assert_eq!(all[0].date, "2026-04-05");
        assert_eq!(all[0].note, "Bakso");

        let _ = fs::remove_file(&path);
    }
}
