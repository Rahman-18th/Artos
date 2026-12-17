use chrono::{Datelike, NaiveDate};
use std::cmp::Ordering;
use std::collections::HashMap;

use crate::db::ArtosDb;
use crate::models::{
    BudgetSummary, CategoryBudgetItem, CategorySummary, DashboardSummary, ExpenseAnalysisResponse,
    FinancialInsights, SixMonthChart, Transaction,
};
use crate::utils::{
    is_same_month_year, normalize_category, parse_date, short_indonesian_month, TYPE_PEMASUKAN,
    TYPE_PENGELUARAN,
};

pub fn sort_transactions_desc(transactions: &mut [Transaction]) {
    transactions.sort_by(|a, b| {
        let da = parse_date(&a.date);
        let db = parse_date(&b.date);
        match (da, db) {
            (Some(da), Some(db)) => match db.cmp(&da) {
                Ordering::Equal => b.id.cmp(&a.id),
                other => other,
            },
            (Some(_), None) => Ordering::Less,
            (None, Some(_)) => Ordering::Greater,
            (None, None) => b.id.cmp(&a.id),
        }
    });
}

pub fn calculate_dashboard_summary(
    db: &ArtosDb,
    month: i32,
    year: i32,
) -> Result<DashboardSummary, String> {
    let mut all = db.get_all_transactions()?;
    sort_transactions_desc(&mut all);

    let mut total_income: i64 = 0;
    let mut total_expense: i64 = 0;
    let mut monthly_income: i64 = 0;
    let mut monthly_expense: i64 = 0;

    for tx in &all {
        let is_current_month = is_same_month_year(&tx.date, month, year);
        if tx.tx_type.eq_ignore_ascii_case(TYPE_PEMASUKAN) {
            total_income += tx.amount;
            if is_current_month {
                monthly_income += tx.amount;
            }
        } else if tx.tx_type.eq_ignore_ascii_case(TYPE_PENGELUARAN) {
            total_expense += tx.amount;
            if is_current_month {
                monthly_expense += tx.amount;
            }
        }
    }

    let budget_target = db.get_effective_budget_amount(month, year)?;
    let budget_remaining = budget_target - monthly_expense;
    let budget_percent_capped = if budget_target > 0 {
        let pct = ((monthly_expense as f64 / budget_target as f64) * 100.0) as i32;
        pct.clamp(0, 100)
    } else {
        0
    };

    let wallet_overview = db.get_wallet_overview()?;
    let total_balance = wallet_overview.total_assets;

    let recent_transactions = all.into_iter().take(3).collect();

    Ok(DashboardSummary {
        total_income,
        total_expense,
        total_balance,
        monthly_income,
        monthly_expense,
        monthly_balance: monthly_income - monthly_expense,
        budget_target,
        budget_remaining,
        budget_percent_capped,
        recent_transactions,
    })
}

pub fn calculate_budget_summary(
    db: &ArtosDb,
    month: i32,
    year: i32,
) -> Result<BudgetSummary, String> {
    let all = db.get_all_transactions()?;
    let target_budget = db.get_effective_budget_amount(month, year)?;

    let used_amount: i64 = all
        .iter()
        .filter(|tx| {
            tx.tx_type.eq_ignore_ascii_case(TYPE_PENGELUARAN)
                && is_same_month_year(&tx.date, month, year)
        })
        .map(|tx| tx.amount)
        .sum();

    let (remaining_budget, used_percentage) = if target_budget > 0 {
        (
            target_budget - used_amount,
            (used_amount as f64 / target_budget as f64) * 100.0,
        )
    } else {
        (0, 0.0)
    };

    let progress_percent = (used_percentage.round() as i32).clamp(0, 100);
    let status = if used_percentage < 80.0 {
        "safe"
    } else if used_percentage <= 100.0 {
        "warning"
    } else {
        "exceeded"
    }
    .to_string();

    Ok(BudgetSummary {
        month,
        year,
        target_budget,
        used_amount,
        remaining_budget,
        used_percentage,
        progress_percent,
        status,
    })
}

