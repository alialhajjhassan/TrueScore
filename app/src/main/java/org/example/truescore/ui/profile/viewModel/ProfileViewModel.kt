package org.example.truescore.ui.profile.viewModel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.truescore.R
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.profile.database.AppDatabase
import org.example.truescore.ui.profile.model.LeagueGroupPrediction
import org.example.truescore.ui.profile.repository.CloudProfileRepository
import org.example.truescore.ui.profile.repository.LocalProfileRepository
import org.example.truescore.ui.profile.repository.ProfileRepository

class ProfileViewModel(
    application: Application,
    private val repository: ProfileRepository, private val email: String, private val fallbackName: String
) : AndroidViewModel(application) {

    private val _currentUsername = MutableStateFlow("")
    val currentUsername: StateFlow<String> = _currentUsername

    private val _groupedPredictions =
        MutableStateFlow<MatchUiState<List<LeagueGroupPrediction>>>(MatchUiState.Loading)
    val groupedPredictions: StateFlow<MatchUiState<List<LeagueGroupPrediction>>> =
        _groupedPredictions.asStateFlow()

    init {

        loadUsername()
    }



    fun loadGroupedPredictions(date: String, userId: String) {


        viewModelScope.launch {
            _groupedPredictions.value = MatchUiState.Loading

            try {
                val predictions = repository.getPredictions(date, userId)

                val grouped = predictions.groupBy { it.leagueId }.map { (leagueId, matches) ->
                    LeagueGroupPrediction(
                        leagueId = leagueId,
                        leagueName = matches.first().leagueName,
                        predictions = matches
                    )
                }

                _groupedPredictions.value = MatchUiState.Success(grouped)
            } catch (e: Exception) {
                _groupedPredictions.value = MatchUiState.Error(
                    e.message ?: ("Failed to load Predictions")
                )
            }
        }
    }


    fun updateUsername( username: String) {
        viewModelScope.launch {
            repository.updateUsername(email, username)
            _currentUsername.value = username

        }
    }

    fun loadUsername() {
        viewModelScope.launch {
            val username = repository.loadUsername(email)
            val nameToShow = if (username.isNullOrBlank() || username == "null") {
                fallbackName
            } else {
                username
            }
            _currentUsername.value = getApplication<Application>().getString(
                R.string.greeting, nameToShow)

        }
    }

    fun getUser(onResult: (UserEntity?) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUser(email)
            onResult(user)
        }
    }




}
