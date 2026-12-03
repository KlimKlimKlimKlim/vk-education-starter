package ru.klimtrofimov.vkeducationstarter.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ru.klimtrofimov.vkeducationstarter.data.local.AppDetailsDao
import ru.klimtrofimov.vkeducationstarter.data.mapper.AppDetailsEntityMapper
import ru.klimtrofimov.vkeducationstarter.domain.model.AppDetails
import ru.klimtrofimov.vkeducationstarter.domain.repository.AppDetailsRepository
import ru.klimtrofimov.vkeducationstarter.domain.repository.AppsRepository

class AppDetailsRepositoryImpl @Inject constructor(
    private val appDetailsDao: AppDetailsDao,
    private val appsRepository: AppsRepository,
    private val entityMapper: AppDetailsEntityMapper,
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppDetails> = flow {
        // Запись создаётся из каталога при первом просмотре; существующая не перезаписывается.
        appDetailsDao.insertIfAbsent(entityMapper.toEntity(appsRepository.getAppDetails(id)))
        emitAll(
            appDetailsDao.getAppDetails(id)
                .filterNotNull()
                .map { entityMapper.toDomain(it) }
        )
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }
}
