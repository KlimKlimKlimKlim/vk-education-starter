package ru.klimtrofimov.vkeducationstarter

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import ru.klimtrofimov.vkeducationstarter.data.local.AppDetailsDao
import ru.klimtrofimov.vkeducationstarter.data.local.AppDetailsEntity
import ru.klimtrofimov.vkeducationstarter.data.mapper.AppDetailsEntityMapper
import ru.klimtrofimov.vkeducationstarter.data.repository.AppDetailsRepositoryImpl

class AppDetailsRepositoryTest {
    private class FakeDao : AppDetailsDao {
        val rows = MutableStateFlow<Map<String, AppDetailsEntity>>(emptyMap())
        override fun getAppDetails(id: String): Flow<AppDetailsEntity?> = rows.map { it[id] }
        override suspend fun insertIfAbsent(entity: AppDetailsEntity) {
            rows.update { if (entity.id in it) it else it + (entity.id to entity) }
        }
        override suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean) {
            rows.update { map -> map[id]?.let { map + (id to it.copy(isInWishlist = isInWishlist)) } ?: map }
        }
    }

    private val dao = FakeDao()
    private val repository = AppDetailsRepositoryImpl(dao, FakeAppsRepository(), AppDetailsEntityMapper())

    @Test fun firstObserveSeedsRecordFromCatalogWithoutWishlist() = runTest {
        val details = repository.observeAppDetails("test").first()
        assertEquals("test", details.id)
        assertFalse(details.isInWishlist)
        assertEquals(1, dao.rows.value.size)
    }

    @Test fun toggleAddsToWishlistAndObserverSeesNewValue() = runTest {
        repository.observeAppDetails("test").first()
        repository.toggleWishlist("test")
        assertTrue(repository.observeAppDetails("test").first().isInWishlist)
    }

    @Test fun secondToggleRemovesFromWishlist() = runTest {
        repository.observeAppDetails("test").first()
        repository.toggleWishlist("test")
        repository.toggleWishlist("test")
        assertFalse(repository.observeAppDetails("test").first().isInWishlist)
    }

    @Test fun observingAgainDoesNotResetStoredWishlistFlag() = runTest {
        repository.observeAppDetails("test").first()
        repository.toggleWishlist("test")
        repository.observeAppDetails("test").first()
        assertTrue(dao.rows.value.getValue("test").isInWishlist)
        assertEquals(1, dao.rows.value.size)
    }

    @Test fun toggleForMissingRecordDoesNothing() = runTest {
        repository.toggleWishlist("missing")
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test fun unknownApplicationFailsWithoutCreatingEmptyRecord() = runTest {
        try {
            repository.observeAppDetails("unknown").first()
            fail("Expected failure for unknown id")
        } catch (_: IllegalStateException) {
            assertTrue(dao.rows.value.isEmpty())
        }
    }
}
