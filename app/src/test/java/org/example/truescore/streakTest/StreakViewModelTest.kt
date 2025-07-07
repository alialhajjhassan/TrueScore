package org.example.truescore.streakTest


import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.*
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.streak.StreakData
import org.example.truescore.ui.streak.StreakRepository
import org.example.truescore.ui.streak.StreakViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Unit tests for [StreakViewModel].
 *
 * Verifies that the ViewModel correctly updates its [uiState] based on data emitted from
 * [StreakRepository]'s flow or errors thrown by it.
 *
 * Uses [UnconfinedTestDispatcher] to control coroutine execution and MockK for mocking the repository.
 *
 * Tests included:
 * - `startListeningToStreak should update uiState with Success when data is emitted`:
 *   Ensures that when the repository emits valid [StreakData], the UI state is updated to [MatchUiState.Success].
 *
 * - `startListeningToStreak should update uiState with Error when flow throws exception`:
 *   Confirms that when the repository flow throws an exception, the UI state is updated to [MatchUiState.Error].
 *
 * - `initial uiState should be Loading`:
 *   Checks that the initial state of the UI is [MatchUiState.Loading].
 */
@ExperimentalCoroutinesApi
class StreakViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: StreakViewModel
    private val mockRepository: StreakRepository = mockk(relaxed = true)
    private val testDispatcher = UnconfinedTestDispatcher()
    private val testEmail = "test@example.com"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        clearAllMocks()
        viewModel = StreakViewModel(mockRepository, testEmail)
    }

    @Test
    fun `startListeningToStreak should update uiState with Success when data is emitted`() = runTest {
        val expectedStreakData = StreakData(
            winningStreak = 5,
            bestWinningStreak = 10,
            bestDate = "2024-01-01",
            totalMatchesBet = 50,
            winningBets = 30
        )
        coEvery { mockRepository.getStreaksFlow(testEmail) } returns flowOf(expectedStreakData)
        val job = launch(testDispatcher) {
            viewModel.uiState.collect()
        }

        viewModel.startListeningToStreak()
        testDispatcher.scheduler.runCurrent()
        assertEquals(MatchUiState.Success(expectedStreakData), viewModel.uiState.value)
        job.cancel()
    }


    @Test
    fun `startListeningToStreak should update uiState with Error when flow throws exception`() = runTest {
        val errorMessage = "Firestore read error"
        val expectedException = RuntimeException(errorMessage)
        coEvery { mockRepository.getStreaksFlow(testEmail) } returns flow { throw expectedException }
        val job = launch(testDispatcher) {
            viewModel.uiState.collect()
        }
        viewModel.startListeningToStreak()

        testDispatcher.scheduler.runCurrent()
        assertEquals(MatchUiState.Error(errorMessage), viewModel.uiState.value)
        job.cancel()
    }

    @Test
    fun `initial uiState should be Loading`() = runTest {
        assertEquals(MatchUiState.Loading, viewModel.uiState.value)
    }
}