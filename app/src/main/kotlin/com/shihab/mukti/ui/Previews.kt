@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.core.view.WindowCompat
import com.shihab.mukti.BuildConfig
import com.shihab.mukti.Language
import com.shihab.mukti.LanguageSetting
import com.shihab.mukti.MuktiTheme
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.ThemeMode
import com.shihab.mukti.ThemePalette
import com.shihab.mukti.data.ResetEvent
import com.shihab.mukti.stringsFor
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import android.text.format.DateFormat as AndroidDateFormat

// Press the Preview button in the editor toolbar to render these through the Compose interpreter.
@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun AppPreview() {
    MuktiApp(
        state = MuktiUiState(
            themeMode = ThemeMode.LIGHT,
            language = Language.ENGLISH,
            selectedTab = SETTINGS_TAB,
        ),
        onSelectTab = {},
        onThemeModeChange = {},
        onLanguageChange = {},
        onDynamicColorChange = {},
        onAmoledDarkChange = {},
        onPaletteChange = {},
        onStartJourney = {},
        onAdjustJourneyStart = {},
        onResetJourney = { _, _ -> },
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun AppDarkPreview() {
    MuktiApp(
        state = MuktiUiState(
            themeMode = ThemeMode.DARK,
            language = Language.ENGLISH,
            selectedTab = SETTINGS_TAB,
        ),
        onSelectTab = {},
        onThemeModeChange = {},
        onLanguageChange = {},
        onDynamicColorChange = {},
        onAmoledDarkChange = {},
        onPaletteChange = {},
        onStartJourney = {},
        onAdjustJourneyStart = {},
        onResetJourney = { _, _ -> },
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun SettingsLightPreview() {
    MuktiTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsPage(
                strings = stringsFor(Language.ENGLISH),
                darkTheme = false,
                themeMode = ThemeMode.SYSTEM,
                languageSetting = LanguageSetting.SYSTEM,
                language = Language.ENGLISH,
                dynamicColor = false,
                amoledDark = false,
                palette = ThemePalette.MOSS,
                journeyStartMillis = null,
                onThemeModeChange = {},
                onLanguageChange = {},
                onDynamicColorChange = {},
                onAmoledDarkChange = {},
                onPaletteChange = {},
                onAdjustJourneyStart = {},
                onOpenAbout = {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun HomeRunningPreview() {
    MuktiTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomePage(
                strings = stringsFor(Language.ENGLISH),
                language = Language.ENGLISH,
                journeyStartMillis = System.currentTimeMillis() - 8L * DAY_MILLIS,
                bestStreakMillis = 14L * DAY_MILLIS,
                completedCleanMillis = 30L * DAY_MILLIS,
                resetCount = 2,
                onStartJourney = {},
                onResetJourney = { _, _ -> },
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun SettingsDarkPreview() {
    MuktiTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsPage(
                strings = stringsFor(Language.BENGALI),
                darkTheme = true,
                themeMode = ThemeMode.DARK,
                languageSetting = LanguageSetting.BENGALI,
                language = Language.BENGALI,
                dynamicColor = false,
                amoledDark = false,
                palette = ThemePalette.MOSS,
                journeyStartMillis = System.currentTimeMillis() - 8L * DAY_MILLIS,
                onThemeModeChange = {},
                onLanguageChange = {},
                onDynamicColorChange = {},
                onAmoledDarkChange = {},
                onPaletteChange = {},
                onAdjustJourneyStart = {},
                onOpenAbout = {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun AboutPreview() {
    MuktiTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            AboutPage(strings = stringsFor(Language.ENGLISH))
        }
    }
}
