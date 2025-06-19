package org.example.truescore.data.model

data class FavouriteTeamInfo(
    val match: FullMatch,
    val alreadyPlacedBets: List<BetSelection>
)