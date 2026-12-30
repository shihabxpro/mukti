package com.shihab.mukti.data

import com.shihab.mukti.data.model.Language
import com.shihab.mukti.data.model.LanguageSetting
import com.shihab.mukti.data.model.ResetEvent
import com.shihab.mukti.data.model.ThemeMode

/**
 * Everything the app persists and reloads. The ViewModel and widget depend on this
 * contract instead of SharedPreferences, so storage details and tests stay decoupled.
 */
interface MuktiRepository {
    fun themeMode(): ThemeMode
    fun languageSetting(): LanguageSetting
    fun resolveLanguage(setting: LanguageSetting): Language
    fun dynamicColor(): Boolean
    fun amoledDark(): Boolean
    fun journeyStartTime(): Long?
    fun bestStreakMillis(): Long
    fun completedCleanMillis(): Long
    fun resetCount(): Int
    fun resetEvents(): List<ResetEvent>
    fun celebratedTierDays(): Int
    fun lastSeenVersionCode(): Int

    fun saveThemeMode(mode: ThemeMode)
    fun saveLanguage(setting: LanguageSetting)
    fun saveDynamicColor(enabled: Boolean)
    fun saveAmoledDark(enabled: Boolean)
    fun saveCelebratedTier(days: Int)
    fun saveLastSeenVersionCode(code: Int)
    fun saveJourney(
        startTime: Long?,
        bestStreakMillis: Long,
        completedCleanMillis: Long,
        resetCount: Int,
        resetEvents: List<ResetEvent>,
    )
}
