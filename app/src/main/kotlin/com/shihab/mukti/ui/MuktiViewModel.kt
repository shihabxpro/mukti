package com.shihab.mukti.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.shihab.mukti.LanguageSetting
import com.shihab.mukti.ThemeMode
import com.shihab.mukti.ThemePalette
import com.shihab.mukti.data.PreferencesRepository
import com.shihab.mukti.data.ResetEvent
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
            palette = repository.palette(),
            journeyStartMillis = repository.journeyStartTime(),
            bestStreakMillis = repository.bestStreakMillis(),
            completedCleanMillis = repository.completedCleanMillis(),
            resetCount = repository.resetCount(),
            resetHistory = repository.resetEvents(),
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
    }

    fun setDynamicColor(enabled: Boolean) {
        if (_uiState.value.dynamicColor == enabled) return
        repository.saveDynamicColor(enabled)
        _uiState.update { it.copy(dynamicColor = enabled) }
    }

    fun setAmoledDark(enabled: Boolean) {
        if (_uiState.value.amoledDark == enabled) return
        repository.saveAmoledDark(enabled)
        _uiState.update { it.copy(amoledDark = enabled) }
    }

    fun setPalette(palette: ThemePalette) {
        if (_uiState.value.palette == palette) return
        repository.savePalette(palette)
        _uiState.update { it.copy(palette = palette) }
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
        _uiState.update {
            it.copy(
                journeyStartMillis = now,
                bestStreakMillis = best,
                completedCleanMillis = total,
                resetCount = resets,
                resetHistory = history,
            )
        }
    }

    private companion object {
        const val MAX_RESET_EVENTS = 60
    }
}
