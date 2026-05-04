# Design Document: Error Handling & Crash Reporting

## Overview

This design adds three layers of resilience to the Occasi marketplace:

1. **Backend**: A unified error response format (`{"error": "...", "code": "..."}`) replaces the current `MessageResponse` shape, structured logging via Logback, and configurable request/response logging.
2. **Frontend network layer**: Ktor `HttpClient` gains timeouts, exponential-backoff retry, and offline detection — all installed as plugins in the existing `ApiClient`.
3. **Frontend observability**: Firebase Crashlytics captures crashes and non-fatal errors on both platforms via KMP `expect`/`actual`, and a shared `ErrorMapper` translates backend error codes into user-friendly messages displayed through a reusable `ErrorStateView` composable.

### Key Design Decisions

1. **New `ErrorResponse` DTO alongside existing `MessageResponse`**: The current `MessageResponse(message)` is used in success responses (e.g., "OTP sent"). Rather than breaking those, the `GlobalExceptionHandler` will return a new `ErrorResponse(error, code)` shape for all error paths. The frontend adds a matching `ErrorResponseDto` and parses error bodies into it.

2. **Ktor plugins for retry and timeout**: Retry logic and timeout configuration are installed as `HttpClient` plugins inside `ApiClient`, keeping the existing `get`/`post`/`patch` API surface unchanged. Repositories don't need modification.

3. **`expect`/`actual` for Crashlytics and ConnectivityMonitor**: Follows the same pattern already used for `TokenStore` and `ArtistTokenStore`. Common code calls `CrashlyticsReporter.logException(e)` and `ConnectivityMonitor.isOnline`, with platform SDKs wired in `androidMain`/`iosMain`.

4. **ErrorMapper as a standalone object**: A single `object ErrorMapper` in the data layer maps error codes → user-friendly strings. All repositories call `ErrorMapper.mapException(e)` to produce consistent `Result.failure` messages.

5. **Logback profiles for dev vs prod**: A `logback-spring.xml` with `<springProfile>` blocks gives human-readable console output in `dev` and JSON-structured output in `prod`. No new dependencies — Logback ships with Spring Boot.

6. **Request logger as a Spring `Filter`**: A `OncePerRequestFilter` implementation controlled by `logging.http.enabled` property. It logs method, URI, status, and timing. The `Authorization` header value is redacted.

## Architecture

### Backend Error Flow

```mermaid
sequenceDiagram
    participant Client as Mobile App
    participant Filter as RequestLoggingFilter
    participant Controller as Controller
    participant Service as Service Layer
    participant Handler as GlobalExceptionHandler
    participant Logger as SLF4J/Logback

    Client->>Filter: HTTP Request
    Filter->>Logger: Log request (if enabled)
    Filter->>Controller: Forward request
    Controller->>Service: Business logic
    
    alt Success
        Service-->>Controller: Result
        Controller-->>Filter: 2xx Response
        Filter->>Logger: Log response (if enabled)
        Filter-->>Client: JSON response
    else Domain Exception
        Service-->>Handler: throws DomainException
        Handler->>Logger: WARN (4xx) or ERROR (5xx)
        Handler-->>Filter: ErrorResponse JSON
        Filter->>Logger: Log response (if enabled)
        Filter-->>Client: {"error": "...", "code": "ERROR_CODE"}
    else Unexpected Exception
        Service-->>Handler: throws RuntimeException
        Handler->>Logger: ERROR with stack trace
        Handler-->>Filter: ErrorResponse JSON
        Filter-->>Client: {"error": "An unexpected error occurred", "code": "INTERNAL_ERROR"}
    end
```

### Frontend Error Flow

```mermaid
graph TD
    subgraph "Network Layer (ApiClient)"
        A[Ktor HttpClient] --> B[Timeout Plugin]
        B --> C[Retry Plugin]
        C --> D[Auth Interceptor - existing]
        D --> E[HTTP Request]
    end

    subgraph "Error Handling"
        E -->|Success| F[Parse Response Body]
        E -->|HTTP Error| G[Parse ErrorResponseDto]
        E -->|Network Error| H[Timeout / Connection Exception]
        G --> I[ErrorMapper.mapCode]
        H --> I
        I --> J[User-Friendly Message]
    end

    subgraph "Repository Layer"
        F --> K[Result.success]
        J --> L[Result.failure with mapped message]
    end

    subgraph "ViewModel Layer"
        K --> M[UiState.Success]
        L --> N[UiState.Error]
        L --> O[CrashlyticsReporter.logException]
    end

    subgraph "UI Layer"
        M --> P[Content Screen]
        N --> Q[ErrorStateView Composable]
        Q -->|Retry tap| R[ViewModel.retry]
    end
```

