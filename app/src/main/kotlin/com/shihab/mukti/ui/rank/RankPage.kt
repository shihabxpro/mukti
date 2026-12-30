@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.rank

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.domain.DAY_MILLIS
import com.shihab.mukti.domain.MINUTE_MILLIS
import com.shihab.mukti.domain.RankState
import com.shihab.mukti.domain.RankTier
import com.shihab.mukti.domain.currentRankIndex
import com.shihab.mukti.domain.rankStateAt
import com.shihab.mukti.domain.rankTiers
import com.shihab.mukti.ui.common.dayUnitFor
import com.shihab.mukti.ui.common.formatRemaining
import com.shihab.mukti.ui.components.FloatingToolbarContentClearance
import com.shihab.mukti.ui.components.IconBadgeShape
import com.shihab.mukti.ui.components.RankBadge
import com.shihab.mukti.ui.components.rankItemShape
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
internal fun RankPage(
    strings: Strings,
    journeyStartMillis: Long?,
    modifier: Modifier = Modifier,
) {
    val startMillis = journeyStartMillis
    // Rank text only moves at minute granularity (then hours, then days), so tick on the
    // elapsed-minute boundary instead of recomposing the page once a second.
    var minuteNow by remember(startMillis) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startMillis) {
        if (startMillis == null) return@LaunchedEffect
        while (true) {
            val elapsedNow = (System.currentTimeMillis() - startMillis).coerceAtLeast(0L)
            delay(MINUTE_MILLIS - (elapsedNow % MINUTE_MILLIS))
            minuteNow = System.currentTimeMillis()
        }
    }

    val started = startMillis != null
    val elapsed = if (startMillis == null) {
        0L
    } else {
        (minuteNow - startMillis).coerceAtLeast(0L)
    }
    val tiers = remember(strings) { rankTiers(strings) }
    val currentIndex = currentRankIndex(tiers, elapsed)
    val current = tiers[currentIndex]
    val next = tiers.getOrNull(currentIndex + 1)
    val fraction = if (next == null) {
        1f
    } else {
        val startMs = current.days * DAY_MILLIS
        val endMs = next.days * DAY_MILLIS
        ((elapsed - startMs).toFloat() / (endMs - startMs).toFloat()).coerceIn(0f, 1f)
    }
    // Quantized to 0.1% so the spring retargets only when the bar visibly moves.
    val animatedFraction by animateFloatAsState(
        targetValue = (fraction * 1000f).roundToInt() / 1000f,
        animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "rankProgress",
    )
    val achievedCount = currentIndex + 1

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = FloatingToolbarContentClearance),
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
                    .padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RankBadge(
                        icon = current.icon,
                        badgeSize = 84.dp,
                        iconSize = 40.dp,
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.currentRank,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        val titleFadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                        AnimatedContent(
                            targetState = current.title,
                            transitionSpec = {
                                fadeIn(animationSpec = titleFadeSpec) togetherWith
                                    fadeOut(animationSpec = titleFadeSpec)
                            },
                            label = "rankHeroTitle",
                        ) { shownTitle ->
                            Text(
                                text = shownTitle,
                                style = MaterialTheme.typography.headlineMediumEmphasized,
                            )
                        }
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
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatRemaining(remaining, strings),
                            style = MaterialTheme.typography.labelMediumEmphasized,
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
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (!started) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.rankStartHint,
                        style = MaterialTheme.typography.bodySmallEmphasized,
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
                style = MaterialTheme.typography.titleMediumEmphasized,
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
                val state = rankStateAt(index, currentIndex)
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

// Previous / now / next level cards under the hero, giving the tier ladder immediate context.
@Composable
internal fun RankStepStrip(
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
internal fun RankStepCard(
    label: String,
    title: String?,
    days: String?,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        highlighted -> MaterialTheme.colorScheme.secondaryContainer
        title == null -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.surfaceContainer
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
        shape = if (highlighted) {
            MaterialTheme.shapes.extraLarge
        } else {
            MaterialTheme.shapes.largeIncreased
        },
        color = containerColor,
        contentColor = contentColor,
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
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = mutedColor,
                maxLines = 1,
            )
            Spacer(Modifier.height(if (highlighted) 6.dp else 4.dp))
            Text(
                text = title ?: "—",
                style = if (highlighted) {
                    MaterialTheme.typography.titleLargeEmphasized
                } else {
                    MaterialTheme.typography.titleMediumEmphasized
                },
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
                style = MaterialTheme.typography.bodySmallEmphasized,
                color = if (title == null) mutedColor.copy(alpha = 0.45f) else mutedColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun RankRow(tier: RankTier, state: RankState, shape: Shape, strings: Strings) {
    val containerColor = when (state) {
        RankState.CURRENT -> MaterialTheme.colorScheme.primary
        RankState.ACHIEVED -> MaterialTheme.colorScheme.secondaryContainer
        RankState.LOCKED -> MaterialTheme.colorScheme.surfaceContainer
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
                    .clip(IconBadgeShape)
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
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                Text(
                    text = "${tier.days} ${dayUnitFor(tier.days.toLong(), strings)}",
                    style = MaterialTheme.typography.bodySmallEmphasized,
                    color = contentColor.copy(alpha = 0.78f),
                )
            }
            when (state) {
                RankState.CURRENT -> {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f),
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Text(
                            text = strings.currentLevel,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmallEmphasized,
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
