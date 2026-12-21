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

/**
 * Built-in color palettes for the dev picker in Settings. MOSS is the hand-tuned default
 * scheme below; the others are generated from OKLCH seeds through the Material 3 tonal
 * role table in [buildScheme].
 */
enum class ThemePalette { MOSS, EUCALYPTUS, TIDE, DUSK, OCHRE, GRAPHITE }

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

// ---- Built-in palettes: M3 tonal system ---------------------------------------------------------
// Each generated palette is five tonal palettes (primary, secondary, tertiary, neutral and
// neutral-variant) named only by hue and peak chroma in OKLCH. A tone is the Material 3 tone
// number (0..100, equal to CIE L*). Roles read the same tones M3 prescribes:
//   light: primary = P40, onPrimary = P100, containers P90/P10, surface = N98, steps N100..N90
//   dark:  primary = P80, onPrimary = P20, containers P30/P90, surface = N6,  steps N4..N22
//   fixed: P90/P80/P10/P30 (and the same rows for secondary and tertiary)
// Chroma is clipped into the sRGB gamut by reducing chroma alone, so hue and lightness hold.
// House rule is low chroma — primary ~0.05, secondary ~0.03, tertiary ~0.06-0.08, neutral
// ~0.01 — and every text role clears WCAG AA (all pairs landed >= 6:1 in light and dark).

private class TonalPalette(private val hue: Double, private val chroma: Double) {
    operator fun invoke(tone: Int): Color = toneColor(hue, chroma, tone)
}

// M3 tone is CIE L*; go through relative luminance Y to reach OKLab lightness L.
private fun toneLightness(tone: Int): Double {
    val lStar = tone.toDouble()
    val y = if (lStar > 8.0) Math.pow((lStar + 16.0) / 116.0, 3.0) else lStar / 903.3
    return Math.cbrt(y)
}

private fun oklabToLinear(l: Double, a: Double, b: Double): DoubleArray {
    val l_ = l + 0.3963377774 * a + 0.2158037573 * b
    val m_ = l - 0.1055613458 * a - 0.0638541728 * b
    val s_ = l - 0.0894841775 * a - 1.2914855480 * b
    val ll = l_ * l_ * l_
    val mm = m_ * m_ * m_
    val ss = s_ * s_ * s_
    return doubleArrayOf(
        4.0767416621 * ll - 3.3077115913 * mm + 0.2309699292 * ss,
        -1.2684380046 * ll + 2.6097574011 * mm - 0.3413193965 * ss,
        -0.0041960863 * ll - 0.7034186147 * mm + 1.7076147010 * ss,
    )
}

private fun inSrgbGamut(rgb: DoubleArray): Boolean =
    rgb[0] in -0.0005..1.0005 && rgb[1] in -0.0005..1.0005 && rgb[2] in -0.0005..1.0005

private fun encodeSrgb(linear: Double): Int {
    val c = linear.coerceIn(0.0, 1.0)
    val encoded = if (c <= 0.0031308) 12.92 * c else 1.055 * Math.pow(c, 1.0 / 2.4) - 0.055
    return Math.round(encoded * 255.0).toInt().coerceIn(0, 255)
}

private fun toneColor(hue: Double, chroma: Double, tone: Int): Color {
    val l = toneLightness(tone)
    val rad = Math.toRadians(hue)
    fun rgbAt(c: Double) = oklabToLinear(l, c * Math.cos(rad), c * Math.sin(rad))
    var c = chroma
    if (!inSrgbGamut(rgbAt(c))) {
        var lo = 0.0
        var hi = c
        repeat(24) {
            val mid = (lo + hi) / 2.0
            if (inSrgbGamut(rgbAt(mid))) lo = mid else hi = mid
        }
        c = lo
    }
    val rgb = rgbAt(c)
    return Color(encodeSrgb(rgb[0]), encodeSrgb(rgb[1]), encodeSrgb(rgb[2]))
}

// Hues in degrees; chroma is the peak OKLCH chroma for that palette. Neutral and variant share
// the neutral hue and differ only by chroma, the way M3 pairs N and NV.
private data class PaletteSeeds(
    val primaryHue: Double, val primaryChroma: Double,
    val secondaryHue: Double, val secondaryChroma: Double,
    val tertiaryHue: Double, val tertiaryChroma: Double,
    val neutralHue: Double, val neutralChroma: Double,
    val variantChroma: Double,
)

private fun withFixedRoles(
    scheme: ColorScheme,
    p: TonalPalette,
    s: TonalPalette,
    t: TonalPalette,
) = scheme.copy(
    primaryFixed = p(90), primaryFixedDim = p(80),
    onPrimaryFixed = p(10), onPrimaryFixedVariant = p(30),
    secondaryFixed = s(90), secondaryFixedDim = s(80),
    onSecondaryFixed = s(10), onSecondaryFixedVariant = s(30),
    tertiaryFixed = t(90), tertiaryFixedDim = t(80),
    onTertiaryFixed = t(10), onTertiaryFixedVariant = t(30),
)

