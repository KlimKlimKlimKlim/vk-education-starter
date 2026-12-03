package ru.klimtrofimov.vkeducationstarter

import org.junit.Assert.*
import org.junit.Test
import ru.klimtrofimov.vkeducationstarter.data.dto.CatalogAppDto
import ru.klimtrofimov.vkeducationstarter.data.mapper.AppMapper
import ru.klimtrofimov.vkeducationstarter.data.mapper.CatalogAppReverseMapper
import ru.klimtrofimov.vkeducationstarter.domain.model.AppInfo

class CatalogMappingTest {
    private val forward = AppMapper()
    private val reverse = CatalogAppReverseMapper()
    private val dto = CatalogAppDto("id-1", "Заметки", "Описание", "Работа", "https://example.org/icon.png")
    private val domain = AppInfo(dto.id, dto.name, dto.description, dto.category, "", dto.iconUrl)

    @Test fun dtoToDomainPreservesEveryField() {
        assertEquals(domain, forward.toAppInfo(dto))
    }
    @Test fun dtoToDomainPreservesEmptyStrings() {
        assertEquals(AppInfo("", "", "", "", "", ""),
            forward.toAppInfo(CatalogAppDto("", "", "", "", "")))
    }
    @Test fun dtoToDomainDoesNotTrimUnicodeOrWhitespace() {
        val input = dto.copy(name = "  Приложение 日本語  ", description = "Строка\nДругая")
        val result = forward.toAppInfo(input)
        assertEquals(input.name, result.name)
        assertEquals(input.description, result.description)
    }
    @Test fun dtoToDomainPreservesFullIconUrl() {
        val url = "https://example.org/a%20b.png?size=128&v=2"
        assertEquals(url, forward.toAppInfo(dto.copy(iconUrl = url)).iconUrl)
    }
    @Test fun dtoToDomainDoesNotInventLocalIcon() {
        assertEquals("", forward.toAppInfo(dto).iconKey)
    }
    @Test fun domainToDtoPreservesEveryServerField() {
        assertEquals(dto, reverse.toDto(domain))
    }
    @Test fun domainToDtoIgnoresLocalPresentationIcon() {
        assertEquals(dto, reverse.toDto(domain.copy(iconKey = "local-icon")))
    }
    @Test fun domainToDtoAllowsEmptyButPresentUrl() {
        assertEquals("", reverse.toDto(domain.copy(iconUrl = "")).iconUrl)
    }
    @Test fun domainToDtoRejectsUnrepresentableLocalOnlyApp() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            reverse.toDto(domain.copy(iconUrl = null))
        }
        assertEquals("Catalog DTO requires iconUrl", error.message)
    }
    @Test fun domainToDtoRoundTripPreservesServerDto() {
        assertEquals(dto, reverse.toDto(forward.toAppInfo(dto)))
    }
}
