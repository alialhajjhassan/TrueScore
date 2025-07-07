package org.example.truescore.streakTest

import com.google.firebase.firestore.*
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.example.truescore.ui.streak.StreakData
import org.example.truescore.ui.streak.StreakRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals
import kotlin.test.assertTrue


/**
 * Unit tests for [StreakRepository], verifying its behavior when interacting with Firebase Firestore.
 *
 * Uses MockK to mock Firestore dependencies and simulate snapshot listeners.
 *
 * Tests cover:
 * - Emission of [StreakData] on Firestore document snapshot updates.
 * - Emission of default [StreakData] when the snapshot is null or missing expected fields.
 * - Proper flow closure and error propagation on Firestore errors.
 *
 * Uses [RobolectricTestRunner] and experimental coroutines test APIs.
 */
@RunWith(RobolectricTestRunner::class)
@ExperimentalCoroutinesApi
class StreakRepositoryTest {

    private lateinit var repository: StreakRepository

    private val firestore: FirebaseFirestore = mockk()
    private val collectionRef: CollectionReference = mockk()
    private val documentRef: DocumentReference = mockk()
    private val documentSnapshot: DocumentSnapshot = mockk()
    private val listenerRegistration: ListenerRegistration = mockk(relaxed = true)
    private val eventSlot = slot<EventListener<DocumentSnapshot>>()

    @Before
    fun setUp() {
        clearAllMocks()
        every { firestore.collection("streaks") } returns collectionRef
        every { collectionRef.document(any()) } returns documentRef
        every { documentRef.addSnapshotListener(capture(eventSlot)) } returns listenerRegistration
        repository = StreakRepository(firestore)
    }

    @Test
    fun `should emit StreakData on snapshot update`() = runTest {
        val collected = mutableListOf<StreakData>()
        val userEmail = "user@example.com"


        val job = launch {
            repository.getStreaksFlow(userEmail).collect {
                collected.add(it)
            }
        }
        advanceUntilIdle()


        val listener = eventSlot.captured

        val initialExpectedData = StreakData(3, 10, "2024-01-01", 20, 12)
        mockDocumentSnapshot(initialExpectedData)
        listener.onEvent(documentSnapshot, null)
        advanceUntilIdle()

        val secondExpectedData = StreakData(5, 12, "2024-02-01", 22, 15)
        mockDocumentSnapshot(secondExpectedData)
        listener.onEvent(documentSnapshot, null)
        advanceUntilIdle()

        assertEquals(2, collected.size)
        assertEquals(initialExpectedData, collected[0])
        assertEquals(secondExpectedData, collected[1])

        job.cancel()
        advanceUntilIdle()

        verify { listenerRegistration.remove() }
    }

    @Test
    fun `should emit default StreakData when snapshot is null or empty`() = runTest {
        val collected = mutableListOf<StreakData>()
        val userEmail = "no@data.com"

        val job = launch {
            repository.getStreaksFlow(userEmail).collect {
                collected.add(it)
            }
        }
        advanceUntilIdle()

        val listener = eventSlot.captured


        every { documentSnapshot.exists() } returns false
        every { documentSnapshot.getLong(any()) } returns null
        every { documentSnapshot.get(any<String>()) } returns null

        listener.onEvent(documentSnapshot, null)
        advanceUntilIdle()

        assertEquals(1, collected.size)
        assertEquals(StreakData(0, 0, "", 0, 0), collected.first())


        job.cancel()
        advanceUntilIdle()

        verify { listenerRegistration.remove() }
    }

    @Test
    fun `should close flow on Firestore error`() = runTest {
        val exception = FirebaseFirestoreException(
            "Permission denied",
            FirebaseFirestoreException.Code.PERMISSION_DENIED
        )

        var caught: Throwable? = null
        val job = launch {
            try {
                repository.getStreaksFlow("error@case.com").collect { }
            } catch (e: Throwable) {
                caught = e
            }
        }
        advanceUntilIdle()

        val listener = eventSlot.captured

        listener.onEvent(null, exception)
        advanceUntilIdle()

        assertTrue(caught is FirebaseFirestoreException)
        assertEquals("Permission denied", caught?.message)

        job.join()
        advanceUntilIdle()

        verify { listenerRegistration.remove() }
    }

    private fun mockDocumentSnapshot(data: StreakData) {
        every { documentSnapshot.exists() } returns true
        every { documentSnapshot.getLong("winningStreak") } returns data.winningStreak.toLong()
        every { documentSnapshot.getLong("bestWinningStreak") } returns data.bestWinningStreak.toLong()
        every { documentSnapshot.get("best") } returns mapOf(
            "date" to data.bestDate,
            "totalMatchesBet" to data.totalMatchesBet.toLong(),
            "winningBets" to data.winningBets.toLong()
        )
    }
}