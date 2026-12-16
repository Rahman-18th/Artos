package com.java.kalkulatorkeuangan.core;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

public class AuthRepository {
    private static final String LEGACY_PREF_NAME = "KalkulatorKeuangan";
    private static final String LEGACY_KEY_USERNAME = "USERNAME";
    private static final String LEGACY_KEY_PASSWORD = "PASSWORD";
    private static final String LEGACY_KEY_LOGIN = "IS_LOGIN";

    private final String dbPath;

    public AuthRepository(Context context) {
        Context appContext = context.getApplicationContext();
        this.dbPath = ArtosCoreBridge.getDatabasePath(appContext);
        ArtosCoreBridge.nativeInitDb(dbPath);
        migrateLegacyCredentialsIfNeeded(appContext);
    }

    private void migrateLegacyCredentialsIfNeeded(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(LEGACY_PREF_NAME, Context.MODE_PRIVATE);
        if (!prefs.contains(LEGACY_KEY_USERNAME) || !prefs.contains(LEGACY_KEY_PASSWORD)) {
            return;
        }

        String legacyUser = prefs.getString(LEGACY_KEY_USERNAME, "");
        String legacyPass = prefs.getString(LEGACY_KEY_PASSWORD, "");
        boolean wasLoggedIn = prefs.getBoolean(LEGACY_KEY_LOGIN, false);

        if (legacyUser != null && !legacyUser.trim().isEmpty()
                && legacyPass != null && !legacyPass.trim().isEmpty()) {
            String raw = ArtosCoreBridge.nativeMigrateLegacyUser(
                    dbPath,
                    legacyUser,
                    legacyPass,
                    wasLoggedIn
            );
            try {
                if (new JSONObject(raw).optBoolean("ok", false)) {
                    // Remove legacy plain-text password immediately after hashing into SQLite
                    prefs.edit().clear().apply();
                }
            } catch (JSONException ignored) {
            }
        }
    }

    public ArtosModels.AuthSession getSession() {
        String raw = ArtosCoreBridge.nativeGetAuthSession(dbPath);
        return parseSession(raw);
    }

    public ArtosModels.AuthActionResult register(String username, String password) {
        String raw = ArtosCoreBridge.nativeRegisterUser(
                dbPath,
                username == null ? "" : username,
                password == null ? "" : password
        );
        return parseActionResult(raw);
    }

    public ArtosModels.AuthActionResult login(String username, String password) {
        String raw = ArtosCoreBridge.nativeLoginUser(
                dbPath,
                username == null ? "" : username,
                password == null ? "" : password
        );
        return parseActionResult(raw);
    }

    public ArtosModels.AuthSession logout() {
        String raw = ArtosCoreBridge.nativeLogoutSession(dbPath);
        return parseSession(raw);
    }

    private ArtosModels.AuthSession parseSession(String raw) {
        try {
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject d = root.getJSONObject("data");
                return new ArtosModels.AuthSession(
                        d.optBoolean("is_registered", false),
                        d.optBoolean("is_logged_in", false),
                        d.optString("username", "")
                );
            }
        } catch (JSONException ignored) {
        }
        return new ArtosModels.AuthSession(false, false, "");
    }

    private ArtosModels.AuthActionResult parseActionResult(String raw) {
        try {
            JSONObject root = new JSONObject(raw);
            boolean ok = root.optBoolean("ok", false);
            if (ok && !root.isNull("data")) {
                JSONObject d = root.getJSONObject("data");
                ArtosModels.AuthSession session = new ArtosModels.AuthSession(
                        d.optBoolean("is_registered", false),
                        d.optBoolean("is_logged_in", false),
                        d.optString("username", "")
                );
                return new ArtosModels.AuthActionResult(true, session, "");
            }
            return new ArtosModels.AuthActionResult(
                    false,
                    null,
                    root.optString("error", "Terjadi kesalahan autentikasi")
            );
        } catch (JSONException e) {
            return new ArtosModels.AuthActionResult(false, null, "Gagal membaca respons autentikasi");
        }
    }
}
