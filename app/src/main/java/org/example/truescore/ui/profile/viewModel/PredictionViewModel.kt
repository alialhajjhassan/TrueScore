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
import org.example.truescore.ui.appmodule.USER_EMAIL
import org.example.truescore.ui.profile.model.LeagueGroupPrediction
import org.example.truescore.ui.profile.repository.ProfileRepository
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class PredictionViewModel @Inject constructor(
    private val repository: ProfileRepository,
    @Named(USER_EMAIL) private val currentUserEmail: String
) : ViewModel() {

    /**
     * State of the predictions grouped by league, exposed as a [StateFlow].
     * It can be [MatchUiState.Loading], [MatchUiState.Success] with data, or [MatchUiState.Error] in case of an error.
     */
    private val _groupedPredictions =
        MutableStateFlow<MatchUiState<List<LeagueGroupPrediction>>>(MatchUiState.Loading)
    val groupedPredictions: StateFlow<MatchUiState<List<LeagueGroupPrediction>>> =
        _groupedPredictions.asStateFlow()

    init {
        // Se l’email dell’utente corrente è vuota, imposta lo stato di errore
        if (currentUserEmail.isBlank()) {
            _groupedPredictions.value = MatchUiState.Error("Utente non loggato.")
        }
    }

    /**
     * Loads match predictions grouped by league for the specified date.
     *
     * Emits a loading state, then observes the predictions flow from the repository.
     * On success, groups the data by league and updates the state with [MatchUiState.Success].
     * On error, emits [MatchUiState.Error] with the error message.
     *
     * @param date The date for which to load predictions, in the format expected by the repository.
     */
    fun loadGroupedPredictions(date: String) {
        viewModelScope.launch {
            _groupedPredictions.value = MatchUiState.Loading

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