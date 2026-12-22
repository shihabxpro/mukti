@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.shihab.mukti.ErrorTonalContainer
import com.shihab.mukti.ErrorTonalContent
import com.shihab.mukti.Language
import com.shihab.mukti.MuktiTheme
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.ThemeMode
import com.shihab.mukti.data.ResetEvent
import com.shihab.mukti.stringsFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt
import android.text.format.DateFormat as AndroidDateFormat

@Composable
internal fun HomePage(
    strings: Strings,
    language: Language,
    journeyStartMillis: Long?,
    bestStreakMillis: Long,
    completedCleanMillis: Long,
    resetCount: Int,
    onStartJourney: (Long?) -> Unit,
    onResetJourney: (String?, Long) -> Unit,
    modifier: Modifier = Modifier,
    celebratedTierDays: Int = 0,
    onTierCelebrated: (Int) -> Unit = {},
) {
    val startMillis = journeyStartMillis
    // Everything on this page except the seconds chip moves at minute granularity, so the
    // page-level clock snaps to each elapsed-minute boundary instead of recomposing the
    // whole screen every second. Seconds tick inside their own small chip below.
    var minuteNow by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startMillis) {
        if (startMillis == null) return@LaunchedEffect
        while (true) {
            val now = System.currentTimeMillis()
            minuteNow = now
            val elapsedNow = (now - startMillis).coerceAtLeast(0L)
            delay(MINUTE_MILLIS - (elapsedNow % MINUTE_MILLIS))
        }
    }

    val started = startMillis != null
    val elapsed = if (startMillis == null) {
        0L
    } else {
        (minuteNow - startMillis).coerceAtLeast(0L)
    }
    val days = elapsed / DAY_MILLIS
    val hours = (elapsed / (60L * 60L * 1000L)) % 24L
    val minutes = (elapsed / (60L * 1000L)) % 60L
    val overallBest = maxOf(bestStreakMillis, elapsed)
    val totalClean = completedCleanMillis + elapsed
    val progress = milestoneProgress(elapsed)
    // Quantized to 0.1% so the spring retargets only when the bar visibly moves, not on
    // every clock tick.
    val progressTarget = if (started) {
        (progress.fraction * 1000f).roundToInt() / 1000f
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "homeMilestoneProgress",
    )
    var showResetDialog by remember { mutableStateOf(false) }
    var showReasonDialog by remember { mutableStateOf(false) }
    var pendingResetAt by remember { mutableStateOf(0L) }
    var showStartPicker by remember { mutableStateOf(false) }
    var celebrationTier by remember { mutableStateOf<RankTier?>(null) }

    val density = LocalDensity.current
    val ringStroke = remember(density) {
        with(density) { Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round) }
    }
    val tiers = remember(strings) { rankTiers(strings) }
    val elapsedDays = elapsed / DAY_MILLIS
    val currentTierIndex = tiers.indexOfLast { elapsedDays >= it.days }
    val currentTier = tiers[currentTierIndex]

    // Light milestone: the first time the streak reaches a level past Beginner,
    // mark it celebrated once and show the tier-up dialog. Adjusting the start back
    // or resetting (which clears celebratedTierDays) behaves cleanly.
    LaunchedEffect(started, currentTierIndex, celebratedTierDays) {
        val tier = tiers[currentTierIndex]
        if (started && tier.days > 0 && tier.days > celebratedTierDays) {
            celebrationTier = tier
            onTierCelebrated(tier.days)
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLargeIncreased,
            color = MaterialTheme.colorScheme.surfaceContainer,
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
                        RankBadge(
                            icon = currentTier.icon,
                            badgeSize = 44.dp,
                            iconSize = 24.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.currentRank,
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = currentTier.title,
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = strings.activeLabel,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                maxLines = 1,
                            )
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
                            val countFadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                            AnimatedContent(
                                targetState = days,
                                transitionSpec = {
                                    fadeIn(animationSpec = countFadeSpec) togetherWith
                                        fadeOut(animationSpec = countFadeSpec)
                                },
                                label = "homeDays",
                            ) { dayCount ->
                                Text(
                                    text = dayCount.toString(),
                                    style = MaterialTheme.typography.displayLargeEmphasized,
                                )
                            }
                            Text(
                                text = dayUnitFor(days, strings),
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.size(92.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            // The cookie turns slowly behind the sprout, which stays upright.
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .shapeSpin()
                                    .clip(IconBadgeShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                            )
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
                        SecondsChip(
                            startMillis = startMillis ?: 0L,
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
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${progress.nextDays} ${dayUnitFor(progress.nextDays.toLong(), strings)}",
                            style = MaterialTheme.typography.labelLargeEmphasized,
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
                        style = MaterialTheme.typography.headlineSmallEmphasized,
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
                    // Filled M3 button with the Expressive press morph: pill at rest, tighter
                    // corners while pressed (ButtonDefaults.shapes()).
                    Button(
                        onClick = { onStartJourney(null) },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_forward),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.startToday,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showStartPicker = true },
                        shapes = ButtonDefaults.shapes(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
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
                            style = MaterialTheme.typography.labelLargeEmphasized,
                        )
                    }
                }
            }
        }

        // Segmented row: the cards share the Rank list's connected-strip shape language, turned
        // horizontal — outer ends round at 20dp, corners facing a neighbour at 4dp, with the
        // list's 4dp gap.
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            StatCard(
                value = formatDuration(overallBest, strings),
                label = strings.bestStreak,
                icon = R.drawable.ic_rank_warrior,
                badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = segmentedRowShape(0, 3),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                value = formatDuration(totalClean, strings),
                label = strings.totalClean,
                icon = R.drawable.ic_calendar_check,
                badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                shape = segmentedRowShape(1, 3),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                value = resetCount.toString(),
                label = strings.resets,
                icon = R.drawable.ic_reset,
                badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = segmentedRowShape(2, 3),
                modifier = Modifier.weight(1f),
            )
        }

        if (started) {
            FilledTonalButton(
                onClick = { showResetDialog = true },
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = ErrorTonalContainer,
                    contentColor = ErrorTonalContent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_reset),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.reset,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.resetDialogTitle, style = MaterialTheme.typography.headlineSmallEmphasized) },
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

    celebrationTier?.let { tier ->
        TierUpDialog(
            strings = strings,
            tier = tier,
            onDismiss = { celebrationTier = null },
        )
    }
}

