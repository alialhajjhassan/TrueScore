package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.profile.model.MatchPrediction

class ProfileRepository(
    private val localRepo: LocalProfileRepository,
    private val cloudRepo: CloudProfileRepository,
    private val userId: String
) {

    suspend fun getProfileImage(): Bitmap? {
        // Provo prima locale
        val localImage = localRepo.getProfileImage()
        if (localImage != null) return localImage

        // Se non c’è locale, scarico da cloud e salvo localmente
        val cloudImage = cloudRepo.getProfileImage(userId)
        cloudImage?.let {
            localRepo.saveProfileImage(it)
        }
        return cloudImage
    }

    suspend fun saveProfileImage(bitmap: Bitmap) {
        // Salvo locale e cloud in parallelo
        localRepo.saveProfileImage(bitmap)
        cloudRepo.saveProfileImage(userId, bitmap)
    }

    suspend fun getPredictions(date: String,userId: String): List<MatchPrediction> {
        return cloudRepo.getMatchesForDate(date,userId)
    }

    suspend fun updateUsername(email: String, username: String) {
        localRepo.updateUsername(email, username)
        cloudRepo.updateUsername(email, username)
    }

    suspend fun getUser(email: String): UserEntity? {
        return localRepo.getUser(email)
        // check cloud repo e poi local repo
    }

}
