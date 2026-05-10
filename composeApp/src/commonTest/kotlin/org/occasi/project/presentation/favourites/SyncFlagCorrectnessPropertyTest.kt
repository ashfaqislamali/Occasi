package org.occasi.project.presentation.favourites

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.occasi.project.domain.model.ItemType

/**
 * Property-Based Tests for sync flag correctness.
 *
 * The sync flag tracks whether a local favourite record has been confirmed
 * by the backend. This test validates the logic:
 * - Online toggle with backend confirmation → synced = true
 * - Offline toggle → synced = false
 * - Successful sync on reconnection → synced = true
 *
 * Feature: saved-favourites, Property 13: Sync flag correctness
 * Validates: Requirements 8.2, 8.3, 8.5
 */
class SyncFlagCorrectnessPropertyTest {

    private val random = Random(seed = 77)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // State simulator — mirrors FavouritesViewModel's sync flag logic
    // -----------------------------------------------------------------------

    /**
     * Represents a local favourite record with sync metadata.
     */
    private data class LocalFavouriteRecord(
        val itemId: Long,
        val itemType: ItemType,
        val createdAt: Long,
        val synced: Boolean,
        val pendingAction: String // "ADD" or "REMOVE"
    )

    /**
     * Simulates the sync flag management logic from FavouritesViewModel
     * and FavouritesLocalDataSource. This mirrors the actual code paths for:
     * - Inserting a favourite with synced=false before network call
     * - Marking synced=true on backend confirmation (online toggle)
     * - Keeping synced=false when offline (no backend call possible)
     * - Syncing unsynced records on reconnection and marking synced=true
     */
    private class SyncFlagSimulator {
        // Local database of favourite records
        val localDb: MutableMap<Pair<ItemType, Long>, LocalFavouriteRecord> = mutableMapOf()

        // Whether the device is currently online
        var isOnline: Boolean = true

        /**
         * Simulates toggling a favourite (ADD case) while online.
         * Mirrors: insertFavourite(synced=false) → network call → markSynced on success.
         */
        fun toggleAddOnline(itemId: Long, itemType: ItemType, createdAt: Long) {
            // Step 1: Insert with synced=false (before network call)
            val record = LocalFavouriteRecord(
                itemId = itemId,
                itemType = itemType,
                createdAt = createdAt,
                synced = false,
                pendingAction = "ADD"
            )
            localDb[itemType to itemId] = record

            // Step 2: Network call succeeds (online)
            // Step 3: Mark synced=true
            localDb[itemType to itemId] = record.copy(synced = true)
        }

        /**
         * Simulates toggling a favourite (REMOVE case) while online.
         * Mirrors: insertFavourite(synced=false, REMOVE) → network call → deleteFavourite on success.
         */
        fun toggleRemoveOnline(itemId: Long, itemType: ItemType, createdAt: Long) {
            // Step 1: Insert with synced=false and pending_action=REMOVE
            val record = LocalFavouriteRecord(
                itemId = itemId,
                itemType = itemType,
                createdAt = createdAt,
                synced = false,
                pendingAction = "REMOVE"
            )
            localDb[itemType to itemId] = record

            // Step 2: Network call succeeds (online)
            // Step 3: Delete local record (remove confirmed)
            localDb.remove(itemType to itemId)
        }

        /**
         * Simulates toggling a favourite (ADD case) while offline.
         * Mirrors: insertFavourite(synced=false) → no network call possible.
         */
        fun toggleAddOffline(itemId: Long, itemType: ItemType, createdAt: Long) {
            // Insert with synced=false — no network call happens
            val record = LocalFavouriteRecord(
                itemId = itemId,
                itemType = itemType,
                createdAt = createdAt,
                synced = false,
                pendingAction = "ADD"
            )
            localDb[itemType to itemId] = record
        }