// Only the seconds chip needs a per-second clock. Keeping the ticker inside this leaf
// recomposes just this chip each second; the rest of Home updates on the minute boundary.
@Composable
private fun SecondsChip(
    startMillis: Long,
    unit: String,
    modifier: Modifier = Modifier,
) {
    var seconds by remember(startMillis) {
        mutableLongStateOf(((System.currentTimeMillis() - startMillis).coerceAtLeast(0L) / 1000L) % 60L)
    }
    LaunchedEffect(startMillis) {
        while (true) {
            val now = System.currentTimeMillis()
            val elapsed = (now - startMillis).coerceAtLeast(0L)
            seconds = (elapsed / 1000L) % 60L
            // Snap to the next whole elapsed second so the chip never drifts.
            delay(1000L - (elapsed % 1000L))
        }
    }
    TimeChip(value = seconds.pad2(), unit = unit, modifier = modifier)
}

internal fun Long.pad2(): String = toString().padStart(2, '0')

@Composable
internal fun TimeChip(value: String, unit: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val valueFadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    fadeIn(animationSpec = valueFadeSpec) togetherWith
                        fadeOut(animationSpec = valueFadeSpec)
                },
                label = "timeChipValue",
            ) { shownValue ->
                Text(
                    text = shownValue,
                    style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
            }
            Text(
                text = unit,
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun StatCard(
    value: String,
    label: String,
    icon: Int,
    badgeColor: Color,
    badgeContentColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val haptic = LocalHapticFeedback.current

    // Expressive touch: pressing dips the card 4% and grows the badge a touch; holding for a
    // long press ticks haptics, spins the cookie one full turn on the expressive decelerate
    // curve and pops the glyph. Everything settles back on release.
    var pressed by remember { mutableStateOf(false) }
    var longPressCount by remember { mutableIntStateOf(0) }
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = motion.defaultSpatialSpec(),
        label = "statPress",
    )
    val spin = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(longPressCount) {
        if (longPressCount == 0) return@LaunchedEffect
        launch {
            // One full turn on the M3 emphasized decelerate curve: quick launch, long settle.
            spin.snapTo(0f)
            spin.animateTo(
                targetValue = 360f,
                animationSpec = tween(
                    durationMillis = 700,
                    easing = CubicBezierEasing(0.2f, 0f, 0f, 1f),
                ),
            )
        }
        launch {
            pop.snapTo(1.24f)
            pop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                val s = 1f - 0.04f * pressProgress
                scaleX = s
                scaleY = s
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        longPressCount++
                    },
                )
            },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                // The cookie swells with the press and spins on a long press; the glyph on top
                // stays upright.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            val s = 1f + 0.08f * pressProgress
                            scaleX = s
                            scaleY = s
                            rotationZ = spin.value
                        }
                        .clip(IconBadgeShape)
                        .background(badgeColor),
                )
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = badgeContentColor,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = pop.value
                            scaleY = pop.value
                        },
                )
            }
            Spacer(Modifier.height(8.dp))
            val valueFadeSpec = motion.defaultEffectsSpec<Float>()
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    fadeIn(animationSpec = valueFadeSpec) togetherWith
                        fadeOut(animationSpec = valueFadeSpec)
                },
                label = "statValue",
            ) { shownValue ->
                Text(
                    text = shownValue,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 22.sp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmallEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
