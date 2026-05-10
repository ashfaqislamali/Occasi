package org.occasi.project.presentation.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.occasi.project.data.local.FavouritesLocalDataSource
import org.occasi.project.data.remote.dto.FavouriteItemDto
import org.occasi.project.domain.model.ItemType
import org.occasi.project.domain.repository.FavouritesRepository
import org.occasi.project.platform.ConnectivityMonitor

/**
 * Shared ViewModel managing favourite state across all screens.
 * Registered as a Koin single so all screens observe the same state.
 *
 * Requirements: 3.1, 3.5, 4.5, 10.1
 */
class FavouritesViewModel(
    private val repository: FavouritesRepository,
    private val localDataSource: FavouritesLocalDataSource,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    // Set of (ItemType, itemId) pairs currently liked
    private val _favourites = MutableStateFlow<Set<Pair<ItemType, Long>>>(emptySet())
    val favourites: StateFlow<Set<Pair<ItemType, Long>>> = _favourites.asStateFlow()

    // Total count of favourited items
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    // Error events for snackbar display
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents.asSharedFlow()

    // In-flight toggles to prevent double-tap race conditions
    private val inFlight = mutableSetOf<Pair<ItemType, Long>>()

    // Full item details for Saved screen
    private val _savedItems = MutableStateFlow<List<FavouriteItemDto>>(emptyList())
    val savedItems: StateFlow<List<FavouriteItemDto>> = _savedItems.asStateFlow()

    // Dedicated job for sync operations, cancellable on logout
    private var syncJob: Job? = null

    init {
        // Observe connectivity for sync
        viewModelScope.launch {
            connectivityMonitor.isOnline.collect { online ->
                if (online) {
                    syncJob?.cancel()
                    syncJob = launch { syncUnsynced() }
                }
            }
        }
    }

    /**
     * Returns whether the given item is currently liked.
     * Requirements: 3.1
     */
    fun isLiked(itemType: ItemType, itemId: Long): Boolean {
        return _favourites.value.contains(itemType to itemId)
    }

    /**
     * Toggles the favourite state for the given item with optimistic UI.
     * - Immediately flips the liked state for instant feedback
     * - Writes to local DB with synced=false before network call
     * - On success: marks synced (add) or deletes local record (remove)
     * - On failure: reverts state, undoes local change, emits error event
     *
     * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
     */
    fun toggle(itemType: ItemType, itemId: Long) {
        val key = itemType to itemId
        if (key in inFlight) return

        inFlight.add(key)
        val wasLiked = _favourites.value.contains(key)

        // Optimistic update
        _favourites.value = if (wasLiked) _favourites.value - key else _favourites.value + key
        _count.value = _favourites.value.size

        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()

            val result = if (wasLiked) {
                localDataSource.insertFavourite(itemId, itemType, now, false, "REMOVE")
                repository.removeFavourite(itemId, itemType)
            } else {
                localDataSource.insertFavourite(itemId, itemType, now, false, "ADD")
                repository.addFavourite(itemId, itemType)
            }

            if (result.isSuccess) {
                if (wasLiked) {
                    localDataSource.deleteFavourite(itemId, itemType)
                } else {
                    localDataSource.markSynced(itemId, itemType)
                }
            } else {
                // Revert optimistic state
                _favourites.value = if (wasLiked) _favourites.value + key else _favourites.value - key
                _count.value = _favourites.value.size
                localDataSource.deleteFavourite(itemId, itemType) // undo local
                _errorEvents.emit(result.exceptionOrNull()?.message ?: "Failed to update favourite")
            }

            inFlight.remove(key)
        }
    }

    /**
     * Fetches the full favourites list from the backend and populates local state + DB.
     * On success: populates _favourites set, updates _count, syncs to local DB with synced=true.
     * On failure: logs error gracefully, starts with empty state.
     *
     * Requirements: 3.4
     */
    fun loadFavourites() {
        viewModelScope.launch {
            val result = repository.fetchFavourites()
            if (result.isSuccess) {
                val items = result.getOrDefault(emptyList())
                // Populate in-memory state
                _favourites.value = items.map { dto ->
                    ItemType.valueOf(dto.itemType) to dto.itemId
                }.toSet()
                _count.value = _favourites.value.size

                // Populate local DB
                localDataSource.clearAll()
                items.forEach { item ->
                    val createdAtMillis = parseCreatedAt(item.createdAt)
                    localDataSource.insertFavourite(
                        itemId = item.itemId,
                        itemType = ItemType.valueOf(item.itemType),
                        createdAt = createdAtMillis,
                        synced = true
                    )
                }
            }
            // On failure: log error, start with empty state (don't crash)
        }
    }

    /**
     * Fetches full item details for the Saved screen and emits to _savedItems StateFlow.
     * Requirements: 6.1, 6.2
     */
    fun loadSavedItems() {
        viewModelScope.launch {
            val result = repository.fetchFavourites()
            if (result.isSuccess) {
                _savedItems.value = result.getOrDefault(emptyList())
            }
        }
    }

    /**
     * Clears all in-memory favourite state, local DB, and cancels pending sync jobs.
     * Requirements: 9.1, 9.2, 9.3
     */
    fun clearOnLogout() {
        // Cancel any pending sync operations
        syncJob?.cancel()
        syncJob = null

        // Clear in-memory state
        _favourites.value = emptySet()
        _count.value = 0
        _savedItems.value = emptyList()

        // Clear local database
        localDataSource.clearAll()
    }

    /**
     * Parses an ISO datetime string (e.g. "2024-01-15T10:30:00") to epoch milliseconds.
     */
    private fun parseCreatedAt(createdAt: String): Long {
        return try {
            val localDateTime = LocalDateTime.parse(createdAt)
            localDateTime.toInstant(TimeZone.UTC).toEpochMilliseconds()
        } catch (e: Exception) {
            Clock.System.now().toEpochMilliseconds()
        }
    }

    /**
     * Syncs all unsynced local operations to the backend.
     * On success: marks record as synced (ADD) or deletes local record (REMOVE).
     * On failure (e.g., 404 item not found): removes local record and emits notification.
     *
     * Requirements: 8.4, 8.5, 8.6
     */
    private suspend fun syncUnsynced() {
        val unsynced = localDataSource.getUnsynced()
        for (record in unsynced) {
            val itemType = ItemType.valueOf(record.item_type)
            val result = when (record.pending_action) {
                "ADD" -> repository.addFavourite(record.item_id, itemType)
                "REMOVE" -> repository.removeFavourite(record.item_id, itemType)
                else -> Result.success(Unit)
            }
            if (result.isSuccess) {
                if (record.pending_action == "REMOVE") {
                    localDataSource.deleteFavourite(record.item_id, itemType)
                } else {
                    localDataSource.markSynced(record.item_id, itemType)
                }
            } else {
                // Item no longer exists or other failure — clean up local record
                localDataSource.deleteFavourite(record.item_id, itemType)
                _favourites.value = _favourites.value - (itemType to record.item_id)
                _count.value = _favourites.value.size
                _errorEvents.emit("An item you saved is no longer available")
            }
        }
    }
}
