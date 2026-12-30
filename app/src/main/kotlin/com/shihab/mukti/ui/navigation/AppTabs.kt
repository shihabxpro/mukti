package com.shihab.mukti.ui.navigation

// One entry per navigation toolbar item. Icons are vector drawables in res/drawable:
// filled for the selected tab, outlined for unselected tabs.
internal data class Tab(val label: String, val selectedIcon: Int, val outlinedIcon: Int)

internal const val HOME_TAB = 0
internal const val RANK_TAB = 1
internal const val HISTORY_TAB = 2
internal const val SETTINGS_TAB = 3
