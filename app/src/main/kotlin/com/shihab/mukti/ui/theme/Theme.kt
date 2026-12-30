package com.shihab.mukti.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.shihab.mukti.widget.StreakWidgetProvider
import com.shihab.mukti.widget.WidgetPaletteStore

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
