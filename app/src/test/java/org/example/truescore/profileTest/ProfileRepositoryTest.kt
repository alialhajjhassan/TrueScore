package org.example.truescore.profileTest

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.profile.model.UserAuth
import org.example.truescore.ui.profile.repository.CloudProfileRepository
import org.example.truescore.ui.profile.repository.LocalProfileRepository
import org.example.truescore.ui.profile.repository.ProfileRepository
import org.junit.Before
import org.junit.Test


/**
 * Unit tests for [ProfileRepository].
 *
 * Tests interactions between local and cloud profile repositories,
 * ensuring correct data retrieval and updates across both sources.
 *
 * Test cases:
 * - `loadUsername should return cloud username when available`:
 *   Verifies that when the cloud repository provides a username, it is returned,
 *   and the local repository is updated accordingly.
 *
 * - `loadUsername should return local username when cloud fails`:
 *   Ensures that if fetching username from cloud fails, the local repository
 *   username is returned instead.
 *
 * - `updateUsername should update both repositories`:
 *   Confirms that updating the username triggers updates in both
 *   local and cloud repositories.
 */
class ProfileRepositoryTest {

    private lateinit var repository: ProfileRepository
    private val localRepo = mockk<LocalProfileRepository>()
    private val cloudRepo = mockk<CloudProfileRepository>()
    val email = "test@example.com"
    val username = "testuser"

    @Before
    fun setUp() {
        repository = ProfileRepository(localRepo, cloudRepo)
    }

    @Test
    fun `loadUsername should return cloud username when available`() = runTest {
        val cloudUser = UserAuth(email, "cloudUser")

        coEvery { cloudRepo.getUserFromFirebase(email) } returns cloudUser
        coEvery { localRepo.updateUsername(any(), any()) } returns Unit

        val result = repository.loadUsername(email)

        assert(result == "cloudUser")
        coVerify { localRepo.updateUsername(email, "cloudUser") }
    }

    @Test
    fun `loadUsername should return local username when cloud fails`() = runTest {
        coEvery { cloudRepo.getUserFromFirebase(email) } throws Exception("Network error")
        coEvery { localRepo.getUserFromRoom(email) } returns UserEntity(email, "localUser")

        val result = repository.loadUsername(email)

        assert(result == "localUser")
    }

    @Test
    fun `updateUsername should update both repositories`() = runTest {


        coEvery { localRepo.updateUsername(email, username) } returns Unit
        coEvery { cloudRepo.updateUsername(email, username) } returns Unit

        repository.updateUsername(email, username)

        coVerify { localRepo.updateUsername(email, username) }
        coVerify { cloudRepo.updateUsername(email, username) }
    }
}