package com.shihab.mukti.domain

import com.shihab.mukti.R
import com.shihab.mukti.Strings

internal data class RankTier(val days: Int, val title: String, val icon: Int)

internal enum class RankState { ACHIEVED, CURRENT, LOCKED }

internal fun rankTiers(strings: Strings): List<RankTier> = listOf(
    RankTier(0, strings.rankBeginner, R.drawable.ic_rank_beginner),
    RankTier(3, strings.rankAwakening, R.drawable.ic_rank_awakening),
    RankTier(7, strings.rankDisciplined, R.drawable.ic_rank_disciplined),
    RankTier(14, strings.rankFocused, R.drawable.ic_rank_focused),
    RankTier(21, strings.rankResilient, R.drawable.ic_rank_resilient),
    RankTier(30, strings.rankWarrior, R.drawable.ic_rank_warrior),
    RankTier(45, strings.rankGuardian, R.drawable.ic_rank_guardian),
    RankTier(60, strings.rankElite, R.drawable.ic_rank_elite),
    RankTier(90, strings.rankMaster, R.drawable.ic_rank_master),
    RankTier(120, strings.rankLegend, R.drawable.ic_rank_legend),
    RankTier(180, strings.rankGrandmaster, R.drawable.ic_rank_grandmaster),
    RankTier(365, strings.rankChampion, R.drawable.ic_rank_champion),
)

/** Index of the highest tier reached after [elapsedMillis] of clean streak. */
internal fun currentRankIndex(tiers: List<RankTier>, elapsedMillis: Long): Int {
    val elapsedDays = elapsedMillis / DAY_MILLIS
    return tiers.indexOfLast { elapsedDays >= it.days }.coerceAtLeast(0)
}

internal fun rankStateAt(index: Int, currentIndex: Int): RankState = when {
    index < currentIndex -> RankState.ACHIEVED
    index == currentIndex -> RankState.CURRENT
    else -> RankState.LOCKED
}
