package org.occasi.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.data.remote.dto.VerifyPaymentRequestDto
import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.domain.model.BookingDetail

interface BookingRepository {
    suspend fun createBooking(request: CreateBookingRequestDto): Result<BookingDetail>
    suspend fun verifyPayment(bookingId: Long, request: VerifyPaymentRequestDto): Result<BookingDetail>
    suspend fun cancelBooking(bookingId: Long, request: CancelBookingRequestDto): Result<BookingDetail>
    suspend fun getBooking(bookingId: Long): Result<BookingDetail>
    fun getUserBookings(userId: Long): Flow<Result<List<BookingDetail>>>
    suspend fun getArtistBookings(artistId: Long): Result<List<BookingDetail>>
}
