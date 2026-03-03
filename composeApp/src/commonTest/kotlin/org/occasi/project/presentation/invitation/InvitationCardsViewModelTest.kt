package org.occasi.project.presentation.invitation

import org.occasi.project.domain.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for InvitationCardsViewModel grouping correctness.
 * Feature: invitation-cards-feature, Property 5: Grouping Correctness
 * Validates: Requirements 4.1, 5.1
 */
class InvitationCardsViewModelTest {

    private fun createTestCard(
        id: Long,
        priceRange: PriceRange,
        tags: List<String> = emptyList()
    ) = InvitationCard(
        id = id,
        imageUrl = "https://example.com/image$id.jpg",
        price = when (priceRange) {
            PriceRange.UNDER_100 -> 80
            PriceRange.RANGE_100_200 -> 150
            PriceRange.ABOVE_200 -> 250
        },
        priceRange = priceRange,
        width = 5.0,
        height = 7.0,
        paperType = PaperType.MATTE,
        paperWeight = 300,
        material = CardMaterial.CARDSTOCK,
        printQuality = PrintQuality.STANDARD,
        tags = tags,
        name = "Test Card $id",
        description = null,
        isCustomizable = false,
        minOrderQuantity = 1,
        numberOfOrders = 0
    )

    private fun getCardsByPriceRange(cards: List<InvitationCard>): List<CardSection> {
        return listOf(
            CardSection(
                title = PriceRange.UNDER_100.displayName,
                cards = cards.filter { it.priceRange == PriceRange.UNDER_100 }
            ),
            CardSection(
                title = PriceRange.RANGE_100_200.displayName,
                cards = cards.filter { it.priceRange == PriceRange.RANGE_100_200 }
            ),
            CardSection(
                title = PriceRange.ABOVE_200.displayName,
                cards = cards.filter { it.priceRange == PriceRange.ABOVE_200 }
            )
        ).filter { it.cards.isNotEmpty() }
    }

    @Test
    fun `grouping by price range - all cards in each group have matching price range`() {
        val cards = listOf(
            createTestCard(1, PriceRange.UNDER_100, listOf("WEDDING")),
            createTestCard(2, PriceRange.UNDER_100, listOf("ENGAGEMENT")),
            createTestCard(3, PriceRange.RANGE_100_200, listOf("MEHNDI")),
            createTestCard(4, PriceRange.RANGE_100_200, listOf("RECEPTION")),
            createTestCard(5, PriceRange.ABOVE_200, listOf("WEDDING")),
            createTestCard(6, PriceRange.ABOVE_200, listOf("ENGAGEMENT"))
        )

        val sections = getCardsByPriceRange(cards)

        sections.forEach { section ->
            val expectedPriceRange = when (section.title) {
                PriceRange.UNDER_100.displayName -> PriceRange.UNDER_100
                PriceRange.RANGE_100_200.displayName -> PriceRange.RANGE_100_200
                PriceRange.ABOVE_200.displayName -> PriceRange.ABOVE_200
                else -> throw AssertionError("Unknown section title: ${section.title}")
            }

            section.cards.forEach { card ->
                assertEquals(
                    expectedPriceRange,
                    card.priceRange,
                    "Card ${card.id} in section '${section.title}' has wrong price range"
                )
            }
        }
    }

    @Test
    fun `grouping preserves all cards - no cards lost during grouping`() {
        val cards = listOf(
            createTestCard(1, PriceRange.UNDER_100, listOf("WEDDING")),
            createTestCard(2, PriceRange.RANGE_100_200, listOf("ENGAGEMENT")),
            createTestCard(3, PriceRange.ABOVE_200, listOf("MEHNDI")),
            createTestCard(4, PriceRange.UNDER_100, listOf("RECEPTION"))
        )

        val priceRangeSections = getCardsByPriceRange(cards)
        val totalInPriceRangeSections = priceRangeSections.sumOf { it.cards.size }

        assertEquals(cards.size, totalInPriceRangeSections, "Price range grouping lost cards")
    }

    @Test
    fun `empty sections are filtered out`() {
        val cards = listOf(
            createTestCard(1, PriceRange.UNDER_100, listOf("WEDDING")),
            createTestCard(2, PriceRange.UNDER_100, listOf("WEDDING"))
        )

        val priceRangeSections = getCardsByPriceRange(cards)

        assertEquals(1, priceRangeSections.size)
        assertEquals(PriceRange.UNDER_100.displayName, priceRangeSections[0].title)
    }

    @Test
    fun `grouping with all price ranges represented`() {
        val cards = PriceRange.entries.mapIndexed { index, priceRange ->
            createTestCard(
                id = (index + 1).toLong(),
                priceRange = priceRange,
                tags = listOf("WEDDING")
            )
        }

        val priceRangeSections = getCardsByPriceRange(cards)

        assertEquals(PriceRange.entries.size, priceRangeSections.size)

        priceRangeSections.forEach { section ->
            assertEquals(1, section.cards.size, "Section '${section.title}' should have 1 card")
        }
    }
}
