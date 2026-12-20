package com.shihab.mukti

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

/** Which palette the app follows. SYSTEM follows the phone's dark mode setting. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

// A mint / teal palette in the Material 3 tonal style, so light and dark both have
// matching surface containers, outlines and inverse colors.
private val LightColors = lightColorScheme(
    primary = Color(0xFF006A60),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9FF2E6),
    onPrimaryContainer = Color(0xFF00201C),
    inversePrimary = Color(0xFF82D5CA),
    secondary = Color(0xFF4A635F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE8E2),
    onSecondaryContainer = Color(0xFF06201C),
    tertiary = Color(0xFF456179),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCE5FF),
    onTertiaryContainer = Color(0xFF001E31),
    background = Color(0xFFF3FAF7),
    onBackground = Color(0xFF161D1C),
    surface = Color(0xFFF3FAF7),
    onSurface = Color(0xFF161D1C),
    surfaceVariant = Color(0xFFDAE5E1),
    onSurfaceVariant = Color(0xFF3F4947),
    surfaceTint = Color(0xFF006A60),
    inverseSurface = Color(0xFF2B3231),
    inverseOnSurface = Color(0xFFECF2F0),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF6F7976),
    outlineVariant = Color(0xFFBFC9C6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF3FAF7),
    surfaceDim = Color(0xFFD4DCD9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEDF5F1),
    surfaceContainer = Color(0xFFE7EFEB),
    surfaceContainerHigh = Color(0xFFE1E9E5),
    surfaceContainerHighest = Color(0xFFDBE3E0),
    primaryFixed = Color(0xFF9FF2E6),
    primaryFixedDim = Color(0xFF82D5CA),
    onPrimaryFixed = Color(0xFF00201C),
    onPrimaryFixedVariant = Color(0xFF005048),
    secondaryFixed = Color(0xFFCCE8E2),
    secondaryFixedDim = Color(0xFFB1CCC6),
    onSecondaryFixed = Color(0xFF06201C),
    onSecondaryFixedVariant = Color(0xFF334C48),
    tertiaryFixed = Color(0xFFCCE5FF),
    tertiaryFixedDim = Color(0xFFADCAE5),
    onTertiaryFixed = Color(0xFF001E31),
    onTertiaryFixedVariant = Color(0xFF2C4A62),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF82D5CA),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF005048),
    onPrimaryContainer = Color(0xFF9FF2E6),
    inversePrimary = Color(0xFF006A60),
    secondary = Color(0xFFB1CCC6),
    onSecondary = Color(0xFF1C3531),
    secondaryContainer = Color(0xFF334C48),
    onSecondaryContainer = Color(0xFFCCE8E2),
    tertiary = Color(0xFFADCAE5),
    onTertiary = Color(0xFF143249),
    tertiaryContainer = Color(0xFF2C4A62),
    onTertiaryContainer = Color(0xFFCCE5FF),
    background = Color(0xFF0D1514),
    onBackground = Color(0xFFDDE4E2),
    surface = Color(0xFF0D1514),
    onSurface = Color(0xFFDDE4E2),
    surfaceVariant = Color(0xFF3F4947),
    onSurfaceVariant = Color(0xFFBFC9C6),
    surfaceTint = Color(0xFF82D5CA),
    inverseSurface = Color(0xFFDDE4E2),
    inverseOnSurface = Color(0xFF2B3231),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF899391),
    outlineVariant = Color(0xFF3F4947),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF333B3A),
    surfaceDim = Color(0xFF0D1514),
    surfaceContainerLowest = Color(0xFF080F0E),
    surfaceContainerLow = Color(0xFF151D1C),
    surfaceContainer = Color(0xFF192120),
    surfaceContainerHigh = Color(0xFF232B2A),
    surfaceContainerHighest = Color(0xFF2E3635),
    primaryFixed = Color(0xFF9FF2E6),
    primaryFixedDim = Color(0xFF82D5CA),
    onPrimaryFixed = Color(0xFF00201C),
    onPrimaryFixedVariant = Color(0xFF005048),
    secondaryFixed = Color(0xFFCCE8E2),
    secondaryFixedDim = Color(0xFFB1CCC6),
    onSecondaryFixed = Color(0xFF06201C),
    onSecondaryFixedVariant = Color(0xFF334C48),
    tertiaryFixed = Color(0xFFCCE5FF),
    tertiaryFixedDim = Color(0xFFADCAE5),
    onTertiaryFixed = Color(0xFF001E31),
    onTertiaryFixedVariant = Color(0xFF2C4A62),
)

// Pure black for AMOLED panels: the page background drops to black while the container
// steps stay lifted enough that borderless tonal cards and the unchecked toggle segments
// still read as separate layers on top of it.
private fun amoledScheme(base: ColorScheme): ColorScheme {
    val black = Color.Black
    return base.copy(
        background = black,
        surface = black,
        surfaceDim = black,
        surfaceContainerLowest = black,
        surfaceContainerLow = lerp(base.surfaceContainerLow, black, 0.55f),
        surfaceContainer = lerp(base.surfaceContainer, black, 0.42f),
        surfaceContainerHigh = lerp(base.surfaceContainerHigh, black, 0.22f),
        surfaceContainerHighest = lerp(base.surfaceContainerHighest, black, 0.12f),
        surfaceBright = lerp(base.surfaceBright, black, 0.45f),
    )
}

@Composable
fun MuktiTheme(
    darkTheme: Boolean,
    dynamicColor: Boolean = false,
    amoledDark: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Palette source: the hand-picked mint scheme by default, or wallpaper-derived tonal
    // colors on Android 12+ when dynamic color is on. Pure black is only a dark-theme
    // refinement on top of whichever dark scheme was picked.
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    val colorScheme = if (darkTheme && amoledDark) amoledScheme(scheme) else scheme
    // Material 3 Expressive theme: keeps the palette but turns on the expressive motion
    // scheme (springs instead of tween curves) and the expressive shape scale, so every
    // component below inherits the M3E motion tokens.
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
