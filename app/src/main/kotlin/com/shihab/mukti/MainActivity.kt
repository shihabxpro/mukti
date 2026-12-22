package com.shihab.mukti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.shihab.mukti.ui.MuktiApp
import com.shihab.mukti.ui.MuktiViewModel

class MainActivity : ComponentActivity() {
    // ViewModel survives configuration changes, so theme/language/tab state is not
    // rebuilt on rotation and the activity only wires the UI to it.
    private val viewModel: MuktiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            MuktiApp(
                state = uiState,
                onSelectTab = viewModel::selectTab,
                onThemeModeChange = viewModel::setThemeMode,
                onLanguageChange = viewModel::setLanguage,
                onDynamicColorChange = viewModel::setDynamicColor,
                onAmoledDarkChange = viewModel::setAmoledDark,
                onStartJourney = viewModel::startJourney,
                onAdjustJourneyStart = viewModel::updateJourneyStart,
                onResetJourney = viewModel::resetJourney,
                onTierCelebrated = viewModel::celebrateTier,
                onWhatsNewSeen = viewModel::markWhatsNewSeen,
            )
        }
    }
}
