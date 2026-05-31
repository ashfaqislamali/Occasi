package org.occasi.project.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.occasi.project.data.cache.CacheKeys
import org.occasi.project.data.cache.CacheTtl
import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
import org.occasi.project.data.remote.dto.BookingResponseDto
import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.data.remote.dto.VerifyPaymentRequestDto
import org.occasi.project.data.remote.safeApiCall
import org.occasi.project.data.remote.safeApiFlow
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.BookingRepository
import org.occasi.project.platform.ConnectivityMonitor

class BookingRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager,
    private val json: Json
) : BookingRepository {

    override suspend fun createBooking(request: CreateBookingRequestDto): Result<BookingDetail> =
        safeApiCall(connectivityMonitor) {
            val dto: BookingResponseDto = apiClient.post(ApiEndpoints.Bookings.BASE, request)
            // Invalidate user bookings cache on successful creation
            cacheManager.removeByPrefix(CacheKeys.USER_PREFIX)
            dto.toDomain()
        }

    override suspend fun verifyPayment(
        bookingId: Long,
        request: VerifyPaymentRequestDto
    ): Result<BookingDetail> = safeApiCall(connectivityMonitor) {
        val dto: BookingResponseDto = apiClient.post(ApiEndpoints.Bookings.verifyPayment(bookingId), request)
        dto.toDomain()
    }

    override suspend fun cancelBooking(
        bookingId: Long,
        request: CancelBookingRequestDto
    ): Result<BookingDetail> = safeApiCall(connectivityMonitor) {
        val dto: BookingResponseDto = apiClient.post(ApiEndpoints.Bookings.cancel(bookingId), request)
        // Invalidate user bookings cache on successful cancellation
        cacheManager.removeByPrefix(CacheKeys.USER_PREFIX)
        dto.toDomain()
    }

    override suspend fun getBooking(bookingId: Long): Result<BookingDetail> =
        safeApiCall(connectivityMonitor) {
            val dto: BookingResponseDto = apiClient.get(ApiEndpoints.Bookings.byId(bookingId))
            dto.toDomain()
        }

    override fun getUserBookings(userId: Long): Flow<Result<List<BookingDetail>>> =
        safeApiFlow<List<BookingResponseDto>>(
            cacheKey = CacheKeys.userBookings(userId),
            ttlMillis = CacheTtl.USER_DATA_TTL_MS,
            connectivityMonitor = connectivityMonitor,
            cacheManager = cacheManager,
            json = json,
            deserialize = { jsonStr -> json.decodeFromString<List<BookingResponseDto>>(jsonStr) },
            serialize = { dtos -> json.encodeToString(dtos) },
            networkCall = { etag -> apiClient.getWithEtag(ApiEndpoints.Bookings.byUser(userId), etag) }
        ).map { result -> result.map { it.toDomain() } }

    override suspend fun getArtistBookings(artistId: Long): Result<List<BookingDetail>> =
        safeApiCall(connectivityMonitor) {
            val dtos: List<BookingResponseDto> = apiClient.get(ApiEndpoints.Bookings.byArtist(artistId))
            dtos.toDomain()
        }
}
