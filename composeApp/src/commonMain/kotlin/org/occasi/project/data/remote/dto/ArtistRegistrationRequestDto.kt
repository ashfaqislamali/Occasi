package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ArtistRegistrationRequestDto(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val portfolioImageUrls: List<String> = emptyList()
)
