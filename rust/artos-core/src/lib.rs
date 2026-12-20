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
    F: FnOnce(&mut ArtosDb) -> Result<T, String>,
{
    match ArtosDb::open(db_path) {
        Ok(mut db) => match f(&mut db) {
            Ok(data) => CoreResult::success(data),
            Err(err) => CoreResult::failure(err),
        },
        Err(err) => CoreResult::failure(err),
    }
}

// ==================== JNI EXPORTS ====================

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
    wallet_id: jlong,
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
        Ok((p, t, c, n, d)) => {
            with_db(&p, |db| db.insert_transaction(&t, amount, &c, &n, &d, wallet_id))
        }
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
    wallet_id: jlong,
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
        Ok((p, t, c, n, d)) => {
            with_db(&p, |db| db.update_transaction(id, &t, amount, &c, &n, &d, wallet_id))
        }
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
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetCategoryBudgets(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| finance::calculate_category_budgets(db, month, year)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeSetCategoryBudget(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
    category: JString,
    amount: jlong,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let c = get_str(&mut env, category)?;
        Ok::<_, String>((p, c))
    })();

    let wrapped = match res {
        Ok((p, c)) => with_db(&p, |db| db.set_category_budget(month, year, &c, amount)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeDeleteCategoryBudget(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.delete_category_budget(id)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetSavingGoals(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.get_saving_goals()),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeCreateSavingGoal(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    name: JString,
    target_amount: jlong,
    target_date: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let n = get_str(&mut env, name)?;
        let td = get_str(&mut env, target_date)?;
        Ok::<_, String>((p, n, td))
    })();

    let wrapped = match res {
        Ok((p, n, td)) => with_db(&p, |db| db.create_saving_goal(&n, target_amount, &td)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeDepositToGoal(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    goal_id: jlong,
    amount: jlong,
    note: JString,
    date: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let n = get_str(&mut env, note)?;
        let d = get_str(&mut env, date)?;
        Ok::<_, String>((p, n, d))
    })();

    let wrapped = match res {
        Ok((p, n, d)) => with_db(&p, |db| db.deposit_to_goal(goal_id, amount, &n, &d)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetGoalDeposits(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    goal_id: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.get_goal_deposits(goal_id)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeDeleteSavingGoal(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    goal_id: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.delete_saving_goal(goal_id)),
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
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetFinancialInsights(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    month: jint,
    year: jint,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| finance::calculate_financial_insights(db, month, year)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetRecurringTransactions(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.get_recurring_transactions()),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeCreateRecurringTransaction(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    tx_type: JString,
    amount: jlong,
    category: JString,
    note: JString,
    wallet_id: jlong,
    frequency: JString,
    next_due_date: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let t = get_str(&mut env, tx_type)?;
        let c = get_str(&mut env, category)?;
        let n = get_str(&mut env, note)?;
        let f = get_str(&mut env, frequency)?;
        let d = get_str(&mut env, next_due_date)?;
        Ok::<_, String>((p, t, c, n, f, d))
    })();

    let wrapped = match res {
        Ok((p, t, c, n, f, d)) => with_db(&p, |db| {
            db.create_recurring_transaction(&t, amount, &c, &n, wallet_id, &f, &d)
        }),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeToggleRecurringTransaction(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
    is_active: jboolean,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.toggle_recurring_transaction(id, is_active != 0)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeDeleteRecurringTransaction(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.delete_recurring_transaction(id)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeProcessDueRecurringTransactions(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    today_iso: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let t = get_str(&mut env, today_iso)?;
        Ok::<_, String>((p, t))
    })();

    let wrapped = match res {
        Ok((p, t)) => with_db(&p, |db| db.process_due_recurring_transactions(&t)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetWalletOverview(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.get_wallet_overview()),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeCreateWallet(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    name: JString,
    wallet_type: JString,
    initial_balance: jlong,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let n = get_str(&mut env, name)?;
        let wt = get_str(&mut env, wallet_type)?;
        Ok::<_, String>((p, n, wt))
    })();

    let wrapped = match res {
        Ok((p, n, wt)) => with_db(&p, |db| db.create_wallet(&n, &wt, initial_balance)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeUpdateWallet(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
    name: JString,
    wallet_type: JString,
    initial_balance: jlong,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let n = get_str(&mut env, name)?;
        let wt = get_str(&mut env, wallet_type)?;
        Ok::<_, String>((p, n, wt))
    })();

    let wrapped = match res {
        Ok((p, n, wt)) => with_db(&p, |db| db.update_wallet(id, &n, &wt, initial_balance)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeDeleteWallet(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    id: jlong,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.delete_wallet(id)),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeTransferBetweenWallets(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    source_wallet_id: jlong,
    destination_wallet_id: jlong,
    amount: jlong,
    note: JString,
    date: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let n = get_str(&mut env, note)?;
        let d = get_str(&mut env, date)?;
        Ok::<_, String>((p, n, d))
    })();

    let wrapped = match res {
        Ok((p, n, d)) => with_db(&p, |db| {
            db.transfer_between_wallets(source_wallet_id, destination_wallet_id, amount, &n, &d)
        }),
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
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeGetUserProfile(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
) -> jstring {
    let wrapped = match get_str(&mut env, db_path) {
        Ok(p) => with_db(&p, |db| db.get_user_profile()),
        Err(e) => CoreResult::failure(e),
    };
    to_json_jstring(&mut env, wrapped)
}

#[no_mangle]
pub extern "system" fn Java_com_java_kalkulatorkeuangan_core_ArtosCoreBridge_nativeUpdateUserProfile(
    mut env: JNIEnv,
    _class: JClass,
    db_path: JString,
    full_name: JString,
    email: JString,
    phone: JString,
    occupation: JString,
    bio: JString,
    avatar_path: JString,
) -> jstring {
    let res = (|| {
        let p = get_str(&mut env, db_path)?;
        let fnm = get_str(&mut env, full_name)?;
        let em = get_str(&mut env, email)?;
        let ph = get_str(&mut env, phone)?;
        let oc = get_str(&mut env, occupation)?;
        let bi = get_str(&mut env, bio)?;
        let av = get_str(&mut env, avatar_path)?;
        Ok::<_, String>((p, fnm, em, ph, oc, bi, av))
    })();

    let wrapped = match res {
        Ok((p, fnm, em, ph, oc, bi, av)) => {
            with_db(&p, |db| db.update_user_profile(&fnm, &em, &ph, &oc, &bi, &av))
        }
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
        let default_wallet = db.get_default_wallet_id().unwrap();

        assert!(db
            .insert_transaction("Pengeluaran", 0, "Makanan", "Zero", "2026-04-05", default_wallet)
            .is_err());
        assert!(db
            .insert_transaction("InvalidType", 1000, "Makanan", "Bad", "2026-04-05", default_wallet)
            .is_err());

        let id = db
            .insert_transaction("Pengeluaran", 25_000, "makanan", "Nasi Padang", "5/4/2026", default_wallet)
            .unwrap();
        let tx = db.get_transaction_by_id(id).unwrap().unwrap();
        assert_eq!(tx.amount, 25_000);
        assert_eq!(tx.category, "Makanan");
        assert_eq!(tx.date, "2026-04-05");
        assert_eq!(tx.wallet_id, default_wallet);

        assert!(db
            .update_transaction(id, "Pengeluaran", 30_000, "Camilan", "Kopi", "2026-04-06", default_wallet)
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
        let w = db.get_default_wallet_id().unwrap();
        db.set_budget(4, 2026, 2_000_000).unwrap();
        db.insert_transaction("Pemasukan", 5_000_000, "Pemasukan", "Gaji", "2026-04-01", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 500_000, "Makanan", "Makan", "2026-04-02", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 1_200_000, "Sewa Kos", "Kos", "2026-04-03", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 300_000, "Makanan", "Bulan lalu", "2026-03-15", w)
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
        assert_eq!(analysis.chart.monthly_totals[4], 300_000);
        assert_eq!(analysis.chart.monthly_totals[5], 1_700_000);
    }

    #[test]
    fn test_multiple_wallets_and_atomic_transfer() {
        let mut db = ArtosDb::open_in_memory().unwrap();
        let cash_id = db.get_default_wallet_id().unwrap();
        let bank = db.create_wallet("BCA", "Bank", 1_000_000).unwrap();
        let ewallet = db.create_wallet("GoPay", "E-Wallet", 250_000).unwrap();

        db.insert_transaction("Pemasukan", 500_000, "Pemasukan", "Bonus", "2026-04-01", cash_id)
            .unwrap();
        db.insert_transaction("Pengeluaran", 100_000, "Makanan", "Makan", "2026-04-02", bank.id)
            .unwrap();

        // Same-wallet transfer must fail
        assert!(db
            .transfer_between_wallets(bank.id, bank.id, 100_000, "Invalid", "2026-04-03")
            .is_err());

        // Atomic transfer BCA -> GoPay Rp 300.000
        let tx_id = db
            .transfer_between_wallets(bank.id, ewallet.id, 300_000, "Topup GoPay", "2026-04-03")
            .unwrap();
        let transfer_tx = db.get_transaction_by_id(tx_id).unwrap().unwrap();
        assert_eq!(transfer_tx.tx_type, "Transfer");
        assert_eq!(transfer_tx.wallet_id, bank.id);
        assert_eq!(transfer_tx.destination_wallet_id, Some(ewallet.id));

        let overview = db.get_wallet_overview().unwrap();
        // Cash: 0 + 500_000 = 500_000
        // BCA: 1_000_000 - 100_000 - 300_000 = 600_000
        // GoPay: 250_000 + 300_000 = 550_000
        // Total assets: 1_650_000 (transfer does NOT change net assets)
        assert_eq!(overview.total_assets, 1_650_000);
        let cash_bal = overview.wallets.iter().find(|w| w.id == cash_id).unwrap().current_balance;
        let bca_bal = overview.wallets.iter().find(|w| w.id == bank.id).unwrap().current_balance;
        let gopay_bal = overview.wallets.iter().find(|w| w.id == ewallet.id).unwrap().current_balance;
        assert_eq!(cash_bal, 500_000);
        assert_eq!(bca_bal, 600_000);
        assert_eq!(gopay_bal, 550_000);

        // Transfer must NOT inflate monthly income or expense
        let dash = finance::calculate_dashboard_summary(&db, 4, 2026).unwrap();
        assert_eq!(dash.total_balance, 1_650_000);
        assert_eq!(dash.monthly_income, 500_000);
        assert_eq!(dash.monthly_expense, 100_000);

        // Wallet with transactions cannot be deleted
        assert!(db.delete_wallet(bank.id).is_err());

        // Empty wallet can be created & deleted safely
        let temp_w = db.create_wallet("OVO", "E-Wallet", 0).unwrap();
        assert!(db.delete_wallet(temp_w.id).unwrap());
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

        let after_logout = db.logout_session().unwrap();
        assert!(after_logout.is_registered);
        assert!(!after_logout.is_logged_in);

        assert!(db.login_user("rahman", "salah").is_err());

        let after_login = db.login_user("rahman", "rahasia123").unwrap();
        assert!(after_login.is_logged_in);
        assert_eq!(after_login.username, "rahman");
    }

    #[test]
    fn test_safe_database_migration_v2_to_v4_preserves_data() {
        let path = temp_db_path("migrate_v2_v4");
        {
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

        let db = ArtosDb::open(&path).unwrap();
        assert_eq!(db.get_db_version().unwrap(), db::CURRENT_DB_VERSION);

        let overview = db.get_wallet_overview().unwrap();
        assert_eq!(overview.wallets.len(), 1);
        assert_eq!(overview.wallets[0].name, "Tunai");
        assert_eq!(overview.wallets[0].current_balance, -45_000);

        let all = db.get_all_transactions().unwrap();
        assert_eq!(all.len(), 1);
        assert_eq!(all[0].amount, 45_000);
        assert_eq!(all[0].date, "2026-04-05");
        assert_eq!(all[0].wallet_id, overview.wallets[0].id);

        let _ = fs::remove_file(&path);
    }

    #[test]
    fn test_category_based_budgets_and_over_budget_indicator() {
        let db = ArtosDb::open_in_memory().unwrap();
        let w = db.get_default_wallet_id().unwrap();

        let food_id = db.set_category_budget(4, 2026, "Makanan", 500_000).unwrap();
        let _snack_id = db.set_category_budget(4, 2026, "Camilan", 200_000).unwrap();
        let _bill_id = db.set_category_budget(4, 2026, "Tagihan", 1_000_000).unwrap();

        db.insert_transaction("Pengeluaran", 600_000, "Makanan", "Makan bulan ini", "2026-04-10", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 180_000, "Camilan", "Kopi", "2026-04-12", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 250_000, "Tagihan", "Listrik", "2026-04-15", w)
            .unwrap();

        let items = finance::calculate_category_budgets(&db, 4, 2026).unwrap();
        assert_eq!(items.len(), 3);

        // Sorted highest percentage first: Makanan (120% exceeded) -> Camilan (90% warning) -> Tagihan (25% safe)
        assert_eq!(items[0].category, "Makanan");
        assert_eq!(items[0].status, "exceeded");
        assert_eq!(items[0].remaining_budget, -100_000);
        assert_eq!(items[0].progress_percent, 100);

        assert_eq!(items[1].category, "Camilan");
        assert_eq!(items[1].status, "warning");
        assert_eq!(items[1].remaining_budget, 20_000);

        assert_eq!(items[2].category, "Tagihan");
        assert_eq!(items[2].status, "safe");
        assert_eq!(items[2].remaining_budget, 750_000);

        assert!(db.delete_category_budget(food_id).unwrap());
        assert_eq!(finance::calculate_category_budgets(&db, 4, 2026).unwrap().len(), 2);
    }

    #[test]
    fn test_saving_goals_deposit_completion_and_history() {
        let mut db = ArtosDb::open_in_memory().unwrap();
        let goal = db
            .create_saving_goal("Dana Darurat", 1_000_000, "2026-12-31")
            .unwrap();
        assert_eq!(goal.current_amount, 0);
        assert_eq!(goal.remaining_amount, 1_000_000);
        assert!(!goal.is_completed);

        let after_first = db
            .deposit_to_goal(goal.id, 400_000, "Setoran awal", "2026-04-05")
            .unwrap();
        assert_eq!(after_first.current_amount, 400_000);
        assert_eq!(after_first.progress_percent, 40);
        assert!(!after_first.is_completed);

        let after_second = db
            .deposit_to_goal(goal.id, 600_000, "Bonus proyek", "2026-04-20")
            .unwrap();
        assert_eq!(after_second.current_amount, 1_000_000);
        assert_eq!(after_second.remaining_amount, 0);
        assert_eq!(after_second.progress_percent, 100);
        assert!(after_second.is_completed);

        let history = db.get_goal_deposits(goal.id).unwrap();
        assert_eq!(history.len(), 2);
        assert_eq!(history[0].note, "Bonus proyek");
        assert_eq!(history[1].note, "Setoran awal");

        assert!(db.delete_saving_goal(goal.id).unwrap());
        assert!(db.get_saving_goals().unwrap().is_empty());
    }

    #[test]
    fn test_financial_insights_calculations() {
        let db = ArtosDb::open_in_memory().unwrap();
        let w = db.get_default_wallet_id().unwrap();
        db.set_budget(4, 2026, 2_000_000).unwrap();

        // Previous month (Mar 2026)
        db.insert_transaction("Pemasukan", 4_000_000, "Pemasukan", "Gaji Mar", "2026-03-01", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 1_000_000, "Makanan", "Makan Mar", "2026-03-10", w)
            .unwrap();

        // Current month (Apr 2026)
        db.insert_transaction("Pemasukan", 5_000_000, "Pemasukan", "Gaji Apr", "2026-04-01", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 900_000, "Sewa Kos", "Kos Apr", "2026-04-05", w)
            .unwrap();
        db.insert_transaction("Pengeluaran", 600_000, "Makanan", "Makan Apr", "2026-04-12", w)
            .unwrap();

        let ins = finance::calculate_financial_insights(&db, 4, 2026).unwrap();
        assert_eq!(ins.current_expense, 1_500_000);
        assert_eq!(ins.prev_month_expense, 1_000_000);
        assert_eq!(ins.spending_trend, "up");
        assert!((ins.spending_change_percent - 50.0).abs() < 0.01);
        assert_eq!(ins.largest_expense_category, "Sewa Kos");
        assert_eq!(ins.largest_expense_amount, 900_000);
        assert_eq!(ins.highest_spending_date, "2026-04-05");
        assert_eq!(ins.highest_spending_amount, 900_000);
        assert_eq!(ins.daily_spending_average, 50_000); // 1_500_000 / 30
        assert!((ins.saving_rate_percent - 70.0).abs() < 0.01); // (5M - 1.5M) / 5M
        assert!((ins.budget_consumption_percent - 75.0).abs() < 0.01);
    }

    #[test]
    fn test_recurring_transactions_due_generation() {
        let mut db = ArtosDb::open_in_memory().unwrap();
        let w = db.get_default_wallet_id().unwrap();

        let rec = db
            .create_recurring_transaction(
                "Pengeluaran",
                150_000,
                "Tagihan",
                "Internet WiFi",
                w,
                "monthly",
                "2026-03-10",
            )
            .unwrap();
        assert!(rec.is_active);

        // Processing on 2026-04-15 should generate 2 transactions: 2026-03-10 and 2026-04-10,
        // and advance next_due_date to 2026-05-10!
        let generated = db.process_due_recurring_transactions("2026-04-15").unwrap();
        assert_eq!(generated, 2);

        let txs = db.get_all_transactions().unwrap();
        assert_eq!(txs.len(), 2);
        assert_eq!(txs[0].date, "2026-04-10");
        assert_eq!(txs[1].date, "2026-03-10");

        let updated_rec = db.get_recurring_transactions().unwrap();
        assert_eq!(updated_rec[0].next_due_date, "2026-05-10");

        // Re-running on same day generates 0
        assert_eq!(db.process_due_recurring_transactions("2026-04-15").unwrap(), 0);

        assert!(db.toggle_recurring_transaction(rec.id, false).unwrap());
        assert!(db.delete_recurring_transaction(rec.id).unwrap());
    }

    #[test]
    fn test_user_profile_persistence_and_migration_v8() {
        let db = ArtosDb::open_in_memory().unwrap();
        assert_eq!(db.get_db_version().unwrap(), 8);

        db.register_user("rahman", "rahasia123").unwrap();
        let default_profile = db.get_user_profile().unwrap();
        assert_eq!(default_profile.username, "rahman");
        assert_eq!(default_profile.full_name, "rahman");
        assert!(default_profile.avatar_path.is_empty());

        let updated = db
            .update_user_profile(
                "Rahman Hakim",
                "rahman@artos.id",
                "08123456789",
                "Software Engineer",
                "Menabung demi kebebasan finansial",
                "/data/user/0/com.java.kalkulatorkeuangan/files/avatar.jpg",
            )
            .unwrap();
        assert_eq!(updated.full_name, "Rahman Hakim");
        assert_eq!(updated.email, "rahman@artos.id");
        assert_eq!(updated.occupation, "Software Engineer");
        assert!(updated.avatar_path.ends_with("avatar.jpg"));
    }
}
