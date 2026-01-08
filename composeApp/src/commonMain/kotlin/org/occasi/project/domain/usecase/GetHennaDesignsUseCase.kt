package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaDesignRepository

class GetHennaDesignsUseCase(
    private val repository: HennaDesignRepository
) {
    suspend operator fun invoke(): Result<List<HennaDesign>> {
        return repository.getHennaDesigns()
    }
}
