package com.shihab.mukti.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.shihab.mukti.ui.navigation.Tab

/**
 * Bottom padding every tab page leaves for the floating navigation toolbar, so the last item
 * can scroll fully above it. Toolbar (64dp) + bottom offset (16dp) + a comfortable gap.
 */
internal val FloatingToolbarContentClearance = 120.dp

/**
 * Material 3 Expressive bottom navigation: a pill-shaped [HorizontalFloatingToolbar] floating
 * above the navigation bar, centered at the bottom. Only the selected tab shows its label;
 * selected tabs use the filled icon, unselected tabs the outlined one. Tab selection still
 * goes through [onSelectTab], and a light haptic fires only when the tab actually changes.
 */
@Composable
internal fun FloatingNavToolbar(
    tabs: List<Tab>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val expandSpec = motion.defaultSpatialSpec<IntSize>()
    val collapseSpec = motion.fastSpatialSpec<IntSize>()
    val fadeInSpec = motion.fastEffectsSpec<Float>()
    val fadeOutSpec = motion.fastEffectsSpec<Float>()
    val haptic = LocalHapticFeedback.current

    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
    ) {
        tabs.forEachIndexed { index, tab ->
            if (index > 0) Spacer(Modifier.width(4.dp))
            val selected = selectedTab == index
            ToggleButton(
                checked = selected,
                onCheckedChange = {
                    if (!selected) {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onSelectTab(index)
                    }
                },
                buttonSize = ToggleButtonSize.Small,
                // The selected tab is a full pill inside the pill toolbar, like the reference.
                shapes = ToggleButtonDefaults.shapesFor(ToggleButtonSize.Small).copy(
                    shape = CircleShape,
                    pressedShape = CircleShape,
                    checkedShape = CircleShape,
                ),
                elevation = null,
                contentPadding = PaddingValues(horizontal = 14.dp),
                // Fill the toolbar's inner height so the selected pill hugs the outer capsule
                // with an even 8dp rim, as in the reference.
                modifier = Modifier.height(48.dp),
            ) {
                Icon(
                    painter = painterResource(if (selected) tab.selectedIcon else tab.outlinedIcon),
                    contentDescription = if (selected) null else tab.label,
                    modifier = Modifier.size(20.dp),
                )
                AnimatedVisibility(
                    visible = selected,
                    enter = expandHorizontally(
                        animationSpec = expandSpec,
                        expandFrom = Alignment.Start,
                    ) + fadeIn(animationSpec = fadeInSpec),
                    exit = shrinkHorizontally(
                        animationSpec = collapseSpec,
                        shrinkTowards = Alignment.Start,
                    ) + fadeOut(animationSpec = fadeOutSpec),
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}
