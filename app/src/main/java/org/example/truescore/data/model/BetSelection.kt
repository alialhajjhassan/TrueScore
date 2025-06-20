package org.example.truescore.data.model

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