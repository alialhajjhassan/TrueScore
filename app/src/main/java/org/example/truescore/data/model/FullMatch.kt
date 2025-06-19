package org.example.truescore.data.model

// Fully enriched match used in UI
data class FullMatch(
    val match: Match,
    val homeTeam: Team,
    val awayTeam: Team,
    val league: League,
    val country: Country
)
