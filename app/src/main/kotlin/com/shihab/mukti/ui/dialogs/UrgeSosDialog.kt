@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.dialogs

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.domain.MINUTE_MILLIS
import com.shihab.mukti.ui.common.pad2
import com.shihab.mukti.ui.components.IconBadgeShape
import com.shihab.mukti.ui.components.shapeSpin
import com.shihab.mukti.ui.components.ExpressiveSegmentedControl
import java.util.Locale
import kotlinx.coroutines.delay

private const val INHALE_MILLIS = 4_000
private const val HOLD_MILLIS = 4_000
private const val EXHALE_MILLIS = 6_000
private const val BREATH_ROUNDS = 5

private const val PHASE_INHALE = 0
private const val PHASE_HOLD = 1
private const val PHASE_EXHALE = 2

private const val MODE_BREATH = 0
private const val MODE_TIMER = 1
private const val MODE_ACTIONS = 2

private val TIMER_PRESETS = listOf(5, 10, 15)
private val URGE_MODES = listOf(MODE_BREATH, MODE_TIMER, MODE_ACTIONS)

private data class QuickActivity(val title: String, val body: String, val icon: Int)

/**
 * Full-screen Urge SOS: three quiet tools on one calm canvas — a 5-round 4-4-6
 * breath guide that waits for an explicit start, a short wait-it-out timer, and
 * a handful of physical actions. The user's own reason line stays pinned at the
 * bottom. No counters, no logging — closing the screen leaves no trace.
 */
@Composable
internal fun UrgeSosDialog(
    strings: Strings,
    onDismiss: () -> Unit,
) {
    val view = LocalView.current
    val lightBars = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    // The full-screen dialog is its own window; match its bar icon contrast to the
    // surface it paints (otherwise light icons vanish on the light page).
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightBars
                isAppearanceLightNavigationBars = lightBars
            }
        }
    }

    val density = LocalDensity.current
    val ringStroke = remember(density) {
        with(density) { Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round) }
    }

    var mode by remember { mutableIntStateOf(MODE_BREATH) }

    // --- Breath guide: idle until the user taps Start, then 5 rounds of 4-4-6.
    var breathStarted by remember { mutableStateOf(false) }
    var breathRunKey by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    var phase by remember { mutableIntStateOf(PHASE_INHALE) }
    val phaseProgress = remember { Animatable(0f) }
    val breathDone = breathStarted && round >= BREATH_ROUNDS

    LaunchedEffect(breathRunKey) {
        if (breathRunKey == 0) return@LaunchedEffect
        for (index in 0 until BREATH_ROUNDS) {
            phase = PHASE_INHALE
            phaseProgress.snapTo(0f)
            phaseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(INHALE_MILLIS, easing = FastOutSlowInEasing),
            )
            phase = PHASE_HOLD
            delay(HOLD_MILLIS.toLong())
            phase = PHASE_EXHALE
            phaseProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(EXHALE_MILLIS, easing = FastOutSlowInEasing),
            )
            round = index + 1
        }
    }

    val startBreath: () -> Unit = {
        round = 0
        phase = PHASE_INHALE
        breathStarted = true
        breathRunKey++
    }
    val stopBreath: () -> Unit = {
        breathRunKey = 0
        breathStarted = false
        round = 0
    }

    // --- Wait-it-out timer: continues while other tools are open, never saved.
    var presetMinutes by remember { mutableIntStateOf(5) }
    var timerTotalMillis by remember { mutableLongStateOf(MINUTE_MILLIS * 5) }
    var timerRemaining by remember { mutableLongStateOf(0L) }
    var timerStarted by remember { mutableStateOf(false) }
    var timerRunning by remember { mutableStateOf(false) }
    var timerDone by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        if (!timerRunning) return@LaunchedEffect
        val startRemaining = timerRemaining
        val startElapsed = SystemClock.elapsedRealtime()
        while (true) {
            delay(200L)
            val left = startRemaining - (SystemClock.elapsedRealtime() - startElapsed)
            if (left <= 0L) {
                timerRemaining = 0L
                timerRunning = false
                timerDone = true
                break
            }
            timerRemaining = left
        }
    }

    val startTimer: () -> Unit = {
        timerTotalMillis = presetMinutes * MINUTE_MILLIS
        timerRemaining = timerTotalMillis
        timerStarted = true
        timerDone = false
        timerRunning = true
    }
    val restartTimer: () -> Unit = {
        timerRemaining = timerTotalMillis
        timerDone = false
        timerRunning = true
    }
    val cancelTimer: () -> Unit = {
        timerRunning = false
        timerStarted = false
        timerDone = false
        timerRemaining = 0L
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.urgeScreenTitle,
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    IconButton(
                        onClick = onDismiss,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = strings.close,
                        )
                    }
                }

                ExpressiveSegmentedControl(
                    options = URGE_MODES,
                    selected = mode,
                    onSelect = { mode = it },
                    modifier = Modifier.fillMaxWidth(),
                    optionLabel = { option ->
                        when (option) {
                            MODE_BREATH -> strings.urgeModeBreath
                            MODE_TIMER -> strings.urgeModeTimer
                            else -> strings.urgeModeActions
                        }
                    },
                )

                Spacer(Modifier.height(12.dp))

                val modeFade = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                AnimatedContent(
                    targetState = mode,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    transitionSpec = { fadeIn(modeFade) togetherWith fadeOut(modeFade) },
                    label = "urgeMode",
                ) { activeMode ->
                    when (activeMode) {
                        MODE_BREATH -> UrgeBreathMode(
                            strings = strings,
                            ringStroke = ringStroke,
                            phase = phase,
                            round = round,
                            progress = { if (breathStarted) phaseProgress.value else 0f },
                            badgeScale = {
                                if (breathStarted) 0.74f + 0.26f * phaseProgress.value else 1f
                            },
                            started = breathStarted,
                            done = breathDone,
                            onStart = startBreath,
                            onStop = stopBreath,
                            onDismiss = onDismiss,
                        )
                        MODE_TIMER -> UrgeTimerMode(
                            strings = strings,
                            ringStroke = ringStroke,
                            presetMinutes = presetMinutes,
                            onPresetSelect = { presetMinutes = it },
                            remaining = { timerRemaining },
                            timerProgress = {
                                if (timerTotalMillis > 0L) {
                                    ((timerTotalMillis - timerRemaining).toFloat() /
                                        timerTotalMillis.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                            },
                            started = timerStarted,
                            running = timerRunning,
                            done = timerDone,
                            onStart = startTimer,
                            onAgain = restartTimer,
                            onPauseResume = { timerRunning = !timerRunning },
                            onCancel = cancelTimer,
                            onDismiss = onDismiss,
                        )
                        else -> UrgeActionsMode(strings = strings)
                    }
                }
            }
        }
    }
}

