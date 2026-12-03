package ru.klimtrofimov.vkeducationstarter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.klimtrofimov.vkeducationstarter.data.mapper.AppDetailsEntityMapper
import ru.klimtrofimov.vkeducationstarter.domain.model.AppDetails

class AppDetailsEntityMapperTest {
    private val mapper = AppDetailsEntityMapper()
    private val domain = AppDetails(
        id = "id", name = "Name", developer = "Dev", category = "Cat", ageRating = 12, sizeMb = 24.5f,
        iconKey = "icon", screenshotKeys = listOf("a", "b"), description = "Desc",
        iconUrl = "https://x/i.png", screenshotUrls = listOf("https://x/1.png", "https://x/2.png"),
        isInWishlist = true,
    )

    @Test fun roundTripPreservesEveryField() {
        assertEquals(domain, mapper.toDomain(mapper.toEntity(domain)))
    }

    @Test fun wishlistFlagIsMappedInBothDirections() {
        assertTrue(mapper.toEntity(domain).isInWishlist)
        assertFalse(mapper.toEntity(domain.copy(isInWishlist = false)).isInWishlist)
        assertTrue(mapper.toDomain(mapper.toEntity(domain.copy(isInWishlist = false)).copy(isInWishlist = true)).isInWishlist)
    }

    @Test fun emptyScreenshotListsRoundTripAsEmpty() {
        val result = mapper.toDomain(mapper.toEntity(domain.copy(screenshotKeys = emptyList(), screenshotUrls = emptyList())))
        assertTrue(result.screenshotKeys.isEmpty())
        assertTrue(result.screenshotUrls.isEmpty())
    }

    @Test fun nullableFieldsStayNull() {
        val result = mapper.toDomain(mapper.toEntity(domain.copy(ageRating = null, sizeMb = null, iconUrl = null)))
        assertNull(result.ageRating)
        assertNull(result.sizeMb)
        assertNull(result.iconUrl)
    }

    @Test fun newDomainModelIsNotInWishlistByDefault() {
        val fresh = AppDetails("i", "n", "d", "c", null, null, "k", emptyList(), "x")
        assertFalse(fresh.isInWishlist)
        assertFalse(mapper.toEntity(fresh).isInWishlist)
    }
}
