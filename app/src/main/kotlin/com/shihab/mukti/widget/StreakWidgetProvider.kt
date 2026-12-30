package com.shihab.mukti.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.shihab.mukti.MainActivity
import com.shihab.mukti.R
import com.shihab.mukti.data.PreferencesRepository
import com.shihab.mukti.data.model.ThemeMode
import com.shihab.mukti.domain.DAY_MILLIS
import com.shihab.mukti.domain.rankTiers
import com.shihab.mukti.stringsFor
import com.shihab.mukti.ui.common.dayUnitFor
import java.time.LocalDate
import java.time.ZoneId

/**
 * 2x2 home-screen widget: the current tier badge, the clean day count and the
 * tier name on one rounded tonal card. Colors follow the app's theme, dynamic
 * palette and language; tapping opens Mukti. No internet, no extra library.
 */
class StreakWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val views = buildViews(context)
        appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
        scheduleMidnight(context)
    }

    override fun onEnabled(context: Context) {
        scheduleMidnight(context)
    }

    override fun onDisabled(context: Context) {
        cancelMidnight(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_MIDNIGHT) {
            updateAll(context)
            scheduleMidnight(context)
            return
        }
        super.onReceive(context, intent)
    }

    companion object {
        internal const val ACTION_MIDNIGHT = "com.shihab.mukti.action.WIDGET_MIDNIGHT"
        private const val ALARM_REQUEST = 4117
        private const val OPEN_REQUEST = 4118

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val component = ComponentName(context, StreakWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            val views = buildViews(context)
            ids.forEach { id -> manager.updateAppWidget(id, views) }
        }

        // A single inexact alarm just past the next local midnight: day counts roll
        // over while the app is closed; doze may delay it, never drop it.
        fun scheduleMidnight(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val zone = ZoneId.systemDefault()
            val nextMidnight = LocalDate.now(zone)
                .plusDays(1)
                .atStartOfDay(zone)
                .plusSeconds(2)
                .toInstant()
                .toEpochMilli()
            val pending = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST,
                Intent(context, StreakWidgetProvider::class.java).setAction(ACTION_MIDNIGHT),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            alarmManager.setWindow(AlarmManager.RTC, nextMidnight, 60_000L, pending)
        }

        fun cancelMidnight(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pending = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST,
                Intent(context, StreakWidgetProvider::class.java).setAction(ACTION_MIDNIGHT),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }

        private fun buildViews(context: Context): RemoteViews {
            val repository = PreferencesRepository(context)
            val strings = stringsFor(repository.resolveLanguage(repository.languageSetting()))
            val dark = isDarkActive(context, repository)
            val palette = paletteFor(context, repository, dark)
            val start = repository.journeyStartTime()
            val elapsedDays = if (start == null) {
                0L
            } else {
                ((System.currentTimeMillis() - start).coerceAtLeast(0L)) / DAY_MILLIS
            }
            val tiers = rankTiers(strings)
            val tier = tiers.lastOrNull { elapsedDays >= it.days } ?: tiers.first()

            val views = RemoteViews(context.packageName, R.layout.widget_streak)
            views.setImageViewBitmap(R.id.widget_bg, roundedBitmap(256, 0.165f, palette.background))
            views.setImageViewBitmap(R.id.widget_badge_bg, roundedBitmap(96, 0.34f, palette.badge))
            views.setImageViewBitmap(
                R.id.widget_badge_icon,
                tintedIconBitmap(context, tier.icon, palette.onBadge, 64),
            )
            views.setTextColor(R.id.widget_days, palette.onBackground)
            views.setTextColor(R.id.widget_unit, palette.onVariant)
            views.setTextColor(R.id.widget_tier, palette.onVariant)

            if (start == null) {
                views.setTextViewText(R.id.widget_days, strings.startToday)
                views.setTextViewTextSize(R.id.widget_days, TypedValue.COMPLEX_UNIT_SP, 16f)
                views.setViewVisibility(R.id.widget_unit, View.GONE)
                views.setTextViewText(R.id.widget_tier, strings.appName)
                views.setContentDescription(R.id.widget_root, strings.startToday)
            } else {
                val unit = dayUnitFor(elapsedDays, strings)
                views.setTextViewText(R.id.widget_days, elapsedDays.toString())
                views.setTextViewTextSize(R.id.widget_days, TypedValue.COMPLEX_UNIT_SP, 34f)
                views.setViewVisibility(R.id.widget_unit, View.VISIBLE)
                views.setTextViewText(R.id.widget_unit, unit)
                views.setTextViewText(R.id.widget_tier, tier.title)
                views.setContentDescription(
                    R.id.widget_root,
                    "$elapsedDays $unit · ${tier.title}",
                )
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(
                    context,
                    OPEN_REQUEST,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            return views
        }

        private fun isDarkActive(context: Context, repository: PreferencesRepository): Boolean =
            when (repository.themeMode()) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> (context.resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            }

        private fun paletteFor(
            context: Context,
            repository: PreferencesRepository,
            dark: Boolean,
        ): StoredWidgetPalette {
            if (dark && repository.amoledDark()) {
                return StoredWidgetPalette(
                    background = 0xFF000000.toInt(),
                    onBackground = 0xFFE6E0E9.toInt(),
                    onVariant = 0xFFCAC4D0.toInt(),
                    badge = 0xFF4A4458.toInt(),
                    onBadge = 0xFFE8DEF8.toInt(),
                )
            }
            WidgetPaletteStore.read(context, dark)?.let { return it }
            return if (dark) {
                StoredWidgetPalette(
                    background = 0xFF211F26.toInt(),
                    onBackground = 0xFFE6E0E9.toInt(),
                    onVariant = 0xFFCAC4D0.toInt(),
                    badge = 0xFF4A4458.toInt(),
                    onBadge = 0xFFE8DEF8.toInt(),
                )
            } else {
                StoredWidgetPalette(
                    background = 0xFFF3EDF7.toInt(),
                    onBackground = 0xFF1D1B20.toInt(),
                    onVariant = 0xFF49454F.toInt(),
                    badge = 0xFFD6CCE6.toInt(),
                    onBadge = 0xFF1D192B.toInt(),
                )
            }
        }

        private fun roundedBitmap(sizePx: Int, cornerFraction: Float, color: Int): Bitmap {
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            val radius = sizePx * cornerFraction
            canvas.drawRoundRect(
                RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()),
                radius,
                radius,
                paint,
            )
            return bitmap
        }

        private fun tintedIconBitmap(
            context: Context,
            iconRes: Int,
            color: Int,
            sizePx: Int,
        ): Bitmap {
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val drawable = context.getDrawable(iconRes)?.mutate() ?: return bitmap
            drawable.setTint(color)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(Canvas(bitmap))
            return bitmap
        }
    }
}

/** Re-syncs the widget after reboot, app update or a clock/timezone change. */
class WidgetRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                StreakWidgetProvider.updateAll(context)
                StreakWidgetProvider.scheduleMidnight(context)
            }
        }
    }
}
