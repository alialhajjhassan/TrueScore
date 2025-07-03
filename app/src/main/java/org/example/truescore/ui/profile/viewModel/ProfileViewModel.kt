package org.example.truescore.ui.profile.viewModel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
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
import javax.inject.Inject


@HiltViewModel
class ProfileViewModel @Inject constructor(
    application: Application,
    private val repository: ProfileRepository,
) : AndroidViewModel(application) {

    private val _currentUsername = MutableStateFlow("")
    val currentUsername: StateFlow<String> = _currentUsername


    private val currentUserEmail: String
    private val currentUserDisplayName: String


    init {

        val account = FirebaseAuth.getInstance().currentUser
        currentUserEmail = account?.email ?: ""
        currentUserDisplayName = account?.displayName ?: ""

        loadUsername()
    }



    fun updateUsername(username: String) {
        viewModelScope.launch {
            repository.updateUsername(currentUserEmail, username)
            _currentUsername.value = username
            _currentUsername.value = getApplication<Application>().getString(
                R.string.greeting, username)

        }
    }

    fun loadUsername() {
        viewModelScope.launch {
            val username = repository.loadUsername(currentUserEmail)
            val nameToShow = if (username.isNullOrBlank() || username == "null") {
                currentUserDisplayName
            } else {
                username
            }
            _currentUsername.value = getApplication<Application>().getString(
                R.string.greeting, nameToShow
            )

        }
    }

    fun getUser(onResult: (UserEntity?) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUser(currentUserEmail)
            onResult(user)
        }
    }


}
