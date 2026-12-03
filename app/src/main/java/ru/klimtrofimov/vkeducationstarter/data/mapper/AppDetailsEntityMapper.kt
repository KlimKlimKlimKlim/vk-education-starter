package ru.klimtrofimov.vkeducationstarter.data.mapper

import javax.inject.Inject
import ru.klimtrofimov.vkeducationstarter.data.local.AppDetailsEntity
import ru.klimtrofimov.vkeducationstarter.domain.model.AppDetails

class AppDetailsEntityMapper @Inject constructor() {
    fun toDomain(entity: AppDetailsEntity): AppDetails = AppDetails(
        id = entity.id,
        name = entity.name,
        developer = entity.developer,
        category = entity.category,
        ageRating = entity.ageRating,
        sizeMb = entity.sizeMb,
        iconKey = entity.iconKey,
        screenshotKeys = entity.screenshotKeys.toList(),
        description = entity.description,
        iconUrl = entity.iconUrl,
        screenshotUrls = entity.screenshotUrls.toList(),
        isInWishlist = entity.isInWishlist,
    )

    fun toEntity(details: AppDetails): AppDetailsEntity = AppDetailsEntity(
        id = details.id,
        name = details.name,
        developer = details.developer,
        category = details.category,
        ageRating = details.ageRating,
        sizeMb = details.sizeMb,
        iconKey = details.iconKey,
        iconUrl = details.iconUrl,
        screenshotKeys = details.screenshotKeys.joinToString(SEPARATOR),
        screenshotUrls = details.screenshotUrls.joinToString(SEPARATOR),
        description = details.description,
        isInWishlist = details.isInWishlist,
    )

    private fun String.toList(): List<String> = split(SEPARATOR).filter { it.isNotEmpty() }

    private companion object {
        const val SEPARATOR = "\n"
    }
}
