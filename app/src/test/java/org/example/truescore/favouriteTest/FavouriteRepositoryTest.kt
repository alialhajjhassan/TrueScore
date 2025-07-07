package org.example.truescore.favouriteTest

import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import org.example.truescore.ui.favourites.FavouriteRepository
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.truescore.data.model.Team
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner



/**
 * Unit tests for [FavouriteRepository].
 *
 * This test suite verifies the behavior of the repository responsible for managing
 * user's favourite teams using Firestore as the backend.
 *
 * The tests mock Firestore components such as collections, documents, queries,
 * and simulate Firestore responses with Tasks API using MockK.
 *
 * Key tested functionalities include:
 * - Toggling favourite teams: adding and removing team IDs correctly in Firestore.
 * - Retrieving the flow of favourite teams by user email, including cases with no favourites
 *   or Firestore exceptions.
 * - Searching teams by partial name queries with proper filtering.
 *
 * The tests use Kotlin coroutine test utilities with an [UnconfinedTestDispatcher]
 * to handle asynchronous flows and to control timing for debounced search streams.
 *
 * RobolectricTestRunner is used to support Android components in the JVM test environment.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class FavouriteRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FavouriteRepository


    private val firestore: FirebaseFirestore = mockk()
    private val collectionRef: CollectionReference = mockk()
    private val documentRef: DocumentReference = mockk()
    private val snapshot: DocumentSnapshot = mockk()
    val mockQuerySnapshot: QuerySnapshot = mockk()
    val mockQuery: Query = mockk()

    private val userEmail = "user@example.com"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FavouriteRepository(firestore)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `toggleFavourite adds teamId when not present`() = runTest {
        val teamId = "team1"
        val existingTeamIds = listOf("team2", "team3")
        val updatedTeamIds = existingTeamIds + teamId



        every { firestore.collection("favourites") } returns collectionRef
        every { collectionRef.document(userEmail) } returns documentRef

        every { documentRef.get() } returns Tasks.forResult(snapshot)
        every { snapshot.get("teamIds") } returns existingTeamIds

        val slot = slot<Map<String, List<String>>>()
        every { documentRef.set(capture(slot)) } returns Tasks.forResult(null)

        repository.toggleFavourite(userEmail, teamId)

        val capturedTeamIds = slot.captured["teamIds"]

        assertNotNull(capturedTeamIds)
        assertEquals(updatedTeamIds.toSet(), capturedTeamIds!!.toSet())
    }

    @Test
    fun `toggleFavourite removes teamId when present`() = runTest {
        val teamId = "team1"
        val existingTeamIds = listOf(teamId, "team2")
        val updatedTeamIds = listOf("team2")


        every { firestore.collection("favourites") } returns collectionRef
        every { collectionRef.document(userEmail) } returns documentRef

        every { documentRef.get() } returns Tasks.forResult(snapshot)
        every { snapshot.get("teamIds") } returns existingTeamIds

        val slot = slot<Map<String, List<String>>>()
        every { documentRef.set(capture(slot)) } returns Tasks.forResult(null)

        repository.toggleFavourite(userEmail, teamId)

        val capturedTeamIds = slot.captured["teamIds"]

        assertNotNull(capturedTeamIds)
        assertEquals(updatedTeamIds.toSet(), capturedTeamIds!!.toSet())
    }


    @Test
    fun `getFavouriteTeamsFlow emits correct teams list`() = runTest {
        val userEmail = "user@example.com"


        val favouriteTeamIds = listOf("team1", "team2")


        every { snapshot.get("teamIds") } returns favouriteTeamIds

        val query = mockk<Query>()
        val querySnapshot = mockk<QuerySnapshot>()

        val expectedTeams = listOf(
            Team(id = "team1", teamName = "Team One", abbreviatedName = "T1", teamIcon = "icon1.png"),
            Team(id = "team2", teamName = "Team Two", abbreviatedName = "T2", teamIcon = "icon2.png")
        )


        every { firestore.collection("favourites") } returns collectionRef
        every { collectionRef.document(userEmail) } returns documentRef
        every { documentRef.get() } returns Tasks.forResult(snapshot)

        every { firestore.collection("teams") } returns collectionRef
        every { collectionRef.whereIn("id", favouriteTeamIds) } returns query
        every { query.get() } returns Tasks.forResult(querySnapshot)
        every { querySnapshot.toObjects(Team::class.java) } returns expectedTeams


        val emittedTeams = mutableListOf<List<Team>>()
        repository.getFavouriteTeamsFlow(userEmail).toList(emittedTeams)

        assertEquals(1, emittedTeams.size)
        assertEquals(expectedTeams, emittedTeams.first())
    }

    @Test
    fun `getFavouriteTeamsFlow emits empty list when no favourite teamIds`() = runTest {
        val userEmail = "user@example.com"


        every { snapshot.get("teamIds") } returns emptyList<Any>()

        every { firestore.collection("favourites") } returns collectionRef
        every { collectionRef.document(userEmail) } returns documentRef
        every { documentRef.get() } returns Tasks.forResult(snapshot)

        verify(exactly = 0) { firestore.collection("teams") }

        val emittedTeams = mutableListOf<List<Team>>()
        repository.getFavouriteTeamsFlow(userEmail).toList(emittedTeams)

        assertEquals(1, emittedTeams.size)
        assertTrue(emittedTeams.first().isEmpty())
    }

    @Test
    fun `getFavouriteTeamsFlow emits empty list on exception`() = runTest {
        val userEmail = "user@example.com"

        every { firestore.collection("favourites") } returns collectionRef
        every { collectionRef.document(userEmail) } returns documentRef
        every { documentRef.get() } throws RuntimeException("Firestore failure")

        val emittedTeams = mutableListOf<List<Team>>()
        repository.getFavouriteTeamsFlow(userEmail).toList(emittedTeams)

        assertEquals(1, emittedTeams.size)
        assertTrue(emittedTeams.first().isEmpty())
    }


    @Test
    fun `searchTeamsStream emits filtered teams based on query`() = runTest {
        val query = MutableStateFlow("Te")
        val searchQuery = "Te"


        val team1 = Team(id = "t1", teamName = "Team A", abbreviatedName = "TA")
        val team2 = Team(id = "t2", teamName = "Team B", abbreviatedName = "TB")
        val team3 = Team(id = "t3", teamName = "Another Team", abbreviatedName = "AT")
        val team4 = Team(id = "t4", teamName = "Test Team", abbreviatedName = "TT")


        val docSnapshot1 = mockk<DocumentSnapshot> { every { toObject(Team::class.java) } returns team1 }
        val docSnapshot2 = mockk<DocumentSnapshot> { every { toObject(Team::class.java) } returns team2 }
        val docSnapshot3 = mockk<DocumentSnapshot> { every { toObject(Team::class.java) } returns team4 }


        every { firestore.collection("teams") } returns collectionRef
        every { collectionRef.orderBy("teamName") } returns mockQuery
        every { mockQuery.startAt(searchQuery) } returns mockQuery
        every { mockQuery.endAt("$searchQuery\uf8ff") } returns mockQuery
        every { mockQuery.get() } returns Tasks.forResult(mockQuerySnapshot)


        every { mockQuerySnapshot.documents } returns listOf(docSnapshot1, docSnapshot2, docSnapshot3)

        val emittedTeams = mutableListOf<List<Team>>()


        val job = launch {
            repository.searchTeamsStream(query).collect {
                emittedTeams.add(it)
            }
        }

        advanceTimeBy(350)

        assertEquals(1, emittedTeams.size)
        val expectedFilteredTeams = listOf(team1, team2, team4)
        assertEquals(expectedFilteredTeams, emittedTeams.first())

        job.cancel()
    }
}
