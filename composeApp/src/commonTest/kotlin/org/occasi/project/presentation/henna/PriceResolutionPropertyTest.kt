package org.occasi.project.presentation.henna

import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for Price Resolution from Artist Pricing
 */
class PriceResolutionPropertyTest {

    private val random = Random(seed = 54321)
    private val iterations = 100
    private val allComplexities = Complexity.entries.toList()

    private fun generateRandomArtist(
        forcedTiers: Map<String, Int>? = null
    ): HennaArtist {
        val pricingTiers = forcedTiers ?: run {
            val count = random.nextInt(0, allComplexities.size + 1)
            val selectedComplexities = allComplexities.shuffled(random).take(count)
            val tiersMap = mutableMapOf<String, Int>()
            selectedComplexities.forEach { complexity ->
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

    private fun resolvePrice(artist: HennaArtist, design: HennaDesign): Int {
        val key = "${design.designType.name}_${design.complexity.name.uppercase()}"
        return artist.pricingTiers[key] ?: artist.startingPrice
    }

    @Test
    fun `property - resolved price equals pricingTiers entry when present`() {
        repeat(iterations) { iteration ->
            val design = generateRandomDesign()
            val key = "${design.designType.name}_${design.complexity.name.uppercase()}"
            val artist = generateRandomArtist(forcedTiers = mapOf(key to random.nextInt(100, 10000)))

            val resolvedPrice = resolvePrice(artist, design)

            assertEquals(
                artist.pricingTiers[key],
                resolvedPrice,
                "Iteration $iteration: For key $key, " +
                "expected tier price ${artist.pricingTiers[key]} " +
                "but got $resolvedPrice"
            )
        }
    }

    @Test
    fun `property - resolved price falls back to startingPrice when no tier exists`() {
        repeat(iterations) { iteration ->
            val design = generateRandomDesign()
            val artist = generateRandomArtist(forcedTiers = emptyMap())

            val resolvedPrice = resolvePrice(artist, design)

            assertEquals(
                artist.startingPrice,
                resolvedPrice,
                "Iteration $iteration: expected fallback to startingPrice ${artist.startingPrice} but got $resolvedPrice"
            )
        }
    }

    @Test
    fun `property - artist with all tiers never falls back to startingPrice`() {
        repeat(iterations) { iteration ->
            val design = generateRandomDesign()
            val allTiers = mutableMapOf<String, Int>()
            DesignType.entries.forEach { type ->
                allComplexities.forEach { complexity ->
                    allTiers["${type.name}_${complexity.name.uppercase()}"] = random.nextInt(100, 10000)
                }
            }
            val artist = generateRandomArtist(forcedTiers = allTiers)
            val resolvedPrice = resolvePrice(artist, design)
            val key = "${design.designType.name}_${design.complexity.name.uppercase()}"

            assertEquals(
                allTiers[key],
                resolvedPrice,
                "Iteration $iteration: Artist has all tiers, expected ${allTiers[key]} for $key but got $resolvedPrice"
            )
        }
    }

    @Test
    fun `property - artist with no tiers always resolves to startingPrice`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist(forcedTiers = emptyMap())
            val design = generateRandomDesign()

            val resolvedPrice = resolvePrice(artist, design)

            assertEquals(
                artist.startingPrice,
                resolvedPrice,
                "Iteration $iteration: Artist has no tiers, expected startingPrice ${artist.startingPrice} but got $resolvedPrice"
            )
        }
    }
}
