package com.java.kalkulatorkeuangan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inisialisasi SessionManager
        session = new SessionManager(this);

        // Kalau user sudah login, langsung ke Home
        if (session.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {

            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Validasi input
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this,
                        "Masukkan Username dan Password",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Kalau belum pernah bikin akun
            if (!session.isUserRegistered()) {

                session.saveUser(username, password);
                session.login();

                Toast.makeText(MainActivity.this,
                        "Akun berhasil dibuat",
                        Toast.LENGTH_SHORT).show();

            }
            // Kalau akun sudah ada
            else {

                if (!session.checkLogin(username, password)) {

                    Toast.makeText(MainActivity.this,
                            "Username atau Password salah",
                            Toast.LENGTH_SHORT).show();

                    return;
                }

                session.login();
            }

            etUsername.clearFocus();
            etPassword.clearFocus();
            hideKeyboard();

            startActivity(new Intent(MainActivity.this, HomeActivity.class));
            finish();

        });
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view == null) {
            view = getWindow().getDecorView();
        }

        InputMethodManager imm =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);

        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}