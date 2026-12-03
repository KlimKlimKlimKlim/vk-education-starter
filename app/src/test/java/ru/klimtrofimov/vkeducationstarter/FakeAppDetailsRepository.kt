package ru.klimtrofimov.vkeducationstarter

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import ru.klimtrofimov.vkeducationstarter.domain.model.AppDetails
import ru.klimtrofimov.vkeducationstarter.domain.repository.AppDetailsRepository

internal class FakeAppDetailsRepository(private val apps: FakeAppsRepository) : AppDetailsRepository {
    private val stored = MutableStateFlow<AppDetails?>(null)
    var failure: Throwable? = null
    var toggleCalls = 0

    override fun observeAppDetails(id: String): Flow<AppDetails> = flow {
        failure?.let { throw it }
        if (stored.value == null) stored.value = apps.getAppDetails(id)
        emitAll(stored.filterNotNull())
    }

    override suspend fun toggleWishlist(id: String) {
        toggleCalls++
        stored.update { it?.copy(isInWishlist = !it.isInWishlist) }
    }
}
