package com.java.kalkulatorkeuangan.core;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class RecurringRepository {
    private final String dbPath;

    public RecurringRepository(Context context) {
        this.dbPath = ArtosCoreBridge.getDatabasePath(context);
        ArtosCoreBridge.nativeInitDb(dbPath);
    }

    public List<ArtosModels.RecurringTransaction> getRecurringTransactions() {
        List<ArtosModels.RecurringTransaction> list = new ArrayList<>();
        String raw = ArtosCoreBridge.nativeGetRecurringTransactions(dbPath);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONArray arr = root.getJSONArray("data");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    list.add(new ArtosModels.RecurringTransaction(
                            o.optLong("id", 0L),
                            o.optString("type", "Pengeluaran"),
                            o.optLong("amount", 0L),
                            o.optString("category", "Lainnya"),
                            o.optString("note", ""),
                            o.optLong("wallet_id", 1L),
                            o.optString("frequency", "monthly"),
                            o.optString("next_due_date", ""),
                            o.optBoolean("is_active", true)
                    ));
                }
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public ArtosModels.ActionResult createRecurring(
            String type,
            long amount,
            String category,
            String note,
            long walletId,
            String frequency,
            String nextDueDateIso
    ) {
        String raw = ArtosCoreBridge.nativeCreateRecurringTransaction(
                dbPath,
                type == null ? "Pengeluaran" : type,
                amount,
                category == null ? "Lainnya" : category,
                note == null ? "" : note,
                walletId,
                frequency == null ? "monthly" : frequency,
                nextDueDateIso == null ? "" : nextDueDateIso
        );
        return parseAction(raw);
    }

    public ArtosModels.ActionResult toggleRecurring(long id, boolean isActive) {
        String raw = ArtosCoreBridge.nativeToggleRecurringTransaction(dbPath, id, isActive);
        return parseAction(raw);
    }

    public ArtosModels.ActionResult deleteRecurring(long id) {
        String raw = ArtosCoreBridge.nativeDeleteRecurringTransaction(dbPath, id);
        return parseAction(raw);
    }

    public int processDueRecurring(String todayIso) {
        String raw = ArtosCoreBridge.nativeProcessDueRecurringTransactions(
                dbPath,
                todayIso == null ? "" : todayIso
        );
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false)) {
                return root.optInt("data", 0);
            }
        } catch (JSONException ignored) {
        }
        return 0;
    }

    private ArtosModels.ActionResult parseAction(String raw) {
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false)) {
                return new ArtosModels.ActionResult(true, "");
            }
            return new ArtosModels.ActionResult(
                    false,
                    root.optString("error", "Operasi transaksi berulang gagal")
            );
        } catch (JSONException e) {
            return new ArtosModels.ActionResult(false, "Gagal membaca respons transaksi berulang");
        }
    }
}
