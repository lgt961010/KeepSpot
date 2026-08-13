package com.osswt.keepspot

import com.osswt.keepspot.model.InventoryLogic
import com.osswt.keepspot.model.ItemCategory
import com.osswt.keepspot.model.StoredItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryLogicTest {
    private val now = 2_000_000_000_000L
    private val items = listOf(
        StoredItem(1, "Passport", "Bedroom", "Top drawer", ItemCategory.DOCUMENTS, favorite = true, updatedAt = 30),
        StoredItem(2, "USB-C hub", "Study", "Desk cabinet", ItemCategory.TECH, note = "For laptop", updatedAt = 20),
        StoredItem(3, "House keys", "Entryway", "Oak tray", ItemCategory.ESSENTIALS, favorite = true, updatedAt = 10, lastFoundAt = now - 1_000),
    )

    @Test
    fun searchMatchesNamesLocationsNotesAndCategories() {
        assertEquals(listOf("Passport"), InventoryLogic.filter(items, "top drawer", null).map { it.name })
        assertEquals(listOf("USB-C hub"), InventoryLogic.filter(items, "laptop", null).map { it.name })
        assertEquals(listOf("Passport"), InventoryLogic.filter(items, "documents", null).map { it.name })
    }

    @Test
    fun roomAndFavoriteFiltersCanBeCombined() {
        assertEquals(listOf("Passport"), InventoryLogic.filter(items, "", "Bedroom", favoritesOnly = true).map { it.name })
        assertTrue(InventoryLogic.filter(items, "", "Study", favoritesOnly = true).isEmpty())
    }

    @Test
    fun favoritesSortBeforeRecentlyUpdatedItems() {
        assertEquals(listOf("Passport", "House keys", "USB-C hub"), InventoryLogic.filter(items, "", null).map { it.name })
    }

    @Test
    fun summaryCountsUniqueRoomsFavoritesAndRecentFinds() {
        assertEquals(3, InventoryLogic.summary(items, now).total)
        assertEquals(2, InventoryLogic.summary(items, now).favorites)
        assertEquals(3, InventoryLogic.summary(items, now).rooms)
        assertEquals(1, InventoryLogic.summary(items, now).foundThisWeek)
    }

    @Test
    fun textNormalizationMakesSavedLocationsPredictable() {
        assertEquals("Spare house key", InventoryLogic.normalizeName("  Spare   house key  "))
        assertEquals("Top drawer · red pouch", InventoryLogic.normalizeLocation(" Top  drawer · red pouch "))
        assertEquals(60, InventoryLogic.normalizeName("x".repeat(90)).length)
        assertEquals(80, InventoryLogic.normalizeLocation("x".repeat(100)).length)
    }
}
