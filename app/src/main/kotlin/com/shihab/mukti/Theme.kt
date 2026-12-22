package com.shihab.mukti

import android.content.Context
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.shihab.mukti.widget.StreakWidgetProvider
import com.shihab.mukti.widget.WidgetPaletteStore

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

// Material 3 baseline scheme, matched to the colors No Fap Counter renders (it uses the
// stock lightColorScheme/darkColorScheme with dynamic color off): violet primary #6750A4,
// lavender-neutral surfaces, dusty pink tertiary, baseline error clay. The light
// secondaryContainer and tertiaryContainer are two tones deeper than the stock values
// (#E8DEF8/#FFD8E4 at tone 90 -> tone 84, same hue and chroma) so icon-badge cookies read
// against the surfaceContainer cards; the on-colors still clear AAA.
private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    inversePrimary = Color(0xFFD0BCFF),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6CCE6),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFECC6D2),
    onTertiaryContainer = Color(0xFF31111D),
    background = Color(0xFFFEF7FF),
    onBackground = Color(0xFF1D1B20),
    surface = Color(0xFFFEF7FF),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceTint = Color(0xFF6750A4),
    inverseSurface = Color(0xFF322F35),
    inverseOnSurface = Color(0xFFF5EFF7),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFEF7FF),
    surfaceDim = Color(0xFFDED8E1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF3EDF7),
    surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0E9),
    primaryFixed = Color(0xFFEADDFF),
    primaryFixedDim = Color(0xFFD0BCFF),
    onPrimaryFixed = Color(0xFF21005D),
    onPrimaryFixedVariant = Color(0xFF4F378B),
    secondaryFixed = Color(0xFFE8DEF8),
    secondaryFixedDim = Color(0xFFCCC2DC),
    onSecondaryFixed = Color(0xFF1D192B),
    onSecondaryFixedVariant = Color(0xFF4A4458),
    tertiaryFixed = Color(0xFFFFD8E4),
    tertiaryFixedDim = Color(0xFFEFB8C8),
    onTertiaryFixed = Color(0xFF31111D),
    onTertiaryFixedVariant = Color(0xFF633B48),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    inversePrimary = Color(0xFF6750A4),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceTint = Color(0xFFD0BCFF),
    inverseSurface = Color(0xFFE6E0E9),
    inverseOnSurface = Color(0xFF313033),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF3B383E),
    surfaceDim = Color(0xFF141218),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
    primaryFixed = Color(0xFFEADDFF),
    primaryFixedDim = Color(0xFFD0BCFF),
    onPrimaryFixed = Color(0xFF21005D),
    onPrimaryFixedVariant = Color(0xFF4F378B),
    secondaryFixed = Color(0xFFE8DEF8),
    secondaryFixedDim = Color(0xFFCCC2DC),
    onSecondaryFixed = Color(0xFF1D192B),
    onSecondaryFixedVariant = Color(0xFF4A4458),
    tertiaryFixed = Color(0xFFFFD8E4),
    tertiaryFixedDim = Color(0xFFEFB8C8),
    onTertiaryFixed = Color(0xFF31111D),
    onTertiaryFixedVariant = Color(0xFF633B48),
)

// The filled tonal error pair as it renders in the dark scheme. The Reset button wears it
// in both themes so its weight stays the same on a pale or a dark page.
val ErrorTonalContainer = Color(0xFF8C1D18)
val ErrorTonalContent = Color(0xFFF9DEDC)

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

// Palette source: the hand-picked baseline scheme by default, or wallpaper-derived
// tonal colors on Android 12+ when dynamic color is on.
private fun schemeFor(context: Context, dark: Boolean, dynamicColor: Boolean): ColorScheme {
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    return if (dark) DarkColors else LightColors
}

@Composable
fun MuktiTheme(
    darkTheme: Boolean,
    dynamicColor: Boolean = false,
    amoledDark: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Both schemes are resolved once per palette change (and again on a configuration
    // change) so the widget can follow whichever one the phone picks, even if the user
    // later changes system dark mode while the app is closed. Pure black is only a
    // dark-theme refinement on top of the scheme.
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val lightScheme = remember(dynamicColor, configuration) {
        schemeFor(context, dark = false, dynamicColor = dynamicColor)
    }
    val darkScheme = remember(dynamicColor, configuration) {
        schemeFor(context, dark = true, dynamicColor = dynamicColor)
    }
    val scheme = if (darkTheme) darkScheme else lightScheme
    val colorScheme = if (darkTheme && amoledDark) {
        remember(scheme) { amoledScheme(scheme) }
    } else {
        scheme
    }
    val appContext = context.applicationContext
    // Saves and widget redraws run only when a scheme instance actually changes, not on
    // every recomposition of the app.
    LaunchedEffect(lightScheme, darkScheme) {
        val lightChanged = WidgetPaletteStore.save(
            appContext,
            dark = false,
            background = lightScheme.surfaceContainer.toArgb(),
            onBackground = lightScheme.onSurface.toArgb(),
            onVariant = lightScheme.onSurfaceVariant.toArgb(),
            badge = lightScheme.secondaryContainer.toArgb(),
            onBadge = lightScheme.onSecondaryContainer.toArgb(),
        )
        val darkChanged = WidgetPaletteStore.save(
            appContext,
            dark = true,
            background = darkScheme.surfaceContainer.toArgb(),
            onBackground = darkScheme.onSurface.toArgb(),
            onVariant = darkScheme.onSurfaceVariant.toArgb(),
            badge = darkScheme.secondaryContainer.toArgb(),
            onBadge = darkScheme.onSecondaryContainer.toArgb(),
        )
        if (lightChanged || darkChanged) StreakWidgetProvider.updateAll(appContext)
    }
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
