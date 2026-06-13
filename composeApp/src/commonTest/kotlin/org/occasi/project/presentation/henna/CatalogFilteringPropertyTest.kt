package org.occasi.project.presentation.henna

import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Test for Catalog Filtering by Artist's Offered Complexities
 */
class CatalogFilteringPropertyTest {

    private val random = Random(seed = 12345)
    private val iterations = 100
    private val allComplexities = Complexity.entries.toList()

    private fun generateRandomArtist(
        forcedTiers: Set<String>? = null
    ): HennaArtist {
        val pricingTiers = forcedTiers?.associateWith { random.nextInt(100, 10000) } ?: run {
            val count = random.nextInt(0, 5)
            val tiersMap = mutableMapOf<String, Int>()
            repeat(count) {
                val complexity = allComplexities[random.nextInt(allComplexities.size)]
                val type = if (random.nextBoolean()) "HAND" else "FEET"
                tiersMap["${type}_${complexity.name.uppercase()}"] = random.nextInt(100, 10000)
            }
            tiersMap
        }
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

    private fun generateRandomDesign(): HennaDesign {
        return HennaDesign(
            id = random.nextLong(1, Long.MAX_VALUE),
            imageUrl = "https://example.com/design-${random.nextInt(1000)}.jpg",
            name = "Design-${random.nextInt(1000)}",
            designType = if (random.nextBoolean()) DesignType.HAND else DesignType.FEET,
            complexity = allComplexities[random.nextInt(allComplexities.size)],
            tags = listOf("tag1", "tag2"),
            likes = random.nextInt(0, 1000),
            bookingCount = random.nextInt(0, 500)
        )
    }

    private fun filterCatalog(
        offeredComplexities: Set<String>,
        allDesigns: List<HennaDesign>
    ): List<HennaDesign> {
        return if (offeredComplexities.isEmpty()) {
            emptyList()
        } else {
            allDesigns.filter { "${it.designType.name.uppercase()}_${it.complexity.name.uppercase()}" in offeredComplexities }
        }
    }

    @Test
    fun `property - all filtered designs have complexity in artist offered set`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist()
            val designCount = random.nextInt(0, 50)
            val allDesigns = List(designCount) { generateRandomDesign() }

            val offeredComplexities = artist.pricingTiers.keys
            val catalogDesigns = filterCatalog(offeredComplexities, allDesigns)

            catalogDesigns.forEach { design ->
                val key = "${design.designType.name.uppercase()}_${design.complexity.name.uppercase()}"
                assertTrue(
                    key in offeredComplexities,
                    "Iteration $iteration: Design '${design.name}' has key " +
                    "$key which is NOT in offered set $offeredComplexities"
                )
            }
        }
    }

    @Test
    fun `property - all matching designs from catalog are included in result`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist()
            val designCount = random.nextInt(0, 50)
            val allDesigns = List(designCount) { generateRandomDesign() }

            val offeredComplexities = artist.pricingTiers.keys
            val catalogDesigns = filterCatalog(offeredComplexities, allDesigns)

            val expectedDesigns = allDesigns.filter {
                "${it.designType.name.uppercase()}_${it.complexity.name.uppercase()}" in offeredComplexities
            }
            assertEquals(
                expectedDesigns.size,
                catalogDesigns.size,
                "Iteration $iteration: Expected ${expectedDesigns.size} matching designs but got ${catalogDesigns.size}"
            )
        }
    }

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
                "Iteration $iteration: With empty pricing tiers, catalog designs should be empty"
            )
        }
    }

    @Test
    fun `property - all tiers offered returns all designs`() {
        repeat(iterations) { iteration ->
            val allPossibleTiers = mutableSetOf<String>()
            DesignType.entries.forEach { type ->
                allComplexities.forEach { complexity ->
                    allPossibleTiers.add("${type.name.uppercase()}_${complexity.name.uppercase()}")
                }
            }
            val artist = generateRandomArtist(forcedTiers = allPossibleTiers)
            val designCount = random.nextInt(0, 50)
            val allDesigns = List(designCount) { generateRandomDesign() }

            val offeredComplexities = artist.pricingTiers.keys
            val catalogDesigns = filterCatalog(offeredComplexities, allDesigns)

            assertEquals(
                allDesigns.size,
                catalogDesigns.size,
                "Iteration $iteration: With all tiers offered, all designs should be included"
            )
        }
    }
}
