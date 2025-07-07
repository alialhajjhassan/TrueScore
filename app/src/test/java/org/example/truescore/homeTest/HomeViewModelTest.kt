package org.example.truescore.homeTest


import org.example.truescore.data.model.Country
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.League
import org.example.truescore.data.model.Match
import org.example.truescore.data.model.Team
import org.example.truescore.data.repository.MatchRepository
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.home.HomeViewModel
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for [HomeViewModel].
 *
 * This test suite verifies the behavior of [HomeViewModel], which manages the UI state related
 * to countries, leagues, matches, and user bets in the TrueScore application.
 *
 * The tests ensure the ViewModel correctly interacts with the [MatchRepository] to load data
 * and updates its internal state flows ([MatchUiState]) for countries, leagues, and matches.
 * They also test bet selection, confirmation, and retrieval of user bets.
 *
 * MockK is used to mock repository methods, and Kotlin Coroutine Test utilities
 * ([StandardTestDispatcher], [TestScope]) ensure proper handling of asynchronous flows and
 * suspend functions.
 *
 * Key tested scenarios include:
 * - Loading leagues by country, emitting Loading, Success, or Error states.
 * - Loading countries and auto-selecting the first country if none selected.
 * - Selecting countries and triggering appropriate state updates.
 * - Loading matches for leagues on specific dates with independent handling for multiple leagues.
 * - Managing bet selections (add, update, remove) and handling different dates.
 * - Confirming bets: grouping by date, saving via repository, clearing selections,
 *   and tracking already placed bets.
 * - Loading user bets for specific dates and handling success or failure gracefully.
 * - Clearing match states for specific leagues.
 *
 * Lifecycle methods [setUp] and [tearDown] set/reset the main dispatcher for test isolation.
 *
 * All tests launch coroutines within [TestScope] and use [advanceUntilIdle] to progress test execution.
 */

@OptIn(ExperimentalCoroutinesApi::class)
class MatchViewModelTest {

