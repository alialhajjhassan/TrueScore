import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.profile.repository.LocalProfileRepository
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [LocalProfileRepository].
 *
 * This test class verifies the interactions between [LocalProfileRepository] and
 * the underlying [ProfileImageDao], ensuring that user data updates and queries
 * work correctly with the local database layer.
 *
 * Tests included:
 * - `updateUsername should update username in DAO`: verifies that updating the username
 *   calls the DAO's update function with correct parameters.
 * - `getUserFromRoom should return user from DAO`: verifies that querying a user by email
 *   returns the expected [UserEntity] from the DAO.
 */

class LocalProfileRepositoryTest {

    private lateinit var repository: LocalProfileRepository
    private val dao = mockk<ProfileImageDao>()
    private val email = "test@example.com"
    private val username = "testuser"
    @Before
    fun setUp() {
        repository = LocalProfileRepository(dao)
    }

    @Test
    fun `updateUsername should update username in DAO`() = runTest {
        coEvery { dao.updateUsername(email, username) } returns Unit

        repository.updateUsername(email, username)

        coVerify { dao.updateUsername(email, username) }
    }

    @Test
    fun `getUserFromRoom should return user from DAO`() = runTest {
        val email = "test@example.com"
        val user = UserEntity(email = email, username = username)

        coEvery { dao.getUserByEmail(email) } returns user

        val result = repository.getUserFromRoom(email)

        assert(result == user)
    }
}