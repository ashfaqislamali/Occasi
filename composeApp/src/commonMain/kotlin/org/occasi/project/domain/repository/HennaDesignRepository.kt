package org.occasi.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.occasi.project.domain.model.HennaDesign

interface HennaDesignRepository {
    fun getHennaDesigns(): Flow<Result<List<HennaDesign>>>
    suspend fun getHennaDesignById(id: Long): Result<HennaDesign>
}
