package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ImageUploadRequestDto(
    val base64Data: String,
    val fileName: String? = null
)

@Serializable
data class ImageUploadResponseDto(
    val imageUrl: String
)
