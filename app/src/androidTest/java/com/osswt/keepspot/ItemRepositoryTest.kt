package com.osswt.keepspot

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.osswt.keepspot.data.ItemRepository
import com.osswt.keepspot.data.KeepSpotDatabase
import com.osswt.keepspot.data.LegacyItemStore
import com.osswt.keepspot.model.ItemCategory
import com.osswt.keepspot.model.StoredItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ItemRepositoryTest {
    private lateinit var database: KeepSpotDatabase
    private lateinit var legacyStore: LegacyItemStore
    private lateinit var statePreferencesName: String
    private lateinit var legacyPreferencesName: String
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, KeepSpotDatabase::class.java).build()
        val suffix = System.nanoTime()
        statePreferencesName = "repository_state_$suffix"
        legacyPreferencesName = "repository_legacy_$suffix"
        legacyStore = LegacyItemStore(
            context.getSharedPreferences(legacyPreferencesName, Context.MODE_PRIVATE),
        )
    }

    @After
    fun tearDown() {
        database.close()
        context.getSharedPreferences(statePreferencesName, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(legacyPreferencesName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun legacyItemsMigrateOnceAndAreRemovedFromSharedPreferences() = runBlocking {
        val legacyPreferences = context.getSharedPreferences(legacyPreferencesName, Context.MODE_PRIVATE)
        legacyPreferences.edit().putString(
            LegacyItemStore.KEY_ITEMS,
            """[{"id":42,"name":"Passport","room":"Bedroom","spot":"Top drawer","category":"DOCUMENTS","note":"Travel","favorite":true,"updatedAt":1234,"lastFoundAt":1200}]""",
        ).commit()
        val statePreferences = context.getSharedPreferences(statePreferencesName, Context.MODE_PRIVATE)
        val repository = ItemRepository(database.storedItemDao(), legacyStore, statePreferences)

        val migrated = repository.items.first()

        assertEquals(1, migrated.size)
        assertEquals(
            StoredItem(
                id = 42,
                name = "Passport",
                room = "Bedroom",
                spot = "Top drawer",
                category = ItemCategory.DOCUMENTS,
                note = "Travel",
                favorite = true,
                updatedAt = 1234,
                lastFoundAt = 1200,
            ),
            migrated.single(),
        )
        assertTrue(statePreferences.getBoolean(ItemRepository.KEY_ROOM_INITIALIZED, false))
        assertFalse(legacyPreferences.contains(LegacyItemStore.KEY_ITEMS))

        val secondRepository = ItemRepository(database.storedItemDao(), legacyStore, statePreferences)
        assertEquals(migrated, secondRepository.items.first())
    }

    @Test
    fun upsertAndDeleteAreObservedThroughRoomFlow() = runBlocking {
        val statePreferences = context.getSharedPreferences(statePreferencesName, Context.MODE_PRIVATE)
        statePreferences.edit().putBoolean(ItemRepository.KEY_ROOM_INITIALIZED, true).commit()
        val repository = ItemRepository(database.storedItemDao(), legacyStore, statePreferences)
        val item = StoredItem(7, "Cable", "Study", "Desk", ItemCategory.TECH)

        repository.upsert(item)
        assertEquals(listOf(item), repository.items.first())

        repository.delete(item.id)
        assertTrue(repository.items.first().isEmpty())
    }
}
