package org.occasi.project.data.remote.dto

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for ArtistRegistrationRequestDto Serialization Round-Trip
 *
 * **Feature: artist-onboarding-dashboard, Property 8: ArtistRegistrationRequestDto serialization round-trip**
 * **Validates: Requirements 8.1, 8.3**
 *
 * For any valid ArtistRegistrationRequestDto with non-blank name, email, mobileNumber,
 * and any list of portfolio image URL strings, serializing to JSON and then deserializing
 * shall produce an equivalent DTO.
 */
class ArtistRegistrationRequestDtoPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val json = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
    }

    private fun generateNonBlankString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    private fun generateRandomDto(): ArtistRegistrationRequestDto {
        val name = generateNonBlankString(3, 30)
        val email = "${generateNonBlankString(3, 10)}@${generateNonBlankString(3, 8)}.com"
        val mobileNumber = "+91-${random.nextLong(1000000000, 9999999999)}"
        val imageCount = random.nextInt(0, 6)
        val portfolioImageUrls = List(imageCount) {
            "https://example.com/uploads/${generateNonBlankString(5, 20)}.jpg"
        }

        return ArtistRegistrationRequestDto(
            name = name,
            email = email,
            mobileNumber = mobileNumber,
            portfolioImageUrls = portfolioImageUrls
        )
    }

    /**
     * Property 8: ArtistRegistrationRequestDto serialization round-trip
     *
     * For any valid ArtistRegistrationRequestDto with non-blank name, email, mobileNumber,
     * and any list of portfolio image URL strings, serializing to JSON and then deserializing
     * shall produce an equivalent DTO.
     */
    @Test
    fun `property - DTO serialization round-trip preserves all fields`() {
        repeat(iterations) { iteration ->
            val originalDto = generateRandomDto()
            val jsonString = json.encodeToString(originalDto)
            val deserializedDto = json.decodeFromString<ArtistRegistrationRequestDto>(jsonString)

            assertEquals(
                originalDto.name, deserializedDto.name,
                "Iteration $iteration: name should be preserved"
            )
            assertEquals(
                originalDto.email, deserializedDto.email,
                "Iteration $iteration: email should be preserved"
            )
            assertEquals(
                originalDto.mobileNumber, deserializedDto.mobileNumber,
                "Iteration $iteration: mobileNumber should be preserved"
            )
            assertEquals(
                originalDto.portfolioImageUrls, deserializedDto.portfolioImageUrls,
                "Iteration $iteration: portfolioImageUrls should be preserved"
            )
            assertEquals(
                originalDto, deserializedDto,
                "Iteration $iteration: Complete DTO should be equal after round-trip"
            )
        }
    }

    /**
     * Property 8 (edge case): Empty portfolioImageUrls round-trip
     *
     * Serializing a DTO with an empty portfolio list and deserializing shall preserve the empty list.
     */
    @Test
    fun `property - empty portfolioImageUrls round-trip`() {
        repeat(iterations) { iteration ->
            val originalDto = generateRandomDto().copy(portfolioImageUrls = emptyList())
            val jsonString = json.encodeToString(originalDto)
            val deserializedDto = json.decodeFromString<ArtistRegistrationRequestDto>(jsonString)

            assertEquals(
                emptyList(), deserializedDto.portfolioImageUrls,
                "Iteration $iteration: empty portfolioImageUrls should be preserved"
            )
            assertEquals(
                originalDto, deserializedDto,
                "Iteration $iteration: DTO with empty list should be equal after round-trip"
            )
        }
    }
}
