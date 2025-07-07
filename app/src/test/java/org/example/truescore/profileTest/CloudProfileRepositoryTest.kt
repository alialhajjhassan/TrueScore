package org.example.truescore.profileTest

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.ListenerRegistration
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.spyk
import  kotlin.test.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.test.runTest
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.Team
import org.example.truescore.ui.profile.model.MatchPredictionInfo
import org.example.truescore.ui.profile.repository.CloudProfileRepository
import org.junit.Before
import org.junit.Test


/**
 * Unit tests for [CloudProfileRepository].
 *
 * This test suite verifies the correct behavior of Firestore-related operations
 * such as fetching user data, updating usernames, retrieving match predictions,
 * and querying teams by abbreviation.
 *
 * Mocks Firestore components (collections, documents, queries) using MockK,
 * and uses coroutine test utilities to run asynchronous Firestore calls synchronously.
 *
 * Tests include:
 * - Updating the username in Firestore.
 * - Retrieving user data successfully, returning null when user does not exist,
 *   and handling Firestore exceptions gracefully.
 * - Fetching match predictions by date and match ID, including error cases and
 *   handling missing data.
 * - Listening for matches on a given date and returning either empty or populated lists.
 * - Looking up teams by abbreviation, including cases where teams exist or not.
 *
 * Uses Firestore's Tasks API with Kotlin coroutines for async operations.
 */
@ExperimentalCoroutinesApi
class CloudProfileRepositoryTest {

    private lateinit var repository: CloudProfileRepository
    private val firestore = mockk<FirebaseFirestore>(relaxed = true)
    private val documentSnapshot = mockk<DocumentSnapshot>(relaxed = true)
    private val querySnapshot = mockk<QuerySnapshot>(relaxed = true)
    private val collectionReference = mockk<CollectionReference>(relaxed = true)
    private val documentReference = mockk<DocumentReference>(relaxed = true)
    private val query = mockk<Query>(relaxed = true)
    private val email = "test@example.com"
    private val username = "testuser"
    private val date = "2024-06-21"
    private val matchId = "match123"



    @Before
    fun setUp() {
        repository = CloudProfileRepository(firestore)
      clearAllMocks()

        every { firestore.collection(any()) } returns collectionReference
        every { collectionReference.document(any()) } returns documentReference
        every { documentReference.collection(any()) } returns collectionReference
        every { collectionReference.whereEqualTo(any<String>(), any<Any>()) } returns query
        every { query.limit(any()) } returns query
    }


    @Test
    fun `updateUsername should update Firestore`() = runTest {
        coEvery { firestore.collection("usernames").document(email).set(any()) } returns mockk()

        repository.updateUsername(email, username)

        coVerify { firestore.collection("usernames").document(email).set(any()) }
    }


    @Test
    fun `getUserFromFirebase should return user when exists`() = runTest {
        every { documentSnapshot.exists() } returns true
        every { documentSnapshot.getString("username") } returns username
        val task = Tasks.forResult(documentSnapshot)
        coEvery { documentReference.get() } returns task

        val result = repository.getUserFromFirebase(email)

        assertNotNull(result)
        assertEquals(email, result?.email)
        assertEquals(username, result?.username)
    }

    @Test
    fun `getUserFromFirebase should return null when not exists`() = runTest {
        every { documentSnapshot.exists() } returns false
        val task = Tasks.forResult(documentSnapshot)
        coEvery { documentReference.get() } returns task

        val result = repository.getUserFromFirebase(email)

        assertNull(result)
    }

    @Test
    fun `getUserFromFirebase should return null on Firestore exception`() = runTest {

        coEvery { documentReference.get() } throws Exception("Firestore failure")

        val result = repository.getUserFromFirebase(email)

        assertNull(result)
    }

    @Test
    fun `getMatchByDateAndMatchId should return correct MatchPredictionInfo`() = runTest {

        every { querySnapshot.documents } returns listOf(documentSnapshot)
        val task = Tasks.forResult(querySnapshot)
        coEvery { query.get() } returns task

        every { documentSnapshot["scoreHome"] } returns "2"
        every { documentSnapshot["scoreAway"] } returns "1"
        every { documentSnapshot["status"] } returns "FINISHED"
        every { documentSnapshot["result"] } returns "W"

        val result = repository.getMatchByDateAndMatchId(date, matchId)

        assertEquals(matchId, result.matchId)
        assertEquals("2", result.scoreHome)
        assertEquals("1", result.scoreAway)
        assertEquals("FINISHED", result.status)
        assertEquals("W", result.result)
    }

    @Test
    fun `getMatchByDateAndMatchId should throw on Firestore failure`() = runTest {

        coEvery { query.get() } throws Exception("Firestore read error")

        try {
            repository.getMatchByDateAndMatchId(date, matchId)
            assert(false) { "Expected exception not thrown" }
        } catch (e: Exception) {
            assertTrue(e.message?.contains("Firestore read error") == true)
        }
    }

    @Test
    fun `getMatchByDateAndMatchId should throw if match not found`() = runTest {
        every { querySnapshot.documents } returns emptyList()
        val task = Tasks.forResult(querySnapshot)
        coEvery { query.get() } returns task

        try {
            repository.getMatchByDateAndMatchId(date, matchId)
            assert(false) { "Expected NoSuchElementException not thrown" }
        } catch (e: NoSuchElementException) {
            assertTrue(e.message?.contains("Match with ID $matchId not found") == true)
        }
    }

