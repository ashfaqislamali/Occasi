package org.occasi.project.domain.model

data class Review(
    val name: String,
    val rating: Float,
    val reviewedAgo: String,
    val comment: String
)

