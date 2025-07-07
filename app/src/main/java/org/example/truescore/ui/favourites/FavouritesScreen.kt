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
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.components.MatchCard
import org.example.truescore.ui.components.TeamSearchBar
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing
import org.example.truescore.ui.theme.Weight
import java.time.LocalDate


/**
 * Schermata dei team preferiti.
 *
 * Consente di cercare team, aggiungerli/rimuoverli dai preferiti e visualizzare
 * le partite future dei team preferiti nella data selezionata.
 *
 * @param selectedDate Data per cui caricare le partite.
 * @param viewModel ViewModel iniettato via Hilt, gestisce lo stato e le interazioni.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(selectedDate: LocalDate
,viewModel: FavouriteViewModel = hiltViewModel()) {

    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val favourites by viewModel.favourites.collectAsState()
    val bets by viewModel.alreadyPlacedBets.collectAsState()
    val matches by viewModel.fullMatches.collectAsState()


    LaunchedEffect( selectedDate) {
        viewModel.loadUserBets( selectedDate)
    }

    Column(modifier = Modifier.padding(Spacing.medium)) {

        // --- Search Bar ---
        TeamSearchBar(
            searchQuery = searchQuery,
            searchResults = searchResults,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onTeamSelected = { team -> viewModel.toggleFavourite(team.id) }
        )

        Spacer(modifier = Modifier.height(Spacing.large))

        Text(
            text = context.getString(R.string.favourite_teams),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = Spacing.small),
            color = MaterialTheme.colorScheme.onBackground
        )

        when (favourites) {
            is MatchUiState.Loading -> LoadingSpinner()
            is MatchUiState.Error -> Text(
                text = context.getString(
                    R.string.error_message,
                    (favourites as MatchUiState.Error).message
                ),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )

            is MatchUiState.Success -> {
                val favs = (favourites as MatchUiState.Success).data
                if (favs.isEmpty()) {
                    Text(
                        context.getString(R.string.no_favourites_added_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )
                } else {
                    var expandedCardId by remember { mutableStateOf<String?>(null) }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(SpecificSpacing.smallMedium)) {
                        items(favs) { team ->
                            val isExpanded = expandedCardId == team.id

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    ElevatedCard(
                                        modifier = Modifier.weight(Weight.full),
                                        colors = CardDefaults.elevatedCardColors(MaterialTheme.colorScheme.surfaceVariant),
                                        shape = MaterialTheme.shapes.medium,
                                        elevation = CardDefaults.elevatedCardElevation()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    expandedCardId = if (isExpanded) null else team.id
                                                    if (!isExpanded) {
                                                        viewModel.getFullMatchesByTeamAndDateFlow(
                                                            team.id,
                                                            selectedDate.toString()
                                                        )
                                                    }
                                                }
                                                .padding(horizontal = Spacing.medium, vertical = SpecificSpacing.smallMedium),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = team.teamName,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.weight(Weight.full),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ExpandMore,
                                                contentDescription = context.getString(R.string.expand_matches),
                                                modifier = Modifier.padding(start = Spacing.small),
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )

                                            Spacer(modifier = Modifier.width(Spacing.small))

                                            IconButton(
                                                onClick = { viewModel.toggleFavourite(team.id) },
                                                modifier = Modifier.align(Alignment.CenterVertically)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Favorite,
                                                    contentDescription = context.getString(R.string.unfavourite),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        if (isExpanded) {
                                            when (matches) {
                                                is MatchUiState.Loading -> LoadingSpinner()
                                                is MatchUiState.Error -> Text(
                                                    text = context.getString(
                                                        R.string.error_message,
                                                        (matches as MatchUiState.Error).message
                                                    ),
                                                    color = MaterialTheme.colorScheme.error,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )

                                                is MatchUiState.Success -> {
                                                    val matchesForTeam =
                                                        (matches as MatchUiState.Success).data
                                                    if (matchesForTeam.isEmpty()) {
                                                        Text(
                                                            context.getString(R.string.no_matches_found),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            modifier = Modifier.align(
                                                                Alignment.CenterHorizontally
                                                            ),
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    } else {
                                                        Column(
                                                            modifier = Modifier.padding(
                                                                horizontal = Spacing.medium,
                                                                vertical = Spacing.small
                                                            )
                                                        ) {
                                                            matchesForTeam.filter {
                                                                it.match.homeTeamId == team.id || it.match.awayTeamId == team.id
                                                            }.forEach { fullMatch ->
                                                                MatchCard(
                                                                    match = fullMatch,
                                                                    alreadyPlacedBets = bets,
                                                                    alwaysDisabled = true
                                                                )
                                                                Spacer(modifier = Modifier.height(Spacing.small))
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