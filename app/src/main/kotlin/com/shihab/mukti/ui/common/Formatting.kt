package com.shihab.mukti.ui.common

import com.shihab.mukti.Strings
import com.shihab.mukti.data.model.Language
import com.shihab.mukti.domain.DAY_MILLIS
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

internal val MILESTONE_DAYS = intArrayOf(3, 7, 14, 21, 30, 45, 60, 90, 120, 180, 365)
internal data class MilestoneProgress(val nextDays: Int, val fraction: Float)

internal fun milestoneProgress(elapsedMillis: Long): MilestoneProgress {
    val elapsedDays = elapsedMillis.toDouble() / DAY_MILLIS.toDouble()
    val previous = MILESTONE_DAYS.lastOrNull { it <= elapsedDays } ?: 0
    val next = MILESTONE_DAYS.firstOrNull { it > elapsedDays }
        ?: (((elapsedDays / 365.0).toInt() + 1) * 365)
    val span = (next - previous).coerceAtLeast(1).toDouble()
    val fraction = ((elapsedDays - previous) / span).coerceIn(0.0, 1.0).toFloat()
    return MilestoneProgress(nextDays = next, fraction = fraction)
}

internal fun dayUnitFor(count: Long, strings: Strings): String =
    if (count == 1L) strings.dayUnitOne else strings.dayUnit

// Reason keys are stored in the event log; labels are resolved through Strings so the
// same entry reads correctly after a language switch.
internal val REASON_KEYS = listOf("porn", "night", "alone", "stress", "scrolling", "boredom", "tired")

internal fun reasonLabelFor(key: String, strings: Strings): String? = when (key) {
    "porn" -> strings.reasonPorn
    "night" -> strings.reasonNight
    "alone" -> strings.reasonAlone
    "stress" -> strings.reasonStress
    "scrolling" -> strings.reasonScrolling
    "boredom" -> strings.reasonBoredom
    "tired" -> strings.reasonTired
    else -> null
}

// Time left until the next level: days when a full day or more remains, then hours, then
// minutes, so the last stretch of a tier counts down instead of repeating "1 day".
internal fun formatRemaining(millis: Long, strings: Strings): String {
    val days = millis / DAY_MILLIS
    if (days >= 1L) {
        return "$days ${if (days == 1L) strings.daysLeftOne else strings.daysLeft}"
    }
    val hours = millis / (60L * 60L * 1000L)
    if (hours >= 1L) {
        return "$hours ${if (hours == 1L) strings.hoursLeftOne else strings.hoursLeft}"
    }
    val minutes = (millis / (60L * 1000L)).coerceAtLeast(1L)
    return "$minutes ${if (minutes == 1L) strings.minutesLeftOne else strings.minutesLeft}"
}

internal fun formatDuration(millis: Long, strings: Strings): String {
    val days = millis / DAY_MILLIS
    if (days > 0L) return "$days ${dayUnitFor(days, strings)}"
    val hours = millis / (60L * 60L * 1000L)
    return "$hours ${strings.hourShort}"
}

internal fun localeFor(language: Language): Locale =
    Locale.forLanguageTag(if (language == Language.BENGALI) "bn-BD" else "en-US")

// DateTimeFormatter is immutable and thread-safe; build one per language instead of a
// fresh formatter on every row and every clock tick.
private val startDateFormatters: Map<Language, DateTimeFormatter> =
    Language.entries.associateWith { language ->
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(localeFor(language))
    }

private val startTimeFormatters: Map<Language, DateTimeFormatter> =
    Language.entries.associateWith { language ->
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(localeFor(language))
    }

internal fun formatStartDate(millis: Long, language: Language): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(startDateFormatters.getValue(language))

internal fun formatStartTime(millis: Long, language: Language): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(startTimeFormatters.getValue(language))

internal fun formatElapsedShort(millis: Long, strings: Strings): String {
    val days = millis / DAY_MILLIS
    val hours = (millis / (60L * 60L * 1000L)) % 24L
    val minutes = (millis / (60L * 1000L)) % 60L
    val parts = buildList {
        if (days > 0L) add("$days ${dayUnitFor(days, strings)}")
        if (hours > 0L) add("$hours ${strings.hourShort}")
        if (minutes > 0L || isEmpty()) add("$minutes ${strings.minuteShort}")
    }
    return parts.joinToString(" ")
}

internal fun Long.pad2(): String = toString().padStart(2, '0')
