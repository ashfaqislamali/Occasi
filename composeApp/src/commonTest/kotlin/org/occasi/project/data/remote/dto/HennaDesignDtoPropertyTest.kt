package org.occasi.project.data.remote.dto

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for HennaDesign DTO Serialization Round-Trip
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

    private fun generateRandomString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    @Test
    fun `property - DTO serialization round-trip preserves all fields`() {
        repeat(iterations) { iteration ->
            val originalDto = generateRandomDto()
            val jsonString = json.encodeToString(originalDto)
            val deserializedDto = json.decodeFromString<HennaDesignDto>(jsonString)

            assertEquals(originalDto.id, deserializedDto.id, "Iteration $iteration: id should be preserved")
            assertEquals(originalDto.imageUrl, deserializedDto.imageUrl, "Iteration $iteration: imageUrl should be preserved")
            assertEquals(originalDto.name, deserializedDto.name, "Iteration $iteration: name should be preserved")
            assertEquals(originalDto.designType, deserializedDto.designType, "Iteration $iteration: designType should be preserved")
            assertEquals(originalDto.complexity, deserializedDto.complexity, "Iteration $iteration: complexity should be preserved")
            assertEquals(originalDto.tags, deserializedDto.tags, "Iteration $iteration: tags should be preserved")
            assertEquals(originalDto.likes, deserializedDto.likes, "Iteration $iteration: likes should be preserved")
            assertEquals(originalDto.numberOfPeopleBooked, deserializedDto.numberOfPeopleBooked, "Iteration $iteration: numberOfPeopleBooked should be preserved")
            assertEquals(originalDto, deserializedDto, "Iteration $iteration: Complete DTO should be equal after round-trip")
        }
    }

    @Test
    fun `property - deserialization uses default values for missing optional fields`() {
        repeat(iterations) { iteration ->
            val id = random.nextLong(1, Long.MAX_VALUE)
            val imageUrl = "https://picsum.photos/id/${random.nextInt(1, 1000)}/300/300"
            val complexity = complexities.random()

            val jsonWithoutOptionals = """
                {
                    "id": $id,
                    "imageUrl": "$imageUrl",
                    "complexity": "$complexity"
                }
            """.trimIndent()

            val dto = json.decodeFromString<HennaDesignDto>(jsonWithoutOptionals)

            assertEquals("", dto.name, "Iteration $iteration: name should default to empty string")
            assertEquals("HAND", dto.designType, "Iteration $iteration: designType should default to HAND")
            assertEquals("", dto.tags, "Iteration $iteration: tags should default to empty string")
            assertEquals(0, dto.likes, "Iteration $iteration: likes should default to 0")
            assertEquals(0, dto.numberOfPeopleBooked, "Iteration $iteration: numberOfPeopleBooked should default to 0")
        }
    }
}
