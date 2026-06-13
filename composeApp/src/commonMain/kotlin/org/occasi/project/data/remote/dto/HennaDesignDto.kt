package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for Henna Design API responses.
 * Maps all backend fields from the /designs endpoint.
 */
@Serializable
data class HennaDesignDto(
    val id: Long,
    val imageUrl: String,
    val name: String = "",
    val designType: String = "HAND",
    val complexity: String,  // "Simple", "Mid", "Complex"
    val tags: String = "",   // Comma-separated tags e.g. "BRIDAL,ARABIC,WEDDING"
    val likes: Int = 0,
    val numberOfPeopleBooked: Int = 0,
    val startingPrice: Int = 0
)
