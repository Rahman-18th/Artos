package com.java.kalkulatorkeuangan.core;

import android.content.Context;

import java.io.File;

public final class ArtosCoreBridge {
    private static final String DATABASE_NAME = "keuangan.db";

    static {
        System.loadLibrary("artos_core");
    }

    private ArtosCoreBridge() {
    }

    public static String getDatabasePath(Context context) {
        File dbFile = context.getApplicationContext().getDatabasePath(DATABASE_NAME);
        File parent = dbFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        return dbFile.getAbsolutePath();
    }

    public static native String nativeInitDb(String dbPath);

    public static native String nativeInsertTransaction(
            String dbPath,
            String txType,
            long amount,
            String category,
            String note,
            String date,
            long walletId
    );

    public static native String nativeUpdateTransaction(
            String dbPath,
            long id,
            String txType,
            long amount,
            String category,
            String note,
            String date,
            long walletId
    );

    public static native String nativeDeleteTransaction(String dbPath, long id);

    public static native String nativeGetTransactionById(String dbPath, long id);

    public static native String nativeFilterTransactions(
            String dbPath,
            String categoryFilter,
            String searchQuery
    );

    public static native String nativeResetTransactions(String dbPath);

    public static native String nativeGetDashboardSummary(String dbPath, int month, int year);

    public static native String nativeGetBudgetSummary(String dbPath, int month, int year);

    public static native String nativeSetBudget(String dbPath, int month, int year, long amount);

    public static native String nativeMigrateLegacyBudget(
            String dbPath,
            int month,
            int year,
            long amount
    );

    public static native String nativeGetCategoryBudgets(String dbPath, int month, int year);

    public static native String nativeSetCategoryBudget(
            String dbPath,
            int month,
            int year,
            String category,
            long amount
    );

    public static native String nativeDeleteCategoryBudget(String dbPath, long id);

    public static native String nativeGetSavingGoals(String dbPath);

    public static native String nativeCreateSavingGoal(
            String dbPath,
            String name,
            long targetAmount,
            String targetDate
    );

    public static native String nativeDepositToGoal(
            String dbPath,
            long goalId,
            long amount,
            String note,
            String date
    );

    public static native String nativeGetGoalDeposits(String dbPath, long goalId);

    public static native String nativeDeleteSavingGoal(String dbPath, long goalId);

    public static native String nativeGetExpenseAnalysis(String dbPath, int month, int year);

    public static native String nativeGetFinancialInsights(String dbPath, int month, int year);

    public static native String nativeGetRecurringTransactions(String dbPath);

    public static native String nativeCreateRecurringTransaction(
            String dbPath,
            String txType,
            long amount,
            String category,
            String note,
            long walletId,
            String frequency,
            String nextDueDate
    );

    public static native String nativeToggleRecurringTransaction(
            String dbPath,
            long id,
            boolean isActive
    );

    public static native String nativeDeleteRecurringTransaction(String dbPath, long id);

    public static native String nativeProcessDueRecurringTransactions(
            String dbPath,
            String todayIso
    );

    public static native String nativeGetWalletOverview(String dbPath);

    public static native String nativeCreateWallet(
            String dbPath,
            String name,
            String walletType,
            long initialBalance
    );

    public static native String nativeUpdateWallet(
            String dbPath,
            long id,
            String name,
            String walletType,
            long initialBalance
    );

    public static native String nativeDeleteWallet(String dbPath, long id);

    public static native String nativeTransferBetweenWallets(
            String dbPath,
            long sourceWalletId,
            long destinationWalletId,
            long amount,
            String note,
            String date
    );

    public static native String nativeGetAuthSession(String dbPath);

    public static native String nativeRegisterUser(String dbPath, String username, String password);

    public static native String nativeLoginUser(String dbPath, String username, String password);

    public static native String nativeLogoutSession(String dbPath);

    public static native String nativeGetUserProfile(String dbPath);

    public static native String nativeUpdateUserProfile(
            String dbPath,
            String fullName,
            String email,
            String phone,
            String occupation,
            String bio,
            String avatarPath
    );

    public static native String nativeMigrateLegacyUser(
            String dbPath,
            String username,
            String password,
            boolean wasLoggedIn
    );

    public static native String nativeGetCategories();
}
