package org.example.truescore.ui.streak

data class StreakData(
    val winningStreak: Int,
    val bestWinningStreak: Int,
    val bestDate: String = "",
    val totalMatchesBet: Int = 0,
    val winningBets: Int = 0
)