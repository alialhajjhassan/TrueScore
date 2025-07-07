package org.example.truescore.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.Country
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.League
import org.example.truescore.data.repository.MatchRepository
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.appmodule.USER_EMAIL
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Named


/**
 * ViewModel for the Home screen.
 *
 * Manages state and business logic related to:
 * - Loading countries, leagues, and matches
 * - Handling user bet selections and submissions
 * - Managing already placed bets
 *
 * Uses Hilt for dependency injection.
 *
 * @property repository The MatchRepository used to fetch data
 * @property userEmail The email of the logged-in user, injected via @Named
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MatchRepository,
    @Named(USER_EMAIL) private val userEmail: String
) : ViewModel() {


    //UI state for list of countries
    private val _countryState = MutableStateFlow<MatchUiState<List<Country>>>(MatchUiState.Loading)
    val countryState: StateFlow<MatchUiState<List<Country>>> = _countryState.asStateFlow()

    //UI state for list of leagues in the selected country
    private val _leagueState = MutableStateFlow<MatchUiState<List<League>>>(MatchUiState.Loading)
    val leagueState: StateFlow<MatchUiState<List<League>>> = _leagueState.asStateFlow()

    //Map of league IDs to their respective match list UI states
    private val _matchStateMap =
        MutableStateFlow<Map<String, MatchUiState<List<FullMatch>>>>(emptyMap())
    val matchStateMap: StateFlow<Map<String, MatchUiState<List<FullMatch>>>> =
        _matchStateMap.asStateFlow()

    //The ID of the currently selected country
    private val _selectedCountryId = MutableStateFlow<String?>(null)
    val selectedCountryId: StateFlow<String?> = _selectedCountryId.asStateFlow()

    //List of bets currently selected by the user
    private val _betSelections = MutableStateFlow<List<BetSelection>>(emptyList())
    val betSelections: StateFlow<List<BetSelection>> = _betSelections.asStateFlow()

    //Set of match IDs for which the user has already placed bets
    private val _alreadyBetMatchIds = MutableStateFlow<Set<String>>(emptySet())
    val alreadyBetMatchIds: StateFlow<Set<String>> = _alreadyBetMatchIds

    //List of bets already placed and stored for a specific day
    private val _alreadyPlacedBets = MutableStateFlow<List<BetSelection>>(emptyList())
    val alreadyPlacedBets: StateFlow<List<BetSelection>> = _alreadyPlacedBets

    /**
     * Loads the list of available countries.
     * Automatically selects the first one if none is selected.
     */
    fun loadCountries() {
        viewModelScope.launch {
            _countryState.value = MatchUiState.Loading
            try {
                repository.getCountries().collectLatest { result ->
                    _countryState.value = MatchUiState.Success(result)
                    if (_selectedCountryId.value == null && result.isNotEmpty()) {
                        selectCountry(result.first().id)
                    }
                }
            } catch (e: Exception) {
                _countryState.value = MatchUiState.Error(e.message ?: "Failed to load countries")
            }
        }
    }

    /** Updates the selected country and triggers league loading.
    *
    * @param id The ID of the selected country
    */

    fun selectCountry(id: String) {
        if (_selectedCountryId.value != id) {
            _selectedCountryId.value = id
            loadLeaguesForCountry(id)
        }
    }


    /**
     * Loads the list of leagues for the given country.
     *
     * @param countryId The ID of the country
     */
    fun loadLeaguesForCountry(countryId: String) {
        viewModelScope.launch {
            _leagueState.value = MatchUiState.Loading
            try {
                repository.getLeaguesByCountry(countryId).collectLatest { result ->
                    _leagueState.value = MatchUiState.Success(result)
                }
            } catch (e: Exception) {
                _leagueState.value = MatchUiState.Error(e.message ?: "Failed to load leagues")
            }
        }
    }


    /**
     * Loads the matches for a given league and date.
     *
     * @param countryId The country ID
     * @param leagueId The league ID
     * @param date The date string (format: yyyy-MM-dd)
     */
    fun loadMatchesForLeague(countryId: String, leagueId: String, date: String) {
        viewModelScope.launch {
            _matchStateMap.update { it + (leagueId to MatchUiState.Loading) }
            try {
                repository.getMatchesByLeagueAndDate(countryId, leagueId, date)
                    .collectLatest { matches ->
                        _matchStateMap.update { current ->
                            current + (leagueId to MatchUiState.Success(matches))
                        }
                    }
            } catch (e: Exception) {
                _matchStateMap.update { current ->
                    current + (leagueId to MatchUiState.Error(
                        e.message ?: "Failed to load matches"
                    ))
                }
            }
        }
    }

    /**
     * Clears the UI state for a specific league's matches.
     *
     * @param leagueId The ID of the league to clear
     */
    fun clearMatchState(leagueId: String) {
        _matchStateMap.update { it - leagueId }
    }


    /**
     * Toggles the selection of a bet for a given match and date.
     * If the same option is selected again, it will be unselected.
     *
     * @param match The match the user is interacting with
     * @param selected The selected betting option
     * @param date The date associated with the match
     */
    fun toggleBetSelection(match: FullMatch, selected: BetOption, date: String) {
        _betSelections.update { current ->
            // look only at this match+date
            val existing = current.find { it.matchId == match.match.id && it.date == date }
            val withoutThis = current.filterNot { it.matchId == match.match.id && it.date == date }
            if (existing?.selected == selected) {
                // un-select
                withoutThis
            } else {
                // Add new selection
                withoutThis + BetSelection(
                    matchId = match.match.id,
                    homeTeam = match.homeTeam.abbreviatedName,
                    awayTeam = match.awayTeam.abbreviatedName,
                    league = match.league,
                    time = match.match.time,
                    date = date,
                    selected = selected
                )
            }
        }
    }

    /**
     * Confirms and submits all user-selected bets.
     * Saves them grouped by date and clears the current selections.
     */
    fun confirmBets() {
        // nothing to do if no bets at all
        val all = betSelections.value
        if (all.isEmpty()) return
        // group by the date each BetSelection carries
        val byDate: Map<String, List<BetSelection>> = all.groupBy { it.date }

        // for each day, push its own batch
        byDate.forEach { (date, betsForThatDay) ->
            repository.saveUserBets(
                userEmail = userEmail,
                date = date,
                bets = betsForThatDay,
                onComplete = {
                    // once saved, mark as placed …
                    val updatedIds = _alreadyBetMatchIds.value.toMutableSet()
                    updatedIds.addAll(betsForThatDay.map { it.matchId })
                    _alreadyBetMatchIds.value = updatedIds
                    _alreadyPlacedBets.value += betsForThatDay
                },
                onError = { /* … */ }
            )
        }

        // clear the UI selections entirely once saved
        _betSelections.value = emptyList()
    }

    /**
     * Loads already placed bets by the user for a specific date.
     *
     * @param selectedDate The date to retrieve placed bets for
     */
    fun loadUserBets(selectedDate: LocalDate) {

        viewModelScope.launch {
            try {
                val bets = repository.getUserBetsForDate(userEmail, selectedDate.toString())
                _alreadyPlacedBets.value = bets

            } catch (e: Exception) {
                _alreadyPlacedBets.value = emptyList() // oppure lascia invariato
            }
        }
    }

}