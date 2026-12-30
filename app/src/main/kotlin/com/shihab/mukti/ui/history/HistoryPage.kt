@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.history

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.data.model.Language
import com.shihab.mukti.data.model.ResetEvent
import com.shihab.mukti.domain.MINUTE_MILLIS
import com.shihab.mukti.ui.common.formatElapsedShort
import com.shihab.mukti.ui.common.formatStartDate
import com.shihab.mukti.ui.common.formatStartTime
import com.shihab.mukti.ui.common.reasonLabelFor
import com.shihab.mukti.ui.components.FloatingToolbarContentClearance
import com.shihab.mukti.ui.components.IconBadgeShape
import com.shihab.mukti.ui.components.segmentedStackShape
import com.shihab.mukti.ui.components.shapeSpin
import kotlinx.coroutines.delay

@Composable
internal fun HistoryPage(
    strings: Strings,
    language: Language,
    journeyStartMillis: Long?,
    bestStreakMillis: Long,
    completedCleanMillis: Long,
    resetCount: Int,
    resetHistory: List<ResetEvent>,
    modifier: Modifier = Modifier,
) {
    val startMillis = journeyStartMillis
    // History's live numbers (total clean, best streak) roll at minute granularity. When no
    // journey is active nothing on this page changes with the clock, so no ticker runs.
    var minuteNow by remember(startMillis) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startMillis) {
        if (startMillis == null) return@LaunchedEffect
        while (true) {
            val elapsedNow = (System.currentTimeMillis() - startMillis).coerceAtLeast(0L)
            delay(MINUTE_MILLIS - (elapsedNow % MINUTE_MILLIS))
            minuteNow = System.currentTimeMillis()
        }
    }

    val active = startMillis != null
    val elapsed = if (startMillis == null) {
        0L
    } else {
        (minuteNow - startMillis).coerceAtLeast(0L)
    }
    val totalClean = completedCleanMillis + elapsed
    val overallBest = maxOf(bestStreakMillis, elapsed)
    val events = remember(resetHistory) { resetHistory.sortedByDescending { it.atMillis } }
    val hasData = active || events.isNotEmpty()
    val motion = MaterialTheme.motionScheme
    val rowPlacementSpec = motion.defaultSpatialSpec<IntOffset>()
    val rowFadeSpec = motion.defaultEffectsSpec<Float>()

    // Expressive list: one LazyColumn of segmented tonal rows instead of a single card split by
    // dividers. The 4dp arrangement is the row gap; the larger sections add their own bottom
    // padding, and new rows animate in on the expressive spatial / effects springs.
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = FloatingToolbarContentClearance),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (!hasData) {
            item {
                HistoryEmptyCard(
                    circleSize = 72.dp,
                    glyphSize = 34.dp,
                    title = strings.historyEmptyTitle,
                    body = strings.historyEmptyBody,
                )
            }
        } else {
            item {
                Box(modifier = Modifier.padding(bottom = 12.dp)) {
                    HistoryHeroCard(
                        strings = strings,
                        totalClean = totalClean,
                        bestStreakMillis = overallBest,
                        resetCount = resetCount,
                    )
                }
            }
            item {
                Text(
                    text = strings.streakHistory,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .padding(bottom = 8.dp),
                )
            }
            if (events.isEmpty()) {
                item {
                    HistoryEmptyCard(
                        circleSize = 52.dp,
                        glyphSize = 24.dp,
                        title = strings.historyTimelineEmptyTitle,
                        body = strings.historyTimelineEmptyBody,
                    )
                }
            } else {
                itemsIndexed(
                    items = events,
                    key = { _, event -> event.atMillis },
                ) { index, event ->
                    HistoryRowItem(
                        event = event,
                        shape = segmentedStackShape(index, events.lastIndex),
                        strings = strings,
                        language = language,
                        modifier = Modifier.animateItem(
                            fadeInSpec = rowFadeSpec,
                            placementSpec = rowPlacementSpec,
                            fadeOutSpec = rowFadeSpec,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
internal fun HistoryHeroCard(
    strings: Strings,
    totalClean: Long,
    bestStreakMillis: Long,
    resetCount: Int,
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
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(IconBadgeShape)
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
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                    AnimatedContent(
                        targetState = totalClean,
                        transitionSpec = {
                            fadeIn(animationSpec = fadeSpec) togetherWith
                                fadeOut(animationSpec = fadeSpec)
                        },
                        label = "historyHeroTotal",
                    ) { shownTotal ->
                        Text(
                            text = formatElapsedShort(shownTotal, strings),
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            val meta = "${strings.bestStreak}: ${formatElapsedShort(bestStreakMillis, strings)}" +
                " · ${strings.resets}: $resetCount"
            val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
            AnimatedContent(
                targetState = meta,
                transitionSpec = {
                    fadeIn(animationSpec = fadeSpec) togetherWith
                        fadeOut(animationSpec = fadeSpec)
                },
                label = "historyHeroMeta",
            ) { shownMeta ->
                Text(
                    text = shownMeta,
                    style = MaterialTheme.typography.bodySmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
// One broken streak in the History timeline: shape-morphed cookie badge, duration + date as
// supporting text, and the reset reason as a quiet tonal chip at the trailing edge.
@Composable
internal fun HistoryRowItem(
    event: ResetEvent,
    shape: Shape,
    strings: Strings,
    language: Language,
    modifier: Modifier = Modifier,
) {
    val dateTime = "${formatStartDate(event.atMillis, language)} · " +
        formatStartTime(event.atMillis, language)
    val reason = event.reason?.let { reasonLabelFor(it, strings) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(IconBadgeShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_reset),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatElapsedShort(event.streakMillis, strings),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = dateTime,
                    style = MaterialTheme.typography.bodySmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (reason != null) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Text(
                        text = reason,
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun HistoryEmptyCard(
    circleSize: Dp,
    glyphSize: Dp,
    title: String,
    body: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(circleSize),
                contentAlignment = Alignment.Center,
            ) {
                // The cookie turns slowly behind the history glyph, which stays upright.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .shapeSpin()
                        .clip(IconBadgeShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                )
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
                style = MaterialTheme.typography.titleMediumEmphasized,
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
