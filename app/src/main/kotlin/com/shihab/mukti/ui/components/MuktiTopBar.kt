@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

// A plain top bar instead of material3 TopAppBar: TopAppBar runs its container colour through
// animateColorAsState with a spring, so on a theme switch the bar keeps fading for a moment
// while the rest of the screen has already snapped, which shows up as a blink behind the title.
// The scroll behaviour matches Material 3's pinned small top app bar: the container eases from
// surface to surfaceContainer while page content is scrolled under it. The scroll signal is a
// plain 0..1 fraction animated on the default effects spec, and the two endpoint colours are
// resolved from the current scheme, so a theme switch still snaps in the same frame.
@Composable
internal fun MuktiTopBar(
    titles: List<String>,
    selectedTab: Int,
    scrollState: TopAppBarState,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    val motion = MaterialTheme.motionScheme
    val titleEnterSpec = motion.fastSpatialSpec<IntOffset>()
    val titleExitSpec = motion.fastSpatialSpec<IntOffset>()
    val titleFadeSpec = motion.fastEffectsSpec<Float>()
    val scrolled by remember(scrollState) {
        derivedStateOf { scrollState.overlappedFraction > 0.01f }
    }
    val scrollFraction = animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = motion.defaultEffectsSpec(),
        label = "topBarScrolled",
    )
    val surfaceColor = MaterialTheme.colorScheme.surface
    val scrolledColor = MaterialTheme.colorScheme.surfaceContainer
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Read the animated fraction inside the draw phase: scrolling only invalidates
            // this bar's draw, instead of recomposing the title and action on every frame.
            .drawBehind {
                drawRect(color = lerp(surfaceColor, scrolledColor, scrollFraction.value))
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(64.dp)
            .onSizeChanged { scrollState.heightOffsetLimit = -it.height.toFloat() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier
                    .weight(1f)
                    .clipToBounds(),
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    // The title trails the page: it travels less and settles sooner, so the bar
                    // reads as the nearer layer while the content slides underneath it.
                    val enter = slideInHorizontally(
                        animationSpec = titleEnterSpec,
                    ) { width -> direction * width / 6 } +
                        fadeIn(animationSpec = titleFadeSpec)
                    val exit = slideOutHorizontally(
                        animationSpec = titleExitSpec,
                    ) { width -> -direction * width / 12 } +
                        fadeOut(animationSpec = titleFadeSpec)
                    (enter togetherWith exit) using SizeTransform(clip = false)
                },
                contentAlignment = Alignment.CenterStart,
                label = "topBarTitleParallax",
            ) { tab ->
                Text(
                    text = titles.getOrElse(tab) { "" },
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            action()
        }
    }
}
