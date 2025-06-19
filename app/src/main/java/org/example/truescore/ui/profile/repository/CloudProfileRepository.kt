package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import org.example.truescore.ui.profile.model.Match

class CloudProfileRepository(private val firestore: FirebaseFirestore) {

    suspend fun getProfileImage(userId: String): Bitmap? {
        val doc = firestore.collection("users").document(userId).get().await()
        val base64Image = doc.getString("profileImage") ?: return null
        val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
    }

    suspend fun saveProfileImage(userId: String, bitmap: Bitmap) {
        val data = hashMapOf("simpleField" to "sdsds")
        firestore.collection("users")
            .document(userId)
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun getMatchesForDate(date: String,userId: String): List<Match> {
        val snapshot = firestore
            .collection("bets")
            .document(userId)
            .collection("dates")
            .document(date)
            .collection("selections")
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val homeTeamId = doc.getString("homeTeam") ?: return@mapNotNull null
            val awayTeamId = doc.getString("awayTeam") ?: return@mapNotNull null
            val time = doc.getString("time") ?: ""
            val leagueId = doc.getString("leagueId") ?: ""
            val status = doc.getString("status") ?: ""
            val countryId = doc.getString("countryId") ?: ""
            Match(
                homeTeamId = homeTeamId,
                awayTeamId = awayTeamId,
                time = time,
                status = status,
                leagueId = leagueId,
                countryId = countryId)
        }
    }

}
