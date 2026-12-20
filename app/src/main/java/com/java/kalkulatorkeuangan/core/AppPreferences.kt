package com.java.kalkulatorkeuangan.core

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppPreferences {
    private const val PREF_NAME = "ArtosAppSettings"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_LANGUAGE = "language_code"

    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"
    const val THEME_SYSTEM = "system"

    const val LANG_ID = "id"
    const val LANG_EN = "en"
    const val LANG_JV = "jv"

    private var initialized = false

    var themeMode by mutableStateOf(THEME_LIGHT)
        private set

    var languageCode by mutableStateOf(LANG_ID)
        private set

    fun ensureInitialized(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        themeMode = prefs.getString(KEY_THEME_MODE, THEME_LIGHT) ?: THEME_LIGHT
        languageCode = prefs.getString(KEY_LANGUAGE, LANG_ID) ?: LANG_ID
        initialized = true
    }

    fun updateThemeMode(context: Context, mode: String) {
        val valid = when (mode) {
            THEME_DARK, THEME_SYSTEM, THEME_LIGHT -> mode
            else -> THEME_LIGHT
        }
        themeMode = valid
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, valid)
            .apply()
    }

    fun updateLanguage(context: Context, code: String) {
        val valid = when (code) {
            LANG_EN, LANG_JV, LANG_ID -> code
            else -> LANG_ID
        }
        languageCode = valid
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, valid)
            .apply()
    }
}
