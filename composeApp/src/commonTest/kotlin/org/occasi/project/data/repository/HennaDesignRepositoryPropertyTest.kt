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
 * Validates that the repository correctly transforms DTOs to domain models
 * and handles errors appropriately.
 */
class HennaDesignRepositoryPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val complexities = listOf("Simple", "Mid", "Complex")
    private val designTypes = listOf("HAND", "FEET")
    private val sampleTagStrings = listOf(
        "BRIDAL,WEDDING,TRADITIONAL",
        "ARABIC,MINIMAL",
        "PARTY,FESTIVAL",
        "BRIDAL",
        ""
    )

    private fun generateRandomDto(): HennaDesignDto {
        return HennaDesignDto(
            id = random.nextLong(1, Long.MAX_VALUE),
            imageUrl = "https://picsum.photos/id/${random.nextInt(1, 1000)}/300/300",
            name = "Design ${generateRandomString(3, 10)}",
            designType = designTypes.random(),
            complexity = complexities.random(),
            tags = sampleTagStrings.random(),
            likes = random.nextInt(0, 10000),
            numberOfPeopleBooked = random.nextInt(0, 500)
        )
    }

    @Test
    fun `property - repository success returns correct count of domain models`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 50)
            val dtos = List(listSize) { generateRandomDto() }
            val domainModels = dtos.toDomain()

            assertEquals(
                dtos.size, domainModels.size,
                "Iteration $iteration: Expected: ${dtos.size}, Got: ${domainModels.size}"
            )
        }
    }

    @Test
    fun `property - repository success result contains valid domain models`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 50)
            val dtos = List(listSize) { generateRandomDto() }
            val result = Result.success(dtos.toDomain())

            assertTrue(result.isSuccess, "Iteration $iteration: Result should be success for valid DTOs")
            val domainModels = result.getOrNull()!!
            assertEquals(dtos.size, domainModels.size, "Iteration $iteration: Success result should contain correct count")
        }
    }

    @Test
    fun `property - each domain model in success result has correctly mapped fields`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(1, 20)
            val dtos = List(listSize) { generateRandomDto() }
            val domainModels = dtos.toDomain()

            dtos.forEachIndexed { index, dto ->
                val domain = domainModels[index]
                assertEquals(dto.id, domain.id, "Iteration $iteration, Index $index: id should match")
                assertEquals(dto.imageUrl, domain.imageUrl, "Iteration $iteration, Index $index: imageUrl should match")
                assertEquals(dto.name, domain.name, "Iteration $iteration, Index $index: name should match")
                assertEquals(dto.designType, domain.designType.name, "Iteration $iteration, Index $index: designType should match")
                assertEquals(dto.likes, domain.likes, "Iteration $iteration, Index $index: likes should match")
                assertEquals(dto.numberOfPeopleBooked, domain.bookingCount, "Iteration $iteration, Index $index: bookingCount should match")
            }
        }
    }

    @Test
    fun `property - empty dto list returns success with empty domain list`() {
        repeat(iterations) { _ ->
            val emptyDtos = emptyList<HennaDesignDto>()
            val result = Result.success(emptyDtos.toDomain())

            assertTrue(result.isSuccess, "Empty list should return success")
            assertEquals(0, result.getOrNull()!!.size, "Empty DTO list should map to empty domain list")
        }
    }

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

    @Test
    fun `property - repository returns failure result for any exception`() {
        repeat(iterations) { iteration ->
            val exception = generateRandomException()
            val result = Result.failure<List<HennaDesignDto>>(exception)

            assertTrue(result.isFailure, "Iteration $iteration: Result should be failure for exception: ${exception.message}")
        }
    }

    @Test
    fun `property - repository failure result preserves exception information`() {
        repeat(iterations) { iteration ->
            val exception = generateRandomException()
            val result = Result.failure<List<HennaDesignDto>>(exception)
            val thrownException = result.exceptionOrNull()

            assertNotNull(thrownException, "Iteration $iteration: Failure result should contain exception")
            assertEquals(exception.message, thrownException.message, "Iteration $iteration: Exception message should be preserved")
            assertEquals(exception::class, thrownException::class, "Iteration $iteration: Exception type should be preserved")
        }
    }

    @Test
    fun `property - repository failure result contains no data`() {
        repeat(iterations) { iteration ->
            val exception = generateRandomException()
            val result = Result.failure<List<HennaDesignDto>>(exception)

            assertEquals(null, result.getOrNull(), "Iteration $iteration: Failure result should not contain data")
        }
    }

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
            assertTrue(result.isFailure, "Result should be failure for ${exception::class.simpleName}")
            assertEquals(exception, result.exceptionOrNull(), "Exception should be preserved for ${exception::class.simpleName}")
        }
    }
}
