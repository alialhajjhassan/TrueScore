package org.example.truescore.ui.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.League
import org.example.truescore.domain.state.MatchUiState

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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (expanded) onClearMatches(league.id)
                    onToggleExpand()
                },
            colors = CardDefaults.cardColors(
                containerColor = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = league.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (expanded) {
            LaunchedEffect(key1 = league.id, key2 = selectedDate) {
                onLoadMatches(league, selectedDate)
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (matchState) {
                is MatchUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                    }
                }

                is MatchUiState.Error -> Text(
                    "Error: ${matchState.message}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )

                is MatchUiState.Success -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if(matchState.data.isEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "No matches found")
                            }
                        }
                        matchState.data.forEach { match ->
                            MatchCard(
                                match = match,
                                selectedBet = betSelections.find { it.matchId == match.match.id }?.selected,
                                onBetSelected = { option ->
                                    onBetSelected(match, option)
                                },
                                alreadyPlacedBets = alreadyPlacedBets
                            )
                        }
                    }
                }

                null -> Text("Tap to load matches", modifier = Modifier.padding(8.dp))
            }
        }
    }
}