package org.example.truescore.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.example.truescore.R
import androidx.compose.ui.platform.LocalContext

import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.League
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing
import java.time.LocalDate


/**
 * A composable section displaying a clickable [Card] with a league name that can be expanded
 * to show its matches for a selected date.
 *
 * When expanded, it triggers match loading and shows a list of [MatchCard]s or relevant states
 * like loading, error, or empty list.
 *
 * @param league The [League] whose matches are shown.
 * @param matchState The UI state ([MatchUiState]) representing the loading/error/success state of the matches.
 * @param selectedDate The date for which to fetch and display matches.
 * @param expanded Whether the section is currently expanded or collapsed.
 * @param onToggleExpand Callback when the card is clicked to expand or collapse the section.
 * @param onLoadMatches Callback to load matches for the [league] and [selectedDate] when expanded.
 * @param betSelections The list of currently selected [BetSelection]s by the user for the visible matches.
 * @param onBetSelected Callback triggered when a user selects a [BetOption] for a match.
 * @param onClearMatches Callback to clear match data for a specific league when collapsed.
 * @param alreadyPlacedBets List of [BetSelection]s already submitted by the user to disable edits.
 */
@Composable
fun LeagueWithMatchesSection(
    league: League,
    matchState: MatchUiState<List<FullMatch>>?,
    selectedDate: String,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onLoadMatches: (League, String) -> Unit,
    betSelections: List<BetSelection>,
    onBetSelected: (FullMatch, BetOption) -> Unit,
    onClearMatches: (String) -> Unit,
    alreadyPlacedBets: List<BetSelection>
) {

    val cardBackgroundColor by animateColorAsState(
        targetValue = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    )
    val contentColor by animateColorAsState(
        targetValue = if (expanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    )
    val context= LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.extraSmall)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (expanded) onClearMatches(league.id)
                    onToggleExpand()
                },
            colors = CardDefaults.cardColors(
                containerColor = cardBackgroundColor),
            elevation = CardDefaults.cardElevation(SpecificSpacing.extraExtraSmall),
            shape = RoundedCornerShape(SpecificSpacing.smallMedium)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpecificSpacing.smallMedium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = league.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor
                )

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = context.getString(if (expanded) R.string.collapse else R.string.expand),
                    tint = contentColor
                )
            }
        }

        if (expanded) {
            LaunchedEffect(key1 = league.id, key2 = selectedDate) {
                onLoadMatches(league, selectedDate)
            }

            Spacer(modifier = Modifier.height(Spacing.small))

            when (matchState) {
                is MatchUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(Spacing.small))
                    }
                }

                is MatchUiState.Error -> Text(context.getString(R.string.error_with_message, matchState.message),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(Spacing.small)
                )

                is MatchUiState.Success -> {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                        if(matchState.data.isEmpty()) {
                            Spacer(modifier = Modifier.height(Spacing.small))
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(context.getString(R.string.no_matches_found))
                            }
                        }
                        matchState.data.forEach { match ->
                            MatchCard(
                                match = match,
                                selectedBet = betSelections.find { it.matchId == match.match.id }?.selected,
                                onBetSelected = { option ->
                                    onBetSelected(match, option)
                                },
                                alreadyPlacedBets = alreadyPlacedBets,
                                alwaysDisabled = LocalDate.parse(selectedDate).isBefore(LocalDate.now())
                            )
                        }
                    }
                }

                null -> Text(context.getString(R.string.no_matches_found), modifier = Modifier.padding(Spacing.small))
            }
        }
    }
}