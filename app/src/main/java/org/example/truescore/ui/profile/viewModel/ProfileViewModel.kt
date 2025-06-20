package org.example.truescore.ui.profile.viewModel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.example.truescore.R
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.profile.database.AppDatabase
import org.example.truescore.ui.profile.model.LeagueGroupPrediction
import org.example.truescore.ui.profile.model.MatchPrediction
import org.example.truescore.ui.profile.repository.CloudProfileRepository
import org.example.truescore.ui.profile.repository.LocalProfileRepository
import org.example.truescore.ui.profile.repository.ProfileRepository

class ProfileViewModel(application: Application, userId: String) : AndroidViewModel(application) {
    private val db = FirebaseFirestore.getInstance()
    private val localDao = AppDatabase.getDatabase(application).profileImageDao()
    private val repository = ProfileRepository(
        LocalProfileRepository(localDao),
        CloudProfileRepository(db),
        userId
    )

    private val _profileImage = MutableStateFlow<Bitmap?>(null)
    val profileImage: StateFlow<Bitmap?> = _profileImage

    private val _groupedPredictions = MutableStateFlow<List<LeagueGroupPrediction>>(emptyList())
    val groupedPredictions: StateFlow<List<LeagueGroupPrediction>> = _groupedPredictions

    init {
        viewModelScope.launch {
            _profileImage.value = repository.getProfileImage()
        }
    }

    fun setProfileImage(bitmap: Bitmap) {
        viewModelScope.launch {
            repository.saveProfileImage(bitmap)
            _profileImage.value = bitmap
        }
    }

    fun printMatchesForDate(date: String) {
//        viewModelScope.launch {
//            val matches = repository.getMatches(date)
//            matches.forEach {
//                println("📅 Match: ${it.homeTeamId} vs ${it.awayTeamId} ")
//            }
//        }
    }


    fun loadGroupedPredictions(date: String, userId: String) {
        viewModelScope.launch {
            val predictions = repository.getPredictions(date, userId)

            val grouped = predictions.groupBy { it.leagueId }.map { (leagueId, matches) ->
                LeagueGroupPrediction(
                    leagueId = leagueId,
                    leagueName = matches.first().leagueName,
                    predictions = matches
                )
            }

            _groupedPredictions.value = grouped
        }
    }

    fun updateUsername(email: String, username: String) {
        viewModelScope.launch {
            repository.updateUsername(email, username)
        }
    }

    fun getUser(email: String, onResult: (UserEntity?) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUser(email)
            onResult(user)
        }
    }


}
