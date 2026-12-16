package com.java.kalkulatorkeuangan.core;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class WalletRepository {
    private final String dbPath;

    public WalletRepository(Context context) {
        this.dbPath = ArtosCoreBridge.getDatabasePath(context);
        ArtosCoreBridge.nativeInitDb(dbPath);
    }

    public ArtosModels.WalletOverview getWalletOverview() {
        String raw = ArtosCoreBridge.nativeGetWalletOverview(dbPath);
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject data = root.getJSONObject("data");
                long totalAssets = data.optLong("total_assets", 0L);
                List<ArtosModels.Wallet> wallets = new ArrayList<>();
                JSONArray arr = data.optJSONArray("wallets");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject w = arr.getJSONObject(i);
                        wallets.add(new ArtosModels.Wallet(
                                w.optLong("id", 1L),
                                w.optString("name", "Tunai"),
                                w.optString("wallet_type", "Cash"),
                                w.optLong("initial_balance", 0L),
                                w.optLong("current_balance", 0L)
                        ));
                    }
                }
                return new ArtosModels.WalletOverview(totalAssets, wallets);
            }
        } catch (JSONException ignored) {
        }
        return new ArtosModels.WalletOverview(0L, new ArrayList<>());
    }

    public ArtosModels.ActionResult createWallet(String name, String walletType, long initialBalance) {
        String raw = ArtosCoreBridge.nativeCreateWallet(
                dbPath,
                name == null ? "" : name,
                walletType == null ? "Cash" : walletType,
                initialBalance
        );
        return parseAction(raw);
    }

    public ArtosModels.ActionResult updateWallet(long id, String name, String walletType, long initialBalance) {
        String raw = ArtosCoreBridge.nativeUpdateWallet(
                dbPath,
                id,
                name == null ? "" : name,
                walletType == null ? "Cash" : walletType,
                initialBalance
        );
        return parseAction(raw);
    }

    public ArtosModels.ActionResult deleteWallet(long id) {
        String raw = ArtosCoreBridge.nativeDeleteWallet(dbPath, id);
        return parseAction(raw);
    }

    public ArtosModels.ActionResult transferBetweenWallets(
            long sourceWalletId,
            long destinationWalletId,
            long amount,
            String note,
            String isoDate
    ) {
        String raw = ArtosCoreBridge.nativeTransferBetweenWallets(
                dbPath,
                sourceWalletId,
                destinationWalletId,
                amount,
                note == null ? "" : note,
                isoDate == null ? "" : isoDate
        );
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
                    root.optString("error", "Operasi wallet gagal")
            );
        } catch (JSONException e) {
            return new ArtosModels.ActionResult(false, "Gagal membaca respons wallet");
        }
    }
}
