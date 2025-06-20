package org.example.truescore.ui.leaderboard

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.example.truescore.data.model.UserStats

class LeaderboardRepository(private val db: FirebaseFirestore) {

    suspend fun getTopUsers(): List<UserStats> {
        val statsDoc = db.collection("statistics").document("global").get().await()

        val usersList = statsDoc.get("users") as? List<Map<String, Any>> ?: emptyList()

        return usersList.mapNotNull { entry ->
            try {
                val email = entry["userEmail"] as? String ?: return@mapNotNull null
                val wins = (entry["winningBets"] as? Long)?.toInt() ?: (entry["winningBets"] as? Int) ?: return@mapNotNull null
                val totalMatchesBet = (entry["totalMatchesBet"] as? Long)?.toInt() ?: (entry["totalMatchesBet"] as? Int) ?: return@mapNotNull null
                UserStats(userEmail = email, winningBets = wins, totalMatchesBet = totalMatchesBet)
            } catch (e: Exception) {
                null
            }
        }.sortedByDescending { it.winningBets }
            .take(10)
    }

}

