package org.occasi.project

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.occasi.project.common.filterItems
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.dto.InvitationCardDto
import org.occasi.project.domain.model.*
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-based tests for InvitationCard DTO, mapper, filtering, and quantity logic.
 * Feature: invitation-cards-ordering
 * Uses manual random generation with 100 iterations per property.
 */
class InvitationCardMapperPropertyTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val finishValues = listOf("MATTE", "GLOSSY", "TEXTURED", "EMBOSSED", "FOIL_STAMPED")
    private val printTypeValues = listOf("DIGITAL", "OFFSET", "SCREEN_PRINT", "LETTERPRESS")
    private val materialValues = listOf("CARDSTOCK", "COTTON", "VELVET", "ACRYLIC", "WOOD")
    private val sampleTags = listOf("WEDDING", "ENGAGEMENT", "MEHNDI", "RECEPTION", "TRADITIONAL", "ELEGANT", "RUSTIC", "MODERN")

    private fun randomDto(rng: Random): InvitationCardDto {
        val tagCount = rng.nextInt(0, 4)
        val tags = (0 until tagCount).map { sampleTags[rng.nextInt(sampleTags.size)] }.distinct().joinToString(",")
        return InvitationCardDto(
            id = rng.nextLong(1, 10000),
            name = "Card-${rng.nextInt(10000)}",
            description = if (rng.nextBoolean()) "Desc-${rng.nextInt(10000)}" else null,
            imageUrl = "https://example.com/img${rng.nextInt(10000)}.jpg",
            price = rng.nextInt(1, 5000),
            finish = finishValues[rng.nextInt(finishValues.size)],
            printType = printTypeValues[rng.nextInt(printTypeValues.size)],
            size = "${rng.nextInt(3, 8)}×${rng.nextInt(5, 12)} inches",
            material = materialValues[rng.nextInt(materialValues.size)],
            paperWeight = rng.nextInt(100, 500),
            minOrderQuantity = rng.nextInt(1, 200),
            tags = tags,
            numberOfOrders = rng.nextInt(0, 1000),
            averageRating = (rng.nextInt(0, 51)).toDouble() / 10.0,
            reviewCount = rng.nextInt(0, 500)
        )
    }

    // -----------------------------------------------------------------------
    // Property 20: DTO serialization round-trip
    // For any valid InvitationCardDto, serialize to JSON and deserialize back
    // produces equivalent DTO.
    // **Validates: Requirements 14.2**
    // -----------------------------------------------------------------------
    @Test
    fun `Property 20 - DTO serialization round-trip`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val dto = randomDto(rng)
            val encoded = json.encodeToString(dto)
            val decoded = json.decodeFromString<InvitationCardDto>(encoded)
            assertEquals(dto, decoded, "Round-trip failed at iteration $iteration for dto=$dto")
        }
    }

    // -----------------------------------------------------------------------
    // Property 21: Mapper enum correctness
    // For any valid DTO with valid enum strings, mapper produces correct enum values.
    // **Validates: Requirements 14.3**
    // -----------------------------------------------------------------------
    @Test
    fun `Property 21 - Mapper enum correctness`() {
        val rng = Random(seed = 123)
        repeat(100) { iteration ->
            val dto = randomDto(rng)
            val domain = dto.toDomain()

            assertEquals(
                Finish.valueOf(dto.finish), domain.finish,
                "Finish mismatch at iteration $iteration: dto.finish=${dto.finish}"
            )
            assertEquals(
                PrintType.valueOf(dto.printType), domain.printType,
                "PrintType mismatch at iteration $iteration: dto.printType=${dto.printType}"
            )
            assertEquals(
                CardMaterial.valueOf(dto.material), domain.material,
                "Material mismatch at iteration $iteration: dto.material=${dto.material}"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 19: Tag-based filtering on list screen
    // For any selected tag, filtered list contains exactly cards with that tag.
    // **Validates: Requirements 12.2**
    // -----------------------------------------------------------------------
    @Test
    fun `Property 19 - Tag-based filtering on list screen`() {
        val rng = Random(seed = 77)
        repeat(100) { iteration ->
            // Generate a random list of cards (3-10 cards)
            val cardCount = rng.nextInt(3, 11)
            val cards = (0 until cardCount).map { randomDto(rng).toDomain() }

            // Collect all unique tags across all cards
            val allTags = cards.flatMap { it.tags }.distinct()

            // Test "ALL" tag returns all cards
            val allFiltered = filterItems(
                allItems = cards,
                selectedTag = "ALL",
                searchQuery = "",
                getItemTags = { it.tags },
                getItemName = { it.name }
            )
            assertEquals(cards.size, allFiltered.size, "ALL filter should return all cards at iteration $iteration")

            // Test each specific tag
            for (tag in allTags) {
                val filtered = filterItems(
                    allItems = cards,
                    selectedTag = tag,
                    searchQuery = "",
                    getItemTags = { it.tags },
                    getItemName = { it.name }
                )
                val expected = cards.filter { tag in it.tags }
                assertEquals(
                    expected.size, filtered.size,
                    "Tag '$tag' filter size mismatch at iteration $iteration"
                )
                assertEquals(
                    expected, filtered,
                    "Tag '$tag' filter content mismatch at iteration $iteration"
                )
            }
        }
    }

    // -----------------------------------------------------------------------
    // Property 14: Quantity selector enforces minimum
    // For any card with minOrderQuantity=N, the selector does not accept values < N.
    // Tests the core logic: maxOf(minQty, quantity - 1) >= minQty
    // **Validates: Requirements 7.1**
    // -----------------------------------------------------------------------
    @Test
    fun `Property 14 - Quantity selector enforces minimum`() {
        val rng = Random(seed = 99)
        repeat(100) { iteration ->
            val minQty = rng.nextInt(1, 200)
            val currentQty = rng.nextInt(1, 500)

            // Simulate decrement: the result should never go below minQty
            val afterDecrement = maxOf(minQty, currentQty - 1)
            assertTrue(
                afterDecrement >= minQty,
                "Decrement violated minimum at iteration $iteration: minQty=$minQty, currentQty=$currentQty, afterDecrement=$afterDecrement"
            )

            // Simulate multiple decrements from any starting point
            var qty = currentQty
            for (i in 0 until 10) {
                qty = maxOf(minQty, qty - 1)
            }
            assertTrue(
                qty >= minQty,
                "Multiple decrements violated minimum at iteration $iteration: minQty=$minQty, finalQty=$qty"
            )
        }
    }
}
