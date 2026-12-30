package com.shihab.mukti.data

import android.content.Context
import android.content.SharedPreferences
import com.shihab.mukti.data.model.Language
import com.shihab.mukti.data.model.LanguageSetting
import com.shihab.mukti.data.model.ResetEvent
import com.shihab.mukti.data.model.ThemeMode
import java.util.Locale

/**
 * Single owner of the user's saved preferences. The rest of the app never touches
 * SharedPreferences directly, so storage details stay in the data layer.
 */
class PreferencesRepository(context: Context) : MuktiRepository {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("mukti", Context.MODE_PRIVATE)

    override fun themeMode(): ThemeMode {
        val saved = prefs.getString(KEY_THEME_MODE, null)
        return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
    }

    override fun languageSetting(): LanguageSetting {
        val saved = prefs.getString(KEY_LANGUAGE, null)
        return LanguageSetting.entries.firstOrNull { it.name == saved } ?: LanguageSetting.SYSTEM
    }

    // SYSTEM follows the phone's locale; explicit choices win over it.
    override fun resolveLanguage(setting: LanguageSetting): Language = when (setting) {
        LanguageSetting.SYSTEM ->
            if (Locale.getDefault().language == "bn") Language.BENGALI else Language.ENGLISH
        LanguageSetting.ENGLISH -> Language.ENGLISH
        LanguageSetting.BENGALI -> Language.BENGALI
    }

    override fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    override fun saveLanguage(setting: LanguageSetting) {
        prefs.edit().putString(KEY_LANGUAGE, setting.name).apply()
    }

    override fun dynamicColor(): Boolean = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)

    override fun saveDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    override fun amoledDark(): Boolean = prefs.getBoolean(KEY_AMOLED_DARK, false)

    override fun saveAmoledDark(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AMOLED_DARK, enabled).apply()
    }

    override fun journeyStartTime(): Long? =
        prefs.getLong(KEY_JOURNEY_START, 0L).takeIf { it > 0L }

    override fun bestStreakMillis(): Long = prefs.getLong(KEY_BEST_STREAK, 0L)

    override fun completedCleanMillis(): Long = prefs.getLong(KEY_TOTAL_CLEAN, 0L)

    override fun resetCount(): Int = prefs.getInt(KEY_RESET_COUNT, 0)

    // Days threshold of the highest level already celebrated, so the tier-up
    // dialog fires once per level and starts over after a reset.
    override fun celebratedTierDays(): Int = prefs.getInt(KEY_CELEBRATED_TIER, 0)

    override fun saveCelebratedTier(days: Int) {
        prefs.edit().putInt(KEY_CELEBRATED_TIER, days).apply()
    }

    // Last app versionCode that already showed the "what's new" dialog.
    override fun lastSeenVersionCode(): Int = prefs.getInt(KEY_LAST_SEEN_VERSION_CODE, 0)

    override fun saveLastSeenVersionCode(code: Int) {
        prefs.edit().putInt(KEY_LAST_SEEN_VERSION_CODE, code).apply()
    }

    // Stored as "atMillis:streakMillis[:reason];..." so the log stays one flat pref.
    override fun resetEvents(): List<ResetEvent> =
        prefs.getString(KEY_RESET_EVENTS, null)
            ?.split(';')
            ?.mapNotNull { entry ->
                val parts = entry.split(':')
                val at = parts.getOrNull(0)?.toLongOrNull()
                val streak = parts.getOrNull(1)?.toLongOrNull()
                val reason = parts.getOrNull(2)?.takeIf { it.isNotBlank() }
                if (at != null && streak != null) ResetEvent(at, streak, reason) else null
            }
            ?: emptyList()

    override fun saveJourney(
        startTime: Long?,
        bestStreakMillis: Long,
        completedCleanMillis: Long,
        resetCount: Int,
        resetEvents: List<ResetEvent>,
    ) {
        prefs.edit()
            .putLong(KEY_JOURNEY_START, startTime ?: 0L)
            .putLong(KEY_BEST_STREAK, bestStreakMillis)
            .putLong(KEY_TOTAL_CLEAN, completedCleanMillis)
            .putInt(KEY_RESET_COUNT, resetCount)
            .putString(
                KEY_RESET_EVENTS,
                resetEvents.takeLast(MAX_RESET_EVENTS).joinToString(";") {
                    val base = "${it.atMillis}:${it.streakMillis}"
                    if (it.reason.isNullOrBlank()) base else "$base:${it.reason}"
                },
            )
            .apply()
    }

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_LANGUAGE = "language"
        const val KEY_JOURNEY_START = "journey_start"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_TOTAL_CLEAN = "total_clean"
        const val KEY_RESET_COUNT = "reset_count"
        const val KEY_RESET_EVENTS = "reset_events"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_AMOLED_DARK = "amoled_dark"
        const val KEY_CELEBRATED_TIER = "celebrated_tier"
        const val KEY_LAST_SEEN_VERSION_CODE = "last_seen_version_code"
        const val MAX_RESET_EVENTS = 60
    }
}
