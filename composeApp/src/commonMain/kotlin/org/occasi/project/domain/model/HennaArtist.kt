package org.occasi.project.domain.model

data class HennaArtist(
    val id: Long,
    val name: String,
    val email: String = "",
    val mobileNumber: String = "",
    val cityName: String = "",
    val location: String,
    val rating: Float,
    val reviewCount: Int,
    val startingPrice: Int,
    val bridalPrice: Int = 0,
    val coverImage: String,
    val isPopular: Boolean,
    val portfolioImageUrls: List<String> = emptyList(),
    val pricingTiers: Map<String, Int> = emptyMap()
)
