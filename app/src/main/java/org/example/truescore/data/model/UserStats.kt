package org.example.truescore.data.model



/**
 * Statistics about a user's betting performance.
 *
 * @property userEmail Email address of the user
 * @property winningBets Total number of winning bets
 * @property totalMatchesBet Total number of matches the user placed bets on
 */
data class UserStats(
    val userEmail: String = "",
    val winningBets: Int = 0,
    val totalMatchesBet: Int = 0,
)