### Crashlytics Integration

```mermaid
graph TD
    subgraph "commonMain"
        A[expect CrashlyticsReporter]
        B[expect ConnectivityMonitor]
    end

    subgraph "androidMain"
        C[actual CrashlyticsReporter]
        C --> D[Firebase Crashlytics SDK]
        E[actual ConnectivityMonitor]
        E --> F[ConnectivityManager]
    end

    subgraph "iosMain"
        G[actual CrashlyticsReporter]
        G --> H[Firebase Crashlytics iOS SDK]
        I[actual ConnectivityMonitor]
        I --> J[NWPathMonitor]
    end

    subgraph "Usage"
        K[ViewModel] --> A
        K --> B
        L[Application.onCreate] --> A
    end
```

## Components and Interfaces

### Backend Components

#### 1. ErrorResponse DTO (New)

Replaces `MessageResponse` for all error paths in `GlobalExceptionHandler`:

```kotlin
data class ErrorResponse(
    val error: String,
    val code: String
)
```

#### 2. GlobalExceptionHandler (Updated)

The existing `@RestControllerAdvice` is refactored to:
- Return `ErrorResponse` instead of `MessageResponse` for all error handlers
- Add a `code` field using UPPER_SNAKE_CASE error codes from the catalog (Requirement 11)
- Add handlers for `MethodArgumentNotValidException` and `HttpMessageNotReadableException`
- Log at WARN level for 4xx errors and ERROR level for 5xx errors
- Inject `HttpServletRequest` to include request URI in log messages
- Ensure the catch-all `Exception` handler never leaks stack traces

```kotlin
@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(BookingNotFoundException::class)
    fun handleBookingNotFound(
        ex: BookingNotFoundException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        logger.warn("BOOKING_NOT_FOUND: {} {}", request.method, request.requestURI)
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(error = ex.message ?: "Booking not found", code = "BOOKING_NOT_FOUND"))
    }

    // ... similar pattern for all domain exceptions ...

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        val fields = ex.bindingResult.fieldErrors.joinToString(", ") { "${it.field}: ${it.defaultMessage}" }
        logger.warn("VALIDATION_ERROR: {} {} - {}", request.method, request.requestURI, fields)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(error = "Validation failed: $fields", code = "VALIDATION_ERROR"))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleMalformedRequest(
        ex: HttpMessageNotReadableException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        logger.warn("MALFORMED_REQUEST: {} {}", request.method, request.requestURI)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(error = "Request body could not be parsed", code = "MALFORMED_REQUEST"))
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(
        ex: Exception,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        logger.error("INTERNAL_ERROR: {} {} - {}", request.method, request.requestURI, ex.message, ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse(error = "An unexpected error occurred", code = "INTERNAL_ERROR"))
    }
}
```

#### 3. RequestLoggingFilter (New)

A `OncePerRequestFilter` that logs HTTP request/response details:

```kotlin
@Component
@ConditionalOnProperty(name = ["logging.http.enabled"], havingValue = "true")
class RequestLoggingFilter(
    @Value("\${logging.http.include-headers:false}") private val includeHeaders: Boolean
) : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(RequestLoggingFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val start = System.currentTimeMillis()
        // Log request details, redact Authorization header
        filterChain.doFilter(request, response)
        val duration = System.currentTimeMillis() - start
        log.info("{} {} ?{} -> {} ({}ms)",
            request.method, request.requestURI, request.queryString ?: "", response.status, duration)
    }
}
```

#### 4. Logback Configuration (New)

`src/main/resources/logback-spring.xml` with profile-specific appenders:
- `dev` profile: pattern `%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n`
- `prod` profile: JSON-structured output with timestamp, level, thread, logger, message, and exception fields

### Frontend Components

#### 5. ErrorResponseDto (New)

