use serde::{Deserialize, Serialize};

fn default_wallet_id() -> i64 {
    1
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct Transaction {
    pub id: i64,
    #[serde(rename = "type")]
    pub tx_type: String,
    pub amount: i64,
    pub category: String,
    pub note: String,
    pub date: String,
    #[serde(default = "default_wallet_id")]
    pub wallet_id: i64,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub destination_wallet_id: Option<i64>,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct Wallet {
    pub id: i64,
    pub name: String,
    pub wallet_type: String,
    pub initial_balance: i64,
    pub current_balance: i64,
    pub created_at: String,
    pub updated_at: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct WalletOverview {
    pub total_assets: i64,
    pub wallets: Vec<Wallet>,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct Budget {
    pub id: i64,
    pub month: i32,
    pub year: i32,
    pub amount: i64,
    pub created_at: String,
    pub updated_at: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
pub struct BudgetSummary {
    pub month: i32,
    pub year: i32,
    pub target_budget: i64,
    pub used_amount: i64,
    pub remaining_budget: i64,
    pub used_percentage: f64,
    pub progress_percent: i32,
    pub status: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
pub struct CategoryBudgetItem {
    pub id: i64,
    pub month: i32,
    pub year: i32,
    pub category: String,
    pub target_budget: i64,
    pub used_amount: i64,
    pub remaining_budget: i64,
    pub used_percentage: f64,
    pub progress_percent: i32,
    pub status: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
pub struct SavingGoal {
    pub id: i64,
    pub name: String,
    pub target_amount: i64,
    pub current_amount: i64,
    pub remaining_amount: i64,
    pub progress_percent: i32,
    pub target_date: String,
    pub is_completed: bool,
    pub created_at: String,
    pub updated_at: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct GoalDeposit {
    pub id: i64,
    pub goal_id: i64,
    pub amount: i64,
    pub note: String,
    pub date: String,
    pub created_at: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct DashboardSummary {
    pub total_income: i64,
    pub total_expense: i64,
    pub total_balance: i64,
    pub monthly_income: i64,
    pub monthly_expense: i64,
    pub monthly_balance: i64,
    pub budget_target: i64,
    pub budget_remaining: i64,
    pub budget_percent_capped: i32,
    pub recent_transactions: Vec<Transaction>,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct CategorySummary {
    pub category: String,
    pub total: i64,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
pub struct SixMonthChart {
    pub month_labels: Vec<String>,
    pub monthly_totals: Vec<i64>,
    pub average_value: f64,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
pub struct ExpenseAnalysisResponse {
    pub monthly_total: i64,
    pub chart: SixMonthChart,
    pub categories: Vec<CategorySummary>,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
pub struct FinancialInsights {
    pub month: i32,
    pub year: i32,
    pub current_expense: i64,
    pub prev_month_expense: i64,
    pub spending_change_percent: f64,
    pub spending_trend: String, // "up" | "down" | "stable"
    pub current_income: i64,
    pub prev_month_income: i64,
    pub income_change_percent: f64,
    pub largest_expense_category: String,
    pub largest_expense_amount: i64,
    pub daily_spending_average: i64,
    pub saving_rate_percent: f64,
    pub budget_consumption_percent: f64,
    pub highest_spending_date: String,
    pub highest_spending_amount: i64,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct RecurringTransaction {
    pub id: i64,
    #[serde(rename = "type")]
    pub tx_type: String,
    pub amount: i64,
    pub category: String,
    pub note: String,
    pub wallet_id: i64,
    pub frequency: String, // "daily" | "weekly" | "monthly"
    pub next_due_date: String,
    pub is_active: bool,
    pub created_at: String,
    pub updated_at: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct CategoryInfo {
    pub name: String,
    #[serde(rename = "type")]
    pub tx_type: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct AuthSession {
    pub is_registered: bool,
    pub is_logged_in: bool,
    pub username: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct UserProfile {
    pub username: String,
    pub full_name: String,
    pub email: String,
    pub phone: String,
    pub occupation: String,
    pub bio: String,
    pub avatar_path: String,
    pub updated_at: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
pub struct CoreResult<T> {
    pub ok: bool,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub data: Option<T>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub error: Option<String>,
}

impl<T> CoreResult<T> {
    pub fn success(data: T) -> Self {
        Self {
            ok: true,
            data: Some(data),
            error: None,
        }
    }

    pub fn failure(err: impl Into<String>) -> Self {
        Self {
            ok: false,
            data: None,
            error: Some(err.into()),
        }
    }
}
