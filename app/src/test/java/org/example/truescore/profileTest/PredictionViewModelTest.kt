
package org.example.truescore.profileTest

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.auth.FirebaseAuth
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.mockkStatic
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.truescore.data.model.BetOption
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.prediction.PredictionViewModel
import org.example.truescore.ui.profile.model.MatchPrediction
import org.example.truescore.ui.profile.model.MatchPredictionInfo
import org.example.truescore.ui.profile.repository.ProfileRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

/**
 * Unit tests for [PredictionViewModel].
 *
 * Verifies the behavior of loading grouped match predictions and how
 * the ViewModel handles success and error scenarios.
 *
 * Tests included:
 * - `loadGroupedPredictions should handle errors and update state accordingly`:
 *   Ensures that when the repository throws an exception, the ViewModel updates
 *   its state to [MatchUiState.Error] with the correct message.
 *
 * - `loadGroupedPredictions should update state with grouped predictions`:
 *   Checks that the ViewModel correctly groups predictions by league and updates
 *   its state to [MatchUiState.Success] containing the grouped data.
 */
@ExperimentalCoroutinesApi
class PredictionViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: PredictionViewModel
    private val repository = mockk<ProfileRepository>()
    private val testEmail = "test@example.com"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        clearAllMocks()

        mockkStatic(FirebaseAuth::class)

        viewModel = PredictionViewModel(repository,testEmail)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }


    @Test
    fun `loadGroupedPredictions should handle errors and update state accordingly`() = runTest {
        val date = "2023-10-20"
        val errorMessage = "Network error"

        coEvery { repository.getPredictions(date, testEmail) } returns flow { throw Exception(errorMessage) }
        viewModel.loadGroupedPredictions(date)

        val state = viewModel.groupedPredictions.value
        assert(state is MatchUiState.Error)
        assertEquals(errorMessage, (state as MatchUiState.Error).message)
    }

    @Test
    fun `loadGroupedPredictions should update state with grouped predictions`() = runTest {
        val date = "2023-10-20"
        val predictions = listOf(
            MatchPrediction("Team A", "Team B", "serie_a", "Serie A", MatchPredictionInfo("1", "1", "0", "finished", "home"), BetOption.ONE, "15:00", "home"),
            MatchPrediction("Team C", "Team D", "serie_a", "Serie A", MatchPredictionInfo("2", "0", "0", "finished", "draw"), BetOption.X, "18:00", "draw"),
            MatchPrediction("Team E", "Team F", "premier_league", "Premier League", MatchPredictionInfo("3", "2", "1", "finished", "home"), BetOption.TWO, "20:00", "home")
        )

        coEvery { repository.getPredictions(date, testEmail) } returns flowOf(predictions)

        viewModel.loadGroupedPredictions(date)

        val state = viewModel.groupedPredictions.value
        assertTrue(state is MatchUiState.Success)

        val grouped = (state as MatchUiState.Success).data
        assertEquals(2, grouped.size)

        val serieA = grouped.find { it.leagueId == "serie_a" }
        val premier = grouped.find { it.leagueId == "premier_league" }

        assertEquals(2, serieA?.predictions?.size)
        assertEquals(1, premier?.predictions?.size)
    }
    
}