package org.example.truescore.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.truescore.data.model.UserStats
import org.example.truescore.domain.state.MatchUiState
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(private val repository: LeaderboardRepository) :
    ViewModel() {


    /**
     * Backing property for the leaderboard state, initially set to [MatchUiState.Loading].
     */
    private val _rankings = MutableStateFlow<MatchUiState<List<UserStats>>>(MatchUiState.Loading)

    /**
     * Public immutable [StateFlow] exposing the leaderboard state to the UI.
     */
    val rankings: StateFlow<MatchUiState<List<UserStats>>> = _rankings.asStateFlow()


    /**
     * Loads the leaderboard data from the repository.
     *
     * This function sets the state to loading, then attempts to retrieve the
     * top users. On success, it emits [MatchUiState.Success]; on failure,
     * it emits [MatchUiState.Error] with a fallback message.
     */
    fun loadLeaderboard() {
        viewModelScope.launch {
            _rankings.value = MatchUiState.Loading
            try {
                val topUsers = repository.getTopUsers()

                _rankings.value = MatchUiState.Success(topUsers)
            } catch (e: Exception) {
                _rankings.value = MatchUiState.Error(
                    e.message ?: ("Failed to load Bet Rankings")
                )
            }
        }
    }
}