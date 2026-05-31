# Design Document: Centralize Constants

## Overview

This design describes the technical approach for eliminating all hardcoded string literals and repetitive boilerplate from the Occasi codebase. The refactoring targets two codebases:

1. **KMP Frontend** — Introduces `ApiEndpoints`, `AppMessages`, and `UiStrings` constant objects plus `safeApiCall` and `safeApiFlow` utility functions
2. **Spring Boot Backend** — Introduces `BackendRoutes` and `BackendMessages` constant objects

The design preserves all existing runtime behavior while consolidating scattered string literals into type-safe, compiler-verified locations. No new dependencies are introduced; the refactoring uses only Kotlin language features already available in both projects.

## Architecture

```mermaid
graph TD
    subgraph "KMP Frontend — commonMain"
        AE[ApiEndpoints]
        AM[AppMessages]
        US[UiStrings]
        SAC[safeApiCall]
        SAF[safeApiFlow]
        AC[ApiClient]
        
        AE --> AC
        AM --> SAC
        SAC --> REPO[Repository Implementations]
        SAF --> REPO
        AC --> REPO
        US --> UI[Compose UI Screens]
    end
    
    subgraph "Spring Boot Backend"
        BR[BackendRoutes]
        BM[BackendMessages]
        
        BR --> CTRL[Controllers]
        BM --> CTRL
        BM --> SVC[Services]
        BM --> EH[GlobalExceptionHandler]
    end
```

**Design Rationale:**
- Constants are Kotlin `object` singletons — zero allocation overhead, compile-time verified references
- Backend routes use `const val` for Spring annotation compatibility (annotations require compile-time constants)
- Frontend utilities (`safeApiCall`, `safeApiFlow`) use higher-order functions to encapsulate the repetitive connectivity-check + try/catch + logging pattern
- `ApiClient` gains a `postMultipart` method so no repository needs to access `apiClient.client` directly

## Components and Interfaces

### 1. ApiEndpoints (KMP Frontend)

**File:** `composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/ApiEndpoints.kt`  
**Package:** `org.occasi.project.data.remote`

```kotlin
object ApiEndpoints {
    object Auth {
        const val SEND_OTP = "auth/send-otp"
        const val VERIFY_OTP = "auth/verify-otp"
        const val VERIFY_PHONE = "auth/verify-phone"
        const val SEND_EMAIL_OTP = "auth/send-email-otp"
        const val VERIFY_EMAIL = "auth/verify-email"
        const val GOOGLE = "auth/google"
        const val REFRESH = "auth/refresh"
        const val LOGOUT = "auth/logout"
    }

    object ArtistAuth {
        const val LOGIN = "artist-auth/login"
        const val REGISTER = "artist-auth/register"
        const val SEND_EMAIL_OTP = "artist-auth/send-email-otp"
        const val VERIFY_EMAIL_OTP = "artist-auth/verify-email-otp"
        const val SEND_PHONE_OTP = "artist-auth/send-phone-otp"
        const val VERIFY_PHONE_OTP = "artist-auth/verify-phone-otp"
        const val PORTFOLIO = "artist-auth/portfolio"
        const val PRICING = "artist-auth/pricing"
        const val COVER_IMAGE = "artist-auth/cover-image"
        const val FORGOT_PASSWORD = "artist-auth/forgot-password"
        const val RESET_PASSWORD = "artist-auth/reset-password"
        const val REFRESH = "artist-auth/refresh"
        const val LOGOUT = "artist-auth/logout"
    }

    object Users {
        const val ME = "users/me"
        fun byId(id: Long) = "users/$id"
    }

    object Bookings {
        const val BASE = "bookings"
        fun byId(id: Long) = "bookings/$id"
        fun verifyPayment(id: Long) = "bookings/$id/verify-payment"
        fun cancel(id: Long) = "bookings/$id/cancel"
        fun byUser(userId: Long) = "bookings/user/$userId"
        fun byArtist(artistId: Long) = "bookings/artist/$artistId"
    }

    object HennaArtists {
        const val BASE = "henna-artists"
        fun byId(id: Long) = "henna-artists/$id"
        fun byComplexity(complexity: String) = "henna-artists?complexity=$complexity"
    }

    object HennaDesigns {
        const val BASE = "henna-designs"
        fun byId(id: Long) = "henna-designs/$id"
    }

    object Images {
        const val UPLOAD = "api/images/upload"
    }

    object Favourites {
        const val BASE = "favourites"
        fun toggle() = "favourites/toggle"
    }

    object InvitationCards {
        const val BASE = "invitation-cards"
        fun byId(id: Long) = "invitation-cards/$id"
    }

    object Tags {
        const val BASE = "tags"
    }
}
```

