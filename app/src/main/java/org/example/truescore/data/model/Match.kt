package org.example.truescore.data.model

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