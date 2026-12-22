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
import kotlin.math.roundToInt
import android.text.format.DateFormat as AndroidDateFormat

internal data class RankTier(val days: Int, val title: String, val icon: Int)

internal enum class RankState { ACHIEVED, CURRENT, LOCKED }

internal fun rankTiers(strings: Strings): List<RankTier> = listOf(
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
internal fun RankPage(
    strings: Strings,
    journeyStartMillis: Long?,
    modifier: Modifier = Modifier,
) {
    val startMillis = journeyStartMillis
    // Rank text only moves at minute granularity (then hours, then days), so tick on the
    // elapsed-minute boundary instead of recomposing the page once a second.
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
    val elapsedDays = elapsed / DAY_MILLIS
    val tiers = remember(strings) { rankTiers(strings) }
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

internal fun rankItemShape(index: Int, count: Int): Shape {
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
