package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

sealed interface UploadProgress {
    data class InProgress(val percentage: Int) : UploadProgress
    data class Completed(val imageUrl: String) : UploadProgress
    data class Failed(val error: String) : UploadProgress
}

@Serializable
data class ImageUploadResponseDto(
    val imageUrl: String
)
