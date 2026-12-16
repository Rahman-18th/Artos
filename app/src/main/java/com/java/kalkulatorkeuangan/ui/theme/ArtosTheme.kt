package com.java.kalkulatorkeuangan.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.java.kalkulatorkeuangan.R

object ArtosColors {
    val Background = Color(0xFFFFFDF7)
    val CardSurface = Color(0xFFFFFFFF)
    val Border = Color(0xFFEDEDE8)
    val PrimaryGreen = Color(0xFF306D29)
    val PrimaryGreenDark = Color(0xFF23521E)
    val SoftGreen = Color(0xFFD8EFD4)
    val TextPrimary = Color(0xFF262A24)
    val TextSecondary = Color(0xFF666666)
    val TextMuted = Color(0xFF8A8F83)
    val DangerRed = Color(0xFFB3261E)
    val SoftRed = Color(0xFFFFDAD6)
    val ProgressOrange = Color(0xFFFFA43C)
    val ProgressTrack = Color(0xFFD9D9D9)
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
    primary = ArtosColors.PrimaryGreen,
    onPrimary = Color.White,
    background = ArtosColors.Background,
    onBackground = ArtosColors.TextPrimary,
    surface = ArtosColors.CardSurface,
    onSurface = ArtosColors.TextPrimary,
    outline = ArtosColors.Border,
    error = ArtosColors.DangerRed,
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
    MaterialTheme(
        colorScheme = ArtosLightColorScheme,
        typography = ArtosTypography,
        content = content
    )
}
