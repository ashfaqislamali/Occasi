package org.occasi.project.data.repository

import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaDesignRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class HennaDesignRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor
) : HennaDesignRepository {

    // In-memory cache populated by getHennaDesigns()
    private var cachedDesigns: List<HennaDesign>? = null

    override suspend fun getHennaDesigns(): Result<List<HennaDesign>> {
        cachedDesigns?.let { return Result.success(it) }

        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dtos: List<HennaDesignDto> = apiClient.get("designs")
            val designs = dtos.toDomain()
            cachedDesigns = designs
            Result.success(designs)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun getHennaDesignById(id: Long): Result<HennaDesign> {
        // Check cache first
        cachedDesigns?.find { it.id == id }?.let { return Result.success(it) }

        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        // Cache miss — fetch from API
        return try {
            val dto: HennaDesignDto = apiClient.get("designs/$id")
            Result.success(dto.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }
}
