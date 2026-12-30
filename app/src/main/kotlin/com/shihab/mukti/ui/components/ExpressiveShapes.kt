@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Icon badges sit on the same nine-lobed cookie polygon as the brand mark: a soft scalloped
// disc under the glyph, quiet and still. One shape for all of them so the badge language
// stays consistent from the 26dp About checks up to the 92dp Home idle badge.
// toShape() is @Composable in this Material3 build, so it cannot be built in a plain
// top-level val (or inside remember's non-composable lambda); the composable getter stays.
internal val IconBadgeShape: Shape
    @Composable get() = MaterialShapes.Cookie9Sided.toShape()

// One slow full turn for an ambient expressive shape. 24s is calm enough to read as "alive"
// rather than as a spinner, and a cookie polygon's lobes repeat faster than that, so the
// motion stays continuous.
private const val SHAPE_SPIN_PERIOD_MS = 24000

// Ambient rotation for an expressive shape layer: the polygon turns, whatever sits on top
// of it (icon, letter) stays upright. The angle is read inside the graphics layer, so the
// spin is a render-phase transform — no recomposition per frame.
@Composable
internal fun Modifier.shapeSpin(periodMillis: Int = SHAPE_SPIN_PERIOD_MS): Modifier {
    val transition = rememberInfiniteTransition(label = "shapeSpin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = periodMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shapeSpinAngle",
    )
    return graphicsLayer { rotationZ = angle }
}

// Rank badge: the tier's glyph on the shared cookie badge. The cookie turns slowly behind
// the glyph, which stays upright.
@Composable
internal fun RankBadge(
    icon: Int,
    badgeSize: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(badgeSize),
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
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(iconSize),
        )
    }
}
// Expressive segmented stack shapes: the outer corners of a group stay large (20dp) while the
// corners facing a neighbour drop to the small shape (8dp), so rows or sections read as one
// connected stack with a 4dp gap between them.
internal fun segmentedStackShape(index: Int, lastIndex: Int): Shape {
    if (lastIndex == 0) return RoundedCornerShape(20.dp)
    return when (index) {
        0 -> RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomEnd = 8.dp,
            bottomStart = 8.dp,
        )
        lastIndex -> RoundedCornerShape(
            topStart = 8.dp,
            topEnd = 8.dp,
            bottomEnd = 20.dp,
            bottomStart = 20.dp,
        )
        else -> RoundedCornerShape(8.dp)
    }
}

// Horizontal twin of the rank list shapes: the left card keeps its start corners large (20dp)
// and its facing corners small (4dp), the right card mirrors it, and the middle card stays
// small all round — the same connected-strip shape language as the Rank list, laid on its side.
internal fun segmentedRowShape(index: Int, count: Int): Shape {
    val large = 20.dp
    val small = 4.dp
    return when {
        count <= 1 -> RoundedCornerShape(large)
        index == 0 -> RoundedCornerShape(
            topStart = large,
            topEnd = small,
            bottomEnd = small,
            bottomStart = large,
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = small,
            topEnd = large,
            bottomEnd = large,
            bottomStart = small,
        )
        else -> RoundedCornerShape(small)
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
