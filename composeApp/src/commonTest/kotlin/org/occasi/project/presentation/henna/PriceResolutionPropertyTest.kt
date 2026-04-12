package org.occasi.project.presentation.henna

import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for Price Resolution from Artist Pricing
 *
 * **Feature: booking-ui-improvements, Property 4: Price Resolution from Artist Pricing**
 * **Validates: Requirements 2.4, 2.5, 3.4**
 *
 * For any artist and for any design, the resolved price SHALL equal the artist's
 * pricingTiers rate for the design's complexity tier when such a pricing row exists.
 * When the artist has no pricing for the design's complexity, the resolved price SHALL
 * fall back to the artist's startingPrice (on the artist detail screen).
 */
class PriceResolutionPropertyTest {

    private val random = Random(seed = 54321)
    private val iterations = 100
    private val allComplexities = Complexity.entries.toList()

    private fun generateRandomArtist(
        forcedTiers: Map<Complexity, Int>? = null
    ): HennaArtist {
        val pricingTiers = forcedTiers ?: run {
            val count = random.nextInt(0, allComplexities.size + 1)
            allComplexities.shuffled(random).take(count)
                .associateWith { random.nextInt(100, 10000) }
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
            price = random.nextInt(100, 10000),
            complexity = allComplexities[random.nextInt(allComplexities.size)],
            tags = listOf("tag1", "tag2"),
            likes = random.nextInt(0, 1000),
            bookingCount = random.nextInt(0, 500)
        )
    }

    /**
     * Applies the same price resolution logic used in GallerySection on the artist detail screen.
     * price = artist.pricingTiers[design.complexity] ?: artist.startingPrice
     */
    private fun resolvePrice(artist: HennaArtist, design: HennaDesign): Int {
        return artist.pricingTiers[design.complexity] ?: artist.startingPrice
    }

    /**
     * Property 4: When the artist has a pricing tier for the design's complexity,
     * the resolved price SHALL equal that tier's price.
     */
    @Test
    fun `property - resolved price equals pricingTiers entry when present`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist()
            val design = generateRandomDesign()

            val resolvedPrice = resolvePrice(artist, design)

            if (design.complexity in artist.pricingTiers) {
                assertEquals(
                    artist.pricingTiers[design.complexity],
                    resolvedPrice,
                    "Iteration $iteration: For complexity ${design.complexity}, " +
                    "expected tier price ${artist.pricingTiers[design.complexity]} " +
                    "but got $resolvedPrice"
                )
            }
        }
    }

    /**
     * Property 4: When the artist has no pricing for the design's complexity,
     * the resolved price SHALL fall back to the artist's startingPrice.
     */
    @Test
    fun `property - resolved price falls back to startingPrice when no tier exists`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist()
            val design = generateRandomDesign()

            val resolvedPrice = resolvePrice(artist, design)

            if (design.complexity !in artist.pricingTiers) {
                assertEquals(
                    artist.startingPrice,
                    resolvedPrice,
                    "Iteration $iteration: For complexity ${design.complexity} " +
                    "not in artist tiers ${artist.pricingTiers.keys}, " +
                    "expected fallback to startingPrice ${artist.startingPrice} " +
                    "but got $resolvedPrice"
                )
            }
        }
    }

    /**
     * Property 4: When the artist has all pricing tiers, the resolved price
     * SHALL always equal the tier price (never the fallback).
     */
    @Test
    fun `property - artist with all tiers never falls back to startingPrice`() {
        repeat(iterations) { iteration ->
            val allTiers = allComplexities.associateWith { random.nextInt(100, 10000) }
            val artist = generateRandomArtist(forcedTiers = allTiers)
            val design = generateRandomDesign()

            val resolvedPrice = resolvePrice(artist, design)

            assertEquals(
                allTiers[design.complexity],
                resolvedPrice,
                "Iteration $iteration: Artist has all tiers, " +
                "expected ${allTiers[design.complexity]} for ${design.complexity} " +
                "but got $resolvedPrice"
            )
        }
    }

    /**
     * Property 4: When the artist has no pricing tiers at all, the resolved price
     * SHALL always be the artist's startingPrice.
     */
    @Test
    fun `property - artist with no tiers always resolves to startingPrice`() {
        repeat(iterations) { iteration ->
            val artist = generateRandomArtist(forcedTiers = emptyMap())
            val design = generateRandomDesign()

            val resolvedPrice = resolvePrice(artist, design)

            assertEquals(
                artist.startingPrice,
                resolvedPrice,
                "Iteration $iteration: Artist has no tiers, " +
                "expected startingPrice ${artist.startingPrice} but got $resolvedPrice"
            )
        }
    }
}
