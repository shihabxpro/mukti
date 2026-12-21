@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.graphicsLayer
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
import android.text.format.DateFormat as AndroidDateFormat

// Material 3 Expressive shape morph: draws a [Morph] at [progress] (0 = start polygon,
// 1 = end polygon) scaled and centred inside the layout bounds.
internal class MorphShape(
    private val morph: Morph,
    private val progress: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = morph.toPath(progress = progress, path = Path())
        path.transform(Matrix().apply { scale(x = size.width, y = size.height) })
        path.translate(size.center - path.getBounds().center)
        return Outline.Generic(path)
    }
}

// The rank badge cycles through Material cookie polygons as tiers rise; a tier change morphs
// the old polygon into the new one on the expressive spatial spring.
internal val RANK_BADGE_POLYGONS: List<RoundedPolygon> = listOf(
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Cookie6Sided,
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Cookie12Sided,
)

internal fun rankBadgePolygon(tierIndex: Int): RoundedPolygon =
    RANK_BADGE_POLYGONS[tierIndex.mod(RANK_BADGE_POLYGONS.size)]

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

// Rank badge in a Material cookie polygon that changes shape with the tier: when the tier
// moves, the old polygon morphs into the new one on the expressive spatial spring. The
// animation state is read here, so only the badge recomposes while it morphs.
@Composable
internal fun RankBadge(
    tierIndex: Int,
    icon: Int,
    badgeSize: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    val target = rankBadgePolygon(tierIndex)
    var settled by remember { mutableStateOf(target) }
    var currentMorph by remember { mutableStateOf(Morph(target, target)) }
    val progress = remember { Animatable(1f) }
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(target) {
        if (target !== settled) {
            currentMorph = Morph(settled, target)
            progress.snapTo(0f)
            progress.animateTo(1f, spec)
            settled = target
        }
    }
    val value = progress.value
    val badgeShape = remember(currentMorph, value) { MorphShape(currentMorph, value) }
    Box(
        modifier = modifier.size(badgeSize),
        contentAlignment = Alignment.Center,
    ) {
        // Only the polygon turns; the rank icon on top stays upright.
        Box(
            modifier = Modifier
                .matchParentSize()
                .shapeSpin()
                .clip(badgeShape)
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