pub fn calculate_category_budgets(
    db: &ArtosDb,
    month: i32,
    year: i32,
) -> Result<Vec<CategoryBudgetItem>, String> {
    let raw_budgets = db.get_raw_category_budgets(month, year)?;
    if raw_budgets.is_empty() {
        return Ok(Vec::new());
    }

    let all_tx = db.get_all_transactions()?;
    let mut spent_by_category: HashMap<String, i64> = HashMap::new();
    for tx in &all_tx {
        if tx.tx_type.eq_ignore_ascii_case(TYPE_PENGELUARAN)
            && is_same_month_year(&tx.date, month, year)
        {
            let cat = normalize_category(&tx.category, &tx.tx_type);
            *spent_by_category.entry(cat).or_insert(0) += tx.amount;
        }
    }

    let mut items: Vec<CategoryBudgetItem> = raw_budgets
        .into_iter()
        .map(|(id, category, target_budget)| {
            let used_amount = *spent_by_category.get(&category).unwrap_or(&0);
            let remaining_budget = target_budget - used_amount;
            let used_percentage = if target_budget > 0 {
                (used_amount as f64 / target_budget as f64) * 100.0
            } else {
                0.0
            };
            let progress_percent = (used_percentage.round() as i32).clamp(0, 100);
            let status = if used_percentage < 80.0 {
                "safe"
            } else if used_percentage <= 100.0 {
                "warning"
            } else {
                "exceeded"
            }
            .to_string();

            CategoryBudgetItem {
                id,
                month,
                year,
                category,
                target_budget,
                used_amount,
                remaining_budget,
                used_percentage,
                progress_percent,
                status,
            }
        })
        .collect();

    // Sort highest usage percentage first so over-budget items appear at top
    items.sort_by(|a, b| {
        b.used_percentage
            .partial_cmp(&a.used_percentage)
            .unwrap_or(Ordering::Equal)
            .then_with(|| a.category.to_lowercase().cmp(&b.category.to_lowercase()))
    });

    Ok(items)
}

pub fn calculate_expense_analysis(
    db: &ArtosDb,
    month: i32,
    year: i32,
) -> Result<ExpenseAnalysisResponse, String> {
    let all = db.get_all_transactions()?;

    // Build 6-month window ending at (month, year)
    let mut window: Vec<(i32, i32)> = Vec::with_capacity(6);
    let mut m = month;
    let mut y = year;
    for _ in 0..6 {
        window.push((m, y));
        m -= 1;
        if m == 0 {
            m = 12;
            y -= 1;
        }
    }
    window.reverse();

    let mut month_labels = Vec::with_capacity(6);
    let mut monthly_totals = vec![0_i64; 6];

    for &(wm, wy) in &window {
        month_labels.push(format!("{} {:02}", short_indonesian_month(wm as u32), wy % 100));
    }

    let mut category_totals: HashMap<String, i64> = HashMap::new();
    let mut monthly_total: i64 = 0;

    for tx in &all {
        if !tx.tx_type.eq_ignore_ascii_case(TYPE_PENGELUARAN) {
            continue;
        }

        for (idx, &(wm, wy)) in window.iter().enumerate() {
            if is_same_month_year(&tx.date, wm, wy) {
                monthly_totals[idx] += tx.amount;
                break;
            }
        }

        if is_same_month_year(&tx.date, month, year) {
            monthly_total += tx.amount;
            let cat = normalize_category(&tx.category, &tx.tx_type);
            *category_totals.entry(cat).or_insert(0) += tx.amount;
        }
    }

    let sum_six: i64 = monthly_totals.iter().sum();
    let average_value = sum_six as f64 / 6.0;

    let mut categories: Vec<CategorySummary> = category_totals
        .into_iter()
        .map(|(category, total)| CategorySummary { category, total })
        .collect();

    categories.sort_by(|a, b| match b.total.cmp(&a.total) {
        Ordering::Equal => a.category.to_lowercase().cmp(&b.category.to_lowercase()),
        other => other,
    });

    Ok(ExpenseAnalysisResponse {
        monthly_total,
        chart: SixMonthChart {
            month_labels,
            monthly_totals,
            average_value,
        },
        categories,
    })
}

