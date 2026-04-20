package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateOrderStatusRequestDto(
    val status: String
)
