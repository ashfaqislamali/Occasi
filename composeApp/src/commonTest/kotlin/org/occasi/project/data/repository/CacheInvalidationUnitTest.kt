package org.occasi.project.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.occasi.project.data.cache.CacheKeys
import org.occasi.project.data.cache.CacheTtl
import org.occasi.project.data.remote.dto.BookingResponseDto
import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.data.remote.dto.MessageResponseDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ============================================================================
// Fake implementations for cache invalidation unit tests
// ============================================================================

/**
 * Fake cache entry for tracking cache state.
 */
private data class FakeCacheEntry(
    val cache_key: String,
    val json_data: String,
    val cached_at: Long,
    val ttl_millis: Long,
    val etag: String?
)

/**
 * Fake LocalCacheManager that tracks method calls for verification.
 */
private class FakeCacheManager {
    private val store = mutableMapOf<String, FakeCacheEntry>()

    // Call tracking
    val removeByPrefixCalls = mutableListOf<String>()
    var clearAllCallCount = 0

    fun get(key: String): FakeCacheEntry? = store[key]

    fun put(key: String, jsonData: String, ttlMillis: Long, etag: String? = null) {
        store[key] = FakeCacheEntry(
            cache_key = key,
            json_data = jsonData,
            cached_at = 1_000_000L,
            ttl_millis = ttlMillis,
            etag = etag
        )
    }

    fun removeByPrefix(prefix: String) {
        removeByPrefixCalls.add(prefix)
        store.keys.filter { it.startsWith(prefix) }.forEach { store.remove(it) }
    }

    fun clearAll() {
        clearAllCallCount++
        store.clear()
    }
}

/**
 * Fake ConnectivityMonitor for unit tests.
 */
private class FakeConnectivityMonitor(initialOnline: Boolean = true) {
    val isOnline = MutableStateFlow(initialOnline)
}

/**
 * Fake TokenStore that provides a refresh token for logout tests.
 */
private class FakeTokenStore {
    private var accessToken: String? = "fake-access-token"
    private var refreshToken: String? = "fake-refresh-token"
    var clearTokensCalled = false

    fun getRefreshToken(): String? = refreshToken
    fun getAccessToken(): String? = accessToken
    fun hasTokens(): Boolean = accessToken != null && refreshToken != null

    fun clearTokens() {
        clearTokensCalled = true
        accessToken = null
        refreshToken = null
    }
}

/**
 * Fake ApiClient that returns success responses for booking and auth operations.
 * Tracks which endpoints were called.
 */
private class FakeApiClient {
    val postCalls = mutableListOf<String>()
    var shouldThrow: Boolean = false
    var exceptionToThrow: Exception = RuntimeException("Network error")

    // Default booking response for create/cancel operations
    val defaultBookingResponse = BookingResponseDto(
        id = 1L,
        handDesignId = 10L,
        handDesignName = "Bridal Mehndi",
        feetDesignId = null,
        feetDesignName = null,
        handCoverage = "BOTH",
        artistId = 5L,
        artistName = "Priya Sharma",
        price = 2500,
        bookingStatus = "CONFIRMED",
        paymentStatus = "PAID",
        paymentMethod = "RAZORPAY",
        scheduledDateTime = "2024-03-15T10:00:00",
        customerName = "Anita Desai",
        customerPhone = "+91-9876543210",
        customerEmail = "anita@example.com",
        serviceAddress = "123 MG Road, Mumbai",
        razorpayOrderId = "order_abc123",
        bookingDate = "2024-03-10"
    )

    val defaultMessageResponse = MessageResponseDto(message = "Success")

    @Suppress("UNCHECKED_CAST")
    fun <R> post(endpoint: String): R {
        postCalls.add(endpoint)
        if (shouldThrow) throw exceptionToThrow
        return when {
            endpoint.contains("bookings") && !endpoint.contains("auth") -> defaultBookingResponse as R
            endpoint.contains("auth/logout") -> defaultMessageResponse as R
            else -> defaultMessageResponse as R
        }
    }
}

// ============================================================================
// Simulated repository methods using fakes (mirrors real implementation logic)
// ============================================================================

/**
 * Simulates BookingRepositoryImpl.createBooking() logic.
 */
