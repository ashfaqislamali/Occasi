package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository

class GetBookingUseCase(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(bookingId: Long): Result<BookingDetail> {
        return bookingRepository.getBooking(bookingId)
    }
}
