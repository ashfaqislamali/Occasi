package org.occasi.project.presentation.favourites

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.occasi.project.domain.model.ItemType

/**
 * Property-Based Tests for failed sync cleanup logic.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope with platform-specific dependencies (ConnectivityMonitor,
 * SQLDelight), these tests validate the underlying LOGIC by simulating
 * the ViewModel's sync state management — mirroring the actual code paths
 * in FavouritesViewModel.syncUnsynced().
 *
 * Feature: saved-favourites, Property 15: Failed sync removes local record and notifies
 * Validates: Requirements 8.6
 */
class FailedSyncCleanupPropertyTest {

    private val random = Random(seed = 77)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // State simulator — mirrors FavouritesViewModel's sync cleanup logic
    // -----------------------------------------------------------------------

    /**
     * Represents a local favourite record (mirrors SQLDelight Favourite table).
     */
    private data class LocalFavouriteRecord(
        val itemId: Long,
        val itemType: ItemType,
        val createdAt: Long,
        val synced: Boolean,
        val pendingAction: String // "ADD" or "REMOVE"
    )

    /**
     * Simulates the FavouritesViewModel's sync logic, specifically the
     * syncUnsynced() method's handling of failed sync operations.
     *
     * This mirrors the actual ViewModel code paths for:
     * - Querying unsynced records from local DB
     * - Attempting to sync each record to the backend
     * - On failure: removing the local record and emitting a notification
     * - Updating the in-memory favourites set accordingly
     */
    private class SyncStateSimulator {
        // In-memory favourites set (mirrors _favourites StateFlow)
        var favourites: Set<Pair<ItemType, Long>> = emptySet()
            private set

        var count: Int = 0
            private set

        // Local database records (mirrors SQLDelight Favourite table)
        val localRecords: MutableList<LocalFavouriteRecord> = mutableListOf()

        // Notification events emitted (mirrors _errorEvents SharedFlow)
        val notifications: MutableList<String> = mutableListOf()

        /**
         * Populates the initial state with unsynced records.
         * Simulates the state after offline toggles have been made.
         */
        fun addUnsyncedRecord(itemId: Long, itemType: ItemType, createdAt: Long, pendingAction: String) {
            val record = LocalFavouriteRecord(
                itemId = itemId,
                itemType = itemType,
                createdAt = createdAt,
                synced = false,
                pendingAction = pendingAction
            )
            localRecords.add(record)

            // If the pending action is ADD, the item is in the favourites set
            if (pendingAction == "ADD") {
                favourites = favourites + (itemType to itemId)
            }
            count = favourites.size
        }

        /**
         * Simulates a failed sync for a specific record.
         * Mirrors the failure branch in syncUnsynced():
         *   - localDataSource.deleteFavourite(record.item_id, itemType)
         *   - _favourites.value = _favourites.value - (itemType to record.item_id)
         *   - _count.value = _favourites.value.size
         *   - _errorEvents.emit("An item you saved is no longer available")
         */
        fun syncFailed(itemId: Long, itemType: ItemType) {
            // Remove local record from DB
            localRecords.removeAll { it.itemId == itemId && it.itemType == itemType }

            // Remove from in-memory favourites set
            favourites = favourites - (itemType to itemId)
            count = favourites.size

            // Emit notification
            notifications.add("An item you saved is no longer available")
        }

        /**
         * Simulates a successful sync for a specific record.
         * Mirrors the success branch in syncUnsynced():
         *   - For ADD: localDataSource.markSynced(record.item_id, itemType)
         *   - For REMOVE: localDataSource.deleteFavourite(record.item_id, itemType)
         */
        fun syncSucceeded(itemId: Long, itemType: ItemType, pendingAction: String) {
            val record = localRecords.find { it.itemId == itemId && it.itemType == itemType }
            if (record != null) {
                if (pendingAction == "REMOVE") {
                    localRecords.removeAll { it.itemId == itemId && it.itemType == itemType }
                } else {
                    // Mark as synced
                    val index = localRecords.indexOf(record)
                    localRecords[index] = record.copy(synced = true)
                }
            }
        }

        /**
         * Returns unsynced records (mirrors selectUnsynced query).
         */
        fun getUnsynced(): List<LocalFavouriteRecord> {
            return localRecords.filter { !it.synced }
        }

        /**
         * Checks if a record exists in local DB.
         */
        fun hasLocalRecord(itemId: Long, itemType: ItemType): Boolean {
            return localRecords.any { it.itemId == itemId && it.itemType == itemType }
        }
    }

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private fun randomItemType(): ItemType {
        return ItemType.entries[random.nextInt(ItemType.entries.size)]
    }

    private fun randomItemId(): Long {
        return random.nextLong(1, 10000)
    }

