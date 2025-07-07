package org.example.truescore.ui.login.loginviewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.example.truescore.ui.login.loginrepository.LoginRepository
import org.example.truescore.ui.profile.database.AppDatabase

/**
 * ViewModel responsible for handling user login operations and managing user data persistence.
 *
 * This ViewModel interacts with [LoginRepository] to save user information locally upon
 * successful login.
 *
 * @param application The [Application] context used to obtain the database instance.
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao = AppDatabase.getDatabase(application).profileImageDao()
    private val repository = LoginRepository(userDao)

    /**
     * Called when a user successfully logs in.
     *
     * This function launches a coroutine to save the user's email and optional username
     * into the local database via the [LoginRepository].
     *
     * @param email The user's email address.
     * @param username An optional username for the user.
     */
    fun onLoginSuccess(email: String, username: String?) {
        viewModelScope.launch {
            repository.saveUser(email, username)
        }
    }
}