package org.occasi.project.presentation.favourites

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.occasi.project.data.remote.dto.FavouriteItemDto

/**
 * Property-Based Tests for Saved screen grouping and sorting logic.
 *
 * The SavedScreen groups favourite items by itemType with section headers
 * ("Henna Artists", "Henna Designs", "Invitation Cards") and sorts items
 * within each group by createdAt descending.
 *
 * These tests validate the LOGIC of grouping and sorting, not the UI composable.
 *
 * Feature: saved-favourites, Property 12: Favourites grouped by type and sorted within groups
 * Validates: Requirements 6.1, 6.2
 */
class SavedScreenGroupingPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Grouping/sorting logic — mirrors SavedScreen's SavedItemsList logic
    // -----------------------------------------------------------------------

    private val sectionOrder = listOf("ARTIST", "DESIGN", "CARD")
    private val sectionHeaders = mapOf(
        "ARTIST" to "Henna Artists",
        "DESIGN" to "Henna Designs",
        "CARD" to "Invitation Cards"
    )

    /**
     * Applies the same grouping and sorting logic as SavedScreen's SavedItemsList.
     * Groups items by itemType, orders sections by ARTIST → DESIGN → CARD,
     * and sorts within each section by createdAt descending.
     */
    private fun groupAndSort(items: List<FavouriteItemDto>): List<Pair<String, List<FavouriteItemDto>>> {
        val groupedByType = items.groupBy { it.itemType }
        return sectionOrder.mapNotNull { type ->
            groupedByType[type]?.let { typeItems ->
                val sorted = typeItems.sortedByDescending { it.createdAt }
                sectionHeaders[type]!! to sorted
            }
        }
    }

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private fun randomItemType(): String {
        return sectionOrder[random.nextInt(sectionOrder.size)]
    }

    private fun randomTimestamp(): String {
        // Generate ISO-like timestamps with varying dates for sorting
        val year = 2024
        val month = random.nextInt(1, 13)
        val day = random.nextInt(1, 29)
        val hour = random.nextInt(0, 24)
        val minute = random.nextInt(0, 60)
        val second = random.nextInt(0, 60)
        return "%04d-%02d-%02dT%02d:%02d:%02d".format(year, month, day, hour, minute, second)
    }

    private fun randomFavouriteItem(
        itemType: String = randomItemType(),
        createdAt: String = randomTimestamp()
    ): FavouriteItemDto {
        return FavouriteItemDto(
            itemId = random.nextLong(1, 10000),
            itemType = itemType,
            createdAt = createdAt,
            name = "Item ${random.nextInt(1000)}",
            imageUrl = "https://example.com/img/${random.nextInt(1000)}.jpg",
            price = random.nextInt(100, 10000)
        )
    }

    private fun randomFavouritesList(size: Int = random.nextInt(1, 30)): List<FavouriteItemDto> {
        return (0 until size).map { randomFavouriteItem() }
    }

    // -----------------------------------------------------------------------
    // Feature: saved-favourites, Property 12: Favourites grouped by type and sorted within groups
    //
    // For any list of favourite items with mixed types and timestamps,
    // grouping by itemType produces sections for each present type, and
    // within each section items are sorted by created_at descending.
    //
    // **Validates: Requirements 6.1, 6.2**
    // -----------------------------------------------------------------------

    @Test
    fun `property 12 - grouping produces sections only for present types`() {
        repeat(iterations) { iteration ->
            val items = randomFavouritesList()
            val grouped = groupAndSort(items)

            val presentTypes = items.map { it.itemType }.toSet()
            val groupedTypes = grouped.map { (header, _) ->
                sectionHeaders.entries.first { it.value == header }.key
            }.toSet()

            assertEquals(
                presentTypes,
                groupedTypes,
                "Iteration $iteration: Grouped sections should contain exactly the types present in the input"
            )
        }
    }

    @Test
    fun `property 12 - all items are preserved after grouping`() {
        repeat(iterations) { iteration ->
            val items = randomFavouritesList()
            val grouped = groupAndSort(items)

            val totalGroupedItems = grouped.sumOf { (_, sectionItems) -> sectionItems.size }

            assertEquals(
                items.size,
                totalGroupedItems,
                "Iteration $iteration: Total items after grouping ($totalGroupedItems) should equal input size (${items.size})"
            )
        }
    }

    @Test
    fun `property 12 - items within each section have matching type`() {
        repeat(iterations) { iteration ->
            val items = randomFavouritesList()
            val grouped = groupAndSort(items)

            for ((header, sectionItems) in grouped) {
                val expectedType = sectionHeaders.entries.first { it.value == header }.key
                for (item in sectionItems) {
                    assertEquals(
                        expectedType,
                        item.itemType,
                        "Iteration $iteration: Item in section '$header' should have type '$expectedType' but has '${item.itemType}'"
                    )
                }
            }
        }
    }

    @Test
    fun `property 12 - items within each section are sorted by createdAt descending`() {
        repeat(iterations) { iteration ->
            val items = randomFavouritesList(random.nextInt(2, 30))
            val grouped = groupAndSort(items)

            for ((header, sectionItems) in grouped) {
                for (i in 0 until sectionItems.size - 1) {
                    assertTrue(
                        sectionItems[i].createdAt >= sectionItems[i + 1].createdAt,
                        "Iteration $iteration: In section '$header', item at index $i (createdAt=${sectionItems[i].createdAt}) " +
                                "should be >= item at index ${i + 1} (createdAt=${sectionItems[i + 1].createdAt})"
                    )
                }
            }
        }
    }

    @Test
    fun `property 12 - sections follow defined order ARTIST then DESIGN then CARD`() {
        repeat(iterations) { iteration ->
            // Generate items with all three types present
            val items = listOf(
                randomFavouriteItem(itemType = "ARTIST"),
                randomFavouriteItem(itemType = "DESIGN"),
                randomFavouriteItem(itemType = "CARD"),
            ) + randomFavouritesList(random.nextInt(0, 15))

            val grouped = groupAndSort(items)
            val sectionTypes = grouped.map { (header, _) ->
                sectionHeaders.entries.first { it.value == header }.key
            }

            // Verify order matches sectionOrder for present types
            val expectedOrder = sectionOrder.filter { it in sectionTypes }
            assertEquals(
                expectedOrder,
                sectionTypes,
                "Iteration $iteration: Section order should be ARTIST → DESIGN → CARD, got $sectionTypes"
            )
        }
    }

    @Test
    fun `property 12 - empty input produces no sections`() {
        repeat(iterations) { _ ->
            val grouped = groupAndSort(emptyList())
            assertTrue(
                grouped.isEmpty(),
                "Empty input should produce no sections"
            )
        }
    }

    @Test
    fun `property 12 - single type input produces exactly one section`() {
        repeat(iterations) { iteration ->
            val type = randomItemType()
            val items = (0 until random.nextInt(1, 10)).map { randomFavouriteItem(itemType = type) }
            val grouped = groupAndSort(items)

            assertEquals(
                1,
                grouped.size,
                "Iteration $iteration: Single type input should produce exactly one section"
            )
            assertEquals(
                sectionHeaders[type],
                grouped[0].first,
                "Iteration $iteration: Section header should match the type"
            )
        }
    }

    @Test
    fun `property 12 - items with same createdAt maintain stable grouping`() {
        repeat(iterations) { iteration ->
            val timestamp = randomTimestamp()
            val items = sectionOrder.flatMap { type ->
                (0 until random.nextInt(1, 5)).map {
                    randomFavouriteItem(itemType = type, createdAt = timestamp)
                }
            }

            val grouped = groupAndSort(items)

            // All items should still be correctly grouped by type
            for ((header, sectionItems) in grouped) {
                val expectedType = sectionHeaders.entries.first { it.value == header }.key
                for (item in sectionItems) {
                    assertEquals(
                        expectedType,
                        item.itemType,
                        "Iteration $iteration: Even with same timestamps, items should be grouped by type"
                    )
                }
            }
        }
    }

    @Test
    fun `property 12 - section headers use correct display names`() {
        repeat(iterations) { iteration ->
            val items = listOf(
                randomFavouriteItem(itemType = "ARTIST"),
                randomFavouriteItem(itemType = "DESIGN"),
                randomFavouriteItem(itemType = "CARD")
            )
            val grouped = groupAndSort(items)

            val headers = grouped.map { it.first }
            val expectedHeaders = listOf("Henna Artists", "Henna Designs", "Invitation Cards")

            assertEquals(
                expectedHeaders,
                headers,
                "Iteration $iteration: Section headers should be 'Henna Artists', 'Henna Designs', 'Invitation Cards'"
            )
        }
    }

    @Test
    fun `property 12 - grouping count per type matches input count per type`() {
        repeat(iterations) { iteration ->
            val items = randomFavouritesList(random.nextInt(5, 25))
            val grouped = groupAndSort(items)

            val inputCountByType = items.groupBy { it.itemType }.mapValues { it.value.size }

            for ((header, sectionItems) in grouped) {
                val type = sectionHeaders.entries.first { it.value == header }.key
                assertEquals(
                    inputCountByType[type],
                    sectionItems.size,
                    "Iteration $iteration: Section '$header' should have ${inputCountByType[type]} items but has ${sectionItems.size}"
                )
            }
        }
    }
}