### 2. AppMessages (KMP Frontend)

**File:** `composeApp/src/commonMain/kotlin/org/occasi/project/data/constants/AppMessages.kt`  
**Package:** `org.occasi.project.data.constants`

```kotlin
object AppMessages {
    object Connectivity {
        const val NO_INTERNET = "No internet connection. Please check your network settings."
    }

    object Auth {
        const val NO_REFRESH_TOKEN = "No refresh token available"
    }

    object Upload {
        const val FAILED = "Upload failed"
    }

    object General {
        const val UNKNOWN_ERROR = "Something went wrong. Please try again."
    }
}
```

### 3. UiStrings (KMP Frontend)

**File:** `composeApp/src/commonMain/kotlin/org/occasi/project/ui/strings/UiStrings.kt`  
**Package:** `org.occasi.project.ui.strings`

Organized by screen/feature with nested objects:

```kotlin
object UiStrings {
    object Login { /* labels, placeholders, buttons */ }
    object Onboarding { /* step titles, descriptions */ }
    object ArtistProfile { /* section headers, dialog messages */ }
    object Booking { /* status labels, action buttons */ }
    object Home { /* tab labels, section headers */ }
    object Verification { /* OTP instructions, content descriptions */ }
    object Dialogs { /* confirmation messages, action text */ }

    // Format functions for dynamic content
    fun imageCount(current: Int, max: Int) = "$current/$max images"
    fun resendCountdown(seconds: Int) = "Resend in ${seconds}s"
}
```

### 4. BackendRoutes (Spring Boot Backend)

**File:** `src/main/kotlin/com/occasi/application/constants/BackendRoutes.kt`  
**Package:** `com.occasi.application.constants`

```kotlin
object BackendRoutes {
    object Auth {
        const val BASE = "/auth"
        const val SEND_OTP = "/send-otp"
        const val VERIFY_OTP = "/verify-otp"
        const val VERIFY_PHONE = "/verify-phone"
        const val SEND_EMAIL_OTP = "/send-email-otp"
        const val VERIFY_EMAIL = "/verify-email"
        const val GOOGLE = "/google"
        const val REFRESH = "/refresh"
        const val LOGOUT = "/logout"
    }

    object ArtistAuth {
        const val BASE = "/artist-auth"
        const val LOGIN = "/login"
        const val REGISTER = "/register"
        const val SEND_EMAIL_OTP = "/send-email-otp"
        const val VERIFY_EMAIL_OTP = "/verify-email-otp"
        const val SEND_PHONE_OTP = "/send-phone-otp"
        const val VERIFY_PHONE_OTP = "/verify-phone-otp"
        const val FORGOT_PASSWORD = "/forgot-password"
        const val RESET_PASSWORD = "/reset-password"
        const val REFRESH = "/refresh"
        const val LOGOUT = "/logout"
    }

    object Bookings {
        const val BASE = "/bookings"
        const val BY_ID = "/{id}"
        const val VERIFY_PAYMENT = "/{id}/verify-payment"
        const val CANCEL = "/{id}/cancel"
        const val STATUS = "/{id}/status"
        const val BY_USER = "/user/{userId}"
        const val BY_ARTIST = "/artist/{artistId}"
    }

    object HennaArtists {
        const val BASE = "/henna-artists"
        const val BY_ID = "/{id}"
    }

    object HennaDesigns {
        const val BASE = "/henna-designs"
        const val BY_ID = "/{id}"
    }

    object Images {
        const val BASE = "/api/images"
        const val UPLOAD = "/upload"
    }

    object Favourites {
        const val BASE = "/favourites"
        const val TOGGLE = "/toggle"
    }

    object InvitationCards {
        const val BASE = "/invitation-cards"
        const val BY_ID = "/{id}"
    }

    object Tags {
        const val BASE = "/tags"
    }

    object CardOrders {
        const val BASE = "/card-orders"
        const val BY_ID = "/{id}"
    }

    object CardReviews {
        const val BASE = "/card-reviews"
    }

    object ArtistPortfolio {
        const val BASE = "/artist-auth"
        const val PORTFOLIO = "/portfolio"
        const val ADD_IMAGE = "/portfolio/add"
        const val REMOVE_IMAGE = "/portfolio/remove"
    }

    object ArtistPricing {
        const val BASE = "/artist-auth"
        const val PRICING = "/pricing"
    }

    object ArtistProfile {
        const val BASE = "/artist-auth"
        const val PROFILE = "/profile"
    }
}
```

