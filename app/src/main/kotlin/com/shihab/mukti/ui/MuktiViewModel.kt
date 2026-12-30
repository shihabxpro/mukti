package com.shihab.mukti.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.shihab.mukti.BuildConfig
import com.shihab.mukti.data.MuktiRepository
import com.shihab.mukti.data.model.LanguageSetting
import com.shihab.mukti.data.model.ThemeMode
import com.shihab.mukti.domain.Journey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Holds the screen state for [MuktiApp] and is the only place that changes it.
 * The UI observes [uiState] and sends events to these functions; persistence goes
 * through [MuktiRepository] and widget redraws through the injected callback, so this
 * class never touches Context, Views or Android storage directly.
 */
class MuktiViewModel(
    private val repository: MuktiRepository,
    private val refreshWidgets: () -> Unit,
) : ViewModel() {
    private val initialLanguageSetting = repository.languageSetting()
    private val _uiState = MutableStateFlow(
        MuktiUiState(
            themeMode = repository.themeMode(),
            languageSetting = initialLanguageSetting,
            language = repository.resolveLanguage(initialLanguageSetting),
            dynamicColor = repository.dynamicColor(),
            amoledDark = repository.amoledDark(),
            journey = Journey(
                startMillis = repository.journeyStartTime(),
                bestStreakMillis = repository.bestStreakMillis(),
                completedCleanMillis = repository.completedCleanMillis(),
                resetCount = repository.resetCount(),
                history = repository.resetEvents(),
                celebratedTierDays = repository.celebratedTierDays(),
            ),
            showWhatsNew = repository.lastSeenVersionCode() < BuildConfig.VERSION_CODE,
        )
    )
    val uiState: StateFlow<MuktiUiState> = _uiState.asStateFlow()

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun setThemeMode(mode: ThemeMode) {
        if (_uiState.value.themeMode == mode) return
        repository.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
        refreshWidgets()
    }

    fun setLanguage(setting: LanguageSetting) {
        if (_uiState.value.languageSetting == setting) return
        repository.saveLanguage(setting)
        _uiState.update {
            it.copy(
                languageSetting = setting,
                language = repository.resolveLanguage(setting),
            )
        }
        refreshWidgets()
    }

    fun setDynamicColor(enabled: Boolean) {
        if (_uiState.value.dynamicColor == enabled) return
        repository.saveDynamicColor(enabled)
        _uiState.update { it.copy(dynamicColor = enabled) }
        refreshWidgets()
    }

    fun setAmoledDark(enabled: Boolean) {
        if (_uiState.value.amoledDark == enabled) return
        repository.saveAmoledDark(enabled)
        _uiState.update { it.copy(amoledDark = enabled) }
        refreshWidgets()
    }

    fun celebrateTier(days: Int) {
        val journey = _uiState.value.journey.celebrate(days) ?: return
        repository.saveCelebratedTier(days)
        _uiState.update { it.copy(journey = journey) }
    }

    // The "what's new" dialog appears once per versionCode; About can reopen it later.
    fun markWhatsNewSeen() {
        if (repository.lastSeenVersionCode() < BuildConfig.VERSION_CODE) {
            repository.saveLastSeenVersionCode(BuildConfig.VERSION_CODE)
        }
        _uiState.update { it.copy(showWhatsNew = false) }
    }

    fun startJourney(startAtMillis: Long? = null) {
        val journey = _uiState.value.journey.start(startAtMillis, System.currentTimeMillis()) ?: return
        saveJourney(journey)
        _uiState.update { it.copy(journey = journey) }
        refreshWidgets()
    }

    // Corrects when the current streak began without touching best/total/reset history.
    // Everything on screen is derived from journey start, so the home timer and rank
    // recalculate on their own.
    fun updateJourneyStart(startAtMillis: Long) {
        val journey = _uiState.value.journey.adjustStart(startAtMillis, System.currentTimeMillis()) ?: return
        saveJourney(journey)
        _uiState.update { it.copy(journey = journey) }
        refreshWidgets()
    }

    fun resetJourney(reason: String?, atMillis: Long) {
        val journey = _uiState.value.journey.reset(reason, atMillis) ?: return
        saveJourney(journey)
        repository.saveCelebratedTier(journey.celebratedTierDays)
        _uiState.update { it.copy(journey = journey) }
        refreshWidgets()
    }

    private fun saveJourney(journey: Journey) {
        repository.saveJourney(
            startTime = journey.startMillis,
            bestStreakMillis = journey.bestStreakMillis,
            completedCleanMillis = journey.completedCleanMillis,
            resetCount = journey.resetCount,
            resetEvents = journey.history,
        )
    }

    companion object {
        fun factory(
            repository: MuktiRepository,
            refreshWidgets: () -> Unit,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MuktiViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return MuktiViewModel(repository, refreshWidgets) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
