@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.dialogs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.shihab.mukti.Strings
import com.shihab.mukti.domain.RankTier
import com.shihab.mukti.ui.components.IconBadgeShape
import com.shihab.mukti.ui.components.shapeSpin
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

private const val CONFETTI_COUNT = 14
private const val CONFETTI_BASE_DP = 10f

private data class ConfettiPiece(
    val angleDeg: Float,
    val distance: Float,
    val sizeDp: Float,
    val spinDeg: Float,
    val colorSlot: Int,
    val delay: Float,
    val drift: Float,
)

// Roughly 12–14s of breathing space is the dialog's whole life; keep the confetti
// deterministic so the burst is identical every time a level is reached.
private val CONFETTI_PIECES = List(CONFETTI_COUNT) { index ->
    ConfettiPiece(
        angleDeg = index * 360f / CONFETTI_COUNT + (index % 3) * 9f - 6f,
        distance = 0.52f + (index % 4) * 0.15f,
        sizeDp = 7f + (index % 3) * 1.7f,
        spinDeg = if (index % 2 == 0) 220f else -190f,
        colorSlot = index % 3,
        delay = (index % 5) * 0.035f,
        drift = 0.22f + (index % 3) * 0.08f,
    )
}

/**
 * Light milestone moment: one tier-up dialog per level reached. A spinning
 * tier badge sits under a short burst of cookie confetti; closing it is the
 * whole interaction, nothing else changes in the app.
 */
@Composable
internal fun TierUpDialog(
    strings: Strings,
    tier: RankTier,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val burst = remember { Animatable(0f) }
    val enter = remember { Animatable(0.6f) }

    val shape = IconBadgeShape
    val cookiePath = remember(shape, density, layoutDirection) {
        val side = with(density) { CONFETTI_BASE_DP.dp.toPx() }
        when (val outline = shape.createOutline(Size(side, side), layoutDirection, density)) {
            is Outline.Generic -> outline.path
            is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
            is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
        }
    }
    val confettiColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
    )

    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        launch {
            burst.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            )
        }
        enter.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLargeIncreased,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = size.minDimension * 0.46f
                        val half = CONFETTI_BASE_DP.dp.toPx() / 2f
                        val progress = burst.value
                        val pieces = CONFETTI_PIECES
                        for (piece in pieces) {
                            val local = ((progress - piece.delay) / (1f - piece.delay))
                                .coerceIn(0f, 1f)
                            if (local <= 0f) continue
                            val ease = 1f - (1f - local) * (1f - local)
                            val angle = Math.toRadians(piece.angleDeg.toDouble())
                            val radius = maxRadius * piece.distance * ease
                            val x = center.x + cos(angle).toFloat() * radius
                            val y = center.y + sin(angle).toFloat() * radius +
                                size.height * 0.10f * piece.drift * ease
                            val alpha = (1f - local * local).coerceIn(0f, 1f)
                            val scaleFactor = (piece.sizeDp / CONFETTI_BASE_DP) *
                                (0.6f + 0.4f * ease)
                            val tint: Color = confettiColors[piece.colorSlot]
                            translate(left = x - half, top = y - half) {
                                rotate(
                                    degrees = piece.spinDeg * ease,
                                    pivot = Offset(half, half),
                                ) {
                                    scale(
                                        scaleX = scaleFactor,
                                        scaleY = scaleFactor,
                                        pivot = Offset(half, half),
                                    ) {
                                        drawPath(
                                            path = cookiePath,
                                            color = tint,
                                            alpha = alpha,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                val s = enter.value
                                scaleX = s
                                scaleY = s
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .shapeSpin(periodMillis = 8000)
                                .clip(IconBadgeShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                        )
                        Icon(
                            painter = painterResource(tier.icon),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }

                Text(
                    text = strings.tierUpTitle,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tier.title,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = String.format(Locale.ROOT, strings.tierUpBody, tier.days),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(
                        text = strings.tierUpAction,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                    )
                }
            }
        }
    }
}
