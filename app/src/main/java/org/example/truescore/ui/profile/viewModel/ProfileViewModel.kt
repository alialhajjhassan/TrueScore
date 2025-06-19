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
import org.example.truescore.ui.profile.database.AppDatabase
import org.example.truescore.ui.profile.model.LeagueGroup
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


    fun loadMatchesGroupedByLeague(date: String,userId: String, onReady: (List<LeagueGroup>) -> Unit) {
        viewModelScope.launch {
            val matches = repository.getMatches(date,userId)

            val leagueNames = mapOf(
                "serie_a" to "Serie A",
                "premier_league" to "Premier League"
            )

            val leagueLogos = mapOf(
                "serie_a" to R.drawable.seriec,
                "premier_league" to R.drawable.premierleague
            )

            val grouped = matches.groupBy { it.leagueId }.map { (leagueId, leagueMatches) ->
                val leagueName = leagueNames[leagueId] ?: "Lega sconosciuta"
                val logo = leagueLogos[leagueId] ?: R.drawable.ic_launcher_foreground
                LeagueGroup(leagueId, leagueMatches.first().countryId, leagueName, logo, leagueMatches)
            }

            onReady(grouped)
        }
    }


}
