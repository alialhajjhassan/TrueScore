package org.example.truescore.ui.profile

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.firestore.FirebaseFirestore
import org.example.truescore.ui.profile.database.AppDatabase
import org.example.truescore.ui.profile.repository.CloudProfileRepository
import org.example.truescore.ui.profile.repository.LocalProfileRepository
import org.example.truescore.ui.profile.repository.ProfileRepository
import org.example.truescore.ui.profile.viewModel.ProfileViewModel

class ProfileViewModelFactory(
    private val application: Application,
    private val userId: String,
    private val email: String,
    private val displayName: String
) : ViewModelProvider.AndroidViewModelFactory(application) {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = FirebaseFirestore.getInstance()
        val localDao = AppDatabase.getDatabase(application).profileImageDao()
        val repository = ProfileRepository(
            LocalProfileRepository(localDao),
            CloudProfileRepository(db),
            userId
        )
        return ProfileViewModel(application, repository,email,displayName) as T
    }
}