```kotlin
// commonMain - data/remote/dto/ErrorResponseDto.kt
@Serializable
data class ErrorResponseDto(
    val error: String,
    val code: String
)
```

#### 6. ErrorMapper (New)

Standalone object in the data layer that maps error codes and network exceptions to user-friendly messages:

```kotlin
// commonMain - data/error/ErrorMapper.kt
object ErrorMapper {

    private val codeToMessage = mapOf(
        "INVALID_PHONE" to "Please enter a valid phone number.",
        "INVALID_OTP" to "The OTP you entered is incorrect.",
        "OTP_EXPIRED" to "Your OTP has expired. Please request a new one.",
        "OTP_SEND_FAILED" to "Unable to send OTP right now. Please try again later.",
        "INVALID_GOOGLE_TOKEN" to "Google sign-in failed. Please try again.",
        "INVALID_REFRESH_TOKEN" to "Your session has expired. Please log in again.",
        "ARTIST_NOT_FOUND" to "Artist not found.",
        "BOOKING_NOT_FOUND" to "Booking not found.",
        "CARD_ORDER_NOT_FOUND" to "Order not found.",
        "PAYMENT_VERIFICATION_FAILED" to "Payment verification failed. Please contact support.",
        "REFUND_FAILED" to "Refund could not be processed. Please contact support.",
        "FILE_TOO_LARGE" to "The file is too large. Maximum size is 5 MB.",
        "VALIDATION_ERROR" to "Please check your input and try again.",
        "MALFORMED_REQUEST" to "Something went wrong. Please try again.",
        "INTERNAL_ERROR" to "Something went wrong. Please try again.",
        // ... remaining codes from catalog
    )

    fun mapCode(code: String): String =
        codeToMessage[code] ?: "Something went wrong. Please try again."

    fun mapException(exception: Throwable): String = when (exception) {
        is SocketTimeoutException -> "The request timed out. Please check your connection and try again."
        is ConnectTimeoutException -> "The request timed out. Please check your connection and try again."
        is ConnectException -> "Unable to reach the server. Please try again later."
        else -> "Something went wrong. Please try again."
    }
}
```

#### 7. ApiClient Updates (Timeout + Retry Plugins)

The existing `ApiClient` gains two Ktor plugins installed in the `HttpClient` block:

```kotlin
// Timeout plugin
install(HttpTimeout) {
    connectTimeoutMillis = 15_000
    requestTimeoutMillis = 30_000
    socketTimeoutMillis = 20_000
}

// Retry plugin (custom, installed via HttpSend intercept)
// Retries up to 3 times with exponential backoff (1s, 2s, 4s)
// Only retries on timeout, connection reset, HTTP 503, 408, 429
// Does NOT retry non-idempotent POST requests
```

The retry logic is implemented as an extension of the existing `HttpSend` intercept block (which already handles 401 token refresh). The retry wraps the outer call, and the auth interceptor remains inside.

#### 8. CrashlyticsReporter (New, expect/actual)

```kotlin
// commonMain - platform/CrashlyticsReporter.kt
expect object CrashlyticsReporter {
    fun initialize()
    fun setUserId(userId: String)
    fun logException(throwable: Throwable)
    fun log(message: String)
}

// androidMain
actual object CrashlyticsReporter {
    actual fun initialize() { FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true) }
    actual fun setUserId(userId: String) { FirebaseCrashlytics.getInstance().setUserId(userId) }
    actual fun logException(throwable: Throwable) { FirebaseCrashlytics.getInstance().recordException(throwable) }
    actual fun log(message: String) { FirebaseCrashlytics.getInstance().log(message) }
}

// iosMain
actual object CrashlyticsReporter {
    actual fun initialize() { /* Firebase configured in AppDelegate */ }
    actual fun setUserId(userId: String) { FIRCrashlytics.crashlytics().setUserID(userId) }
    actual fun logException(throwable: Throwable) {
        FIRCrashlytics.crashlytics().recordError(throwable.asNSError())
    }
    actual fun log(message: String) { FIRCrashlytics.crashlytics().log(message) }
}
```

#### 9. ConnectivityMonitor (New, expect/actual)

