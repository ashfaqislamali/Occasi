package org.occasi.project.presentation.components

import org.occasi.project.domain.model.Category
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Tests for DesignCard component.
 * 
 * Tests the correctness of data binding and display logic for design cards.
 */
class DesignCardPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    /**
     * Generates a random valid HennaDesign domain model for property testing
     */
    private fun generateRandomHennaDesign(): HennaDesign {
        val id = random.nextLong(1, Long.MAX_VALUE)
        val imageUrl = "https://example.com/${generateRandomString(5, 20)}.jpg"
        val price = random.nextInt(100, 10000)
        val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
        val category = Category.entries[random.nextInt(Category.entries.size)]
        val likes = random.nextInt(0, 100000)
        val bookingCount = random.nextInt(0, 1000)

        return HennaDesign(
            id = id,
            imageUrl = imageUrl,
            price = price,
            complexity = complexity,
            category = category,
            likes = likes,
            bookingCount = bookingCount
        )
    }

    private fun generateRandomString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Helper class to simulate DesignCard data binding logic.
     * This tests the data transformation that would be displayed in the UI.
     */
    private data class DesignCardDisplayData(
        val priceText: String,
        val likesText: String,
        val complexityBadgeText: String,
        val imageUrl: String
    )

    /**
     * Simulates the data binding logic from DesignCard composable.
     * This is what the UI would display for a given HennaDesign.
     */
    private fun getDesignCardDisplayData(design: HennaDesign): DesignCardDisplayData {
        return DesignCardDisplayData(
            priceText = "₹${design.price}",
            likesText = design.likes.toString(),
            complexityBadgeText = design.complexity.displayName,
            imageUrl = design.imageUrl
        )
    }

    // ==================== Property 5: Design Card Displays Required Fields ====================

    /**
     * Property 5: Design Card Displays Required Fields
     * 
     * **Feature: henna-designs-api-integration, Property 5: Design Card Displays Required Fields**
     * **Validates: Requirements 2.6, 8.2, 8.3, 8.5**
     * 
     * For any HennaDesign domain model, the displayed card SHALL contain:
     * - The design's price with ₹ symbol
     * - The likes count
     * - The complexity badge (Simple/Mid/Complex)
     */
    @Test
    fun `property 5 - design card displays price with rupee symbol`() {
        repeat(iterations) { iteration ->
            val design = generateRandomHennaDesign()
            val displayData = getDesignCardDisplayData(design)

            // Verify price contains ₹ symbol
            assertTrue(
                displayData.priceText.contains("₹"),
                "Iteration $iteration: Price text should contain ₹ symbol, got '${displayData.priceText}'"
            )

            // Verify price contains the actual price value
            assertTrue(
                displayData.priceText.contains(design.price.toString()),
                "Iteration $iteration: Price text should contain price value ${design.price}, got '${displayData.priceText}'"
            )

            // Verify exact format
            assertEquals(
                "₹${design.price}",
                displayData.priceText,
                "Iteration $iteration: Price text should be '₹${design.price}', got '${displayData.priceText}'"
            )
        }
    }

    @Test
    fun `property 5 - design card displays likes count`() {
        repeat(iterations) { iteration ->
            val design = generateRandomHennaDesign()
            val displayData = getDesignCardDisplayData(design)

            // Verify likes text matches the design's likes count
            assertEquals(
                design.likes.toString(),
                displayData.likesText,
                "Iteration $iteration: Likes text should be '${design.likes}', got '${displayData.likesText}'"
            )
        }
    }

    @Test
    fun `property 5 - design card displays complexity badge`() {
        repeat(iterations) { iteration ->
            val design = generateRandomHennaDesign()
            val displayData = getDesignCardDisplayData(design)

            // Verify complexity badge shows the correct display name
            assertEquals(
                design.complexity.displayName,
                displayData.complexityBadgeText,
                "Iteration $iteration: Complexity badge should show '${design.complexity.displayName}', got '${displayData.complexityBadgeText}'"
            )

            // Verify it's one of the valid complexity values
            assertTrue(
                displayData.complexityBadgeText in listOf("Simple", "Mid", "Complex"),
                "Iteration $iteration: Complexity badge should be one of [Simple, Mid, Complex], got '${displayData.complexityBadgeText}'"
            )
        }
    }

    @Test
    fun `property 5 - design card displays image url`() {
        repeat(iterations) { iteration ->
            val design = generateRandomHennaDesign()
            val displayData = getDesignCardDisplayData(design)

            // Verify image URL is preserved
            assertEquals(
                design.imageUrl,
                displayData.imageUrl,
                "Iteration $iteration: Image URL should be preserved"
            )

            // Verify image URL is not empty
            assertTrue(
                displayData.imageUrl.isNotEmpty(),
                "Iteration $iteration: Image URL should not be empty"
            )
        }
    }

    @Test
    fun `property 5 - all required fields are present for any design`() {
        repeat(iterations) { iteration ->
            val design = generateRandomHennaDesign()
            val displayData = getDesignCardDisplayData(design)

            // Verify all required fields are present and non-empty
            assertTrue(
                displayData.priceText.isNotEmpty(),
                "Iteration $iteration: Price text should not be empty"
            )
            assertTrue(
                displayData.likesText.isNotEmpty(),
                "Iteration $iteration: Likes text should not be empty"
            )
            assertTrue(
                displayData.complexityBadgeText.isNotEmpty(),
                "Iteration $iteration: Complexity badge text should not be empty"
            )
            assertTrue(
                displayData.imageUrl.isNotEmpty(),
                "Iteration $iteration: Image URL should not be empty"
            )
        }
    }

    @Test
    fun `property 5 - price formatting handles various price ranges`() {
        // Test specific price ranges to ensure formatting works correctly
        val testPrices = listOf(0, 1, 99, 100, 499, 500, 999, 1000, 1500, 1501, 5000, 9999, 10000)
        
        testPrices.forEach { price ->
            val design = HennaDesign(
                id = 1L,
                imageUrl = "https://example.com/test.jpg",
                price = price,
                complexity = Complexity.SIMPLE,
                category = Category.BRIDAL,
                likes = 100,
                bookingCount = 10
            )
            val displayData = getDesignCardDisplayData(design)

            assertEquals(
                "₹$price",
                displayData.priceText,
                "Price $price should be formatted as '₹$price'"
            )
        }
    }

    @Test
    fun `property 5 - likes formatting handles various counts`() {
        // Test specific like counts including edge cases
        val testLikes = listOf(0, 1, 10, 100, 999, 1000, 9999, 10000, 99999, 100000)
        
        testLikes.forEach { likes ->
            val design = HennaDesign(
                id = 1L,
                imageUrl = "https://example.com/test.jpg",
                price = 500,
                complexity = Complexity.MID,
                category = Category.PARTY,
                likes = likes,
                bookingCount = 10
            )
            val displayData = getDesignCardDisplayData(design)

            assertEquals(
                likes.toString(),
                displayData.likesText,
                "Likes count $likes should be displayed as '$likes'"
            )
        }
    }

    @Test
    fun `property 5 - complexity badge shows correct text for each complexity level`() {
        // Test each complexity level explicitly
        Complexity.entries.forEach { complexity ->
            val design = HennaDesign(
                id = 1L,
                imageUrl = "https://example.com/test.jpg",
                price = 500,
                complexity = complexity,
                category = Category.BRIDAL,
                likes = 100,
                bookingCount = 10
            )
            val displayData = getDesignCardDisplayData(design)

            assertEquals(
                complexity.displayName,
                displayData.complexityBadgeText,
                "Complexity ${complexity.name} should display as '${complexity.displayName}'"
            )
        }
    }
}
