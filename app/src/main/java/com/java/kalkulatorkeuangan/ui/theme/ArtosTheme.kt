package com.java.kalkulatorkeuangan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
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
    val iconBoxSurface: Color,
    val border: Color,
    val primaryGreen: Color,
    val primaryGreenDark: Color,
    val onPrimary: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val softGreen: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val navInactive: Color,
    val dangerRed: Color,
    val softRed: Color,
    val progressOrange: Color,
    val progressTrack: Color
)

private val LightArtosPalette = ArtosColorPalette(
    isDark = false,
    background = Color(0xFFFFFDF7),
    cardSurface = Color(0xFFFFFFFF),
    iconBoxSurface = Color(0xFFF3F1E8),
    border = Color(0xFFE3E5DD),
    primaryGreen = Color(0xFF306D29),
    primaryGreenDark = Color(0xFF23521E),
    onPrimary = Color.White,
    heroStart = Color(0xFF306D29),
    heroEnd = Color(0xFF1F4B1A),
    softGreen = Color(0xFFD8EFD4),
    textPrimary = Color(0xFF222620),
    textSecondary = Color(0xFF535950),
    textMuted = Color(0xFF6F766B),
    navInactive = Color(0xFF525A4F),
    dangerRed = Color(0xFFB3261E),
    softRed = Color(0xFFFFDAD6),
    progressOrange = Color(0xFFFFA43C),
    progressTrack = Color(0xFFD9DDD6)
)

private val DarkArtosPalette = ArtosColorPalette(
    isDark = true,
    background = Color(0xFF0D130D),
    cardSurface = Color(0xFF182218),
    iconBoxSurface = Color(0xFF263526),
    border = Color(0xFF3D503C),
    primaryGreen = Color(0xFF6AE35E),
    primaryGreenDark = Color(0xFF2C6B25),
    onPrimary = Color(0xFF062004),
    heroStart = Color(0xFF2C6E25),
    heroEnd = Color(0xFF1B4517),
    softGreen = Color(0xFF233E21),
    textPrimary = Color(0xFFF7FAF6),
    textSecondary = Color(0xFFDCE5DA),
    textMuted = Color(0xFFBAC7B8),
    navInactive = Color(0xFFD5E0D3),
    dangerRed = Color(0xFFFF827A),
    softRed = Color(0xFF4C2220),
    progressOrange = Color(0xFFFFC16B),
    progressTrack = Color(0xFF354534)
)

val LocalArtosColors = staticCompositionLocalOf { LightArtosPalette }

object ArtosColors {
    val IsDark: Boolean
        @Composable get() = LocalArtosColors.current.isDark
    val Background: Color
        @Composable get() = LocalArtosColors.current.background
    val CardSurface: Color
        @Composable get() = LocalArtosColors.current.cardSurface
    val IconBoxSurface: Color
        @Composable get() = LocalArtosColors.current.iconBoxSurface
    val Border: Color
        @Composable get() = LocalArtosColors.current.border
    val PrimaryGreen: Color
        @Composable get() = LocalArtosColors.current.primaryGreen
    val PrimaryGreenDark: Color
        @Composable get() = LocalArtosColors.current.primaryGreenDark
    val OnPrimary: Color
        @Composable get() = LocalArtosColors.current.onPrimary
    val HeroStart: Color
        @Composable get() = LocalArtosColors.current.heroStart
    val HeroEnd: Color
        @Composable get() = LocalArtosColors.current.heroEnd
    val SoftGreen: Color
        @Composable get() = LocalArtosColors.current.softGreen
    val TextPrimary: Color
        @Composable get() = LocalArtosColors.current.textPrimary
    val TextSecondary: Color
        @Composable get() = LocalArtosColors.current.textSecondary
    val TextMuted: Color
        @Composable get() = LocalArtosColors.current.textMuted
    val NavInactive: Color
        @Composable get() = LocalArtosColors.current.navInactive
    val DangerRed: Color
        @Composable get() = LocalArtosColors.current.dangerRed
    val SoftRed: Color
        @Composable get() = LocalArtosColors.current.softRed
    val ProgressOrange: Color
        @Composable get() = LocalArtosColors.current.progressOrange
    val ProgressTrack: Color
        @Composable get() = LocalArtosColors.current.progressTrack
}

@Composable
fun artosTextFieldColors(
    containerColor: Color = ArtosColors.Background
): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ArtosColors.PrimaryGreen,
    unfocusedBorderColor = ArtosColors.Border,
    focusedContainerColor = containerColor,
    unfocusedContainerColor = containerColor,
    focusedTextColor = ArtosColors.TextPrimary,
    unfocusedTextColor = ArtosColors.TextPrimary,
    focusedLabelColor = ArtosColors.PrimaryGreen,
    unfocusedLabelColor = ArtosColors.TextSecondary,
    focusedPlaceholderColor = ArtosColors.TextMuted,
    unfocusedPlaceholderColor = ArtosColors.TextMuted,
    focusedPrefixColor = ArtosColors.TextPrimary,
    unfocusedPrefixColor = ArtosColors.TextPrimary,
    cursorColor = ArtosColors.PrimaryGreen
)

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
    onPrimary = LightArtosPalette.onPrimary,
    background = LightArtosPalette.background,
    onBackground = LightArtosPalette.textPrimary,
    surface = LightArtosPalette.cardSurface,
    onSurface = LightArtosPalette.textPrimary,
    onSurfaceVariant = LightArtosPalette.textSecondary,
    outline = LightArtosPalette.border,
    error = LightArtosPalette.dangerRed,
)

private val ArtosDarkColorScheme = darkColorScheme(
    primary = DarkArtosPalette.primaryGreen,
    onPrimary = DarkArtosPalette.onPrimary,
    background = DarkArtosPalette.background,
    onBackground = DarkArtosPalette.textPrimary,
    surface = DarkArtosPalette.cardSurface,
    onSurface = DarkArtosPalette.textPrimary,
    onSurfaceVariant = DarkArtosPalette.textSecondary,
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
