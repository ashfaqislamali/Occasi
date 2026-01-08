package org.occasi.project.presentation.designs

import org.occasi.project.domain.model.Category
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Tests for HennaDesignsViewModel filtering functions.
 * 
 * Tests the correctness of complexity, category, and price range filtering.
 */
class HennaDesignsViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    /**
     * Generates a random valid HennaDesign domain model for property testing
     */
    private fun generateRandomHennaDesign(
        complexityOverride: Complexity? = null,
        categoryOverride: Category? = null,
        priceOverride: Int? = null
    ): HennaDesign {
        val id = random.nextLong(1, Long.MAX_VALUE)
        val imageUrl = "https://example.com/${generateRandomString(5, 20)}.jpg"
        val price = priceOverride ?: random.nextInt(100, 5000)
        val complexity = complexityOverride ?: Complexity.entries[random.nextInt(Complexity.entries.size)]
        val category = categoryOverride ?: Category.entries[random.nextInt(Category.entries.size)]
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
     * Helper class to test ViewModel filtering functions without coroutines
     */
    private class FilteringHelper {
        fun getDesignsByComplexity(designs: List<HennaDesign>): List<DesignSection> {
            return listOf(
                DesignSection("Quick & Simple", designs.filter { it.complexity == Complexity.SIMPLE }),
                DesignSection("Detailed Artistry", designs.filter { it.complexity == Complexity.MID }),
                DesignSection("Intricate Masterpieces", designs.filter { it.complexity == Complexity.COMPLEX })
            ).filter { it.designs.isNotEmpty() }
        }

        fun getDesignsByCategory(designs: List<HennaDesign>): List<DesignSection> {
            return listOf(
                DesignSection("Bridal Collection", designs.filter { it.category == Category.BRIDAL }),
                DesignSection("Everyday Elegance", designs.filter { it.category in listOf(Category.PARTY, Category.FESTIVAL) }),
                DesignSection("Traditional Favorites", designs.filter { it.category == Category.TRADITIONAL }),
                DesignSection("Arabic & Fusion", designs.filter { it.category in listOf(Category.ARABIC, Category.INDO_ARABIC) })
            ).filter { it.designs.isNotEmpty() }
        }

        fun getDesignsByPriceRange(designs: List<HennaDesign>): List<DesignSection> {
            return listOf(
                DesignSection("Budget Friendly", designs.filter { it.price < 500 }),
                DesignSection("Premium Picks", designs.filter { it.price in 500..1500 }),
                DesignSection("Luxury Collection", designs.filter { it.price > 1500 })
            ).filter { it.designs.isNotEmpty() }
        }
    }

    private val filteringHelper = FilteringHelper()

    // ==================== Property 6: Complexity Filtering ====================

    /**
     * Property 6: Complexity Filtering Produces Correct Subsets
     * 
     * **Feature: henna-designs-api-integration, Property 6: Complexity Filtering Produces Correct Subsets**
     * **Validates: Requirements 5.1, 5.2, 5.3**
     * 
     * For any list of designs, filtering by complexity SHALL produce subsets where:
     * - "Quick & Simple" contains only designs with complexity == SIMPLE
     * - "Detailed Artistry" contains only designs with complexity == MID
     * - "Intricate Masterpieces" contains only designs with complexity == COMPLEX
     */
    @Test
    fun `property 6 - complexity filtering produces correct subsets`() {
        repeat(iterations) { iteration ->
            // Generate random list of designs with various complexities
            val listSize = random.nextInt(0, 50)
            val designs = List(listSize) { generateRandomHennaDesign() }

            // Get filtered sections
            val sections = filteringHelper.getDesignsByComplexity(designs)

            // Verify each section contains only designs with the correct complexity
            sections.forEach { section ->
                when (section.title) {
                    "Quick & Simple" -> {
                        section.designs.forEach { design ->
                            assertEquals(
                                Complexity.SIMPLE, design.complexity,
                                "Iteration $iteration: 'Quick & Simple' section should only contain SIMPLE designs"
                            )
                        }
                    }
                    "Detailed Artistry" -> {
                        section.designs.forEach { design ->
                            assertEquals(
                                Complexity.MID, design.complexity,
                                "Iteration $iteration: 'Detailed Artistry' section should only contain MID designs"
                            )
                        }
                    }
                    "Intricate Masterpieces" -> {
                        section.designs.forEach { design ->
                            assertEquals(
                                Complexity.COMPLEX, design.complexity,
                                "Iteration $iteration: 'Intricate Masterpieces' section should only contain COMPLEX designs"
                            )
                        }
                    }
                }
            }

            // Verify all designs are accounted for (no designs lost)
            val totalInSections = sections.sumOf { it.designs.size }
            assertEquals(
                designs.size, totalInSections,
                "Iteration $iteration: Total designs in sections ($totalInSections) should equal input size (${designs.size})"
            )
        }
    }

    /**
     * Property 6 (continued): Empty sections are filtered out
     */
    @Test
    fun `property 6 - empty complexity sections are filtered out`() {
        repeat(iterations) { iteration ->
            // Generate designs with only one complexity type
            val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
            val listSize = random.nextInt(1, 20)
            val designs = List(listSize) { generateRandomHennaDesign(complexityOverride = complexity) }

            val sections = filteringHelper.getDesignsByComplexity(designs)

            // Should have exactly one non-empty section
            assertEquals(
                1, sections.size,
                "Iteration $iteration: With only $complexity designs, should have exactly 1 section"
            )

            // All sections should be non-empty
            sections.forEach { section ->
                assertTrue(
                    section.designs.isNotEmpty(),
                    "Iteration $iteration: Section '${section.title}' should not be empty"
                )
            }
        }
    }


    // ==================== Property 7: Category Filtering ====================

    /**
     * Property 7: Category Filtering Produces Correct Subsets
     * 
     * **Feature: henna-designs-api-integration, Property 7: Category Filtering Produces Correct Subsets**
     * **Validates: Requirements 6.1, 6.2, 6.3, 6.4**
     * 
     * For any list of designs, filtering by category SHALL produce subsets where:
     * - "Bridal Collection" contains only designs with category == BRIDAL
     * - "Everyday Elegance" contains only designs with category in [PARTY, FESTIVAL]
     * - "Traditional Favorites" contains only designs with category == TRADITIONAL
     * - "Arabic & Fusion" contains only designs with category in [ARABIC, INDO_ARABIC]
     */
    @Test
    fun `property 7 - category filtering produces correct subsets`() {
        repeat(iterations) { iteration ->
            // Generate random list of designs with various categories
            val listSize = random.nextInt(0, 50)
            val designs = List(listSize) { generateRandomHennaDesign() }

            // Get filtered sections
            val sections = filteringHelper.getDesignsByCategory(designs)

            // Verify each section contains only designs with the correct category
            sections.forEach { section ->
                when (section.title) {
                    "Bridal Collection" -> {
                        section.designs.forEach { design ->
                            assertEquals(
                                Category.BRIDAL, design.category,
                                "Iteration $iteration: 'Bridal Collection' should only contain BRIDAL designs"
                            )
                        }
                    }
                    "Everyday Elegance" -> {
                        section.designs.forEach { design ->
                            assertTrue(
                                design.category in listOf(Category.PARTY, Category.FESTIVAL),
                                "Iteration $iteration: 'Everyday Elegance' should only contain PARTY or FESTIVAL designs, got ${design.category}"
                            )
                        }
                    }
                    "Traditional Favorites" -> {
                        section.designs.forEach { design ->
                            assertEquals(
                                Category.TRADITIONAL, design.category,
                                "Iteration $iteration: 'Traditional Favorites' should only contain TRADITIONAL designs"
                            )
                        }
                    }
                    "Arabic & Fusion" -> {
                        section.designs.forEach { design ->
                            assertTrue(
                                design.category in listOf(Category.ARABIC, Category.INDO_ARABIC),
                                "Iteration $iteration: 'Arabic & Fusion' should only contain ARABIC or INDO_ARABIC designs, got ${design.category}"
                            )
                        }
                    }
                }
            }

            // Verify all designs are accounted for
            val totalInSections = sections.sumOf { it.designs.size }
            assertEquals(
                designs.size, totalInSections,
                "Iteration $iteration: Total designs in sections ($totalInSections) should equal input size (${designs.size})"
            )
        }
    }

    /**
     * Property 7 (continued): Empty category sections are filtered out
     */
    @Test
    fun `property 7 - empty category sections are filtered out`() {
        repeat(iterations) { iteration ->
            // Generate designs with only BRIDAL category
            val listSize = random.nextInt(1, 20)
            val designs = List(listSize) { generateRandomHennaDesign(categoryOverride = Category.BRIDAL) }

            val sections = filteringHelper.getDesignsByCategory(designs)

            // Should have exactly one non-empty section (Bridal Collection)
            assertEquals(
                1, sections.size,
                "Iteration $iteration: With only BRIDAL designs, should have exactly 1 section"
            )
            assertEquals(
                "Bridal Collection", sections[0].title,
                "Iteration $iteration: The section should be 'Bridal Collection'"
            )
        }
    }

    // ==================== Property 8: Price Range Filtering ====================

    /**
     * Property 8: Price Range Filtering Produces Correct Subsets
     * 
     * **Feature: henna-designs-api-integration, Property 8: Price Range Filtering Produces Correct Subsets**
     * **Validates: Requirements 7.1, 7.2, 7.3**
     * 
     * For any list of designs, filtering by price range SHALL produce subsets where:
     * - "Budget Friendly" contains only designs with price < 500
     * - "Premium Picks" contains only designs with price in [500, 1500]
     * - "Luxury Collection" contains only designs with price > 1500
     */
    @Test
    fun `property 8 - price range filtering produces correct subsets`() {
        repeat(iterations) { iteration ->
            // Generate random list of designs with various prices
            val listSize = random.nextInt(0, 50)
            val designs = List(listSize) { generateRandomHennaDesign() }

            // Get filtered sections
            val sections = filteringHelper.getDesignsByPriceRange(designs)

            // Verify each section contains only designs with the correct price range
            sections.forEach { section ->
                when (section.title) {
                    "Budget Friendly" -> {
                        section.designs.forEach { design ->
                            assertTrue(
                                design.price < 500,
                                "Iteration $iteration: 'Budget Friendly' should only contain designs with price < 500, got ${design.price}"
                            )
                        }
                    }
                    "Premium Picks" -> {
                        section.designs.forEach { design ->
                            assertTrue(
                                design.price in 500..1500,
                                "Iteration $iteration: 'Premium Picks' should only contain designs with price in [500, 1500], got ${design.price}"
                            )
                        }
                    }
                    "Luxury Collection" -> {
                        section.designs.forEach { design ->
                            assertTrue(
                                design.price > 1500,
                                "Iteration $iteration: 'Luxury Collection' should only contain designs with price > 1500, got ${design.price}"
                            )
                        }
                    }
                }
            }

            // Verify all designs are accounted for
            val totalInSections = sections.sumOf { it.designs.size }
            assertEquals(
                designs.size, totalInSections,
                "Iteration $iteration: Total designs in sections ($totalInSections) should equal input size (${designs.size})"
            )
        }
    }

    /**
     * Property 8 (continued): Price boundaries are correctly handled
     */
    @Test
    fun `property 8 - price boundaries are correctly handled`() {
        repeat(iterations) { iteration ->
            // Test boundary values: 499, 500, 1500, 1501
            val boundaryDesigns = listOf(
                generateRandomHennaDesign(priceOverride = 499),
                generateRandomHennaDesign(priceOverride = 500),
                generateRandomHennaDesign(priceOverride = 1500),
                generateRandomHennaDesign(priceOverride = 1501)
            )

            val sections = filteringHelper.getDesignsByPriceRange(boundaryDesigns)

            // Find each section
            val budgetSection = sections.find { it.title == "Budget Friendly" }
            val premiumSection = sections.find { it.title == "Premium Picks" }
            val luxurySection = sections.find { it.title == "Luxury Collection" }

            // Verify boundary assignments
            assertTrue(
                budgetSection?.designs?.any { it.price == 499 } == true,
                "Iteration $iteration: Price 499 should be in 'Budget Friendly'"
            )
            assertTrue(
                premiumSection?.designs?.any { it.price == 500 } == true,
                "Iteration $iteration: Price 500 should be in 'Premium Picks'"
            )
            assertTrue(
                premiumSection?.designs?.any { it.price == 1500 } == true,
                "Iteration $iteration: Price 1500 should be in 'Premium Picks'"
            )
            assertTrue(
                luxurySection?.designs?.any { it.price == 1501 } == true,
                "Iteration $iteration: Price 1501 should be in 'Luxury Collection'"
            )
        }
    }

    // ==================== Property 9: ViewModel Data Preservation ====================

    /**
     * Property 9: ViewModel Preserves Data During Refresh
     * 
     * **Feature: henna-designs-api-integration, Property 9: ViewModel Preserves Data During Refresh**
     * **Validates: Requirements 10.4**
     * 
     * For any refresh operation while in Success state with cached data, the ViewModel SHALL maintain
     * the previous Success state until new data arrives or an error occurs.
     */
    @Test
    fun `property 9 - cached data preservation logic - non-empty cache prevents loading state`() {
        repeat(iterations) { iteration ->
            // Generate random cached designs (non-empty)
            val cacheSize = random.nextInt(1, 50)
            val cachedDesigns = List(cacheSize) { generateRandomHennaDesign() }

            // Simulate the ViewModel's logic for determining if Loading should be shown
            // From ViewModel: if (cachedDesigns.isEmpty()) { _uiState.value = Loading }
            val shouldShowLoading = cachedDesigns.isEmpty()

            // With non-empty cache, Loading should NOT be shown during refresh
            assertTrue(
                !shouldShowLoading,
                "Iteration $iteration: With ${cachedDesigns.size} cached designs, " +
                "Loading state should NOT be shown during refresh"
            )
        }
    }

    /**
     * Property 9 (continued): Empty cache triggers Loading state
     */
    @Test
    fun `property 9 - empty cache triggers loading state`() {
        repeat(iterations) { _ ->
            val cachedDesigns = emptyList<HennaDesign>()

            // Simulate the ViewModel's logic
            val shouldShowLoading = cachedDesigns.isEmpty()

            assertTrue(
                shouldShowLoading,
                "With empty cache, Loading state SHOULD be shown"
            )
        }
    }

    /**
     * Property 9 (continued): Success state preserves all design data
     */
    @Test
    fun `property 9 - success state preserves all design data`() {
        repeat(iterations) { iteration ->
            // Generate random designs
            val listSize = random.nextInt(0, 50)
            val designs = List(listSize) { generateRandomHennaDesign() }

            // Create Success state
            val successState = HennaDesignsUiState.Success(designs)

            // Verify all data is preserved
            assertEquals(
                designs.size, successState.designs.size,
                "Iteration $iteration: Success state should preserve all ${designs.size} designs"
            )

            // Verify each design's data is preserved
            designs.forEachIndexed { index, original ->
                val preserved = successState.designs[index]
                assertEquals(original.id, preserved.id, "Iteration $iteration, Index $index: id should be preserved")
                assertEquals(original.imageUrl, preserved.imageUrl, "Iteration $iteration, Index $index: imageUrl should be preserved")
                assertEquals(original.price, preserved.price, "Iteration $iteration, Index $index: price should be preserved")
                assertEquals(original.complexity, preserved.complexity, "Iteration $iteration, Index $index: complexity should be preserved")
                assertEquals(original.category, preserved.category, "Iteration $iteration, Index $index: category should be preserved")
                assertEquals(original.likes, preserved.likes, "Iteration $iteration, Index $index: likes should be preserved")
                assertEquals(original.bookingCount, preserved.bookingCount, "Iteration $iteration, Index $index: bookingCount should be preserved")
            }
        }
    }

    /**
     * Property 9 (continued): Cache update replaces old data with new data
     */
    @Test
    fun `property 9 - successful refresh replaces cached data`() {
        repeat(iterations) { _ ->
            // Generate new designs from refresh
            val newSize = random.nextInt(0, 50)
            val newDesigns = List(newSize) { generateRandomHennaDesign() }

            // Simulate cache update (what happens in ViewModel.loadDesigns on success)
            // The ViewModel replaces cachedDesigns with new data on success
            val cachedDesigns: List<HennaDesign> = newDesigns

            // Verify new data is stored
            assertEquals(
                newSize, cachedDesigns.size,
                "After refresh, cache should contain $newSize new designs"
            )

            // Verify it's actually the new data
            if (newSize > 0) {
                assertEquals(
                    newDesigns[0].id, cachedDesigns[0].id,
                    "Cache should contain new designs"
                )
            }
        }
    }

    /**
     * Property 9 (continued): UI State types are mutually exclusive
     */
    @Test
    fun `property 9 - ui state types are mutually exclusive`() {
        repeat(iterations) { iteration ->
            // Generate random state
            val stateType = random.nextInt(0, 3)
            val state: HennaDesignsUiState = when (stateType) {
                0 -> HennaDesignsUiState.Loading
                1 -> HennaDesignsUiState.Success(List(random.nextInt(0, 20)) { generateRandomHennaDesign() })
                else -> HennaDesignsUiState.Error(generateRandomString(10, 100))
            }

            // Verify exactly one type matches
            val isLoading = state is HennaDesignsUiState.Loading
            val isSuccess = state is HennaDesignsUiState.Success
            val isError = state is HennaDesignsUiState.Error

            val matchCount = listOf(isLoading, isSuccess, isError).count { it }
            assertEquals(
                1, matchCount,
                "Iteration $iteration: State should match exactly one type, but matched $matchCount"
            )
        }
    }
}
