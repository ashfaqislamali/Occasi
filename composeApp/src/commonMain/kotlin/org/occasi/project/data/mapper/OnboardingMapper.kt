package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.ArtistRegistrationRequestDto
import org.occasi.project.presentation.onboarding.OnboardingState

fun OnboardingState.toRegistrationDto(): ArtistRegistrationRequestDto = ArtistRegistrationRequestDto(
    name = fullName,
    mobileNumber = phoneNumber,
    email = email,
    portfolioImageUrls = portfolioImages
)
