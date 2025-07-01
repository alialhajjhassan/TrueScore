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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.CountrySelectorRow
import org.example.truescore.ui.components.LeagueWithMatchesSection
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.components.SchedaCartFab
import org.example.truescore.ui.theme.Spacing
import java.time.LocalDate


@Composable
fun HomeScreen(selectedDate: LocalDate) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory())

    val countryState by viewModel.countryState.collectAsState()
    val leagueState by viewModel.leagueState.collectAsState()
    val matchUiStates by viewModel.matchStateMap.collectAsState()
    val selectedCountryId by viewModel.selectedCountryId.collectAsState()
    val betSelections by viewModel.betSelections.collectAsState()
    val alreadyPlacedBets by viewModel.alreadyPlacedBets.collectAsState()


    val user = FirebaseAuth.getInstance().currentUser

    var expandedLeagues by rememberSaveable  { mutableStateOf(setOf<String>()) }

    LaunchedEffect(Unit) {
        viewModel.loadCountries()
    }

    LaunchedEffect(selectedCountryId) {
        expandedLeagues = emptySet()
        selectedCountryId?.let { viewModel.loadLeaguesForCountry(it) }
    }

    LaunchedEffect(user?.email, selectedDate) {
        user?.email?.let {
            viewModel.loadUserBets(it, selectedDate)
        }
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

        // League and Matches using the new component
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

    // Scheda dialog cart
    SchedaCartFab(
        selections = betSelections,
        onConfirm = {
            user?.email?.let {
                viewModel.confirmBets(it)
            }
        }
    )
}

