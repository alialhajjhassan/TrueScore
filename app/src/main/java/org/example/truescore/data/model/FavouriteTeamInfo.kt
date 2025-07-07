package org.example.truescore.data.model



/**
 * Wrapper that contains information about a match involving a favorite team,
 * along with any already placed bets by the user.
 *
 * @property match The full match details
 * @property alreadyPlacedBets List of bets already placed on the match
 */
data class FavouriteTeamInfo(
    val match: FullMatch,
    val alreadyPlacedBets: List<BetSelection>
)