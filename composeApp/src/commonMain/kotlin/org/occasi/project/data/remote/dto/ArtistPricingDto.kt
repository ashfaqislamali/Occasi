package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ArtistPricingDto(
    val complexity: String,
    val price: Int
)