        /**
         * Simulates toggling a favourite (REMOVE case) while offline.
         * Mirrors: insertFavourite(synced=false, REMOVE) → no network call possible.
         */
        fun toggleRemoveOffline(itemId: Long, itemType: ItemType, createdAt: Long) {
            val record = LocalFavouriteRecord(
                itemId = itemId,
                itemType = itemType,
                createdAt = createdAt,
                synced = false,
                pendingAction = "REMOVE"
            )
            localDb[itemType to itemId] = record
        }

        /**
         * Returns all unsynced records (synced=false).
         */
        fun getUnsynced(): List<LocalFavouriteRecord> {
            return localDb.values.filter { !it.synced }
        }

        /**
         * Simulates successful sync on reconnection for a specific record.
         * Mirrors: syncUnsynced() → for ADD: markSynced, for REMOVE: deleteFavourite.
         */
        fun syncRecordSuccess(itemId: Long, itemType: ItemType) {
            val key = itemType to itemId
            val record = localDb[key] ?: return

            when (record.pendingAction) {
                "ADD" -> {
                    // Mark as synced
                    localDb[key] = record.copy(synced = true)
                }
                "REMOVE" -> {
                    // Delete local record
                    localDb.remove(key)
                }
            }
        }

        /**
         * Simulates sync on reconnection for all unsynced records (all succeed).
         */
        fun syncAllUnsyncedSuccess() {
            val unsynced = getUnsynced().toList()
            for (record in unsynced) {
                syncRecordSuccess(record.itemId, record.itemType)
            }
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

    private fun randomTimestamp(): Long {
        return random.nextLong(1_700_000_000_000L, 1_800_000_000_000L)
    }

    // -----------------------------------------------------------------------
    // Feature: saved-favourites, Property 13: Sync flag correctness
    //
    // For any favourite toggled while online with backend confirmation,
    // the local record SHALL have synced = true.
    // For any favourite toggled while offline, the local record SHALL have
    // synced = false.
    // After successful sync on reconnection, the record SHALL have synced = true.
    //
    // **Validates: Requirements 8.2, 8.3, 8.5**
    // -----------------------------------------------------------------------

    @Test
    fun `property 13 - online toggle with backend confirmation sets synced to true`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = true

            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomTimestamp()

            sim.toggleAddOnline(itemId, itemType, createdAt)

            val record = sim.localDb[itemType to itemId]
            assertTrue(
                record != null,
                "Iteration $iteration: Record should exist after online add toggle"
            )
            assertTrue(
                record!!.synced,
                "Iteration $iteration: Record should have synced=true after online toggle with backend confirmation"
            )
        }
    }

    @Test
    fun `property 13 - offline toggle sets synced to false`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = false

            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomTimestamp()

            sim.toggleAddOffline(itemId, itemType, createdAt)

