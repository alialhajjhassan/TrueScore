package org.example.truescore.ui.favourites

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import org.example.truescore.data.model.Team
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavouriteRepository @Inject constructor (private val db: FirebaseFirestore) {


    /**
     * Ritorna uno stream reattivo dei team filtrati in base alla query dell'utente.
     *
     * Applica debounce, filtro per stringhe non vuote e evita duplicati consecutivi.
     * Esegue la ricerca su Firestore usando `startAt` e `endAt` per ottenere i team
     * con nomi che iniziano con il testo della query.
     *
     * @param query Lo StateFlow contenente la stringa digitata dall’utente.
     * @return Un Flow che emette una lista di team filtrati.
     */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    fun searchTeamsStream(query: StateFlow<String>): Flow<List<Team>> = query
        .debounce(300)
        .filter { it.isNotBlank() }
        .distinctUntilChanged()
        .flatMapLatest { searchQuery ->
            flow {
                val snapshot = db.collection("teams")
                    .orderBy("teamName")
                    .startAt(searchQuery)
                    .endAt("$searchQuery\uf8ff")
                    .get()
                    .await()

                val teams = snapshot.documents.mapNotNull { it.toObject(Team::class.java) }
                emit(teams)
            }
        }

    /**
     * Recupera in modo reattivo la lista dei team preferiti dell’utente da Firestore.
     *
     * Legge il documento dei preferiti dell'utente e usa gli ID dei team per
     * effettuare una query nella collezione `teams`.
     *
     * @param userEmail Email dell’utente, usata come chiave del documento.
     * @return Un Flow che emette la lista aggiornata dei team preferiti.
     */
    fun getFavouriteTeamsFlow(userEmail: String): Flow<List<Team>> = flow {
        try {
            // Step 1: Fetch user's favourites document
            val docSnapshot = db.collection("favourites")
                .document(userEmail)
                .get()
                .await()

            // Step 2: Extract and cast the teamIds array
            val teamIds = docSnapshot.get("teamIds") as? List<*> ?: emptyList<Any>()
            val validTeamIds = teamIds.filterIsInstance<String>()

            // Step 3: If there are IDs, query matching teams by the 'id' field
            val teams = if (validTeamIds.isNotEmpty()) {
                db.collection("teams")
                    .whereIn("id", validTeamIds)
                    .get()
                    .await()
                    .toObjects(Team::class.java)
            } else {
                emptyList()
            }

            emit(teams)
        } catch (e: Exception) {
            Log.e("FavouriteRepo", "Error fetching favourites", e)
            emit(emptyList())
        }
    }


    /**
     * Aggiunge o rimuove un team dalla lista dei preferiti dell’utente.
     *
     * Se il team è già presente, viene rimosso. Se non è presente, viene aggiunto.
     * I dati vengono salvati nel documento `favourites/{userEmail}`.
     *
     * @param userEmail L’indirizzo email dell’utente.
     * @param teamId L’ID del team da aggiungere o rimuovere dai preferiti.
     */
    suspend fun toggleFavourite(userEmail: String, teamId: String) {
        val docRef = db.collection("favourites").document(userEmail)
        val snapshot = docRef.get().await()

        val currentTeamIds = (snapshot.get("teamIds") as? List<*>)?.filterIsInstance<String>()?.toMutableList()
            ?: mutableListOf()

        if (teamId in currentTeamIds) {
            currentTeamIds.remove(teamId)
        } else {
            currentTeamIds.add(teamId)
        }

        docRef.set(mapOf("teamIds" to currentTeamIds)).await()
    }
}