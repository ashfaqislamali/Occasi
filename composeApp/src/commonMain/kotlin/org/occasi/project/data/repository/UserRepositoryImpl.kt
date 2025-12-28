package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.dto.UserDto
import org.occasi.project.domain.model.User
import org.occasi.project.domain.repository.UserRepository

class UserRepositoryImpl(
    private val apiClient: ApiClient
) : UserRepository {
    
    override suspend fun getUser(id: Long): Result<User> {
        return try {
            // Assuming ApiClient has a generic get method or specific method
            // For this example, we'll assume a specific method needs to be added to ApiClient
            // or we use the generic one if available.
            // Let's assume we add getUserById to ApiClient or use generic get
            val userDto: UserDto = apiClient.get("users/$id")
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createUser(name: String, email: String): Result<User> {
        return try {
            // Similarly for POST requests
            // val userDto = apiClient.post("users", CreateUserRequest(name, email))
            // Result.success(userDto.toDomain())
            Result.failure(Exception("Not implemented yet")) 
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
