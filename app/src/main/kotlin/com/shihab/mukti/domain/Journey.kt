package com.shihab.mukti.domain

import com.shihab.mukti.data.model.ResetEvent

private const val MAX_RESET_EVENTS = 60

/**
 * The user's clean-streak journey. Pure domain data plus the rules that change it;
 * persistence and widget refresh stay in the data layer and [com.shihab.mukti.ui.MuktiViewModel].
 */
data class Journey(
    val startMillis: Long? = null,
    val bestStreakMillis: Long = 0L,
    val completedCleanMillis: Long = 0L,
    val resetCount: Int = 0,
    val history: List<ResetEvent> = emptyList(),
    val celebratedTierDays: Int = 0,
) {
    /** Starts a fresh journey, or returns null when one is already running. */
    fun start(startAtMillis: Long?, now: Long): Journey? {
        if (startMillis != null) return null
        // A backdated start can never sit in the future; a future pick falls back to now.
        val start = (startAtMillis ?: now).coerceIn(1L, now)
        return copy(startMillis = start)
    }

    /** Corrects when the current streak began without touching best/total/reset history. */
    fun adjustStart(startAtMillis: Long, now: Long): Journey? {
        if (startMillis == null) return null
        val start = startAtMillis.coerceIn(1L, now)
        if (start == startMillis) return null
        return copy(startMillis = start)
    }

    /** Finishes the current streak and begins a new one from [atMillis]. */
    fun reset(reason: String?, atMillis: Long): Journey? {
        val start = startMillis ?: return null
        val elapsed = (atMillis - start).coerceAtLeast(0L)
        return copy(
            startMillis = atMillis,
            bestStreakMillis = maxOf(bestStreakMillis, elapsed),
            completedCleanMillis = completedCleanMillis + elapsed,
            resetCount = resetCount + 1,
            history = (history +
                ResetEvent(atMillis = atMillis, streakMillis = elapsed, reason = reason))
                .takeLast(MAX_RESET_EVENTS),
            // A fresh streak starts from zero, so the first tiers can celebrate again.
            celebratedTierDays = 0,
        )
    }

    /** Marks [days] as the highest level already celebrated, or returns null if already done. */
    fun celebrate(days: Int): Journey? {
        if (days <= celebratedTierDays) return null
        return copy(celebratedTierDays = days)
    }
}
