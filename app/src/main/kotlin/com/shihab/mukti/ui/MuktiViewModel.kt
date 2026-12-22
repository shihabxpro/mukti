package com.shihab.mukti.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.shihab.mukti.BuildConfig
import com.shihab.mukti.LanguageSetting
import com.shihab.mukti.ThemeMode
import com.shihab.mukti.data.PreferencesRepository
import com.shihab.mukti.data.ResetEvent
import com.shihab.mukti.widget.StreakWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Holds the screen state for [MuktiApp] and is the only place that changes it.
 * The UI observes [uiState] and calls these functions; [PreferencesRepository]
 * handles persistence.
 */
class MuktiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PreferencesRepository(application)
    private val initialLanguageSetting = repository.languageSetting()
    private val _uiState = MutableStateFlow(
        MuktiUiState(
            themeMode = repository.themeMode(),
            languageSetting = initialLanguageSetting,
            language = repository.resolveLanguage(initialLanguageSetting),
            dynamicColor = repository.dynamicColor(),
            amoledDark = repository.amoledDark(),
            journeyStartMillis = repository.journeyStartTime(),
            bestStreakMillis = repository.bestStreakMillis(),
            completedCleanMillis = repository.completedCleanMillis(),
            resetCount = repository.resetCount(),
            resetHistory = repository.resetEvents(),
            celebratedTierDays = repository.celebratedTierDays(),
            showWhatsNew = repository.lastSeenVersionCode() < BuildConfig.VERSION_CODE,
        )
    )
    val uiState: StateFlow<MuktiUiState> = _uiState.asStateFlow()

    // The home-screen widget mirrors the saved state, so every change that shows
    // up on it asks the provider to redraw its widgets.
    private fun refreshWidget() {
        StreakWidgetProvider.updateAll(getApplication<Application>())
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun setThemeMode(mode: ThemeMode) {
        if (_uiState.value.themeMode == mode) return
        repository.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
        refreshWidget()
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
        refreshWidget()
    }

    fun setDynamicColor(enabled: Boolean) {
        if (_uiState.value.dynamicColor == enabled) return
        repository.saveDynamicColor(enabled)
        _uiState.update { it.copy(dynamicColor = enabled) }
        refreshWidget()
    }

    fun setAmoledDark(enabled: Boolean) {
        if (_uiState.value.amoledDark == enabled) return
        repository.saveAmoledDark(enabled)
        _uiState.update { it.copy(amoledDark = enabled) }
        refreshWidget()
    }

    fun celebrateTier(days: Int) {
        if (days <= _uiState.value.celebratedTierDays) return
        repository.saveCelebratedTier(days)
        _uiState.update { it.copy(celebratedTierDays = days) }
    }

    // The "what's new" dialog appears once per versionCode; About can reopen it later.
    fun markWhatsNewSeen() {
        if (repository.lastSeenVersionCode() < BuildConfig.VERSION_CODE) {
            repository.saveLastSeenVersionCode(BuildConfig.VERSION_CODE)
        }
        _uiState.update { it.copy(showWhatsNew = false) }
    }

    fun startJourney(startAtMillis: Long? = null) {
        val state = _uiState.value
        if (state.journeyStartMillis != null) return
        val now = System.currentTimeMillis()
        // A backdated start can never sit in the future; a future pick falls back to now.
        val start = (startAtMillis ?: now).coerceIn(1L, now)
        repository.saveJourney(
            startTime = start,
            bestStreakMillis = state.bestStreakMillis,
            completedCleanMillis = state.completedCleanMillis,
            resetCount = state.resetCount,
            resetEvents = state.resetHistory,
        )
        _uiState.update { it.copy(journeyStartMillis = start) }
        refreshWidget()
    }

    // Corrects when the current streak began without touching best/total/reset history.
    // Everything on screen is derived from journey_start, so the home timer and rank
    // recalculate on their own.
    fun updateJourneyStart(startAtMillis: Long) {
        val state = _uiState.value
        if (state.journeyStartMillis == null) return
        val start = startAtMillis.coerceIn(1L, System.currentTimeMillis())
        if (start == state.journeyStartMillis) return
        repository.saveJourney(
            startTime = start,
            bestStreakMillis = state.bestStreakMillis,
            completedCleanMillis = state.completedCleanMillis,
            resetCount = state.resetCount,
            resetEvents = state.resetHistory,
        )
        _uiState.update { it.copy(journeyStartMillis = start) }
        refreshWidget()
    }

    fun resetJourney(reason: String?, atMillis: Long) {
        val state = _uiState.value
        val start = state.journeyStartMillis ?: return
        val now = atMillis
        val elapsed = (now - start).coerceAtLeast(0L)
        val best = maxOf(state.bestStreakMillis, elapsed)
        val total = state.completedCleanMillis + elapsed
        val resets = state.resetCount + 1
        val history = (
            state.resetHistory +
                ResetEvent(atMillis = now, streakMillis = elapsed, reason = reason)
            ).takeLast(MAX_RESET_EVENTS)
        repository.saveJourney(
            startTime = now,
            bestStreakMillis = best,
            completedCleanMillis = total,
            resetCount = resets,
            resetEvents = history,
        )
        // A fresh streak starts from zero, so the first tiers can celebrate again.
        repository.saveCelebratedTier(0)
        _uiState.update {
            it.copy(
                journeyStartMillis = now,
                bestStreakMillis = best,
                completedCleanMillis = total,
                resetCount = resets,
                resetHistory = history,
                celebratedTierDays = 0,
            )
        }
        refreshWidget()
    }

    private companion object {
        const val MAX_RESET_EVENTS = 60
    }
}
