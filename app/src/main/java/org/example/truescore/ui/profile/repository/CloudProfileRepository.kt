package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import org.example.truescore.data.model.BetOption
import org.example.truescore.ui.profile.model.MatchPrediction
import org.example.truescore.ui.profile.model.MatchPredictionInfo
import org.example.truescore.ui.profile.model.UserAuth

class CloudProfileRepository(private val firestore: FirebaseFirestore) {




    suspend fun getMatchesForDate(date: String, userId: String): List<MatchPrediction> {
        return try {
        val snapshot = firestore
            .collection("bets")
            .document(userId)
            .collection("dates")
            .document(date)
            .collection("selections")
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            try {
            val homeTeam = doc.getString("homeTeam") ?: return@mapNotNull null
            val awayTeam = doc.getString("awayTeam") ?: return@mapNotNull null
            val time = doc.getString("time") ?: ""
            val leagueId = doc.getString("leagueId") ?: ""
            val leagueName = doc.getString("leagueName") ?: ""
            val selectedStr = doc.getString("selected") ?: ""
            val selected = BetOption.valueOf(selectedStr)
            val matchId = doc.getString("matchId") ?: ""
            val result = doc.getString("result") ?: ""


            val matchPrediction = getMatchByDateAndMatchId(date, matchId);

            MatchPrediction(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                leagueId = leagueId,
                leagueName = leagueName,
                match = matchPrediction,
                selected = selected,
                time = time,
                result = result
            )
            }catch (e: Exception){
                null
            }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMatchByDateAndMatchId(date: String, matchId: String): MatchPredictionInfo {
        return try {
        val matchRef = firestore
            .collection("matchDays")
            .document(date)
            .collection("matches")

        val match = matchRef.whereEqualTo("id", matchId).get().await().documents[0]
        return MatchPredictionInfo(
            matchId = matchId,
            scoreHome = match["scoreHome"].toString(),
            scoreAway = match["scoreAway"].toString(),
            status = match["status"].toString(),
            result = match["result"].toString()
        )
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun updateUsername(email: String, username: String) {
        val data = hashMapOf(
            "email" to email,
            "username" to username
        )

        try {
            firestore
                .collection("usernames")
                .document(email)
                .set(data)
                .await()
        } catch (e: Exception) {
            println("Errore nel salvataggio su Firestore: ${e.message}")
        }
    }

    suspend fun getUserFromFirebase(email: String): UserAuth? {
        return try {
            val snapshot = firestore.collection("usernames").document(email).get().await()
            if (snapshot.exists()) {
                val username = snapshot.getString("username")
                if (username != null) UserAuth(email, username) else null
            } else {
                null
            }
        } catch (e: Exception) {
            println("Errore recupero Firestore: ${e.message}")
            null
        }
    }

}
