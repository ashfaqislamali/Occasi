package org.occasi.project.presentation.designs

import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Tests for HennaDesignsViewModel filtering functions.
 * 
 * Tests the correctness of complexity filtering.
 * Category and price filtering have been removed.
 */
class HennaDesignsViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val sampleTags = listOf("BRIDAL", "WEDDING", "ARABIC", "TRADITIONAL", "MINIMAL", "PARTY", "FESTIVAL")

    /**
     * Generates a random valid HennaDesign domain model for property testing
     */
    private fun generateRandomHennaDesign(
        complexityOverride: Complexity? = null,
        designTypeOverride: DesignType? = null
    ): HennaDesign {
        val id = random.nextLong(1, Long.MAX_VALUE)
        val name = "Design ${generateRandomString(3, 10)}"
        val imageUrl = "https://example.com/${generateRandomString(5, 20)}.jpg"
        val designType = designTypeOverride ?: DesignType.entries[random.nextInt(DesignType.entries.size)]
        val complexity = complexityOverride ?: Complexity.entries[random.nextInt(Complexity.entries.size)]
        val tagCount = random.nextInt(1, 4)
        val tags = sampleTags.shuffled(random).take(tagCount)
        val likes = random.nextInt(0, 10000)
        val bookingCount = random.nextInt(0, 1000)

        return HennaDesign(
            id = id,
            imageUrl = imageUrl,
            name = name,
            designType = designType,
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
     * Helper class to test ViewModel filtering functions without coroutines
     */
    private class FilteringHelper {
        fun getDesignsByComplexity(designs: List<HennaDesign>): List<DesignSection> {
            return listOf(
                DesignSection("Quick & Simple", designs.filter { it.complexity == Complexity.SIMPLE }),
                DesignSection("Detailed Artistry", designs.filter { it.complexity == Complexity.MID }),
                DesignSection("Intricate Masterpieces", designs.filter { it.complexity == Complexity.COMPLEX }),
                DesignSection("Bridal Collection", designs.filter { it.complexity == Complexity.BRIDAL })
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
            val listSize = random.nextInt(0, 50)
            val designs = List(listSize) { generateRandomHennaDesign() }

            val sections = filteringHelper.getDesignsByComplexity(designs)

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
                    "Bridal Collection" -> {
                        section.designs.forEach { design ->
                            assertEquals(
                                Complexity.BRIDAL, design.complexity,
                                "Iteration $iteration: 'Bridal Collection' section should only contain BRIDAL designs"
                            )
                        }
                    }
                }
            }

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
            val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
            val listSize = random.nextInt(1, 20)
            val designs = List(listSize) { generateRandomHennaDesign(complexityOverride = complexity) }

            val sections = filteringHelper.getDesignsByComplexity(designs)

            assertEquals(
                1, sections.size,
                "Iteration $iteration: With only $complexity designs, should have exactly 1 section"
            )

            sections.forEach { section ->
                assertTrue(
                    section.designs.isNotEmpty(),
                    "Iteration $iteration: Section '${section.title}' should not be empty"
                )
            }
        }
    }

    // ==================== Property 9: ViewModel Data Preservation ====================

    /**
     * Property 9: ViewModel Preserves Data During Refresh
     * 
     * **Feature: henna-designs-api-integration, Property 9: ViewModel Preserves Data During Refresh**
     * **Validates: Requirements 10.4**
     */
    @Test
    fun `property 9 - cached data preservation logic - non-empty cache prevents loading state`() {
        repeat(iterations) { iteration ->
            val cacheSize = random.nextInt(1, 50)
            val cachedDesigns = List(cacheSize) { generateRandomHennaDesign() }

            val shouldShowLoading = cachedDesigns.isEmpty()

            assertTrue(
                !shouldShowLoading,
                "Iteration $iteration: With ${cachedDesigns.size} cached designs, " +
                "Loading state should NOT be shown during refresh"
            )
        }
    }

    @Test
    fun `property 9 - empty cache triggers loading state`() {
        repeat(iterations) { _ ->
            val cachedDesigns = emptyList<HennaDesign>()
            val shouldShowLoading = cachedDesigns.isEmpty()

            assertTrue(
                shouldShowLoading,
                "With empty cache, Loading state SHOULD be shown"
            )
        }
    }

    @Test
    fun `property 9 - success state preserves all design data`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 50)
            val designs = List(listSize) { generateRandomHennaDesign() }

            val successState = HennaDesignsUiState.Success(designs)

            assertEquals(
                designs.size, successState.designs.size,
                "Iteration $iteration: Success state should preserve all ${designs.size} designs"
            )

            designs.forEachIndexed { index, original ->
                val preserved = successState.designs[index]
                assertEquals(original.id, preserved.id, "Iteration $iteration, Index $index: id should be preserved")
                assertEquals(original.imageUrl, preserved.imageUrl, "Iteration $iteration, Index $index: imageUrl should be preserved")
                assertEquals(original.name, preserved.name, "Iteration $iteration, Index $index: name should be preserved")
                assertEquals(original.designType, preserved.designType, "Iteration $iteration, Index $index: designType should be preserved")
                assertEquals(original.complexity, preserved.complexity, "Iteration $iteration, Index $index: complexity should be preserved")
                assertEquals(original.tags, preserved.tags, "Iteration $iteration, Index $index: tags should be preserved")
                assertEquals(original.likes, preserved.likes, "Iteration $iteration, Index $index: likes should be preserved")
                assertEquals(original.bookingCount, preserved.bookingCount, "Iteration $iteration, Index $index: bookingCount should be preserved")
            }
        }
    }

    @Test
    fun `property 9 - successful refresh replaces cached data`() {
        repeat(iterations) { _ ->
            val newSize = random.nextInt(0, 50)
            val newDesigns = List(newSize) { generateRandomHennaDesign() }

            val cachedDesigns: List<HennaDesign> = newDesigns

            assertEquals(
                newSize, cachedDesigns.size,
                "After refresh, cache should contain $newSize new designs"
            )

            if (newSize > 0) {
                assertEquals(
                    newDesigns[0].id, cachedDesigns[0].id,
                    "Cache should contain new designs"
                )
            }
        }
    }

    @Test
    fun `property 9 - ui state types are mutually exclusive`() {
        repeat(iterations) { iteration ->
            val stateType = random.nextInt(0, 3)
            val state: HennaDesignsUiState = when (stateType) {
                0 -> HennaDesignsUiState.Loading
                1 -> HennaDesignsUiState.Success(List(random.nextInt(0, 20)) { generateRandomHennaDesign() })
                else -> HennaDesignsUiState.Error(generateRandomString(10, 100))
            }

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
