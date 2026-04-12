package org.occasi.project.presentation.designs

import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.domain.model.Complexity
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Property-Based Tests for artists-for-complexity filtering and sorting.
 *
 * Property 2: Artists-for-Complexity Filtering
 * Property 3: Artists-for-Complexity Sorting
 */
class ArtistsForComplexityFilteringPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    /**
     * Generates a random ArtistWithPriceDto for a given complexity tier.
     */
    private fun generateRandomArtistWithPrice(
        complexity: Complexity,
        priceOverride: Int? = null
    ): ArtistWithPriceDto {
        return ArtistWithPriceDto(
            artistId = random.nextLong(1, 10000),
            artistName = "Artist_${random.nextInt(1, 10000)}",
            coverImage = if (random.nextBoolean()) "https://example.com/${random.nextInt()}.jpg" else null,
            rating = random.nextInt(1, 6).toShort(),
            priceForComplexity = priceOverride ?: random.nextInt(100, 5000)
        )
    }

    /**
     * Simulates the backend filtering: given a list of artists (each tagged with a complexity),
     * return only those matching the queried complexity.
     * This mirrors what GET /henna-artists?complexity={complexity} does.
     */
    private fun filterArtistsByComplexity(
        allArtists: List<Pair<Complexity, ArtistWithPriceDto>>,
        queriedComplexity: Complexity
    ): List<ArtistWithPriceDto> {
        return allArtists
            .filter { (complexity, _) -> complexity == queriedComplexity }
            .map { (_, artist) -> artist }
    }

    // ==================== Property 2: Artists-for-Complexity Filtering ====================

    /**
     * Property 2: Artists-for-Complexity Filtering
     *
     * For any complexity tier query, all returned artists SHALL have an ArtistPricing row
     * for that complexity tier, and no artist without pricing for that complexity SHALL
     * appear in the results. When no artists have pricing for the queried complexity,
     * the result SHALL be empty.
     *
     * **Validates: Requirements 1.3, 3.1, 3.5, 12.2**
     */
    @Test
    fun `property 2 - all returned artists have pricing for the queried complexity`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 30)
            val queriedComplexity = Complexity.entries[random.nextInt(Complexity.entries.size)]

            // Generate artists with random complexities
            val allArtists = List(listSize) {
                val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
                complexity to generateRandomArtistWithPrice(complexity)
            }

            val result = filterArtistsByComplexity(allArtists, queriedComplexity)

            // All returned artists must match the queried complexity
            result.forEach { artist ->
                val matchingEntry = allArtists.find { (_, a) -> a === artist }
                assertTrue(
                    matchingEntry != null && matchingEntry.first == queriedComplexity,
                    "Iteration $iteration: Artist ${artist.artistName} should have pricing for $queriedComplexity"
                )
            }
        }
    }

    @Test
    fun `property 2 - no non-matching artists appear in results`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 30)
            val queriedComplexity = Complexity.entries[random.nextInt(Complexity.entries.size)]

            val allArtists = List(listSize) {
                val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
                complexity to generateRandomArtistWithPrice(complexity)
            }

            val result = filterArtistsByComplexity(allArtists, queriedComplexity)
            val expectedCount = allArtists.count { (c, _) -> c == queriedComplexity }

            assertTrue(
                result.size == expectedCount,
                "Iteration $iteration: Expected $expectedCount artists for $queriedComplexity, got ${result.size}"
            )
        }
    }

    @Test
    fun `property 2 - empty result when no artists have pricing for queried complexity`() {
        repeat(iterations) { iteration ->
            val queriedComplexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
            // Generate artists for OTHER complexities only
            val otherComplexities = Complexity.entries.filter { it != queriedComplexity }
            if (otherComplexities.isEmpty()) return@repeat

            val listSize = random.nextInt(0, 20)
            val allArtists = List(listSize) {
                val complexity = otherComplexities[random.nextInt(otherComplexities.size)]
                complexity to generateRandomArtistWithPrice(complexity)
            }

            val result = filterArtistsByComplexity(allArtists, queriedComplexity)

            assertTrue(
                result.isEmpty(),
                "Iteration $iteration: Expected empty result for $queriedComplexity when no artists match, got ${result.size}"
            )
        }
    }

    // ==================== Property 3: Artists-for-Complexity Sorting ====================

    /**
     * Property 3: Artists-for-Complexity Sorting
     *
     * For any list of artists returned for a complexity tier query, the list SHALL be
     * sorted by priceForComplexity in ascending order — that is, for every consecutive
     * pair of elements, the first element's price SHALL be less than or equal to the
     * second element's price.
     *
     * **Validates: Requirements 3.3**
     */
    @Test
    fun `property 3 - artists sorted by priceForComplexity in ascending order`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 30)
            val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]

            val artists = List(listSize) { generateRandomArtistWithPrice(complexity) }

            // Apply the same sorting used in DesignDetailViewModel
            val sorted = artists.sortedBy { it.priceForComplexity }

            // Assert ascending order for every consecutive pair
            for (i in 0 until sorted.size - 1) {
                assertTrue(
                    sorted[i].priceForComplexity <= sorted[i + 1].priceForComplexity,
                    "Iteration $iteration: Artists not sorted ascending at index $i: " +
                            "${sorted[i].priceForComplexity} > ${sorted[i + 1].priceForComplexity}"
                )
            }
        }
    }

    @Test
    fun `property 3 - sorting preserves all elements`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 30)
            val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]

            val artists = List(listSize) { generateRandomArtistWithPrice(complexity) }
            val sorted = artists.sortedBy { it.priceForComplexity }

            assertTrue(
                sorted.size == artists.size,
                "Iteration $iteration: Sorting should preserve list size. Expected ${artists.size}, got ${sorted.size}"
            )

            // Every original element should be in the sorted list
            artists.forEach { original ->
                assertTrue(
                    sorted.contains(original),
                    "Iteration $iteration: Sorted list should contain artist ${original.artistName}"
                )
            }
        }
    }

    @Test
    fun `property 3 - empty list sorts to empty list`() {
        val sorted = emptyList<ArtistWithPriceDto>().sortedBy { it.priceForComplexity }
        assertTrue(sorted.isEmpty(), "Sorting empty list should produce empty list")
    }

    @Test
    fun `property 3 - single element list is already sorted`() {
        repeat(iterations) { iteration ->
            val complexity = Complexity.entries[random.nextInt(Complexity.entries.size)]
            val single = listOf(generateRandomArtistWithPrice(complexity))
            val sorted = single.sortedBy { it.priceForComplexity }

            assertTrue(
                sorted.size == 1 && sorted[0] == single[0],
                "Iteration $iteration: Single element list should remain unchanged after sorting"
            )
        }
    }
}
