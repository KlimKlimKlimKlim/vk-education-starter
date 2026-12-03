package ru.klimtrofimov.vkeducationstarter.data.mapper

import javax.inject.Inject
import ru.klimtrofimov.vkeducationstarter.data.dto.CatalogAppDto
import ru.klimtrofimov.vkeducationstarter.domain.model.AppInfo

class CatalogAppReverseMapper @Inject constructor() {
    // Local-only icons cannot be represented by the server DTO.
    fun toDto(app: AppInfo): CatalogAppDto = CatalogAppDto(
        id = app.id,
        name = app.name,
        description = app.description,
        category = app.category,
        iconUrl = requireNotNull(app.iconUrl) { "Catalog DTO requires iconUrl" },
    )
}
