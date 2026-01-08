package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.Category
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaDesign

/**
 * Extension function to convert HennaDesignDto to HennaDesign domain model.
 * Handles null optional fields with default values (0 for likes/bookingCount).
 */
fun HennaDesignDto.toDomain(): HennaDesign = HennaDesign(
    id = id,
    imageUrl = imageUrl,
    price = price,
    complexity = Complexity.fromString(complexity),
    category = Category.fromString(category),
    likes = likes,
    bookingCount = numberOfPeopleBooked
)

/**
 * Extension function to convert a list of HennaDesignDto to a list of HennaDesign domain models.
 */
fun List<HennaDesignDto>.toDomain(): List<HennaDesign> = map { it.toDomain() }
