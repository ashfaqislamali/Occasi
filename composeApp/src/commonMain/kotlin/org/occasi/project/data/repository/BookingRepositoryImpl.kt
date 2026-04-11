package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.dto.BookingResponseDto
import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.data.remote.dto.VerifyPaymentRequestDto
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository

class BookingRepositoryImpl(
    private val apiClient: ApiClient
) : BookingRepository {

    override suspend fun createBooking(request: CreateBookingRequestDto): Result<BookingDetail> {
        return try {
            val dto: BookingResponseDto = apiClient.post("bookings", request)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyPayment(
        bookingId: Long,
        request: VerifyPaymentRequestDto
    ): Result<BookingDetail> {
        return try {
            val dto: BookingResponseDto = apiClient.post("bookings/$bookingId/verify-payment", request)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelBooking(
        bookingId: Long,
        request: CancelBookingRequestDto
    ): Result<BookingDetail> {
        return try {
            val dto: BookingResponseDto = apiClient.post("bookings/$bookingId/cancel", request)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getBooking(bookingId: Long): Result<BookingDetail> {
        return try {
            val dto: BookingResponseDto = apiClient.get("bookings/$bookingId")
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserBookings(userId: Long): Result<List<BookingDetail>> {
        return try {
            val dtos: List<BookingResponseDto> = apiClient.get("bookings/user/$userId")
            Result.success(dtos.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getArtistBookings(artistId: Long): Result<List<BookingDetail>> {
        return try {
            val dtos: List<BookingResponseDto> = apiClient.get("bookings/artist/$artistId")
            Result.success(dtos.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
