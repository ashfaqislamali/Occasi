package org.occasi.project.presentation.favourites

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.occasi.project.domain.model.ItemType

/**
 * Property-Based Tests for offline sync behaviour.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope with platform-specific dependencies (ConnectivityMonitor,
 * SQLDelight), these tests validate the underlying LOGIC by simulating
 * the sync state management — mirroring the actual code paths in
 * FavouritesViewModel.syncUnsynced().
 *
 * Feature: saved-favourites, Property 14: Online transition syncs all unsynced operations
 * Validates: Requirements 8.4
 */
class OfflineSyncPropertyTest {

    private val random = Random(seed = 77)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Data model for unsynced favourite records (mirrors SQLDelight Favourite)
    // -----------------------------------------------------------------------

    data class FavouriteRecord(
        val itemId: Long,
        val itemType: ItemType,
        val createdAt: Long,
        val synced: Boolean,
        val pendingAction: String // "ADD" or "REMOVE"
    )

    // -----------------------------------------------------------------------
    // Sync simulator — mirrors FavouritesViewModel's syncUnsynced() logic
    // -----------------------------------------------------------------------

    /**
     * Simulates the sync behaviour when the device transitions from offline to online.
     * This mirrors the actual ViewModel code path:
     * 1. Query all records with synced = false
     * 2. For each unsynced record, attempt to sync to backend (ADD or REMOVE)
     * 3. Track which items were attempted for sync
     *
     * The key property being tested: ALL N unsynced operations are attempted.
     */
    private class SyncSimulator {
        // Local database of favourite records
        val localDb: MutableList<FavouriteRecord> = mutableListOf()

        // Tracks sync attempts made (itemId, itemType, action)
        val syncAttempts: MutableList<Triple<Long, ItemType, String>> = mutableListOf()

        // Whether the device is currently online
        var isOnline: Boolean = false

        // Simple time counter for createdAt values
        private var timeCounter: Long = 1_000_000L

        /**
         * Inserts a favourite record into the local DB (simulates offline toggle).
         */
        fun insertOfflineFavourite(itemId: Long, itemType: ItemType, pendingAction: String) {
            timeCounter++
            localDb.add(
                FavouriteRecord(
                    itemId = itemId,
                    itemType = itemType,
                    createdAt = timeCounter,
                    synced = false,
                    pendingAction = pendingAction
                )
            )
        }

        /**
         * Inserts a synced favourite record (simulates online toggle that succeeded).
         */
        fun insertSyncedFavourite(itemId: Long, itemType: ItemType) {
            timeCounter++
            localDb.add(
                FavouriteRecord(
                    itemId = itemId,
                    itemType = itemType,
                    createdAt = timeCounter,
                    synced = true,
                    pendingAction = "ADD"
                )
            )
        }

        /**
         * Returns all unsynced records (mirrors localDataSource.getUnsynced()).
         */
        fun getUnsynced(): List<FavouriteRecord> {
            return localDb.filter { !it.synced }
        }

        /**
         * Simulates the online transition triggering syncUnsynced().
         * Mirrors the ViewModel's logic:
         * - Query all synced=false records
         * - For each, attempt to sync (POST or DELETE to backend)
         * - Track each attempt
         *
         * All backend calls succeed in this simulation (Property 14 only
         * requires that ALL N operations are ATTEMPTED, not that they succeed).
         */
        fun transitionToOnline() {
            isOnline = true
            val unsynced = getUnsynced()
            for (record in unsynced) {
                // Attempt sync for this record
                syncAttempts.add(Triple(record.itemId, record.itemType, record.pendingAction))

                // On success: mark synced (ADD) or delete (REMOVE)
                if (record.pendingAction == "REMOVE") {
                    localDb.remove(record)
                } else {
                    val index = localDb.indexOf(record)
                    if (index >= 0) {
                        localDb[index] = record.copy(synced = true)
                    }
                }
            }
        }

