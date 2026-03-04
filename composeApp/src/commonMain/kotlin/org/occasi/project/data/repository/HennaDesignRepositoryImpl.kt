package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaDesignRepository

class HennaDesignRepositoryImpl(
    private val apiClient: ApiClient
) : HennaDesignRepository {

    // In-memory cache populated by getHennaDesigns()
    private var cachedDesigns: List<HennaDesign>? = null

    override suspend fun getHennaDesigns(): Result<List<HennaDesign>> {
        cachedDesigns?.let { return Result.success(it) }

        return try {
            val dtos: List<HennaDesignDto> = apiClient.get("designs")
            val designs = dtos.toDomain()
            cachedDesigns = designs
            Result.success(designs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getHennaDesignById(id: Long): Result<HennaDesign> {
        // Check cache first
        cachedDesigns?.find { it.id == id }?.let { return Result.success(it) }

        // Cache miss — fetch from API
        return try {
            val dto: HennaDesignDto = apiClient.get("designs/$id")
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
