@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.shihab.mukti.LanguageSetting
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
import android.graphics.drawable.ColorDrawable
import androidx.compose.ui.graphics.toArgb
import android.text.format.DateFormat as AndroidDateFormat

// One entry per bottom bar item. The icon is a vector drawable in res/drawable.
internal data class Tab(val label: String, val icon: Int)

internal const val HOME_TAB = 0
internal const val RANK_TAB = 1
internal const val HISTORY_TAB = 2
internal const val SETTINGS_TAB = 3


/**
 * Stateless screen: everything it shows comes from [state], and every user action
 * is reported up to the ViewModel through the callbacks.
 */
@Composable
fun MuktiApp(
    state: MuktiUiState,
    onSelectTab: (Int) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (LanguageSetting) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAmoledDarkChange: (Boolean) -> Unit,
    onStartJourney: (Long?) -> Unit,
    onAdjustJourneyStart: (Long) -> Unit,
    onResetJourney: (String?, Long) -> Unit,
    onTierCelebrated: (Int) -> Unit = {},
    onWhatsNewSeen: () -> Unit = {},
) {
    val darkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val strings = stringsFor(state.language)
    val tabs = remember(strings) {
        listOf(
            Tab(strings.home, R.drawable.ic_home),
            Tab(strings.rank, R.drawable.ic_rank),
            Tab(strings.history, R.drawable.ic_history),
            Tab(strings.settings, R.drawable.ic_settings),
        )
    }
    val titles = remember(tabs, strings) {
        tabs.mapIndexed { index, tab ->
            if (index == HOME_TAB) strings.appName else tab.label
        }
    }
    val selectedTab = state.selectedTab.coerceIn(0, tabs.lastIndex)
    // Transient leaf over the tab scaffold: About opens from Settings and returns on back.
    var showAbout by rememberSaveable { mutableStateOf(false) }
    // Urge SOS lives in the top bar so it is one tap away from every tab.
    var showUrgeSos by rememberSaveable { mutableStateOf(false) }
    // "What's new" shows once after an update; About can reopen it on demand.
    var showWhatsNewFromAbout by rememberSaveable { mutableStateOf(false) }
    // Material 3 pinned top app bar scroll behavior: the bar keeps its place, and its container
    // shifts from surface to surfaceContainer once page content scrolls under it. Each tab starts
    // with its own scroll state, so reset the shared content offset when the tab changes.
    val topBarScrollState = rememberTopAppBarState()
    val topBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarScrollState)
    val aboutScrollState = rememberTopAppBarState()
    val aboutScrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(aboutScrollState)
    LaunchedEffect(selectedTab) { topBarScrollState.contentOffset = 0f }
    // About opens fully expanded every time, even if the previous visit ended mid-scroll.
    LaunchedEffect(showAbout) {
        if (showAbout) {
            // Let any restored layout settle first, then expand the bar so About always
            // opens at its top with the title in the expanded position.
            withFrameNanos { }
            aboutScrollState.heightOffset = 0f
            aboutScrollState.contentOffset = 0f
        }
    }

    SystemBarsForTheme(darkTheme)

    MuktiTheme(
        darkTheme = darkTheme,
        dynamicColor = state.dynamicColor,
        amoledDark = state.amoledDark,
    ) {
        // Read the expressive motion tokens inside the theme so every transition below runs on
        // the app's expressive motion scheme rather than the MaterialTheme default.
        val motion = MaterialTheme.motionScheme
        val pageEnterSpec = motion.defaultSpatialSpec<IntOffset>()
        val pageExitSpec = motion.fastSpatialSpec<IntOffset>()
        val fadeSpec = motion.fastEffectsSpec<Float>()
        BackHandler(enabled = showAbout) { showAbout = false }
        // The route cross-fade dips to whatever sits behind the screens; in dark mode the
        // window background is still the light theme's white, which flashed through when
        // entering or leaving About. Paint the scheme background both behind the transition
        // and on the window itself so the dip stays dark.
        val routeBackground = MaterialTheme.colorScheme.background
        val hostWindow = (LocalContext.current as? ComponentActivity)?.window
        val windowBackground = remember(routeBackground) {
            ColorDrawable(routeBackground.toArgb())
        }
        SideEffect {
            hostWindow?.setBackgroundDrawable(windowBackground)
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = routeBackground,
        ) {
        AnimatedContent(
            targetState = showAbout,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                if (targetState) {
                    // Opening About: the leaf arrives from the trailing edge, the tabs recede.
                    val enter = slideInHorizontally(pageEnterSpec) { width -> width / 3 } +
                        fadeIn(animationSpec = fadeSpec)
                    val exit = slideOutHorizontally(pageExitSpec) { width -> -width / 8 } +
                        fadeOut(animationSpec = fadeSpec)
                    (enter togetherWith exit) using SizeTransform(clip = false)
                } else {
                    val enter = slideInHorizontally(pageEnterSpec) { width -> -width / 8 } +
                        fadeIn(animationSpec = fadeSpec)
                    val exit = slideOutHorizontally(pageExitSpec) { width -> width / 3 } +
                        fadeOut(animationSpec = fadeSpec)
                    (enter togetherWith exit) using SizeTransform(clip = false)
                }
            },
            label = "aboutRoute",
        ) { aboutOpen ->
            if (aboutOpen) {
                // Medium flexible top app bar: expanded at rest with the title in its own row
                // under the back button, then collapsing into the 64dp toolbar as the page
                // scrolls. The bar's own height never changes, so the page below never jumps;
                // the expanded area simply slides up under the status bar.
                Scaffold(
                    modifier = Modifier.nestedScroll(aboutScrollBehavior.nestedScrollConnection),
                    topBar = {
                        MediumFlexibleTopAppBar(
                            title = {
                                Text(
                                    text = strings.about,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { showAbout = false },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_arrow_back),
                                        contentDescription = strings.back,
                                    )
                                }
                            },
                            // The tall 136dp expanded header gives the title the same roomy
                            // placement as the reference About screen before collapsing to 64dp.
                            expandedHeight = 136.dp,
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                            scrollBehavior = aboutScrollBehavior,
                        )
                    },
                ) { innerPadding ->
                    AboutPage(
                        strings = strings,
                        onOpenWhatsNew = { showWhatsNewFromAbout = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    )
                }
            } else {
                Scaffold(
                    topBar = {
                        MuktiTopBar(
                            titles = titles,
                            selectedTab = selectedTab,
                            scrollState = topBarScrollState,
                            action = {
                                FilledTonalButton(
                                    onClick = { showUrgeSos = true },
                                    shapes = ButtonDefaults.shapes(),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier.height(40.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_breath),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = strings.urgeButton,
                                        style = MaterialTheme.typography.labelLargeEmphasized,
                                        maxLines = 1,
                                    )
                                }
                            },
                        )
                    },
                    bottomBar = {
                        ShortNavigationBar {
                            tabs.forEachIndexed { index, tab ->
                                ShortNavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { onSelectTab(index) },
                                    icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                                    label = { Text(tab.label) },
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    AnimatedContent(
                        targetState = selectedTab,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(topBarScrollBehavior.nestedScrollConnection)
                            .padding(innerPadding),
                        transitionSpec = {
                            val direction = if (targetState > initialState) 1 else -1
                            // Parallax: the incoming page travels farther than the outgoing one on
                            // the expressive spatial spring, while alpha runs on the faster effects
                            // spring.
                            val enter = slideInHorizontally(
                                animationSpec = pageEnterSpec,
                            ) { width -> direction * width / 4 } +
                                fadeIn(animationSpec = fadeSpec)
                            val exit = slideOutHorizontally(
                                animationSpec = pageExitSpec,
                            ) { width -> -direction * width / 8 } +
                                fadeOut(animationSpec = fadeSpec)
                            (enter togetherWith exit) using SizeTransform(clip = false)
                        },
                        label = "tabParallax",
                    ) { tab ->
                        val pageModifier = Modifier.fillMaxSize()
                        when (tab) {
                            HOME_TAB -> HomePage(
                                strings = strings,
                                language = state.language,
                                journeyStartMillis = state.journeyStartMillis,
                                bestStreakMillis = state.bestStreakMillis,
                                completedCleanMillis = state.completedCleanMillis,
                                resetCount = state.resetCount,
                                onStartJourney = onStartJourney,
                                onResetJourney = onResetJourney,
                                celebratedTierDays = state.celebratedTierDays,
                                onTierCelebrated = onTierCelebrated,
                                modifier = pageModifier,
                            )
                            RANK_TAB -> RankPage(
                                strings = strings,
                                journeyStartMillis = state.journeyStartMillis,
                                modifier = pageModifier,
                            )
                            HISTORY_TAB -> HistoryPage(
                                strings = strings,
                                language = state.language,
                                journeyStartMillis = state.journeyStartMillis,
                                bestStreakMillis = state.bestStreakMillis,
                                completedCleanMillis = state.completedCleanMillis,
                                resetCount = state.resetCount,
                                resetHistory = state.resetHistory,
                                modifier = pageModifier,
                            )
                            SETTINGS_TAB -> SettingsPage(
                                strings = strings,
                                themeMode = state.themeMode,
                                languageSetting = state.languageSetting,
                                language = state.language,
                                dynamicColor = state.dynamicColor,
                                amoledDark = state.amoledDark,
                                journeyStartMillis = state.journeyStartMillis,
                                onThemeModeChange = onThemeModeChange,
                                onLanguageChange = onLanguageChange,
                                onDynamicColorChange = onDynamicColorChange,
                                onAmoledDarkChange = onAmoledDarkChange,
                                onAdjustJourneyStart = onAdjustJourneyStart,
                                onOpenAbout = { showAbout = true },
                                modifier = pageModifier,
                            )
                            else -> BlankPage(strings = strings, modifier = pageModifier)
                        }
                    }
                }
            }
        }
        if (showUrgeSos) {
            UrgeSosDialog(
                strings = strings,
                onDismiss = { showUrgeSos = false },
            )
        }
        if (state.showWhatsNew || showWhatsNewFromAbout) {
            WhatsNewDialog(
                strings = strings,
                onDismiss = {
                    showWhatsNewFromAbout = false
                    onWhatsNewSeen()
                },
            )
        }
        }
    }
}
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
    val scrollFraction by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = motion.defaultEffectsSpec(),
        label = "topBarScrolled",
    )
    val containerColor = lerp(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.surfaceContainer,
        scrollFraction,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor)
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
// enableEdgeToEdge() picks bar icon colors from the phone's own dark mode, which goes wrong
// when the app forces Light or Dark. Flip just the icon appearance flags instead of calling
// enableEdgeToEdge() again, which re-applies window flags and makes the whole window flash.
@Composable
internal fun SystemBarsForTheme(darkTheme: Boolean) {
    val activity = LocalContext.current as? ComponentActivity ?: return
    val view = LocalView.current
    SideEffect {
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}

@Composable
internal fun BlankPage(strings: Strings, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = strings.comingSoon,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
