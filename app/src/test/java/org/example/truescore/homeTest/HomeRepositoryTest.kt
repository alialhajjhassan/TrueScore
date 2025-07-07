package org.example.truescore.homeTest

import app.cash.turbine.test
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.WriteBatch
import io.mockk.Runs
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.Country
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.League
import org.example.truescore.data.model.Match
import org.example.truescore.data.model.Team
import org.example.truescore.data.repository.MatchRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner


/**
 * Unit tests for [HomeViewModel] and associated repository methods in TrueScore app.
 *
 * This suite verifies the behavior of the [HomeViewModel], which manages UI state related
 * to countries, leagues, matches, and user bets, ensuring correct state transitions and
 * interaction with the underlying [MatchRepository].
 *
 * The tests cover:
 * - Loading leagues by country and emitting correct UI states (Loading, Success, Error).
 * - Loading countries and auto-selecting the first country when none is selected.
 * - Selecting a country and updating leagues accordingly.
 * - Loading matches filtered by league and date, with independent match loading per league.
 * - Handling bet selections: adding, updating, removing bets; handling multiple dates.
 * - Confirming bets: saving grouped bets by date, clearing selections, and tracking confirmed bets.
 * - Retrieving user bets for specific dates and handling Firestore errors gracefully.
 * - Clearing match UI states for leagues.
 *
 * Additional repository-level tests verify Firestore interaction logic, including:
 * - Emitting empty match lists when Firestore snapshots have no documents.
 * - Closing flows with errors when Firestore listeners report errors.
 * - Fetching full match details by team and date, combining matches, teams, leagues, and countries.
 * - Handling Firestore exceptions during match fetching.
 * - Saving user bets with batched writes, including success and failure scenarios.
 * - Fetching user bets and related league info, ensuring proper data mapping and error handling.
 *
 * MockK is used extensively to mock Firestore references, queries, snapshots, and repository
 * methods. Kotlin Coroutine Test utilities ([runTest], [advanceUntilIdle]) are employed
 * to test suspend functions and flow emissions synchronously.
 *
 * The tests ensure that the ViewModel and repository correctly update and emit states for the UI,
 * and that error conditions are handled and propagated as expected.
 */

@RunWith(RobolectricTestRunner::class)
@ExperimentalCoroutinesApi
class MatchRepositoryTest {

    private lateinit var repository: MatchRepository
    private val db: FirebaseFirestore = mockk(relaxed = true)


    private val countriesCollectionRef: CollectionReference = mockk(name = "countriesCollectionRef")
    private val countriesQuerySnapshot: QuerySnapshot = mockk(name = "countriesQuerySnapshot")
    private val countriesListenerRegistration: ListenerRegistration = mockk(name = "countriesListenerRegistration")


    private val leaguesCollectionRef: CollectionReference = mockk(name = "leaguesCollectionRef")
    private val leaguesQuery: Query = mockk(name = "leaguesQuery")
    private val leaguesQuerySnapshot: QuerySnapshot = mockk(name = "leaguesQuerySnapshot")
    private val leaguesListenerRegistration: ListenerRegistration = mockk(name = "leaguesListenerRegistration")


    private val matchDaysCollectionRef: CollectionReference = mockk(name = "matchDaysCollectionRef")
    private val dateDocumentRef: DocumentReference = mockk(name = "dateDocumentRef")
    private val matchesSubCollectionRef: CollectionReference = mockk(name = "matchesSubCollectionRef")
    private val matchesQuery: Query = mockk(name = "matchesQuery")
    private val matchesQuerySnapshot: QuerySnapshot = mockk(name = "matchesQuerySnapshot")
    private val matchesListenerRegistration: ListenerRegistration = mockk(name = "matchesListenerRegistration")

    private val teamsCollectionRef: CollectionReference = mockk(name = "teamsCollectionRef")


    private val betsCollectionRef: CollectionReference = mockk("betsCollectionRef")
    private val userDocRef: DocumentReference = mockk("userDocRef")
    private val datesCollectionRef: CollectionReference = mockk("datesCollectionRef")
    private val dateDocForBetsRef: DocumentReference = mockk("dateDocForBetsRef")
    private val selectionsCollectionRef: CollectionReference = mockk("selectionsCollectionRef")
    private val singleLeagueQueryById: Query = mockk("singleLeagueQueryById")

    private val mockBatch: WriteBatch = mockk("mockBatch")


