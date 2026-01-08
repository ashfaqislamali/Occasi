package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.Category
import org.occasi.project.domain.model.Complexity
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for HennaDesign DTO to Domain Mapping
 * 
 * **Feature: henna-designs-api-integration, Property 10: Null Optional Fields Default Handling**
 * **Validates: Requirements 9.4**
 * 
 * For any HennaDesignDto with null optional fields (likes, numberOfPeopleBooked),
 * the mapper SHALL produce a valid domain model with sensible default values (0 for numeric fields).
 */
class HennaDesignMapperPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val complexities = listOf("Simple", "Mid", "Complex")
    private val categories = listOf("Bridal", "Party", "Festival", "Traditional", "Arabic", "Indo-Arabic")

    private fun generateRandomString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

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
     * Property 10: Null Optional Fields Default Handling
     * 
     * For any HennaDesignDto with default values for optional fields (likes=0, numberOfPeopleBooked=0),
     * the mapper SHALL produce a valid domain model with those default values preserved.
     */
    @Test
    fun `property - default optional fields map to zero values in domain`() {
        repeat(iterations) { iteration ->
            val dto = HennaDesignDto(
                id = random.nextLong(1, Long.MAX_VALUE),
                imageUrl = "https://picsum.photos/id/${random.nextInt(1, 1000)}/300/300",
                price = random.nextInt(100, 5000),
                complexity = complexities.random(),
                category = categories.random()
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

    /**
     * Property: DTO to Domain mapping preserves essential fields
     * 
     * For any valid HennaDesignDto, mapping to domain SHALL preserve essential fields:
     * - id remains unchanged
     * - imageUrl remains unchanged
     * - price remains unchanged
     * - complexity is converted to enum correctly
     * - category is converted to enum correctly
     * - likes remains unchanged
     * - numberOfPeopleBooked maps to bookingCount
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
                dto.imageUrl, domain.imageUrl,
                "Iteration $iteration: imageUrl should be preserved"
            )
            assertEquals(
                dto.price, domain.price,
                "Iteration $iteration: price should be preserved"
            )
            assertEquals(
                Complexity.fromString(dto.complexity), domain.complexity,
                "Iteration $iteration: complexity should be converted correctly"
            )
            assertEquals(
                Category.fromString(dto.category), domain.category,
                "Iteration $iteration: category should be converted correctly"
            )
            assertEquals(
                dto.likes, domain.likes,
                "Iteration $iteration: likes should be preserved"
            )
            assertEquals(
                dto.numberOfPeopleBooked, domain.bookingCount,
                "Iteration $iteration: numberOfPeopleBooked should map to bookingCount"
            )
        }
    }

    /**
     * Property: Unknown complexity defaults to SIMPLE
     * 
     * For any HennaDesignDto with unknown complexity string, the domain model SHALL have SIMPLE complexity.
     */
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

    /**
     * Property: Unknown category defaults to PARTY
     * 
     * For any HennaDesignDto with unknown category string, the domain model SHALL have PARTY category.
     */
    @Test
    fun `property - unknown category defaults to PARTY`() {
        val unknownCategories = listOf("Unknown", "invalid", "WEDDING", "casual", "", "123")
        
        repeat(iterations) { iteration ->
            val unknownCategory = unknownCategories.random()
            val dto = generateRandomDto().copy(category = unknownCategory)
            val domain = dto.toDomain()

            assertEquals(
                Category.PARTY, domain.category,
                "Iteration $iteration: unknown category '$unknownCategory' should default to PARTY"
            )
        }
    }

    /**
     * Property: List mapping preserves count
     * 
     * For any list of HennaDesignDto, mapping to domain SHALL produce a list of the same size.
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
