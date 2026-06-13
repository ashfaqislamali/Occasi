package org.occasi.project.data.mapper

import org.occasi.project.common.parseTags
import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaDesign

import org.occasi.project.domain.model.DesignType

/**
 * Extension function to convert HennaDesignDto to HennaDesign domain model.
 * Uses parseTags() for tag conversion and Complexity.fromString() for complexity mapping.
 */
fun HennaDesignDto.toDomain(): HennaDesign = HennaDesign(
    id = id,
    imageUrl = imageUrl,
    name = name,
    designType = when (designType.uppercase()) {
        "FEET" -> DesignType.FEET
        else -> DesignType.HAND
    },
    complexity = Complexity.fromString(complexity),
    tags = tags.parseTags(),
    likes = likes,
    bookingCount = numberOfPeopleBooked,
    startingPrice = startingPrice
)

/**
 * Extension function to convert a list of HennaDesignDto to a list of HennaDesign domain models.
 */
fun List<HennaDesignDto>.toDomain(): List<HennaDesign> = map { it.toDomain() }
