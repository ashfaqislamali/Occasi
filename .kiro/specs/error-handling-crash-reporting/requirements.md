# Requirements Document

## Introduction

This feature establishes comprehensive error handling, structured logging, and crash reporting across the Occasi marketplace. The backend gains a unified error response format, structured logging with SLF4J/Logback, and a catch-all exception handler that prevents stack traces from leaking to clients. The frontend gains Firebase Crashlytics integration for crash reporting, a network resilience layer with timeouts and retry logic, offline detection, user-friendly error message mapping, and reusable error UI components. Together these changes ensure that every failure — expected or unexpected — is handled gracefully, logged for debugging, and presented to the user in a clear, actionable way.

## Glossary

- **Global_Exception_Handler**: The Spring Boot `@RestControllerAdvice` component that intercepts all unhandled exceptions thrown by controllers and converts them into structured JSON error responses.
- **Error_Response**: The standardized JSON object returned by the backend for all error conditions, containing `error` (human-readable message) and `code` (machine-readable error code).
- **Structured_Logger**: The SLF4J/Logback logging subsystem that is already bundled with Spring Boot. SLF4J is the logging API (the `logger.info(...)` calls already used in `BookingService`, `CardOrderService`, etc.), and Logback is the implementation that formats and outputs the log entries. This requirement configures Logback via `logback-spring.xml` — a standard Spring Boot configuration file placed in `src/main/resources/` — to produce consistent, context-rich log output.
- **Request_Logger**: A Spring Boot filter that logs incoming HTTP request details and outgoing response details for debugging purposes, configurable per environment.
- **Crashlytics_Reporter**: The Firebase Crashlytics integration on the frontend that captures unhandled exceptions and manually logged errors, sending crash reports to the Firebase console.
- **Error_Mapper**: A frontend component that translates backend error codes and HTTP status codes into user-friendly, localized display messages.
- **Network_Client**: The Ktor `HttpClient` instance configured in `ApiClient` that handles all HTTP communication between the frontend and backend.
- **Retry_Handler**: A frontend component that automatically retries failed network requests for transient failures using exponential backoff.
- **Connectivity_Monitor**: A frontend component that observes device network connectivity state and reports online/offline status.
- **Error_State_Composable**: A reusable Jetpack Compose UI component that displays error messages with an optional retry button, used consistently across all screens.

## Requirements

### Requirement 1: Consistent Backend Error Response Format

**User Story:** As a frontend developer, I want all backend error responses to follow a consistent JSON structure, so that I can parse and handle errors uniformly across the app.

#### Acceptance Criteria

1. THE Global_Exception_Handler SHALL return all error responses in the format `{"error": "<message>", "code": "<ERROR_CODE>"}`.
2. WHEN a known domain exception is thrown, THE Global_Exception_Handler SHALL map the exception to the appropriate HTTP status code (400, 401, 403, 404, 409, 500, 503).
3. WHEN an unknown or uncaught exception is thrown, THE Global_Exception_Handler SHALL return HTTP 500 with error code `INTERNAL_ERROR` and a generic message that does not contain stack trace details.
4. THE Error_Response `code` field SHALL use UPPER_SNAKE_CASE strings that uniquely identify the error category (e.g., `BOOKING_NOT_FOUND`, `INVALID_STATUS_TRANSITION`, `VALIDATION_ERROR`).
5. WHEN a Spring `MethodArgumentNotValidException` is thrown, THE Global_Exception_Handler SHALL return HTTP 400 with error code `VALIDATION_ERROR` and a message listing the invalid fields.
6. WHEN a Spring `HttpMessageNotReadableException` is thrown, THE Global_Exception_Handler SHALL return HTTP 400 with error code `MALFORMED_REQUEST` and a message indicating the request body could not be parsed.
7. WHEN a `MaxUploadSizeExceededException` is thrown, THE Global_Exception_Handler SHALL return HTTP 400 with error code `FILE_TOO_LARGE` and a message stating the size limit.

### Requirement 2: Structured Backend Logging

**User Story:** As a backend developer, I want structured logging with contextual information, so that I can efficiently diagnose issues in production.

#### Acceptance Criteria

1. THE Structured_Logger SHALL output log entries containing timestamp, log level, thread name, logger name, and message for every log statement.
2. WHEN an error-level log is written, THE Structured_Logger SHALL include the full exception stack trace in the log output.
3. WHEN the Global_Exception_Handler catches an exception with HTTP status 500, THE Structured_Logger SHALL log the exception at ERROR level with the request URI, HTTP method, and exception message.
4. WHEN the Global_Exception_Handler catches an exception with HTTP status 4xx, THE Structured_Logger SHALL log the exception at WARN level with the request URI and error code.
5. THE Structured_Logger SHALL use a Logback configuration file (`logback-spring.xml`) that defines separate appender patterns for development (human-readable) and production (JSON-structured) profiles.

### Requirement 3: Request/Response Logging

**User Story:** As a backend developer, I want configurable request/response logging, so that I can trace API calls during development without impacting production performance.

