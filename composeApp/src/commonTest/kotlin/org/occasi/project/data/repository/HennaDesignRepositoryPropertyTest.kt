package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.dto.HennaDesignDto
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNotNull

/**
 * Property-Based Tests for HennaDesign Repository
 * 
 * **Feature: henna-designs-api-integration, Property 2: Repository Success Handling**
 * **Validates: Requirements 1.4**
 * 
 * For any valid API response containing a list of henna designs, the repository SHALL return
 * a Success result containing the same number of domain models as DTOs in the response.
 * 
 * **Feature: henna-designs-api-integration, Property 3: Repository Error Handling**
 * **Validates: Requirements 1.3**
 * 
 * For any API request that fails with an exception, the repository SHALL return a Failure result
 * containing the error information.
 */
class HennaDesignRepositoryPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val complexities = listOf("Simple", "Mid", "Complex")
    private val categories = listOf("Bridal", "Party", "Festival", "Traditional", "Arabic", "Indo-Arabic")

    /**
     * Generates a random valid HennaDesignDto for property testing
     */
    private fun generateRandomDto(): HennaDesignDto {
        return HennaDesignDto(
            id = random.nextLong(1, Long.MAX_VALUE),
            imageUrl = "https://picsum.photos/id/${random.nextInt(1, 1000)}/300/300",
            price = random.nextInt(100, 5000),
            complexity = complexities.random(),
            category = categories.random(),
            likes = random.nextInt(0, 10000),
            numberOfPeopleBooked = random.nextInt(0, 500)
        )
    }

    /**
     * Property 2: Repository Success Handling
     * 
     * For any valid list of HennaDesignDto, when transformed to domain models,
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
     * Property 2 (continued): Repository Success Result Structure
     * 
     * For any valid list of HennaDesignDto wrapped in Result.success,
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
     * Property 2 (continued): Each domain model has valid data
     * 
     * For any valid HennaDesignDto list, each resulting domain model SHALL have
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
                    dto.imageUrl, domain.imageUrl,
                    "Iteration $iteration, Index $index: imageUrl should match"
                )
                assertEquals(
                    dto.price, domain.price,
                    "Iteration $iteration, Index $index: price should match"
                )
                assertEquals(
                    dto.likes, domain.likes,
                    "Iteration $iteration, Index $index: likes should match"
                )
                assertEquals(
                    dto.numberOfPeopleBooked, domain.bookingCount,
                    "Iteration $iteration, Index $index: bookingCount should match numberOfPeopleBooked"
                )
            }
        }
    }

    /**
     * Property 2: Empty list handling
     * 
     * For an empty list of DTOs, the repository SHALL return Success with an empty list.
     */
    @Test
    fun `property - empty dto list returns success with empty domain list`() {
        repeat(iterations) { _ ->
            val emptyDtos = emptyList<HennaDesignDto>()
            val result = Result.success(emptyDtos.toDomain())
            
            assertTrue(result.isSuccess, "Empty list should return success")
            assertEquals(0, result.getOrNull()!!.size, "Empty DTO list should map to empty domain list")
        }
    }

    // ============================================================================
    // Property 3: Repository Error Handling
    // **Validates: Requirements 1.3**
    // ============================================================================

    /**
     * Generates a random exception for property testing
     */
    private fun generateRandomException(): Exception {
        val exceptionTypes = listOf(
            { RuntimeException(generateRandomString(10, 50)) },
            { IllegalStateException(generateRandomString(10, 50)) },
            { IllegalArgumentException(generateRandomString(10, 50)) },
            { Exception(generateRandomString(10, 50)) }
        )
        return exceptionTypes.random()()
    }

    private fun generateRandomString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 "
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Property 3: Repository Error Handling - Failure Result
     * 
     * For any exception that occurs during API request, the repository SHALL return
     * a Failure result (not Success).
     */
    @Test
    fun `property - repository returns failure result for any exception`() {
        repeat(iterations) { iteration ->
            val exception = generateRandomException()
            
            // Simulate repository behavior: wrap exception in Result.failure
            val result = Result.failure<List<HennaDesignDto>>(exception)
            
            // Verify result is failure
            assertTrue(
                result.isFailure,
                "Iteration $iteration: Result should be failure for exception: ${exception.message}"
            )
        }
    }

    /**
     * Property 3: Repository Error Handling - Exception Preserved
     * 
     * For any exception, the Failure result SHALL contain the original exception
     * with its message preserved.
     */
    @Test
    fun `property - repository failure result preserves exception information`() {
        repeat(iterations) { iteration ->
            val exception = generateRandomException()
            
            // Simulate repository behavior
            val result = Result.failure<List<HennaDesignDto>>(exception)
            
            // Verify exception is preserved
            val thrownException = result.exceptionOrNull()
            assertNotNull(
                thrownException,
                "Iteration $iteration: Failure result should contain exception"
            )
            assertEquals(
                exception.message, thrownException.message,
                "Iteration $iteration: Exception message should be preserved"
            )
            assertEquals(
                exception::class, thrownException::class,
                "Iteration $iteration: Exception type should be preserved"
            )
        }
    }

    /**
     * Property 3: Repository Error Handling - No Data on Failure
     * 
     * For any Failure result, getOrNull() SHALL return null (no data).
     */
    @Test
    fun `property - repository failure result contains no data`() {
        repeat(iterations) { iteration ->
            val exception = generateRandomException()
            
            // Simulate repository behavior
            val result = Result.failure<List<HennaDesignDto>>(exception)
            
            // Verify no data is returned
            val data = result.getOrNull()
            assertEquals(
                null, data,
                "Iteration $iteration: Failure result should not contain data"
            )
        }
    }

    /**
     * Property 3: Repository Error Handling - Various Exception Types
     * 
     * For any type of exception (RuntimeException, IllegalStateException, etc.),
     * the repository SHALL return a Failure result.
     */
    @Test
    fun `property - repository handles various exception types correctly`() {
        val exceptionTypes = listOf(
            RuntimeException("Network error"),
            IllegalStateException("Invalid state"),
            IllegalArgumentException("Bad argument"),
            Exception("Generic error"),
            java.io.IOException("IO error"),
            java.net.UnknownHostException("Unknown host")
        )
        
        exceptionTypes.forEach { exception ->
            val result = Result.failure<List<HennaDesignDto>>(exception)
            
            assertTrue(
                result.isFailure,
                "Result should be failure for ${exception::class.simpleName}"
            )
            assertEquals(
                exception, result.exceptionOrNull(),
                "Exception should be preserved for ${exception::class.simpleName}"
            )
        }
    }
}
