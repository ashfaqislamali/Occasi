package org.occasi.project.domain.usecase

import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository

class CreateBookingUseCase(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(request: CreateBookingRequestDto): Result<BookingDetail> {
        return bookingRepository.createBooking(request)
    }
}
