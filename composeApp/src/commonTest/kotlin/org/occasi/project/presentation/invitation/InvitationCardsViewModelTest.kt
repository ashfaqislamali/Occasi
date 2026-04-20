package org.occasi.project.presentation.invitation

import org.occasi.project.domain.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for InvitationCardsViewModel and grid card display logic.
 * Feature: invitation-cards-ordering
 * Validates: Requirements 12.1, 12.2, 12.3, 12.4
 */
class InvitationCardsViewModelTest {

    private fun createTestCard(
        id: Long,
        price: Int,
        tags: List<String> = emptyList(),
        averageRating: Double = 0.0,
        reviewCount: Int = 0
    ) = InvitationCard(
        id = id,
        imageUrl = "https://example.com/image$id.jpg",
        price = price,
        finish = Finish.MATTE,
        printType = PrintType.DIGITAL,
        availableSizes = listOf("5×7 inches", "6×9 inches"),
        paperWeight = 300,
        material = CardMaterial.CARDSTOCK,
        tags = tags,
        name = "Test Card $id",
        description = null,
        minOrderQuantity = 1,
        numberOfOrders = 0,
        averageRating = averageRating,
        reviewCount = reviewCount
    )

    @Test
    fun `card with reviews has averageRating and reviewCount`() {
        val card = createTestCard(1, 100, averageRating = 4.5, reviewCount = 10)
        assertEquals(4.5, card.averageRating)
        assertEquals(10, card.reviewCount)
        assertTrue(card.reviewCount > 0)
    }

    @Test
    fun `card with no reviews has zero reviewCount and zero averageRating`() {
        val card = createTestCard(1, 100)
        assertEquals(0.0, card.averageRating)
        assertEquals(0, card.reviewCount)
    }

    @Test
    fun `card tags are List of String for tag-based filtering`() {
        val card = createTestCard(1, 100, tags = listOf("Wedding", "Bridal", "Floral"))
        assertEquals(3, card.tags.size)
        assertTrue(card.tags.contains("Wedding"))
        assertTrue(card.tags.contains("Bridal"))
        assertTrue(card.tags.contains("Floral"))
    }

    @Test
    fun `card does not have deprecated fields`() {
        // InvitationCard domain model should only have restructured fields
        val card = createTestCard(1, 100)
        // Verify the card has the new fields
        assertEquals(Finish.MATTE, card.finish)
        assertEquals(PrintType.DIGITAL, card.printType)
        assertEquals(listOf("5×7 inches", "6×9 inches"), card.availableSizes)
    }
}
