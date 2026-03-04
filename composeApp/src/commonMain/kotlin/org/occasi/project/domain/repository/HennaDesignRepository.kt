package org.occasi.project.domain.repository

import org.occasi.project.domain.model.HennaDesign

interface HennaDesignRepository {
    suspend fun getHennaDesigns(): Result<List<HennaDesign>>
    suspend fun getHennaDesignById(id: Long): Result<HennaDesign>
}
