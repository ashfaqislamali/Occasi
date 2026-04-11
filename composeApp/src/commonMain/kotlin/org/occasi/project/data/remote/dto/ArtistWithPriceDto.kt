package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ArtistWithPriceDto(
    val artistId: Long,
    val artistName: String,
    val coverImage: String? = null,
    val rating: Short,
    val priceForComplexity: Int
)
