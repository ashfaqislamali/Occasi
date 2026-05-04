# Implementation Plan: Error Handling & Crash Reporting

## Overview

This plan implements three layers of resilience across the Occasi marketplace: (1) a unified backend error response format with structured logging, (2) frontend network resilience with timeouts, retry, and offline detection, and (3) Firebase Crashlytics integration for crash reporting. Tasks are ordered so each step builds on the previous — backend error format first, then frontend parsing, then resilience layers, then observability, and finally UI integration.

## Tasks

- [x] 1. Backend error response format and exception handler refactor
  - [x] 1.1 Create the `ErrorResponse` DTO and `ErrorCode` enum
    - Create `application/src/main/kotlin/com/occasi/application/dto/ErrorResponse.kt` with `error: String` and `code: String` fields
    - Create `application/src/main/kotlin/com/occasi/application/exception/ErrorCode.kt` enum with all 25 error codes and their `HttpStatus` mappings (INVALID_PHONE, INVALID_OTP, OTP_EXPIRED, OTP_SEND_FAILED, INVALID_GOOGLE_TOKEN, INVALID_REFRESH_TOKEN, ARTIST_NOT_FOUND, DUPLICATE_ARTIST_EMAIL, INVALID_ARTIST_CREDENTIALS, INVALID_ARTIST_REFRESH_TOKEN, BOOKING_NOT_FOUND, INVALID_STATUS_TRANSITION, PAYMENT_VERIFICATION_FAILED, REFUND_FAILED, INVALID_BOOKING_REQUEST, CARD_ORDER_NOT_FOUND, DUPLICATE_SAMPLE_ORDER, INVALID_ORDER_QUANTITY, INVALID_ORDER_STATUS_TRANSITION, REVIEW_NOT_ELIGIBLE, DUPLICATE_REVIEW, INVALID_RATING, FILE_TOO_LARGE, VALIDATION_ERROR, MALFORMED_REQUEST, INTERNAL_ERROR)
    - _Requirements: 1.1, 1.4, 11.1_

  - [x] 1.2 Refactor `GlobalExceptionHandler` to return `ErrorResponse` with structured logging
    - Update `application/src/main/kotlin/com/occasi/application/controller/GlobalExceptionHandler.kt`
    - Change all handler return types from `ResponseEntity<MessageResponse>` to `ResponseEntity<ErrorResponse>`
    - Add `HttpServletRequest` parameter to each handler for URI logging
    - Add SLF4J logger; log at WARN for 4xx, ERROR for 5xx (with stack trace)
    - Add handler for `MethodArgumentNotValidException` → 400 / VALIDATION_ERROR with field names
    - Add handler for `HttpMessageNotReadableException` → 400 / MALFORMED_REQUEST
    - Update `MaxUploadSizeExceededException` handler to return `ErrorResponse` with code `FILE_TOO_LARGE`
    - Replace the `RuntimeException` catch-all with a general `Exception` catch-all that returns `INTERNAL_ERROR` with a generic message (no stack trace in response body)
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 2.2, 2.3, 2.4, 11.1_

  - [x] 1.3 Write property tests for `GlobalExceptionHandler`
    - Create `application/src/test/kotlin/com/occasi/application/controller/GlobalExceptionHandlerPropertyTest.kt`
    - **Property 1: Error response structure and code format** — Generate random domain exceptions, pass through handler, assert response has non-empty `error` and `code` matching `^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$`
    - **Property 2: Exception-to-status-code mapping** — For each ErrorCode enum entry, generate random messages, verify HTTP status matches and response code matches enum name
    - **Property 3: No stack trace leakage in catch-all handler** — Generate random RuntimeExceptions, pass through catch-all, assert response `error` does not contain stack trace patterns and status is 500
    - **Validates: Requirements 1.1, 1.2, 1.3, 1.4, 11.1**

  - [x] 1.4 Write unit tests for `GlobalExceptionHandler` edge cases
    - Create `application/src/test/kotlin/com/occasi/application/controller/GlobalExceptionHandlerTest.kt`
    - Test `MethodArgumentNotValidException` returns 400/VALIDATION_ERROR with field names
    - Test `HttpMessageNotReadableException` returns 400/MALFORMED_REQUEST
    - Test `MaxUploadSizeExceededException` returns 400/FILE_TOO_LARGE
    - Test 500-level exceptions logged at ERROR with stack trace; 4xx at WARN without
    - _Requirements: 1.5, 1.6, 1.7, 2.2, 2.3, 2.4_

