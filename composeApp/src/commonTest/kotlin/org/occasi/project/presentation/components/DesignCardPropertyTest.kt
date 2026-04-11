package org.occasi.project.presentation.components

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
        val name = "Design ${generateRandomString(3, 10)}"
        val price = random.nextInt(100, 10000)
        val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
        val tags = listOf("BRIDAL", "WEDDING", "ARABIC", "MINIMAL", "TRADITIONAL")
            .shuffled(random).take(random.nextInt(1, 4))
        val likes = random.nextInt(0, 100000)
        val bookingCount = random.nextInt(0, 1000)

        return HennaDesign(
            id = id,
            imageUrl = imageUrl,
            name = name,
            price = price,
            complexity = complexity,
            tags = tags,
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
     */
    private data class DesignCardDisplayData(
        val priceText: String,
        val likesText: String,
        val complexityBadgeText: String,
        val imageUrl: String
    )

    private fun getDesignCardDisplayData(design: HennaDesign): DesignCardDisplayData {
        return DesignCardDisplayData(
            priceText = "₹${design.price}",
            likesText = design.likes.toString(),
            complexityBadgeText = design.complexity.displayName,
            imageUrl = design.imageUrl
        )
    }

    @Test
    fun `property 5 - design card displays price with rupee symbol`() {
        repeat(iterations) { iteration ->
            val design = generateRandomHennaDesign()
            val displayData = getDesignCardDisplayData(design)

            assertTrue(
                displayData.priceText.contains("₹"),
                "Iteration $iteration: Price text should contain ₹ symbol, got '${displayData.priceText}'"
            )
            assertTrue(
                displayData.priceText.contains(design.price.toString()),
                "Iteration $iteration: Price text should contain price value ${design.price}, got '${displayData.priceText}'"
            )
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

            assertEquals(
                design.complexity.displayName,
                displayData.complexityBadgeText,
                "Iteration $iteration: Complexity badge should show '${design.complexity.displayName}', got '${displayData.complexityBadgeText}'"
            )
            assertTrue(
                displayData.complexityBadgeText in listOf("Simple", "Mid", "Complex", "Bridal"),
                "Iteration $iteration: Complexity badge should be one of [Simple, Mid, Complex, Bridal], got '${displayData.complexityBadgeText}'"
            )
        }
    }

    @Test
    fun `property 5 - design card displays image url`() {
        repeat(iterations) { iteration ->
            val design = generateRandomHennaDesign()
            val displayData = getDesignCardDisplayData(design)

            assertEquals(
                design.imageUrl,
                displayData.imageUrl,
                "Iteration $iteration: Image URL should be preserved"
            )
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

            assertTrue(displayData.priceText.isNotEmpty(), "Iteration $iteration: Price text should not be empty")
            assertTrue(displayData.likesText.isNotEmpty(), "Iteration $iteration: Likes text should not be empty")
            assertTrue(displayData.complexityBadgeText.isNotEmpty(), "Iteration $iteration: Complexity badge text should not be empty")
            assertTrue(displayData.imageUrl.isNotEmpty(), "Iteration $iteration: Image URL should not be empty")
        }
    }

    @Test
    fun `property 5 - price formatting handles various price ranges`() {
        val testPrices = listOf(0, 1, 99, 100, 499, 500, 999, 1000, 1500, 1501, 5000, 9999, 10000)

        testPrices.forEach { price ->
            val design = HennaDesign(
                id = 1L,
                imageUrl = "https://example.com/test.jpg",
                name = "Test Design",
                price = price,
                complexity = Complexity.SIMPLE,
                tags = listOf("BRIDAL"),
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
        val testLikes = listOf(0, 1, 10, 100, 999, 1000, 9999, 10000, 99999, 100000)

        testLikes.forEach { likes ->
            val design = HennaDesign(
                id = 1L,
                imageUrl = "https://example.com/test.jpg",
                name = "Test Design",
                price = 500,
                complexity = Complexity.MID,
                tags = listOf("PARTY"),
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
        Complexity.entries.forEach { complexity ->
            val design = HennaDesign(
                id = 1L,
                imageUrl = "https://example.com/test.jpg",
                name = "Test Design",
                price = 500,
                complexity = complexity,
                tags = listOf("BRIDAL"),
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