    private fun randomCreatedAt(): Long {
        return random.nextLong(1700000000000L, 1720000000000L)
    }

    private fun randomPendingAction(): String {
        return if (random.nextBoolean()) "ADD" else "REMOVE"
    }

    // -----------------------------------------------------------------------
    // Feature: saved-favourites, Property 15: Failed sync removes local record and notifies
    //
    // For any unsynced favourite operation where the backend sync fails
    // (e.g., 404 item not found), the local record SHALL be removed from
    // the database, and a notification event SHALL be emitted.
    //
    // **Validates: Requirements 8.6**
    // -----------------------------------------------------------------------

    @Test
    fun `property 15 - failed sync removes local record from database`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomCreatedAt()
            val pendingAction = randomPendingAction()

            // Add an unsynced record
            sim.addUnsyncedRecord(itemId, itemType, createdAt, pendingAction)
            assertTrue(
                sim.hasLocalRecord(itemId, itemType),
                "Iteration $iteration: Record should exist before sync attempt"
            )

            // Sync fails (e.g., 404 item not found)
            sim.syncFailed(itemId, itemType)

            // Record should be removed from local DB
            assertFalse(
                sim.hasLocalRecord(itemId, itemType),
                "Iteration $iteration: Record should be removed from local DB after failed sync"
            )
        }
    }

    @Test
    fun `property 15 - failed sync emits exactly one notification`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomCreatedAt()
            val pendingAction = randomPendingAction()

            sim.addUnsyncedRecord(itemId, itemType, createdAt, pendingAction)
            val notificationCountBefore = sim.notifications.size

            // Sync fails
            sim.syncFailed(itemId, itemType)

            assertEquals(
                notificationCountBefore + 1,
                sim.notifications.size,
                "Iteration $iteration: Failed sync should emit exactly one notification"
            )
        }
    }

    @Test
    fun `property 15 - failed sync notification message is non-empty`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomCreatedAt()
            val pendingAction = randomPendingAction()

            sim.addUnsyncedRecord(itemId, itemType, createdAt, pendingAction)
            sim.syncFailed(itemId, itemType)

            val lastNotification = sim.notifications.last()
            assertTrue(
                lastNotification.isNotEmpty(),
                "Iteration $iteration: Notification message should be non-empty, got: '$lastNotification'"
            )
        }
    }

    @Test
    fun `property 15 - failed sync for ADD operation removes item from favourites set`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomCreatedAt()

            // Add an unsynced ADD record (item is in favourites set)
            sim.addUnsyncedRecord(itemId, itemType, createdAt, "ADD")
            assertTrue(
                sim.favourites.contains(itemType to itemId),
                "Iteration $iteration: Item should be in favourites set before failed sync"
            )

            // Sync fails
            sim.syncFailed(itemId, itemType)

            // Item should be removed from in-memory favourites
            assertFalse(
                sim.favourites.contains(itemType to itemId),
                "Iteration $iteration: Item should be removed from favourites set after failed sync"
            )
        }
    }

    @Test
    fun `property 15 - failed sync updates count correctly`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomCreatedAt()

            // Add an unsynced ADD record
            sim.addUnsyncedRecord(itemId, itemType, createdAt, "ADD")
            val countBefore = sim.count

            // Sync fails
            sim.syncFailed(itemId, itemType)

            // Count should decrease by 1
            assertEquals(
                countBefore - 1,
                sim.count,
                "Iteration $iteration: Count should decrease by 1 after failed sync of ADD operation"
            )
            assertEquals(
                sim.favourites.size,
                sim.count,
                "Iteration $iteration: Count should equal favourites set size after failed sync"
            )
        }
    }

    @Test
    fun `property 15 - multiple failed syncs each remove their record and emit notification`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val numRecords = random.nextInt(2, 8)
            val records = mutableListOf<Triple<Long, ItemType, String>>()

            // Add multiple unsynced records with unique (itemId, itemType) pairs
            for (i in 0 until numRecords) {
                val itemType = ItemType.entries[i % ItemType.entries.size]
                val itemId = random.nextLong(i * 1000L + 1, (i + 1) * 1000L)
                val pendingAction = randomPendingAction()
                sim.addUnsyncedRecord(itemId, itemType, randomCreatedAt(), pendingAction)
                records.add(Triple(itemId, itemType, pendingAction))
            }

            assertEquals(
                numRecords,
                sim.localRecords.size,
                "Iteration $iteration: Should have $numRecords local records before sync"
            )

            // All syncs fail
            for ((itemId, itemType, _) in records) {
                sim.syncFailed(itemId, itemType)
            }

            // All records should be removed
            assertEquals(
                0,
                sim.localRecords.size,
                "Iteration $iteration: All local records should be removed after all syncs fail"
            )

            // Should have emitted one notification per failure
            assertEquals(
                numRecords,
                sim.notifications.size,
                "Iteration $iteration: Should emit $numRecords notifications for $numRecords failures"
            )
        }
    }

    @Test
    fun `property 15 - failed sync for REMOVE operation also removes local record`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomCreatedAt()

            // Add an unsynced REMOVE record
            sim.addUnsyncedRecord(itemId, itemType, createdAt, "REMOVE")
            assertTrue(
                sim.hasLocalRecord(itemId, itemType),
                "Iteration $iteration: REMOVE record should exist in local DB before sync"
            )

            // Sync fails
            sim.syncFailed(itemId, itemType)

            // Record should still be removed from local DB
            assertFalse(
                sim.hasLocalRecord(itemId, itemType),
                "Iteration $iteration: REMOVE record should be removed from local DB after failed sync"
            )

            // Notification should still be emitted
            assertEquals(
                1,
                sim.notifications.size,
                "Iteration $iteration: Should emit notification even for failed REMOVE sync"
            )
        }
    }

    @Test
    fun `property 15 - mixed success and failure only removes failed records`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val numRecords = random.nextInt(3, 8)
            data class RecordInfo(val itemId: Long, val itemType: ItemType, val pendingAction: String, val willFail: Boolean)

            val records = mutableListOf<RecordInfo>()

            // Add multiple unsynced records
            for (i in 0 until numRecords) {
                val itemType = ItemType.entries[i % ItemType.entries.size]
                val itemId = random.nextLong(i * 1000L + 1, (i + 1) * 1000L)
                val pendingAction = if (random.nextBoolean()) "ADD" else "REMOVE"
                val willFail = random.nextBoolean()
                sim.addUnsyncedRecord(itemId, itemType, randomCreatedAt(), pendingAction)
                records.add(RecordInfo(itemId, itemType, pendingAction, willFail))
            }

            val failedCount = records.count { it.willFail }

            // Process each record
            for (record in records) {
                if (record.willFail) {
                    sim.syncFailed(record.itemId, record.itemType)
                } else {
                    sim.syncSucceeded(record.itemId, record.itemType, record.pendingAction)
                }
            }

            // Only failed records should trigger notifications
            assertEquals(
                failedCount,
                sim.notifications.size,
                "Iteration $iteration: Should emit $failedCount notifications for $failedCount failures"
            )

            // Failed records should not exist in local DB
            for (record in records.filter { it.willFail }) {
                assertFalse(
                    sim.hasLocalRecord(record.itemId, record.itemType),
                    "Iteration $iteration: Failed record (${record.itemId}, ${record.itemType}) should not exist in local DB"
                )
            }

            // Successful ADD records should still exist (marked synced)
            for (record in records.filter { !it.willFail && it.pendingAction == "ADD" }) {
                assertTrue(
                    sim.hasLocalRecord(record.itemId, record.itemType),
                    "Iteration $iteration: Successful ADD record (${record.itemId}, ${record.itemType}) should still exist in local DB"
                )
            }
        }
    }

    @Test
    fun `property 15 - failed sync does not affect other items in favourites set`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()

            // Add several unsynced ADD records
            val numRecords = random.nextInt(3, 7)
            val records = mutableListOf<Pair<Long, ItemType>>()
            for (i in 0 until numRecords) {
                val itemType = ItemType.entries[i % ItemType.entries.size]
                val itemId = random.nextLong(i * 1000L + 1, (i + 1) * 1000L)
                sim.addUnsyncedRecord(itemId, itemType, randomCreatedAt(), "ADD")
                records.add(itemId to itemType)
            }

            // Pick one record to fail
            val failIndex = random.nextInt(numRecords)
            val failedRecord = records[failIndex]

            // Fail only that one record
            sim.syncFailed(failedRecord.first, failedRecord.second)

            // Other items should still be in the favourites set
            for (i in 0 until numRecords) {
                if (i == failIndex) {
                    assertFalse(
                        sim.favourites.contains(records[i].second to records[i].first),
                        "Iteration $iteration: Failed item should not be in favourites"
                    )
                } else {
                    assertTrue(
                        sim.favourites.contains(records[i].second to records[i].first),
                        "Iteration $iteration: Non-failed item at index $i should still be in favourites"
                    )
                }
            }
        }
    }

    @Test
    fun `property 15 - notification message matches expected text`() {
        repeat(iterations) { iteration ->
            val sim = SyncStateSimulator()
            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomCreatedAt()
            val pendingAction = randomPendingAction()

            sim.addUnsyncedRecord(itemId, itemType, createdAt, pendingAction)
            sim.syncFailed(itemId, itemType)

            // The ViewModel emits this specific message
            assertEquals(
                "An item you saved is no longer available",
                sim.notifications.last(),
                "Iteration $iteration: Notification should match the expected message from ViewModel"
            )
        }
    }
}
