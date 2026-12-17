package com.java.kalkulatorkeuangan.core;

import android.content.Context;

import com.java.kalkulatorkeuangan.Transaction;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    private final String dbPath;

    public TransactionRepository(Context context) {
        this.dbPath = ArtosCoreBridge.getDatabasePath(context);
        ArtosCoreBridge.nativeInitDb(dbPath);
    }

    public boolean insertTransaction(
            String type,
            long amount,
            String category,
            String note,
            String date
    ) {
        return insertTransaction(type, amount, category, note, date, 0L);
    }

    public boolean insertTransaction(
            String type,
            long amount,
            String category,
            String note,
            String date,
            long walletId
    ) {
        String raw = ArtosCoreBridge.nativeInsertTransaction(
                dbPath,
                safe(type),
                amount,
                safe(category),
                safe(note),
                safe(date),
                walletId
        );
        return isOk(raw);
    }

    public boolean updateTransaction(
            int id,
            String type,
            long amount,
            String category,
            String note,
            String date
    ) {
        return updateTransaction(id, type, amount, category, note, date, 0L);
    }

    public boolean updateTransaction(
            int id,
            String type,
            long amount,
            String category,
            String note,
            String date,
            long walletId
    ) {
        String raw = ArtosCoreBridge.nativeUpdateTransaction(
                dbPath,
                id,
                safe(type),
                amount,
                safe(category),
                safe(note),
                safe(date),
                walletId
        );
        try {
            JSONObject obj = new JSONObject(raw);
            return obj.optBoolean("ok", false) && obj.optBoolean("data", false);
        } catch (JSONException e) {
            return false;
        }
    }

    public boolean deleteTransaction(int id) {
        String raw = ArtosCoreBridge.nativeDeleteTransaction(dbPath, id);
        try {
            JSONObject obj = new JSONObject(raw);
            return obj.optBoolean("ok", false) && obj.optBoolean("data", false);
        } catch (JSONException e) {
            return false;
        }
    }

    public Transaction getTransactionById(int id) {
        String raw = ArtosCoreBridge.nativeGetTransactionById(dbPath, id);
        try {
            JSONObject obj = new JSONObject(raw);
            if (!obj.optBoolean("ok", false) || obj.isNull("data")) {
                return null;
            }
            return parseTransaction(obj.getJSONObject("data"));
        } catch (JSONException e) {
            return null;
        }
    }

    public ArrayList<Transaction> filterTransactions(String categoryFilter, String searchQuery) {
        ArrayList<Transaction> result = new ArrayList<>();
        String raw = ArtosCoreBridge.nativeFilterTransactions(
                dbPath,
                safe(categoryFilter),
                safe(searchQuery)
        );
        try {
            JSONObject obj = new JSONObject(raw);
            if (!obj.optBoolean("ok", false) || obj.isNull("data")) {
                return result;
            }
            JSONArray arr = obj.getJSONArray("data");
            for (int i = 0; i < arr.length(); i++) {
                result.add(parseTransaction(arr.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public boolean resetTransactions() {
        return isOk(ArtosCoreBridge.nativeResetTransactions(dbPath));
    }

    public ArtosModels.DashboardSummary getDashboardSummary(int month, int year) {
        String raw = ArtosCoreBridge.nativeGetDashboardSummary(dbPath, month, year);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject data = root.getJSONObject("data");
                List<Transaction> recents = new ArrayList<>();
                JSONArray recentArr = data.optJSONArray("recent_transactions");
                if (recentArr != null) {
                    for (int i = 0; i < recentArr.length(); i++) {
                        recents.add(parseTransaction(recentArr.getJSONObject(i)));
                    }
                }
                return new ArtosModels.DashboardSummary(
                        data.optLong("total_income", 0),
                        data.optLong("total_expense", 0),
                        data.optLong("total_balance", 0),
                        data.optLong("monthly_income", 0),
                        data.optLong("monthly_expense", 0),
                        data.optLong("monthly_balance", 0),
                        data.optLong("budget_target", 5_000_000L),
                        data.optLong("budget_remaining", 5_000_000L),
                        data.optInt("budget_percent_capped", 0),
                        recents
                );
            }
        } catch (JSONException ignored) {
        }
        return new ArtosModels.DashboardSummary(
                0, 0, 0, 0, 0, 0, 5_000_000L, 5_000_000L, 0, new ArrayList<>()
        );
    }

    public ArtosModels.ExpenseAnalysis getExpenseAnalysis(int month, int year) {
        String raw = ArtosCoreBridge.nativeGetExpenseAnalysis(dbPath, month, year);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject data = root.getJSONObject("data");
                long monthlyTotal = data.optLong("monthly_total", 0);

                JSONObject chartObj = data.getJSONObject("chart");
                JSONArray labelsArr = chartObj.getJSONArray("month_labels");
                JSONArray totalsArr = chartObj.getJSONArray("monthly_totals");
                String[] labels = new String[labelsArr.length()];
                double[] totals = new double[totalsArr.length()];
                for (int i = 0; i < labelsArr.length(); i++) {
                    labels[i] = labelsArr.getString(i);
                }
                for (int i = 0; i < totalsArr.length(); i++) {
                    totals[i] = totalsArr.getLong(i);
                }
                double avg = chartObj.optDouble("average_value", 0.0);
                ArtosModels.SixMonthChart chart = new ArtosModels.SixMonthChart(labels, totals, avg);

                List<ArtosModels.CategorySummary> categories = new ArrayList<>();
                JSONArray catArr = data.optJSONArray("categories");
                if (catArr != null) {
                    for (int i = 0; i < catArr.length(); i++) {
                        JSONObject c = catArr.getJSONObject(i);
                        categories.add(new ArtosModels.CategorySummary(
                                c.optString("category", "Lainnya"),
                                c.optLong("total", 0)
                        ));
                    }
                }
                return new ArtosModels.ExpenseAnalysis(monthlyTotal, chart, categories);
            }
        } catch (JSONException ignored) {
        }
        return new ArtosModels.ExpenseAnalysis(
                0,
                new ArtosModels.SixMonthChart(new String[0], new double[0], 0.0),
                new ArrayList<>()
        );
    }

    public ArtosModels.FinancialInsights getFinancialInsights(int month, int year) {
        String raw = ArtosCoreBridge.nativeGetFinancialInsights(dbPath, month, year);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject d = root.getJSONObject("data");
                return new ArtosModels.FinancialInsights(
                        d.optInt("month", month),
                        d.optInt("year", year),
                        d.optLong("current_expense", 0L),
                        d.optLong("prev_month_expense", 0L),
                        d.optDouble("spending_change_percent", 0.0),
                        d.optString("spending_trend", "stable"),
                        d.optLong("current_income", 0L),
                        d.optLong("prev_month_income", 0L),
                        d.optDouble("income_change_percent", 0.0),
                        d.optString("largest_expense_category", "-"),
                        d.optLong("largest_expense_amount", 0L),
                        d.optLong("daily_spending_average", 0L),
                        d.optDouble("saving_rate_percent", 0.0),
                        d.optDouble("budget_consumption_percent", 0.0),
                        d.optString("highest_spending_date", "-"),
                        d.optLong("highest_spending_amount", 0L)
                );
            }
        } catch (JSONException ignored) {
        }
        return new ArtosModels.FinancialInsights(
                month, year, 0, 0, 0.0, "stable", 0, 0, 0.0, "-", 0, 0, 0.0, 0.0, "-", 0
        );
    }

    private Transaction parseTransaction(JSONObject o) {
        Long destWalletId = o.isNull("destination_wallet_id")
                ? null
                : o.optLong("destination_wallet_id");
        return new Transaction(
                o.optInt("id", 0),
                o.optString("type", ""),
                o.optLong("amount", 0),
                o.optString("category", ""),
                o.optString("note", ""),
                o.optString("date", ""),
                o.optLong("wallet_id", 1L),
                destWalletId
        );
    }

    private boolean isOk(String raw) {
        try {
            return new JSONObject(raw).optBoolean("ok", false);
        } catch (JSONException e) {
            return false;
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
