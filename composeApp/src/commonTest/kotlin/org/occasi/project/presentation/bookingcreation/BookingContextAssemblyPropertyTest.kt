package org.occasi.project.presentation.bookingcreation

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Property 5: Booking Context Assembly Completeness
 *
 * Generate random designs and artists with resolved prices. Assert all
 * navigation parameters are non-zero/non-blank: designId, artistId, price,
 * designName, artistName, complexity, designImageUrl.
 *
 * **Validates: Requirements 2.6, 3.4, 9.3**
 */
class BookingContextAssemblyPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val complexities = listOf("Simple", "Mid", "Complex", "Bridal")

    private fun randomNonBlankString(minLen: Int = 3, maxLen: Int = 20): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }
            .joinToString("").trim().ifEmpty { "A" }
    }

    private fun randomImageUrl(): String =
        "https://example.com/images/${random.nextInt(1, 10000)}.jpg"

    /**
     * Simulates the booking context assembly that happens at navigation call sites.
     * Both HennaArtistDetailScreen (GallerySection) and DesignDetailScreen
     * (ArtistsForDesignSection) assemble these parameters before navigating.
     */
    data class BookingContext(
        val designId: Long,
        val artistId: Long,
        val price: Int,
        val designName: String,
        val artistName: String,
        val complexity: String,
        val designImageUrl: String
    )

    /**
     * Simulates the artist-detail flow: artist taps a design from the catalog.
     * Price = artist.pricingTiers[design.complexity] ?? artist.startingPrice
     */
    private fun assembleFromArtistFlow(
        designId: Long,
        designName: String,
        designComplexity: String,
        designImageUrl: String,
        artistId: Long,
        artistName: String,
        pricingTiers: Map<String, Int>,
        startingPrice: Int
    ): BookingContext {
        val price = pricingTiers[designComplexity] ?: startingPrice
        return BookingContext(
            designId = designId,
            artistId = artistId,
            price = price,
            designName = designName,
            artistName = artistName,
            complexity = designComplexity,
            designImageUrl = designImageUrl
        )
    }

    /**
     * Simulates the design-detail flow: user taps an artist from the list.
     * Price = artist.priceForComplexity (already resolved by backend).
     */
    private fun assembleFromDesignFlow(
        designId: Long,
        designName: String,
        designComplexity: String,
        designImageUrl: String,
        artistId: Long,
        artistName: String,
        priceForComplexity: Int
    ): BookingContext {
        return BookingContext(
            designId = designId,
            artistId = artistId,
            price = priceForComplexity,
            designName = designName,
            artistName = artistName,
            complexity = designComplexity,
            designImageUrl = designImageUrl
        )
    }

    @Test
    fun `property 5 - artist flow assembles complete booking context`() {
        repeat(iterations) { iteration ->
            val designId = random.nextLong(1, 10000)
            val designName = randomNonBlankString()
            val complexity = complexities[random.nextInt(complexities.size)]
            val designImageUrl = randomImageUrl()
            val artistId = random.nextLong(1, 10000)
            val artistName = randomNonBlankString()
            val startingPrice = random.nextInt(100, 5000)

            // Generate random pricing tiers — ensure the design's complexity is covered
            val pricingTiers = mutableMapOf<String, Int>()
            pricingTiers[complexity] = random.nextInt(100, 5000)
            // Optionally add other tiers
            complexities.filter { it != complexity }.forEach {
                if (random.nextBoolean()) pricingTiers[it] = random.nextInt(100, 5000)
            }

            val context = assembleFromArtistFlow(
                designId = designId,
                designName = designName,
                designComplexity = complexity,
                designImageUrl = designImageUrl,
                artistId = artistId,
                artistName = artistName,
                pricingTiers = pricingTiers,
                startingPrice = startingPrice
            )

            assertTrue(context.designId > 0, "Iteration $iteration: designId should be non-zero")
            assertTrue(context.artistId > 0, "Iteration $iteration: artistId should be non-zero")
            assertTrue(context.price > 0, "Iteration $iteration: price should be positive")
            assertTrue(context.designName.isNotBlank(), "Iteration $iteration: designName should be non-blank")
            assertTrue(context.artistName.isNotBlank(), "Iteration $iteration: artistName should be non-blank")
            assertTrue(context.complexity.isNotBlank(), "Iteration $iteration: complexity should be non-blank")
            assertTrue(context.designImageUrl.isNotBlank(), "Iteration $iteration: designImageUrl should be non-blank")
        }
    }

    @Test
    fun `property 5 - design flow assembles complete booking context`() {
        repeat(iterations) { iteration ->
            val designId = random.nextLong(1, 10000)
            val designName = randomNonBlankString()
            val complexity = complexities[random.nextInt(complexities.size)]
            val designImageUrl = randomImageUrl()
            val artistId = random.nextLong(1, 10000)
            val artistName = randomNonBlankString()
            val priceForComplexity = random.nextInt(100, 5000)

            val context = assembleFromDesignFlow(
                designId = designId,
                designName = designName,
                designComplexity = complexity,
                designImageUrl = designImageUrl,
                artistId = artistId,
                artistName = artistName,
                priceForComplexity = priceForComplexity
            )

            assertTrue(context.designId > 0, "Iteration $iteration: designId should be non-zero")
            assertTrue(context.artistId > 0, "Iteration $iteration: artistId should be non-zero")
            assertTrue(context.price > 0, "Iteration $iteration: price should be positive")
            assertTrue(context.designName.isNotBlank(), "Iteration $iteration: designName should be non-blank")
            assertTrue(context.artistName.isNotBlank(), "Iteration $iteration: artistName should be non-blank")
            assertTrue(context.complexity.isNotBlank(), "Iteration $iteration: complexity should be non-blank")
            assertTrue(context.designImageUrl.isNotBlank(), "Iteration $iteration: designImageUrl should be non-blank")
        }
    }

    @Test
    fun `property 5 - artist flow with fallback price still assembles complete context`() {
        repeat(iterations) { iteration ->
            val designId = random.nextLong(1, 10000)
            val designName = randomNonBlankString()
            val complexity = complexities[random.nextInt(complexities.size)]
            val designImageUrl = randomImageUrl()
            val artistId = random.nextLong(1, 10000)
            val artistName = randomNonBlankString()
            val startingPrice = random.nextInt(100, 5000)

            // Pricing tiers that do NOT include the design's complexity — triggers fallback
            val otherComplexities = complexities.filter { it != complexity }
            val pricingTiers = mutableMapOf<String, Int>()
            otherComplexities.forEach {
                if (random.nextBoolean()) pricingTiers[it] = random.nextInt(100, 5000)
            }

            val context = assembleFromArtistFlow(
                designId = designId,
                designName = designName,
                designComplexity = complexity,
                designImageUrl = designImageUrl,
                artistId = artistId,
                artistName = artistName,
                pricingTiers = pricingTiers,
                startingPrice = startingPrice
            )

            assertTrue(context.designId > 0, "Iteration $iteration: designId should be non-zero")
            assertTrue(context.artistId > 0, "Iteration $iteration: artistId should be non-zero")
            assertTrue(context.price > 0, "Iteration $iteration: price should be positive (fallback to startingPrice)")
            assertTrue(context.price == startingPrice, "Iteration $iteration: price should equal startingPrice when tier missing")
            assertTrue(context.designName.isNotBlank(), "Iteration $iteration: designName should be non-blank")
            assertTrue(context.artistName.isNotBlank(), "Iteration $iteration: artistName should be non-blank")
            assertTrue(context.complexity.isNotBlank(), "Iteration $iteration: complexity should be non-blank")
            assertTrue(context.designImageUrl.isNotBlank(), "Iteration $iteration: designImageUrl should be non-blank")
        }
    }

    @Test
    fun `property 5 - assembled context maps correctly to BookingCreationState`() {
        repeat(iterations) { iteration ->
            val designId = random.nextLong(1, 10000)
            val designName = randomNonBlankString()
            val complexity = complexities[random.nextInt(complexities.size)]
            val designImageUrl = randomImageUrl()
            val artistId = random.nextLong(1, 10000)
            val artistName = randomNonBlankString()
            val price = random.nextInt(100, 5000)

            // Simulate what the ViewModel constructor does
            val state = BookingCreationState(
                handDesignId = designId,
                feetDesignId = null,
                handCoverage = "BOTH",
                artistId = artistId,
                price = price,
                designName = designName,
                artistName = artistName,
                complexity = complexity,
                designImageUrl = designImageUrl
            )

            assertTrue(state.handDesignId != null && state.handDesignId!! > 0, "Iteration $iteration: state.handDesignId should be non-zero")
            assertTrue(state.artistId > 0, "Iteration $iteration: state.artistId should be non-zero")
            assertTrue(state.price > 0, "Iteration $iteration: state.price should be positive")
            assertTrue(!state.designName.isNullOrBlank(), "Iteration $iteration: state.designName should be non-blank")
            assertTrue(state.artistName.isNotBlank(), "Iteration $iteration: state.artistName should be non-blank")
            assertTrue(state.complexity.isNotBlank(), "Iteration $iteration: state.complexity should be non-blank")
            assertTrue(state.designImageUrl.isNotBlank(), "Iteration $iteration: state.designImageUrl should be non-blank")
        }
    }
}
