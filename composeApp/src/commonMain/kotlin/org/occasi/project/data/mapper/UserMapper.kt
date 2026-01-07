package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.UserDto
import org.occasi.project.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        phone = mobileNumber
    )
}
