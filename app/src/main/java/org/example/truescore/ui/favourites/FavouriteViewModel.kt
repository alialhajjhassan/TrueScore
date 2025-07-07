package org.example.truescore.ui.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.Team
import org.example.truescore.data.repository.MatchRepository
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.appmodule.USER_EMAIL
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Named

/**
 * ViewModel per la schermata dei team preferiti.
 *
 * Responsabile della gestione dello stato di:
 * - Ricerca team
 * - Aggiunta/rimozione dei preferiti
 * - Recupero delle partite complete di un team
 * - Recupero delle scommesse già effettuate
 *
 * @param repo Repository per operazioni legate ai preferiti
 * @param matchRepository Repository per operazioni legate alle partite e scommesse
 * @param userEmail Email dell'utente corrente, iniettata tramite Hilt
 */
@HiltViewModel
class FavouriteViewModel @Inject constructor (private val repo: FavouriteRepository,
                                              private val matchRepository: MatchRepository,
                                              @Named(USER_EMAIL) private val userEmail: String) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Team>> = repo.searchTeamsStream(_searchQuery)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(300), emptyList())

    private val _favourites = MutableStateFlow<MatchUiState<List<Team>>>(MatchUiState.Loading)
    val favourites: StateFlow<MatchUiState<List<Team>>> = _favourites.asStateFlow()

    private val _alreadyPlacedBets = MutableStateFlow<List<BetSelection>>(emptyList())
    val alreadyPlacedBets: StateFlow<List<BetSelection>> = _alreadyPlacedBets

    private val _fullMatches = MutableStateFlow<MatchUiState<List<FullMatch>>>(MatchUiState.Loading)
    val fullMatches: StateFlow<MatchUiState<List<FullMatch>>> = _fullMatches.asStateFlow()


    init {
        refreshFavourites() // <-- fetch favourites immediately
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavourite(teamId: String) {
        viewModelScope.launch {
            repo.toggleFavourite(userEmail, teamId)
            refreshFavourites()
        }
    }

    fun refreshFavourites() {
        viewModelScope.launch {
            _favourites.value = MatchUiState.Loading
            try {
                repo.getFavouriteTeamsFlow(userEmail).collectLatest { result ->
                    _favourites.value = MatchUiState.Success(result)
                }
            } catch (e: Exception) {
                _favourites.value = MatchUiState.Error(e.message ?: "Failed to load favourites")
            }
        }
    }

    fun loadUserBets(selectedDate: LocalDate) {
        viewModelScope.launch {
            val bets = matchRepository.getUserBetsForDate(userEmail, selectedDate.toString())
            _alreadyPlacedBets.value = bets
        }
    }

    fun getFullMatchesByTeamAndDateFlow(teamId: String, date: String) {
        viewModelScope.launch {
            _fullMatches.value  = MatchUiState.Loading
            try {
                val result = matchRepository.getFullMatchesByTeamAndDate(teamId, date.toString())

                _fullMatches.value = MatchUiState.Success(result)

            } catch (e: Exception) {
                _fullMatches.value = MatchUiState.Error(
                    e.message ?: ("Failed to load matches for a favourite team with id $teamId")
                )
            }
        }
    }

}