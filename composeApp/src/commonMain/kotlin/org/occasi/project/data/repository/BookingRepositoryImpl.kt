package org.occasi.project.data.repository

import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.dto.BookingResponseDto
import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.data.remote.dto.VerifyPaymentRequestDto
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class BookingRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor
) : BookingRepository {

    override suspend fun createBooking(request: CreateBookingRequestDto): Result<BookingDetail> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dto: BookingResponseDto = apiClient.post("bookings", request)
            Result.success(dto.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun verifyPayment(
        bookingId: Long,
        request: VerifyPaymentRequestDto
    ): Result<BookingDetail> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dto: BookingResponseDto = apiClient.post("bookings/$bookingId/verify-payment", request)
            Result.success(dto.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun cancelBooking(
        bookingId: Long,
        request: CancelBookingRequestDto
    ): Result<BookingDetail> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dto: BookingResponseDto = apiClient.post("bookings/$bookingId/cancel", request)
            Result.success(dto.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun getBooking(bookingId: Long): Result<BookingDetail> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dto: BookingResponseDto = apiClient.get("bookings/$bookingId")
            Result.success(dto.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun getUserBookings(userId: Long): Result<List<BookingDetail>> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dtos: List<BookingResponseDto> = apiClient.get("bookings/user/$userId")
            Result.success(dtos.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun getArtistBookings(artistId: Long): Result<List<BookingDetail>> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dtos: List<BookingResponseDto> = apiClient.get("bookings/artist/$artistId")
            Result.success(dtos.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }
}
