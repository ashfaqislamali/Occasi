package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class HennaArtistDto(
    val id: Long,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val cityName: String,
    val location: String,
    val rating: Short,
    val reviews: Int,
    val coverImage: String? = null,
    val startingPrice: Int,
    val designs: List<ArtistDesignDto> = emptyList(),
    val portfolioImages: List<PortfolioImageDto> = emptyList(),
    val pricingTiers: List<ArtistPricingDto> = emptyList()
)

@Serializable
data class PortfolioImageDto(
    val id: Long,
    val imageUrl: String
)

/**
 * Simplified design DTO for nested designs within artist responses.
 */
@Serializable
data class ArtistDesignDto(
    val id: Long,
    val name: String? = null,
    val price: Int,
    val imageUrl: String? = null
)
