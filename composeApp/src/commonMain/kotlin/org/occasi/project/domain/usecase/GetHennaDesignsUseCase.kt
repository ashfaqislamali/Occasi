package org.occasi.project.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaDesignRepository

class GetHennaDesignsUseCase(
    private val repository: HennaDesignRepository
) {
    operator fun invoke(): Flow<Result<List<HennaDesign>>> {
        return repository.getHennaDesigns()
    }
}
