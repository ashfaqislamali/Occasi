package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
import org.occasi.project.data.remote.dto.RegisterUserRequest
import org.occasi.project.data.remote.dto.UpdateProfileRequestDto
import org.occasi.project.data.remote.dto.UserDto
import org.occasi.project.data.remote.safeApiCall
import org.occasi.project.domain.model.User
import org.occasi.project.domain.repository.UserRepository
import org.occasi.project.platform.ConnectivityMonitor

class UserRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor
) : UserRepository {

    override suspend fun getUser(id: Long): Result<User> = safeApiCall(connectivityMonitor) {
        val userDto: UserDto = apiClient.get(ApiEndpoints.Users.byId(id))
        userDto.toDomain()
    }

    override suspend fun createUser(name: String, email: String): Result<User> = safeApiCall(connectivityMonitor) {
        val request = RegisterUserRequest(mobileNumber = "", name = name, email = email)
        val userDto: UserDto = apiClient.post(ApiEndpoints.Users.BASE, request)
        userDto.toDomain()
    }

    override suspend fun registerUser(phone: String): Result<User> = safeApiCall(connectivityMonitor) {
        val request = RegisterUserRequest(
            mobileNumber = phone,
            name = "",
            email = ""
        )
        val userDto: UserDto = apiClient.post(ApiEndpoints.Users.BASE, request)
        userDto.toDomain()
    }

    override suspend fun updateProfile(userId: Long, name: String?, email: String?, phone: String?): Result<User> =
        safeApiCall(connectivityMonitor) {
            val request = UpdateProfileRequestDto(name = name, email = email, mobileNumber = phone)
            val userDto: UserDto = apiClient.patch(ApiEndpoints.Users.profile(userId), request)
            userDto.toDomain()
        }
}
