package org.example.truescore.favouriteTest


import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.spyk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.Country
import org.example.truescore.data.model.FullMatch
import org.example.truescore.data.model.League
import org.example.truescore.data.model.Match
import org.example.truescore.data.model.Team
import org.example.truescore.data.repository.MatchRepository
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.favourites.FavouriteRepository
import org.example.truescore.ui.favourites.FavouriteViewModel
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals


/**
 * Unit tests for [FavouriteViewModel].
 *
 * This test suite ensures the correct behavior of the ViewModel responsible for managing
 * user's favourite teams and match data in the application. It verifies that the ViewModel
 * properly interacts with [FavouriteRepository] and [MatchRepository], and updates its state
 * accordingly based on user actions or repository results.
 *
 * The tests use MockK to mock repository behavior and Kotlin Coroutine Test utilities to
 * execute asynchronous code in a controlled and deterministic way.
 *
 * Covered scenarios:
 * - Updating the search query used for filtering teams.
 * - Toggling a team as a favourite and ensuring the favourites list is refreshed.
 * - Retrieving full match data by team and date, including success and failure paths.
 * - Loading user bets for a specific date and validating proper state update.
 * - Observing the flow of favourite teams and handling updates to the UI state accordingly.
 * - Handling exceptions thrown by repositories and mapping them to appropriate error UI states.
 *
 * All asynchronous flows and suspend functions are tested using a [StandardTestDispatcher],
 * with lifecycle methods properly setting/resetting the main dispatcher for isolation.
 */

@OptIn(ExperimentalCoroutinesApi::class)
class FavouriteViewModelTest {

    private lateinit var matchRepository: MatchRepository
    private lateinit var favouriteRepository: FavouriteRepository
    private lateinit var viewModel: FavouriteViewModel

    private val testDispatcher = StandardTestDispatcher()
    private val userEmail = "user@example.com"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        matchRepository = mockk(relaxed = true)
        favouriteRepository = mockk(relaxed = true)


        coEvery { favouriteRepository.getFavouriteTeamsFlow(userEmail) } returns flowOf(emptyList())

        viewModel = FavouriteViewModel(favouriteRepository, matchRepository, userEmail)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updateSearchQuery updates searchQuery state`() = runTest {
        val query = "new search"

        viewModel.updateSearchQuery(query)

        assertEquals(query, viewModel.searchQuery.value)
    }

    @Test
    fun `toggleFavourite calls repo and refreshFavourites`() = runTest {
        val teamId = "team123"


        coEvery { favouriteRepository.toggleFavourite(userEmail, teamId) } returns Unit

        val spyViewModel = spyk(viewModel)

        coEvery { spyViewModel.refreshFavourites() } returns Unit

        spyViewModel.toggleFavourite(teamId)

        advanceUntilIdle()

        coVerify { favouriteRepository.toggleFavourite(userEmail, teamId) }

        coVerify { spyViewModel.refreshFavourites() }
    }



    @Test
    fun `getFullMatchesByTeamAndDateFlow should call repository and update state`() = runTest {
        val teamId = "team1"
        val date = "2024-01-01"

        val fakeMatch = Match(
            id = "m1",
            homeTeamId = "t1",
            awayTeamId = "t2",
            leagueId = "l1",
            countryId = "c1"
        )
        val fakeFullMatch = FullMatch(
            match = fakeMatch,
            homeTeam = Team(id = "t1", teamName = "Home", abbreviatedName = "H", teamIcon = ""),
            awayTeam = Team(id = "t2", teamName = "Away", abbreviatedName = "A", teamIcon = ""),
            league = League(id = "l1", name = "League", logo = "", countryId = "c1"),
            country = Country(id = "c1", name = "Country", logo = "")
        )

        coEvery { matchRepository.getFullMatchesByTeamAndDate(teamId, date) } returns listOf(
            fakeFullMatch
        )


        viewModel.getFullMatchesByTeamAndDateFlow(teamId, date)

        advanceUntilIdle()


        val state = viewModel.fullMatches.value
        assert(state is MatchUiState.Success)
        assertEquals(listOf(fakeFullMatch), (state as MatchUiState.Success).data)
        assertEquals(1, state.data.size)
        assertEquals("m1", state.data.first().match.id)
    }

    @Test
    fun `getFullMatchesByTeamAndDateFlow emits Error on exception`() = runTest {
        val teamId = "team1"
        val date = "2024-01-01"

        coEvery {
            matchRepository.getFullMatchesByTeamAndDate(
                teamId,
                date
            )
        } throws RuntimeException("Network error")




        viewModel.getFullMatchesByTeamAndDateFlow(teamId, date)
        advanceUntilIdle()

        val states = viewModel.fullMatches.value
        assert(states is MatchUiState.Error)
        assertEquals("Network error", (states as MatchUiState.Error).message)


    }

    @Test
    fun `loadUserBets updates _alreadyPlacedBets with repository results`() = runTest {
        val date = LocalDate.of(2024, 6, 21)

        val fakeLeague = League(id = "l1", name = "League 1", logo = "", countryId = "c1")
        val fakeBet = BetSelection(
            matchId = "match1",
            homeTeam = "Team A",
            awayTeam = "Team B",
            league = fakeLeague,
            time = "20:00",
            date = date.toString(),
            selected = BetOption.ONE,
            result = null
        )

        coEvery { matchRepository.getUserBetsForDate(userEmail, date.toString()) } returns listOf(
            fakeBet
        )



        viewModel.loadUserBets(date)
        advanceUntilIdle()

        assertEquals(listOf(fakeBet), viewModel.alreadyPlacedBets.value)
    }


    @Test
    fun `refreshFavourites updates _favourites state with Success`() = runTest {
        val fakeTeams = listOf(
            Team(id = "t1", teamName = "Team 1", abbreviatedName = "T1", teamIcon = ""),
            Team(id = "t2", teamName = "Team 2", abbreviatedName = "T2", teamIcon = "")
        )


        val flow = flowOf(fakeTeams)

        coEvery { favouriteRepository.getFavouriteTeamsFlow(userEmail) } returns flow


        viewModel.refreshFavourites()


        advanceUntilIdle()


        val state = viewModel.favourites.value
        assert(state is MatchUiState.Success)
        assertEquals(fakeTeams, (state as MatchUiState.Success).data)
    }

    @Test
    fun `refreshFavourites updates state with Error on exception`() = runTest {
        val errorMsg = "Network failure"

        coEvery { favouriteRepository.getFavouriteTeamsFlow(userEmail) } throws RuntimeException(errorMsg)

        viewModel.refreshFavourites()

        advanceUntilIdle()

        val state = viewModel.favourites.value

        assert(state is MatchUiState.Error)
        assertEquals(errorMsg, (state as MatchUiState.Error).message)

    }
}