    @Before
    fun setUp() {
        clearAllMocks()

        every { db.collection("countries") } returns countriesCollectionRef
        every { countriesCollectionRef.addSnapshotListener(any<EventListener<QuerySnapshot>>()) } returns countriesListenerRegistration
        every { countriesListenerRegistration.remove() } just Runs
        val countriesWhereInQuery: Query = mockk("countriesWhereInQuery")
        every { countriesCollectionRef.whereIn(any<String>(), any<List<String>>()) } returns countriesWhereInQuery
        every { countriesWhereInQuery.get() } returns Tasks.forResult(mockk<QuerySnapshot> { every { documents } returns emptyList() })


        every { db.collection("leagues") } returns leaguesCollectionRef
        every { leaguesCollectionRef.whereEqualTo("countryId", any<String>()) } returns leaguesQuery
        every { leaguesQuery.addSnapshotListener(any<EventListener<QuerySnapshot>>()) } returns leaguesListenerRegistration
        every { leaguesListenerRegistration.remove() } just Runs
        val leaguesWhereInQuery: Query = mockk("leaguesWhereInQuery")
        every { leaguesCollectionRef.whereIn(any<String>(), any<List<String>>()) } returns leaguesWhereInQuery
        every { leaguesWhereInQuery.get() } returns Tasks.forResult(mockk<QuerySnapshot> { every { documents } returns emptyList() })
        every { leaguesCollectionRef.whereEqualTo("id", any<String>()) } returns singleLeagueQueryById
        every { singleLeagueQueryById.get() } returns Tasks.forResult(mockk<QuerySnapshot> { every { documents } returns emptyList() })


        every { db.collection("matchDays") } returns matchDaysCollectionRef
        every { matchDaysCollectionRef.document(any<String>()) } returns dateDocumentRef
        every { dateDocumentRef.collection("matches") } returns matchesSubCollectionRef

        val intermediateMatchesQuery: Query = mockk("intermediateMatchesQuery")
        every { matchesSubCollectionRef.whereEqualTo("countryId", any<String>()) } returns intermediateMatchesQuery
        every { intermediateMatchesQuery.whereEqualTo("leagueId", any<String>()) } returns matchesQuery

        every { matchesQuery.addSnapshotListener(any<EventListener<QuerySnapshot>>()) } returns matchesListenerRegistration
        every { matchesListenerRegistration.remove() } just Runs


        every { db.collection("teams") } returns teamsCollectionRef
        val teamsWhereInQuery: Query = mockk("teamsWhereInQuery")
        every { teamsCollectionRef.whereIn(any<String>(), any<List<String>>()) } returns teamsWhereInQuery
        every { teamsWhereInQuery.get() } returns Tasks.forResult(mockk<QuerySnapshot> { every { documents } returns emptyList() })


        every { db.collection("bets") } returns betsCollectionRef
        every { betsCollectionRef.document(any<String>()) } returns userDocRef
        every { userDocRef.collection("dates") } returns datesCollectionRef
        every { datesCollectionRef.document(any<String>()) } returns dateDocForBetsRef
        every { dateDocForBetsRef.collection("selections") } returns selectionsCollectionRef

        every { db.batch() } returns mockBatch
        every { mockBatch.set(any<DocumentReference>(), any<Map<String, Any>>()) } returns mockBatch
        every { mockBatch.commit() } returns Tasks.forResult(null)

        repository = MatchRepository(db)
    }
    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `getCountries emits list of countries on successful snapshot`() = runTest {
        val expectedCountries = listOf(
            Country(id = "1", name = "Country A", logo = "logoA.png"),
            Country(id = "2", name = "Country B", logo = "logoB.png")
        )
        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { countriesCollectionRef.addSnapshotListener(capture(listenerLambdaSlot)) } returns countriesListenerRegistration
        every { countriesQuerySnapshot.toObjects(Country::class.java) } returns expectedCountries

        repository.getCountries().test {
            listenerLambdaSlot.captured.onEvent(countriesQuerySnapshot, null)
            val emittedItem = awaitItem()
            assertEquals(expectedCountries, emittedItem)
            cancelAndConsumeRemainingEvents()
        }
        verify { countriesListenerRegistration.remove() }
    }

    @Test
    fun `getCountries emits empty list when snapshot is null`() = runTest {
        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { countriesCollectionRef.addSnapshotListener(capture(listenerLambdaSlot)) } returns countriesListenerRegistration

        repository.getCountries().test {
            listenerLambdaSlot.captured.onEvent(null, null)
            val emittedItem = awaitItem()
            assertTrue(emittedItem.isEmpty())
            cancelAndConsumeRemainingEvents()
        }
        verify { countriesListenerRegistration.remove() }
    }

    @Test
    fun `getCountries closes flow with error when listener reports an error`() = runTest {
        val expectedException = FirebaseFirestoreException("Test error countries", FirebaseFirestoreException.Code.UNAVAILABLE)
        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { countriesCollectionRef.addSnapshotListener(capture(listenerLambdaSlot)) } returns countriesListenerRegistration

        repository.getCountries().test {
            listenerLambdaSlot.captured.onEvent(null, expectedException)
            val error = awaitError()
            assertEquals(expectedException.message, error.message)
            assertTrue(error is FirebaseFirestoreException)
            assertEquals(expectedException.code, (error as FirebaseFirestoreException).code)
        }
        verify(exactly = 1) { countriesListenerRegistration.remove() }
    }