```kotlin
// commonMain - platform/ConnectivityMonitor.kt
expect class ConnectivityMonitor {
    val isOnline: StateFlow<Boolean>
}

// androidMain - uses ConnectivityManager + NetworkCallback
// iosMain - uses NWPathMonitor
```

Exposed as a `StateFlow<Boolean>` so ViewModels and the error mapper can check connectivity synchronously.

#### 10. ErrorStateView Composable (New)

```kotlin
// commonMain - presentation/components/ErrorStateView.kt
@Composable
fun ErrorStateView(
    message: String,
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = "Error", ...)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}
```

Replaces inline error `Text` + `Button` blocks across all screens listed in Requirement 10.4.

#### 11. Global Coroutine Exception Handler

Installed at the application level to catch unhandled coroutine exceptions:

```kotlin
val globalExceptionHandler = CoroutineExceptionHandler { _, throwable ->
    CrashlyticsReporter.logException(throwable)
}
```

On Android, a custom `Thread.UncaughtExceptionHandler` wraps the default handler to log to Crashlytics before crashing.

## Data Models

### Backend

#### ErrorResponse (New DTO)

```kotlin
// dto/ErrorResponse.kt
data class ErrorResponse(
    val error: String,
    val code: String
)
```

This replaces `MessageResponse` in all `GlobalExceptionHandler` return types. The existing `MessageResponse` remains for success responses (e.g., `"OTP sent"`).

#### Error Code Enum (New)

```kotlin
// exception/ErrorCode.kt
enum class ErrorCode(val httpStatus: HttpStatus) {
    INVALID_PHONE(HttpStatus.BAD_REQUEST),
    INVALID_OTP(HttpStatus.UNAUTHORIZED),
    OTP_EXPIRED(HttpStatus.UNAUTHORIZED),
    OTP_SEND_FAILED(HttpStatus.SERVICE_UNAVAILABLE),
    INVALID_GOOGLE_TOKEN(HttpStatus.UNAUTHORIZED),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED),
    ARTIST_NOT_FOUND(HttpStatus.NOT_FOUND),
    DUPLICATE_ARTIST_EMAIL(HttpStatus.CONFLICT),
    INVALID_ARTIST_CREDENTIALS(HttpStatus.UNAUTHORIZED),
    INVALID_ARTIST_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED),
    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND),
    INVALID_STATUS_TRANSITION(HttpStatus.BAD_REQUEST),
    PAYMENT_VERIFICATION_FAILED(HttpStatus.BAD_REQUEST),
    REFUND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_BOOKING_REQUEST(HttpStatus.BAD_REQUEST),
    CARD_ORDER_NOT_FOUND(HttpStatus.NOT_FOUND),
    DUPLICATE_SAMPLE_ORDER(HttpStatus.CONFLICT),
    INVALID_ORDER_QUANTITY(HttpStatus.BAD_REQUEST),
    INVALID_ORDER_STATUS_TRANSITION(HttpStatus.BAD_REQUEST),
    REVIEW_NOT_ELIGIBLE(HttpStatus.FORBIDDEN),
    DUPLICATE_REVIEW(HttpStatus.CONFLICT),
    INVALID_RATING(HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE(HttpStatus.BAD_REQUEST),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);
}
```

#### Logback Configuration Properties

Added to `application.properties`:

```properties
# Request logging
logging.http.enabled=true
logging.http.include-headers=false
```

Profile-specific overrides in `application-dev.properties` and `application-prod.properties`.

### Frontend

#### ErrorResponseDto (New)

```kotlin
// data/remote/dto/ErrorResponseDto.kt
@Serializable
data class ErrorResponseDto(
    val error: String,
    val code: String
)
```

#### ApiException (New)

A custom exception that carries the parsed error code and message from the backend:

```kotlin
// data/remote/ApiException.kt
class ApiException(
    val errorCode: String,
    val errorMessage: String,
    val httpStatus: Int
) : Exception(errorMessage)
```

Thrown by `ApiClient` when the response status is 4xx/5xx, after parsing the `ErrorResponseDto` body. This lets `ErrorMapper` access the `code` field.

#### ConnectivityState

The `ConnectivityMonitor` exposes:

```kotlin
// platform/ConnectivityMonitor.kt (commonMain)
expect class ConnectivityMonitor {
    val isOnline: StateFlow<Boolean>
}
```