private fun buildScheme(seeds: PaletteSeeds, dark: Boolean): ColorScheme {
    val p = TonalPalette(seeds.primaryHue, seeds.primaryChroma)
    val s = TonalPalette(seeds.secondaryHue, seeds.secondaryChroma)
    val t = TonalPalette(seeds.tertiaryHue, seeds.tertiaryChroma)
    val n = TonalPalette(seeds.neutralHue, seeds.neutralChroma)
    val nv = TonalPalette(seeds.neutralHue, seeds.variantChroma)
    val base = if (dark) {
        darkColorScheme(
            primary = p(80), onPrimary = p(20), primaryContainer = p(30),
            onPrimaryContainer = p(90), inversePrimary = p(40),
            secondary = s(80), onSecondary = s(20), secondaryContainer = s(30),
            onSecondaryContainer = s(90),
            tertiary = t(80), onTertiary = t(20), tertiaryContainer = t(30),
            onTertiaryContainer = t(90),
            background = n(6), onBackground = n(90), surface = n(6), onSurface = n(90),
            surfaceVariant = nv(30), onSurfaceVariant = nv(80), surfaceTint = p(80),
            inverseSurface = n(90), inverseOnSurface = n(20),
            error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
            outline = nv(60), outlineVariant = nv(30), scrim = Color(0xFF000000),
            surfaceBright = n(24), surfaceDim = n(6),
            surfaceContainerLowest = n(4), surfaceContainerLow = n(10),
            surfaceContainer = n(12), surfaceContainerHigh = n(17),
            surfaceContainerHighest = n(22),
        )
    } else {
        lightColorScheme(
            primary = p(40), onPrimary = p(100), primaryContainer = p(90),
            onPrimaryContainer = p(10), inversePrimary = p(80),
            secondary = s(40), onSecondary = s(100), secondaryContainer = s(90),
            onSecondaryContainer = s(10),
            tertiary = t(40), onTertiary = t(100), tertiaryContainer = t(90),
            onTertiaryContainer = t(10),
            background = n(98), onBackground = n(10), surface = n(98), onSurface = n(10),
            surfaceVariant = nv(90), onSurfaceVariant = nv(30), surfaceTint = p(40),
            inverseSurface = n(20), inverseOnSurface = n(95),
            error = Color(0xFFB3261E), onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B),
            outline = nv(50), outlineVariant = nv(80), scrim = Color(0xFF000000),
            surfaceBright = n(98), surfaceDim = n(87),
            surfaceContainerLowest = n(100), surfaceContainerLow = n(96),
            surfaceContainer = n(94), surfaceContainerHigh = n(92),
            surfaceContainerHighest = n(90),
        )
    }
    return withFixedRoles(base, p, s, t)
}

private val PaletteSeedsByPalette: Map<ThemePalette, PaletteSeeds> = mapOf(
    // Eucalyptus: cool green-teal over mist neutrals, amber tertiary.
    ThemePalette.EUCALYPTUS to PaletteSeeds(172.0, 0.052, 165.0, 0.026, 60.0, 0.080, 170.0, 0.010, 0.017),
    // Tide: dusty sea blue over cool mist, honey tertiary.
    ThemePalette.TIDE to PaletteSeeds(235.0, 0.055, 240.0, 0.028, 75.0, 0.075, 240.0, 0.009, 0.016),
    // Dusk: muted indigo over stone neutrals, teal tertiary.
    ThemePalette.DUSK to PaletteSeeds(285.0, 0.048, 290.0, 0.026, 165.0, 0.060, 285.0, 0.010, 0.016),
    // Ochre: muted gold over warm sand, teal tertiary.
    ThemePalette.OCHRE to PaletteSeeds(78.0, 0.056, 85.0, 0.028, 185.0, 0.055, 85.0, 0.012, 0.020),
    // Graphite: ink and paper, almost neutral with a single rust accent.
    ThemePalette.GRAPHITE to PaletteSeeds(250.0, 0.008, 250.0, 0.006, 45.0, 0.050, 70.0, 0.006, 0.010),
)

// Schemes are computed once on first use; Moss stays the literal scheme below.
private val GeneratedSchemes: Map<ThemePalette, Pair<ColorScheme, ColorScheme>> by lazy {
    PaletteSeedsByPalette.mapValues { (_, seeds) ->
        buildScheme(seeds, dark = false) to buildScheme(seeds, dark = true)
    }
}

/** Resolved light or dark scheme for [palette]; MOSS uses the hand-tuned literals. */
internal fun schemeFor(palette: ThemePalette, dark: Boolean): ColorScheme {
    if (palette == ThemePalette.MOSS) return if (dark) DarkColors else LightColors
    val pair = GeneratedSchemes.getValue(palette)
    return if (dark) pair.second else pair.first
}

/** Four tones for the picker swatch: surface, primary, secondaryContainer, tertiaryContainer. */
internal fun paletteSwatch(palette: ThemePalette, dark: Boolean): List<Color> {
    val scheme = schemeFor(palette, dark)
    return listOf(scheme.surface, scheme.primary, scheme.secondaryContainer, scheme.tertiaryContainer)
}

@Composable
fun MuktiTheme(
    darkTheme: Boolean,
    dynamicColor: Boolean = false,
    amoledDark: Boolean = false,
    palette: ThemePalette = ThemePalette.MOSS,
    content: @Composable () -> Unit,
) {
    // Palette source: the picked built-in scheme (Moss by default), or wallpaper-derived
    // tonal colors on Android 12+ when dynamic color is on. Pure black is only a dark-theme
    // refinement on top of whichever dark scheme was picked.
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> schemeFor(palette, darkTheme)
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
