package com.java.kalkulatorkeuangan.core;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SavingGoalRepository {
    private final String dbPath;

    public SavingGoalRepository(Context context) {
        this.dbPath = ArtosCoreBridge.getDatabasePath(context);
        ArtosCoreBridge.nativeInitDb(dbPath);
    }

    public List<ArtosModels.SavingGoal> getSavingGoals() {
        List<ArtosModels.SavingGoal> list = new ArrayList<>();
        String raw = ArtosCoreBridge.nativeGetSavingGoals(dbPath);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONArray arr = root.getJSONArray("data");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    list.add(new ArtosModels.SavingGoal(
                            o.optLong("id", 0L),
                            o.optString("name", ""),
                            o.optLong("target_amount", 0L),
                            o.optLong("current_amount", 0L),
                            o.optLong("remaining_amount", 0L),
                            o.optInt("progress_percent", 0),
                            o.optString("target_date", ""),
                            o.optBoolean("is_completed", false)
                    ));
                }
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public ArtosModels.ActionResult createSavingGoal(String name, long targetAmount, String targetDate) {
        String raw = ArtosCoreBridge.nativeCreateSavingGoal(
                dbPath,
                name == null ? "" : name,
                targetAmount,
                targetDate == null ? "" : targetDate
        );
        return parseAction(raw);
    }

    public ArtosModels.ActionResult depositToGoal(long goalId, long amount, String note, String isoDate) {
        String raw = ArtosCoreBridge.nativeDepositToGoal(
                dbPath,
                goalId,
                amount,
                note == null ? "" : note,
                isoDate == null ? "" : isoDate
        );
        return parseAction(raw);
    }

    public List<ArtosModels.GoalDeposit> getGoalDeposits(long goalId) {
        List<ArtosModels.GoalDeposit> list = new ArrayList<>();
        String raw = ArtosCoreBridge.nativeGetGoalDeposits(dbPath, goalId);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONArray arr = root.getJSONArray("data");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    list.add(new ArtosModels.GoalDeposit(
                            o.optLong("id", 0L),
                            o.optLong("goal_id", goalId),
                            o.optLong("amount", 0L),
                            o.optString("note", ""),
                            o.optString("date", "")
                    ));
                }
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public ArtosModels.ActionResult deleteSavingGoal(long goalId) {
        String raw = ArtosCoreBridge.nativeDeleteSavingGoal(dbPath, goalId);
        return parseAction(raw);
    }

    private ArtosModels.ActionResult parseAction(String raw) {
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false)) {
                return new ArtosModels.ActionResult(true, "");
            }
            return new ArtosModels.ActionResult(
                    false,
                    root.optString("error", "Operasi target tabungan gagal")
            );
        } catch (JSONException e) {
            return new ArtosModels.ActionResult(false, "Gagal membaca respons target tabungan");
        }
    }
}
