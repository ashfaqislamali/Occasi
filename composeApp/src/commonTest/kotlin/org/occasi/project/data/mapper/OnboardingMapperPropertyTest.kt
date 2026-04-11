package org.occasi.project.data.mapper

import org.occasi.project.presentation.onboarding.OnboardingState
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for OnboardingState to ArtistRegistrationRequestDto Mapping
 *
 * **Feature: artist-onboarding-dashboard, Property 9: OnboardingState to DTO mapping preserves all fields**
 * **Validates: Requirements 8.2**
 *
 * For any valid OnboardingState with non-blank fullName, phoneNumber, email, and a non-empty
 * list of portfolio image URIs, mapping to ArtistRegistrationRequestDto shall produce a DTO
 * where name equals fullName, mobileNumber equals phoneNumber, email equals email, and
 * portfolioImageUrls equals the portfolio image list.
 */
class OnboardingMapperPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private fun generateNonBlankString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    private fun generateValidOnboardingState(): OnboardingState {
        val fullName = generateNonBlankString(3, 30)
        val phoneNumber = "+91-${random.nextLong(1000000000, 9999999999)}"
        val email = "${generateNonBlankString(3, 10)}@${generateNonBlankString(3, 8)}.com"
        val imageCount = random.nextInt(1, 6)
        val portfolioImages = List(imageCount) {
            "content://gallery/${generateNonBlankString(5, 20)}.jpg"
        }

        return OnboardingState(
            fullName = fullName,
            phoneNumber = phoneNumber,
            email = email,
            portfolioImages = portfolioImages
        )
    }

    /**
     * Property 9: OnboardingState to DTO mapping preserves all fields
     *
     * For any valid OnboardingState with non-blank fullName, phoneNumber, email, and a
     * non-empty list of portfolio image URIs, mapping to ArtistRegistrationRequestDto shall
     * produce a DTO where name equals fullName, mobileNumber equals phoneNumber, email
     * equals email, and portfolioImageUrls equals the portfolio image list.
     */
    @Test
    fun `property - OnboardingState to DTO mapping preserves all fields`() {
        repeat(iterations) { iteration ->
            val state = generateValidOnboardingState()
            val dto = state.toRegistrationDto()

            assertEquals(
                state.fullName, dto.name,
                "Iteration $iteration: name should equal fullName"
            )
            assertEquals(
                state.phoneNumber, dto.mobileNumber,
                "Iteration $iteration: mobileNumber should equal phoneNumber"
            )
            assertEquals(
                state.email, dto.email,
                "Iteration $iteration: email should equal email"
            )
            assertEquals(
                state.portfolioImages, dto.portfolioImageUrls,
                "Iteration $iteration: portfolioImageUrls should equal the portfolio image list"
            )
        }
    }
}
