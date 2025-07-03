package org.example.truescore.ui.profile.model

import org.example.truescore.data.model.BetOption

data class MatchPrediction(
    val homeTeam: String = "",
    val awayTeam: String = "",
    val leagueId: String = "",
    val leagueName: String = "",
    val match: MatchPredictionInfo,
    val selected: BetOption,
    val time: String = "",
    val logoHome: String = "",
    val logoAway: String = ""
)

data class MatchPredictionInfo(
    val matchId: String = "",
    val scoreHome: String = "",
    val scoreAway: String = "",
    val status: String = "",
    val result: String = "",
)