    @Test
    fun `getMatchesForDate should return empty list on Firestore error`() = runTest {
        val userId = "user123"

        val listenerSlot = slot<EventListener<QuerySnapshot>>()

        every {
            collectionReference.addSnapshotListener(capture(listenerSlot))
        } answers {

            listenerSlot.captured.onEvent(null, mockk(relaxed = true) {
                every { message } returns "Test error"
            })
            mockk<ListenerRegistration>(relaxed = true)
        }


        val result = repository.getMatchesForDate(date, userId).first()

        assertTrue(result.isEmpty())
    }



    @Test
    fun `getMatchesForDate should return matches`() = runTest {
        val userId = "user123"
        val date = "2024-06-20"
        val homeTeamAbbr = "LIV"
        val awayTeamAbbr = "MUN"
        val time = "15:00"
        val leagueId = "PL"
        val leagueName = "Premier League"
        val selectedStr = "ONE"
        val matchId = "match123"


        every { documentSnapshot.getString("homeTeam") } returns homeTeamAbbr
        every { documentSnapshot.getString("awayTeam") } returns awayTeamAbbr
        every { documentSnapshot.getString("time") } returns time
        every { documentSnapshot.getString("leagueId") } returns leagueId
        every { documentSnapshot.getString("leagueName") } returns leagueName
        every { documentSnapshot.getString("selected") } returns selectedStr
        every { documentSnapshot.getString("matchId") } returns matchId

        every { querySnapshot.documents } returns listOf(documentSnapshot)
        every { querySnapshot.isEmpty } returns false


        val listenerSlot = slot<EventListener<QuerySnapshot>>()
        every {
            collectionReference.addSnapshotListener(capture(listenerSlot))
        } answers {

            listenerSlot.captured.onEvent(querySnapshot, null)
            mockk<ListenerRegistration>(relaxed = true)
        }

        val mockHomeTeam = Team("Liverpool", homeTeamAbbr, "logo_liv.png")
        val mockAwayTeam = Team("Manchester Utd", awayTeamAbbr, "logo_mun.png")
        val spiedRepository = spyk(CloudProfileRepository(firestore))

        coEvery { spiedRepository["getTeamByAbbreviation"](homeTeamAbbr) } returns mockHomeTeam
        coEvery { spiedRepository["getTeamByAbbreviation"](awayTeamAbbr) } returns mockAwayTeam



        val matchInfo = MatchPredictionInfo(
            matchId = matchId,
            scoreHome = "1",
            scoreAway = "0",
            status = "FINISHED",
            result = "HOME_WIN"
        )
        coEvery { spiedRepository.getMatchByDateAndMatchId(date, matchId) } returns matchInfo

        val result = spiedRepository.getMatchesForDate(date, userId).first()

        assertEquals(1, result.size)
        val prediction = result[0]

        assertEquals(mockHomeTeam.teamName, prediction.homeTeam)
        assertEquals(mockAwayTeam.teamName, prediction.awayTeam)
        assertEquals(leagueId, prediction.leagueId)
        assertEquals(leagueName, prediction.leagueName)
        assertEquals(BetOption.ONE, prediction.selected)
        assertEquals(time, prediction.time)
        assertEquals(matchInfo.matchId, prediction.match.matchId)
        assertEquals(matchInfo.scoreHome, prediction.match.scoreHome)
        assertEquals(matchInfo.scoreAway, prediction.match.scoreAway)
        assertEquals(matchInfo.status, prediction.match.status)
        assertEquals(matchInfo.result, prediction.match.result)
        assertEquals(mockHomeTeam.teamIcon, prediction.logoHome)
        assertEquals(mockAwayTeam.teamIcon, prediction.logoAway)

        coVerify { spiedRepository["getTeamByAbbreviation"](homeTeamAbbr) }
        coVerify { spiedRepository["getTeamByAbbreviation"](awayTeamAbbr) }
        coVerify { spiedRepository.getMatchByDateAndMatchId(date, matchId) }
    }

    @Test
    fun `getTeamByAbbreviation should return Team when exists`() = runTest {
        val teamAbbr = "LIV"
        val expectedTeam = Team("Liverpool", "LIV", "liv_icon.png")

        val task = Tasks.forResult(querySnapshot)

        every { firestore.collection("teams") } returns collectionReference
        every { collectionReference.whereEqualTo("abbreviatedName", teamAbbr) } returns query
        every { query.limit(1) } returns query
        coEvery { query.get() } returns task

        every { querySnapshot.documents } returns listOf(documentSnapshot)
        every { documentSnapshot.toObject(Team::class.java) } returns expectedTeam


        val result = repository.getTeamByAbbreviation(teamAbbr)

        assertNotNull(result)
        assertEquals(expectedTeam.teamName, result?.teamName)
        assertEquals(expectedTeam.abbreviatedName, result?.abbreviatedName)
        assertEquals(expectedTeam.teamIcon, result?.teamIcon)
    }


    @Test
    fun `getTeamByAbbreviation should return null when not exists`() = runTest {
        val teamAbbr = "NON"

        every { querySnapshot.documents } returns emptyList()
        val task = Tasks.forResult(querySnapshot)
        coEvery { query.get() } returns task

        val result = repository.getTeamByAbbreviation(teamAbbr)

        assertNull(result)
    }

}