### 5. BackendMessages (Spring Boot Backend)

**File:** `src/main/kotlin/com/occasi/application/constants/BackendMessages.kt`  
**Package:** `com.occasi.application.constants`

```kotlin
object BackendMessages {
    object Auth {
        const val OTP_SENT = "OTP sent"
        const val OTP_SENT_TO_EMAIL = "OTP sent to email"
        const val PHONE_VERIFIED = "Phone verified"
        const val EMAIL_VERIFIED = "Email verified"
        const val LOGGED_OUT = "Logged out successfully"
        const val FORGOT_PASSWORD_SENT = "If this email is registered, an OTP has been sent"
        const val PASSWORD_RESET = "Password reset successfully"
        const val INVALID_PHONE = "Invalid phone number"
        const val INVALID_OTP = "Invalid OTP"
        const val OTP_EXPIRED = "OTP has expired"
        const val OTP_SEND_FAILED = "Unable to send OTP"
        const val INVALID_GOOGLE_TOKEN = "Invalid Google credentials"
        const val SESSION_EXPIRED = "Session expired"
        const val ARTIST_SESSION_EXPIRED = "Session expired. Please log in again."
    }

    object Artist {
        const val NOT_FOUND = "Artist not found"
        const val DUPLICATE_EMAIL = "An artist with this email already exists"
        const val INVALID_CREDENTIALS = "Invalid email or password"
    }

    object Booking {
        const val NOT_FOUND = "Booking not found"
        const val INVALID_STATUS_TRANSITION = "Invalid status transition"
        const val COMPLETED_CANNOT_CANCEL = "Completed bookings cannot be cancelled"
        const val PAYMENT_VERIFICATION_FAILED = "Payment verification failed"
        const val REFUND_FAILED = "Failed to initiate refund"
        const val INVALID_REQUEST = "Invalid booking request"
        const val CUSTOMER_NAME_REQUIRED = "Customer name is required"
        const val CUSTOMER_PHONE_REQUIRED = "Customer phone is required"
        const val SERVICE_ADDRESS_REQUIRED = "Service address is required"
        const val SCHEDULED_DATETIME_REQUIRED = "Scheduled date/time is required"
        const val PAYMENT_ORDER_FAILED = "Failed to create payment order. Please try again or choose Pay After Service."
    }

    object CardOrder {
        const val NOT_FOUND = "Card order not found"
        const val DUPLICATE_SAMPLE = "Duplicate sample order"
        const val INVALID_QUANTITY = "Invalid order quantity"
        const val INVALID_STATUS_TRANSITION = "Invalid order status transition"
    }

    object CardReview {
        const val NOT_ELIGIBLE = "Not eligible to review this card"
        const val DUPLICATE = "A review already exists for this order"
        const val INVALID_RATING = "Invalid rating value"
    }

    object Upload {
        const val PORTFOLIO_LIMIT = "Maximum portfolio image limit of 6 reached"
        const val NO_FILE = "No image file provided"
        const val UNSUPPORTED_FORMAT = "Unsupported image format. Supported formats: JPEG, PNG, WebP"
        const val FILE_TOO_LARGE = "File size exceeds the 5 MB limit"
        const val UPLOAD_FAILED = "Failed to upload image. Please try again."
    }

    object Validation {
        const val PASSWORD_MIN_LENGTH = "Password must be at least 8 characters"
        const val NAME_EMAIL_PHONE_REQUIRED = "Name, email, and mobile number are required"
        const val INVALID_PRICING = "All pricing values must be positive integers"
        fun validationFailed(fields: String) = "Validation failed: $fields"
    }

    object General {
        const val MALFORMED_REQUEST = "Request body could not be parsed"
        const val RATE_LIMITED = "Too many requests"
        const val UNEXPECTED_ERROR = "An unexpected error occurred"
        const val INVALID_ITEM_TYPE = "Invalid item type"
    }
}
```

