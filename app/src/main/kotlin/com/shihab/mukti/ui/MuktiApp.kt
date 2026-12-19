package com.shihab.mukti.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

// One entry per bottom bar item. The icon is a vector drawable in res/drawable.
private data class Tab(val label: String, val icon: Int)

private const val HOME_TAB = 0
private const val RANK_TAB = 1
private const val HISTORY_TAB = 2
private const val SETTINGS_TAB = 3

private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
private val MILESTONE_DAYS = intArrayOf(3, 7, 14, 21, 30, 45, 60, 90, 120, 180, 365)

// Material 3 Expressive emphasized easing curves for the tab parallax transition.
private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

/**
 * Stateless screen: everything it shows comes from [state], and every user action
 * is reported up to the ViewModel through the callbacks.
 */
@Composable
fun MuktiApp(
    state: MuktiUiState,
    onSelectTab: (Int) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (Language) -> Unit,
    onStartJourney: (Long?) -> Unit,
    onAdjustJourneyStart: (Long) -> Unit,
    onResetJourney: (String?, Long) -> Unit,
) {
    val darkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val strings = stringsFor(state.language)
    val tabs = listOf(
        Tab(strings.home, R.drawable.ic_home),
        Tab(strings.rank, R.drawable.ic_rank),
        Tab(strings.history, R.drawable.ic_history),
        Tab(strings.settings, R.drawable.ic_settings),
    )
    val selectedTab = state.selectedTab.coerceIn(0, tabs.lastIndex)

    SystemBarsForTheme(darkTheme)

    MuktiTheme(darkTheme = darkTheme) {
        Scaffold(
            topBar = {
                MuktiTopBar(
                    titles = tabs.mapIndexed { index, tab ->
                        if (index == HOME_TAB) strings.appName else tab.label
                    },
                    selectedTab = selectedTab,
                )
            },
            bottomBar = {
                ShortNavigationBar {
                    tabs.forEachIndexed { index, tab ->
                        ShortNavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { onSelectTab(index) },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            },
        ) { innerPadding ->
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    // Parallax: the incoming page travels farther than the outgoing one and fades
                    // in slightly later, so the old page reads as a layer behind the new one.
                    val enter = slideInHorizontally(
                        animationSpec = tween(durationMillis = 420, easing = EmphasizedDecelerate),
                    ) { width -> direction * width / 4 } +
                        fadeIn(animationSpec = tween(durationMillis = 280, delayMillis = 60))
                    val exit = slideOutHorizontally(
                        animationSpec = tween(durationMillis = 420, easing = EmphasizedAccelerate),
                    ) { width -> -direction * width / 8 } +
                        fadeOut(animationSpec = tween(durationMillis = 180))
                    (enter togetherWith exit) using SizeTransform(clip = false)
                },
                label = "tabParallax",
            ) { tab ->
                val pageModifier = Modifier.fillMaxSize()
                when (tab) {
                    HOME_TAB -> HomePage(
                        strings = strings,
                        language = state.language,
                        journeyStartMillis = state.journeyStartMillis,
                        bestStreakMillis = state.bestStreakMillis,
                        completedCleanMillis = state.completedCleanMillis,
                        resetCount = state.resetCount,
                        onStartJourney = onStartJourney,
                        onResetJourney = onResetJourney,
                        modifier = pageModifier,
                    )
                    RANK_TAB -> RankPage(
                        strings = strings,
                        journeyStartMillis = state.journeyStartMillis,
                        modifier = pageModifier,
                    )
                    HISTORY_TAB -> HistoryPage(
                        strings = strings,
                        language = state.language,
                        journeyStartMillis = state.journeyStartMillis,
                        bestStreakMillis = state.bestStreakMillis,
                        completedCleanMillis = state.completedCleanMillis,
                        resetCount = state.resetCount,
                        resetHistory = state.resetHistory,
                        modifier = pageModifier,
                    )
                    SETTINGS_TAB -> SettingsPage(
                        strings = strings,
                        themeMode = state.themeMode,
                        language = state.language,
                        journeyStartMillis = state.journeyStartMillis,
                        onThemeModeChange = onThemeModeChange,
                        onLanguageChange = onLanguageChange,
                        onAdjustJourneyStart = onAdjustJourneyStart,
                        modifier = pageModifier,
                    )
                    else -> BlankPage(strings = strings, modifier = pageModifier)
                }
            }
        }
    }
}

