package org.occasi.project.data

import kotlinx.serialization.Serializable

@Serializable
data class InvitationCard(
    val imageRes: String,
    val priceRange: String,
    val price: Int
)


