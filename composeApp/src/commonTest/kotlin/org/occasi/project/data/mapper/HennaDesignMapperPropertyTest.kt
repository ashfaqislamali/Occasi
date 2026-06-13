package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.Complexity
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Test for HennaDesign DTO to Domain Mapping
 *
 * Validates that the mapper correctly converts DTOs to domain models,
 * including tag parsing, name mapping, design type, and complexity conversion.
 */
class HennaDesignMapperPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val complexities = listOf("Simple", "Mid", "Complex")
    private val designTypes = listOf("HAND", "FEET")
    private val sampleTagStrings = listOf(
        "BRIDAL,WEDDING,TRADITIONAL",
        "ARABIC,MINIMAL",
        "PARTY,FESTIVAL,HOLI",
        "BRIDAL",
        "WEDDING,SANGEET,EID",
        ""
    )

    private fun generateRandomString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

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
    fun `property - default optional fields map to zero values in domain`() {
        repeat(iterations) { iteration ->
            val dto = HennaDesignDto(
                id = random.nextLong(1, Long.MAX_VALUE),
                imageUrl = "https://picsum.photos/id/${random.nextInt(1, 1000)}/300/300",
                name = "Test Design",
                designType = designTypes.random(),
                complexity = complexities.random(),
                tags = sampleTagStrings.random()
                // likes and numberOfPeopleBooked use default values (0)
            )

            val domain = dto.toDomain()

            assertEquals(
                0, domain.likes,
                "Iteration $iteration: default likes should map to 0 in domain"
            )
            assertEquals(
                0, domain.bookingCount,
                "Iteration $iteration: default numberOfPeopleBooked should map to 0 bookingCount in domain"
            )
        }
    }

    @Test
    fun `property - DTO to Domain mapping preserves essential fields`() {
        repeat(iterations) { iteration ->
            val dto = generateRandomDto()
            val domain = dto.toDomain()

            assertEquals(dto.id, domain.id, "Iteration $iteration: id should be preserved")
            assertEquals(dto.imageUrl, domain.imageUrl, "Iteration $iteration: imageUrl should be preserved")
            assertEquals(dto.name, domain.name, "Iteration $iteration: name should be preserved")
            assertEquals(dto.designType, domain.designType.name, "Iteration $iteration: designType should be mapped correctly")
            assertEquals(
                Complexity.fromString(dto.complexity), domain.complexity,
                "Iteration $iteration: complexity should be converted correctly"
            )
            assertEquals(dto.likes, domain.likes, "Iteration $iteration: likes should be preserved")
            assertEquals(
                dto.numberOfPeopleBooked, domain.bookingCount,
                "Iteration $iteration: numberOfPeopleBooked should map to bookingCount"
            )
        }
    }

    @Test
    fun `property - tags are parsed correctly from DTO`() {
        repeat(iterations) { iteration ->
            val dto = generateRandomDto()
            val domain = dto.toDomain()

            // Tags should contain no empty strings
            domain.tags.forEach { tag ->
                assertTrue(tag.isNotEmpty(), "Iteration $iteration: tag should not be empty")
                assertEquals(tag.trim(), tag, "Iteration $iteration: tag should be trimmed")
                assertEquals(tag.lowercase().replaceFirstChar { it.uppercaseChar() }, tag, "Iteration $iteration: tag should be title case")
            }

            // No duplicates
            assertEquals(
                domain.tags.distinct().size, domain.tags.size,
                "Iteration $iteration: tags should have no duplicates"
            )
        }
    }

    @Test
    fun `property - unknown complexity defaults to SIMPLE`() {
        val unknownComplexities = listOf("Unknown", "invalid", "HARD", "easy", "", "123")

        repeat(iterations) { iteration ->
            val unknownComplexity = unknownComplexities.random()
            val dto = generateRandomDto().copy(complexity = unknownComplexity)
            val domain = dto.toDomain()

            assertEquals(
                Complexity.SIMPLE, domain.complexity,
                "Iteration $iteration: unknown complexity '$unknownComplexity' should default to SIMPLE"
            )
        }
    }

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
