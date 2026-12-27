package com.voyago.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val NavyDeep = Color(0xFF0D1B3E)
val RoyalBlue = Color(0xFF2563EB)
val SkyAccent = Color(0xFF38BDF8)
val SunsetGold = Color(0xFFF59E0B)
val GoldContainer = Color(0xFFFEF3C7)
val EmeraldDeal = Color(0xFF059669)
val SoftBg = Color(0xFFF5F7FB)
val CardWhite = Color(0xFFFFFFFF)
val BorderLight = Color(0xFFE2E8F0)
val TextDark = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)

private val LightPalette = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = NavyDeep,
    secondary = SunsetGold,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = GoldContainer,
    onSecondaryContainer = Color(0xFF78350F),
    background = SoftBg,
    onBackground = TextDark,
    surface = CardWhite,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFEDF2F7),
    onSurfaceVariant = TextMuted,
    outline = BorderLight
)

private val DarkPalette = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B1F4D),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = GoldContainer,
    background = Color(0xFF080E1E),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111932),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1B2647),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF28375F)
)

private val VoyagoTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 15.5.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 13.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.5.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun VoyagoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkPalette else LightPalette,
        typography = VoyagoTypography,
        content = content
    )
}
