package org.occasi.project.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.occasi.project.data.cache.CacheKeys
import org.occasi.project.data.cache.CacheTtl
import org.occasi.project.data.cache.LocalCacheManager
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
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager,
    private val json: Json
) : BookingRepository {

    override suspend fun createBooking(request: CreateBookingRequestDto): Result<BookingDetail> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dto: BookingResponseDto = apiClient.post("bookings", request)
            // Invalidate user bookings cache on successful creation
            cacheManager.removeByPrefix(CacheKeys.USER_PREFIX)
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
            // Invalidate user bookings cache on successful cancellation
            cacheManager.removeByPrefix(CacheKeys.USER_PREFIX)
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

    override fun getUserBookings(userId: Long): Flow<Result<List<BookingDetail>>> = flow {
        val cacheKey = CacheKeys.userBookings(userId)

        // 1. Check cache
        val cacheEntry = cacheManager.get(cacheKey)
        if (cacheEntry != null) {
            // Cache hit — emit cached data immediately
            val cached = json.decodeFromString<List<BookingResponseDto>>(cacheEntry.json_data)
            emit(Result.success(cached.toDomain()))

            // 2. If offline, stop here (serve stale data regardless of TTL)
            if (!connectivityMonitor.isOnline.value) return@flow

            // 3. Background revalidation
            try {
                val freshDtos: List<BookingResponseDto>? = apiClient.getWithEtag(
                    endpoint = "bookings/user/$userId",
                    etag = cacheEntry.etag
                )
                if (freshDtos != null) {
                    val freshJson = json.encodeToString(freshDtos)
                    cacheManager.put(cacheKey, freshJson, CacheTtl.USER_DATA_TTL_MS)
                    emit(Result.success(freshDtos.toDomain()))
                } else {
                    // 304 Not Modified — reset TTL
                    cacheManager.resetTtl(cacheKey)
                }
            } catch (_: Exception) {
                // Silently swallow — cached data already served
            }
        } else {
            // Cache miss
            if (!connectivityMonitor.isOnline.value) {
                emit(Result.failure(Exception("No internet connection. Please check your network settings.")))
                return@flow
            }
            try {
                val dtos: List<BookingResponseDto> = apiClient.get("bookings/user/$userId")
                val jsonStr = json.encodeToString(dtos)
                cacheManager.put(cacheKey, jsonStr, CacheTtl.USER_DATA_TTL_MS)
                emit(Result.success(dtos.toDomain()))
            } catch (e: ApiException) {
                CrashlyticsReporter.logException(e)
                emit(Result.failure(Exception(ErrorMapper.mapCode(e.errorCode))))
            } catch (e: Exception) {
                CrashlyticsReporter.logException(e)
                emit(Result.failure(Exception(ErrorMapper.mapException(e))))
            }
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
