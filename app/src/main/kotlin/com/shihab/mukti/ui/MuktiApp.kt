@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.data.model.LanguageSetting
import com.shihab.mukti.data.model.ThemeMode
import com.shihab.mukti.stringsFor
import com.shihab.mukti.ui.about.AboutPage
import com.shihab.mukti.ui.common.SystemBarsForTheme
import com.shihab.mukti.ui.components.FloatingNavToolbar
import com.shihab.mukti.ui.components.MuktiTopBar
import com.shihab.mukti.ui.dialogs.UrgeSosDialog
import com.shihab.mukti.ui.dialogs.WhatsNewDialog
import com.shihab.mukti.ui.history.HistoryPage
import com.shihab.mukti.ui.home.HomePage
import com.shihab.mukti.ui.navigation.HISTORY_TAB
import com.shihab.mukti.ui.navigation.HOME_TAB
import com.shihab.mukti.ui.navigation.RANK_TAB
import com.shihab.mukti.ui.navigation.SETTINGS_TAB
import com.shihab.mukti.ui.navigation.Tab
import com.shihab.mukti.ui.rank.RankPage
import com.shihab.mukti.ui.settings.SettingsPage
import com.shihab.mukti.ui.theme.MuktiTheme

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
            Tab(strings.home, R.drawable.ic_home, R.drawable.ic_home_outlined),
            Tab(strings.rank, R.drawable.ic_rank, R.drawable.ic_rank_outlined),
            Tab(strings.history, R.drawable.ic_history_filled, R.drawable.ic_history_outlined),
            Tab(strings.settings, R.drawable.ic_settings, R.drawable.ic_settings_outlined),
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
                Box(modifier = Modifier.fillMaxSize()) {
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
                                journeyStartMillis = state.journey.startMillis,
                                bestStreakMillis = state.journey.bestStreakMillis,
                                completedCleanMillis = state.journey.completedCleanMillis,
                                resetCount = state.journey.resetCount,
                                onStartJourney = onStartJourney,
                                onResetJourney = onResetJourney,
                                celebratedTierDays = state.journey.celebratedTierDays,
                                onTierCelebrated = onTierCelebrated,
                                modifier = pageModifier,
                            )
                            RANK_TAB -> RankPage(
                                strings = strings,
                                journeyStartMillis = state.journey.startMillis,
                                modifier = pageModifier,
                            )
                            HISTORY_TAB -> HistoryPage(
                                strings = strings,
                                language = state.language,
                                journeyStartMillis = state.journey.startMillis,
                                bestStreakMillis = state.journey.bestStreakMillis,
                                completedCleanMillis = state.journey.completedCleanMillis,
                                resetCount = state.journey.resetCount,
                                resetHistory = state.journey.history,
                                modifier = pageModifier,
                            )
                            SETTINGS_TAB -> SettingsPage(
                                strings = strings,
                                themeMode = state.themeMode,
                                languageSetting = state.languageSetting,
                                language = state.language,
                                dynamicColor = state.dynamicColor,
                                amoledDark = state.amoledDark,
                                journeyStartMillis = state.journey.startMillis,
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
                FloatingNavToolbar(
                    tabs = tabs,
                    selectedTab = selectedTab,
                    onSelectTab = onSelectTab,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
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
