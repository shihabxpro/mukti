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

// Ink and sand: a deep slate-navy primary over warm paper surfaces, with a single clay
// tertiary for accents. Deliberately low-chroma so nothing shouts on a page, and warm rather
// than the cool blue-grey every Material default lands on. Container steps stay tonal so
// borderless cards read as separate layers in both themes.
private val LightColors = lightColorScheme(
    primary = Color(0xFF2C4A63),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E4F5),
    onPrimaryContainer = Color(0xFF0B2233),
    inversePrimary = Color(0xFFA9C8E2),
    secondary = Color(0xFF55636E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8E4EC),
    onSecondaryContainer = Color(0xFF121E27),
    tertiary = Color(0xFF8C5B3F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCC9),
    onTertiaryContainer = Color(0xFF34190A),
    background = Color(0xFFF8F5EF),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFF8F5EF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFDFE2E4),
    onSurfaceVariant = Color(0xFF44474A),
    surfaceTint = Color(0xFF2C4A63),
    inverseSurface = Color(0xFF2F3133),
    inverseOnSurface = Color(0xFFF1F0EB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF74777A),
    outlineVariant = Color(0xFFC4C7C9),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF8F5EF),
    surfaceDim = Color(0xFFD9D6D0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2EFE8),
    surfaceContainer = Color(0xFFECE9E2),
    surfaceContainerHigh = Color(0xFFE6E3DC),
    surfaceContainerHighest = Color(0xFFE0DDD6),
    primaryFixed = Color(0xFFD3E4F5),
    primaryFixedDim = Color(0xFFA9C8E2),
    onPrimaryFixed = Color(0xFF0B2233),
    onPrimaryFixedVariant = Color(0xFF2C4A63),
    secondaryFixed = Color(0xFFD8E4EC),
    secondaryFixedDim = Color(0xFFBCC8D0),
    onSecondaryFixed = Color(0xFF121E27),
    onSecondaryFixedVariant = Color(0xFF3D4A54),
    tertiaryFixed = Color(0xFFFFDCC9),
    tertiaryFixedDim = Color(0xFFF0BB9A),
    onTertiaryFixed = Color(0xFF34190A),
    onTertiaryFixedVariant = Color(0xFF6B3E25),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C8E2),
    onPrimary = Color(0xFF13344A),
    primaryContainer = Color(0xFF2C4A63),
    onPrimaryContainer = Color(0xFFD3E4F5),
    inversePrimary = Color(0xFF2C4A63),
    secondary = Color(0xFFBCC8D0),
    onSecondary = Color(0xFF26333C),
    secondaryContainer = Color(0xFF3D4A54),
    onSecondaryContainer = Color(0xFFD8E4EC),
    tertiary = Color(0xFFF0BB9A),
    onTertiary = Color(0xFF4E2713),
    tertiaryContainer = Color(0xFF6B3E25),
    onTertiaryContainer = Color(0xFFFFDCC9),
    background = Color(0xFF0F1214),
    onBackground = Color(0xFFE2E2DF),
    surface = Color(0xFF0F1214),
    onSurface = Color(0xFFE2E2DF),
    surfaceVariant = Color(0xFF44474A),
    onSurfaceVariant = Color(0xFFC4C7C9),
    surfaceTint = Color(0xFFA9C8E2),
    inverseSurface = Color(0xFFE2E2DF),
    inverseOnSurface = Color(0xFF2F3133),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8E9194),
    outlineVariant = Color(0xFF44474A),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF35393B),
    surfaceDim = Color(0xFF0F1214),
    surfaceContainerLowest = Color(0xFF0A0D0F),
    surfaceContainerLow = Color(0xFF171B1D),
    surfaceContainer = Color(0xFF1B1F21),
    surfaceContainerHigh = Color(0xFF262A2C),
    surfaceContainerHighest = Color(0xFF313537),
    primaryFixed = Color(0xFFD3E4F5),
    primaryFixedDim = Color(0xFFA9C8E2),
    onPrimaryFixed = Color(0xFF0B2233),
    onPrimaryFixedVariant = Color(0xFF2C4A63),
    secondaryFixed = Color(0xFFD8E4EC),
    secondaryFixedDim = Color(0xFFBCC8D0),
    onSecondaryFixed = Color(0xFF121E27),
    onSecondaryFixedVariant = Color(0xFF3D4A54),
    tertiaryFixed = Color(0xFFFFDCC9),
    tertiaryFixedDim = Color(0xFFF0BB9A),
    onTertiaryFixed = Color(0xFF34190A),
    onTertiaryFixedVariant = Color(0xFF6B3E25),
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
    // Palette source: the hand-picked ink-and-sand scheme by default, or wallpaper-derived
    // tonal colors on Android 12+ when dynamic color is on. Pure black is only a dark-theme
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