// A plain top bar instead of material3 TopAppBar: TopAppBar runs its container colour through
// animateColorAsState with a spring, so on a theme switch the bar keeps fading for a moment
// while the rest of the screen has already snapped, which shows up as a blink behind the title.
@Composable
private fun MuktiTopBar(
    titles: List<String>,
    selectedTab: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(64.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        AnimatedContent(
            targetState = selectedTab,
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds(),
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                // The title trails the page: it travels less and settles sooner, so the bar
                // reads as the nearer layer while the content slides underneath it.
                val enter = slideInHorizontally(
                    animationSpec = tween(durationMillis = 360, easing = EmphasizedDecelerate),
                ) { width -> direction * width / 6 } +
                    fadeIn(animationSpec = tween(durationMillis = 220, delayMillis = 40))
                val exit = slideOutHorizontally(
                    animationSpec = tween(durationMillis = 360, easing = EmphasizedAccelerate),
                ) { width -> -direction * width / 12 } +
                    fadeOut(animationSpec = tween(durationMillis = 140))
                (enter togetherWith exit) using SizeTransform(clip = false)
            },
            contentAlignment = Alignment.CenterStart,
            label = "topBarTitleParallax",
        ) { tab ->
            Text(
                text = titles.getOrElse(tab) { "" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// enableEdgeToEdge() picks bar icon colors from the phone's own dark mode, which goes wrong
// when the app forces Light or Dark. Flip just the icon appearance flags instead of calling
// enableEdgeToEdge() again, which re-applies window flags and makes the whole window flash.
@Composable
private fun SystemBarsForTheme(darkTheme: Boolean) {
    val activity = LocalContext.current as? ComponentActivity ?: return
    val view = LocalView.current
    SideEffect {
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}

@Composable
private fun HistoryPage(
    strings: Strings,
    language: Language,
    journeyStartMillis: Long?,
    bestStreakMillis: Long,
    completedCleanMillis: Long,
    resetCount: Int,
    resetHistory: List<ResetEvent>,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(journeyStartMillis) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val active = journeyStartMillis != null
    val elapsed = if (journeyStartMillis == null) {
        0L
    } else {
        (nowMillis - journeyStartMillis).coerceAtLeast(0L)
    }
    val totalClean = completedCleanMillis + elapsed
    val overallBest = maxOf(bestStreakMillis, elapsed)
    val events = remember(resetHistory) { resetHistory.sortedByDescending { it.atMillis } }
    val hasData = active || events.isNotEmpty()

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!hasData) {
            HistoryEmptyCard(
                circleSize = 72.dp,
                glyphSize = 34.dp,
                title = strings.historyEmptyTitle,
                body = strings.historyEmptyBody,
            )
        } else {
            HistoryHeroCard(
                strings = strings,
                totalClean = totalClean,
                bestStreakMillis = overallBest,
                resetCount = resetCount,
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.streakHistory,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                if (events.isEmpty()) {
                    HistoryEmptyCard(
                        circleSize = 52.dp,
                        glyphSize = 24.dp,
                        title = strings.historyTimelineEmptyTitle,
                        body = strings.historyTimelineEmptyBody,
                    )
                } else {
                    HistoryTimelineCard(
                        strings = strings,
                        language = language,
                        events = events,
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryHeroCard(
    strings: Strings,
    totalClean: Long,
    bestStreakMillis: Long,
    resetCount: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_history),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.totalClean,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatElapsedShort(totalClean, strings),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "${strings.bestStreak}: ${formatElapsedShort(bestStreakMillis, strings)}" +
                    " · ${strings.resets}: $resetCount",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryTimelineCard(
    strings: Strings,
    language: Language,
    events: List<ResetEvent>,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
        ) {
            events.forEachIndexed { index, event ->
                if (index > 0) HistoryDivider()
                val dateTime = "${formatStartDate(event.atMillis, language)} · " +
                    formatStartTime(event.atMillis, language)
                val reason = event.reason?.let { reasonLabelFor(it, strings) }
                HistoryRow(
                    icon = R.drawable.ic_reset,
                    badgeColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    badgeTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    title = formatElapsedShort(event.streakMillis, strings),
                    subtitle = if (reason != null) "$dateTime · $reason" else dateTime,
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(
    icon: Int,
    badgeColor: Color,
    badgeTint: Color,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = badgeTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HistoryDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        modifier = Modifier.padding(start = 68.dp, end = 16.dp),
    )
}

@Composable
private fun HistoryEmptyCard(
    circleSize: Dp,
    glyphSize: Dp,
    title: String,
    body: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(circleSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_history),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(glyphSize),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun BlankPage(strings: Strings, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = strings.comingSoon,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class MilestoneProgress(val nextDays: Int, val fraction: Float)

private fun milestoneProgress(elapsedMillis: Long): MilestoneProgress {
    val elapsedDays = elapsedMillis.toDouble() / DAY_MILLIS.toDouble()
    val previous = MILESTONE_DAYS.lastOrNull { it <= elapsedDays } ?: 0
    val next = MILESTONE_DAYS.firstOrNull { it > elapsedDays }
        ?: (((elapsedDays / 365.0).toInt() + 1) * 365)
    val span = (next - previous).coerceAtLeast(1).toDouble()
    val fraction = ((elapsedDays - previous) / span).coerceIn(0.0, 1.0).toFloat()
    return MilestoneProgress(nextDays = next, fraction = fraction)
}

private fun dayUnitFor(count: Long, strings: Strings): String =
    if (count == 1L) strings.dayUnitOne else strings.dayUnit

// Reason keys are stored in the event log; labels are resolved through Strings so the
// same entry reads correctly after a language switch.
private val REASON_KEYS = listOf("porn", "night", "alone", "stress", "scrolling", "boredom", "tired")

private fun reasonLabelFor(key: String, strings: Strings): String? = when (key) {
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
private fun formatRemaining(millis: Long, strings: Strings): String {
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

private fun formatDuration(millis: Long, strings: Strings): String {
    val days = millis / DAY_MILLIS
    if (days > 0L) return "$days ${dayUnitFor(days, strings)}"
    val hours = millis / (60L * 60L * 1000L)
    return "$hours${strings.hourShort}"
}

private fun localeFor(language: Language): Locale =
    Locale.forLanguageTag(if (language == Language.BENGALI) "bn-BD" else "en-US")

private fun formatStartDate(millis: Long, language: Language): String {
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(localeFor(language))
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
}

private fun formatStartTime(millis: Long, language: Language): String {
    val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withLocale(localeFor(language))
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
}

private fun formatElapsedShort(millis: Long, strings: Strings): String {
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

/**
 * One picker for both first start ("started earlier") and correcting an existing
 * streak. Quick chips cover the common backdates; date and time open Material 3
 * pickers; future dates and times are clamped to now.
 */
@Composable
private fun JourneyStartPickerDialog(
    strings: Strings,
    language: Language,
    initialMillis: Long?,
    adjusting: Boolean,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val zone = remember { ZoneId.systemDefault() }
    val openedAt = remember { System.currentTimeMillis() }
    val nowLocal = remember(openedAt, zone) { Instant.ofEpochMilli(openedAt).atZone(zone) }
    val today = remember(nowLocal) { nowLocal.toLocalDate() }
    val initialLocal = remember(initialMillis, openedAt, zone) {
        Instant.ofEpochMilli(initialMillis ?: openedAt).atZone(zone)
    }
    var selectedDate by remember { mutableStateOf(initialLocal.toLocalDate()) }
    var selectedHour by remember { mutableIntStateOf(initialLocal.hour) }
    var selectedMinute by remember { mutableIntStateOf(initialLocal.minute) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val pickedMillis = remember(selectedDate, selectedHour, selectedMinute, zone) {
        selectedDate.atTime(selectedHour, selectedMinute)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }
    val effectiveMillis = pickedMillis.coerceAtMost(openedAt)
    val elapsed = (openedAt - effectiveMillis).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (adjusting) strings.adjustStartTitle else strings.pickStartTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.pickStartBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2, 7).chunked(2).forEach { rowDays ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowDays.forEach { days ->
                                val chipLabel = when (days) {
                                    0 -> strings.todayLabel
                                    1 -> strings.dayAgo
                                    else -> String.format(Locale.ROOT, strings.daysAgo, days)
                                }
                                PickerQuickChip(
                                    label = chipLabel,
                                    selected = selectedDate == today.minusDays(days.toLong()),
                                    onClick = {
                                        selectedDate = today.minusDays(days.toLong())
                                        selectedHour = nowLocal.hour
                                        selectedMinute = nowLocal.minute
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                PickerField(
                    icon = R.drawable.ic_calendar,
                    label = strings.dateLabel,
                    value = formatStartDate(effectiveMillis, language),
                    onClick = { showDatePicker = true },
                )
                PickerField(
                    icon = R.drawable.ic_schedule,
                    label = strings.timeLabel,
                    value = formatStartTime(effectiveMillis, language),
                    onClick = { showTimePicker = true },
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = strings.elapsedLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatElapsedShort(elapsed, strings),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(effectiveMillis) }) {
                Text(
                    text = if (adjusting) strings.save else strings.startConfirm,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        },
    )

    if (showDatePicker) {
        val todayUtcStart = remember(today) {
            today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val selectableDates = remember(today) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtcStart

                override fun isSelectableYear(year: Int): Boolean = year <= today.year
            }
        }
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli(),
            selectableDates = selectableDates,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { utcMillis ->
                            selectedDate = Instant.ofEpochMilli(utcMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(strings.ok)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = AndroidDateFormat.is24HourFormat(context),
        )
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(strings.timeLabel) },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timeState.hour
                        selectedMinute = timeState.minute
                        showTimePicker = false
                    },
                ) {
                    Text(strings.ok)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(strings.cancel)
                }
            },
        ) {
            TimePicker(state = timeState)
        }
    }
}

@Composable
private fun ResetReasonDialog(
    strings: Strings,
    onChoose: (String?) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onChoose(null) },
        title = {
            Text(
                text = strings.reasonTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.reasonOptional,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    REASON_KEYS.chunked(2).forEach { rowKeys ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowKeys.forEach { key ->
                                PickerQuickChip(
                                    label = reasonLabelFor(key, strings) ?: key,
                                    selected = false,
                                    onClick = { onChoose(key) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowKeys.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onChoose(null) }) {
                Text(strings.reasonSkip)
            }
        },
    )
}

@Composable
private fun PickerQuickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PickerField(
    icon: Int,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HomePage(
    strings: Strings,
    language: Language,
    journeyStartMillis: Long?,
    bestStreakMillis: Long,
    completedCleanMillis: Long,
    resetCount: Int,
    onStartJourney: (Long?) -> Unit,
    onResetJourney: (String?, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(journeyStartMillis) {
        if (journeyStartMillis == null) return@LaunchedEffect
        while (true) {
            nowMillis = System.currentTimeMillis()
            // Snap every tick to the next second so the seconds chip never drifts.
            delay(1000L - (nowMillis % 1000L))
        }
    }

    val started = journeyStartMillis != null
    val elapsed = if (journeyStartMillis == null) {
        0L
    } else {
        (nowMillis - journeyStartMillis).coerceAtLeast(0L)
    }
    val days = elapsed / DAY_MILLIS
    val hours = (elapsed / (60L * 60L * 1000L)) % 24L
    val minutes = (elapsed / (60L * 1000L)) % 60L
    val seconds = (elapsed / 1000L) % 60L
    val overallBest = maxOf(bestStreakMillis, elapsed)
    val totalClean = completedCleanMillis + elapsed
    val progress = milestoneProgress(elapsed)
    val animatedProgress by animateFloatAsState(
        targetValue = if (started) progress.fraction else 0f,
        animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "homeMilestoneProgress",
    )
    var showResetDialog by remember { mutableStateOf(false) }
    var showReasonDialog by remember { mutableStateOf(false) }
    var pendingResetAt by remember { mutableStateOf(0L) }
    var showStartPicker by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val ringStroke = remember(density) {
        with(density) { Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round) }
    }
    val tiers = rankTiers(strings)
    val elapsedDays = elapsed / DAY_MILLIS
    val currentTier = tiers[tiers.indexOfLast { elapsedDays >= it.days }]

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (started) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(currentTier.icon),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.currentRank,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = currentTier.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.activeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Box(
                    modifier = Modifier.size(228.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularWavyProgressIndicator(
                        progress = { if (started) animatedProgress else 0f },
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        stroke = ringStroke,
                        trackStroke = ringStroke,
                        gapSize = 6.dp,
                        wavelength = 34.dp,
                        // Keep the wave alive from the first minutes of a streak instead of the
                        // stock 10%-to-95% wave window, which leaves a flat stub early on.
                        amplitude = { p -> if (p <= 0.001f || p >= 0.995f) 0f else 1f },
                    )
                    if (started) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = days.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = dayUnitFor(days, strings),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_rank_beginner),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(48.dp),
                            )
                        }
                    }
                }

                if (started) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TimeChip(
                            value = hours.pad2(),
                            unit = strings.hourUnit,
                            modifier = Modifier.weight(1f),
                        )
                        TimeChip(
                            value = minutes.pad2(),
                            unit = strings.minuteUnit,
                            modifier = Modifier.weight(1f),
                        )
                        TimeChip(
                            value = seconds.pad2(),
                            unit = strings.secondUnit,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_rank_focused),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.nextMilestone,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${progress.nextDays} ${dayUnitFor(progress.nextDays.toLong(), strings)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearWavyProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                } else {
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = strings.startTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.startHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    Surface(
                        onClick = { onStartJourney(null) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_forward),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.startToday,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        onClick = { showStartPicker = true },
                        shape = CircleShape,
                        color = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.startedEarlier,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                value = formatDuration(overallBest, strings),
                label = strings.bestStreak,
                icon = R.drawable.ic_rank_warrior,
                badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                value = formatDuration(totalClean, strings),
                label = strings.totalClean,
                icon = R.drawable.ic_calendar_check,
                badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                value = resetCount.toString(),
                label = strings.resets,
                icon = R.drawable.ic_reset,
                badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
        }

        if (started) {
            Surface(
                onClick = { showResetDialog = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.error,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_reset),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.reset,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.resetDialogTitle) },
            text = { Text(strings.resetDialogBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        pendingResetAt = System.currentTimeMillis()
                        showReasonDialog = true
                    },
                ) {
                    Text(strings.resetConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.cancel)
                }
            },
        )
    }

    if (showReasonDialog) {
        ResetReasonDialog(
            strings = strings,
            onChoose = { reason ->
                showReasonDialog = false
                onResetJourney(reason, pendingResetAt)
            },
        )
    }

    if (showStartPicker) {
        JourneyStartPickerDialog(
            strings = strings,
            language = language,
            initialMillis = null,
            adjusting = false,
            onConfirm = { picked ->
                showStartPicker = false
                onStartJourney(picked)
            },
            onDismiss = { showStartPicker = false },
        )
    }
}

private fun Long.pad2(): String = toString().padStart(2, '0')

@Composable
private fun TimeChip(value: String, unit: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    icon: Int,
    badgeColor: Color,
    badgeContentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = badgeContentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 22.sp),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class RankTier(val days: Int, val title: String, val icon: Int)

private enum class RankState { ACHIEVED, CURRENT, LOCKED }

private fun rankTiers(strings: Strings): List<RankTier> = listOf(
    RankTier(0, strings.rankBeginner, R.drawable.ic_rank_beginner),
    RankTier(3, strings.rankAwakening, R.drawable.ic_rank_awakening),
    RankTier(7, strings.rankDisciplined, R.drawable.ic_rank_disciplined),
    RankTier(14, strings.rankFocused, R.drawable.ic_rank_focused),
    RankTier(21, strings.rankResilient, R.drawable.ic_rank_resilient),
    RankTier(30, strings.rankWarrior, R.drawable.ic_rank_warrior),
    RankTier(45, strings.rankGuardian, R.drawable.ic_rank_guardian),
    RankTier(60, strings.rankElite, R.drawable.ic_rank_elite),
    RankTier(90, strings.rankMaster, R.drawable.ic_rank_master),
    RankTier(120, strings.rankLegend, R.drawable.ic_rank_legend),
    RankTier(180, strings.rankGrandmaster, R.drawable.ic_rank_grandmaster),
    RankTier(365, strings.rankChampion, R.drawable.ic_rank_champion),
)

@Composable
private fun RankPage(
    strings: Strings,
    journeyStartMillis: Long?,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(journeyStartMillis) {
        if (journeyStartMillis == null) return@LaunchedEffect
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val started = journeyStartMillis != null
    val elapsed = if (journeyStartMillis == null) {
        0L
    } else {
        (nowMillis - journeyStartMillis).coerceAtLeast(0L)
    }
    val elapsedDays = elapsed / DAY_MILLIS
    val tiers = rankTiers(strings)
    val currentIndex = tiers.indexOfLast { elapsedDays >= it.days }
    val current = tiers[currentIndex]
    val next = tiers.getOrNull(currentIndex + 1)
    val fraction = if (next == null) {
        1f
    } else {
        val startMs = current.days * DAY_MILLIS
        val endMs = next.days * DAY_MILLIS
        ((elapsed - startMs).toFloat() / (endMs - startMs).toFloat()).coerceIn(0f, 1f)
    }
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "rankProgress",
    )
    val achievedCount = currentIndex + 1

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(current.icon),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.currentRank,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (next != null) {
                    val remaining = (next.days * DAY_MILLIS - elapsed).coerceAtLeast(0L)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.progressLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatRemaining(remaining, strings),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearWavyProgressIndicator(
                        progress = { animatedFraction },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                } else {
                    LinearWavyProgressIndicator(
                        progress = { animatedFraction },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.highestLevel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (!started) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.rankStartHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        RankStepStrip(
            tiers = tiers,
            currentIndex = currentIndex,
            strings = strings,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = strings.allLevels,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "$achievedCount/${tiers.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            tiers.forEachIndexed { index, tier ->
                val state = when {
                    index < currentIndex -> RankState.ACHIEVED
                    index == currentIndex -> RankState.CURRENT
                    else -> RankState.LOCKED
                }
                RankRow(
                    tier = tier,
                    state = state,
                    shape = rankItemShape(index, tiers.size),
                    strings = strings,
                )
            }
        }
    }
}

private fun rankItemShape(index: Int, count: Int): Shape {
    val large = 20.dp
    val small = 4.dp
    return when {
        count <= 1 -> RoundedCornerShape(large)
        index == 0 -> RoundedCornerShape(
            topStart = large,
            topEnd = large,
            bottomEnd = small,
            bottomStart = small,
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = small,
            topEnd = small,
            bottomEnd = large,
            bottomStart = large,
        )
        else -> RoundedCornerShape(small)
    }
}

// Previous / now / next level cards under the hero, giving the tier ladder immediate context.
@Composable
private fun RankStepStrip(
    tiers: List<RankTier>,
    currentIndex: Int,
    strings: Strings,
    modifier: Modifier = Modifier,
) {
    val current = tiers[currentIndex]
    val previous = tiers.getOrNull(currentIndex - 1)
    val next = tiers.getOrNull(currentIndex + 1)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Same widths keep the three-step rhythm; the current card is taller and larger so the
        // eye lands on "now" first without shrinking the text room of the side cards.
        RankStepCard(
            label = strings.previous,
            title = previous?.title,
            days = previous?.let { "${it.days} ${dayUnitFor(it.days.toLong(), strings)}" },
            highlighted = false,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 116.dp),
        )
        RankStepCard(
            label = strings.now,
            title = current.title,
            days = "${current.days} ${dayUnitFor(current.days.toLong(), strings)}",
            highlighted = true,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 136.dp),
        )
        RankStepCard(
            label = strings.next,
            title = next?.title,
            days = next?.let { "${it.days} ${dayUnitFor(it.days.toLong(), strings)}" },
            highlighted = false,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 116.dp),
        )
    }
}

@Composable
private fun RankStepCard(
    label: String,
    title: String?,
    days: String?,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        highlighted -> MaterialTheme.colorScheme.secondaryContainer
        title == null -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = if (highlighted) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val mutedColor = if (highlighted) {
        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (highlighted) 24.dp else 20.dp),
        color = containerColor,
        contentColor = contentColor,
        border = if (title == null) {
            null
        } else {
            BorderStroke(
                width = 1.dp,
                color = if (highlighted) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(
                    horizontal = 6.dp,
                    vertical = if (highlighted) 18.dp else 12.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = mutedColor,
                maxLines = 1,
            )
            Spacer(Modifier.height(if (highlighted) 6.dp else 4.dp))
            Text(
                text = title ?: "—",
                style = if (highlighted) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.titleMedium
                },
                fontWeight = FontWeight.Bold,
                color = if (title == null) mutedColor.copy(alpha = 0.45f) else contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 10.sp,
                    maxFontSize = if (highlighted) 22.sp else 16.sp,
                ),
            )
            Spacer(Modifier.height(if (highlighted) 6.dp else 4.dp))
            Text(
                text = days ?: "—",
                style = MaterialTheme.typography.bodySmall,
                color = if (title == null) mutedColor.copy(alpha = 0.45f) else mutedColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RankRow(tier: RankTier, state: RankState, shape: Shape, strings: Strings) {
    val containerColor = when (state) {
        RankState.CURRENT -> MaterialTheme.colorScheme.primary
        RankState.ACHIEVED -> MaterialTheme.colorScheme.secondaryContainer
        RankState.LOCKED -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = when (state) {
        RankState.CURRENT -> MaterialTheme.colorScheme.onPrimary
        RankState.ACHIEVED -> MaterialTheme.colorScheme.onSecondaryContainer
        RankState.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when (state) {
                            RankState.CURRENT -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)
                            RankState.ACHIEVED -> MaterialTheme.colorScheme.primary
                            RankState.LOCKED -> MaterialTheme.colorScheme.surfaceContainerHighest
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(tier.icon),
                    contentDescription = null,
                    tint = when (state) {
                        RankState.CURRENT -> MaterialTheme.colorScheme.onPrimary
                        RankState.ACHIEVED -> MaterialTheme.colorScheme.onPrimary
                        RankState.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tier.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${tier.days} ${dayUnitFor(tier.days.toLong(), strings)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.78f),
                )
            }
            when (state) {
                RankState.CURRENT -> {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f),
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Text(
                            text = strings.currentLevel,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                RankState.ACHIEVED -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                RankState.LOCKED -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(
    strings: Strings,
    themeMode: ThemeMode,
    language: Language,
    journeyStartMillis: Long?,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (Language) -> Unit,
    onAdjustJourneyStart: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showStartPicker by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SettingsCard(
            icon = R.drawable.ic_palette,
            title = strings.appearance,
            description = strings.appearanceDescription,
        ) {
            val modes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
            ExpressiveSegmentedControl(
                options = modes,
                selected = themeMode,
                onSelect = onThemeModeChange,
                modifier = Modifier.fillMaxWidth(),
                optionLabel = { mode ->
                    when (mode) {
                        ThemeMode.SYSTEM -> strings.system
                        ThemeMode.LIGHT -> strings.light
                        ThemeMode.DARK -> strings.dark
                    }
                },
            )
        }

        SettingsCard(
            icon = R.drawable.ic_language,
            title = strings.language,
            description = strings.languageDescription,
        ) {
            ExpressiveSegmentedControl(
                options = Language.entries.toList(),
                selected = language,
                onSelect = onLanguageChange,
                modifier = Modifier.fillMaxWidth(),
                optionLabel = { it.label },
            )
        }

        if (journeyStartMillis != null) {
            SettingsCard(
                icon = R.drawable.ic_calendar,
                title = strings.journeyStart,
                description = strings.journeyStartDescription,
            ) {
                Surface(
                    onClick = { showStartPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.startedOn,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${formatStartDate(journeyStartMillis, language)} · ${
                                    formatStartTime(journeyStartMillis, language)
                                }",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_edit),
                                    contentDescription = strings.edit,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        AboutCard(strings = strings)
    }

    if (showStartPicker && journeyStartMillis != null) {
        JourneyStartPickerDialog(
            strings = strings,
            language = language,
            initialMillis = journeyStartMillis,
            adjusting = true,
            onConfirm = { picked ->
                showStartPicker = false
                onAdjustJourneyStart(picked)
            },
            onDismiss = { showStartPicker = false },
        )
    }
}

/**
 * Material 3 Expressive single-choice control in the same style as the theme
 * picker in xyz.mpv.rex's Appearance screen. Every option is its own 48dp shape
 * with a 4dp gap showing the card behind it. Only the selected option is a full
 * capsule; unselected options have 10dp inner corners, and the outer end of the
 * control keeps the capsule curve (see [segmentShape]). Material3 1.4.0 has no
 * public Expressive segmented button, so this is built from stable foundation
 * primitives.
 */
@Composable
private fun <T> ExpressiveSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: @Composable (T) -> String,
) {
    val lastIndex = options.lastIndex
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            val containerColor =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainerHighest
            val contentColor =
                if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(segmentShape(index, lastIndex, isSelected))
                    .background(containerColor)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) },
                    )
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = optionLabel(option),
                    color = contentColor,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Only the selected option is a full capsule. Unselected options use 10dp
 * corners where they face another option, while the first option's left side
 * and the last option's right side keep the 24dp capsule curve of the whole
 * control, so the outer ends still look like a pill even when unselected.
 */
private fun segmentShape(index: Int, lastIndex: Int, selected: Boolean): Shape {
    if (selected || lastIndex == 0) return CircleShape
    return when (index) {
        0 -> RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 10.dp,
            bottomEnd = 10.dp,
            bottomStart = 24.dp,
        )
        lastIndex -> RoundedCornerShape(
            topStart = 10.dp,
            topEnd = 24.dp,
            bottomEnd = 24.dp,
            bottomStart = 10.dp,
        )
        else -> RoundedCornerShape(10.dp)
    }
}

@Composable
private fun SettingsCard(
    icon: Int,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionHeader(icon = icon, title = title, description = description)
            Spacer(Modifier.height(20.dp))
            content()
        }
    }
}

@Composable
private fun SectionHeader(icon: Int, title: String, description: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(44.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AboutCard(strings: Strings) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionHeader(
                icon = R.drawable.ic_info,
                title = strings.about,
                description = "${strings.version} ${BuildConfig.VERSION_NAME}",
            )
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "M",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Mukti",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = strings.aboutDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(16.dp))
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = strings.builtWith,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// Press the Preview button in the editor toolbar to render these through the Compose interpreter.
@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun AppPreview() {
    MuktiApp(
        state = MuktiUiState(
            themeMode = ThemeMode.LIGHT,
            language = Language.ENGLISH,
            selectedTab = SETTINGS_TAB,
        ),
        onSelectTab = {},
        onThemeModeChange = {},
        onLanguageChange = {},
        onStartJourney = {},
        onAdjustJourneyStart = {},
        onResetJourney = { _, _ -> },
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun AppDarkPreview() {
    MuktiApp(
        state = MuktiUiState(
            themeMode = ThemeMode.DARK,
            language = Language.ENGLISH,
            selectedTab = SETTINGS_TAB,
        ),
        onSelectTab = {},
        onThemeModeChange = {},
        onLanguageChange = {},
        onStartJourney = {},
        onAdjustJourneyStart = {},
        onResetJourney = { _, _ -> },
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun SettingsLightPreview() {
    MuktiTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsPage(
                strings = stringsFor(Language.ENGLISH),
                themeMode = ThemeMode.SYSTEM,
                language = Language.ENGLISH,
                journeyStartMillis = null,
                onThemeModeChange = {},
                onLanguageChange = {},
                onAdjustJourneyStart = {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun HomeRunningPreview() {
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
private fun SettingsDarkPreview() {
    MuktiTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsPage(
                strings = stringsFor(Language.BENGALI),
                themeMode = ThemeMode.DARK,
                language = Language.BENGALI,
                journeyStartMillis = System.currentTimeMillis() - 8L * DAY_MILLIS,
                onThemeModeChange = {},
                onLanguageChange = {},
                onAdjustJourneyStart = {},
            )
        }
    }
}
