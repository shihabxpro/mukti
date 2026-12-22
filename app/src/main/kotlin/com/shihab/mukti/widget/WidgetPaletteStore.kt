package com.shihab.mukti.widget

import android.content.Context

/** The handful of scheme colors the home-screen widget draws with. */
internal data class StoredWidgetPalette(
    val background: Int,
    val onBackground: Int,
    val onVariant: Int,
    val badge: Int,
    val onBadge: Int,
)

/**
 * The Compose theme resolves the real palette (baseline or wallpaper-derived
 * dynamic) and drops it here for the widget, which draws outside Compose. Kept
 * in its own prefs file so the app's own "mukti" preferences stay untouched.
 */
internal object WidgetPaletteStore {
    private const val PREFS = "mukti_widget"

    // Returns true when something changed, so the caller can redraw the widget.
    fun save(
        context: Context,
        dark: Boolean,
        background: Int,
        onBackground: Int,
        onVariant: Int,
        badge: Int,
        onBadge: Int,
    ): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(key(dark, "ready"), false) &&
            prefs.getInt(key(dark, "background"), 0) == background &&
            prefs.getInt(key(dark, "on_background"), 0) == onBackground &&
            prefs.getInt(key(dark, "on_variant"), 0) == onVariant &&
            prefs.getInt(key(dark, "badge"), 0) == badge &&
            prefs.getInt(key(dark, "on_badge"), 0) == onBadge
        ) {
            return false
        }
        prefs.edit()
            .putInt(key(dark, "background"), background)
            .putInt(key(dark, "on_background"), onBackground)
            .putInt(key(dark, "on_variant"), onVariant)
            .putInt(key(dark, "badge"), badge)
            .putInt(key(dark, "on_badge"), onBadge)
            .putBoolean(key(dark, "ready"), true)
            .apply()
        return true
    }

    fun read(context: Context, dark: Boolean): StoredWidgetPalette? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(key(dark, "ready"), false)) return null
        return StoredWidgetPalette(
            background = prefs.getInt(key(dark, "background"), 0),
            onBackground = prefs.getInt(key(dark, "on_background"), 0),
            onVariant = prefs.getInt(key(dark, "on_variant"), 0),
            badge = prefs.getInt(key(dark, "badge"), 0),
            onBadge = prefs.getInt(key(dark, "on_badge"), 0),
        )
    }

    private fun key(dark: Boolean, name: String): String =
        (if (dark) "dark_" else "light_") + name
}
