package com.forgefit.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ForgeFit identity: deep charcoal ground, lime signal colour,
// teal as the quiet second voice, warm amber only for streaks and
// finishers. One accent does the talking; the rest is depth:
// layered surface containers instead of flat cards on flat ground.
val Accent = Color(0xFFA3E635)
val AccentDeep = Color(0xFF65A30D)
val AccentDark = Color(0xFF365314)
val Ink = Color(0xFF0D1114)
val CardDark = Color(0xFF161D23)
val CardLight = Color(0xFFF1F5EA)

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    primaryContainer = Color(0xFF334D16),
    onPrimaryContainer = Color(0xFFE2F7B8),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Ink,
    secondaryContainer = Color(0xFF123B38),
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Ink,
    tertiaryContainer = Color(0xFF453008),
    onTertiaryContainer = Color(0xFFFDE68A),
    background = Color(0xFF0B0F12),
    onBackground = Color(0xFFF2F5EC),
    surface = CardDark,
    onSurface = Color(0xFFF2F5EC),
    surfaceVariant = Color(0xFF202B35),
    onSurfaceVariant = Color(0xFFAEB9C4),
    surfaceContainerLowest = Color(0xFF080C0F),
    surfaceContainerLow = Color(0xFF11171D),
    surfaceContainer = Color(0xFF18212A),
    surfaceContainerHigh = Color(0xFF1F2A34),
    surfaceContainerHighest = Color(0xFF27343F),
    outline = Color(0xFF3A4754),
    outlineVariant = Color(0xFF26313C),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4D7C0F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCF2B4),
    onPrimaryContainer = Color(0xFF2F4A0C),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFF7F9F2),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE6EDD8),
    onSurfaceVariant = Color(0xFF4B5563),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CardLight,
    surfaceContainer = Color(0xFFE9F0DC),
    surfaceContainerHigh = Color(0xFFE0EACB),
    surfaceContainerHighest = Color(0xFFD5E3BC),
    outline = Color(0xFFB7C4A3),
    outlineVariant = Color(0xFFDCE5CB),
)

private val ForgeShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// No letterSpacing anywhere: it breaks Persian letter joining.
private val ForgeType = Typography(
    displaySmall = TextStyle(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.ExtraBold),
    headlineLarge = TextStyle(fontSize = 33.sp, lineHeight = 42.sp, fontWeight = FontWeight.ExtraBold),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 37.sp, fontWeight = FontWeight.ExtraBold),
    headlineSmall = TextStyle(fontSize = 23.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.5.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 14.5.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun ForgeFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = ForgeType,
        shapes = ForgeShapes,
        content = content,
    )
}

/** Persian digits for numbers shown in the UI. */
fun faNum(n: Number): String {
    val s = if (n is Double && n % 1.0 == 0.0) n.toLong().toString() else n.toString()
    return s.map { c -> if (c in '0'..'9') '۰' + (c - '0') else if (c == '.') '٫' else c }
        .joinToString("")
}
