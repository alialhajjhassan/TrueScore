package org.example.truescore.ui.favourites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.components.MatchCard
import org.example.truescore.ui.components.TeamSearchBar
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(selectedDate: LocalDate) {
    val user = FirebaseAuth.getInstance().currentUser
    val email = user?.email ?: ""

    val viewModel: FavouriteViewModel = viewModel(factory = FavouriteViewModelFactory(email))

    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val favourites by viewModel.favourites.collectAsState()
    val bets by viewModel.alreadyPlacedBets.collectAsState()
    val matches by viewModel.fullMatches.collectAsState()

    //var expanded by remember { mutableStateOf(false) }

    // Trigger initial data load
    LaunchedEffect(email, selectedDate) {
        viewModel.loadUserBets(email, selectedDate)
    }

    Column(modifier = Modifier.padding(16.dp)) {

        // --- Search Bar ---
        TeamSearchBar(
            searchQuery = searchQuery,
            searchResults = searchResults,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onTeamSelected = { team -> viewModel.toggleFavourite(team.id) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Favourite Teams",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        when (favourites) {
            is MatchUiState.Loading -> LoadingSpinner()
            is MatchUiState.Error -> Text("Error: ${(favourites as MatchUiState.Error).message}")
            is MatchUiState.Success -> {
                val favs = (favourites as MatchUiState.Success).data
                if (favs.isEmpty()) {
                    Text("No favourites added yet.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.align(
                        Alignment.CenterHorizontally))
                }  else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(favs) { team ->
                            var expandedCard by remember { mutableStateOf(false) }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    ElevatedCard(
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.medium,
                                        elevation = CardDefaults.elevatedCardElevation()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    expandedCard = !expandedCard
                                                    if (expandedCard) {
                                                        viewModel.getFullMatchesByTeamAndDateFlow(team.id, selectedDate.toString())
                                                    }
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = team.teamName,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ExpandMore,
                                                contentDescription = "Expand Matches",
                                                modifier = Modifier.padding(start = 8.dp)
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            IconButton(
                                                onClick = { viewModel.toggleFavourite(team.id) },
                                                modifier = Modifier.align(Alignment.CenterVertically)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Favorite,
                                                    contentDescription = "Unfavourite",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        if (expandedCard) {
                                            when(matches) {
                                                is MatchUiState.Loading -> LoadingSpinner()
                                                is MatchUiState.Error -> Text("Error: ${(matches as MatchUiState.Error).message}")

                                                is MatchUiState.Success -> {
                                                    val matchesForTeam = (matches as MatchUiState.Success).data
                                                    if (matchesForTeam.isEmpty()) {
                                                        Text("No Matches found.",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            modifier = Modifier.align(
                                                                Alignment.CenterHorizontally)
                                                        )
                                                    }  else {
                                                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                                            matchesForTeam.filter {
                                                                it.match.homeTeamId == team.id || it.match.awayTeamId == team.id
                                                            }.forEach { fullMatch ->
                                                                MatchCard(
                                                                    match = fullMatch,
                                                                    alreadyPlacedBets = bets,
                                                                    alwaysDisabled = true
                                                                )
                                                                Spacer(modifier = Modifier.height(8.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}