package org.occasi.project.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository

class GetUserBookingsUseCase(
    private val bookingRepository: BookingRepository
) {
    operator fun invoke(userId: Long): Flow<Result<List<BookingDetail>>> {
        return bookingRepository.getUserBookings(userId)
    }
}
