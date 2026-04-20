package org.occasi.project.domain.repository

import org.occasi.project.domain.model.User

interface UserRepository {
    suspend fun getUser(id: Long): Result<User>
    suspend fun createUser(name: String, email: String): Result<User>
    suspend fun registerUser(phone: String): Result<User>
    suspend fun updateProfile(userId: Long, name: String?, email: String?, phone: String?): Result<User>
}
