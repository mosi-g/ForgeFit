package com.forgefit.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Accent = Color(0xFFA3E635)
val AccentDark = Color(0xFF365314)
val Ink = Color(0xFF101418)
val CardDark = Color(0xFF1A2027)
val CardLight = Color(0xFFF4F6F0)

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    secondary = Color(0xFF7DD3FC),
    background = Ink,
    onBackground = Color(0xFFF2F5EC),
    surface = CardDark,
    onSurface = Color(0xFFF2F5EC),
    surfaceVariant = Color(0xFF242C35),
    onSurfaceVariant = Color(0xFFB9C2CC),
    outline = Color(0xFF39434E),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4D7C0F),
    onPrimary = Color.White,
    secondary = Color(0xFF0369A1),
    background = Color(0xFFFAFBF7),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = CardLight,
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFD4D9CE),
)

@Composable
fun ForgeFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}

/** Persian digits for numbers shown in the UI. */
fun faNum(n: Number): String {
    val s = if (n is Double && n % 1.0 == 0.0) n.toLong().toString() else n.toString()
    return s.map { c -> if (c in '0'..'9') '۰' + (c - '0') else if (c == '.') '٫' else c }
        .joinToString("")
}
