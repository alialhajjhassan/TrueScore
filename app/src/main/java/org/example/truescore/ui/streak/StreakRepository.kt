package org.example.truescore.ui.streak

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

/**
 * Repository responsible for retrieving streak data from Firestore.
 *
 * @property firestore The Firestore instance used to access the database.
 */
class StreakRepository @Inject constructor(
    private val firestore: FirebaseFirestore
){

    /**
     * Returns a [Flow] that emits [StreakData] updates for the specified user email.
     *
     * This uses Firestore's real-time snapshot listener to observe changes on the
     * user's streak document inside the "streaks" collection.
     *
     * @param userEmail The email identifier of the user whose streak data is retrieved.
     * @return A cold [Flow] emitting [StreakData] updates reflecting the user's streak information.
     *         The flow completes with an error if the Firestore listener encounters an error.
     */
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
