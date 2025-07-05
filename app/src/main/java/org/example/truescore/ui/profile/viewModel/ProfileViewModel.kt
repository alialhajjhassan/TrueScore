package org.example.truescore.ui.profile.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.example.truescore.R
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.appmodule.USER_DISPLAY_NAME
import org.example.truescore.ui.appmodule.USER_EMAIL
import org.example.truescore.ui.profile.repository.ProfileRepository
import javax.inject.Inject
import javax.inject.Named


@HiltViewModel
class ProfileViewModel @Inject constructor(
    application: Application,
    private val repository: ProfileRepository,
    @Named(USER_EMAIL) private val userEmail: String,
    @Named(USER_DISPLAY_NAME) private val userDisplayName: String
) : AndroidViewModel(application) {

    private val _currentUsername = MutableStateFlow("")
    val currentUsername: StateFlow<String> = _currentUsername

    init {
        loadUsername()
    }



    fun updateUsername(username: String) {
        viewModelScope.launch {
            repository.updateUsername(userEmail, username)
            _currentUsername.value = getApplication<Application>().getString(
                R.string.greeting, username)

        }
    }

    fun loadUsername() {
        viewModelScope.launch {
            val username = repository.loadUsername(userEmail)
            val nameToShow = if (username.isNullOrBlank() || username == "null") {
                userDisplayName
            } else {
                username
            }
            _currentUsername.value = getApplication<Application>().getString(
                R.string.greeting, nameToShow
            )

        }
    }

}
