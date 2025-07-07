package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import kotlinx.coroutines.flow.Flow
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.profile.model.MatchPrediction
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class ProfileRepository @Inject constructor(
    private val localRepo: LocalProfileRepository,
    private val cloudRepo: CloudProfileRepository,
) {


    /**
     * Retrieves the list of match predictions for a specific date and user.
     * Currently always fetches data from the cloud.
     *
     * @param date The date for the predictions.
     * @param userId The user's ID.
     * @return A Flow emitting the list of [MatchPrediction].
     */
    fun getPredictions(date: String, userId: String): Flow<List<MatchPrediction>> {
        return cloudRepo.getMatchesForDate(date, userId)
    }

    /**
     * Updates the username both locally and on the cloud.
     * Ignores any exceptions occurring during the cloud update.
     *
     * @param email User's email.
     * @param username New username.
     */
    suspend fun updateUsername(email: String, username: String) {
        localRepo.updateUsername(email, username)
        try {
            cloudRepo.updateUsername(email, username)
        } catch (e: Exception) {
        }
    }

    /**
     * Loads the username from the cloud if available, otherwise from local storage.
     * If retrieved from the cloud, it also updates the local storage.
     *
     * @param email User's email.
     * @return Username or null if not found.
     */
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
            localRepo.getUserFromRoom(email)?.username
        }
    }


}