Registered as a singleton in Koin's `appModule` so ViewModels can inject it.

### Dependency Changes

#### Backend — No new dependencies
Logback and SLF4J are already bundled with `spring-boot-starter-web`. No additions needed.

#### Frontend — New dependencies

```kotlin
// composeApp/build.gradle.kts additions

// commonMain
implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion") // already present
// Ktor HttpTimeout plugin (part of ktor-client-core, no extra dep)

// androidMain
implementation("com.google.firebase:firebase-crashlytics-ktx:19.4.3")
implementation(platform("com.google.firebase:firebase-bom:33.8.0"))

// iosMain — Firebase Crashlytics added via CocoaPods/SPM in the iOS project
```

The `google-services` Gradle plugin and `google-services.json` are required for Android Firebase setup. iOS uses `GoogleService-Info.plist` configured in the Xcode project.

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Error response structure and code format

*For any* domain exception thrown by the backend, the `GlobalExceptionHandler` response body SHALL contain a non-empty `error` string field and a `code` string field that matches the UPPER_SNAKE_CASE pattern `^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$`.

**Validates: Requirements 1.1, 1.4**

### Property 2: Exception-to-status-code mapping

*For any* domain exception type in the error code catalog, the `GlobalExceptionHandler` SHALL return the HTTP status code defined in the `ErrorCode` enum for that exception type, and the `code` field SHALL match the enum name.

**Validates: Requirements 1.2, 11.1**

### Property 3: No stack trace leakage in catch-all handler

*For any* exception that is not a known domain exception (i.e., handled by the catch-all `Exception` handler), the response body `error` field SHALL NOT contain Java/Kotlin stack trace patterns (e.g., "at ", ".kt:", ".java:", class-qualified names with "Exception"), and the HTTP status SHALL be 500 with code `INTERNAL_ERROR`.

**Validates: Requirements 1.3**

### Property 4: Known error code mapping completeness

*For any* error code string in the backend error code catalog, the frontend `ErrorMapper.mapCode` SHALL return a message that is NOT the default "Something went wrong. Please try again." — i.e., every catalog code has a specific user-friendly mapping.

**Validates: Requirements 6.1, 11.2**

### Property 5: Unknown error code default message

*For any* string that is NOT present in the known error code catalog, `ErrorMapper.mapCode` SHALL return exactly "Something went wrong. Please try again."

**Validates: Requirements 6.2**

### Property 6: Retry count for transient failures

*For any* GET request that fails with a transient error (timeout, connection reset, or HTTP 503), the `RetryHandler` SHALL attempt the request a total of 4 times (1 original + 3 retries) before propagating the failure.

**Validates: Requirements 8.1**

### Property 7: Exponential backoff delay calculation

*For any* retry attempt number N in {0, 1, 2}, the computed delay before the Nth retry SHALL be `2^N * 1000` milliseconds (i.e., 1000ms, 2000ms, 4000ms).

**Validates: Requirements 8.2**

### Property 8: No retry on non-retryable status codes

*For any* HTTP status code in the range 400–499 that is NOT 408 (Request Timeout) or 429 (Too Many Requests), the `RetryHandler` SHALL NOT retry the request, and the error SHALL be propagated immediately.

**Validates: Requirements 8.3**

### Property 9: ErrorResponse serialization round-trip

*For any* `ErrorResponseDto` with arbitrary non-empty `error` and `code` strings, serializing to JSON via `kotlinx.serialization` and deserializing back SHALL produce an object equal to the original.

**Validates: Requirements 12.1**

## Error Handling

### Backend Error Handling

All errors flow through the `GlobalExceptionHandler`. The handler:

1. Catches domain exceptions → maps to specific HTTP status + error code (WARN log)
2. Catches Spring validation exceptions → 400 + VALIDATION_ERROR (WARN log)
3. Catches everything else → 500 + INTERNAL_ERROR with generic message (ERROR log with stack trace)

