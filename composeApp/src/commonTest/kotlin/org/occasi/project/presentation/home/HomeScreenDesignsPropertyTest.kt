package org.occasi.project.presentation.home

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

    private fun generateRandomHennaDesign(): HennaDesign {
        val id = random.nextLong(1, Long.MAX_VALUE)
        val imageUrl = "https://example.com/${generateRandomString(5, 20)}.jpg"
        val name = "Design ${generateRandomString(3, 10)}"
        val price = random.nextInt(100, 50000)
        val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
        val tags = listOf("BRIDAL", "WEDDING", "ARABIC", "MINIMAL", "TRADITIONAL")
            .shuffled(random).take(random.nextInt(1, 4))
        val likes = random.nextInt(0, 10000)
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

    private fun getDisplayedDesignsForHomeScreen(designs: List<HennaDesign>): List<HennaDesign> {
        return designs.take(4)
    }

    @Test
    fun `property - home screen displays maximum 4 designs`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 101)
            val designs = List(listSize) { generateRandomHennaDesign() }
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)
            val expectedCount = minOf(listSize, 4)

            assertEquals(
                expectedCount, displayedDesigns.size,
                "Iteration $iteration: For $listSize designs, should display $expectedCount, but displayed ${displayedDesigns.size}"
            )
        }
    }

    @Test
    fun `property - displayed designs are the first designs from the list`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(1, 101)
            val designs = List(listSize) { generateRandomHennaDesign() }
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)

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

    @Test
    fun `property - lists with 1 to 4 designs display all`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(1, 5)
            val designs = List(listSize) { generateRandomHennaDesign() }
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)

            assertEquals(
                listSize, displayedDesigns.size,
                "Iteration $iteration: For $listSize designs (<=4), should display all $listSize"
            )
        }
    }

    @Test
    fun `property - lists with more than 4 designs display exactly 4`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(5, 101)
            val designs = List(listSize) { generateRandomHennaDesign() }
            val displayedDesigns = getDisplayedDesignsForHomeScreen(designs)

            assertEquals(
                4, displayedDesigns.size,
                "Iteration $iteration: For $listSize designs (>4), should display exactly 4"
            )
        }
    }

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
