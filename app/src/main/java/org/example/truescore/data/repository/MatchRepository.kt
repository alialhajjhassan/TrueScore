package org.example.truescore.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.Country
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.League
import org.example.truescore.data.model.Match
import org.example.truescore.data.model.Team
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepository @Inject constructor (private val db: FirebaseFirestore) {

    fun getCountries(): Flow<List<Country>> = callbackFlow {
        val listener = db.collection("countries").addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            val countries = snapshot?.toObjects(Country::class.java) ?: emptyList()
            trySend(countries).isSuccess
        }
        awaitClose { listener.remove() }
    }

    fun getLeaguesByCountry(countryId: String): Flow<List<League>> = callbackFlow {
        val query = db.collection("leagues").whereEqualTo("countryId", countryId)
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val leagues = snapshot?.toObjects(League::class.java) ?: emptyList()
            trySend(leagues).isSuccess
        }
        awaitClose { listener.remove() }
    }

    fun getMatchesByLeagueAndDate(countryId: String, leagueId: String, date: String): Flow<List<FullMatch>> = callbackFlow {
        val matchRef = db.collection("matchDays")
            .document(date)
            .collection("matches")
            .whereEqualTo("countryId", countryId)
            .whereEqualTo("leagueId", leagueId)

        val listener = matchRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                CoroutineScope(Dispatchers.IO).launch {
                    val matches = snapshot.documents.mapNotNull { doc ->
                        val match = doc.toObject(Match::class.java) ?: return@mapNotNull null

                        val homeTeam = db.collection("teams").whereEqualTo("id", match.homeTeamId).get().await().first().toObject(Team::class.java)
                        val awayTeam = db.collection("teams").whereEqualTo("id", match.awayTeamId).get().await().first().toObject(Team::class.java)
                        val league = db.collection("leagues").whereEqualTo("id", match.leagueId).get().await().first().toObject(League::class.java)
                        val country = db.collection("countries").whereEqualTo("id", match.countryId).get().await().first().toObject(Country::class.java)

                        FullMatch(match, homeTeam, awayTeam, league, country)
                    }
                    trySend(matches).isSuccess
                }
            }
        }
        awaitClose { listener.remove() }
    }

    suspend fun getFullMatchesByTeamAndDate(teamId: String, date: String): List<FullMatch> {
        val matchRef = db.collection("matchDays")
            .document(date)
            .collection("matches")

        // Get matches where the team is either home or away
        val homeMatches = matchRef.whereEqualTo("homeTeamId", teamId).get().await()
        val awayMatches = matchRef.whereEqualTo("awayTeamId", teamId).get().await()

        val allMatches = (homeMatches.documents + awayMatches.documents)
            .mapNotNull { it.toObject(Match::class.java) }

        if (allMatches.isEmpty()) return emptyList()

        val teamIds = allMatches.flatMap { listOf(it.homeTeamId, it.awayTeamId) }.distinct()
        val leagueIds = allMatches.map { it.leagueId }.distinct()
        val countryIds = allMatches.map { it.countryId }.distinct()

        // Firestore whereIn limit is 10 — guard with take()
        val teamsMap = db.collection("teams")
            .whereIn("id", teamIds.take(10))
            .get().await()
            .documents.mapNotNull { doc ->
                val team = doc.toObject(Team::class.java)
                team?.id?.let { it to team }
            }.toMap()


        val leaguesMap = db.collection("leagues")
            .whereIn("id", leagueIds.take(10))
            .get().await()
            .documents.mapNotNull { doc ->
                val league = doc.toObject(League::class.java)
                league?.id?.let { it to league }
            }.toMap()

        val countriesMap = db.collection("countries")
            .whereIn("id", countryIds.take(10))
            .get().await()
            .documents.mapNotNull { doc ->
                val country = doc.toObject(Country::class.java)
                country?.id?.let { it to country }
            }.toMap()

        return allMatches.mapNotNull { match ->
            val home = teamsMap[match.homeTeamId]
            val away = teamsMap[match.awayTeamId]
            val league = leaguesMap[match.leagueId]
            val country = countriesMap[match.countryId]

            if (home != null && away != null && league != null && country != null) {
                FullMatch(match, home, away, league, country)
            } else null
        }
    }



    fun saveUserBets(
        userEmail: String,
        date: String,
        bets: List<BetSelection>,
        onComplete: () -> Unit = {},
        onError: (Exception) -> Unit = {}
    ) {
        val userBetsRef = db.collection("bets")
            .document(userEmail)
            .collection("dates")
            .document(date)
            .collection("selections")

        val batch = db.batch()

        for (bet in bets) {
            val docRef = userBetsRef.document(bet.matchId)
            val data = mapOf(
                "matchId" to bet.matchId,
                "homeTeam" to bet.homeTeam,
                "awayTeam" to bet.awayTeam,
                "leagueId" to bet.league.id,
                "leagueName" to bet.league.name,
                "time" to bet.time,
                "selected" to bet.selected.name,
                "timestamp" to System.currentTimeMillis()
            )
            batch.set(docRef, data)
        }

        batch.commit()
            .addOnSuccessListener { onComplete() }
            .addOnFailureListener { e -> onError(e) }
    }

    suspend fun getUserBetsForDate(userEmail: String, date: String): List<BetSelection> {
        val snapshot = db.collection("bets")
            .document(userEmail)
            .collection("dates")
            .document(date)
            .collection("selections")
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null

            val leagueId = data["leagueId"] as? String ?: return@mapNotNull null
            val leagueData = db.collection("leagues").whereEqualTo("id", leagueId).get().await().first().toObject(League::class.java)

            val league = League(
                id = leagueData.id,
                name = leagueData.name,
                logo = leagueData.logo,
                countryId = leagueData.countryId
            )

            BetSelection(
                matchId = data["matchId"] as? String ?: "",
                homeTeam = data["homeTeam"] as? String ?: "",
                awayTeam = data["awayTeam"] as? String ?: "",
                league = league,
                time = data["time"] as? String ?: "",
                date = data["date"] as? String ?: "",
                selected = BetOption.valueOf(data["selected"] as? String ?: ""),
                result = (data["result"] as? String)?.let { BetOption.valueOf(it) }
            )
        }
    }

}

