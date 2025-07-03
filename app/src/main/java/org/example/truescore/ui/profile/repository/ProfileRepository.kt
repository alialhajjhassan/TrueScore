package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import kotlinx.coroutines.flow.Flow
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.profile.model.MatchPrediction
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val localRepo: LocalProfileRepository,
    private val cloudRepo: CloudProfileRepository,
) {




    suspend fun getPredictions(date: String,userId: String):Flow<List<MatchPrediction>> {
        return cloudRepo.getMatchesForDate(date,userId)
    }

    suspend fun updateUsername(email: String, username: String) {
        localRepo.updateUsername(email, username)
        try {
            cloudRepo.updateUsername(email, username)
        } catch (e: Exception) {
        }
    }

    suspend fun getUser(email: String): UserEntity? {
        return localRepo.getUser(email)
        // check cloud repo e poi local repo
    }

    suspend fun loadUsername(email: String): String? {
        return try {
            val user = cloudRepo.getUserFromFirebase(email)
            if (user != null) {
                localRepo.updateUsername(user.email, user.username)
                user.username
            } else {
                localRepo.getUserFromRoom(email)?.username
            }
        } catch (e: Exception) {
            // fallback locale
            localRepo.getUserFromRoom(email)?.username
        }
    }






}
