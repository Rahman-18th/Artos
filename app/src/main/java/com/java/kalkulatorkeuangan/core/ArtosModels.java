package com.java.kalkulatorkeuangan.core;

import com.java.kalkulatorkeuangan.Transaction;

import java.util.List;

public final class ArtosModels {
    private ArtosModels() {
    }

    public static final class Wallet {
        public final long id;
        public final String name;
        public final String walletType;
        public final long initialBalance;
        public final long currentBalance;

        public Wallet(
                long id,
                String name,
                String walletType,
                long initialBalance,
                long currentBalance
        ) {
            this.id = id;
            this.name = name;
            this.walletType = walletType;
            this.initialBalance = initialBalance;
            this.currentBalance = currentBalance;
        }
    }

    public static final class WalletOverview {
        public final long totalAssets;
        public final List<Wallet> wallets;

        public WalletOverview(long totalAssets, List<Wallet> wallets) {
            this.totalAssets = totalAssets;
            this.wallets = wallets;
        }
    }

    public static final class ActionResult {
        public final boolean success;
        public final String errorMessage;

        public ActionResult(boolean success, String errorMessage) {
            this.success = success;
            this.errorMessage = errorMessage == null ? "" : errorMessage;
        }
    }

    public static final class DashboardSummary {
        public final long totalIncome;
        public final long totalExpense;
        public final long totalBalance;
        public final long monthlyIncome;
        public final long monthlyExpense;
        public final long monthlyBalance;
        public final long budgetTarget;
        public final long budgetRemaining;
        public final int budgetPercentCapped;
        public final List<Transaction> recentTransactions;

        public DashboardSummary(
                long totalIncome,
                long totalExpense,
                long totalBalance,
                long monthlyIncome,
                long monthlyExpense,
                long monthlyBalance,
                long budgetTarget,
                long budgetRemaining,
                int budgetPercentCapped,
                List<Transaction> recentTransactions
        ) {
            this.totalIncome = totalIncome;
            this.totalExpense = totalExpense;
            this.totalBalance = totalBalance;
            this.monthlyIncome = monthlyIncome;
            this.monthlyExpense = monthlyExpense;
            this.monthlyBalance = monthlyBalance;
            this.budgetTarget = budgetTarget;
            this.budgetRemaining = budgetRemaining;
            this.budgetPercentCapped = budgetPercentCapped;
            this.recentTransactions = recentTransactions;
        }
    }

    public static final class BudgetSummary {
        public final int month;
        public final int year;
        public final long targetBudget;
        public final long usedAmount;
        public final long remainingBudget;
        public final double usedPercentage;
        public final int progressPercent;
        public final String status;

        public BudgetSummary(
                int month,
                int year,
                long targetBudget,
                long usedAmount,
                long remainingBudget,
                double usedPercentage,
                int progressPercent,
                String status
        ) {
            this.month = month;
            this.year = year;
            this.targetBudget = targetBudget;
            this.usedAmount = usedAmount;
            this.remainingBudget = remainingBudget;
            this.usedPercentage = usedPercentage;
            this.progressPercent = progressPercent;
            this.status = status;
        }
    }

    public static final class CategoryBudgetItem {
        public final long id;
        public final int month;
        public final int year;
        public final String category;
        public final long targetBudget;
        public final long usedAmount;
        public final long remainingBudget;
        public final double usedPercentage;
        public final int progressPercent;
        public final String status;

        public CategoryBudgetItem(
                long id,
                int month,
                int year,
                String category,
                long targetBudget,
                long usedAmount,
                long remainingBudget,
                double usedPercentage,
                int progressPercent,
                String status
        ) {
            this.id = id;
            this.month = month;
            this.year = year;
            this.category = category;
            this.targetBudget = targetBudget;
            this.usedAmount = usedAmount;
            this.remainingBudget = remainingBudget;
            this.usedPercentage = usedPercentage;
            this.progressPercent = progressPercent;
            this.status = status;
        }
    }

    public static final class SavingGoal {
        public final long id;
        public final String name;
        public final long targetAmount;
        public final long currentAmount;
        public final long remainingAmount;
        public final int progressPercent;
        public final String targetDate;
        public final boolean isCompleted;

        public SavingGoal(
                long id,
                String name,
                long targetAmount,
                long currentAmount,
                long remainingAmount,
                int progressPercent,
                String targetDate,
                boolean isCompleted
        ) {
            this.id = id;
            this.name = name;
            this.targetAmount = targetAmount;
            this.currentAmount = currentAmount;
            this.remainingAmount = remainingAmount;
            this.progressPercent = progressPercent;
            this.targetDate = targetDate;
            this.isCompleted = isCompleted;
        }
    }

    public static final class GoalDeposit {
        public final long id;
        public final long goalId;
        public final long amount;
        public final String note;
        public final String date;

        public GoalDeposit(long id, long goalId, long amount, String note, String date) {
            this.id = id;
            this.goalId = goalId;
            this.amount = amount;
            this.note = note;
            this.date = date;
        }
    }