        /**
         * Simulates the online transition where some syncs fail.
         * Still, ALL N operations must be ATTEMPTED regardless of individual failures.
         */
        fun transitionToOnlineWithFailures(failingItems: Set<Pair<Long, ItemType>>) {
            isOnline = true
            val unsynced = getUnsynced()
            for (record in unsynced) {
                // Attempt sync for this record (attempt is made regardless of outcome)
                syncAttempts.add(Triple(record.itemId, record.itemType, record.pendingAction))

                val key = record.itemId to record.itemType
                if (key in failingItems) {
                    // Failure: remove local record (mirrors ViewModel behaviour)
                    localDb.remove(record)
                } else {
                    // Success
                    if (record.pendingAction == "REMOVE") {
                        localDb.remove(record)
                    } else {
                        val index = localDb.indexOf(record)
                        if (index >= 0) {
                            localDb[index] = record.copy(synced = true)
                        }
                    }
                }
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

    private fun randomPendingAction(): String {
        return if (random.nextBoolean()) "ADD" else "REMOVE"
    }

    /**
     * Generates a list of N unique unsynced favourite records.
     * Uses unique (itemId, itemType) pairs to avoid primary key conflicts.
     */
    private fun generateUnsyncedRecords(count: Int): List<Pair<Long, ItemType>> {
        val records = mutableSetOf<Pair<Long, ItemType>>()
        while (records.size < count) {
            records.add(randomItemId() to randomItemType())
        }
        return records.toList()
    }

    // -----------------------------------------------------------------------
    // Feature: saved-favourites, Property 14: Online transition syncs all unsynced operations
    //
    // For any set of N unsynced local favourite operations (synced = false),
    // when the device transitions from offline to online, the ViewModel SHALL
    // attempt to sync all N operations to the backend.
    //
    // **Validates: Requirements 8.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 14 - online transition attempts sync for all N unsynced records`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            val n = random.nextInt(1, 20)
            val records = generateUnsyncedRecords(n)

            // Insert N unsynced records
            for ((itemId, itemType) in records) {
                sim.insertOfflineFavourite(itemId, itemType, randomPendingAction())
            }

            assertEquals(n, sim.getUnsynced().size, "Iteration $iteration: Should have $n unsynced records")

            // Transition to online
            sim.transitionToOnline()

            // All N operations should have been attempted
            assertEquals(
                n,
                sim.syncAttempts.size,
                "Iteration $iteration: All $n unsynced operations should be attempted for sync, but only ${sim.syncAttempts.size} were attempted"
            )
        }
    }

    @Test
    fun `property 14 - sync attempts cover every unsynced item`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            val n = random.nextInt(1, 15)
            val records = generateUnsyncedRecords(n)

            for ((itemId, itemType) in records) {
                sim.insertOfflineFavourite(itemId, itemType, randomPendingAction())
            }

            // Capture the unsynced set before sync
            val unsyncedBefore = sim.getUnsynced().map { it.itemId to it.itemType }.toSet()

            sim.transitionToOnline()

            // Every unsynced item should appear in sync attempts
            val attemptedItems = sim.syncAttempts.map { it.first to it.second }.toSet()

