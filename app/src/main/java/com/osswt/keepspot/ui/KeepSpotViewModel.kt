package com.osswt.keepspot.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.osswt.keepspot.data.ItemRepository
import com.osswt.keepspot.model.StoredItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KeepSpotUiState(
    val items: List<StoredItem> = emptyList(),
    val isLoading: Boolean = true,
)

class KeepSpotViewModel(private val repository: ItemRepository) : ViewModel() {
    val uiState = repository.items
        .map { KeepSpotUiState(items = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = KeepSpotUiState(),
        )

    fun saveItem(draft: StoredItem, existing: StoredItem?): StoredItem {
        val now = System.currentTimeMillis()
        val saved = if (existing == null) {
            draft.copy(id = now, updatedAt = now)
        } else {
            draft.copy(
                id = existing.id,
                favorite = existing.favorite,
                lastFoundAt = existing.lastFoundAt,
                updatedAt = now,
            )
        }
        viewModelScope.launch { repository.upsert(saved) }
        return saved
    }

    fun toggleFavorite(item: StoredItem) {
        viewModelScope.launch { repository.upsert(item.copy(favorite = !item.favorite)) }
    }

    fun markFound(item: StoredItem) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            repository.upsert(item.copy(lastFoundAt = now, updatedAt = now))
        }
    }

    fun deleteItem(item: StoredItem) {
        viewModelScope.launch { repository.delete(item.id) }
    }

    class Factory(private val repository: ItemRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(KeepSpotViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return KeepSpotViewModel(repository) as T
        }
    }
}
