package com.shihab.mukti.ui

import com.shihab.mukti.Language
import com.shihab.mukti.LanguageSetting
import com.shihab.mukti.ThemeMode
import com.shihab.mukti.ThemePalette
import com.shihab.mukti.data.ResetEvent

/** Everything the main screen renders. Produced only by [MuktiViewModel]. */
data class MuktiUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageSetting: LanguageSetting = LanguageSetting.SYSTEM,
    val language: Language = Language.ENGLISH,
    val dynamicColor: Boolean = false,
    val amoledDark: Boolean = false,
    val palette: ThemePalette = ThemePalette.MOSS,
    val selectedTab: Int = 0,
    val journeyStartMillis: Long? = null,
    val bestStreakMillis: Long = 0L,
    val completedCleanMillis: Long = 0L,
    val resetCount: Int = 0,
    val resetHistory: List<ResetEvent> = emptyList(),
)
