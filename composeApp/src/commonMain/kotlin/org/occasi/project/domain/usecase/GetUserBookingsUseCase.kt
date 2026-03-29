package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository

class GetUserBookingsUseCase(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(userId: Long): Result<List<BookingDetail>> {
        return bookingRepository.getUserBookings(userId)
    }
}
