package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Long = 0,
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = ""
)

@Serializable
data class RegisterUserRequest(
    val name: String,
    val email: String,
    val mobileNumber: String
)

@Serializable
data class UpdateProfileRequestDto(
    val name: String? = null,
    val email: String? = null,
    val mobileNumber: String? = null
)