### 6. safeApiCall (KMP Frontend)

**File:** `composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/SafeApiCall.kt`  
**Package:** `org.occasi.project.data.remote`

```kotlin
import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

/**
 * Wraps a suspend API call with connectivity check and standardized error handling.
 *
 * Usage:
 * ```
 * suspend fun sendOtp(phone: String): Result<Unit> = safeApiCall(connectivityMonitor) {
 *     apiClient.post<SendOtpRequestDto, MessageResponseDto>(ApiEndpoints.Auth.SEND_OTP, ...)
 * }
 * ```
 */
suspend fun <T> safeApiCall(
    connectivityMonitor: ConnectivityMonitor,
    block: suspend () -> T
): Result<T> {
    if (!connectivityMonitor.isOnline.value) {
        return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
    }
    return try {
        Result.success(block())
    } catch (e: ApiException) {
        CrashlyticsReporter.logException(e)
        Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
    } catch (e: Exception) {
        CrashlyticsReporter.logException(e)
        Result.failure(Exception(ErrorMapper.mapException(e)))
    }
}
```

### 7. safeApiFlow (KMP Frontend)

**File:** `composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/SafeApiFlow.kt`  
**Package:** `org.occasi.project.data.remote`

```kotlin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

/**
 * Encapsulates the cache-first-then-network pattern used by list/detail repositories.
 *
 * Flow emission order:
 * 1. If cache hit → emit cached data immediately
 * 2. If online → revalidate from network (with ETag if available)
 * 3. If network returns fresh data → update cache, emit fresh data
 * 4. If network returns 304 → reset cache TTL, no second emission
 * 5. If network fails after cache was served → swallow silently
 * 6. If cache miss + offline → emit failure with connectivity message
 * 7. If cache miss + online → fetch, cache, emit (or emit error)
 *
 * @param cacheKey the key for LocalCacheManager lookup
 * @param ttlMillis TTL in milliseconds for cache entries
 * @param connectivityMonitor connectivity dependency
 * @param cacheManager local cache dependency
 * @param json JSON serializer for cache (de)serialization
 * @param deserialize transforms cached JSON string to domain type T
 * @param serialize transforms fresh network response to JSON string for caching
 * @param networkCall suspend lambda performing the network fetch; returns null on 304
 */
fun <T> safeApiFlow(
    cacheKey: String,
    ttlMillis: Long,
    connectivityMonitor: ConnectivityMonitor,
    cacheManager: LocalCacheManager,
    json: Json,
    deserialize: (String) -> T,
    serialize: (T) -> String,
    networkCall: suspend (etag: String?) -> T?
): Flow<Result<T>> = flow {
    val cacheEntry = cacheManager.get(cacheKey)

    if (cacheEntry != null) {
        // Emit cached data immediately
        val cached = deserialize(cacheEntry.json_data)
        emit(Result.success(cached))

        if (!connectivityMonitor.isOnline.value) return@flow

        // Revalidate in the same flow (sequential, not background)
        try {
            val fresh = networkCall(cacheEntry.etag)
            if (fresh != null) {
                val freshJson = serialize(fresh)
                cacheManager.put(cacheKey, freshJson, ttlMillis)
                emit(Result.success(fresh))
            } else {
                cacheManager.resetTtl(cacheKey)
            }
        } catch (_: Exception) {
            // Silently swallow — cached data already served
        }
    } else {
        // Cache miss
        if (!connectivityMonitor.isOnline.value) {
            emit(Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET)))
            return@flow
        }
        try {
            val data = networkCall(null)
                ?: error("Network call returned null on initial fetch")
            val jsonStr = serialize(data)
            cacheManager.put(cacheKey, jsonStr, ttlMillis)
            emit(Result.success(data))
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            emit(Result.failure(Exception(ErrorMapper.mapCode(e.errorCode))))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            emit(Result.failure(Exception(ErrorMapper.mapException(e))))
        }
    }
}
```

