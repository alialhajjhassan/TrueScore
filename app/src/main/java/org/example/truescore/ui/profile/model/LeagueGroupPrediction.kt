package org.example.truescore.ui.profile.model


/**
 * Represents a group of predictions associated with a specific league.
 *
 * @property leagueId Unique identifier of the league.
 * @property leagueName Name of the sports league.
 * @property predictions List of match predictions within the league.
 */
data class LeagueGroupPrediction(
    val leagueId: String,
    val leagueName: String,
    val predictions: List<MatchPrediction>
)
