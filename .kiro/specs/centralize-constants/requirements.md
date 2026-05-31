# Requirements Document

## Introduction

This feature eliminates all tech debt related to hardcoded strings and repetitive code patterns across the Occasi application (both KMP frontend and Spring Boot backend). Every API endpoint path, every error message, every success response message, and every user-facing UI string will be centralized into type-safe constants. Repetitive boilerplate patterns (connectivity checks, try/catch error handling, inconsistent API call styles) will be extracted into reusable utilities. The goal is zero remaining inline string literals for paths and messages, and zero duplicated error-handling boilerplate.

## Glossary

- **KMP_App**: The Kotlin Multiplatform Compose frontend application located at `composeApp/`
- **Backend_App**: The Spring Boot Kotlin backend application located at `Occasi-Backend/application/`
- **Api_Endpoints**: A Kotlin object in the KMP project that serves as the single source of truth for all API endpoint path constants, organized by domain into nested objects
- **Backend_Routes**: A Kotlin object in the Backend_App that serves as the single source of truth for all REST controller route path constants used in RequestMapping annotations
- **App_Messages**: A Kotlin object in the KMP project that holds all user-facing error messages, connectivity messages, and internal state messages as named constant properties
- **Backend_Messages**: A Kotlin object in the Backend_App that holds all error response messages, success response messages, and validation messages as named constant properties
- **UI_Strings**: A Kotlin object in the KMP project that holds all user-facing text rendered in Compose UI screens (labels, titles, descriptions, button text, dialog content, placeholders)
- **Repository_Implementation**: A data-layer class in the KMP project that performs network calls (e.g., UserRepositoryImpl, BookingRepositoryImpl, ArtistAuthRepositoryImpl, HennaArtistRepositoryImpl, HennaDesignRepositoryImpl, InvitationCardsRepositoryImpl, FavouritesRepositoryImpl, TagRepositoryImpl, ImageUploadRepositoryImpl, AuthRepositoryImpl)
- **Safe_Api_Call**: A reusable higher-order function that encapsulates the connectivity check, try/catch, CrashlyticsReporter logging, and ErrorMapper usage currently duplicated across every Repository_Implementation method
- **Safe_Api_Flow**: A reusable higher-order function that encapsulates the cache-first-then-network pattern with connectivity checks, currently duplicated across cached Repository_Implementation methods (HennaArtistRepositoryImpl, HennaDesignRepositoryImpl, InvitationCardsRepositoryImpl, BookingRepositoryImpl)
- **Controller**: A Spring Boot REST controller class that maps HTTP routes to service methods
- **Exception_Handler**: The GlobalExceptionHandler class in the Backend_App that maps exceptions to structured ErrorResponse JSON
- **ApiClient**: The HTTP client wrapper in the KMP project that provides typed get/post/put/patch/delete helper methods

## Requirements

### Requirement 1: Centralize KMP API Endpoint Paths

**User Story:** As a developer, I want all API endpoint paths in the KMP project defined in a single Api_Endpoints object, so that I can update any endpoint path from one location without searching through multiple Repository_Implementation files.

#### Acceptance Criteria

1. THE Api_Endpoints SHALL define every API endpoint path used across all Repository_Implementation classes as a named constant property
2. THE Api_Endpoints SHALL organize endpoint path constants into nested objects grouped by domain: Auth, ArtistAuth, Users, Bookings, HennaArtists, HennaDesigns, Images, Favourites, InvitationCards, Tags
3. WHEN a Repository_Implementation constructs a network request, THE Repository_Implementation SHALL reference the endpoint path from Api_Endpoints instead of using an inline string literal
4. THE Api_Endpoints SHALL provide parameterized functions for endpoint paths that require dynamic segments (e.g., `fun userById(id: Long) = "users/$id"`, `fun bookingById(id: Long) = "bookings/$id"`)
5. WHEN a new API endpoint is added to the project, THE Api_Endpoints SHALL be the only file where the new endpoint path string is defined
6. THE Api_Endpoints SHALL define all endpoint path constants as relative path segments without the BASE_URL prefix (e.g., "auth/send-otp", "bookings", "api/images/upload"), and WHEN a Repository_Implementation constructs a network request, THE Repository_Implementation SHALL pass the Api_Endpoints constant exclusively to apiClient helper methods (get, post, put, patch, delete) rather than invoking apiClient.client directly with BASE_URL string concatenation
7. IF a Repository_Implementation file contains a hardcoded endpoint path string literal that is not sourced from Api_Endpoints, THEN THE build or lint check SHALL flag it as a violation