    @Test
    fun `getLeaguesByCountry emits list of leagues on successful snapshot`() = runTest {
        val currentTestCountryId = "country_for_leagues_success"
        val expectedLeagues = listOf(
            League(id = "L1", name = "League A", logo = "logoLA.png", countryId = currentTestCountryId),
            League(id = "L2", name = "League B", logo = "logoLB.png", countryId = currentTestCountryId)
        )

        val specificLeaguesQuery: Query = mockk(name = "specificLeaguesQuerySuccess")
        every { leaguesCollectionRef.whereEqualTo("countryId", currentTestCountryId) } returns specificLeaguesQuery

        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { specificLeaguesQuery.addSnapshotListener(capture(listenerLambdaSlot)) } returns leaguesListenerRegistration
        every { leaguesQuerySnapshot.toObjects(League::class.java) } returns expectedLeagues

        repository.getLeaguesByCountry(currentTestCountryId).test {
            listenerLambdaSlot.captured.onEvent(leaguesQuerySnapshot, null)
            val emittedItem = awaitItem()
            assertEquals(expectedLeagues, emittedItem)
            cancelAndConsumeRemainingEvents()
        }
        verify { leaguesListenerRegistration.remove() }
    }

    @Test
    fun `getLeaguesByCountry emits empty list when snapshot is null`() = runTest {
        val currentTestCountryId = "country_for_leagues_empty"
        val specificLeaguesQuery: Query = mockk(name = "specificLeaguesQueryEmpty")
        every { leaguesCollectionRef.whereEqualTo("countryId", currentTestCountryId) } returns specificLeaguesQuery

        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { specificLeaguesQuery.addSnapshotListener(capture(listenerLambdaSlot)) } returns leaguesListenerRegistration

        repository.getLeaguesByCountry(currentTestCountryId).test {
            listenerLambdaSlot.captured.onEvent(null, null)
            val emittedItem = awaitItem()
            assertTrue(emittedItem.isEmpty())
            cancelAndConsumeRemainingEvents()
        }
        verify { leaguesListenerRegistration.remove() }
    }

    @Test
    fun `getLeaguesByCountry closes flow with error when listener reports an error`() = runTest {
        val currentTestCountryId = "country_for_leagues_error"
        val expectedException = FirebaseFirestoreException("Test error leagues", FirebaseFirestoreException.Code.UNAVAILABLE)
        val specificLeaguesQuery: Query = mockk(name = "specificLeaguesQueryError")
        every { leaguesCollectionRef.whereEqualTo("countryId", currentTestCountryId) } returns specificLeaguesQuery

        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { specificLeaguesQuery.addSnapshotListener(capture(listenerLambdaSlot)) } returns leaguesListenerRegistration

        repository.getLeaguesByCountry(currentTestCountryId).test {
            listenerLambdaSlot.captured.onEvent(null, expectedException)
            val error = awaitError()
            assertEquals(expectedException.message, error.message)
            assertTrue(error is FirebaseFirestoreException)
            assertEquals(expectedException.code, (error as FirebaseFirestoreException).code)
        }
        verify(exactly = 1) { leaguesListenerRegistration.remove() }
    }



