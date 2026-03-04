package org.occasi.project.domain.model

data class HennaArtist(
    val id: Long,
    val name: String,
    val location: String,
    val rating: Float,
    val reviewCount: Int,
    val startingPrice: Int,
    val coverImage: String,
    val isPopular: Boolean,
    val designIds: List<Long> = emptyList()
)