| Exception | HTTP Status | Error Code | Log Level |
|---|---|---|---|
| `InvalidPhoneException` | 400 | `INVALID_PHONE` | WARN |
| `InvalidOtpException` | 401 | `INVALID_OTP` | WARN |
| `OtpExpiredException` | 401 | `OTP_EXPIRED` | WARN |
| `OtpSendFailedException` | 503 | `OTP_SEND_FAILED` | ERROR |
| `InvalidGoogleTokenException` | 401 | `INVALID_GOOGLE_TOKEN` | WARN |
| `InvalidRefreshTokenException` | 401 | `INVALID_REFRESH_TOKEN` | WARN |
| `ArtistNotFoundException` | 404 | `ARTIST_NOT_FOUND` | WARN |
| `DuplicateArtistEmailException` | 409 | `DUPLICATE_ARTIST_EMAIL` | WARN |
| `InvalidArtistCredentialsException` | 401 | `INVALID_ARTIST_CREDENTIALS` | WARN |
| `InvalidArtistRefreshTokenException` | 401 | `INVALID_ARTIST_REFRESH_TOKEN` | WARN |
| `BookingNotFoundException` | 404 | `BOOKING_NOT_FOUND` | WARN |
| `InvalidStatusTransitionException` | 400 | `INVALID_STATUS_TRANSITION` | WARN |
| `PaymentVerificationException` | 400 | `PAYMENT_VERIFICATION_FAILED` | WARN |
| `RefundFailedException` | 500 | `REFUND_FAILED` | ERROR |
| `InvalidBookingRequestException` | 400 | `INVALID_BOOKING_REQUEST` | WARN |
| `CardOrderNotFoundException` | 404 | `CARD_ORDER_NOT_FOUND` | WARN |
| `DuplicateSampleOrderException` | 409 | `DUPLICATE_SAMPLE_ORDER` | WARN |
| `InvalidOrderQuantityException` | 400 | `INVALID_ORDER_QUANTITY` | WARN |
| `InvalidOrderStatusTransitionException` | 400 | `INVALID_ORDER_STATUS_TRANSITION` | WARN |
| `ReviewNotEligibleException` | 403 | `REVIEW_NOT_ELIGIBLE` | WARN |
| `DuplicateReviewException` | 409 | `DUPLICATE_REVIEW` | WARN |
| `InvalidRatingException` | 400 | `INVALID_RATING` | WARN |
| `MaxUploadSizeExceededException` | 400 | `FILE_TOO_LARGE` | WARN |
| `MethodArgumentNotValidException` | 400 | `VALIDATION_ERROR` | WARN |
| `HttpMessageNotReadableException` | 400 | `MALFORMED_REQUEST` | WARN |
| Any other `Exception` | 500 | `INTERNAL_ERROR` | ERROR |

### Frontend Error Handling

The frontend error handling chain operates in layers:

1. **Network layer** (`ApiClient`):
   - Ktor `HttpTimeout` plugin throws timeout-specific exceptions
   - Retry plugin retries transient failures (503, timeout, connection reset) with exponential backoff
   - Auth interceptor handles 401 → token refresh → retry (existing behavior)
   - On 4xx/5xx responses, parses `ErrorResponseDto` from body and throws `ApiException(code, message, status)`

2. **Repository layer**:
   - Wraps API calls in `try/catch`
   - Catches `ApiException` → uses `ErrorMapper.mapCode(e.errorCode)` for user-friendly message
   - Catches network exceptions → uses `ErrorMapper.mapException(e)` for timeout/connection messages
   - Checks `ConnectivityMonitor.isOnline` → returns offline message if device is disconnected
   - Returns `Result.failure(Exception(userFriendlyMessage))`
   - Calls `CrashlyticsReporter.logException(e)` for non-fatal error tracking

3. **ViewModel layer**:
   - Receives `Result.failure` → sets `UiState.Error(message)`
   - Logs breadcrumb via `CrashlyticsReporter.log("Loading $endpoint failed")`

4. **UI layer**:
   - `ErrorStateView` composable displays the error message with optional retry button
   - Retry button calls `ViewModel.retry()` which re-triggers the data load

### Unhandled Exception Safety Net

