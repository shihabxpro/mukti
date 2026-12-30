package com.shihab.mukti.di

import android.content.Context
import com.shihab.mukti.data.MuktiRepository
import com.shihab.mukti.data.PreferencesRepository
import com.shihab.mukti.widget.StreakWidgetProvider

/**
 * Manual dependency graph for the single-activity app. Keeps the Context-dependent
 * wiring (SharedPreferences, widget redraw) outside the ViewModel.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val repository: MuktiRepository = PreferencesRepository(appContext)

    fun refreshWidgets() {
        StreakWidgetProvider.updateAll(appContext)
    }
}
