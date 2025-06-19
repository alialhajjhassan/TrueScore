package org.example.truescore.ui.profile.model

data class LeagueGroupPrediction(
    val leagueId: String,
    val leagueName: String,
    val predictions: List<MatchPrediction>
)
