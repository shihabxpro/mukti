package com.shihab.mukti.ui.common

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// enableEdgeToEdge() picks bar icon colors from the phone's own dark mode, which goes wrong
// when the app forces Light or Dark. Flip just the icon appearance flags instead of calling
// enableEdgeToEdge() again, which re-applies window flags and makes the whole window flash.
@Composable
internal fun SystemBarsForTheme(darkTheme: Boolean) {
    val activity = LocalContext.current as? ComponentActivity ?: return
    val view = LocalView.current
    SideEffect {
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}
