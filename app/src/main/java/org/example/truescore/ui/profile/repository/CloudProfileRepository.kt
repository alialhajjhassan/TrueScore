package org.example.truescore.ui.profile.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.Team
import org.example.truescore.ui.profile.model.MatchPrediction
import org.example.truescore.ui.profile.model.MatchPredictionInfo
import org.example.truescore.ui.profile.model.UserAuth
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class CloudProfileRepository @Inject constructor(private val firestore: FirebaseFirestore) {


    fun getMatchesForDate(date: String, userId: String): Flow<List<MatchPrediction>> = callbackFlow {
        val listenerRegistration: ListenerRegistration = firestore
            .collection("bets")
            .document(userId)
            .collection("dates")
            .document(date)
            .collection("selections")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                launch {
                    val matches = snapshot.documents.mapNotNull { doc ->
                        try {
                            val homeTeamAbbr = doc.getString("homeTeam") ?: return@mapNotNull null
                            val awayTeamAbbr = doc.getString("awayTeam") ?: return@mapNotNull null
                            val time = doc.getString("time") ?: ""
                            val leagueId = doc.getString("leagueId") ?: ""
                            val leagueName = doc.getString("leagueName") ?: ""
                            val selectedStr = doc.getString("selected") ?: ""
                            val selected = BetOption.valueOf(selectedStr)
                            val matchId = doc.getString("matchId") ?: ""

                            val homeTeam: Team? = getTeamByAbbreviation(homeTeamAbbr)
                            val awayTeam: Team? = getTeamByAbbreviation(awayTeamAbbr)


                            val matchPrediction = getMatchByDateAndMatchId(date, matchId);

                            MatchPrediction(
                                homeTeam = homeTeam?.teamName ?: homeTeamAbbr,
                                awayTeam = awayTeam?.teamName ?: homeTeamAbbr,
                                leagueId = leagueId,
                                leagueName = leagueName,
                                match = matchPrediction,
                                selected = selected,
                                time = time,
                                logoHome = homeTeam?.teamIcon ?: awayTeam?.teamIcon ?: "",
                                logoAway = awayTeam?.teamIcon ?: homeTeam?.teamIcon ?: ""
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(matches)
                }
            }
        awaitClose {
            listenerRegistration.remove()
        }
    }



    suspend fun getMatchByDateAndMatchId(date: String, matchId: String): MatchPredictionInfo {
        return try {
        val matchRef = firestore
            .collection("matchDays")
            .document(date)
            .collection("matches")

            val documents = matchRef.whereEqualTo("id", matchId).get().await().documents
            if (documents.isEmpty()) {
                throw NoSuchElementException("Match with ID $matchId not found for date $date")
            }
        val match = documents[0]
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

    internal  suspend fun getTeamByAbbreviation(abbreviatedName: String): Team? {
        return try {
            val result = firestore.collection("teams")
                .whereEqualTo("abbreviatedName", abbreviatedName)
                .limit(1)
                .get()
                .await()

            result.documents.firstOrNull()?.toObject(Team::class.java)
        } catch (e: Exception) {
            null
        }
    }


}
