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
import com.shihab.mukti.MuktiTheme
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.ThemeMode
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

internal const val MINUTE_MILLIS = 60L * 1000L
internal const val DAY_MILLIS = 24L * 60L * 60L * 1000L
internal val MILESTONE_DAYS = intArrayOf(3, 7, 14, 21, 30, 45, 60, 90, 120, 180, 365)
internal data class MilestoneProgress(val nextDays: Int, val fraction: Float)

internal fun milestoneProgress(elapsedMillis: Long): MilestoneProgress {
    val elapsedDays = elapsedMillis.toDouble() / DAY_MILLIS.toDouble()
    val previous = MILESTONE_DAYS.lastOrNull { it <= elapsedDays } ?: 0
    val next = MILESTONE_DAYS.firstOrNull { it > elapsedDays }
        ?: (((elapsedDays / 365.0).toInt() + 1) * 365)
    val span = (next - previous).coerceAtLeast(1).toDouble()
    val fraction = ((elapsedDays - previous) / span).coerceIn(0.0, 1.0).toFloat()
    return MilestoneProgress(nextDays = next, fraction = fraction)
}

internal fun dayUnitFor(count: Long, strings: Strings): String =
    if (count == 1L) strings.dayUnitOne else strings.dayUnit

// Reason keys are stored in the event log; labels are resolved through Strings so the
// same entry reads correctly after a language switch.
internal val REASON_KEYS = listOf("porn", "night", "alone", "stress", "scrolling", "boredom", "tired")

internal fun reasonLabelFor(key: String, strings: Strings): String? = when (key) {
    "porn" -> strings.reasonPorn
    "night" -> strings.reasonNight
    "alone" -> strings.reasonAlone
    "stress" -> strings.reasonStress
    "scrolling" -> strings.reasonScrolling
    "boredom" -> strings.reasonBoredom
    "tired" -> strings.reasonTired
    else -> null
}

// Time left until the next level: days when a full day or more remains, then hours, then
// minutes, so the last stretch of a tier counts down instead of repeating "1 day".
internal fun formatRemaining(millis: Long, strings: Strings): String {
    val days = millis / DAY_MILLIS
    if (days >= 1L) {
        return "$days ${if (days == 1L) strings.daysLeftOne else strings.daysLeft}"
    }
    val hours = millis / (60L * 60L * 1000L)
    if (hours >= 1L) {
        return "$hours ${if (hours == 1L) strings.hoursLeftOne else strings.hoursLeft}"
    }
    val minutes = (millis / (60L * 1000L)).coerceAtLeast(1L)
    return "$minutes ${if (minutes == 1L) strings.minutesLeftOne else strings.minutesLeft}"
}

internal fun formatDuration(millis: Long, strings: Strings): String {
    val days = millis / DAY_MILLIS
    if (days > 0L) return "$days ${dayUnitFor(days, strings)}"
    val hours = millis / (60L * 60L * 1000L)
    return "$hours${strings.hourShort}"
}

internal fun localeFor(language: Language): Locale =
    Locale.forLanguageTag(if (language == Language.BENGALI) "bn-BD" else "en-US")

// DateTimeFormatter is immutable and thread-safe; build one per language instead of a
// fresh formatter on every row and every clock tick.
private val startDateFormatters: Map<Language, DateTimeFormatter> =
    Language.entries.associateWith { language ->
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(localeFor(language))
    }

private val startTimeFormatters: Map<Language, DateTimeFormatter> =
    Language.entries.associateWith { language ->
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(localeFor(language))
    }

internal fun formatStartDate(millis: Long, language: Language): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(startDateFormatters.getValue(language))

internal fun formatStartTime(millis: Long, language: Language): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(startTimeFormatters.getValue(language))

internal fun formatElapsedShort(millis: Long, strings: Strings): String {
    val days = millis / DAY_MILLIS
    val hours = (millis / (60L * 60L * 1000L)) % 24L
    val minutes = (millis / (60L * 1000L)) % 60L
    val parts = buildList {
        if (days > 0L) add("$days ${dayUnitFor(days, strings)}")
        if (hours > 0L) add("$hours${strings.hourShort}")
        if (minutes > 0L || isEmpty()) add("$minutes${strings.minuteShort}")
    }
    return parts.joinToString(" ")
}
