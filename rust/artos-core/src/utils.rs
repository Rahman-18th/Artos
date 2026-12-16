use chrono::{Datelike, NaiveDate, Utc};

use crate::models::CategoryInfo;

pub const TYPE_PEMASUKAN: &str = "Pemasukan";
pub const TYPE_PENGELUARAN: &str = "Pengeluaran";
pub const TYPE_TRANSFER: &str = "Transfer";
pub const DEFAULT_BUDGET_AMOUNT: i64 = 5_000_000;
pub const DEFAULT_WALLET_NAME: &str = "Tunai";
pub const DEFAULT_WALLET_TYPE: &str = "Cash";

pub const EXPENSE_CATEGORIES: &[&str] = &[
    "Makanan",
    "Camilan",
    "Belanja",
    "Tagihan",
    "Kesehatan",
    "Edukasi",
    "Hiburan",
    "Tabungan",
    "Sewa Kos",
    "Lainnya",
];

pub const INCOME_CATEGORIES: &[&str] = &["Pemasukan"];

pub fn now_iso_utc() -> String {
    Utc::now().format("%Y-%m-%dT%H:%M:%SZ").to_string()
}

/// Parses either standardized ISO `YYYY-MM-DD` or legacy Android `d/M/yyyy` dates.
pub fn parse_date(raw: &str) -> Option<NaiveDate> {
    let trimmed = raw.trim();
    if trimmed.is_empty() {
        return None;
    }

    if let Ok(d) = NaiveDate::parse_from_str(trimmed, "%Y-%m-%d") {
        return Some(d);
    }

    let parts: Vec<&str> = trimmed.split('/').collect();
    if parts.len() == 3 {
        let day: u32 = parts[0].trim().parse().ok()?;
        let month: u32 = parts[1].trim().parse().ok()?;
        let year: i32 = parts[2].trim().parse().ok()?;
        return NaiveDate::from_ymd_opt(year, month, day);
    }

    None
}

/// Normalizes any valid date string (`YYYY-MM-DD` or legacy `d/M/yyyy`) into ISO `YYYY-MM-DD`.
pub fn normalize_date(raw: &str) -> Result<String, String> {
    let parsed = parse_date(raw)
        .ok_or_else(|| format!("Tanggal tidak valid: '{}'", raw))?;
    Ok(parsed.format("%Y-%m-%d").to_string())
}

pub fn is_same_month_year(raw_date: &str, month: i32, year: i32) -> bool {
    match parse_date(raw_date) {
        Some(d) => d.month() as i32 == month && d.year() == year,
        None => false,
    }
}

pub fn normalize_transaction_type(tx_type: &str) -> Result<String, String> {
    let trimmed = tx_type.trim();
    if trimmed.eq_ignore_ascii_case(TYPE_PEMASUKAN) {
        Ok(TYPE_PEMASUKAN.to_string())
    } else if trimmed.eq_ignore_ascii_case(TYPE_PENGELUARAN) {
        Ok(TYPE_PENGELUARAN.to_string())
    } else if trimmed.eq_ignore_ascii_case(TYPE_TRANSFER) {
        Ok(TYPE_TRANSFER.to_string())
    } else {
        Err(format!("Tipe transaksi tidak valid: '{}'", tx_type))
    }
}

pub fn normalize_category(category: &str, tx_type: &str) -> String {
    let trimmed = category.trim();
    if tx_type.eq_ignore_ascii_case(TYPE_PEMASUKAN) {
        return TYPE_PEMASUKAN.to_string();
    }
    if tx_type.eq_ignore_ascii_case(TYPE_TRANSFER) {
        return TYPE_TRANSFER.to_string();
    }
    if trimmed.is_empty() {
        return "Lainnya".to_string();
    }
    for &canonical in EXPENSE_CATEGORIES {
        if trimmed.eq_ignore_ascii_case(canonical) {
            return canonical.to_string();
        }
    }
    trimmed.to_string()
}

pub fn normalize_wallet_type(wallet_type: &str) -> String {
    let trimmed = wallet_type.trim();
    if trimmed.eq_ignore_ascii_case("cash") || trimmed.eq_ignore_ascii_case("tunai") {
        "Cash".to_string()
    } else if trimmed.eq_ignore_ascii_case("bank") {
        "Bank".to_string()
    } else if trimmed.eq_ignore_ascii_case("e-wallet") || trimmed.eq_ignore_ascii_case("ewallet") {
        "E-Wallet".to_string()
    } else if trimmed.is_empty() {
        DEFAULT_WALLET_TYPE.to_string()
    } else {
        trimmed.to_string()
    }
}

pub fn validate_transaction(
    tx_type: &str,
    amount: i64,
    category: &str,
    date: &str,
) -> Result<(String, i64, String, String), String> {
    let norm_type = normalize_transaction_type(tx_type)?;
    if amount <= 0 {
        return Err("Nominal transaksi harus lebih dari 0".to_string());
    }
    let norm_date = normalize_date(date)?;
    let norm_category = normalize_category(category, &norm_type);
    Ok((norm_type, amount, norm_category, norm_date))
}

pub fn list_categories() -> Vec<CategoryInfo> {
    let mut out = Vec::with_capacity(INCOME_CATEGORIES.len() + EXPENSE_CATEGORIES.len());
    for &c in INCOME_CATEGORIES {
        out.push(CategoryInfo {
            name: c.to_string(),
            tx_type: TYPE_PEMASUKAN.to_string(),
        });
    }
    for &c in EXPENSE_CATEGORIES {
        out.push(CategoryInfo {
            name: c.to_string(),
            tx_type: TYPE_PENGELUARAN.to_string(),
        });
    }
    out
}

pub fn short_indonesian_month(month_1_based: u32) -> &'static str {
    match month_1_based {
        1 => "Jan",
        2 => "Feb",
        3 => "Mar",
        4 => "Apr",
        5 => "Mei",
        6 => "Jun",
        7 => "Jul",
        8 => "Agu",
        9 => "Sep",
        10 => "Okt",
        11 => "Nov",
        12 => "Des",
        _ => "Des",
    }
}

pub fn format_rupiah(amount: i64) -> String {
    let abs = amount.unsigned_abs();
    let s = abs.to_string();
    let mut grouped = String::with_capacity(s.len() + s.len() / 3);
    for (i, ch) in s.chars().rev().enumerate() {
        if i > 0 && i % 3 == 0 {
            grouped.push('.');
        }
        grouped.push(ch);
    }
    let formatted: String = grouped.chars().rev().collect();
    if amount < 0 {
        format!("- Rp {}", formatted)
    } else {
        format!("Rp {}", formatted)
    }
}