### Requirement 2: Centralize KMP Error and State Messages

**User Story:** As a developer, I want all error messages and internal state messages in the KMP project defined in a centralized App_Messages object, so that messaging is consistent and any change requires editing only one file.

#### Acceptance Criteria

1. THE App_Messages SHALL define every inline string literal passed to Result.failure() or UploadProgress.Failed() in Repository_Implementation classes as a named constant property, excluding messages already centralized in ErrorMapper
2. THE App_Messages SHALL define the connectivity error message "No internet connection. Please check your network settings." exactly once, replacing the identical string duplicated across all Repository_Implementation classes (AuthRepositoryImpl, ArtistAuthRepositoryImpl, BookingRepositoryImpl, HennaArtistRepositoryImpl, HennaDesignRepositoryImpl, InvitationCardsRepositoryImpl, UserRepositoryImpl, ImageUploadRepositoryImpl)
3. THE App_Messages SHALL define the "No refresh token available" state message currently duplicated in AuthRepositoryImpl and ArtistAuthRepositoryImpl
4. THE App_Messages SHALL define the "Upload failed" fallback message currently hardcoded in ImageUploadRepositoryImpl
5. THE App_Messages SHALL organize messages into semantically named nested objects corresponding to these groups: Connectivity, Auth, Upload, General — where each group is a distinct inner object containing only the constants belonging to that category
6. WHEN a Repository_Implementation or error handler constructs an error message using an inline string literal, THE code SHALL reference the corresponding named constant from App_Messages instead of using the inline string literal
7. THE App_Messages SHALL be a Kotlin singleton object located in the commonMain source set so that it is accessible from all platform targets and all Repository_Implementation classes without additional dependency configuration

### Requirement 3: Centralize KMP UI Strings

**User Story:** As a developer, I want all user-facing text displayed in Compose UI screens defined in a centralized UI_Strings object, so that the app content is easy to maintain and ready for future localization.

#### Acceptance Criteria

1. THE UI_Strings SHALL define all static user-facing text strings used in Compose UI screens as named constant properties, and all parameterized user-facing text (e.g., image counters, countdown timers, interpolated labels) as format functions that accept typed parameters and return a composed String
2. THE UI_Strings SHALL organize strings into nested objects grouped by screen or feature area (Login, Onboarding, ArtistProfile, Booking, Home, Verification, Dialogs)
3. WHEN a Composable function renders user-visible text, THE Composable SHALL reference the constant or call the format function from UI_Strings instead of using an inline string literal or inline string template; strings used solely for programmatic identifiers (log tags, route names, API paths, test tags) are excluded from this requirement
4. THE UI_Strings SHALL define contentDescription strings used for accessibility (e.g., "Email verified", "Phone verified" currently inline in ArtistVerificationScreen)
5. THE UI_Strings SHALL define dialog messages such as "Are you sure you want to logout? You will need to sign in again." currently inline in ArtistProfileScreen
6. WHEN a Composable renders text containing dynamic values (e.g., "3/6 images", "Resend in 45s", "Email: user@example.com"), THE Composable SHALL call a corresponding format function defined in UI_Strings, passing the dynamic values as arguments, rather than concatenating or interpolating strings inline

### Requirement 4: Centralize Backend Error and Response Messages

**User Story:** As a developer, I want all error response messages, success response messages, and validation messages in the Spring Boot backend defined in a single Backend_Messages object, so that responses are consistent and changes require editing only one file.

#### Acceptance Criteria

