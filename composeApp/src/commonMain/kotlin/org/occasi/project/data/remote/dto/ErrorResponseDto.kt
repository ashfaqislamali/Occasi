package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for backend error responses.
 * Maps the standardized error JSON format: {"error": "...", "code": "ERROR_CODE"}.
 */
@Serializable
data class ErrorResponseDto(
    val error: String,
    val code: String
)
