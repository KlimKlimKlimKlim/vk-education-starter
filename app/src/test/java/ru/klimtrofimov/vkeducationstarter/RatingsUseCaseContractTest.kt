package ru.klimtrofimov.vkeducationstarter

import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import ru.klimtrofimov.vkeducationstarter.domain.repository.AppsRepository
import ru.klimtrofimov.vkeducationstarter.domain.usecase.LoadRatingsUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class RatingsUseCaseContractTest {
    @Test fun sequentialEmptyInputMakesNoRequests() = runTest {
        val repository = FakeAppsRepository()
        assertTrue(LoadRatingsUseCase(repository).loadRatingsSequentially(emptyList()).isEmpty())
        assertEquals(0, repository.ratingCalls)
    }
    @Test fun parallelEmptyInputMakesNoRequests() = runTest {
        val repository = FakeAppsRepository()
        assertTrue(LoadRatingsUseCase(repository).loadRatingsInParallel(emptyList()).isEmpty())
        assertEquals(0, repository.ratingCalls)
    }
    @Test fun sequentialPreservesRequestOrderAndExactIdValuePairs() = runTest {
        val calls = mutableListOf<String>()
        val expected = linkedMapOf("b" to 3.2f, "a" to 4.9f, "c" to 4.1f)
        val repository = object : AppsRepository by FakeAppsRepository() {
            override suspend fun getRating(id: String): Float {
                calls += id
                return expected.getValue(id)
            }
        }
        assertEquals(expected, LoadRatingsUseCase(repository).loadRatingsSequentially(expected.keys.toList()))
        assertEquals(listOf("b", "a", "c"), calls)
    }
    @Test fun parallelKeepsCorrectIdsWhenRequestsCompleteOutOfOrder() = runTest {
        val repository = object : AppsRepository by FakeAppsRepository() {
            override suspend fun getRating(id: String): Float {
                if (id == "slow") { delay(300); return 3.1f }
                delay(100)
                return 4.8f
            }
        }
        val result = LoadRatingsUseCase(repository).loadRatingsInParallel(listOf("slow", "fast"))
        assertEquals(mapOf("slow" to 3.1f, "fast" to 4.8f), result)
        assertEquals(300L, testScheduler.currentTime)
    }
    @Test fun sequentialFailureStopsBeforeRequestingRemainingIds() = runTest {
        val calls = mutableListOf<String>()
        val failure = IOException("failed")
        val repository = object : AppsRepository by FakeAppsRepository() {
            override suspend fun getRating(id: String): Float {
                calls += id
                if (id == "bad") throw failure
                return 4f
            }
        }
        try {
            LoadRatingsUseCase(repository).loadRatingsSequentially(listOf("ok", "bad", "never"))
            fail("Expected IOException")
        } catch (actual: IOException) { assertSame(failure, actual) }
        assertEquals(listOf("ok", "bad"), calls)
    }
}