    @Test
    fun `getMatchesByLeagueAndDate emits list of FullMatch correctly`() = runTest {
        val countryId = "COUNTRY_1"
        val leagueId = "LEAGUE_1"
        val date = "2024-07-05"


        val match = Match(
            id = "MATCH_1", time = "18:00", status = "SCHEDULED",
            homeTeamId = "TEAM_HOME", scoreHome = "0", scoreAway = "0",
            awayTeamId = "TEAM_AWAY", leagueId = leagueId, countryId = countryId
        )

        val expectedHomeTeam = Team("TEAM_HOME", "Home FC", "HFC", "home_icon.png")
        val expectedAwayTeam = Team("TEAM_AWAY", "Away United", "AUN", "away_icon.png")
        val expectedLeague = League(leagueId, "Premier League", "league_logo.png", countryId)
        val expectedCountry = Country(countryId, "England", "eng_logo.png")
        val expectedFullMatch = FullMatch(match, expectedHomeTeam, expectedAwayTeam, expectedLeague, expectedCountry)


        val mockMatchDoc = mockk<QueryDocumentSnapshot> {
            every { toObject(Match::class.java) } returns match
        }


        val matchDocsList = listOf(mockMatchDoc)
        val mockMatchQuerySnapshot = mockk<QuerySnapshot> {
            every { documents } returns matchDocsList
            every { iterator() } returns matchDocsList.iterator() as MutableIterator<QueryDocumentSnapshot?>
            every { isEmpty } returns false


        }


        val mockHomeTeamDoc = mockk<QueryDocumentSnapshot> {
            every { toObject(Team::class.java) } returns expectedHomeTeam
        }
        val homeTeamDocsList = listOf(mockHomeTeamDoc)
        val mockHomeTeamQuerySnapshot = mockk<QuerySnapshot> {
            every { documents } returns homeTeamDocsList
            every { iterator() } returns homeTeamDocsList.iterator() as MutableIterator<QueryDocumentSnapshot?>
            every { isEmpty } returns false
        }

        val mockAwayTeamDoc = mockk<QueryDocumentSnapshot> {
            every { toObject(Team::class.java) } returns expectedAwayTeam
        }
        val awayTeamDocsList = listOf(mockAwayTeamDoc)
        val mockAwayTeamQuerySnapshot = mockk<QuerySnapshot> {
            every { documents } returns awayTeamDocsList
            every { iterator() } returns awayTeamDocsList.iterator() as MutableIterator<QueryDocumentSnapshot?>
            every { isEmpty } returns false
        }

        val mockLeagueDoc = mockk<QueryDocumentSnapshot> {
            every { toObject(League::class.java) } returns expectedLeague
        }
        val leagueDocsList = listOf(mockLeagueDoc)
        val mockLeagueQuerySnapshot = mockk<QuerySnapshot> {
            every { documents } returns leagueDocsList
            every { iterator() } returns leagueDocsList.iterator() as MutableIterator<QueryDocumentSnapshot?>
            every { isEmpty } returns false
        }

        val mockCountryDoc = mockk<QueryDocumentSnapshot> {
            every { toObject(Country::class.java) } returns expectedCountry
        }
        val countryDocsList = listOf(mockCountryDoc)
        val mockCountryQuerySnapshot = mockk<QuerySnapshot> {
            every { documents } returns countryDocsList
            every { iterator() } returns countryDocsList.iterator() as MutableIterator<QueryDocumentSnapshot?>
            every { isEmpty } returns false
        }


        val mockMatchesCollection = mockk<CollectionReference>()
        val mockDateDoc = mockk<DocumentReference>()
        val mockMatchesSubCollection = mockk<CollectionReference>()
        val mockMatchesQuery = mockk<Query>()

        every { db.collection("matchDays") } returns mockMatchesCollection
        every { mockMatchesCollection.document(date) } returns mockDateDoc
        every { mockDateDoc.collection("matches") } returns mockMatchesSubCollection

        val intermediateQuery = mockk<Query>()
        every { mockMatchesSubCollection.whereEqualTo("countryId", countryId) } returns intermediateQuery
        every { intermediateQuery.whereEqualTo("leagueId", leagueId) } returns mockMatchesQuery


        val listenerSlot = slot<EventListener<QuerySnapshot>>()
        every { mockMatchesQuery.addSnapshotListener(capture(listenerSlot)) } answers {

            CoroutineScope(Dispatchers.IO).launch {
                listenerSlot.captured.onEvent(mockMatchQuerySnapshot, null)
            }
            mockk()
        }


        every { db.collection("teams").whereEqualTo("id", "TEAM_HOME").get() } returns Tasks.forResult(mockHomeTeamQuerySnapshot)
        every { db.collection("teams").whereEqualTo("id", "TEAM_AWAY").get() } returns Tasks.forResult(mockAwayTeamQuerySnapshot)
        every { db.collection("leagues").whereEqualTo("id", leagueId).get() } returns Tasks.forResult(mockLeagueQuerySnapshot)
        every { db.collection("countries").whereEqualTo("id", countryId).get() } returns Tasks.forResult(mockCountryQuerySnapshot)


        repository.getMatchesByLeagueAndDate(countryId, leagueId, date).test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals(expectedFullMatch, result[0])
            cancelAndConsumeRemainingEvents()
        }
    }
    @Test
    fun `getMatchesByLeagueAndDate emits empty list when match snapshot has no documents`() = runTest {
        val countryId = "C_NO_DOCS"
        val leagueId = "L_NO_DOCS"
        val date = "DATE_NO_DOCS"

        val specificMatchesQueryForTest: Query = mockk("specificMatchesQuery_NoDocs")
        val intermediateQueryForTest: Query = mockk("intermediateQuery_NoDocs")
        every { db.collection("matchDays").document(date).collection("matches") } returns matchesSubCollectionRef
        every { matchesSubCollectionRef.whereEqualTo("countryId", countryId) } returns intermediateQueryForTest
        every { intermediateQueryForTest.whereEqualTo("leagueId", leagueId) } returns specificMatchesQueryForTest


        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { specificMatchesQueryForTest.addSnapshotListener(capture(listenerLambdaSlot)) } returns matchesListenerRegistration
        every { matchesQuerySnapshot.documents } returns emptyList()

        repository.getMatchesByLeagueAndDate(countryId, leagueId, date).test {
            listenerLambdaSlot.captured.onEvent(matchesQuerySnapshot, null)
            val emittedItem = awaitItem()
            assertTrue(emittedItem.isEmpty())
            cancelAndConsumeRemainingEvents()
        }
        verify { matchesListenerRegistration.remove() }
    }

    @Test
    fun `getMatchesByLeagueAndDate closes flow with error when listener reports an error`() = runTest {
        val countryId = "C_ERROR"
        val leagueId = "L_ERROR"
        val date = "DATE_ERROR"
        val expectedException = FirebaseFirestoreException("Test error matches", FirebaseFirestoreException.Code.UNAVAILABLE)

        val specificMatchesQueryForTest: Query = mockk("specificMatchesQuery_Error")
        val intermediateQueryForTest: Query = mockk("intermediateQuery_Error")
        every { db.collection("matchDays").document(date).collection("matches") } returns matchesSubCollectionRef
        every { matchesSubCollectionRef.whereEqualTo("countryId", countryId) } returns intermediateQueryForTest
        every { intermediateQueryForTest.whereEqualTo("leagueId", leagueId) } returns specificMatchesQueryForTest


        val listenerLambdaSlot = slot<EventListener<QuerySnapshot>>()
        every { specificMatchesQueryForTest.addSnapshotListener(capture(listenerLambdaSlot)) } returns matchesListenerRegistration

        repository.getMatchesByLeagueAndDate(countryId, leagueId, date).test {
            listenerLambdaSlot.captured.onEvent(null, expectedException)
            val error = awaitError()
            assertEquals(expectedException.message, error.message)
            assertTrue(error is FirebaseFirestoreException)
            assertEquals(expectedException.code, (error as FirebaseFirestoreException).code)
        }
        verify(exactly = 1) { matchesListenerRegistration.remove() }
    }


    @Test
    fun `getFullMatchesByTeamAndDate emits full matches when data is complete`() = runTest {
        val teamId = "TEAM_ID_1"
        val date = "2024-06-23"


        val match1 = Match(
            id = "M1", time = "10:00", status = "FT",
            homeTeamId = teamId, scoreHome = "2", scoreAway = "1", awayTeamId = "TEAM_ID_2",
            leagueId = "L1", countryId = "C1"
        )
        val match2 = Match(
            id = "M2", time = "12:00", status = "FT",
            homeTeamId = "TEAM_ID_3", scoreHome = "0", scoreAway = "3", awayTeamId = teamId,
            leagueId = "L2", countryId = "C1"
        )


        val team1 = Team(id = teamId, teamName = "Team A", abbreviatedName = "TA", teamIcon = "iconA.png")
        val team2 = Team(id = "TEAM_ID_2", teamName = "Team B", abbreviatedName = "TB", teamIcon = "iconB.png")
        val team3 = Team(id = "TEAM_ID_3", teamName = "Team C", abbreviatedName = "TC", teamIcon = "iconC.png")
        val league1 = League(id = "L1", name = "League One", logo = "logoL1.png", countryId = "C1")
        val league2 = League(id = "L2", name = "League Two", logo = "logoL2.png", countryId = "C1")
        val country1 = Country(id = "C1", name = "Country Alpha", logo = "logoC1.png")


        val dateDocRef: DocumentReference = mockk("dateDocRef_getFullMatches")
        val matchesSubCollection: CollectionReference = mockk("matchesSubCollection_getFullMatches")
        val homeMatchesQuery: Query = mockk("homeMatchesQuery_getFullMatches")
        val awayMatchesQuery: Query = mockk("awayMatchesQuery_getFullMatches")
        val homeQuerySnapshot: QuerySnapshot = mockk("homeQuerySnapshot_getFullMatches")
        val awayQuerySnapshot: QuerySnapshot = mockk("awayQuerySnapshot_getFullMatches")
        val homeDocSnapshot: QueryDocumentSnapshot = mockk("homeDocSnapshot_getFullMatches")
        val awayDocSnapshot: QueryDocumentSnapshot = mockk("awayDocSnapshot_getFullMatches")

        every { db.collection("matchDays").document(date) } returns dateDocRef
        every { dateDocRef.collection("matches") } returns matchesSubCollection

        every { matchesSubCollection.whereEqualTo("homeTeamId", teamId) } returns homeMatchesQuery
        every { homeMatchesQuery.get() } returns Tasks.forResult(homeQuerySnapshot)
        every { homeQuerySnapshot.documents } returns listOf(homeDocSnapshot)
        every { homeDocSnapshot.toObject(Match::class.java) } returns match1

        every { matchesSubCollection.whereEqualTo("awayTeamId", teamId) } returns awayMatchesQuery
        every { awayMatchesQuery.get() } returns Tasks.forResult(awayQuerySnapshot)
        every { awayQuerySnapshot.documents } returns listOf(awayDocSnapshot)
        every { awayDocSnapshot.toObject(Match::class.java) } returns match2


        val allTeamIds = listOf(teamId, "TEAM_ID_2", "TEAM_ID_3").distinct()
        val allLeagueIds = listOf("L1", "L2").distinct()
        val allCountryIds = listOf("C1").distinct()

        val teamsWhereInQuery: Query = mockk("teamsWhereInQuery")
        val teamsQuerySnapshot: QuerySnapshot = mockk("teamsQuerySnapshot")
        val teamDocSnapshot1: QueryDocumentSnapshot = mockk("teamDocSnapshot1")
        val teamDocSnapshot2: QueryDocumentSnapshot = mockk("teamDocSnapshot2")
        val teamDocSnapshot3: QueryDocumentSnapshot = mockk("teamDocSnapshot3")

        every { teamsCollectionRef.whereIn("id", allTeamIds.take(10)) } returns teamsWhereInQuery
        every { teamsWhereInQuery.get() } returns Tasks.forResult(teamsQuerySnapshot)
        every { teamsQuerySnapshot.documents } returns listOf(teamDocSnapshot1, teamDocSnapshot2, teamDocSnapshot3)
        every { teamDocSnapshot1.toObject(Team::class.java) } returns team1
        every { teamDocSnapshot2.toObject(Team::class.java) } returns team2
        every { teamDocSnapshot3.toObject(Team::class.java) } returns team3


        val leaguesWhereInQuery: Query = mockk("leaguesWhereInQuery")
        val leaguesQuerySnapshot: QuerySnapshot = mockk("leaguesQuerySnapshot")
        val leagueDocSnapshot1: QueryDocumentSnapshot = mockk("leagueDocSnapshot1")
        val leagueDocSnapshot2: QueryDocumentSnapshot = mockk("leagueDocSnapshot2")

        every { db.collection("leagues").whereIn("id", allLeagueIds.take(10)) } returns leaguesWhereInQuery
        every { leaguesWhereInQuery.get() } returns Tasks.forResult(leaguesQuerySnapshot)
        every { leaguesQuerySnapshot.documents } returns listOf(leagueDocSnapshot1, leagueDocSnapshot2)
        every { leagueDocSnapshot1.toObject(League::class.java) } returns league1
        every { leagueDocSnapshot2.toObject(League::class.java) } returns league2


        val countriesWhereInQuery: Query = mockk("countriesWhereInQuery")
        val countriesQuerySnapshot: QuerySnapshot = mockk("countriesQuerySnapshot")
        val countryDocSnapshot1: QueryDocumentSnapshot = mockk("countryDocSnapshot1")

        every { db.collection("countries").whereIn("id", allCountryIds.take(10)) } returns countriesWhereInQuery
        every { countriesWhereInQuery.get() } returns Tasks.forResult(countriesQuerySnapshot)
        every { countriesQuerySnapshot.documents } returns listOf(countryDocSnapshot1)
        every { countryDocSnapshot1.toObject(Country::class.java) } returns country1



        val result = repository.getFullMatchesByTeamAndDate(teamId, date)

        val expectedFullMatches = listOf(
            FullMatch(match1, team1, team2, league1, country1),
            FullMatch(match2, team3, team1, league2, country1)
        )
        assertEquals(expectedFullMatches, result)


        verify { matchesSubCollection.whereEqualTo("homeTeamId", teamId) }
        verify { matchesSubCollection.whereEqualTo("awayTeamId", teamId) }
        verify { teamsCollectionRef.whereIn("id", allTeamIds.take(10)) }
        verify { db.collection("leagues").whereIn("id", allLeagueIds.take(10)) }
        verify { db.collection("countries").whereIn("id", allCountryIds.take(10)) }
    }

    @Test
    fun `getFullMatchesByTeamAndDate handles Firestore errors during match fetching`() = runTest {
        val teamId = "TEAM_ID_MATCH_ERROR"
        val date = "2024-06-26"
        val expectedException = FirebaseFirestoreException("Match fetch error", FirebaseFirestoreException.Code.UNAVAILABLE)

        val dateDocRef: DocumentReference = mockk("dateDocRef_MatchError")
        val matchesSubCollection: CollectionReference = mockk("matchesSubCollection_MatchError")
        val homeMatchesQuery: Query = mockk("homeMatchesQuery_MatchError")
        val awayMatchesQuery: Query = mockk("awayMatchesQuery_MatchError")

        every { db.collection("matchDays").document(date) } returns dateDocRef
        every { dateDocRef.collection("matches") } returns matchesSubCollection


        every { matchesSubCollection.whereEqualTo("homeTeamId", teamId) } returns homeMatchesQuery
        every { homeMatchesQuery.get() } returns Tasks.forException(expectedException)


        every { matchesSubCollection.whereEqualTo("awayTeamId", teamId) } returns awayMatchesQuery
        every { awayMatchesQuery.get() } returns Tasks.forResult(mockk<QuerySnapshot> { every { documents } returns emptyList() })


        val error = runCatching {
            repository.getFullMatchesByTeamAndDate(teamId, date)
        }.exceptionOrNull()

        assertTrue(error is FirebaseFirestoreException)
        assertEquals(expectedException.message, error?.message)
        assertEquals(expectedException.code, (error as FirebaseFirestoreException).code)

        verify { matchesSubCollection.whereEqualTo("homeTeamId", teamId) }

        verify(exactly = 0) { teamsCollectionRef.whereIn(any<String>(), any()) }
    }