    private lateinit var viewModel: HomeViewModel
    private val repository: MatchRepository = mockk()
    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    val userEmail = "user@test.com"
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HomeViewModel(repository,userEmail)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadLeaguesForCountry should emit Loading then Success when repository returns leagues`() = testScope.runTest {

        val countryId = "1"
        val mockLeagues = listOf(
            League(id = "101", name = "Premier League", logo = "", countryId = countryId),
            League(id = "102", name = "Championship", logo = "", countryId = countryId)
        )

        coEvery { repository.getLeaguesByCountry(countryId) } returns flowOf(mockLeagues)


        viewModel.loadLeaguesForCountry(countryId)


        val states = mutableListOf<MatchUiState<List<League>>>()
        val job = launch {
            viewModel.leagueState.collect { states.add(it) }
        }

        advanceUntilIdle()

        assertEquals(2, states.size)
        assertTrue(states[0] is MatchUiState.Loading)
        assertTrue(states[1] is MatchUiState.Success)
        assertEquals(mockLeagues, (states[1] as MatchUiState.Success).data)

        job.cancel()
    }

    @Test
    fun `loadLeaguesForCountry should emit Loading then Error when repository throws exception`() = testScope.runTest {

        val countryId = "1"
        val errorMessage = "Network error"
        coEvery { repository.getLeaguesByCountry(countryId) } returns flow {
            throw Exception(errorMessage)
        }

        viewModel.loadLeaguesForCountry(countryId)


        val states = mutableListOf<MatchUiState<List<League>>>()
        val job = launch {
            viewModel.leagueState.collect { states.add(it) }
        }

        advanceUntilIdle()

        assertEquals(2, states.size)
        assertTrue(states[0] is MatchUiState.Loading)
        assertTrue(states[1] is MatchUiState.Error)
        assertEquals(errorMessage, (states[1] as MatchUiState.Error).message)

        job.cancel()
    }



    @Test
    fun `loadCountries should emit Loading then Success when repository succeeds`() = testScope.runTest {
        val mockCountries = listOf(
            Country(id = "1", name = "England", logo = ""),
            Country(id = "2", name = "Spain", logo = "")
        )
        coEvery { repository.getCountries() } returns flowOf(mockCountries)
        viewModel.loadCountries()
        val states = mutableListOf<MatchUiState<List<Country>>>()

        val job = launch {
            viewModel.countryState.collect { states.add(it) }
        }

        advanceUntilIdle()

        assertEquals(2, states.size)
        assertTrue(states[0] is MatchUiState.Loading)
        assertTrue(states[1] is MatchUiState.Success)
        assertEquals(mockCountries, (states[1] as MatchUiState.Success).data)

        job.cancel()
    }

    @Test
    fun `loadCountries should select first country if none is selected`() = testScope.runTest {

        val mockCountries = listOf(
            Country (id = "1", name = "England", logo = ""),
            Country(id = "2", name = "Spain", logo = "")
        )

        coEvery { repository.getCountries() } returns flowOf(mockCountries)
        assertNull(viewModel.selectedCountryId.value)


        viewModel.loadCountries()
        advanceUntilIdle()


        assertEquals("1", viewModel.selectedCountryId.value)
    }

    @Test
    fun `loadCountries should emit Error when repository fails`() = testScope.runTest {
        val errorMessage = "Failed to load"
        coEvery { repository.getCountries() } returns flow {
            throw Exception(errorMessage)
        }
        viewModel.loadCountries()
        advanceUntilIdle()
        val state = viewModel.countryState.value
        assertTrue(state is MatchUiState.Error)
        assertEquals(errorMessage, state.message)
    }
    @Test
    fun `loadCountries should not select country when list is empty`() = testScope.runTest {
        coEvery { repository.getCountries() } returns flowOf(emptyList())
        assertNull(viewModel.selectedCountryId.value)
        viewModel.loadCountries()
        advanceUntilIdle()
        assertNull(viewModel.selectedCountryId.value)
    }

    @Test
    fun `selectCountry should update selectedCountryId when different from current`() = testScope.runTest {
        val newCountryId = "2"
        viewModel.selectCountry("1")

        coEvery { repository.getLeaguesByCountry(any()) } returns flowOf(emptyList())

        viewModel.selectCountry(newCountryId)
        advanceUntilIdle()

        assertEquals(newCountryId, viewModel.selectedCountryId.value)
    }

    @Test
    fun `selectCountry should not update selectedCountryId when same as current`() = testScope.runTest {
        val countryId = "1"
        viewModel.selectCountry(countryId)

        viewModel.selectCountry(countryId)
        advanceUntilIdle()

        assertEquals(countryId, viewModel.selectedCountryId.value)
        coVerify(exactly = 1) { repository.getLeaguesByCountry(any()) }
    }



    @Test
    fun `loadMatchesForLeague should update state with Loading then Success`() = testScope.runTest {

        val countryId = "1"
        val leagueId = "101"
        val date = "2023-10-01"

        val mockMatches = listOf(
            createMockFullMatch(countryId, leagueId, "match1"),
            createMockFullMatch(countryId, leagueId, "match2")
        )

        coEvery { repository.getMatchesByLeagueAndDate(countryId, leagueId, date) } returns flowOf(mockMatches)

        val states = mutableListOf<Map<String, MatchUiState<List<FullMatch>>>>()
        val job = launch {
            viewModel.matchStateMap
                .drop(1)
                .collect { states.add(it) }
        }

        viewModel.loadMatchesForLeague(countryId, leagueId, date)
        advanceUntilIdle()

        assertEquals(2, states.size)

        assertEquals(1, states[0].size)
        assertTrue(states[0][leagueId] is MatchUiState.Loading)

        assertEquals(1, states[1].size)
        assertTrue(states[1][leagueId] is MatchUiState.Success)
        assertEquals(mockMatches, (states[1][leagueId] as MatchUiState.Success).data)

        job.cancel()
    }

    @Test
    fun `loadMatchesForLeague should handle multiple leagues independently`() = testScope.runTest {

        val countryId = "1"
        val league1 = "101"
        val league2 = "102"
        val date = "2023-10-01"

        val mockMatches1 = listOf(createMockFullMatch(countryId, league1, "match1"))
        val mockMatches2 = listOf(createMockFullMatch(countryId, league2, "match2"))

        coEvery { repository.getMatchesByLeagueAndDate(countryId, league1, date) } returns flowOf(mockMatches1)
        coEvery { repository.getMatchesByLeagueAndDate(countryId, league2, date) } returns flowOf(mockMatches2)


        val states = mutableListOf<Map<String, MatchUiState<List<FullMatch>>>>()
        val job = launch {
            viewModel.matchStateMap.collect { states.add(it) }
        }


        viewModel.loadMatchesForLeague(countryId, league1, date)
        viewModel.loadMatchesForLeague(countryId, league2, date)
        advanceUntilIdle()


        val finalState = states.last()
        assertEquals(2, finalState.size)
        assertTrue(finalState[league1] is MatchUiState.Success)
        assertTrue(finalState[league2] is MatchUiState.Success)

        job.cancel()
    }

    @Test
    fun `loadMatchesForLeague should update state with Error when repository fails`() = testScope.runTest {

        val countryId = "1"
        val leagueId = "101"
        val date = "2023-10-01"
        val errorMessage = "Network error"

        coEvery { repository.getMatchesByLeagueAndDate(countryId, leagueId, date) } returns flow {
            throw Exception(errorMessage)
        }


        val states = mutableListOf<Map<String, MatchUiState<List<FullMatch>>>>()
        val job = launch {
            viewModel.matchStateMap
                .drop(1) // Skip initial empty state
                .collect { states.add(it) }
        }


        viewModel.loadMatchesForLeague(countryId, leagueId, date)
        advanceUntilIdle()


        assertEquals(2, states.size)
        assertTrue(states[0][leagueId] is MatchUiState.Loading)
        assertTrue(states[1][leagueId] is MatchUiState.Error)
        assertEquals(errorMessage, (states[1][leagueId] as MatchUiState.Error).message)

        job.cancel()
    }



    @Test
    fun `toggleBetSelection should add new selection when none exists`() = testScope.runTest {

        val match = createMockFullMatch("1", "101", "match1")
        val date = "2023-10-01"
        val betOption = BetOption.ONE

        viewModel.toggleBetSelection(match, betOption, date)
        advanceUntilIdle()

        val selections = viewModel.betSelections.value
        assertEquals(1, selections.size)
        assertEquals("match1", selections[0].matchId)
        assertEquals(betOption, selections[0].selected)
        assertEquals(date, selections[0].date)
    }

    @Test
    fun `toggleBetSelection should update existing selection when different option chosen`() = testScope.runTest {
        val match = createMockFullMatch("1", "101", "match1")
        val date = "2023-10-01"

        viewModel.toggleBetSelection(match, BetOption.ONE, date)
        advanceUntilIdle()

        viewModel.toggleBetSelection(match, BetOption.TWO, date)
        advanceUntilIdle()

        val selections = viewModel.betSelections.value
        assertEquals(1, selections.size)
        assertEquals(BetOption.TWO, selections[0].selected)
    }

    @Test
    fun `toggleBetSelection should remove selection when same option chosen`() = testScope.runTest {
        val match = createMockFullMatch("1", "101", "match1")
        val date = "2023-10-01"

        viewModel.toggleBetSelection(match, BetOption.ONE, date)
        advanceUntilIdle()

        viewModel.toggleBetSelection(match, BetOption.ONE, date)
        advanceUntilIdle()

        val selections = viewModel.betSelections.value
        assertTrue(selections.isEmpty())
    }

    @Test
    fun `toggleBetSelection should handle different dates for same match`() = testScope.runTest {

        val match = createMockFullMatch("1", "101", "match1")
        val date1 = "2023-10-01"
        val date2 = "2023-10-02"

        viewModel.toggleBetSelection(match, BetOption.ONE, date1)
        viewModel.toggleBetSelection(match, BetOption.TWO, date2)
        advanceUntilIdle()

        val selections = viewModel.betSelections.value
        assertEquals(2, selections.size)
        assertEquals(date1, selections.find { it.date == date1 }?.date)
        assertEquals(date2, selections.find { it.date == date2 }?.date)
    }


    @Test
    fun `confirmBets should do nothing when no bets are selected`() = testScope.runTest {
        assertTrue(viewModel.betSelections.value.isEmpty())

        viewModel.confirmBets()
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.saveUserBets(any(), any(), any(), any(), any()) }
        assertTrue(viewModel.alreadyBetMatchIds.value.isEmpty())
    }

    @Test
    fun `confirmBets should save bets grouped by date and clear selections`() = testScope.runTest {
        val match1 = createMockFullMatch("1", "101", "match1")
        val match2 = createMockFullMatch("1", "101", "match2")
        val date1 = "2023-10-01"
        val date2 = "2023-10-02"


        viewModel.toggleBetSelection(match1, BetOption.ONE, date1)
        viewModel.toggleBetSelection(match2, BetOption.X, date1)
        viewModel.toggleBetSelection(match1, BetOption.TWO, date2)
        advanceUntilIdle()


        coEvery { repository.saveUserBets(any(), any(), any(), any(), any()) } answers {
            val onComplete = arg<() -> Unit>(3)
            onComplete()
        }


        viewModel.confirmBets()
        advanceUntilIdle()


        coVerify(exactly = 2) { repository.saveUserBets(eq(userEmail), any(), any(), any(), any()) }
        coVerify { repository.saveUserBets(eq(userEmail), eq(date1), any(), any(), any()) }
        coVerify { repository.saveUserBets(eq(userEmail), eq(date2), any(), any(), any()) }


        assertEquals(setOf("match1", "match2"), viewModel.alreadyBetMatchIds.value)
        assertTrue(viewModel.betSelections.value.isEmpty())
    }


    @Test
    fun `confirmBets should update alreadyBetMatchIds correctly`() = testScope.runTest {

        val match1 = createMockFullMatch("1", "101", "match1")
        val match2 = createMockFullMatch("1", "101", "match2")
        val date = "2023-10-01"

        viewModel.toggleBetSelection(match1, BetOption.ONE, date)
        viewModel.toggleBetSelection(match2, BetOption.X, date)
        advanceUntilIdle()

        coEvery { repository.saveUserBets(any(), any(), any(), any(), any()) } answers {
            arg<() -> Unit>(3)()
        }


        viewModel.confirmBets()
        advanceUntilIdle()


        assertEquals(setOf("match1", "match2"), viewModel.alreadyBetMatchIds.value)
    }

    @Test
    fun `loadUserBets should update alreadyPlacedBets when repository succeeds`() = testScope.runTest {

        val date = LocalDate.of(2023, 10, 1)
        val mockBets = listOf(
            createMockBetSelection("match1", "TeamA", "TeamB", "2023-10-01", BetOption.ONE),
            createMockBetSelection("match2", "TeamC", "TeamD", "2023-10-01", BetOption.X)
        )

        coEvery { repository.getUserBetsForDate(userEmail, date.toString()) } returns mockBets


        viewModel.loadUserBets(date)
        advanceUntilIdle()


        assertEquals(mockBets, viewModel.alreadyPlacedBets.value)
    }

    @Test
    fun `loadUserBets should handle empty bets list`() = testScope.runTest {
        val date = LocalDate.of(2023, 10, 1)

        coEvery { repository.getUserBetsForDate(userEmail, date.toString()) } returns emptyList()


        viewModel.loadUserBets(date)
        advanceUntilIdle()


        assertTrue(viewModel.alreadyPlacedBets.value.isEmpty())
    }

    @Test
    fun `loadUserBets should not update state when repository throws exception`() = testScope.runTest {
        val date = LocalDate.of(2023, 10, 1)

        coEvery { repository.getUserBetsForDate(userEmail, date.toString()) } throws RuntimeException("Network error")

        viewModel.loadUserBets(date)
        advanceUntilIdle()

        assertTrue(viewModel.alreadyPlacedBets.value.isEmpty())
    }





    @Test
    fun `clearMatchState should remove state for given leagueId`() = testScope.runTest {

        val leagueId = "101"
        val countryId = "1"
        val mockMatches = listOf(createMockFullMatch(countryId, leagueId, "match1"))
        val initialMap = mapOf(
            leagueId to MatchUiState.Success(mockMatches),
            "otherLeague" to MatchUiState.Loading
        )


        val matchStateMapField = HomeViewModel::class.java.getDeclaredField("_matchStateMap")
        matchStateMapField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val stateFlow = matchStateMapField.get(viewModel) as MutableStateFlow<Map<String, MatchUiState<List<FullMatch>>>>
        stateFlow.value = initialMap


        viewModel.clearMatchState(leagueId)
        advanceUntilIdle()


        val currentState = viewModel.matchStateMap.value
        assertFalse(currentState.containsKey(leagueId))
        assertTrue(currentState.containsKey("otherLeague"))
    }


}

private fun createMockFullMatch(countryId: String, leagueId: String, matchId: String): FullMatch {
    return FullMatch(
        match = Match(
            id = matchId,
            homeTeamId = "home$matchId",
            awayTeamId = "away$matchId",
            leagueId = leagueId,
            countryId = countryId
        ),
        homeTeam = Team(id = "home$matchId", teamName = "Home Team $matchId"),
        awayTeam = Team(id = "away$matchId", teamName = "Away Team $matchId"),
        league = League(id = leagueId, name = "League $leagueId", countryId = countryId),
        country = Country(id = countryId, name = "Country $countryId")
    )


}

private fun createMockBetSelection(
    matchId: String,
    homeTeam: String,
    awayTeam: String,
    date: String,
    selected: BetOption
): BetSelection {
    return BetSelection(
        matchId = matchId,
        homeTeam = homeTeam,
        awayTeam = awayTeam,
        league = League(id = "1", name = "Test League", countryId = "1"),
        time = "15:00",
        date = date,
        selected = selected
    )
}


