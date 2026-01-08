package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaDesignRepository

class HennaDesignRepositoryImpl(
    private val apiClient: ApiClient
) : HennaDesignRepository {

    override suspend fun getHennaDesigns(): Result<List<HennaDesign>> {
        return try {
            val dtos: List<HennaDesignDto> = apiClient.get("designs")
            Result.success(dtos.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
