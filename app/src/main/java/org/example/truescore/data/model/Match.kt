package org.example.truescore.data.model


/**
 * Basic match data model.
 *
 * @property id Unique match ID
 * @property time Time of the match (e.g., 20:45)
 * @property status Status of the match (e.g., "upcoming", "finished")
 * @property homeTeamId ID of the home team
 * @property scoreHome Home team's score (if completed)
 * @property scoreAway Away team's score (if completed)
 * @property awayTeamId ID of the away team
 * @property leagueId ID of the league the match belongs to
 * @property countryId ID of the country the match belongs to
 */

data class Match(
    val id: String = "",
    val time: String = "",
    val status: String = "",
    val homeTeamId: String = "",
    val scoreHome: String = "",
    val scoreAway: String = "",
    val awayTeamId: String = "",
    val leagueId: String = "",
    val countryId: String = ""
)