- [x] 2. Backend structured logging and request logging
  - [x] 2.1 Create Logback configuration with dev/prod profiles
    - Create `application/src/main/resources/logback-spring.xml`
    - `dev` profile: human-readable pattern `%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n`
    - `prod` profile: JSON-structured output with timestamp, level, thread, logger, message, exception fields
    - _Requirements: 2.1, 2.2, 2.5_

  - [x] 2.2 Create `RequestLoggingFilter` with configurable properties
    - Create `application/src/main/kotlin/com/occasi/application/config/RequestLoggingFilter.kt`
    - Implement as `OncePerRequestFilter` with `@ConditionalOnProperty(name = ["logging.http.enabled"], havingValue = "true")`
    - Log HTTP method, request URI, query parameters, response status, and duration in milliseconds
    - When `logging.http.include-headers` is true, log headers but redact `Authorization` header value
    - Add `logging.http.enabled=true` and `logging.http.include-headers=false` to `application/src/main/resources/application.properties`
    - Create `application/src/main/resources/application-dev.properties` with `logging.http.enabled=true`
    - Create `application/src/main/resources/application-prod.properties` with `logging.http.enabled=false`
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_

  - [x] 2.3 Write unit tests for `RequestLoggingFilter`
    - Create `application/src/test/kotlin/com/occasi/application/config/RequestLoggingFilterTest.kt`
    - Test filter logs method, URI, status, duration when enabled
    - Test filter redacts Authorization header value
    - Test filter does not log when disabled (bean not created)
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

- [x] 3. Checkpoint — Backend verification
  - Ensure all backend tests pass, ask the user if questions arise.

- [x] 4. Frontend error response DTO and error mapping
  - [x] 4.1 Create `ErrorResponseDto` and `ApiException`
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/ErrorResponseDto.kt` — `@Serializable data class` with `error: String` and `code: String`
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/ApiException.kt` — custom exception with `errorCode: String`, `errorMessage: String`, `httpStatus: Int`
    - _Requirements: 12.2_

  - [x] 4.2 Create `ErrorMapper` object
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/error/ErrorMapper.kt`
    - Add `mapCode(code: String): String` with mappings for all 25 error codes from the catalog
    - Add `mapException(exception: Throwable): String` for timeout, connection, and generic exceptions
    - Default message: "Something went wrong. Please try again."
    - Timeout message: "The request timed out. Please check your connection and try again."
    - Connection message: "Unable to reach the server. Please try again later."
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

  - [x] 4.3 Write property tests for `ErrorMapper`
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/error/ErrorMapperPropertyTest.kt`
    - **Property 4: Known error code mapping completeness** — For each catalog code, assert `mapCode` returns a message that is NOT the default
    - **Property 5: Unknown error code default message** — Generate random strings not in the catalog, assert `mapCode` returns exactly "Something went wrong. Please try again."
    - **Validates: Requirements 6.1, 6.2, 11.2**

  - [x] 4.4 Write property test for `ErrorResponseDto` serialization round-trip
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/remote/ErrorResponseDtoPropertyTest.kt`
    - **Property 9: ErrorResponse serialization round-trip** — Generate random `ErrorResponseDto` instances, serialize to JSON, deserialize back, assert equality
    - **Validates: Requirements 12.1**

- [x] 5. Frontend network resilience — timeouts, retry, and error parsing in `ApiClient`
  - [x] 5.1 Add timeout configuration to `ApiClient`
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/ApiClient.kt`
    - Install `HttpTimeout` plugin: connect 15s, request 30s, socket 20s
    - Add `ktor-client-core` dependency if not already present (HttpTimeout is part of ktor-client-core)
    - _Requirements: 7.1, 7.2, 7.3, 7.4_

  - [x] 5.2 Add retry logic with exponential backoff to `ApiClient`
    - Extend the existing `HttpSend` intercept block in `ApiClient` to wrap calls with retry logic
    - Retry up to 3 times on transient failures: timeout exceptions, connection reset, HTTP 503, 408, 429
    - Exponential backoff: 1s, 2s, 4s (base delay 1000ms, multiplied by 2^attempt)
    - Do NOT retry POST requests (idempotency guard)
    - Do NOT retry 4xx errors except 408 and 429
    - Propagate the last failure after all retries exhausted
    - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6_

  - [x] 5.3 Add error response parsing to `ApiClient`
    - On 4xx/5xx responses, parse the response body as `ErrorResponseDto`
    - Throw `ApiException(errorCode, errorMessage, httpStatus)` with the parsed values
    - Fall back to generic `ApiException("UNKNOWN", statusDescription, statusCode)` if body parsing fails
    - _Requirements: 1.1, 6.1_

  - [x] 5.4 Write property tests for retry logic
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/remote/RetryHandlerPropertyTest.kt`
    - **Property 6: Retry count for transient failures** — Generate random transient error types, mock client that always fails, assert exactly 4 total attempts
    - **Property 7: Exponential backoff delay calculation** — For retry attempts 0, 1, 2, assert delay equals 2^N * 1000 ms
    - **Property 8: No retry on non-retryable status codes** — Generate random 400–499 codes excluding 408/429, assert exactly 1 attempt
    - **Validates: Requirements 8.1, 8.2, 8.3**

  - [x] 5.5 Write unit tests for `ApiClient` error handling
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/remote/ApiClientTest.kt`
    - Test `ApiClient` throws `ApiException` with parsed error code on 4xx/5xx
    - Test retry handler does NOT retry POST requests
    - Test retry handler propagates last failure after exhausting retries
    - _Requirements: 7.4, 8.4, 8.5_

- [x] 6. Checkpoint — Frontend network layer verification
  - Ensure all frontend tests pass, ask the user if questions arise.

