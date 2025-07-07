package org.example.truescore.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.CountrySelectorRow
import org.example.truescore.ui.components.LeagueWithMatchesSection
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.components.SchedaCartFab
import org.example.truescore.ui.profile.viewModel.ProfileViewModel
import org.example.truescore.ui.theme.Spacing
import java.time.LocalDate

/**
 * Composable function representing the main Home Screen.
 *
 * It displays:
 * - A country selector to filter leagues
 * - A list of leagues with their matches
 * - A floating action button to confirm selected bets
 *
 * @param selectedDate The date for which matches and bets should be shown
 * @param viewModel The HomeViewModel providing UI state and business logic (injected by Hilt by default)
 */
@Composable
fun HomeScreen(selectedDate: LocalDate,
               viewModel: HomeViewModel = hiltViewModel()) {


    // Collect UI states from ViewModel
    val countryState by viewModel.countryState.collectAsState()
    val leagueState by viewModel.leagueState.collectAsState()
    val matchUiStates by viewModel.matchStateMap.collectAsState()
    val selectedCountryId by viewModel.selectedCountryId.collectAsState()
    val betSelections by viewModel.betSelections.collectAsState()
    val alreadyPlacedBets by viewModel.alreadyPlacedBets.collectAsState()


    // Keeps track of which leagues are expanded
    var expandedLeagues by rememberSaveable  { mutableStateOf(setOf<String>()) }


    // Load countries only once when screen appears
    LaunchedEffect(Unit) {
        viewModel.loadCountries()
    }

    // Reload leagues when a country is selected
    LaunchedEffect(selectedCountryId) {
        expandedLeagues = emptySet()
        selectedCountryId?.let { viewModel.loadLeaguesForCountry(it) }
    }

    // Load user's bets when date changes
    LaunchedEffect(selectedDate) {
            viewModel.loadUserBets(selectedDate)
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(Spacing.medium)) {

        Spacer(Modifier.height(Spacing.medium))

        // Country Selector
        when (countryState) {
            is MatchUiState.Loading -> LoadingSpinner()
            is MatchUiState.Error -> Text( text = stringResource(id = R.string.error_with_message, (countryState as MatchUiState.Error).message))
            is MatchUiState.Success -> {
                val countries = (countryState as MatchUiState.Success).data
                CountrySelectorRow(
                    countries = countries,
                    selectedCountryId = selectedCountryId,
                    onCountrySelected = { viewModel.selectCountry(it.id) }
                )
            }
        }

        Spacer(Modifier.height(Spacing.medium))

        // League and Match List Section
        when (leagueState) {
            is MatchUiState.Loading -> LoadingSpinner()
            is MatchUiState.Error -> Text( text = stringResource(id = R.string.error_with_message, (leagueState as MatchUiState.Error).message))
            is MatchUiState.Success -> {
                val leagues = (leagueState as MatchUiState.Success).data
                LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    items(leagues, key = { it.id }) { league ->
                        LeagueWithMatchesSection(
                            league = league,
                            matchState = matchUiStates[league.id],
                            selectedDate = selectedDate.toString(),
                            expanded = expandedLeagues.contains(league.id),
                            onToggleExpand = {
                                expandedLeagues = if (expandedLeagues.contains(league.id)) {
                                    expandedLeagues - league.id
                                } else {
                                    expandedLeagues + league.id
                                }
                            },
                            onLoadMatches = { l, date ->
                                viewModel.loadMatchesForLeague(l.countryId, l.id, date)
                            },
                            onClearMatches = { leagueId ->
                                viewModel.clearMatchState(leagueId)
                            },
                            betSelections = betSelections,
                            onBetSelected = { match, selected ->
                                //viewModel.toggleBetSelection(match, selected)
                                viewModel.toggleBetSelection(match, selected, selectedDate.toString())
                            },
                            alreadyPlacedBets = alreadyPlacedBets
                        )
                    }
                }
            }
        }
    }

    // Floating action button for confirming bets
    SchedaCartFab(
        selections = betSelections,
        onConfirm = {
                viewModel.confirmBets()

        }
    )
}

