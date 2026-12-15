package io.github.tott0g.blueducky.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * BlueDucky palette — a single blue signal on near-black, with a warm "duck" amber
 * reserved for the execute action. Deliberately few colors; the UI stays quiet so the
 * script editor and the one live action are what the eye lands on.
 */
object Duck {
    val Ink = Color(0xFF0C0E11)        // app background
    val Surface = Color(0xFF14171C)    // cards
    val SurfaceHi = Color(0xFF1B1F26)  // inset / editor
    val Line = Color(0xFF262C35)       // hairlines, outlines
    val Blue = Color(0xFF5BB8FF)       // primary signal
    val BlueDim = Color(0xFF2A4256)    // primary container
    val Amber = Color(0xFFFFC24B)      // the duck — execute only
    val AmberDim = Color(0xFF4A3A1C)
    val Green = Color(0xFF59E39A)      // connected
    val Red = Color(0xFFFF6B6B)        // error
    val Text = Color(0xFFE7EBF0)
    val Muted = Color(0xFF8A94A3)
    val Faint = Color(0xFF7B8594)
}

private val DuckColors = darkColorScheme(
    primary = Duck.Blue,
    onPrimary = Duck.Ink,
    primaryContainer = Duck.BlueDim,
    onPrimaryContainer = Duck.Text,
    secondary = Duck.Blue,
    onSecondary = Duck.Ink,
    tertiary = Duck.Amber,
    onTertiary = Duck.Ink,
    tertiaryContainer = Duck.AmberDim,
    onTertiaryContainer = Duck.Amber,
    background = Duck.Ink,
    onBackground = Duck.Text,
    surface = Duck.Surface,
    onSurface = Duck.Text,
    surfaceVariant = Duck.SurfaceHi,
    onSurfaceVariant = Duck.Muted,
    outline = Duck.Line,
    outlineVariant = Duck.Line,
    error = Duck.Red,
    onError = Duck.Ink,
)

@Composable
fun BlueDuckyTheme(content: @Composable () -> Unit) {
    // Always dark by contract; isSystemInDarkTheme referenced only to stay honest to the platform.
    @Suppress("UNUSED_VARIABLE") val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = DuckColors,
        typography = Typography(),
        content = content,
    )
}
