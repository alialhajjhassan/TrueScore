import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.data.entity.UserEntity
import org.example.truescore.ui.profile.repository.LocalProfileRepository
import org.junit.Before
import org.junit.Test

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