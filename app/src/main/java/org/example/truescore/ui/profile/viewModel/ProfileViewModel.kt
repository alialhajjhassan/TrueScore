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


/**
 * ViewModel responsible for managing user profile data such as username.
 *
 * @param application The application context.
 * @param repository Repository to access profile data.
 * @param userEmail The email of the current user.
 * @param userDisplayName The display name of the current user.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    application: Application,
    private val repository: ProfileRepository,
    @Named(USER_EMAIL) private val userEmail: String,
    @Named(USER_DISPLAY_NAME) private val userDisplayName: String
) : AndroidViewModel(application) {

    /**
     * StateFlow holding the current username greeting string.
     */
    private val _currentUsername = MutableStateFlow("")
    val currentUsername: StateFlow<String> = _currentUsername

    init {
        loadUsername()
    }


    /**
     * Updates the username in the repository and updates the UI state with a greeting.
     *
     * @param username The new username to update.
     */
    fun updateUsername(username: String) {
        viewModelScope.launch {
            repository.updateUsername(userEmail, username)
            _currentUsername.value = getApplication<Application>().getString(
                R.string.greeting, username)

        }
    }

    /**
     * Loads the username from the repository.
     * If no username is found, falls back to the provided user display name.
     * Updates the UI state with a greeting string.
     */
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
