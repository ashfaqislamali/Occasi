package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.User
import org.occasi.project.domain.repository.UserRepository

class CreateUserUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(name: String, email: String): Result<User> {
        if (name.isBlank()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }
        if (email.isBlank()) {
            return Result.failure(IllegalArgumentException("Email cannot be empty"))
        }
        return repository.createUser(name, email)
    }
}