- **Android**: Custom `Thread.UncaughtExceptionHandler` logs to Crashlytics before delegating to the default handler
- **Coroutines**: Global `CoroutineExceptionHandler` logs to Crashlytics
- **iOS**: Firebase Crashlytics SDK automatically captures unhandled NSExceptions

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` module for the backend (JVM). For the frontend (KMP common), Kotest property testing is also used since it supports multiplatform.

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each test is tagged with a comment referencing the design property:
```
// Feature: error-handling-crash-reporting, Property {N}: {property_text}
```

Property tests to implement (one test per property):

1. **Error response structure** (Property 1): Generate random domain exception instances (randomly pick from all known exception classes with random message strings). Pass each through the handler. Assert the response body deserializes to `ErrorResponse` with non-empty `error` and `code` matching `^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$`.

2. **Exception-to-status-code mapping** (Property 2): For each exception type in the `ErrorCode` enum, generate random message strings, throw the exception through the handler, and verify the HTTP status matches `ErrorCode.httpStatus` and the response `code` matches the enum name.

3. **No stack trace leakage** (Property 3): Generate random `RuntimeException` instances with random messages (including messages containing "at ", ".kt:", class names). Pass through the catch-all handler. Assert the response `error` field does not contain stack trace patterns and status is 500.

4. **Known error code mapping completeness** (Property 4): For each error code string in the catalog, call `ErrorMapper.mapCode(code)` and assert the result is NOT the default message.

5. **Unknown error code default** (Property 5): Generate random strings (using Kotest's `Arb.string()`) that are not in the known code set. Call `ErrorMapper.mapCode(code)` and assert the result equals the default message.

6. **Retry count** (Property 6): Generate random transient error types (timeout, connection reset, 503). Configure a mock HTTP client that always fails with the generated error. Execute a GET request and count the total attempts. Assert exactly 4 attempts (1 + 3 retries).

7. **Exponential backoff** (Property 7): For retry attempt numbers 0, 1, 2, compute the delay and assert it equals `2^N * 1000` ms.

8. **No retry on non-retryable codes** (Property 8): Generate random HTTP status codes in 400–499 excluding 408 and 429. Configure a mock that returns the generated status. Execute a request and assert exactly 1 attempt (no retries).

9. **Serialization round-trip** (Property 9): Generate random `ErrorResponseDto` instances with `Arb.string()` for both fields. Serialize to JSON, deserialize back, assert equality.

### Unit Testing

Unit tests complement property tests for specific examples, edge cases, and integration points:

**Backend:**
- `MethodArgumentNotValidException` handler returns 400/VALIDATION_ERROR with field names in message
- `HttpMessageNotReadableException` handler returns 400/MALFORMED_REQUEST
- `MaxUploadSizeExceededException` handler returns 400/FILE_TOO_LARGE
- 500-level exceptions are logged at ERROR with stack trace; 4xx at WARN without stack trace
- `RequestLoggingFilter` logs method, URI, status, duration when enabled
- `RequestLoggingFilter` redacts Authorization header value
- `RequestLoggingFilter` does not log when disabled
- Logback dev profile produces human-readable output; prod profile produces JSON

**Frontend:**
- `ErrorMapper.mapException` returns timeout message for `SocketTimeoutException`
- `ErrorMapper.mapException` returns connection message for `ConnectException`
- `ApiClient` throws `ApiException` with parsed error code on 4xx/5xx responses
- Retry handler does NOT retry POST requests (idempotency guard)
- Retry handler propagates the last failure after exhausting retries
- `ErrorStateView` renders icon, message, and retry button
- `ErrorStateView` hides retry button when `onRetry` is null
- `ConnectivityMonitor` emits `false` when offline
- `CrashlyticsReporter.logException` is called in ViewModel error paths

### Test Organization

```
Backend:
  application/src/test/kotlin/com/occasi/application/
    controller/GlobalExceptionHandlerPropertyTest.kt  — Properties 1, 2, 3
    controller/GlobalExceptionHandlerTest.kt          — Edge cases (validation, malformed, file size)
    filter/RequestLoggingFilterTest.kt                — Integration tests for request logging
    config/LogbackConfigTest.kt                       — Smoke tests for logback profiles

Frontend:
  Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/
    data/error/ErrorMapperPropertyTest.kt             — Properties 4, 5
    data/remote/ErrorResponseDtoPropertyTest.kt       — Property 9
    data/remote/RetryHandlerPropertyTest.kt           — Properties 6, 7, 8
    data/remote/ApiClientTest.kt                      — Unit tests for timeout, error parsing
    presentation/components/ErrorStateViewTest.kt     — UI component tests
```

