package org.occasi.project.domain.usecase

import org.occasi.project.data.remote.dto.VerifyPaymentRequestDto
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository

class VerifyPaymentUseCase(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(bookingId: Long, request: VerifyPaymentRequestDto): Result<BookingDetail> {
        return bookingRepository.verifyPayment(bookingId, request)
    }
}
