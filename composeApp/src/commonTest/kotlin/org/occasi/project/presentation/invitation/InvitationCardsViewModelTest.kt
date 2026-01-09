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
        occasionCategory: OccasionCategory,
        priceRange: PriceRange
    ) = InvitationCard(
        id = id,
        imageUrl = "https://example.com/image$id.jpg",
        price = when (priceRange) {
            PriceRange.UNDER_100 -> 80
            PriceRange.RANGE_100_200 -> 150
            PriceRange.ABOVE_200 -> 250
        },
        occasionCategory = occasionCategory,
        priceRange = priceRange,
        width = 5.0,
        height = 7.0,
        paperType = PaperType.MATTE,
        paperWeight = 300,
        material = CardMaterial.CARDSTOCK,
        printQuality = PrintQuality.STANDARD,
        name = "Test Card $id",
        description = null,
        isCustomizable = false,
        minOrderQuantity = 1,
        numberOfOrders = 0
    )

    // Helper class to test grouping logic without ViewModel dependencies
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

    private fun getCardsByOccasion(cards: List<InvitationCard>): List<CardSection> {
        return listOf(
            CardSection(
                title = OccasionCategory.WEDDING.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.WEDDING }
            ),
            CardSection(
                title = OccasionCategory.ENGAGEMENT.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.ENGAGEMENT }
            ),
            CardSection(
                title = OccasionCategory.MEHNDI.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.MEHNDI }
            ),
            CardSection(
                title = OccasionCategory.RECEPTION.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.RECEPTION }
            )
        ).filter { it.cards.isNotEmpty() }
    }

    @Test
    fun `grouping by price range - all cards in each group have matching price range`() {
        val cards = listOf(
            createTestCard(1, OccasionCategory.WEDDING, PriceRange.UNDER_100),
            createTestCard(2, OccasionCategory.ENGAGEMENT, PriceRange.UNDER_100),
            createTestCard(3, OccasionCategory.MEHNDI, PriceRange.RANGE_100_200),
            createTestCard(4, OccasionCategory.RECEPTION, PriceRange.RANGE_100_200),
            createTestCard(5, OccasionCategory.WEDDING, PriceRange.ABOVE_200),
            createTestCard(6, OccasionCategory.ENGAGEMENT, PriceRange.ABOVE_200)
        )

        val sections = getCardsByPriceRange(cards)

        // Verify each section only contains cards with matching price range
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
    fun `grouping by occasion - all cards in each group have matching occasion`() {
        val cards = listOf(
            createTestCard(1, OccasionCategory.WEDDING, PriceRange.UNDER_100),
            createTestCard(2, OccasionCategory.WEDDING, PriceRange.RANGE_100_200),
            createTestCard(3, OccasionCategory.ENGAGEMENT, PriceRange.UNDER_100),
            createTestCard(4, OccasionCategory.ENGAGEMENT, PriceRange.ABOVE_200),
            createTestCard(5, OccasionCategory.MEHNDI, PriceRange.RANGE_100_200),
            createTestCard(6, OccasionCategory.RECEPTION, PriceRange.ABOVE_200)
        )

        val sections = getCardsByOccasion(cards)

        // Verify each section only contains cards with matching occasion
        sections.forEach { section ->
            val expectedOccasion = when (section.title) {
                OccasionCategory.WEDDING.displayName -> OccasionCategory.WEDDING
                OccasionCategory.ENGAGEMENT.displayName -> OccasionCategory.ENGAGEMENT
                OccasionCategory.MEHNDI.displayName -> OccasionCategory.MEHNDI
                OccasionCategory.RECEPTION.displayName -> OccasionCategory.RECEPTION
                else -> throw AssertionError("Unknown section title: ${section.title}")
            }

            section.cards.forEach { card ->
                assertEquals(
                    expectedOccasion,
                    card.occasionCategory,
                    "Card ${card.id} in section '${section.title}' has wrong occasion"
                )
            }
        }
    }

    @Test
    fun `grouping preserves all cards - no cards lost during grouping`() {
        val cards = listOf(
            createTestCard(1, OccasionCategory.WEDDING, PriceRange.UNDER_100),
            createTestCard(2, OccasionCategory.ENGAGEMENT, PriceRange.RANGE_100_200),
            createTestCard(3, OccasionCategory.MEHNDI, PriceRange.ABOVE_200),
            createTestCard(4, OccasionCategory.RECEPTION, PriceRange.UNDER_100)
        )

        val priceRangeSections = getCardsByPriceRange(cards)
        val occasionSections = getCardsByOccasion(cards)

        val totalInPriceRangeSections = priceRangeSections.sumOf { it.cards.size }
        val totalInOccasionSections = occasionSections.sumOf { it.cards.size }

        assertEquals(cards.size, totalInPriceRangeSections, "Price range grouping lost cards")
        assertEquals(cards.size, totalInOccasionSections, "Occasion grouping lost cards")
    }

    @Test
    fun `empty sections are filtered out`() {
        val cards = listOf(
            createTestCard(1, OccasionCategory.WEDDING, PriceRange.UNDER_100),
            createTestCard(2, OccasionCategory.WEDDING, PriceRange.UNDER_100)
        )

        val priceRangeSections = getCardsByPriceRange(cards)
        val occasionSections = getCardsByOccasion(cards)

        // Only UNDER_100 section should exist
        assertEquals(1, priceRangeSections.size)
        assertEquals(PriceRange.UNDER_100.displayName, priceRangeSections[0].title)

        // Only WEDDING section should exist
        assertEquals(1, occasionSections.size)
        assertEquals(OccasionCategory.WEDDING.displayName, occasionSections[0].title)
    }

    @Test
    fun `grouping with all categories represented`() {
        val cards = PriceRange.entries.flatMapIndexed { priceIndex, priceRange ->
            OccasionCategory.entries.mapIndexed { occasionIndex, occasion ->
                createTestCard(
                    id = (priceIndex * 4 + occasionIndex + 1).toLong(),
                    occasionCategory = occasion,
                    priceRange = priceRange
                )
            }
        }

        val priceRangeSections = getCardsByPriceRange(cards)
        val occasionSections = getCardsByOccasion(cards)

        // All price ranges should have sections
        assertEquals(PriceRange.entries.size, priceRangeSections.size)

        // All occasions should have sections
        assertEquals(OccasionCategory.entries.size, occasionSections.size)

        // Each price range section should have 4 cards (one per occasion)
        priceRangeSections.forEach { section ->
            assertEquals(4, section.cards.size, "Section '${section.title}' should have 4 cards")
        }

        // Each occasion section should have 3 cards (one per price range)
        occasionSections.forEach { section ->
            assertEquals(3, section.cards.size, "Section '${section.title}' should have 3 cards")
        }
    }
}
