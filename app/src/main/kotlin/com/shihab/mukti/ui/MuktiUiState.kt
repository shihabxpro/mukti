package com.shihab.mukti.ui

import com.shihab.mukti.data.model.Language
import com.shihab.mukti.data.model.LanguageSetting
import com.shihab.mukti.data.model.ThemeMode
import com.shihab.mukti.domain.Journey

/** Everything the main screen renders. Produced only by [MuktiViewModel]. */
data class MuktiUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageSetting: LanguageSetting = LanguageSetting.SYSTEM,
    val language: Language = Language.ENGLISH,
    val dynamicColor: Boolean = false,
    val amoledDark: Boolean = false,
    val selectedTab: Int = 0,
    val journey: Journey = Journey(),
    val showWhatsNew: Boolean = false,
)