- [x] 7. Firebase Crashlytics integration
  - [x] 7.1 Create `CrashlyticsReporter` expect/actual declarations
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/platform/CrashlyticsReporter.kt` — `expect object` with `initialize()`, `setUserId(userId: String)`, `logException(throwable: Throwable)`, `log(message: String)`
    - Create `Occasi/composeApp/src/androidMain/kotlin/org/occasi/project/platform/CrashlyticsReporter.kt` — `actual object` using `FirebaseCrashlytics.getInstance()`
    - Create `Occasi/composeApp/src/iosMain/kotlin/org/occasi/project/platform/CrashlyticsReporter.kt` — `actual object` using `FIRCrashlytics.crashlytics()`
    - Add Firebase Crashlytics dependencies to `Occasi/composeApp/build.gradle.kts` for androidMain (`com.google.firebase:firebase-crashlytics-ktx`, `firebase-bom`)
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6_

  - [x] 7.2 Create `ConnectivityMonitor` expect/actual declarations
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/platform/ConnectivityMonitor.kt` — `expect class` with `val isOnline: StateFlow<Boolean>`
    - Create `Occasi/composeApp/src/androidMain/kotlin/org/occasi/project/platform/ConnectivityMonitor.kt` — `actual class` using `ConnectivityManager` + `NetworkCallback`
    - Create `Occasi/composeApp/src/iosMain/kotlin/org/occasi/project/platform/ConnectivityMonitor.kt` — `actual class` using `NWPathMonitor`
    - Register `ConnectivityMonitor` as a singleton in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/di/AppModule.kt`
    - _Requirements: 9.1, 9.2, 9.3, 9.4_

  - [x] 7.3 Set up global uncaught exception handlers
    - Create a `CoroutineExceptionHandler` at the application level that calls `CrashlyticsReporter.logException(throwable)`
    - On Android, install a custom `Thread.UncaughtExceptionHandler` that logs to Crashlytics before delegating to the default handler
    - Initialize `CrashlyticsReporter` during app startup (Android `Application.onCreate`, iOS `AppDelegate`)
    - _Requirements: 5.1, 5.2_

- [x] 8. Integrate error handling into repository and ViewModel layers
  - [x] 8.1 Update repository layer with error mapping and Crashlytics logging
    - In each repository implementation (e.g., `HennaArtistRepositoryImpl`, `HennaDesignRepositoryImpl`, `InvitationCardsRepositoryImpl`, `BookingRepositoryImpl`, `AuthRepositoryImpl`, `ArtistAuthRepositoryImpl`):
      - Wrap API calls in `try/catch`
      - Catch `ApiException` → use `ErrorMapper.mapCode(e.errorCode)` for user-friendly message
      - Catch network exceptions → use `ErrorMapper.mapException(e)` for timeout/connection messages
      - Check `ConnectivityMonitor.isOnline` → return offline message if disconnected
      - Return `Result.failure(Exception(userFriendlyMessage))`
      - Call `CrashlyticsReporter.logException(e)` for non-fatal error tracking
    - _Requirements: 5.3, 6.1, 6.2, 6.3, 6.4, 9.5_

  - [x] 8.2 Update ViewModels with Crashlytics breadcrumb logging
    - In ViewModels that make network calls, add `CrashlyticsReporter.log("Loading $endpoint failed")` breadcrumbs in error paths
    - Ensure `CrashlyticsReporter.setUserId(userId)` is called after successful authentication
    - _Requirements: 4.3, 5.3_

- [x] 9. Reusable error UI components
  - [x] 9.1 Create `ErrorStateView` composable
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/ErrorStateView.kt`
    - Accept `message: String` and `onRetry: (() -> Unit)? = null` parameters
    - Display error icon, message text, and conditional "Retry" button
    - Follow Material 3 design guidelines using app theme colors
    - Hide retry button when `onRetry` is null
    - _Requirements: 10.1, 10.2, 10.3, 10.5, 10.6_

  - [x] 9.2 Replace inline error UI with `ErrorStateView` across all screens
    - Update henna artists list screen, henna designs list screen, invitation cards list screen, booking detail screen, card order detail screen, and artist dashboard screen
    - Replace inline error `Text` + `Button` blocks with `ErrorStateView(message, onRetry = { viewModel.retry() })`
    - _Requirements: 10.4_

  - [x] 9.3 Write unit tests for `ErrorStateView`
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/presentation/components/ErrorStateViewTest.kt`
    - Test renders icon, message, and retry button
    - Test hides retry button when `onRetry` is null
    - _Requirements: 10.1, 10.6_

- [x] 10. Final checkpoint — Full integration verification
  - Ensure all backend and frontend tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation after backend and frontend phases
- Property tests validate universal correctness properties from the design document (Properties 1–9)
- Unit tests validate specific examples, edge cases, and integration points
- The existing `MessageResponse` DTO is preserved for success responses — only error paths switch to `ErrorResponse`
- Firebase Crashlytics iOS SDK setup (CocoaPods/SPM + GoogleService-Info.plist) is assumed to be configured in the Xcode project
