package org.occasi.project.data.remote.dto

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for HennaDesign DTO Serialization Round-Trip
 * 
 * **Feature: henna-designs-api-integration, Property 1: DTO to Domain Mapping Round-Trip**
 * **Validates: Requirements 1.2, 9.2, 9.3**
 * 
 * For any valid HennaDesignDto, serializing to JSON and deserializing back SHALL produce
 * an equivalent object with all fields preserved correctly.
 */
class HennaDesignDtoPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val json = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
    }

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
     * Property 1: DTO Serialization Round-Trip
     * 
     * For any valid HennaDesignDto, serializing to JSON and deserializing back
     * SHALL produce an equivalent object with all fields preserved.
     */
    @Test
    fun `property - DTO serialization round-trip preserves all fields`() {
        repeat(iterations) { iteration ->
            val originalDto = generateRandomDto()
            
            // Serialize to JSON
            val jsonString = json.encodeToString(originalDto)
            
            // Deserialize back to DTO
            val deserializedDto = json.decodeFromString<HennaDesignDto>(jsonString)
            
            // Verify all fields are preserved
            assertEquals(
                originalDto.id, deserializedDto.id,
                "Iteration $iteration: id should be preserved after round-trip"
            )
            assertEquals(
                originalDto.imageUrl, deserializedDto.imageUrl,
                "Iteration $iteration: imageUrl should be preserved after round-trip"
            )
            assertEquals(
                originalDto.price, deserializedDto.price,
                "Iteration $iteration: price should be preserved after round-trip"
            )
            assertEquals(
                originalDto.complexity, deserializedDto.complexity,
                "Iteration $iteration: complexity should be preserved after round-trip"
            )
            assertEquals(
                originalDto.category, deserializedDto.category,
                "Iteration $iteration: category should be preserved after round-trip"
            )
            assertEquals(
                originalDto.likes, deserializedDto.likes,
                "Iteration $iteration: likes should be preserved after round-trip"
            )
            assertEquals(
                originalDto.numberOfPeopleBooked, deserializedDto.numberOfPeopleBooked,
                "Iteration $iteration: numberOfPeopleBooked should be preserved after round-trip"
            )
            
            // Verify complete equality
            assertEquals(
                originalDto, deserializedDto,
                "Iteration $iteration: Complete DTO should be equal after round-trip"
            )
        }
    }

    /**
     * Property: Default values for optional fields
     * 
     * When deserializing JSON without optional fields (likes, numberOfPeopleBooked),
     * the DTO SHALL use default values (0).
     */
    @Test
    fun `property - deserialization uses default values for missing optional fields`() {
        repeat(iterations) { iteration ->
            val id = random.nextLong(1, Long.MAX_VALUE)
            val imageUrl = "https://picsum.photos/id/${random.nextInt(1, 1000)}/300/300"
            val price = random.nextInt(100, 5000)
            val complexity = complexities.random()
            val category = categories.random()
            
            // JSON without optional fields
            val jsonWithoutOptionals = """
                {
                    "id": $id,
                    "imageUrl": "$imageUrl",
                    "price": $price,
                    "complexity": "$complexity",
                    "category": "$category"
                }
            """.trimIndent()
            
            val dto = json.decodeFromString<HennaDesignDto>(jsonWithoutOptionals)
            
            assertEquals(
                0, dto.likes,
                "Iteration $iteration: likes should default to 0 when not provided"
            )
            assertEquals(
                0, dto.numberOfPeopleBooked,
                "Iteration $iteration: numberOfPeopleBooked should default to 0 when not provided"
            )
        }
    }
}