1. THE Backend_Messages SHALL define every error message string used in Exception_Handler responses as a named constant property (e.g., "Invalid phone number", "OTP has expired", "Artist not found", "Booking not found", "File size exceeds the 5 MB limit")
2. THE Backend_Messages SHALL define every success response message used in Controller MessageResponse values as a named constant property (e.g., "OTP sent", "Phone verified", "Email verified", "Logged out successfully", "Password reset successfully", "If this email is registered, an OTP has been sent")
3. THE Backend_Messages SHALL define every inline error string used in Controller validation logic (e.g., "Maximum portfolio image limit of 6 reached", "No image file provided", "Unsupported image format. Supported formats: JPEG, PNG, WebP", "Name, email, and mobile number are required")
4. THE Backend_Messages SHALL define every validation message used in service-layer require/check blocks and exception constructors (e.g., "Password must be at least 8 characters", "Customer name is required", "Completed bookings cannot be cancelled", "Invalid status transition", "Failed to create payment order. Please try again or choose Pay After Service.")
5. THE Backend_Messages SHALL organize messages as nested Kotlin objects within the top-level Backend_Messages object, with one nested object per group: Auth, Artist, Booking, CardOrder, CardReview, Upload, Validation, General
6. WHEN the Exception_Handler, Controller, or service class uses a user-facing response body message string, THE code SHALL reference it from Backend_Messages instead of using an inline string literal; log messages, error code identifiers (e.g., "INVALID_PHONE"), and internal diagnostic strings are excluded from this requirement
7. WHEN a response message includes dynamic segments (e.g., field names or computed values), THE Backend_Messages SHALL define it as a function accepting the dynamic values as parameters and returning the composed string

### Requirement 5: Centralize Backend API Route Paths

**User Story:** As a developer, I want all REST API route paths in the Spring Boot backend defined in a single Backend_Routes object, so that route definitions are maintained in one place and stay consistent between controllers.

#### Acceptance Criteria

1. THE Backend_Routes SHALL be a Kotlin top-level `object` declaration that defines every route path used in Controller `@RequestMapping` and method-level mapping annotations as a `const val` String property, ensuring compile-time constant compatibility with Spring annotation parameters
2. THE Backend_Routes SHALL organize route constants into nested `object` declarations grouped by controller domain: Auth, ArtistAuth, Users, Bookings, HennaArtists, HennaDesigns, Images, Favourites, InvitationCards, Tags, CardOrders, CardReviews, ArtistPortfolio, ArtistPricing, ArtistProfile. WHEN multiple controllers share the same class-level `@RequestMapping` base path, each nested object SHALL define its own sub-path constants and SHALL reference the shared base path constant from the domain that owns that base path
3. WHEN a Controller defines a route mapping annotation, THE Controller SHALL reference the corresponding `const val` from Backend_Routes instead of using an inline string literal; ALL controllers SHALL be migrated to use Backend_Routes constants before the system is considered compliant — partial adoption across controllers is not permitted
4. THE Backend_Routes SHALL provide constants for both class-level base paths (e.g., "/auth", "/bookings", "/artist-auth") and method-level sub-paths (e.g., "/send-otp", "/verify-otp", "/{id}/cancel", "/{id}/verify-payment") as separate `const val` properties within the appropriate nested object

### Requirement 6: Extract Safe API Call Utility for Standard Requests

**User Story:** As a developer, I want the repetitive connectivity-check and try/catch boilerplate in Repository_Implementation classes extracted into a reusable Safe_Api_Call function, so that each repository method contains only its unique business logic.

#### Acceptance Criteria

1. THE Safe_Api_Call SHALL accept a suspend lambda of type `suspend () -> T` and return a `kotlin.Result<T>` wrapping the success value on success or an Exception on failure
2. THE Safe_Api_Call SHALL accept ConnectivityMonitor and CrashlyticsReporter as dependencies and check `ConnectivityMonitor.isOnline.value` before executing the API call lambda; IF the device is offline, THEN Safe_Api_Call SHALL return `Result.failure` with the message from App_Messages.Connectivity
3. IF the API call lambda throws an ApiException, THEN THE Safe_Api_Call SHALL log the exception via CrashlyticsReporter.logException, map the error code to a user-facing message using ErrorMapper.mapCode, and return `Result.failure` wrapping an Exception with that mapped message
4. IF the API call lambda throws a general Exception (non-ApiException), THEN THE Safe_Api_Call SHALL log the exception via CrashlyticsReporter.logException, map the exception using ErrorMapper.mapException, and return `Result.failure` wrapping an Exception with that mapped message
5. WHEN a Repository_Implementation method performs a suspend API call that returns `Result<T>` without caching or Flow emission, THE Repository_Implementation SHALL delegate connectivity checking and error handling to Safe_Api_Call instead of duplicating the pattern inline
6. THE Safe_Api_Call SHALL NOT be applied to repository methods that require custom error-recovery logic beyond the standard catch-log-map pattern (e.g., methods that must clear tokens or caches on failure)
7. WHEN Safe_Api_Call is applied to an existing repository method, THE method body SHALL contain only the business-logic lambda passed to Safe_Api_Call plus any pre/post-processing unique to that method

