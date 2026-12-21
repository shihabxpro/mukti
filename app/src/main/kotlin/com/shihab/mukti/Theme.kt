package com.shihab.mukti

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/** Which palette the app follows. SYSTEM follows the phone's dark mode setting. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

// Type: one single weight of "November Onest" everywhere. Its 206-glyph cmap covers Latin and
// every Bengali character the app's strings use (only the em dash falls through to the system),
// so both scripts come from the same file; heavier M3 styles get synthesized bold from it.
private val MuktiFontFamily = FontFamily(
    Font(R.font.onest),
)

// Onest ships one weight, so Material 3's Medium (500) "emphasized" styles draw with the same
// Regular face and read too light — most visible on top-bar titles and the hero heading. Bold
// (700) is the threshold where Compose synthesizes weight, so the emphasized headline and title
// styles are re-declared at 700; body and label styles keep their stock weight so hierarchy holds.
private val baseTypography = Typography(fontFamily = MuktiFontFamily)

private val MuktiTypography = Typography(
    fontFamily = MuktiFontFamily,
    displayLargeEmphasized = baseTypography.displayLargeEmphasized.copy(fontWeight = FontWeight.Bold),
    headlineLargeEmphasized = baseTypography.headlineLargeEmphasized.copy(fontWeight = FontWeight.Bold),
    headlineMediumEmphasized = baseTypography.headlineMediumEmphasized.copy(fontWeight = FontWeight.Bold),
    headlineSmallEmphasized = baseTypography.headlineSmallEmphasized.copy(fontWeight = FontWeight.Bold),
    titleLargeEmphasized = baseTypography.titleLargeEmphasized.copy(fontWeight = FontWeight.Bold),
    titleMediumEmphasized = baseTypography.titleMediumEmphasized.copy(fontWeight = FontWeight.Bold),
    titleSmallEmphasized = baseTypography.titleSmallEmphasized.copy(fontWeight = FontWeight.Bold),
)

// Moss and bone: a deep olive-green primary over warm parchment surfaces, with a single
// clay tertiary kept for small accents only. Deliberately low-chroma so nothing on screen
// pulls attention, and green rather than red or violet, which read as arousal cues. The
// container steps stay warm and tonal so borderless cards read as separate layers.
private val LightColors = lightColorScheme(
    primary = Color(0xFF47593F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E6CF),
    onPrimaryContainer = Color(0xFF16210F),
    inversePrimary = Color(0xFFB7CCA6),
    secondary = Color(0xFF5C6353),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDFE5D3),
    onSecondaryContainer = Color(0xFF191D14),
    tertiary = Color(0xFF8A5230),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCC7),
    onTertiaryContainer = Color(0xFF33190A),
    background = Color(0xFFFAF5EF),
    onBackground = Color(0xFF1F1B17),
    surface = Color(0xFFFAF5EF),
    onSurface = Color(0xFF1F1B17),
    surfaceVariant = Color(0xFFE6DED3),
    onSurfaceVariant = Color(0xFF4C463D),
    surfaceTint = Color(0xFF47593F),
    inverseSurface = Color(0xFF34302B),
    inverseOnSurface = Color(0xFFF6F0E8),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF7E766B),
    outlineVariant = Color(0xFFD0C7BB),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFAF5EF),
    surfaceDim = Color(0xFFE2DAD0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5EFE7),
    surfaceContainer = Color(0xFFF0E9DF),
    surfaceContainerHigh = Color(0xFFEAE2D7),
    surfaceContainerHighest = Color(0xFFE4DBD0),
    primaryFixed = Color(0xFFD9E6CF),
    primaryFixedDim = Color(0xFFB7CCA6),
    onPrimaryFixed = Color(0xFF16210F),
    onPrimaryFixedVariant = Color(0xFF34462B),
    secondaryFixed = Color(0xFFDFE5D3),
    secondaryFixedDim = Color(0xFFC3C9B6),
    onSecondaryFixed = Color(0xFF191D14),
    onSecondaryFixedVariant = Color(0xFF444A3C),
    tertiaryFixed = Color(0xFFFFDCC7),
    tertiaryFixedDim = Color(0xFFEFBBA0),
    onTertiaryFixed = Color(0xFF33190A),
    onTertiaryFixedVariant = Color(0xFF6B3A1D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB7CCA6),
    onPrimary = Color(0xFF23341B),
    primaryContainer = Color(0xFF34462B),
    onPrimaryContainer = Color(0xFFD9E6CF),
    inversePrimary = Color(0xFF47593F),
    secondary = Color(0xFFC7C8B9),
    onSecondary = Color(0xFF30322A),
    secondaryContainer = Color(0xFF45473C),
    onSecondaryContainer = Color(0xFFE3E4D6),
    tertiary = Color(0xFFEFBBA0),
    onTertiary = Color(0xFF4C2511),
    tertiaryContainer = Color(0xFF6B3A1D),
    onTertiaryContainer = Color(0xFFFFDCC7),
    background = Color(0xFF131210),
    onBackground = Color(0xFFE6E1D8),
    surface = Color(0xFF131210),
    onSurface = Color(0xFFE6E1D8),
    surfaceVariant = Color(0xFF4C463D),
    onSurfaceVariant = Color(0xFFD0C7BB),
    surfaceTint = Color(0xFFB7CCA6),
    inverseSurface = Color(0xFFE6E1D8),
    inverseOnSurface = Color(0xFF34302B),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF9A9186),
    outlineVariant = Color(0xFF4C463D),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF3A362F),
    surfaceDim = Color(0xFF131210),
    surfaceContainerLowest = Color(0xFF0D0C0A),
    surfaceContainerLow = Color(0xFF1B1916),
    surfaceContainer = Color(0xFF201E1A),
    surfaceContainerHigh = Color(0xFF2B2823),
    surfaceContainerHighest = Color(0xFF36322C),
    primaryFixed = Color(0xFFD9E6CF),
    primaryFixedDim = Color(0xFFB7CCA6),
    onPrimaryFixed = Color(0xFF16210F),
    onPrimaryFixedVariant = Color(0xFF34462B),
    secondaryFixed = Color(0xFFDFE5D3),
    secondaryFixedDim = Color(0xFFC3C9B6),
    onSecondaryFixed = Color(0xFF191D14),
    onSecondaryFixedVariant = Color(0xFF444A3C),
    tertiaryFixed = Color(0xFFFFDCC7),
    tertiaryFixedDim = Color(0xFFEFBBA0),
    onTertiaryFixed = Color(0xFF33190A),
    onTertiaryFixedVariant = Color(0xFF6B3A1D),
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
    // Palette source: the hand-picked moss-and-bone scheme by default, or wallpaper-derived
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
        typography = MuktiTypography,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
