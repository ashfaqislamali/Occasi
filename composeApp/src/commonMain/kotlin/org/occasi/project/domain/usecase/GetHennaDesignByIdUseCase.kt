package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaDesignRepository

class GetHennaDesignByIdUseCase(
    private val repository: HennaDesignRepository
) {
    suspend operator fun invoke(id: Long): Result<HennaDesign> {
        return repository.getHennaDesignById(id)
    }
}