### Requirement 7: Extract Safe API Flow Utility for Cached Requests

**User Story:** As a developer, I want the repetitive cache-first-then-network Flow pattern extracted into a reusable Safe_Api_Flow utility, so that cached repository methods are concise and follow a consistent caching strategy.

#### Acceptance Criteria

1. THE Safe_Api_Flow SHALL encapsulate the pattern of: check cache, emit cached data, revalidate from network if online, update cache on fresh data, handle 304 Not Modified
2. THE Safe_Api_Flow SHALL check ConnectivityMonitor and emit a failure Result with the standard connectivity message from App_Messages when no cache exists and the device is offline
3. THE Safe_Api_Flow SHALL catch network exceptions during revalidation silently when cached data has already been emitted
4. THE Safe_Api_Flow SHALL accept parameters for cache key, TTL, serialization logic, and the network call lambda
5. WHEN a Repository_Implementation provides a cached list or detail as a Flow, THE Repository_Implementation SHALL use Safe_Api_Flow instead of duplicating the cache-check-revalidate pattern inline

### Requirement 8: Standardize ApiClient Usage Across Repositories

**User Story:** As a developer, I want all Repository_Implementation classes to use ApiClient helper methods consistently, so that no repository directly accesses `apiClient.client` with manually constructed URLs.

#### Acceptance Criteria

1. WHEN a Repository_Implementation makes an HTTP request, THE Repository_Implementation SHALL use ApiClient helper methods (get, post, put, patch, delete) instead of directly calling `apiClient.client.post("$BASE_URL/...")` with manual URL construction
2. THE ApiClient SHALL provide a method for multipart file uploads so that ImageUploadRepositoryImpl does not need to access `apiClient.client` directly
3. THE ArtistAuthRepositoryImpl SHALL use ApiClient helper methods for login, register, and portfolio endpoints instead of the current pattern of directly calling `apiClient.client.post("$BASE_URL/artist-auth/...")`
4. WHEN the ApiClient helper methods are used, THE endpoint path argument SHALL come from Api_Endpoints constants

### Requirement 9: Maintain Type-Safety and Compile-Time Verification

**User Story:** As a developer, I want all centralized constants to be type-safe Kotlin objects, so that incorrect usage is caught by the compiler rather than at runtime.

#### Acceptance Criteria

1. THE Api_Endpoints SHALL be implemented as a Kotlin object with nested objects, ensuring compile-time access verification for all endpoint constants
2. THE App_Messages SHALL be implemented as a Kotlin object with nested objects, ensuring compile-time access verification for all message constants
3. THE Backend_Routes SHALL be implemented as a Kotlin object with `const val` properties where applicable, enabling compile-time constant inlining by the Kotlin compiler
4. THE Backend_Messages SHALL be implemented as a Kotlin object with `const val` properties where applicable, enabling compile-time constant inlining by the Kotlin compiler
5. WHEN a developer references a non-existent constant property, THE Kotlin compiler SHALL report a compile-time error

### Requirement 10: Zero Remaining Inline String Literals

**User Story:** As a developer, I want zero hardcoded endpoint paths, error messages, success messages, or validation messages remaining in repository, controller, service, or exception handler code, so that the tech debt is fully eliminated.

#### Acceptance Criteria

1. WHEN the refactoring is complete, THE KMP_App Repository_Implementation classes SHALL contain zero inline string literals for API endpoint paths; the refactoring SHALL NOT be considered complete until all components (repositories, controllers, services, screens) reach zero inline literals simultaneously — phased completion where some components retain literals is not permitted
2. WHEN the refactoring is complete, THE KMP_App Repository_Implementation classes SHALL contain zero inline string literals for user-facing error messages or state messages
3. WHEN the refactoring is complete, THE Backend_App Controller classes SHALL contain zero inline string literals for route path definitions, success response messages, or validation error messages
4. WHEN the refactoring is complete, THE Backend_App Exception_Handler SHALL contain zero inline string literals for error response messages
5. WHEN the refactoring is complete, THE Backend_App service classes SHALL contain zero inline string literals for validation messages or exception messages
6. WHEN the refactoring is complete, THE KMP_App Compose UI screens SHALL contain zero inline string literals for user-visible text (labels, titles, descriptions, placeholders, dialog messages, content descriptions)