pub fn calculate_financial_insights(
    db: &ArtosDb,
    month: i32,
    year: i32,
) -> Result<FinancialInsights, String> {
    let all = db.get_all_transactions()?;
    let (prev_month, prev_year) = if month == 1 {
        (12, year - 1)
    } else {
        (month - 1, year)
    };

    let mut current_expense: i64 = 0;
    let mut prev_month_expense: i64 = 0;
    let mut current_income: i64 = 0;
    let mut prev_month_income: i64 = 0;
    let mut cat_totals: HashMap<String, i64> = HashMap::new();
    let mut daily_totals: HashMap<String, i64> = HashMap::new();

    for tx in &all {
        let in_current = is_same_month_year(&tx.date, month, year);
        let in_prev = is_same_month_year(&tx.date, prev_month, prev_year);

        if tx.tx_type.eq_ignore_ascii_case(TYPE_PENGELUARAN) {
            if in_current {
                current_expense += tx.amount;
                let cat = normalize_category(&tx.category, &tx.tx_type);
                *cat_totals.entry(cat).or_insert(0) += tx.amount;
                *daily_totals.entry(tx.date.clone()).or_insert(0) += tx.amount;
            } else if in_prev {
                prev_month_expense += tx.amount;
            }
        } else if tx.tx_type.eq_ignore_ascii_case(TYPE_PEMASUKAN) {
            if in_current {
                current_income += tx.amount;
            } else if in_prev {
                prev_month_income += tx.amount;
            }
        }
    }

    let spending_change_percent = percent_change(prev_month_expense, current_expense);
    let income_change_percent = percent_change(prev_month_income, current_income);
    let spending_trend = if spending_change_percent > 5.0 {
        "up"
    } else if spending_change_percent < -5.0 {
        "down"
    } else {
        "stable"
    }
    .to_string();

    let (largest_expense_category, largest_expense_amount) = cat_totals
        .into_iter()
        .max_by(|a, b| a.1.cmp(&b.1).then_with(|| b.0.cmp(&a.0)))
        .unwrap_or_else(|| ("-".to_string(), 0));

    let (highest_spending_date, highest_spending_amount) = daily_totals
        .into_iter()
        .max_by(|a, b| a.1.cmp(&b.1).then_with(|| a.0.cmp(&b.0)))
        .unwrap_or_else(|| ("-".to_string(), 0));

    let days_in_month = days_in_calendar_month(year, month as u32) as i64;
    let daily_spending_average = if days_in_month > 0 {
        current_expense / days_in_month
    } else {
        0
    };

    let saving_rate_percent = if current_income > 0 {
        ((current_income - current_expense) as f64 / current_income as f64) * 100.0
    } else {
        0.0
    };

    let target_budget = db.get_effective_budget_amount(month, year)?;
    let budget_consumption_percent = if target_budget > 0 {
        (current_expense as f64 / target_budget as f64) * 100.0
    } else {
        0.0
    };

    Ok(FinancialInsights {
        month,
        year,
        current_expense,
        prev_month_expense,
        spending_change_percent,
        spending_trend,
        current_income,
        prev_month_income,
        income_change_percent,
        largest_expense_category,
        largest_expense_amount,
        daily_spending_average,
        saving_rate_percent,
        budget_consumption_percent,
        highest_spending_date,
        highest_spending_amount,
    })
}

fn percent_change(previous: i64, current: i64) -> f64 {
    if previous == 0 {
        if current > 0 {
            100.0
        } else {
            0.0
        }
    } else {
        ((current - previous) as f64 / previous as f64) * 100.0
    }
}

fn days_in_calendar_month(year: i32, month: u32) -> u32 {
    let (next_y, next_m) = if month == 12 {
        (year + 1, 1)
    } else {
        (year, month + 1)
    };
    NaiveDate::from_ymd_opt(next_y, next_m, 1)
        .and_then(|d| d.pred_opt())
        .map(|d| d.day())
        .unwrap_or(30)
}

pub fn filter_transactions(
    db: &ArtosDb,
    category_filter: &str,
    search_query: &str,
) -> Result<Vec<Transaction>, String> {
    let mut all = db.get_all_transactions()?;
    sort_transactions_desc(&mut all);

    let cat_filter = category_filter.trim();
    let query = search_query.trim().to_lowercase();

    let filtered = all
        .into_iter()
        .filter(|tx| {
            let matches_cat = if cat_filter.is_empty() || cat_filter.eq_ignore_ascii_case("Semua") {
                true
            } else if cat_filter.eq_ignore_ascii_case(TYPE_PEMASUKAN) {
                tx.tx_type.eq_ignore_ascii_case(TYPE_PEMASUKAN)
                    || tx.category.eq_ignore_ascii_case(TYPE_PEMASUKAN)
            } else {
                tx.category.eq_ignore_ascii_case(cat_filter)
            };

            let matches_query = if query.is_empty() {
                true
            } else {
                tx.note.to_lowercase().contains(&query)
                    || tx.category.to_lowercase().contains(&query)
                    || tx.tx_type.to_lowercase().contains(&query)
            };

            matches_cat && matches_query
        })
        .collect();

    Ok(filtered)
}
