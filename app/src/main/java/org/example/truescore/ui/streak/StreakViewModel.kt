package org.example.truescore.ui.streak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.example.truescore.domain.state.MatchUiState
import javax.inject.Inject

@HiltViewModel
class StreakViewModel @Inject constructor(
    private val repository: StreakRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<MatchUiState<StreakData>>(MatchUiState.Loading)
    val uiState: StateFlow<MatchUiState<StreakData>> = _uiState

    fun startListeningToStreak(email: String) {
        viewModelScope.launch {
            repository.getStreaksFlow(email)
                .catch { e ->
                    _uiState.value = MatchUiState.Error(e.message ?: "Error loading streak information")
                }
                .collect { streakData ->
                    _uiState.value = MatchUiState.Success(streakData)
                }
        }
    }
}

