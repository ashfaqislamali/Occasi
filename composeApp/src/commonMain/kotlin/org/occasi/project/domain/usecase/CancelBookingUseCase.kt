package org.occasi.project.domain.usecase

import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository

class CancelBookingUseCase(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(bookingId: Long, request: CancelBookingRequestDto): Result<BookingDetail> {
        return bookingRepository.cancelBooking(bookingId, request)
    }
}