### 8. ApiClient — postMultipart Addition

**File:** (existing) `composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/ApiClient.kt`

New method added to ApiClient:

```kotlin
/**
 * Performs a multipart form POST request. Used for image uploads.
 *
 * @param endpoint relative path from Api_Endpoints (e.g., ApiEndpoints.Images.UPLOAD)
 * @param formBuilder builder lambda for constructing multipart form data
 * @param onUpload optional progress callback (bytesSent, totalBytes)
 */
suspend inline fun <reified R> postMultipart(
    endpoint: String,
    formBuilder: FormBuilder.() -> Unit,
    noinline onUpload: ((bytesSentTotal: Long, contentLength: Long?) -> Unit)? = null
): R {
    val response = client.post("$BASE_URL/$endpoint") {
        setBody(MultiPartFormDataContent(formData(formBuilder)))
        onUpload?.let { callback ->
            onUpload { sent, total -> callback(sent, total) }
        }
    }
    checkResponse(response)
    return response.body()
}
```

## Data Models

No new persistent data models are introduced. The refactoring operates on compile-time constants only.

**Existing models unchanged:**
- All repository interfaces remain unchanged (same return types, same parameters)
- All DTOs remain unchanged
- All database entities remain unchanged
- All Spring exception classes remain unchanged

**New types introduced:**
| Type | Location | Purpose |
|------|----------|---------|
| `ApiEndpoints` | `data.remote` | Frontend endpoint path constants |
| `AppMessages` | `data.constants` | Frontend error/state message constants |
| `UiStrings` | `ui.strings` | Frontend UI text constants |
| `BackendRoutes` | `constants` | Backend route path constants |
| `BackendMessages` | `constants` | Backend response/validation message constants |

All new types are stateless `object` singletons with no mutable state, no constructor parameters, and no lifecycle concerns.



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Parameterized endpoint functions embed their argument

*For any* valid Long ID, calling a parameterized endpoint function (e.g., `ApiEndpoints.Bookings.byId(id)`, `ApiEndpoints.HennaArtists.byId(id)`) SHALL return a string that contains the string representation of that ID as a path segment.

**Validates: Requirements 1.4**

### Property 2: All endpoint constants are relative paths

*For any* string constant or function return value in `ApiEndpoints`, the value SHALL NOT start with "http://" or "https://" and SHALL NOT contain "://" anywhere in the string.

**Validates: Requirements 1.6**

### Property 3: Format functions produce strings containing their dynamic arguments

*For any* valid input parameters passed to a format function (in `UiStrings` or `BackendMessages.Validation.validationFailed`), the returned string SHALL contain the string representation of each parameter value.

**Validates: Requirements 3.1, 4.7**

### Property 4: safeApiCall wraps successful results

*For any* value T produced by a successful suspend lambda and an online connectivity state, `safeApiCall` SHALL return `Result.success(T)` containing exactly the value returned by the lambda.

**Validates: Requirements 6.1**

### Property 5: safeApiCall offline guard

*For any* suspend lambda (regardless of what it would return or throw), when `ConnectivityMonitor.isOnline.value` is false, `safeApiCall` SHALL return `Result.failure` with message equal to `AppMessages.Connectivity.NO_INTERNET` without executing the lambda.

**Validates: Requirements 6.2**

### Property 6: safeApiCall exception mapping

*For any* exception thrown by the suspend lambda when the device is online: if the exception is an `ApiException`, the failure message SHALL equal `ErrorMapper.mapCode(exception.errorCode)`; otherwise, the failure message SHALL equal `ErrorMapper.mapException(exception)`.

**Validates: Requirements 6.3, 6.4**

### Property 7: safeApiFlow emits failure on cache miss with no connectivity

