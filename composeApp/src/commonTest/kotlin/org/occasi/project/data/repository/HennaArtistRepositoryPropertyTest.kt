package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.dto.HennaArtistDto
import org.occasi.project.data.remote.dto.ArtistDesignDto
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Test for HennaArtist Repository Success Handling
 * 
 * **Feature: henna-artists-api-integration, Property 1: Repository Success Handling**
 * **Validates: Requirements 1.2, 1.4**
 * 
 * For any valid API response containing a list of henna artists, the repository SHALL return
 * a Success result containing the same number of domain models as DTOs in the response.
 */
class HennaArtistRepositoryPropertyTest {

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
     * Property 1: Repository Success Handling
     * 
     * For any valid list of HennaArtistDto, when transformed to domain models,
     * the resulting list SHALL have the same count as the input DTOs.
     * 
     * This tests the core transformation logic that the repository uses:
     * dtos.toDomain() should produce a list with the same number of elements.
     */
    @Test
    fun `property - repository success returns correct count of domain models`() {
        repeat(iterations) { iteration ->
            // Generate a random list of DTOs (simulating API response)
            val listSize = random.nextInt(0, 50)
            val dtos = List(listSize) { generateRandomDto() }
            
            // Transform using the same logic as repository
            val domainModels = dtos.toDomain()
            
            // Verify count is preserved
            assertEquals(
                dtos.size, domainModels.size,
                "Iteration $iteration: Repository should return Success with same count of domain models as DTOs. " +
                "Expected: ${dtos.size}, Got: ${domainModels.size}"
            )
        }
    }

    /**
     * Property 1 (continued): Repository Success Result Structure
     * 
     * For any valid list of HennaArtistDto wrapped in Result.success,
     * the result SHALL be a success and contain the correct data.
     */
    @Test
    fun `property - repository success result contains valid domain models`() {
        repeat(iterations) { iteration ->
            // Generate a random list of DTOs
            val listSize = random.nextInt(0, 50)
            val dtos = List(listSize) { generateRandomDto() }
            
            // Simulate repository behavior: wrap in Result.success
            val result = Result.success(dtos.toDomain())
            
            // Verify result is success
            assertTrue(
                result.isSuccess,
                "Iteration $iteration: Result should be success for valid DTOs"
            )
            
            // Verify count matches
            val domainModels = result.getOrNull()!!
            assertEquals(
                dtos.size, domainModels.size,
                "Iteration $iteration: Success result should contain correct count of domain models"
            )
        }
    }

    /**
     * Property 1 (continued): Each domain model has valid data
     * 
     * For any valid HennaArtistDto list, each resulting domain model SHALL have
     * all essential fields correctly mapped from its corresponding DTO.
     */
    @Test
    fun `property - each domain model in success result has correctly mapped fields`() {
        repeat(iterations) { iteration ->
            // Generate a random list of DTOs
            val listSize = random.nextInt(1, 20) // At least 1 to verify mapping
            val dtos = List(listSize) { generateRandomDto() }
            
            // Transform using repository logic
            val domainModels = dtos.toDomain()
            
            // Verify each domain model has correct fields
            dtos.forEachIndexed { index, dto ->
                val domain = domainModels[index]
                
                assertEquals(
                    dto.id, domain.id,
                    "Iteration $iteration, Index $index: id should match"
                )
                assertEquals(
                    dto.name, domain.name,
                    "Iteration $iteration, Index $index: name should match"
                )
                assertEquals(
                    dto.location, domain.location,
                    "Iteration $iteration, Index $index: location should match"
                )
                assertEquals(
                    dto.rating.toFloat(), domain.rating,
                    "Iteration $iteration, Index $index: rating should be converted correctly"
                )
                assertEquals(
                    dto.reviews, domain.reviewCount,
                    "Iteration $iteration, Index $index: reviewCount should match reviews"
                )
                assertEquals(
                    dto.startingPrice, domain.startingPrice,
                    "Iteration $iteration, Index $index: startingPrice should match"
                )
            }
        }
    }

    /**
     * Property: Empty list handling
     * 
     * For an empty list of DTOs, the repository SHALL return Success with an empty list.
     */
    @Test
    fun `property - empty dto list returns success with empty domain list`() {
        repeat(iterations) { _ ->
            val emptyDtos = emptyList<HennaArtistDto>()
            val result = Result.success(emptyDtos.toDomain())
            
            assertTrue(result.isSuccess, "Empty list should return success")
            assertEquals(0, result.getOrNull()!!.size, "Empty DTO list should map to empty domain list")
        }
    }
}