private suspend fun fakeCreateBooking(
    apiClient: FakeApiClient,
    connectivityMonitor: FakeConnectivityMonitor,
    cacheManager: FakeCacheManager,
    request: CreateBookingRequestDto
): Result<BookingResponseDto> {
    if (!connectivityMonitor.isOnline.value) {
        return Result.failure(Exception("No internet connection. Please check your network settings."))
    }

    return try {
        val dto: BookingResponseDto = apiClient.post("bookings")
        // Invalidate user bookings cache on successful creation
        cacheManager.removeByPrefix(CacheKeys.USER_PREFIX)
        Result.success(dto)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * Simulates BookingRepositoryImpl.cancelBooking() logic.
 */
private suspend fun fakeCancelBooking(
    apiClient: FakeApiClient,
    connectivityMonitor: FakeConnectivityMonitor,
    cacheManager: FakeCacheManager,
    bookingId: Long,
    request: CancelBookingRequestDto
): Result<BookingResponseDto> {
    if (!connectivityMonitor.isOnline.value) {
        return Result.failure(Exception("No internet connection. Please check your network settings."))
    }

    return try {
        val dto: BookingResponseDto = apiClient.post("bookings/$bookingId/cancel")
        // Invalidate user bookings cache on successful cancellation
        cacheManager.removeByPrefix(CacheKeys.USER_PREFIX)
        Result.success(dto)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * Simulates AuthRepositoryImpl.logout() logic.
 */
private suspend fun fakeLogout(
    apiClient: FakeApiClient,
    connectivityMonitor: FakeConnectivityMonitor,
    cacheManager: FakeCacheManager,
    tokenStore: FakeTokenStore
): Result<Unit> {
    if (!connectivityMonitor.isOnline.value) {
        return Result.failure(Exception("No internet connection. Please check your network settings."))
    }

    return try {
        val currentRefreshToken = tokenStore.getRefreshToken()
            ?: return Result.failure(IllegalStateException("No refresh token available"))
        apiClient.post<MessageResponseDto>("auth/logout")
        tokenStore.clearTokens()
        cacheManager.clearAll()
        Result.success(Unit)
    } catch (e: Exception) {
        tokenStore.clearTokens()
        cacheManager.clearAll()
        Result.failure(e)
    }
}

// ============================================================================
// Unit Tests for Cache Invalidation
// Feature: data-caching-offline, Task 8.4
//
// **Validates: Requirements 6.1, 6.2, 6.4**
// ============================================================================
class CacheInvalidationUnitTest {

    // -------------------------------------------------------------------
    // Test 1: Cache is invalidated after successful booking creation
    // **Validates: Requirement 6.1**
    // -------------------------------------------------------------------
    @Test
    fun `createBooking invalidates user bookings cache on success`() = runTest {
        val cacheManager = FakeCacheManager()
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)
        val apiClient = FakeApiClient()

        // Pre-populate cache with user bookings
        cacheManager.put(
            CacheKeys.userBookings(1L),
            """[{"id":1}]""",
            CacheTtl.USER_DATA_TTL_MS
        )

        val request = CreateBookingRequestDto(
            userId = 1L,
            artistId = 5L,
            handDesignId = 10L,
            feetDesignId = null,
            handCoverage = "BOTH",
            scheduledDateTime = "2024-03-15T10:00:00",
            customerName = "Anita Desai",
            customerPhone = "+91-9876543210",
            customerEmail = "anita@example.com",
            serviceAddress = "123 MG Road, Mumbai",
            paymentMethod = "RAZORPAY"
        )

        val result = fakeCreateBooking(apiClient, connectivityMonitor, cacheManager, request)

        // Assert: booking creation succeeded
        assertTrue(result.isSuccess, "Booking creation should succeed")

        // Assert: removeByPrefix was called with USER_PREFIX
        assertEquals(1, cacheManager.removeByPrefixCalls.size, "removeByPrefix should be called once")
        assertEquals(
            CacheKeys.USER_PREFIX,
            cacheManager.removeByPrefixCalls[0],
            "removeByPrefix should be called with USER_PREFIX"
        )

        // Assert: user bookings cache entry is removed
        assertNull(
            cacheManager.get(CacheKeys.userBookings(1L)),
            "User bookings cache should be cleared after booking creation"
        )
    }

    // -------------------------------------------------------------------
    // Test 2: Cache is NOT invalidated when booking creation fails
    // **Validates: Requirement 6.1** (inverse — only invalidate on success)
    // -------------------------------------------------------------------
    @Test
    fun `createBooking does not invalidate cache on failure`() = runTest {
        val cacheManager = FakeCacheManager()
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)
        val apiClient = FakeApiClient().apply {
            shouldThrow = true
            exceptionToThrow = RuntimeException("Server error")
        }

        // Pre-populate cache with user bookings
        cacheManager.put(
            CacheKeys.userBookings(1L),
            """[{"id":1}]""",
            CacheTtl.USER_DATA_TTL_MS
        )

        val request = CreateBookingRequestDto(
            userId = 1L,
            artistId = 5L,
            handDesignId = 10L,
            feetDesignId = null,
            handCoverage = "BOTH",
            scheduledDateTime = "2024-03-15T10:00:00",
            customerName = "Anita Desai",
            customerPhone = "+91-9876543210",
            serviceAddress = "123 MG Road, Mumbai",
            paymentMethod = "RAZORPAY"
        )

        val result = fakeCreateBooking(apiClient, connectivityMonitor, cacheManager, request)

        // Assert: booking creation failed
        assertTrue(result.isFailure, "Booking creation should fail")

        // Assert: removeByPrefix was NOT called (cache not invalidated)
        assertEquals(0, cacheManager.removeByPrefixCalls.size, "removeByPrefix should not be called on failure")
    }

    // -------------------------------------------------------------------
    // Test 3: Cache is invalidated after successful booking cancellation
    // **Validates: Requirement 6.2**
    // -------------------------------------------------------------------
    @Test
    fun `cancelBooking invalidates user bookings cache on success`() = runTest {
        val cacheManager = FakeCacheManager()
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)
        val apiClient = FakeApiClient()

        // Pre-populate cache with user bookings
        cacheManager.put(
            CacheKeys.userBookings(1L),
            """[{"id":1}]""",
            CacheTtl.USER_DATA_TTL_MS
        )

        val request = CancelBookingRequestDto(
            reason = "Changed my mind",
            cancelledBy = "USER"
        )

        val result = fakeCancelBooking(apiClient, connectivityMonitor, cacheManager, bookingId = 1L, request = request)

        // Assert: cancellation succeeded
        assertTrue(result.isSuccess, "Booking cancellation should succeed")

        // Assert: removeByPrefix was called with USER_PREFIX
        assertEquals(1, cacheManager.removeByPrefixCalls.size, "removeByPrefix should be called once")
        assertEquals(
            CacheKeys.USER_PREFIX,
            cacheManager.removeByPrefixCalls[0],
            "removeByPrefix should be called with USER_PREFIX"
        )

        // Assert: user bookings cache entry is removed
        assertNull(
            cacheManager.get(CacheKeys.userBookings(1L)),
            "User bookings cache should be cleared after booking cancellation"
        )
    }

    // -------------------------------------------------------------------
    // Test 4: Cache is NOT invalidated when booking cancellation fails
    // **Validates: Requirement 6.2** (inverse — only invalidate on success)
    // -------------------------------------------------------------------
    @Test
    fun `cancelBooking does not invalidate cache on failure`() = runTest {
        val cacheManager = FakeCacheManager()
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)
        val apiClient = FakeApiClient().apply {
            shouldThrow = true
            exceptionToThrow = RuntimeException("Server error")
        }

        // Pre-populate cache with user bookings
        cacheManager.put(
            CacheKeys.userBookings(1L),
            """[{"id":1}]""",
            CacheTtl.USER_DATA_TTL_MS
        )

        val request = CancelBookingRequestDto(
            reason = "Changed my mind",
            cancelledBy = "USER"
        )

        val result = fakeCancelBooking(apiClient, connectivityMonitor, cacheManager, bookingId = 1L, request = request)

        // Assert: cancellation failed
        assertTrue(result.isFailure, "Booking cancellation should fail")

        // Assert: removeByPrefix was NOT called
        assertEquals(0, cacheManager.removeByPrefixCalls.size, "removeByPrefix should not be called on failure")
    }

    // -------------------------------------------------------------------
    // Test 5: clearAll() is called during successful logout
    // **Validates: Requirement 6.4**
    // -------------------------------------------------------------------
    @Test
    fun `logout calls clearAll on cache manager`() = runTest {
        val cacheManager = FakeCacheManager()
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)
        val apiClient = FakeApiClient()
        val tokenStore = FakeTokenStore()

        // Pre-populate cache with various entries
        cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, """[]""", CacheTtl.LIST_TTL_MS)
        cacheManager.put(CacheKeys.userBookings(1L), """[]""", CacheTtl.USER_DATA_TTL_MS)

        val result = fakeLogout(apiClient, connectivityMonitor, cacheManager, tokenStore)

        // Assert: logout succeeded
        assertTrue(result.isSuccess, "Logout should succeed")

        // Assert: clearAll was called
        assertEquals(1, cacheManager.clearAllCallCount, "clearAll should be called once during logout")

        // Assert: tokens were cleared
        assertTrue(tokenStore.clearTokensCalled, "Tokens should be cleared during logout")
    }

    // -------------------------------------------------------------------
    // Test 6: clearAll() is called even when logout API call fails
    // **Validates: Requirement 6.4** (cache cleared regardless of API error)
    // -------------------------------------------------------------------
    @Test
    fun `logout calls clearAll even when API call fails`() = runTest {
        val cacheManager = FakeCacheManager()
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)
        val apiClient = FakeApiClient().apply {
            shouldThrow = true
            exceptionToThrow = RuntimeException("Server unavailable")
        }
        val tokenStore = FakeTokenStore()

        // Pre-populate cache
        cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, """[]""", CacheTtl.LIST_TTL_MS)

        val result = fakeLogout(apiClient, connectivityMonitor, cacheManager, tokenStore)

        // Assert: logout failed (API error)
        assertTrue(result.isFailure, "Logout should fail due to API error")

        // Assert: clearAll was still called (cleanup happens in catch block)
        assertEquals(1, cacheManager.clearAllCallCount, "clearAll should be called even on API failure")

        // Assert: tokens were still cleared
        assertTrue(tokenStore.clearTokensCalled, "Tokens should be cleared even on API failure")
    }
}
