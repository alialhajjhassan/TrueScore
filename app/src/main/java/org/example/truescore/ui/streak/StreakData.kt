package org.example.truescore.ui.streak


/**
 * Represents streak-related statistics for betting matches.
 *
 * @property winningStreak Current number of consecutive winning bets.
 * @property bestWinningStreak Highest number of consecutive winning bets recorded.
 * @property bestDate Date when the best winning streak was achieved, formatted as a string.
 * @property totalMatchesBet Total number of matches the user has placed bets on.
 * @property winningBets Total number of bets that were won.
 */
data class StreakData(
    val winningStreak: Int,
    val bestWinningStreak: Int,
    val bestDate: String = "",
    val totalMatchesBet: Int = 0,
    val winningBets: Int = 0
)