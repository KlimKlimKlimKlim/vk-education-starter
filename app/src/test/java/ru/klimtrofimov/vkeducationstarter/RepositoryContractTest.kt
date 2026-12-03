package ru.klimtrofimov.vkeducationstarter

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import ru.klimtrofimov.vkeducationstarter.data.dto.AppDetailsDto
import ru.klimtrofimov.vkeducationstarter.data.dto.CatalogAppDto
import ru.klimtrofimov.vkeducationstarter.data.mapper.AppMapper
import ru.klimtrofimov.vkeducationstarter.data.network.AppsApi
import ru.klimtrofimov.vkeducationstarter.data.repository.AppsRepositoryImpl
import ru.klimtrofimov.vkeducationstarter.data.source.LocalAppsDataSource

class RepositoryContractTest {
    private class Api : AppsApi {
        var catalog = listOf(CatalogAppDto("one", "One", "Description", "Category", "https://example.org/1.png"))
        var catalogError: Exception? = null
        var ratingError: Exception? = null
        var ratingId: String? = null
        override suspend fun getCatalog(): List<CatalogAppDto> {
            catalogError?.let { throw it }
            return catalog
        }
        override suspend fun getAppDetails(id: String): AppDetailsDto = error("Unexpected details request")
        override suspend fun getRating(id: String): Float {
            ratingId = id
            ratingError?.let { throw it }
            return 4.7f
        }
    }
    private fun repository(api: Api) = AppsRepositoryImpl(api, LocalAppsDataSource(), AppMapper())

    @Test fun emptyServerCatalogClearsPreviouslyCachedData() = runTest {
        val api = Api()
        val repository = repository(api)
        assertEquals(1, repository.getApps().size)
        api.catalog = emptyList()
        assertTrue(repository.getApps().isEmpty())
        assertTrue(repository.getCachedApps().isEmpty())
    }
    @Test fun failedRefreshPreservesLastSuccessfulCacheAndPropagatesError() = runTest {
        val api = Api()
        val repository = repository(api)
        val cached = repository.getApps()
        val failure = IOException("offline")
        api.catalogError = failure
        try { repository.getApps(); fail("Expected IOException") }
        catch (actual: IOException) { assertSame(failure, actual) }
        assertEquals(cached, repository.getCachedApps())
    }
    @Test fun ratingPassesExactIdAndReturnsApiValue() = runTest {
        val api = Api()
        assertEquals(4.7f, repository(api).getRating("requested-id"), 0.001f)
        assertEquals("requested-id", api.ratingId)
    }
    @Test fun ratingFailureIsNotReplacedWithFallbackValue() = runTest {
        val failure = IOException("rating unavailable")
        val api = Api().apply { ratingError = failure }
        try { repository(api).getRating("one"); fail("Expected IOException") }
        catch (actual: IOException) { assertSame(failure, actual) }
    }
    @Test fun cancelledCatalogRequestPropagatesCancellation() = runTest {
        val cancellation = CancellationException("cancelled")
        val api = Api().apply { catalogError = cancellation }
        val repository = repository(api)
        try { repository.getApps(); fail("Expected cancellation") }
        catch (actual: CancellationException) { assertSame(cancellation, actual) }
        assertTrue(repository.getCachedApps().isEmpty())
    }
}
