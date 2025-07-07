package org.example.truescore.data.model


/**
 * Represents a user's selection for a single match.
 *
 * @property matchId ID of the match
 * @property homeTeam Abbreviated name of the home team
 * @property awayTeam Abbreviated name of the away team
 * @property league The league to which the match belongs
 * @property time Match start time
 * @property date Date of the match (yyyy-MM-dd format)
 * @property selected The user's selected bet option
 * @property result The actual result of the match (null if not completed yet)
 */
data class  BetSelection(
    val matchId: String,
    val homeTeam: String,
    val awayTeam: String,
    val league: League,
    val time: String,
    val date: String,
    val selected: BetOption,
    val result: BetOption? = null // null means not completed yet
)