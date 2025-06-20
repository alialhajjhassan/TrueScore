package org.example.truescore.ui.login.loginviewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.example.truescore.ui.login.loginrepository.LoginRepository
import org.example.truescore.ui.profile.database.AppDatabase

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao = AppDatabase.getDatabase(application).profileImageDao()
    private val repository = LoginRepository(userDao)

    fun onLoginSuccess(email: String, username: String?) {
        viewModelScope.launch {
            repository.saveUser(email, username)
        }
    }
}