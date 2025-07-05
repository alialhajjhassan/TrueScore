package org.example.truescore.ui.streak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.appmodule.USER_EMAIL
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class StreakViewModel @Inject constructor(
    private val repository: StreakRepository, @Named(USER_EMAIL) private val userEmail: String
) : ViewModel() {
    private val _uiState = MutableStateFlow<MatchUiState<StreakData>>(MatchUiState.Loading)
    val uiState: StateFlow<MatchUiState<StreakData>> = _uiState

    init {
        if (userEmail.isNotBlank()) {
            startListeningToStreak()
        } else {
            _uiState.value = MatchUiState.Error("Utente non loggato.")
        }
    }
    fun startListeningToStreak() {
        viewModelScope.launch {
            repository.getStreaksFlow(userEmail)
                .catch { e ->
                    _uiState.value =
                        MatchUiState.Error(e.message ?: "Error loading streak information")
                }
                .collect { streakData ->
                    _uiState.value = MatchUiState.Success(streakData)
                }
        }
    }
}

