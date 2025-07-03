// PredictionViewModel.kt
package org.example.truescore.ui.prediction // Assicurati che il package sia corretto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.profile.model.LeagueGroupPrediction
import org.example.truescore.ui.profile.repository.ProfileRepository
import javax.inject.Inject

@HiltViewModel
class PredictionViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _groupedPredictions =
        MutableStateFlow<MatchUiState<List<LeagueGroupPrediction>>>(MatchUiState.Loading)
    val groupedPredictions: StateFlow<MatchUiState<List<LeagueGroupPrediction>>> =
        _groupedPredictions.asStateFlow()

    private val currentUserEmail: String
    init {
        val account = FirebaseAuth.getInstance().currentUser
        currentUserEmail = account?.email ?: ""
        if (currentUserEmail.isBlank()) {
            _groupedPredictions.value = MatchUiState.Error("Utente non loggato.")
        }
    }

    fun loadGroupedPredictions(date: String) {
        viewModelScope.launch {
            _groupedPredictions.value = MatchUiState.Loading
            if (currentUserEmail.isBlank()) {
                _groupedPredictions.value = MatchUiState.Error("Email dell'utente non disponibile.")
                return@launch
            }

            repository.getPredictions(date, currentUserEmail)
                .catch { e ->
                    _groupedPredictions.value = MatchUiState.Error(e.message ?: "Errore sconosciuto nel caricamento delle previsioni")
                }
                .collect { predictions ->
                    val grouped =
                        predictions.groupBy { it.leagueId }.map { (leagueId, matches) ->
                            LeagueGroupPrediction(
                                leagueId = leagueId,
                                leagueName = matches.first().leagueName,
                                predictions = matches
                            )
                        }
                    _groupedPredictions.value = MatchUiState.Success(grouped)
                }
        }
    }
}