#### Acceptance Criteria

1. WHEN the `logging.http.enabled` property is set to `true`, THE Request_Logger SHALL log the HTTP method, request URI, query parameters, and response status code for every request.
2. WHEN the `logging.http.include-headers` property is set to `true`, THE Request_Logger SHALL include request headers in the log output, excluding the `Authorization` header value.
3. WHEN the `logging.http.enabled` property is set to `false`, THE Request_Logger SHALL not log request or response details.
4. THE Request_Logger SHALL log request processing time in milliseconds for every logged request.
5. WHILE the application is running with the `dev` Spring profile, THE Request_Logger SHALL default `logging.http.enabled` to `true`.
6. WHILE the application is running with the `prod` Spring profile, THE Request_Logger SHALL default `logging.http.enabled` to `false`.

### Requirement 4: Firebase Crashlytics Integration

**User Story:** As a product owner, I want automatic crash reporting, so that I can monitor app stability and prioritize bug fixes based on real crash data.

#### Acceptance Criteria

1. THE Crashlytics_Reporter SHALL automatically capture and report all unhandled exceptions that cause the app to crash on both Android and iOS platforms.
2. WHEN a caught exception occurs in a ViewModel or repository, THE Crashlytics_Reporter SHALL provide a `logException` function to manually record non-fatal errors.
3. THE Crashlytics_Reporter SHALL attach the current user identifier (user ID) to crash reports when the user is authenticated.
4. THE Crashlytics_Reporter SHALL be implemented using KMP `expect`/`actual` declarations, with platform-specific Firebase Crashlytics SDK calls on Android and iOS.
5. WHEN the app launches, THE Crashlytics_Reporter SHALL initialize Firebase Crashlytics during the application startup sequence.
6. THE Crashlytics_Reporter SHALL provide a `log` function to record breadcrumb messages that appear in crash report timelines.

### Requirement 5: Global Frontend Error Handler

**User Story:** As a user, I want the app to handle unexpected errors gracefully instead of crashing, so that I can continue using the app.

#### Acceptance Criteria

1. WHEN an unhandled exception occurs on the Android platform, THE Crashlytics_Reporter SHALL capture the exception via a custom `Thread.UncaughtExceptionHandler` before the default crash behavior.
2. WHEN an unhandled exception occurs in a coroutine scope, THE Crashlytics_Reporter SHALL capture the exception via a `CoroutineExceptionHandler` installed at the application level.
3. WHEN a ViewModel catches an exception during a network call, THE Crashlytics_Reporter SHALL log the exception as a non-fatal error with the endpoint name as context.

### Requirement 6: User-Friendly Error Messages

**User Story:** As a user, I want to see clear, helpful error messages instead of technical jargon, so that I understand what went wrong and what to do next.

#### Acceptance Criteria

1. WHEN the backend returns an Error_Response with a known `code` field, THE Error_Mapper SHALL map the code to a predefined user-friendly message.
2. WHEN the backend returns an Error_Response with an unknown `code` field, THE Error_Mapper SHALL display a default message: "Something went wrong. Please try again."
3. WHEN a network timeout occurs, THE Error_Mapper SHALL display: "The request timed out. Please check your connection and try again."
4. WHEN a connection refused or host unreachable error occurs, THE Error_Mapper SHALL display: "Unable to reach the server. Please try again later."
5. THE Error_Mapper SHALL be a standalone object in the data layer so that all repositories use the same mapping logic.

### Requirement 7: Network Timeout Configuration

**User Story:** As a user, I want network requests to fail promptly when the server is unresponsive, so that I am not left waiting indefinitely.

#### Acceptance Criteria

1. THE Network_Client SHALL configure a connect timeout of 15 seconds.
2. THE Network_Client SHALL configure a request (overall) timeout of 30 seconds.
3. THE Network_Client SHALL configure a socket (read/write) timeout of 20 seconds.
4. WHEN a timeout is exceeded, THE Network_Client SHALL throw a timeout-specific exception that the Error_Mapper can distinguish from other network errors.

### Requirement 8: Retry Logic for Transient Failures

**User Story:** As a user, I want the app to automatically retry failed requests caused by temporary network issues, so that I do not have to manually retry.

#### Acceptance Criteria

1. WHEN a network request fails with a transient error (timeout, connection reset, HTTP 503), THE Retry_Handler SHALL retry the request up to 3 times.
2. THE Retry_Handler SHALL use exponential backoff with a base delay of 1 second (1s, 2s, 4s).
3. THE Retry_Handler SHALL not retry requests that fail with HTTP 4xx client errors (except 408 and 429).
4. THE Retry_Handler SHALL not retry POST requests that are not idempotent, to avoid duplicate side effects.
5. WHEN all retry attempts are exhausted, THE Retry_Handler SHALL propagate the last failure to the caller.
6. THE Retry_Handler SHALL be installed as a Ktor `HttpClient` plugin so that retry logic applies transparently to all requests.

### Requirement 9: Offline Detection

