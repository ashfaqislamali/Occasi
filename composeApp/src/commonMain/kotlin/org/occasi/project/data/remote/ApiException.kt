package org.occasi.project.data.remote

/**
 * Custom exception thrown when the backend returns a 4xx/5xx error response.
 * Carries the parsed error code and message from [org.occasi.project.data.remote.dto.ErrorResponseDto]
 * so that the error mapper can produce user-friendly messages.
 */
class ApiException(
    val errorCode: String,
    val errorMessage: String,
    val httpStatus: Int
) : Exception(errorMessage)