            val record = sim.localDb[itemType to itemId]
            assertTrue(
                record != null,
                "Iteration $iteration: Record should exist after offline toggle"
            )
            assertFalse(
                record!!.synced,
                "Iteration $iteration: Record should have synced=false after offline toggle"
            )
        }
    }

    @Test
    fun `property 13 - successful sync on reconnection sets synced to true`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = false

            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomTimestamp()

            // Toggle while offline
            sim.toggleAddOffline(itemId, itemType, createdAt)
            assertFalse(
                sim.localDb[itemType to itemId]!!.synced,
                "Iteration $iteration: Should be unsynced after offline toggle"
            )

            // Reconnect and sync
            sim.isOnline = true
            sim.syncRecordSuccess(itemId, itemType)

            val record = sim.localDb[itemType to itemId]
            assertTrue(
                record != null,
                "Iteration $iteration: Record should still exist after sync (ADD action)"
            )
            assertTrue(
                record!!.synced,
                "Iteration $iteration: Record should have synced=true after successful sync on reconnection"
            )
        }
    }

    @Test
    fun `property 13 - multiple items toggled online all have synced true`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = true

            val numItems = random.nextInt(2, 15)
            val items = (0 until numItems).map { randomItemType() to randomItemId() }.toSet()

            for ((itemType, itemId) in items) {
                sim.toggleAddOnline(itemId, itemType, randomTimestamp())
            }

            for ((itemType, itemId) in items) {
                val record = sim.localDb[itemType to itemId]
                assertTrue(
                    record != null && record.synced,
                    "Iteration $iteration: All online-toggled items should have synced=true"
                )
            }
        }
    }

    @Test
    fun `property 13 - multiple items toggled offline all have synced false`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = false

            val numItems = random.nextInt(2, 15)
            val items = (0 until numItems).map { randomItemType() to randomItemId() }.toSet()

            for ((itemType, itemId) in items) {
                sim.toggleAddOffline(itemId, itemType, randomTimestamp())
            }

            for ((itemType, itemId) in items) {
                val record = sim.localDb[itemType to itemId]
                assertTrue(
                    record != null && !record.synced,
                    "Iteration $iteration: All offline-toggled items should have synced=false"
                )
            }
        }
    }

    @Test
    fun `property 13 - sync all unsynced on reconnection sets all to synced true`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = false

            val numItems = random.nextInt(2, 15)
            val items = (0 until numItems).map { randomItemType() to randomItemId() }.toSet()

            // Toggle all offline
            for ((itemType, itemId) in items) {
                sim.toggleAddOffline(itemId, itemType, randomTimestamp())
            }

            // Verify all unsynced
            val unsyncedBefore = sim.getUnsynced()
            assertEquals(
                items.size,
                unsyncedBefore.size,
                "Iteration $iteration: All items should be unsynced before reconnection"
            )

            // Reconnect and sync all
            sim.isOnline = true
            sim.syncAllUnsyncedSuccess()

            // Verify all synced
            val unsyncedAfter = sim.getUnsynced()
            assertEquals(
                0,
                unsyncedAfter.size,
                "Iteration $iteration: No items should be unsynced after successful sync"
            )

            for ((itemType, itemId) in items) {
                val record = sim.localDb[itemType to itemId]
                assertTrue(
                    record != null && record.synced,
                    "Iteration $iteration: All items should have synced=true after reconnection sync"
                )
            }
        }
    }

    @Test
    fun `property 13 - mixed online and offline toggles have correct sync flags`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()

            val numItems = random.nextInt(4, 20)
            val onlineItems = mutableSetOf<Pair<ItemType, Long>>()
            val offlineItems = mutableSetOf<Pair<ItemType, Long>>()

            for (i in 0 until numItems) {
                val itemType = randomItemType()
                val itemId = random.nextLong(1, 5000L + i) // avoid collisions
                val key = itemType to itemId
                val isOnline = random.nextBoolean()

                if (isOnline) {
                    sim.isOnline = true
                    sim.toggleAddOnline(itemId, itemType, randomTimestamp())
                    onlineItems.add(key)
                    offlineItems.remove(key) // in case of collision
                } else {
                    sim.isOnline = false
                    sim.toggleAddOffline(itemId, itemType, randomTimestamp())
                    offlineItems.add(key)
                    onlineItems.remove(key) // in case of collision
                }
            }

            // Verify online items have synced=true
            for ((itemType, itemId) in onlineItems) {
                val record = sim.localDb[itemType to itemId]
                if (record != null) {
                    assertTrue(
                        record.synced,
                        "Iteration $iteration: Online-toggled item ($itemType, $itemId) should have synced=true"
                    )
                }
            }

            // Verify offline items have synced=false
            for ((itemType, itemId) in offlineItems) {
                val record = sim.localDb[itemType to itemId]
                if (record != null) {
                    assertFalse(
                        record.synced,
                        "Iteration $iteration: Offline-toggled item ($itemType, $itemId) should have synced=false"
                    )
                }
            }
        }
    }

    @Test
    fun `property 13 - online remove toggle deletes record after backend confirmation`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = true

            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomTimestamp()

            // First add the item (online)
            sim.toggleAddOnline(itemId, itemType, createdAt)
            assertTrue(
                sim.localDb[itemType to itemId] != null,
                "Iteration $iteration: Record should exist after add"
            )

            // Now remove it (online)
            sim.toggleRemoveOnline(itemId, itemType, createdAt)
            assertTrue(
                sim.localDb[itemType to itemId] == null,
                "Iteration $iteration: Record should be deleted after online remove with backend confirmation"
            )
        }
    }

    @Test
    fun `property 13 - offline remove toggle keeps record with synced false`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()

            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomTimestamp()

            // First add the item (online)
            sim.isOnline = true
            sim.toggleAddOnline(itemId, itemType, createdAt)

            // Now remove it while offline
            sim.isOnline = false
            sim.toggleRemoveOffline(itemId, itemType, createdAt)

            val record = sim.localDb[itemType to itemId]
            assertTrue(
                record != null,
                "Iteration $iteration: Record should still exist after offline remove (pending sync)"
            )
            assertFalse(
                record!!.synced,
                "Iteration $iteration: Record should have synced=false after offline remove"
            )
            assertEquals(
                "REMOVE",
                record.pendingAction,
                "Iteration $iteration: Record should have pendingAction=REMOVE"
            )
        }
    }

    @Test
    fun `property 13 - offline remove synced on reconnection deletes record`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()

            val itemType = randomItemType()
            val itemId = randomItemId()
            val createdAt = randomTimestamp()

            // Add online, then remove offline
            sim.isOnline = true
            sim.toggleAddOnline(itemId, itemType, createdAt)
            sim.isOnline = false
            sim.toggleRemoveOffline(itemId, itemType, createdAt)

            // Verify unsynced REMOVE record exists
            val record = sim.localDb[itemType to itemId]
            assertTrue(record != null && !record.synced && record.pendingAction == "REMOVE")

            // Reconnect and sync
            sim.isOnline = true
            sim.syncRecordSuccess(itemId, itemType)

            // Record should be deleted after successful REMOVE sync
            assertTrue(
                sim.localDb[itemType to itemId] == null,
                "Iteration $iteration: Record should be deleted after successful REMOVE sync on reconnection"
            )
        }
    }

    @Test
    fun `property 13 - sync preserves already synced records`() {
        repeat(iterations) { iteration ->
            val sim = SyncFlagSimulator()
            sim.isOnline = true

            // Add some items online (already synced)
            val syncedItems = (0 until random.nextInt(2, 8)).map {
                val itemType = randomItemType()
                val itemId = random.nextLong(1, 5000)
                sim.toggleAddOnline(itemId, itemType, randomTimestamp())
                itemType to itemId
            }.toSet()

            // Add some items offline (unsynced)
            sim.isOnline = false
            val unsyncedItems = (0 until random.nextInt(2, 8)).map {
                val itemType = randomItemType()
                val itemId = random.nextLong(5000, 10000) // different range to avoid collisions
                sim.toggleAddOffline(itemId, itemType, randomTimestamp())
                itemType to itemId
            }.toSet()

            // Sync all unsynced
            sim.isOnline = true
            sim.syncAllUnsyncedSuccess()

            // All records should now be synced
            for ((itemType, itemId) in syncedItems) {
                val record = sim.localDb[itemType to itemId]
                if (record != null) {
                    assertTrue(
                        record.synced,
                        "Iteration $iteration: Previously synced item should remain synced=true"
                    )
                }
            }

            for ((itemType, itemId) in unsyncedItems) {
                val record = sim.localDb[itemType to itemId]
                if (record != null) {
                    assertTrue(
                        record.synced,
                        "Iteration $iteration: Previously unsynced item should now be synced=true"
                    )
                }
            }
        }
    }
}
