package org.example.truescore.ui.profile.viewModel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.example.truescore.ui.profile.database.AppDatabase
import org.example.truescore.ui.profile.repository.ProfileRepository

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ProfileRepository
    private val profIm = MutableStateFlow<Bitmap?>(null)
    val profileImage: StateFlow<Bitmap?> = profIm

    init {
        val dao = AppDatabase.getDatabase(application).profileImageDao()
        repository = ProfileRepository(dao)
        viewModelScope.launch {
            profIm.value = repository.getProfileImage()
        }
    }

    fun setProfileImage(bitmap: Bitmap) {
        viewModelScope.launch {
            repository.saveProfileImage(bitmap)
            profIm.value = bitmap
        }
    }
}
