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
// teal as the quiet second voice. One accent does the talking.
val Accent = Color(0xFFA3E635)
val AccentDeep = Color(0xFF65A30D)
val AccentDark = Color(0xFF365314)
val Ink = Color(0xFF0D1114)
val CardDark = Color(0xFF161D23)
val CardLight = Color(0xFFF1F5EA)

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    primaryContainer = Color(0xFF2A3D12),
    onPrimaryContainer = Color(0xFFD9F99D),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Ink,
    background = Ink,
    onBackground = Color(0xFFF2F5EC),
    surface = CardDark,
    onSurface = Color(0xFFF2F5EC),
    surfaceVariant = Color(0xFF202932),
    onSurfaceVariant = Color(0xFFAEB9C4),
    outline = Color(0xFF333F4A),
    outlineVariant = Color(0xFF232D36),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4D7C0F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFECFCCB),
    onPrimaryContainer = Color(0xFF365314),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    background = Color(0xFFFAFBF7),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = CardLight,
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFC9D2BE),
    outlineVariant = Color(0xFFE2E8D8),
)

private val ForgeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val ForgeType = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold),
    headlineMedium = TextStyle(fontSize = 27.sp, lineHeight = 35.sp, fontWeight = FontWeight.ExtraBold),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium),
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
