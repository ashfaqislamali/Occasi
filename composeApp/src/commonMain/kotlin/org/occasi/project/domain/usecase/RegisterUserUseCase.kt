package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.User
import org.occasi.project.domain.repository.UserRepository

class RegisterUserUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(phone: String): Result<User> {
        if (phone.isBlank()) {
            return Result.failure(IllegalArgumentException("Phone number cannot be empty"))
        }
        return repository.registerUser(phone)
    }
}
