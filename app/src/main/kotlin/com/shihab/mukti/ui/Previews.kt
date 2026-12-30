@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.shihab.mukti.data.model.Language
import com.shihab.mukti.data.model.LanguageSetting
import com.shihab.mukti.data.model.ThemeMode
import com.shihab.mukti.domain.DAY_MILLIS
import com.shihab.mukti.stringsFor
import com.shihab.mukti.ui.about.AboutPage
import com.shihab.mukti.ui.home.HomePage
import com.shihab.mukti.ui.navigation.SETTINGS_TAB
import com.shihab.mukti.ui.settings.SettingsPage
import com.shihab.mukti.ui.theme.MuktiTheme

// Press the Preview button in the editor toolbar to render these through the Compose interpreter.
@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun AppPreview() {
    MuktiApp(
        state = MuktiUiState(
            themeMode = ThemeMode.LIGHT,
            language = Language.ENGLISH,
            selectedTab = SETTINGS_TAB,
        ),
        onSelectTab = {},
        onThemeModeChange = {},
        onLanguageChange = {},
        onDynamicColorChange = {},
        onAmoledDarkChange = {},
        onStartJourney = {},
        onAdjustJourneyStart = {},
        onResetJourney = { _, _ -> },
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun AppDarkPreview() {
    MuktiApp(
        state = MuktiUiState(
            themeMode = ThemeMode.DARK,
            language = Language.ENGLISH,
            selectedTab = SETTINGS_TAB,
        ),
        onSelectTab = {},
        onThemeModeChange = {},
        onLanguageChange = {},
        onDynamicColorChange = {},
        onAmoledDarkChange = {},
        onStartJourney = {},
        onAdjustJourneyStart = {},
        onResetJourney = { _, _ -> },
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun SettingsLightPreview() {
    MuktiTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsPage(
                strings = stringsFor(Language.ENGLISH),
                themeMode = ThemeMode.SYSTEM,
                languageSetting = LanguageSetting.SYSTEM,
                language = Language.ENGLISH,
                dynamicColor = false,
                amoledDark = false,
                journeyStartMillis = null,
                onThemeModeChange = {},
                onLanguageChange = {},
                onDynamicColorChange = {},
                onAmoledDarkChange = {},
                onAdjustJourneyStart = {},
                onOpenAbout = {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun HomeRunningPreview() {
    MuktiTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomePage(
                strings = stringsFor(Language.ENGLISH),
                language = Language.ENGLISH,
                journeyStartMillis = System.currentTimeMillis() - 8L * DAY_MILLIS,
                bestStreakMillis = 14L * DAY_MILLIS,
                completedCleanMillis = 30L * DAY_MILLIS,
                resetCount = 2,
                onStartJourney = {},
                onResetJourney = { _, _ -> },
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun SettingsDarkPreview() {
    MuktiTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsPage(
                strings = stringsFor(Language.BENGALI),
                themeMode = ThemeMode.DARK,
                languageSetting = LanguageSetting.BENGALI,
                language = Language.BENGALI,
                dynamicColor = false,
                amoledDark = false,
                journeyStartMillis = System.currentTimeMillis() - 8L * DAY_MILLIS,
                onThemeModeChange = {},
                onLanguageChange = {},
                onDynamicColorChange = {},
                onAmoledDarkChange = {},
                onAdjustJourneyStart = {},
                onOpenAbout = {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
internal fun AboutPreview() {
    MuktiTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            AboutPage(strings = stringsFor(Language.ENGLISH))
        }
    }
}
