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
import com.java.kalkulatorkeuangan.core.AppPreferences
import com.java.kalkulatorkeuangan.core.ProfileRepository
import com.java.kalkulatorkeuangan.ui.components.finishDetailScreen
import com.java.kalkulatorkeuangan.ui.components.installBackAnimation
import com.java.kalkulatorkeuangan.ui.i18n.dictionaryForCode
import com.java.kalkulatorkeuangan.ui.settings.SettingsScreen
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val profileRepository = ProfileRepository(this)
        val session = SessionManager(this)
        AppPreferences.ensureInitialized(this)
        installBackAnimation(isModal = false)

        setContent {
            ArtosTheme {
                var profile by remember { mutableStateOf(profileRepository.getProfile()) }

                SettingsScreen(
                    profile = profile,
                    currentThemeMode = AppPreferences.themeMode,
                    currentLanguageCode = AppPreferences.languageCode,
                    onBack = { finishDetailScreen() },
                    onPickAvatar = { uri ->
                        val newPath = profileRepository.saveAvatarFromUri(uri, profile.avatarPath)
                        profile = profileRepository.updateProfile(
                            profile.fullName,
                            profile.email,
                            profile.phone,
                            profile.occupation,
                            profile.bio,
                            newPath
                        )
                    },
                    onSaveProfile = { fullName, occupation, email, phone, bio ->
                        profile = profileRepository.updateProfile(
                            fullName,
                            email,
                            phone,
                            occupation,
                            bio,
                            profile.avatarPath
                        )
                        val msg = dictionaryForCode(AppPreferences.languageCode).profileSavedToast
                        Toast.makeText(this@SettingsActivity, msg, Toast.LENGTH_SHORT).show()
                    },
                    onChangeThemeMode = { mode ->
                        AppPreferences.updateThemeMode(this@SettingsActivity, mode)
                    },
                    onChangeLanguage = { code ->
                        AppPreferences.updateLanguage(this@SettingsActivity, code)
                    },
                    onConfirmLogout = {
                        session.logout()
                        val intent = Intent(this@SettingsActivity, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}
