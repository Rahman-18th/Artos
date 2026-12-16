package com.java.kalkulatorkeuangan;

import android.content.Context;

import com.java.kalkulatorkeuangan.core.ArtosModels;
import com.java.kalkulatorkeuangan.core.AuthRepository;

/**
 * Facade delegating authentication and session lifecycle to Rust-backed {@link AuthRepository}.
 * Passwords are never stored in plain text, and logout clears only the session state.
 */
public class SessionManager {

    private final AuthRepository authRepository;

    public SessionManager(Context context) {
        this.authRepository = new AuthRepository(context);
    }

    public ArtosModels.AuthActionResult register(String username, String password) {
        return authRepository.register(username, password);
    }

    public ArtosModels.AuthActionResult login(String username, String password) {
        return authRepository.login(username, password);
    }

    public void logout() {
        authRepository.logout();
    }

    public boolean isLoggedIn() {
        return authRepository.getSession().isLoggedIn;
    }

    public boolean isUserRegistered() {
        return authRepository.getSession().isRegistered;
    }

    public String getUsername() {
        return authRepository.getSession().username;
    }
}
