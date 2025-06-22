package org.occasi.project.data

import kotlinx.serialization.Serializable

@Serializable
data class MehndiDesigner(
    val name: String,
    val rating: Double,
    val reviewCount: Int,
    val price: Int,
    val isPopular: Boolean,
    val imageRes: String // match with your drawable name
)