    public static final class CategorySummary {
        public final String category;
        public final long total;

        public CategorySummary(String category, long total) {
            this.category = category;
            this.total = total;
        }
    }

    public static final class SixMonthChart {
        public final String[] monthLabels;
        public final double[] monthlyTotals;
        public final double averageValue;

        public SixMonthChart(String[] monthLabels, double[] monthlyTotals, double averageValue) {
            this.monthLabels = monthLabels;
            this.monthlyTotals = monthlyTotals;
            this.averageValue = averageValue;
        }
    }

    public static final class ExpenseAnalysis {
        public final long monthlyTotal;
        public final SixMonthChart chart;
        public final List<CategorySummary> categories;

        public ExpenseAnalysis(
                long monthlyTotal,
                SixMonthChart chart,
                List<CategorySummary> categories
        ) {
            this.monthlyTotal = monthlyTotal;
            this.chart = chart;
            this.categories = categories;
        }
    }

    public static final class FinancialInsights {
        public final int month;
        public final int year;
        public final long currentExpense;
        public final long prevMonthExpense;
        public final double spendingChangePercent;
        public final String spendingTrend;
        public final long currentIncome;
        public final long prevMonthIncome;
        public final double incomeChangePercent;
        public final String largestExpenseCategory;
        public final long largestExpenseAmount;
        public final long dailySpendingAverage;
        public final double savingRatePercent;
        public final double budgetConsumptionPercent;
        public final String highestSpendingDate;
        public final long highestSpendingAmount;

        public FinancialInsights(
                int month,
                int year,
                long currentExpense,
                long prevMonthExpense,
                double spendingChangePercent,
                String spendingTrend,
                long currentIncome,
                long prevMonthIncome,
                double incomeChangePercent,
                String largestExpenseCategory,
                long largestExpenseAmount,
                long dailySpendingAverage,
                double savingRatePercent,
                double budgetConsumptionPercent,
                String highestSpendingDate,
                long highestSpendingAmount
        ) {
            this.month = month;
            this.year = year;
            this.currentExpense = currentExpense;
            this.prevMonthExpense = prevMonthExpense;
            this.spendingChangePercent = spendingChangePercent;
            this.spendingTrend = spendingTrend;
            this.currentIncome = currentIncome;
            this.prevMonthIncome = prevMonthIncome;
            this.incomeChangePercent = incomeChangePercent;
            this.largestExpenseCategory = largestExpenseCategory;
            this.largestExpenseAmount = largestExpenseAmount;
            this.dailySpendingAverage = dailySpendingAverage;
            this.savingRatePercent = savingRatePercent;
            this.budgetConsumptionPercent = budgetConsumptionPercent;
            this.highestSpendingDate = highestSpendingDate;
            this.highestSpendingAmount = highestSpendingAmount;
        }
    }

    public static final class RecurringTransaction {
        public final long id;
        public final String type;
        public final long amount;
        public final String category;
        public final String note;
        public final long walletId;
        public final String frequency;
        public final String nextDueDate;
        public final boolean isActive;

        public RecurringTransaction(
                long id,
                String type,
                long amount,
                String category,
                String note,
                long walletId,
                String frequency,
                String nextDueDate,
                boolean isActive
        ) {
            this.id = id;
            this.type = type;
            this.amount = amount;
            this.category = category;
            this.note = note;
            this.walletId = walletId;
            this.frequency = frequency;
            this.nextDueDate = nextDueDate;
            this.isActive = isActive;
        }
    }

    public static final class AuthSession {
        public final boolean isRegistered;
        public final boolean isLoggedIn;
        public final String username;

        public AuthSession(boolean isRegistered, boolean isLoggedIn, String username) {
            this.isRegistered = isRegistered;
            this.isLoggedIn = isLoggedIn;
            this.username = username == null ? "" : username;
        }
    }

    public static final class UserProfile {
        public final String username;
        public final String fullName;
        public final String email;
        public final String phone;
        public final String occupation;
        public final String bio;
        public final String avatarPath;

        public UserProfile(
                String username,
                String fullName,
                String email,
                String phone,
                String occupation,
                String bio,
                String avatarPath
        ) {
            this.username = username == null ? "" : username;
            this.fullName = fullName == null ? "" : fullName;
            this.email = email == null ? "" : email;
            this.phone = phone == null ? "" : phone;
            this.occupation = occupation == null ? "" : occupation;
            this.bio = bio == null ? "" : bio;
            this.avatarPath = avatarPath == null ? "" : avatarPath;
        }
    }

    public static final class AuthActionResult {
        public final boolean success;
        public final AuthSession session;
        public final String errorMessage;

        public AuthActionResult(boolean success, AuthSession session, String errorMessage) {
            this.success = success;
            this.session = session;
            this.errorMessage = errorMessage == null ? "" : errorMessage;
        }
    }
}