**User Story:** As a user, I want to see a clear "No internet connection" message when my device is offline, so that I know why the app is not loading data.

#### Acceptance Criteria

1. THE Connectivity_Monitor SHALL observe the device network state using platform-specific APIs (Android `ConnectivityManager`, iOS `NWPathMonitor`).
2. THE Connectivity_Monitor SHALL be implemented using KMP `expect`/`actual` declarations.
3. THE Connectivity_Monitor SHALL expose a `StateFlow<Boolean>` indicating whether the device currently has network connectivity.
4. WHEN the device transitions from online to offline, THE Connectivity_Monitor SHALL emit `false` within 2 seconds of the connectivity change.
5. WHEN the device is offline and a user initiates a network request, THE Error_Mapper SHALL display: "No internet connection. Please check your network settings."

### Requirement 10: Reusable Error State Composable

**User Story:** As a developer, I want a reusable error UI component, so that all screens display errors consistently and users always have a way to retry.

#### Acceptance Criteria

1. THE Error_State_Composable SHALL display an error icon, an error message text, and a "Retry" button.
2. THE Error_State_Composable SHALL accept parameters for the error message string and an `onRetry` callback function.
3. WHEN the user taps the "Retry" button, THE Error_State_Composable SHALL invoke the `onRetry` callback.
4. THE Error_State_Composable SHALL be used by all screens that currently display error states (henna artists list, henna designs list, invitation cards list, booking detail, card order detail, artist dashboard).
5. THE Error_State_Composable SHALL follow Material 3 design guidelines and use the app theme colors.
6. WHERE a screen has no retry action available, THE Error_State_Composable SHALL hide the "Retry" button.

### Requirement 11: Backend Error Code Catalog

**User Story:** As a frontend developer, I want a well-defined catalog of backend error codes, so that I can handle each error scenario specifically.

#### Acceptance Criteria

1. THE Global_Exception_Handler SHALL define the following error codes mapped to existing domain exceptions:
   - `INVALID_PHONE` for `InvalidPhoneException` (HTTP 400)
   - `INVALID_OTP` for `InvalidOtpException` (HTTP 401)
   - `OTP_EXPIRED` for `OtpExpiredException` (HTTP 401)
   - `OTP_SEND_FAILED` for `OtpSendFailedException` (HTTP 503)
   - `INVALID_GOOGLE_TOKEN` for `InvalidGoogleTokenException` (HTTP 401)
   - `INVALID_REFRESH_TOKEN` for `InvalidRefreshTokenException` (HTTP 401)
   - `ARTIST_NOT_FOUND` for `ArtistNotFoundException` (HTTP 404)
   - `DUPLICATE_ARTIST_EMAIL` for `DuplicateArtistEmailException` (HTTP 409)
   - `INVALID_ARTIST_CREDENTIALS` for `InvalidArtistCredentialsException` (HTTP 401)
   - `INVALID_ARTIST_REFRESH_TOKEN` for `InvalidArtistRefreshTokenException` (HTTP 401)
   - `BOOKING_NOT_FOUND` for `BookingNotFoundException` (HTTP 404)
   - `INVALID_STATUS_TRANSITION` for `InvalidStatusTransitionException` (HTTP 400)
   - `PAYMENT_VERIFICATION_FAILED` for `PaymentVerificationException` (HTTP 400)
   - `REFUND_FAILED` for `RefundFailedException` (HTTP 500)
   - `INVALID_BOOKING_REQUEST` for `InvalidBookingRequestException` (HTTP 400)
   - `CARD_ORDER_NOT_FOUND` for `CardOrderNotFoundException` (HTTP 404)
   - `DUPLICATE_SAMPLE_ORDER` for `DuplicateSampleOrderException` (HTTP 409)
   - `INVALID_ORDER_QUANTITY` for `InvalidOrderQuantityException` (HTTP 400)
   - `INVALID_ORDER_STATUS_TRANSITION` for `InvalidOrderStatusTransitionException` (HTTP 400)
   - `REVIEW_NOT_ELIGIBLE` for `ReviewNotEligibleException` (HTTP 403)
   - `DUPLICATE_REVIEW` for `DuplicateReviewException` (HTTP 409)
   - `INVALID_RATING` for `InvalidRatingException` (HTTP 400)
   - `FILE_TOO_LARGE` for `MaxUploadSizeExceededException` (HTTP 400)
   - `INTERNAL_ERROR` for all unhandled exceptions (HTTP 500)
2. THE Error_Mapper on the frontend SHALL contain a mapping entry for each error code listed above.

### Requirement 12: Error Response Serialization Round-Trip

**User Story:** As a developer, I want the error response format to serialize and deserialize correctly, so that the frontend can reliably parse all backend error responses.

#### Acceptance Criteria

1. FOR ALL valid Error_Response objects, serializing to JSON and deserializing back SHALL produce an equivalent object (round-trip property).
2. THE frontend Error_Response DTO SHALL use `kotlinx.serialization` and match the backend JSON field names exactly (`error`, `code`).
