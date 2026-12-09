package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.AccentTheme

@Immutable
data class ObsidianExtendedColors(
    val pureBlackBackground: Boolean,
    val batterySaverActive: Boolean,
    val accent: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val hairlineBorder: Color,
    val emerald: Color,
    val amber: Color,
    val crimson: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color
)

val LocalObsidianColors = staticCompositionLocalOf {
    ObsidianExtendedColors(
        pureBlackBackground = true,
        batterySaverActive = false,
        accent = IosBlue,
        glassSurface = DarkGlassSurface,
        glassElevated = DarkGlassElevated,
        hairlineBorder = HairlineBorder,
        emerald = IosEmerald,
        amber = IosAmber,
        crimson = IosCrimson,
        textPrimary = TextPrimary,
        textSecondary = TextSecondary,
        textTertiary = TextTertiary
    )
}

@Composable
fun ObsidianOSTheme(
    accentTheme: AccentTheme = AccentTheme.ELECTRIC_BLUE,
    batterySaverActive: Boolean = false,
    pureBlackBackground: Boolean = true,
    content: @Composable () -> Unit
) {
    val rawAccent = when (accentTheme) {
        AccentTheme.ELECTRIC_BLUE -> if (batterySaverActive) IosBlueDim else IosBlue
        AccentTheme.EMERALD -> if (batterySaverActive) IosEmeraldDim else IosEmerald
        AccentTheme.AMBER -> if (batterySaverActive) IosAmberDim else IosAmber
        AccentTheme.INDIGO -> if (batterySaverActive) Color(0xFF4341A8) else IosIndigo
        AccentTheme.CRIMSON -> if (batterySaverActive) Color(0xFFB32E27) else IosCrimson
    }

    val colorScheme = darkColorScheme(
        primary = rawAccent,
        onPrimary = Color.White,
        secondary = if (batterySaverActive) IosEmeraldDim else IosEmerald,
        onSecondary = Color.Black,
        tertiary = if (batterySaverActive) IosAmberDim else IosAmber,
        background = if (pureBlackBackground || batterySaverActive) PitchBlack else DeepObsidian,
        onBackground = TextPrimary,
        surface = DarkCardSolid,
        onSurface = TextPrimary,
        surfaceVariant = DarkGlassElevated,
        onSurfaceVariant = TextSecondary,
        outline = HairlineBorder,
        error = IosCrimson
    )

    val extendedColors = ObsidianExtendedColors(
        pureBlackBackground = pureBlackBackground || batterySaverActive,
        batterySaverActive = batterySaverActive,
        accent = rawAccent,
        glassSurface = if (batterySaverActive) Color(0xFA0E0E12) else DarkGlassSurface,
        glassElevated = if (batterySaverActive) Color(0xFA16161C) else DarkGlassElevated,
        hairlineBorder = if (batterySaverActive) HairlineSubtle else HairlineBorder,
        emerald = if (batterySaverActive) IosEmeraldDim else IosEmerald,
        amber = if (batterySaverActive) IosAmberDim else IosAmber,
        crimson = IosCrimson,
        textPrimary = TextPrimary,
        textSecondary = TextSecondary,
        textTertiary = TextTertiary
    )

    CompositionLocalProvider(LocalObsidianColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ObsidianTypography,
            content = content
        )
    }
}
