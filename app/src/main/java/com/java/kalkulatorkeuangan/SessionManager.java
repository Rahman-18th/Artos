package com.java.kalkulatorkeuangan;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "KalkulatorKeuangan";

    private static final String KEY_USERNAME = "USERNAME";
    private static final String KEY_PASSWORD = "PASSWORD";
    private static final String KEY_LOGIN = "IS_LOGIN";

    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    // Simpan akun pertama kali
    public void saveUser(String username, String password) {
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_PASSWORD, password);
        editor.apply();
    }

    // Login berhasil
    public void login() {
        editor.putBoolean(KEY_LOGIN, true);
        editor.apply();
    }

    // Logout
    public void logout() {
        editor.clear();
        editor.apply();
    }

    // Apakah user sedang login?
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_LOGIN, false);
    }

    // Apakah akun sudah pernah dibuat?
    public boolean isUserRegistered() {
        return preferences.contains(KEY_USERNAME);
    }

    // Cek username dan password
    public boolean checkLogin(String username, String password) {

        String savedUser = preferences.getString(KEY_USERNAME, "");
        String savedPass = preferences.getString(KEY_PASSWORD, "");

        return username.equals(savedUser) &&
                password.equals(savedPass);
    }

    public String getUsername() {
        return preferences.getString(KEY_USERNAME, "");
    }

}