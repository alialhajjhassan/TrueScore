package org.example.truescore.profileTest

import android.app.Application
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.truescore.R
import org.example.truescore.ui.profile.repository.ProfileRepository
import org.example.truescore.ui.profile.viewModel.ProfileViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

/**
 * Unit tests for [ProfileViewModel].
 *
 * These tests verify that the ViewModel correctly interacts with the
 * [ProfileRepository] and updates the UI state accordingly.
 *
 * Test scenarios include:
 * - Initialization loads username from the repository and formats greeting.
 * - Updating username calls repository and updates greeting state.
 * - Loading username refreshes the state with a greeting message.
 * - Falling back to user display name when repository returns null username.
 *
 * Uses [InstantTaskExecutorRule] to execute LiveData synchronously
 * and [UnconfinedTestDispatcher] for coroutine context.
 */
@ExperimentalCoroutinesApi
class ProfileViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()
    private val testDispatcher = UnconfinedTestDispatcher()
    private val repository = mockk<ProfileRepository>()
    lateinit var application: Application
    private val testEmail = "test@example.com"
    private val testDisplayName = "Test User"
    private val username = "testuser"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        application = mockk(relaxed = true)
        clearAllMocks()


    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }


    @Test
    fun `init should load username from repository`() = runTest {
        coEvery { repository.loadUsername(testEmail) } returns username
        every { application.getString(R.string.greeting, any()) } answers {
            val formatArgs = args[1] as Array<*>
            val name = formatArgs.firstOrNull() as? String ?: "Unknown"
            "Hello $name"
        }

        val viewModel = ProfileViewModel(application, repository,testEmail,testDisplayName)

        assertEquals("Hello $username", viewModel.currentUsername.value)
        coVerify { repository.loadUsername(testEmail) }
    }


    @Test
    fun `updateUsername should call repository and update state`() = runTest {
        val expectedUsername = "Ciao testuser"
        coEvery { repository.updateUsername(testEmail, username) } returns Unit
        coEvery { repository.loadUsername(testEmail) } returns null
        every { application.getString(R.string.greeting, username) } returns "Ciao $username"
        val viewModel = ProfileViewModel(application, repository, testEmail, testDisplayName)
        viewModel.updateUsername(username)

        coVerify { repository.updateUsername(testEmail, username) }
        assertEquals(expectedUsername, viewModel.currentUsername.value)
    }


    @Test
    fun `loadUsername should update state with username`() = runTest {

        coEvery { repository.loadUsername(testEmail) } returns username
        every { application.getString(R.string.greeting, any()) } answers {
            val formatArgs = args[1] as Array<*>
            val name = formatArgs.firstOrNull() as? String ?: "Unknown"
            "Hello $name"
        }
        val viewModel = ProfileViewModel(application, repository,testEmail,testDisplayName)
        viewModel.loadUsername()

        coVerify { repository.loadUsername(testEmail) }
        assertEquals("Hello $username", viewModel.currentUsername.value)
    }

    @Test
    fun `loadUsername should display userDisplayName when username from repository is null`() = runTest {

        coEvery { repository.loadUsername(testEmail) } returns null
        every { application.getString(R.string.greeting, any()) } answers {
            val formatArgs = args[1] as Array<*>
            val name = formatArgs.firstOrNull() as? String ?: "Unknown"
            "Hello $name"
        }
        val viewModel = ProfileViewModel(application, repository,testEmail,testDisplayName)
        viewModel.loadUsername()
        advanceUntilIdle()

        assertEquals("Hello $testDisplayName", viewModel.currentUsername.value)
    }

}