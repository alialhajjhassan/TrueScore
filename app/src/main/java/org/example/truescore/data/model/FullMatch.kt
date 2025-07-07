package org.example.truescore.data.model



/**
 * Represents a fully detailed match with team, league, and country info.
 *
 * @property match Basic match data
 * @property homeTeam Information about the home team
 * @property awayTeam Information about the away team
 * @property league The league in which the match is played
 * @property country The country the league belongs to
 */
data class FullMatch(
    val match: Match,
    val homeTeam: Team,
    val awayTeam: Team,
    val league: League,
    val country: Country
)
