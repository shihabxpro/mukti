package com.shihab.mukti.data.model

/** One finished streak: when it was reset, how long it had lasted and an optional reason key. */
data class ResetEvent(
    val atMillis: Long,
    val streakMillis: Long,
    val reason: String? = null,
)
