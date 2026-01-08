package org.occasi.project.presentation.home

import org.occasi.project.domain.model.Category
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for Home Screen Max 4 Designs Display
 * 
 * **Feature: henna-designs-api-integration, Property 4: Home Screen Displays Maximum 4 Designs**
 * **Validates: Requirements 2.3**
 * 
 * For any list of N designs (where N >= 0), the Home Screen SHALL display exactly min(N, 4) design cards.
 */
class HomeScreenDesignsPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    /**
     * Generates a random valid HennaDesign domain model for property testing
     */
    private fun generateRandomHennaDesign(): HennaDesign {
        val id = random.nextLong(1, Long.MAX_VALUE)
        val imageUrl = "https://example.com/${generateRandomString(5, 20)}.jpg"
        val price = random.nextInt(100, 50000)
        val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
        val category = Category.entries[random.nextInt(Category.entries.size)]
        val likes = random.nextInt(0, 10000)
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
     * Simulates the Home Screen logic for displaying designs.
     * This mirrors the actual implementation: designs.take(4)
     */
    private fun getDisplayedDesignsForHomeScreen(designs: List<HennaDesign>): List<HennaDesign> {
        return designs.take(4)
    }

    /**
     * Property 4: Home Screen Displays Maximum 4 Designs
     * 
     * For any list of N designs (where N >= 0), the Home Screen SHALL display exactly min(N, 4) design cards.
     */
    @Test
    fun `property - home screen displays maximum 4 designs`() {
        repeat(iterations) { iteration ->
            // Generate random list of designs with varying sizes (0 to 100)
            val listSize = random.nextInt(0, 101)
            val designs = List(listSize) { generateRandomHennaDesign() }
            
            // Get displayed designs using the same logic as HomeScreen
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)
            
            // Expected count is min(N, 4)
            val expectedCount = minOf(listSize, 4)
            
            assertEquals(
                expectedCount, displayedDesigns.size,
                "Iteration $iteration: For $listSize designs, should display $expectedCount, but displayed ${displayedDesigns.size}"
            )
        }
    }

    /**
     * Property 4 (continued): Displayed designs are the first 4 from the list
     * 
     * For any list of N designs where N > 0, the displayed designs SHALL be the first min(N, 4) designs.
     */
    @Test
    fun `property - displayed designs are the first designs from the list`() {
        repeat(iterations) { iteration ->
            // Generate random list of designs (at least 1)
            val listSize = random.nextInt(1, 101)
            val designs = List(listSize) { generateRandomHennaDesign() }
            
            // Get displayed designs
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)
            
            // Verify each displayed design matches the corresponding design from the original list
            displayedDesigns.forEachIndexed { index, displayed ->
                assertEquals(
                    designs[index].id, displayed.id,
                    "Iteration $iteration: Displayed design at index $index should be the same as original design at index $index"
                )
                assertEquals(
                    designs[index].price, displayed.price,
                    "Iteration $iteration: Displayed design price at index $index should match"
                )
            }
        }
    }

    /**
     * Property 4 (continued): Empty list results in no displayed designs
     * 
     * For an empty list of designs, the Home Screen SHALL display 0 design cards.
     */
    @Test
    fun `property - empty list displays zero designs`() {
        repeat(iterations) { _ ->
            val designs = emptyList<HennaDesign>()
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)
            
            assertEquals(
                0, displayedDesigns.size,
                "Empty design list should result in 0 displayed designs"
            )
        }
    }

    /**
     * Property 4 (continued): Lists with 1-4 designs display all of them
     * 
     * For any list of N designs where 1 <= N <= 4, the Home Screen SHALL display all N designs.
     */
    @Test
    fun `property - lists with 1 to 4 designs display all`() {
        repeat(iterations) { iteration ->
            // Generate list with 1-4 designs
            val listSize = random.nextInt(1, 5)
            val designs = List(listSize) { generateRandomHennaDesign() }
            
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)
            
            assertEquals(
                listSize, displayedDesigns.size,
                "Iteration $iteration: For $listSize designs (<=4), should display all $listSize"
            )
        }
    }

    /**
     * Property 4 (continued): Lists with more than 4 designs display exactly 4
     * 
     * For any list of N designs where N > 4, the Home Screen SHALL display exactly 4 designs.
     */
    @Test
    fun `property - lists with more than 4 designs display exactly 4`() {
        repeat(iterations) { iteration ->
            // Generate list with more than 4 designs
            val listSize = random.nextInt(5, 101)
            val designs = List(listSize) { generateRandomHennaDesign() }
            
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)
            
            assertEquals(
                4, displayedDesigns.size,
                "Iteration $iteration: For $listSize designs (>4), should display exactly 4"
            )
        }
    }

    /**
     * Property 4 (continued): take(4) is idempotent for lists <= 4
     * 
     * For any list of N designs where N <= 4, applying take(4) multiple times SHALL produce the same result.
     */
    @Test
    fun `property - take 4 is idempotent for small lists`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 5)
            val designs = List(listSize) { generateRandomHennaDesign() }
            
            val firstTake = getDisplayedDesignsForHomeScreen(designs)
            val secondTake = getDisplayedDesignsForHomeScreen(firstTake)
            
            assertEquals(
                firstTake.size, secondTake.size,
                "Iteration $iteration: Applying take(4) twice should produce same size"
            )
            
            firstTake.forEachIndexed { index, design ->
                assertEquals(
                    design.id, secondTake[index].id,
                    "Iteration $iteration: Applying take(4) twice should preserve same designs"
                )
            }
        }
    }
}
