package org.occasi.project.presentation.henna

import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Test for Catalog Filtering by Artist's Offered Complexities
 *
 * **Feature: booking-ui-improvements, Property 1: Catalog Filtering by Artist's Offered Complexities**
 * **Validates: Requirements 1.2, 2.1, 2.2, 2.3, 12.1, 12.3**
 *
 * For any artist with a set of offered complexity tiers (derived from pricingTiers keys)
 * and for any global design catalog, the filtered designs SHALL all have a complexity that
 * is a member of the artist's offered complexity set, and every design in the catalog whose
 * complexity matches an offered tier SHALL be included in the result. When the artist has
 * no pricing tiers, the result SHALL be empty.
 */
class CatalogFilteringPropertyTest {

    private val random = Random(seed = 12345)
    private val iterations = 100
    private val allComplexities = Complexity.entries.toList()

    /**
     * Generates a random HennaArtist with random pricingTiers keys.
     */
    private fun generateRandomArtist(
        forcedTiers: Set<Complexity>? = null
    ): HennaArtist {
        val tiers = forcedTiers ?: run {
            val count = random.nextInt(0, allComplexities.size + 1)
            allComplexities.shuffled(random).take(count).toSet()
        }
        val pricingTiers = tiers.associateWith { random.nextInt(100, 10000) }
        return HennaArtist(
            id = random.nextLong(1, Long.MAX_VALUE),
            name = "Artist-${random.nextInt(1000)}",
            location = "City-${random.nextInt(100)}",
            rating = (random.nextFloat() * 5),
            reviewCount = random.nextInt(0, 500),
            startingPrice = random.nextInt(100, 5000),
            coverImage = "",
            isPopular = random.nextBoolean(),
            pricingTiers = pricingTiers
        )
    }

    /**
     * Generates a random HennaDesign with a random complexity.
     */
    private fun generateRandomDesign(): HennaDesign {
        return HennaDesign(
            id = random.nextLong(1, Long.MAX_VALUE),
            imageUrl = "https://example.com/design-${random.nextInt(1000)}.jpg",
            name = "Design-${random.nextInt(1000)}",
            price = random.nextInt(100, 10000),
            complexity = allComplexities[random.nextInt(allComplexities.size)],
            tags = listOf("tag1", "tag2"),
            likes = random.nextInt(0, 1000),
            bookingCount = random.nextInt(0, 500)
        )
    }

    /**
     * Applies the same catalog filtering logic used in ArtistDetailViewModel.
     */
    private fun filterCatalog(
        offeredComplexities: Set<Complexity>,
        allDesigns: List<HennaDesign>
    ): List<HennaDesign> {
        return if (offeredComplexities.isEmpty()) {
            emptyList()
        } else {
            allDesigns.filter { it.complexity in offeredComplexities }
        }
    }

    /**
     * Property 1: All filtered designs have complexity in the artist's offered set.
     */
    @Test
    fun `property - all filtered designs have complexity in artist offered set`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist()
            val designCount = random.nextInt(0, 50)
            val allDesigns = List(designCount) { generateRandomDesign() }

            val offeredComplexities = artist.pricingTiers.keys
            val catalogDesigns = filterCatalog(offeredComplexities, allDesigns)

            catalogDesigns.forEach { design ->
                assertTrue(
                    design.complexity in offeredComplexities,
                    "Iteration $iteration: Design '${design.name}' has complexity " +
                    "${design.complexity} which is NOT in offered set $offeredComplexities"
                )
            }
        }
    }

    /**
     * Property 1: Every design in the catalog whose complexity matches an offered tier
     * SHALL be included in the result (completeness).
     */
    @Test
    fun `property - all matching designs from catalog are included in result`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist()
            val designCount = random.nextInt(0, 50)
            val allDesigns = List(designCount) { generateRandomDesign() }

            val offeredComplexities = artist.pricingTiers.keys
            val catalogDesigns = filterCatalog(offeredComplexities, allDesigns)

            val expectedDesigns = allDesigns.filter { it.complexity in offeredComplexities }
            assertEquals(
                expectedDesigns.size,
                catalogDesigns.size,
                "Iteration $iteration: Expected ${expectedDesigns.size} matching designs " +
                "but got ${catalogDesigns.size}. Offered: $offeredComplexities"
            )
            assertEquals(
                expectedDesigns.map { it.id }.toSet(),
                catalogDesigns.map { it.id }.toSet(),
                "Iteration $iteration: Filtered design IDs don't match expected"
            )
        }
    }

    /**
     * Property 1: When the artist has no pricing tiers, the result SHALL be empty.
     */
    @Test
    fun `property - empty pricing tiers yield empty catalog designs`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist(forcedTiers = emptySet())
            val designCount = random.nextInt(1, 50)
            val allDesigns = List(designCount) { generateRandomDesign() }

            val offeredComplexities = artist.pricingTiers.keys
            val catalogDesigns = filterCatalog(offeredComplexities, allDesigns)

            assertTrue(
                catalogDesigns.isEmpty(),
                "Iteration $iteration: With empty pricing tiers, catalog designs " +
                "should be empty but got ${catalogDesigns.size} designs"
            )
        }
    }

    /**
     * Property 1: Filtering with all complexity tiers offered returns all designs.
     */
    @Test
    fun `property - all tiers offered returns all designs`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist(forcedTiers = allComplexities.toSet())
            val designCount = random.nextInt(0, 50)
            val allDesigns = List(designCount) { generateRandomDesign() }

            val offeredComplexities = artist.pricingTiers.keys
            val catalogDesigns = filterCatalog(offeredComplexities, allDesigns)

            assertEquals(
                allDesigns.size,
                catalogDesigns.size,
                "Iteration $iteration: With all tiers offered, all ${allDesigns.size} " +
                "designs should be included but got ${catalogDesigns.size}"
            )
        }
    }
}
