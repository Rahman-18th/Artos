package com.java.kalkulatorkeuangan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.java.kalkulatorkeuangan.R
import com.java.kalkulatorkeuangan.core.AppPreferences
import com.java.kalkulatorkeuangan.ui.i18n.LocalArtosStrings
import com.java.kalkulatorkeuangan.ui.i18n.dictionaryForCode

data class ArtosColorPalette(
    val isDark: Boolean,
    val background: Color,
    val cardSurface: Color,
    val border: Color,
    val primaryGreen: Color,
    val primaryGreenDark: Color,
    val softGreen: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val dangerRed: Color,
    val softRed: Color,
    val progressOrange: Color,
    val progressTrack: Color
)

private val LightArtosPalette = ArtosColorPalette(
    isDark = false,
    background = Color(0xFFFFFDF7),
    cardSurface = Color(0xFFFFFFFF),
    border = Color(0xFFEDEDE8),
    primaryGreen = Color(0xFF306D29),
    primaryGreenDark = Color(0xFF23521E),
    softGreen = Color(0xFFD8EFD4),
    textPrimary = Color(0xFF262A24),
    textSecondary = Color(0xFF666666),
    textMuted = Color(0xFF8A8F83),
    dangerRed = Color(0xFFB3261E),
    softRed = Color(0xFFFFDAD6),
    progressOrange = Color(0xFFFFA43C),
    progressTrack = Color(0xFFD9D9D9)
)

private val DarkArtosPalette = ArtosColorPalette(
    isDark = true,
    background = Color(0xFF111510),
    cardSurface = Color(0xFF1B211A),
    border = Color(0xFF2B3329),
    primaryGreen = Color(0xFF56B84C),
    primaryGreenDark = Color(0xFF2E6E27),
    softGreen = Color(0xFF223A20),
    textPrimary = Color(0xFFECEFE9),
    textSecondary = Color(0xFFB7BEB3),
    textMuted = Color(0xFF8A9286),
    dangerRed = Color(0xFFFF6B60),
    softRed = Color(0xFF42201E),
    progressOrange = Color(0xFFFFB259),
    progressTrack = Color(0xFF2F372E)
)

val LocalArtosColors = staticCompositionLocalOf { LightArtosPalette }

object ArtosColors {
    val IsDark: Boolean
        @Composable get() = LocalArtosColors.current.isDark
    val Background: Color
        @Composable get() = LocalArtosColors.current.background
    val CardSurface: Color
        @Composable get() = LocalArtosColors.current.cardSurface
    val Border: Color
        @Composable get() = LocalArtosColors.current.border
    val PrimaryGreen: Color
        @Composable get() = LocalArtosColors.current.primaryGreen
    val PrimaryGreenDark: Color
        @Composable get() = LocalArtosColors.current.primaryGreenDark
    val SoftGreen: Color
        @Composable get() = LocalArtosColors.current.softGreen
    val TextPrimary: Color
        @Composable get() = LocalArtosColors.current.textPrimary
    val TextSecondary: Color
        @Composable get() = LocalArtosColors.current.textSecondary
    val TextMuted: Color
        @Composable get() = LocalArtosColors.current.textMuted
    val DangerRed: Color
        @Composable get() = LocalArtosColors.current.dangerRed
    val SoftRed: Color
        @Composable get() = LocalArtosColors.current.softRed
    val ProgressOrange: Color
        @Composable get() = LocalArtosColors.current.progressOrange
    val ProgressTrack: Color
        @Composable get() = LocalArtosColors.current.progressTrack
}

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

val RobotoNumbers = FontFamily(
    Font(R.font.roboto_regular, FontWeight.Normal),
    Font(R.font.roboto_medium, FontWeight.Medium),
    Font(R.font.roboto_bold, FontWeight.Bold),
)

private val ArtosLightColorScheme = lightColorScheme(
    primary = LightArtosPalette.primaryGreen,
    onPrimary = Color.White,
    background = LightArtosPalette.background,
    onBackground = LightArtosPalette.textPrimary,
    surface = LightArtosPalette.cardSurface,
    onSurface = LightArtosPalette.textPrimary,
    outline = LightArtosPalette.border,
    error = LightArtosPalette.dangerRed,
)

private val ArtosDarkColorScheme = darkColorScheme(
    primary = DarkArtosPalette.primaryGreen,
    onPrimary = Color(0xFF0A1F08),
    background = DarkArtosPalette.background,
    onBackground = DarkArtosPalette.textPrimary,
    surface = DarkArtosPalette.cardSurface,
    onSurface = DarkArtosPalette.textPrimary,
    outline = DarkArtosPalette.border,
    error = DarkArtosPalette.dangerRed,
)

private val ArtosTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = PlusJakartaSans),
        headlineMedium = base.headlineMedium.copy(fontFamily = PlusJakartaSans),
        titleLarge = base.titleLarge.copy(fontFamily = PlusJakartaSans),
        titleMedium = base.titleMedium.copy(fontFamily = PlusJakartaSans),
        bodyLarge = base.bodyLarge.copy(fontFamily = PlusJakartaSans),
        bodyMedium = base.bodyMedium.copy(fontFamily = PlusJakartaSans),
        labelMedium = base.labelMedium.copy(fontFamily = PlusJakartaSans),
        labelSmall = base.labelSmall.copy(fontFamily = PlusJakartaSans),
    )
}

@Composable
fun ArtosTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    AppPreferences.ensureInitialized(context)

    val systemDark = isSystemInDarkTheme()
    val useDark = when (AppPreferences.themeMode) {
        AppPreferences.THEME_DARK -> true
        AppPreferences.THEME_SYSTEM -> systemDark
        else -> false
    }

    val palette = if (useDark) DarkArtosPalette else LightArtosPalette
    val dictionary = dictionaryForCode(AppPreferences.languageCode)

    CompositionLocalProvider(
        LocalArtosColors provides palette,
        LocalArtosStrings provides dictionary
    ) {
        MaterialTheme(
            colorScheme = if (useDark) ArtosDarkColorScheme else ArtosLightColorScheme,
            typography = ArtosTypography,
            content = content
        )
    }
}
