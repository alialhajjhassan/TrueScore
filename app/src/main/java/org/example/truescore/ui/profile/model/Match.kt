package org.example.truescore.ui.profile.model

data class Match(
    val homeTeamId: String = "",
    val awayTeamId: String = "",
    val leagueId: String = "",
    val countryId: String = "",
    val status: String = "",
    val time: String = "",
)

data class LeagueGroup(
    val leagueId: String,
    val countryId: String,
    val leagueName: String,
    val leagueLogo: Int,
    val matches: List<Match>
)