*For any* cache key that has no entry in `LocalCacheManager` and an offline connectivity state, `safeApiFlow` SHALL emit exactly one `Result.failure` with message equal to `AppMessages.Connectivity.NO_INTERNET`.

**Validates: Requirements 7.2**

### Property 8: safeApiFlow swallows network errors after cache hit

*For any* cache key that has an existing entry in `LocalCacheManager`, when the network call lambda throws any exception during revalidation, `safeApiFlow` SHALL emit exactly one `Result.success` (the cached data) and SHALL NOT emit any `Result.failure`.

**Validates: Requirements 7.3**

## Error Handling

### Frontend Error Handling (KMP)

The error handling architecture remains functionally identical but is consolidated:

| Scenario | Current Behavior | After Refactoring |
|----------|------------------|-------------------|
| Device offline | Each method checks `connectivityMonitor.isOnline.value` independently | `safeApiCall` / `safeApiFlow` checks automatically |
| ApiException thrown | Each method catches, logs, maps via ErrorMapper | `safeApiCall` handles uniformly |
| General Exception thrown | Each method catches, logs, maps via ErrorMapper | `safeApiCall` handles uniformly |
| Cache hit + network failure | Each cached repo method catches and swallows | `safeApiFlow` swallows automatically |
| Custom recovery needed (logout clears tokens) | Inline try/catch with cleanup | Remains inline — `safeApiCall` is NOT applied |

**Key invariant:** The `safeApiCall` utility is only applied to methods where the error handling is exactly the standard pattern. Methods that need custom cleanup (e.g., `logout()` which clears tokens on failure) retain their inline try/catch blocks.

### Backend Error Handling (Spring Boot)

No changes to error handling flow. The `GlobalExceptionHandler` continues to intercept exceptions and produce `ErrorResponse` JSON. The only change is that the message strings come from `BackendMessages` constants instead of inline literals.

**Exception message fallback chain remains:**
1. `ex.message` (set by service layer using `BackendMessages` constants)
2. Fallback constant from `BackendMessages` (e.g., `BackendMessages.Booking.NOT_FOUND`)

## Testing Strategy

### Unit Tests (Example-Based)

Unit tests verify specific concrete behaviors:

1. **Constant existence tests** — Verify that all expected constants exist and have non-blank values (compile-time ensures this, but tests document the contract)
2. **ApiClient.postMultipart** — Verify the method integrates correctly with a mock HTTP engine
3. **Migration correctness** — Verify that refactored repository methods produce identical results to the original implementations (use a mock HTTP engine with known responses)

### Property-Based Tests

Property-based testing is appropriate here because:
- `safeApiCall` and `safeApiFlow` are pure-ish functions with clear input/output behavior
- Input space is large (many exception types, error codes, connectivity states)
- Universal properties hold across all inputs

**Library:** [Kotest Property Testing](https://kotest.io/docs/proptest/property-based-testing.html) (already compatible with KMP projects)

**Configuration:** Minimum 100 iterations per property test.

**Test tag format:** `Feature: centralize-constants, Property {N}: {title}`

| Property | Test Focus | Iterations |
|----------|-----------|------------|
| 1 | Generate random Long values → verify byId() functions contain the ID string | 100 |
| 2 | Reflect on all ApiEndpoints constants → verify no "://" present | 100 (across sampled constant values) |
| 3 | Generate random strings/ints → verify format functions contain arguments | 100 |
| 4 | Generate random success values → verify Result.success wrapping | 100 |
| 5 | Generate random lambdas + offline state → verify offline guard | 100 |
| 6 | Generate random ApiException codes + general exceptions → verify mapping | 100 |
| 7 | Generate random cache-miss + offline → verify single failure emission | 100 |
| 8 | Generate random cache entries + throwing network lambdas → verify no failure | 100 |

### Integration Tests

- Backend controllers tested with `@WebMvcTest` to verify routes resolve correctly when using `BackendRoutes` constants
- End-to-end flow: repository → ApiClient → mock server, verifying the correct endpoint paths are called

### Static Analysis / Lint

- Custom detekt rules (or grep-based CI checks) to flag remaining inline string literals in repository/controller/service files
- These enforce Requirements 10.1–10.6 as a CI gate
