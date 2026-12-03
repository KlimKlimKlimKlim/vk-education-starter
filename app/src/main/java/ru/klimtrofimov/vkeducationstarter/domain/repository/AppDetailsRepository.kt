package ru.klimtrofimov.vkeducationstarter.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.klimtrofimov.vkeducationstarter.domain.model.AppDetails

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun toggleWishlist(id: String)
}
