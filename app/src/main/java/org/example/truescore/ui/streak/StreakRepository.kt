package org.example.truescore.ui.streak

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject


class StreakRepository @Inject constructor(
    private val firestore: FirebaseFirestore
){
    fun getStreaksFlow(userEmail: String): Flow<StreakData> = callbackFlow {
        val docRef = firestore
            .collection("streaks")
            .document(userEmail)

        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            val winningStreak = snapshot?.getLong("winningStreak")?.toInt() ?: 0
            val bestWinningStreak = snapshot?.getLong("bestWinningStreak")?.toInt() ?: 0

            val bestMap = snapshot?.get("best") as? Map<*, *>

            val bestDate = bestMap?.get("date") as? String ?: ""
            val totalMatchesBet = (bestMap?.get("totalMatchesBet") as? Long)?.toInt() ?: 0
            val winningBets = (bestMap?.get("winningBets") as? Long)?.toInt() ?: 0

            trySend(
                StreakData(
                    winningStreak,
                    bestWinningStreak,
                    bestDate,
                    totalMatchesBet,
                    winningBets
                )
            ).isSuccess
        }

        awaitClose { listener.remove() }
    }
}