@Composable
private fun UrgeRing(
    progress: () -> Float,
    badgeScale: () -> Float,
    iconRes: Int,
    ringStroke: Stroke,
    modifier: Modifier = Modifier,
    showRing: Boolean = true,
) {
    Box(
        modifier = modifier.size(208.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (showRing) {
            CircularWavyProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                stroke = ringStroke,
                trackStroke = ringStroke,
                gapSize = 6.dp,
                wavelength = 30.dp,
                amplitude = { p -> if (p <= 0.001f || p >= 0.995f) 0f else 1f },
            )
        }
        Box(
            modifier = Modifier
                .size(136.dp)
                .graphicsLayer {
                    val s = badgeScale()
                    scaleX = s
                    scaleY = s
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .shapeSpin()
                    .clip(IconBadgeShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            )
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(44.dp),
            )
        }
    }
}

@Composable
private fun UrgeBreathMode(
    strings: Strings,
    ringStroke: Stroke,
    phase: Int,
    round: Int,
    progress: () -> Float,
    badgeScale: () -> Float,
    started: Boolean,
    done: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (done) {
        UrgeDoneBlock(
            strings = strings,
            ringStroke = ringStroke,
            onAgain = onStart,
            onDismiss = onDismiss,
        )
        return
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        UrgeRing(
            progress = progress,
            badgeScale = badgeScale,
            iconRes = R.drawable.ic_breath,
            ringStroke = ringStroke,
        )
        Spacer(Modifier.height(18.dp))
        if (!started) {
            Text(
                text = strings.urgeBreathReadyTitle,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.urgeBreathReadyBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onStart,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = strings.urgeStart,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        } else {
            val phaseLabel = when (phase) {
                PHASE_INHALE -> strings.urgeInhale
                PHASE_HOLD -> strings.urgeHold
                else -> strings.urgeExhale
            }
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(BREATH_ROUNDS) { index ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (index <= round) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                            ),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onStop) {
                Text(
                    text = strings.urgeStop,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        }
    }
}

@Composable
private fun UrgeTimerMode(
    strings: Strings,
    ringStroke: Stroke,
    presetMinutes: Int,
    onPresetSelect: (Int) -> Unit,
    remaining: () -> Long,
    timerProgress: () -> Float,
    started: Boolean,
    running: Boolean,
    done: Boolean,
    onStart: () -> Unit,
    onAgain: () -> Unit,
    onPauseResume: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
) {
    // The ticker refreshes the remaining millis several times a second for the ring, but
    // the countdown text only changes once per second; deriving the whole-second value
    // keeps this screen from recomposing on every tick.
    val displaySeconds by remember {
        derivedStateOf { ((remaining() + 999L) / 1000L).coerceAtLeast(0L) }
    }
    if (done) {
        UrgeDoneBlock(
            strings = strings,
            ringStroke = ringStroke,
            onAgain = onAgain,
            onDismiss = onDismiss,
        )
        return
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        UrgeRing(
            progress = { if (started) timerProgress() else 0f },
            badgeScale = { 1f },
            iconRes = R.drawable.ic_timer,
            ringStroke = ringStroke,
        )
        Spacer(Modifier.height(18.dp))
        if (!started) {
            Text(
                text = strings.urgeTimerReadyTitle,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.urgeTimerReadyBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            ExpressiveSegmentedControl(
                options = TIMER_PRESETS,
                selected = presetMinutes,
                onSelect = onPresetSelect,
                modifier = Modifier.fillMaxWidth(),
                optionLabel = { String.format(Locale.ROOT, strings.urgeTimerMin, it) },
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onStart,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = strings.urgeStart,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        } else {
            val totalSeconds = displaySeconds
            val minutesPart = totalSeconds / 60L
            val secondsPart = totalSeconds % 60L
            Text(
                text = minutesPart.pad2() + ":" + secondsPart.pad2(),
                style = MaterialTheme.typography.headlineLargeEmphasized.copy(
                    fontFeatureSettings = "tnum",
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.urgeTimerRunningHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onPauseResume,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(
                        text = if (running) strings.urgeTimerPause else strings.urgeTimerResume,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(
                        text = strings.cancel,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }
            }
        }
    }
}

@Composable
private fun UrgeDoneBlock(
    strings: Strings,
    ringStroke: Stroke,
    onAgain: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        UrgeRing(
            progress = { 1f },
            badgeScale = { 1f },
            iconRes = R.drawable.ic_check,
            ringStroke = ringStroke,
            showRing = false,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = strings.urgeDoneTitle,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.urgeDoneBody,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FilledTonalButton(
                onClick = onAgain,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
            ) {
                Text(
                    text = strings.urgeAgain,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
            Button(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
            ) {
                Text(
                    text = strings.urgeFeelsBetter,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        }
    }
}

@Composable
private fun UrgeActionsMode(strings: Strings) {
    val activities = remember(strings) {
        listOf(
            QuickActivity(strings.urgeActLeaveTitle, strings.urgeActLeaveBody, R.drawable.ic_exit),
            QuickActivity(strings.urgeActWaterTitle, strings.urgeActWaterBody, R.drawable.ic_drop),
            QuickActivity(strings.urgeActPushupsTitle, strings.urgeActPushupsBody, R.drawable.ic_bolt),
            QuickActivity(strings.urgeActWalkTitle, strings.urgeActWalkBody, R.drawable.ic_walk),
            QuickActivity(strings.urgeActCallTitle, strings.urgeActCallBody, R.drawable.ic_call),
            QuickActivity(strings.urgeActSeeTitle, strings.urgeActSeeBody, R.drawable.ic_eye),
        )
    }
    var expanded by remember { mutableIntStateOf(-1) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 2.dp, bottom = 10.dp),
    ) {
        itemsIndexed(activities) { index, activity ->
            val open = expanded == index
            val shape: Shape = MaterialTheme.shapes.largeIncreased
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable { expanded = if (open) -1 else index },
                shape = shape,
                color = if (open) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                ) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .shapeSpin()
                                .clip(IconBadgeShape)
                                .background(
                                    if (open) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                ),
                        )
                        Icon(
                            painter = painterResource(activity.icon),
                            contentDescription = null,
                            tint = if (open) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AnimatedVisibility(visible = open) {
                        Column {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = activity.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(
                                    alpha = 0.82f,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
