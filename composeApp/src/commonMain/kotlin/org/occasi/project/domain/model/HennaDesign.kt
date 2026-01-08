package org.occasi.project.domain.model

/**
 * Domain model representing a henna design.
 * Contains all the information needed to display and categorize a design.
 */
data class HennaDesign(
    val id: Long,
    val imageUrl: String,
    val price: Int,
    val complexity: Complexity,
    val category: Category,
    val likes: Int,
    val bookingCount: Int
)