@Test
fun `saveUserBets successfully saves multiple bets`() = runTest {
    val userEmail = "test@example.com"
    val date = "2024-06-23"
    val league1 = League(id = "L1", name = "Serie A", logo = "logo1.png", countryId = "C1")
    val bets = listOf(
        BetSelection("M1", "Home1", "Away1", league1, "18:00", date, BetOption.ONE, null),
        BetSelection("M2", "Home2", "Away2", league1, "20:30", date, BetOption.X, null)
    )


    val userBetsDocRef: DocumentReference = mockk()
    val datesCollectionRef: CollectionReference = mockk()
    val dateDocRef: DocumentReference = mockk()
    val selectionsCollectionRef: CollectionReference = mockk()

    every { db.collection("bets").document(userEmail) } returns userBetsDocRef
    every { userBetsDocRef.collection("dates") } returns datesCollectionRef
    every { datesCollectionRef.document(date) } returns dateDocRef
    every { dateDocRef.collection("selections") } returns selectionsCollectionRef


    every { selectionsCollectionRef.document("M1") } returns mockk()
    every { selectionsCollectionRef.document("M2") } returns mockk()


    val mockBatch: WriteBatch = mockk()
    every { db.batch() } returns mockBatch
    every { mockBatch.set(any<DocumentReference>(), any<Map<String, Any>>()) } returns mockBatch

    val commitTask = mockk<Task<Void>>()
    every { commitTask.addOnSuccessListener(any()) } answers {
        val listener = firstArg<OnSuccessListener<Void>>()
        listener.onSuccess(null)
        commitTask
    }
    every { commitTask.addOnFailureListener(any()) } returns commitTask
    every { mockBatch.commit() } returns commitTask

    var onCompleteCalled = false
    repository.saveUserBets(userEmail, date, bets, onComplete = { onCompleteCalled = true })

    advanceUntilIdle()

    assertTrue(onCompleteCalled)
    verify(exactly = 2) { mockBatch.set(any<DocumentReference>(), any<Map<String, Any>>()) }
    verify { mockBatch.commit() }
}


    @Test
    fun `saveUserBets calls onError on commit failure`() = runTest {
        val userEmail = "test@example.com"
        val date = "2024-06-23"
        val league1 = League(id = "L1", name = "Serie A", logo = "logo1.png", countryId = "C1")
        val bets = listOf(
            BetSelection("M1", "Home1", "Away1", league1, "18:00", date, BetOption.ONE, null)
        )
        val expectedException = FirebaseFirestoreException("Failed to commit", FirebaseFirestoreException.Code.UNAVAILABLE)

        val userBetsDocRef: DocumentReference = mockk()
        val datesCollectionRef: CollectionReference = mockk()
        val dateDocRef: DocumentReference = mockk()
        val selectionsCollectionRef: CollectionReference = mockk()

        every { db.collection("bets").document(userEmail) } returns userBetsDocRef
        every { userBetsDocRef.collection("dates") } returns datesCollectionRef
        every { datesCollectionRef.document(date) } returns dateDocRef
        every { dateDocRef.collection("selections") } returns selectionsCollectionRef
        every { selectionsCollectionRef.document(bets[0].matchId) } returns mockk()


        val mockBatch: WriteBatch = mockk()
        every { db.batch() } returns mockBatch
        every { mockBatch.set(any<DocumentReference>(), any<Map<String, Any>>()) } returns mockBatch

        val commitTask = mockk<Task<Void>>()
        every { commitTask.addOnSuccessListener(any()) } returns commitTask
        every { commitTask.addOnFailureListener(any()) } answers {
            val listener = firstArg<OnFailureListener>()
            listener.onFailure(expectedException)
            commitTask
        }
        every { mockBatch.commit() } returns commitTask

        var onErrorCalled = false
        var caughtException: Exception? = null

        repository.saveUserBets(
            userEmail,
            date,
            bets,
            onError = { e ->
                onErrorCalled = true
                caughtException = e
            }
        )


        advanceUntilIdle()

        assertTrue(onErrorCalled)
        assertEquals(expectedException, caughtException)
        verify { mockBatch.set(any<DocumentReference>(), any<Map<String, Any>>()) }
        verify { mockBatch.commit() }
    }



   @Test
   fun `getUserBetsForDate returns list of BetSelection when data is complete`() = runTest {
       val userEmail = "test@example.com"
       val date = "2024-06-24"
       val leagueId = "L_TEST"
       val countryId = "C_TEST"
       val expectedLeague = League(id = leagueId, name = "Test League", logo = "logo.png", countryId = countryId)


       val betsCollection: CollectionReference = mockk()
       val userDoc: DocumentReference = mockk()
       val datesCollection: CollectionReference = mockk()
       val dateDoc: DocumentReference = mockk()
       val selectionsCollection: CollectionReference = mockk()
       val selectionsQuerySnapshot: QuerySnapshot = mockk()
       val betDocSnapshot1: QueryDocumentSnapshot = mockk()

       every { db.collection("bets") } returns betsCollection
       every { betsCollection.document(userEmail) } returns userDoc
       every { userDoc.collection("dates") } returns datesCollection
       every { datesCollection.document(date) } returns dateDoc
       every { dateDoc.collection("selections") } returns selectionsCollection
       every { selectionsCollection.get() } returns Tasks.forResult(selectionsQuerySnapshot)

       val betData1 = mapOf(
           "matchId" to "M_BET1",
           "homeTeam" to "TeamX",
           "awayTeam" to "TeamY",
           "leagueId" to leagueId,
           "leagueName" to expectedLeague.name,
           "time" to "15:30",
           "date" to date,
           "selected" to BetOption.ONE.name,
           "timestamp" to System.currentTimeMillis()
       )
       every { selectionsQuerySnapshot.documents } returns listOf(betDocSnapshot1)
       every { betDocSnapshot1.data } returns betData1


       val leagueCollection: CollectionReference = mockk()
       val leagueQuery: Query = mockk()
       val leagueQuerySnapshot: QuerySnapshot = mockk()
       val leagueDocSnapshot: QueryDocumentSnapshot = mockk()

       every { db.collection("leagues") } returns leagueCollection
       every { leagueCollection.whereEqualTo("id", leagueId) } returns leagueQuery
       every { leagueQuery.get() } returns Tasks.forResult(leagueQuerySnapshot)


       val leagueDocsList = listOf(leagueDocSnapshot)
       every { leagueQuerySnapshot.documents } returns leagueDocsList
       every { leagueQuerySnapshot.iterator() } returns leagueDocsList.iterator() as MutableIterator<QueryDocumentSnapshot?>
       every { leagueQuerySnapshot.isEmpty } returns false
       every { leagueDocSnapshot.toObject(League::class.java) } returns expectedLeague

       val result = repository.getUserBetsForDate(userEmail, date)

       assertEquals(1, result.size)
       val bet = result.first()
       assertEquals("M_BET1", bet.matchId)
       assertEquals("TeamX", bet.homeTeam)
       assertEquals("TeamY", bet.awayTeam)
       assertEquals(expectedLeague, bet.league)
       assertEquals(BetOption.ONE, bet.selected)

       verify { selectionsCollection.get() }
       verify { leagueCollection.whereEqualTo("id", leagueId) }
   }

    @Test
    fun `getUserBetsForDate handles Firestore error during bet fetching`() = runTest {
        val userEmail = "test@example.com"
        val date = "2024-06-24"
        val expectedException = FirebaseFirestoreException("Bet fetch failed", FirebaseFirestoreException.Code.UNAVAILABLE)

        val betsCollection: CollectionReference = mockk("betsCollection")
        val userDoc: DocumentReference = mockk("userDoc")
        val datesCollection: CollectionReference = mockk("datesCollection")
        val dateDoc: DocumentReference = mockk("dateDoc")
        val selectionsCollection: CollectionReference = mockk("selectionsCollection")

        every { db.collection("bets") } returns betsCollection
        every { betsCollection.document(userEmail) } returns userDoc
        every { userDoc.collection("dates") } returns datesCollection
        every { datesCollection.document(date) } returns dateDoc
        every { dateDoc.collection("selections") } returns selectionsCollection
        every { selectionsCollection.get() } returns Tasks.forException(expectedException)

        val error = runCatching {
            repository.getUserBetsForDate(userEmail, date)
        }.exceptionOrNull()

        assertTrue(error is FirebaseFirestoreException)
        assertEquals(expectedException.message, error?.message)
        assertEquals(expectedException.code, (error as FirebaseFirestoreException).code)

        verify { selectionsCollection.get() }
        verify(exactly = 0) { db.collection("leagues").whereEqualTo(any<String>(), any<String>()) }
    }



}



