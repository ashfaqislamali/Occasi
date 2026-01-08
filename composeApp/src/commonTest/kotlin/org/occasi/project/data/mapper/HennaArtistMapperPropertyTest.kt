package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.HennaArtistDto
import org.occasi.project.data.remote.dto.ArtistDesignDto
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Test for HennaArtist DTO to Domain Mapping
 * 
 * **Feature: henna-artists-api-integration, Property 2: DTO to Domain Mapping Round-Trip**
 * **Validates: Requirements 4.2, 4.3**
 * 
 * For any valid HennaArtistDto, mapping to domain and comparing essential fields
 * (id, name, location, rating, reviews, startingPrice) SHALL preserve all values correctly.
 */
class HennaArtistMapperPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    /**
     * Generates a random valid HennaArtistDto for property testing
     */
    private fun generateRandomDto(): HennaArtistDto {
        val id = random.nextLong(1, Long.MAX_VALUE)
        val name = generateRandomString(5, 50)
        val email = "${generateRandomString(5, 10)}@${generateRandomString(3, 8)}.com"
        val mobileNumber = "+91-${random.nextLong(1000000000, 9999999999)}"
        val cityName = generateRandomString(3, 20)
        val location = "${generateRandomString(5, 30)}, $cityName"
        val rating = random.nextInt(0, 6).toShort()
        val reviews = random.nextInt(0, 10000)
        val coverImage = if (random.nextBoolean()) "https://example.com/${generateRandomString(5, 20)}.jpg" else null
        val startingPrice = random.nextInt(100, 50000)
        val designs = List(random.nextInt(0, 5)) { generateRandomDesignDto() }

        return HennaArtistDto(
            id = id,
            name = name,
            email = email,
            mobileNumber = mobileNumber,
            cityName = cityName,
            location = location,
            rating = rating,
            reviews = reviews,
            coverImage = coverImage,
            startingPrice = startingPrice,
            designs = designs
        )
    }

    private fun generateRandomDesignDto(): ArtistDesignDto {
        return ArtistDesignDto(
            id = random.nextLong(1, Long.MAX_VALUE),
            name = if (random.nextBoolean()) generateRandomString(5, 30) else null,
            price = random.nextInt(100, 10000),
            imageUrl = if (random.nextBoolean()) "https://example.com/${generateRandomString(5, 20)}.jpg" else null
        )
    }

    private fun generateRandomString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Property 2: DTO to Domain Mapping Round-Trip
     * 
     * For any valid HennaArtistDto, mapping to domain SHALL preserve essential fields:
     * - id remains unchanged
     * - name remains unchanged
     * - location remains unchanged (not cityName)
     * - rating is converted to Float correctly
     * - reviewCount equals reviews
     * - startingPrice remains unchanged
     */
    @Test
    fun `property - DTO to Domain mapping preserves essential fields`() {
        repeat(iterations) { iteration ->
            val dto = generateRandomDto()
            val domain = dto.toDomain()

            assertEquals(
                dto.id, domain.id,
                "Iteration $iteration: id should be preserved"
            )
            assertEquals(
                dto.name, domain.name,
                "Iteration $iteration: name should be preserved"
            )
            assertEquals(
                dto.location, domain.location,
                "Iteration $iteration: location should be preserved (not cityName)"
            )
            assertEquals(
                dto.rating.toFloat(), domain.rating,
                "Iteration $iteration: rating should be converted to Float correctly"
            )
            assertEquals(
                dto.reviews, domain.reviewCount,
                "Iteration $iteration: reviews should map to reviewCount"
            )
            assertEquals(
                dto.startingPrice, domain.startingPrice,
                "Iteration $iteration: startingPrice should be preserved"
            )
        }
    }

    /**
     * Property: Null coverImage handling
     * 
     * For any HennaArtistDto with null coverImage, the domain model SHALL have empty string.
     */
    @Test
    fun `property - null coverImage maps to empty string`() {
        repeat(iterations) { iteration ->
            val dto = generateRandomDto().copy(coverImage = null)
            val domain = dto.toDomain()

            assertEquals(
                "", domain.coverImage,
                "Iteration $iteration: null coverImage should map to empty string"
            )
        }
    }

    /**
     * Property: Non-null coverImage preservation
     * 
     * For any HennaArtistDto with non-null coverImage, the domain model SHALL preserve it.
     */
    @Test
    fun `property - non-null coverImage is preserved`() {
        repeat(iterations) { iteration ->
            val imageUrl = "https://example.com/${generateRandomString(5, 20)}.jpg"
            val dto = generateRandomDto().copy(coverImage = imageUrl)
            val domain = dto.toDomain()

            assertEquals(
                imageUrl, domain.coverImage,
                "Iteration $iteration: non-null coverImage should be preserved"
            )
        }
    }

    /**
     * Property: isPopular derivation
     * 
     * For any HennaArtistDto, isPopular SHALL be true if and only if rating >= 4 AND reviews >= 100.
     */
    @Test
    fun `property - isPopular is correctly derived from rating and reviews`() {
        repeat(iterations) { iteration ->
            val dto = generateRandomDto()
            val domain = dto.toDomain()

            val expectedIsPopular = dto.rating >= 4 && dto.reviews >= 100
            assertEquals(
                expectedIsPopular, domain.isPopular,
                "Iteration $iteration: isPopular should be (rating >= 4 && reviews >= 100). " +
                "Rating: ${dto.rating}, Reviews: ${dto.reviews}"
            )
        }
    }

    /**
     * Property: List mapping preserves count
     * 
     * For any list of HennaArtistDto, mapping to domain SHALL produce a list of the same size.
     */
    @Test
    fun `property - list mapping preserves count`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 20)
            val dtos = List(listSize) { generateRandomDto() }
            val domains = dtos.toDomain()

            assertEquals(
                dtos.size, domains.size,
                "Iteration $iteration: list size should be preserved after mapping"
            )
        }
    }
}
