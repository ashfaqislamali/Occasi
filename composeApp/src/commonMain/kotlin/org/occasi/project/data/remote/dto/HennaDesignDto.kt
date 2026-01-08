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
    val price: Int,
    val complexity: String,  // "Simple", "Mid", "Complex"
    val category: String,    // "Bridal", "Party", "Festival", "Traditional", "Arabic", "Indo-Arabic"
    val likes: Int = 0,
    val numberOfPeopleBooked: Int = 0
)
