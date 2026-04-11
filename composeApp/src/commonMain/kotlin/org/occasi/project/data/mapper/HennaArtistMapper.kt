package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.HennaArtistDto
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaArtist

fun HennaArtistDto.toDomain(): HennaArtist = HennaArtist(
    id = id,
    name = name,
    email = email,
    mobileNumber = mobileNumber,
    cityName = cityName,
    location = location,
    rating = rating.toFloat(),
    reviewCount = reviews,
    startingPrice = startingPrice,
    coverImage = coverImage ?: "",
    isPopular = rating >= 4 && reviews >= 100,
    designIds = designs.map { it.id },
    portfolioImageUrls = portfolioImages.map { it.imageUrl },
    pricingTiers = pricingTiers.associate { Complexity.fromString(it.complexity) to it.price }
)

fun List<HennaArtistDto>.toDomain(): List<HennaArtist> = map { it.toDomain() }
