package org.example.truescore.ui.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.firestore.FirebaseFirestore
import org.example.truescore.data.repository.FavouriteRepository
import org.example.truescore.data.repository.MatchRepository

class FavouriteViewModelFactory(private val userEmail: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = FirebaseFirestore.getInstance()
        val repo = FavouriteRepository(db)
        val matchRepo = MatchRepository(db)
        return FavouriteViewModel(repo, matchRepo, userEmail) as T
    }
}