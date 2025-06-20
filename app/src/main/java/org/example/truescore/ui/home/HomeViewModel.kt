package org.example.truescore.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import java.time.LocalDate

class HomeViewModel(private val repository: MatchRepository) : ViewModel() {

    private val _countryState = MutableStateFlow<MatchUiState<List<Country>>>(MatchUiState.Loading)
    val countryState: StateFlow<MatchUiState<List<Country>>> = _countryState.asStateFlow()

    private val _leagueState = MutableStateFlow<MatchUiState<List<League>>>(MatchUiState.Loading)
    val leagueState: StateFlow<MatchUiState<List<League>>> = _leagueState.asStateFlow()

    private val _matchStateMap = MutableStateFlow<Map<String, MatchUiState<List<FullMatch>>>>(emptyMap())
    val matchStateMap: StateFlow<Map<String, MatchUiState<List<FullMatch>>>> = _matchStateMap.asStateFlow()

    private val _selectedCountryId = MutableStateFlow<String?>(null)
    val selectedCountryId: StateFlow<String?> = _selectedCountryId.asStateFlow()

    private val _betSelections = MutableStateFlow<List<BetSelection>>(emptyList())
    val betSelections: StateFlow<List<BetSelection>> = _betSelections.asStateFlow()

    private val _alreadyBetMatchIds = MutableStateFlow<Set<String>>(emptySet())
    val alreadyBetMatchIds: StateFlow<Set<String>> = _alreadyBetMatchIds

    private val _alreadyPlacedBets = MutableStateFlow<List<BetSelection>>(emptyList())
    val alreadyPlacedBets: StateFlow<List<BetSelection>> = _alreadyPlacedBets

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

    fun selectCountry(id: String) {
        if (_selectedCountryId.value != id) {
            _selectedCountryId.value = id
            loadLeaguesForCountry(id)
        }
    }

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

    fun loadMatchesForLeague(countryId: String, leagueId: String, date: String) {
        viewModelScope.launch {
            _matchStateMap.update { it + (leagueId to MatchUiState.Loading) }
            try {
                repository.getMatchesByLeagueAndDate(countryId, leagueId, date).collectLatest { matches ->
                    _matchStateMap.update { current ->
                        current + (leagueId to MatchUiState.Success(matches))
                    }
                }
            } catch (e: Exception) {
                _matchStateMap.update { current ->
                    current + (leagueId to MatchUiState.Error(e.message ?: "Failed to load matches"))
                }
            }
        }
    }

    fun clearMatchState(leagueId: String) {
        _matchStateMap.update { it - leagueId }
    }

    /*fun toggleBetSelection(match: FullMatch, selected: BetOption) {
        _betSelections.update { current ->
            val existing = current.find { it.matchId == match.match.id }
            if (existing?.selected == selected) {
                current.filterNot { it.matchId == match.match.id } // unselect
            } else {
                current.filterNot { it.matchId == match.match.id } + BetSelection(
                    matchId = match.match.id,
                    homeTeam = match.homeTeam.abbreviatedName,
                    awayTeam = match.awayTeam.abbreviatedName,
                    league = match.league,
                    time = match.match.time,
                    selected = selected,
                )
            }
        }
    }*/

     /** now carries its date so we never lose “which day” */
    fun toggleBetSelection(match: FullMatch, selected: BetOption, date: String) {
        _betSelections.update { current ->
           // look only at this match+date
          val existing = current.find { it.matchId == match.match.id && it.date == date }
            val withoutThis = current.filterNot { it.matchId == match.match.id && it.date == date }
             if (existing?.selected == selected) {
               // un-select
            withoutThis
                } else {
               withoutThis + BetSelection(
                    matchId   = match.match.id,
                  homeTeam  = match.homeTeam.abbreviatedName,
                 awayTeam  = match.awayTeam.abbreviatedName,
                    league    = match.league,
                   time      = match.match.time,
                  date      = date,
                  selected  = selected
               )
              }
            }
       }

    /*fun confirmBets(userEmail: String, selectedDate: LocalDate) {
        val confirmed = betSelections.value
        if (confirmed.isEmpty()) return

        val formattedDate = selectedDate.toString()

        repository.saveUserBets(
            userEmail = userEmail,
            date = formattedDate,
            bets = confirmed,
            onComplete = {
                // Mark match IDs as already bet
                val updated = alreadyBetMatchIds.value.toMutableSet()
                updated.addAll(confirmed.map { it.matchId })
                _alreadyBetMatchIds.value = updated

                // Clear UI state
                _betSelections.value = emptyList()

                _alreadyPlacedBets.value = _alreadyPlacedBets.value + confirmed

            },
            onError = {
                // Optionally handle error (e.g., show snackbar)
            }
        )
    }*/

    fun confirmBets(userEmail: String) {
     // nothing to do if no bets at all
       val all = betSelections.value
      if (all.isEmpty()) return
     // group by the date each BetSelection carries
     val byDate: Map<String, List<BetSelection>> = all.groupBy { it.date }

   // for each day, push its own batch
      byDate.forEach { (date, betsForThatDay) ->
          repository.saveUserBets(
             userEmail = userEmail,
             date      = date,
            bets      = betsForThatDay,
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

    fun loadUserBets(userEmail: String, selectedDate: LocalDate) {
        viewModelScope.launch {
            val bets = repository.getUserBetsForDate(userEmail, selectedDate.toString())
            _alreadyPlacedBets.value = bets
        }
    }

}