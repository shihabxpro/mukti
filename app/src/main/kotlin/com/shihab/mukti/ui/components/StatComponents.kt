@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shihab.mukti.ui.common.pad2
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Only the seconds chip needs a per-second clock. Keeping the ticker inside this leaf
// recomposes just this chip each second; the rest of Home updates on the minute boundary.
@Composable
internal fun SecondsChip(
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
