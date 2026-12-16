package com.java.kalkulatorkeuangan

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.java.kalkulatorkeuangan.ui.auth.LoginScreen
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme

class MainActivity : AppCompatActivity() {

    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        if (session.isLoggedIn) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        val registered = session.isUserRegistered

        setContent {
            ArtosTheme {
                var errorMessage by remember { mutableStateOf<String?>(null) }

                LoginScreen(
                    isRegistered = registered,
                    errorMessage = errorMessage,
                    onSubmit = { username, password ->
                        if (username.isEmpty() || password.isEmpty()) {
                            errorMessage = "Masukkan Username dan Password"
                            return@LoginScreen
                        }

                        if (!session.isUserRegistered) {
                            val result = session.register(username, password)
                            if (!result.success) {
                                errorMessage = result.errorMessage
                                return@LoginScreen
                            }
                            Toast.makeText(this@MainActivity, "Akun berhasil dibuat", Toast.LENGTH_SHORT).show()
                        } else {
                            val result = session.login(username, password)
                            if (!result.success) {
                                errorMessage = result.errorMessage.ifEmpty { "Username atau Password salah" }
                                return@LoginScreen
                            }
                        }

                        startActivity(Intent(this@MainActivity, HomeActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}
