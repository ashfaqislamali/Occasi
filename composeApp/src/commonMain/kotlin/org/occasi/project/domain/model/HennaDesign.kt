package org.occasi.project.domain.model

/**
 * Domain model representing a henna design.
 * Contains all the information needed to display and filter a design by tags.
 */
data class HennaDesign(
    val id: Long,
    val imageUrl: String,
    val name: String,
    val price: Int,
    val complexity: Complexity,
    val tags: List<String>,
    val likes: Int,
    val bookingCount: Int
)