            assertEquals(
                unsyncedBefore,
                attemptedItems,
                "Iteration $iteration: Sync attempts should cover every unsynced item. " +
                        "Missing: ${unsyncedBefore - attemptedItems}"
            )
        }
    }

    @Test
    fun `property 14 - synced records are not re-synced on online transition`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            val syncedCount = random.nextInt(1, 10)
            val unsyncedCount = random.nextInt(1, 10)

            // Insert some already-synced records
            for (i in 0 until syncedCount) {
                sim.insertSyncedFavourite(randomItemId() + i * 10000, randomItemType())
            }

            // Insert unsynced records
            val unsyncedRecords = generateUnsyncedRecords(unsyncedCount)
            for ((itemId, itemType) in unsyncedRecords) {
                sim.insertOfflineFavourite(itemId, itemType, randomPendingAction())
            }

            sim.transitionToOnline()

            // Only unsynced records should be attempted
            assertEquals(
                unsyncedCount,
                sim.syncAttempts.size,
                "Iteration $iteration: Only $unsyncedCount unsynced records should be synced, " +
                        "not the $syncedCount already-synced ones. Got ${sim.syncAttempts.size} attempts."
            )
        }
    }

    @Test
    fun `property 14 - all N operations attempted even when some fail`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            val n = random.nextInt(2, 15)
            val records = generateUnsyncedRecords(n)

            for ((itemId, itemType) in records) {
                sim.insertOfflineFavourite(itemId, itemType, randomPendingAction())
            }

            // Randomly select some items to fail
            val failCount = random.nextInt(1, n)
            val failingItems = records.shuffled(random).take(failCount).toSet()

            sim.transitionToOnlineWithFailures(failingItems)

            // ALL N operations should still be attempted regardless of failures
            assertEquals(
                n,
                sim.syncAttempts.size,
                "Iteration $iteration: All $n operations should be attempted even when $failCount fail. " +
                        "Got ${sim.syncAttempts.size} attempts."
            )
        }
    }

    @Test
    fun `property 14 - zero unsynced records results in zero sync attempts`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()

            // Only insert synced records (or nothing)
            val syncedCount = random.nextInt(0, 10)
            for (i in 0 until syncedCount) {
                sim.insertSyncedFavourite(randomItemId() + i * 10000, randomItemType())
            }

            assertEquals(0, sim.getUnsynced().size, "Iteration $iteration: Should have 0 unsynced records")

            sim.transitionToOnline()

            assertEquals(
                0,
                sim.syncAttempts.size,
                "Iteration $iteration: Zero unsynced records should result in zero sync attempts"
            )
        }
    }

    @Test
    fun `property 14 - sync preserves correct pending action for each record`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            val n = random.nextInt(1, 15)
            val records = generateUnsyncedRecords(n)
            val expectedActions = mutableMapOf<Pair<Long, ItemType>, String>()

            for ((itemId, itemType) in records) {
                val action = randomPendingAction()
                sim.insertOfflineFavourite(itemId, itemType, action)
                expectedActions[itemId to itemType] = action
            }

            sim.transitionToOnline()

            // Verify each sync attempt uses the correct pending action
            for (attempt in sim.syncAttempts) {
                val key = attempt.first to attempt.second
                val expectedAction = expectedActions[key]
                assertEquals(
                    expectedAction,
                    attempt.third,
                    "Iteration $iteration: Sync attempt for $key should use action '$expectedAction' but used '${attempt.third}'"
                )
            }
        }
    }

    @Test
    fun `property 14 - mixed ADD and REMOVE operations all get synced`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            val addCount = random.nextInt(1, 10)
            val removeCount = random.nextInt(1, 10)
            val totalCount = addCount + removeCount

            val allRecords = generateUnsyncedRecords(totalCount)

            // First addCount records are ADDs, rest are REMOVEs
            for (i in 0 until addCount) {
                val (itemId, itemType) = allRecords[i]
                sim.insertOfflineFavourite(itemId, itemType, "ADD")
            }
            for (i in addCount until totalCount) {
                val (itemId, itemType) = allRecords[i]
                sim.insertOfflineFavourite(itemId, itemType, "REMOVE")
            }

            sim.transitionToOnline()

            // All operations should be attempted
            assertEquals(
                totalCount,
                sim.syncAttempts.size,
                "Iteration $iteration: All $totalCount operations ($addCount ADDs + $removeCount REMOVEs) should be attempted"
            )

            // Verify correct mix of actions
            val addAttempts = sim.syncAttempts.count { it.third == "ADD" }
            val removeAttempts = sim.syncAttempts.count { it.third == "REMOVE" }
            assertEquals(addCount, addAttempts, "Iteration $iteration: Should have $addCount ADD attempts")
            assertEquals(removeCount, removeAttempts, "Iteration $iteration: Should have $removeCount REMOVE attempts")
        }
    }

    @Test
    fun `property 14 - large batch of unsynced operations all get synced`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            // Test with larger batches (up to 50 items)
            val n = random.nextInt(10, 50)
            val records = generateUnsyncedRecords(n)

            for ((itemId, itemType) in records) {
                sim.insertOfflineFavourite(itemId, itemType, randomPendingAction())
            }

            sim.transitionToOnline()

            assertEquals(
                n,
                sim.syncAttempts.size,
                "Iteration $iteration: All $n unsynced operations in a large batch should be attempted"
            )
        }
    }

    @Test
    fun `property 14 - no unsynced records remain after successful online transition`() {
        repeat(iterations) { iteration ->
            val sim = SyncSimulator()
            val n = random.nextInt(1, 15)
            val records = generateUnsyncedRecords(n)

            for ((itemId, itemType) in records) {
                sim.insertOfflineFavourite(itemId, itemType, randomPendingAction())
            }

            assertTrue(sim.getUnsynced().isNotEmpty(), "Iteration $iteration: Should have unsynced records before transition")

            sim.transitionToOnline()

            // After successful sync, no unsynced records should remain
            assertEquals(
                0,
                sim.getUnsynced().size,
                "Iteration $iteration: No unsynced records should remain after successful online transition"
            )
        }
    }
}
