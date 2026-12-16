package com.java.kalkulatorkeuangan.core;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class BudgetRepository {
    private static final String LEGACY_PREF_NAME = "BudgetPrefs";
    private static final String LEGACY_KEY_BUDGET = "budget";
    private static final String KEY_MIGRATED = "budget_migrated_to_sqlite";

    private final String dbPath;

    public BudgetRepository(Context context) {
        Context appContext = context.getApplicationContext();
        this.dbPath = ArtosCoreBridge.getDatabasePath(appContext);
        ArtosCoreBridge.nativeInitDb(dbPath);
        migrateLegacyPrefsIfNeeded(appContext);
    }

    private void migrateLegacyPrefsIfNeeded(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(LEGACY_PREF_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_MIGRATED, false)) {
            return;
        }
        if (prefs.contains(LEGACY_KEY_BUDGET)) {
            long legacyAmount = Math.round(prefs.getFloat(LEGACY_KEY_BUDGET, 0f));
            if (legacyAmount > 0) {
                Calendar now = Calendar.getInstance();
                ArtosCoreBridge.nativeMigrateLegacyBudget(
                        dbPath,
                        now.get(Calendar.MONTH) + 1,
                        now.get(Calendar.YEAR),
                        legacyAmount
                );
            }
        }
        prefs.edit().putBoolean(KEY_MIGRATED, true).apply();
    }

    public ArtosModels.BudgetSummary getBudgetSummary(int month, int year) {
        String raw = ArtosCoreBridge.nativeGetBudgetSummary(dbPath, month, year);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject d = root.getJSONObject("data");
                return new ArtosModels.BudgetSummary(
                        d.optInt("month", month),
                        d.optInt("year", year),
                        d.optLong("target_budget", 5_000_000L),
                        d.optLong("used_amount", 0L),
                        d.optLong("remaining_budget", 5_000_000L),
                        d.optDouble("used_percentage", 0.0),
                        d.optInt("progress_percent", 0),
                        d.optString("status", "safe")
                );
            }
        } catch (JSONException ignored) {
        }
        return new ArtosModels.BudgetSummary(month, year, 5_000_000L, 0L, 5_000_000L, 0.0, 0, "safe");
    }

    public boolean setBudget(int month, int year, long amount) {
        String raw = ArtosCoreBridge.nativeSetBudget(dbPath, month, year, amount);
        try {
            return new JSONObject(raw).optBoolean("ok", false);
        } catch (JSONException e) {
            return false;
        }
    }

    public List<ArtosModels.CategoryBudgetItem> getCategoryBudgets(int month, int year) {
        List<ArtosModels.CategoryBudgetItem> result = new ArrayList<>();
        String raw = ArtosCoreBridge.nativeGetCategoryBudgets(dbPath, month, year);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONArray arr = root.getJSONArray("data");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    result.add(new ArtosModels.CategoryBudgetItem(
                            o.optLong("id", 0L),
                            o.optInt("month", month),
                            o.optInt("year", year),
                            o.optString("category", "Lainnya"),
                            o.optLong("target_budget", 0L),
                            o.optLong("used_amount", 0L),
                            o.optLong("remaining_budget", 0L),
                            o.optDouble("used_percentage", 0.0),
                            o.optInt("progress_percent", 0),
                            o.optString("status", "safe")
                    ));
                }
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public boolean setCategoryBudget(int month, int year, String category, long amount) {
        String raw = ArtosCoreBridge.nativeSetCategoryBudget(
                dbPath,
                month,
                year,
                category == null ? "" : category,
                amount
        );
        try {
            return new JSONObject(raw).optBoolean("ok", false);
        } catch (JSONException e) {
            return false;
        }
    }

    public boolean deleteCategoryBudget(long id) {
        String raw = ArtosCoreBridge.nativeDeleteCategoryBudget(dbPath, id);
        try {
            JSONObject obj = new JSONObject(raw);
            return obj.optBoolean("ok", false) && obj.optBoolean("data", false);
        } catch (JSONException e) {
            return false;
        }
    }
}
