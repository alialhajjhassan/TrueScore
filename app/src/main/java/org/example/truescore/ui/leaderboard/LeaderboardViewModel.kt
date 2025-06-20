package org.example.truescore.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.truescore.data.model.UserStats
import org.example.truescore.domain.state.MatchUiState

class LeaderboardViewModel (private val repository: LeaderboardRepository) : ViewModel() {

    private val _rankings = MutableStateFlow< MatchUiState<List<UserStats>>>(MatchUiState.Loading)
    val rankings: StateFlow<MatchUiState<List<UserStats>>> = _rankings.asStateFlow()

    fun loadLeaderboard() {
        viewModelScope.launch {
            _rankings.value = MatchUiState.Loading
            try {
                val topUsers = repository.getTopUsers()

                _rankings.value = MatchUiState.Success(topUsers)
            } catch (e: Exception) {
                _rankings.value = MatchUiState.Error(
                    e.message ?: ("Failed to load Bet Rankings")
                )}
        }
    }
}