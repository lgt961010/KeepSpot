package com.osswt.keepspot.data

import android.content.Context
import android.content.SharedPreferences
import com.osswt.keepspot.model.ItemCategory
import com.osswt.keepspot.model.StoredItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ItemRepository(
    private val dao: StoredItemDao,
    private val legacyStore: LegacyItemStore,
    private val statePreferences: SharedPreferences,
) {
    private val initializationMutex = Mutex()

    val items: Flow<List<StoredItem>> = flow {
        initializeIfNeeded()
        emitAll(dao.observeAll().map { entities -> entities.map(StoredItemEntity::toDomain) })
    }.flowOn(Dispatchers.IO).distinctUntilChanged()

    suspend fun upsert(item: StoredItem) {
        initializeIfNeeded()
        dao.upsert(item.toEntity())
    }

    suspend fun delete(id: Long) {
        initializeIfNeeded()
        dao.deleteById(id)
    }

    private suspend fun initializeIfNeeded() = initializationMutex.withLock {
        if (statePreferences.getBoolean(KEY_ROOM_INITIALIZED, false)) return

        if (dao.count() == 0) {
            val initialItems = legacyStore.loadOrNull() ?: starterItems()
            if (initialItems.isNotEmpty()) {
                dao.upsertAll(initialItems.map(StoredItem::toEntity))
            }
        }

        if (statePreferences.edit().putBoolean(KEY_ROOM_INITIALIZED, true).commit()) {
            legacyStore.clear()
        }
    }

    companion object {
        const val STATE_PREFERENCES_NAME = "keepspot_app_state"
        const val KEY_ROOM_INITIALIZED = "room_initialized_v1"

        fun create(context: Context): ItemRepository {
            val applicationContext = context.applicationContext
            val database = KeepSpotDatabase.create(applicationContext)
            return ItemRepository(
                dao = database.storedItemDao(),
                legacyStore = LegacyItemStore(applicationContext),
                statePreferences = applicationContext.getSharedPreferences(
                    STATE_PREFERENCES_NAME,
                    Context.MODE_PRIVATE,
                ),
            )
        }

        fun starterItems(): List<StoredItem> {
            val now = System.currentTimeMillis()
            return listOf(
                StoredItem(
                    id = 1,
                    name = "House keys",
                    room = "Entryway",
                    spot = "Oak tray beside the door",
                    category = ItemCategory.ESSENTIALS,
                    favorite = true,
                    note = "Car key is on the same ring.",
                    updatedAt = now,
                    lastFoundAt = now,
                ),
                StoredItem(
                    id = 2,
                    name = "Passport",
                    room = "Bedroom",
                    spot = "Top drawer · blue document pouch",
                    category = ItemCategory.DOCUMENTS,
                    favorite = true,
                    note = "Stored together with travel documents.",
                    updatedAt = now - 90_000,
                ),
                StoredItem(
                    id = 3,
                    name = "USB-C hub",
                    room = "Study",
                    spot = "Desk cabinet · second shelf",
                    category = ItemCategory.TECH,
                    updatedAt = now - 180_000,
                ),
                StoredItem(
                    id = 4,
                    name = "Mini screwdriver set",
                    room = "Storage",
                    spot = "Clear toolbox · front compartment",
                    category = ItemCategory.TOOLS,
                    updatedAt = now - 270_000,
                ),
            )
        }
    }
}
