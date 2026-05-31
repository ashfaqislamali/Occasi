# Implementation Plan: Centralize Constants

## Overview

This plan converts all hardcoded string literals and repetitive boilerplate across both the KMP frontend and Spring Boot backend into type-safe constant objects and reusable utility functions. The implementation proceeds in layers: constants first, then utilities, then migration of all consumers, and finally UI strings.

## Tasks

- [x] 1. Create constant objects and utility files
  - [x] 1.1 Create `ApiEndpoints` object with all endpoint path constants
    - Create file `composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/ApiEndpoints.kt`
    - Define nested objects: Auth, ArtistAuth, Users, Bookings, HennaArtists, HennaDesigns, Images, Favourites, InvitationCards, Tags
    - Define `const val` for static paths, functions for parameterized paths (e.g., `fun byId(id: Long)`)
    - _Requirements: 1.1, 1.2, 1.4, 1.5, 1.6, 9.1_

  - [x] 1.2 Create `AppMessages` object with all error and state messages
    - Create file `composeApp/src/commonMain/kotlin/org/occasi/project/data/constants/AppMessages.kt`
    - Define nested objects: Connectivity, Auth, Upload, General
    - Include "No internet connection. Please check your network settings.", "No refresh token available", "Upload failed", "Something went wrong. Please try again."
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.7, 9.2_

  - [x] 1.3 Create `BackendRoutes` object with all backend route path constants
    - Create file `src/main/kotlin/com/occasi/application/constants/BackendRoutes.kt` in the Backend project
    - Define nested objects: Auth, ArtistAuth, Bookings, HennaArtists, HennaDesigns, Images, Favourites, InvitationCards, Tags, CardOrders, CardReviews, ArtistPortfolio, ArtistPricing, ArtistProfile
    - Use `const val` for all route path strings to ensure Spring annotation compatibility
    - _Requirements: 5.1, 5.2, 5.4, 9.3_

  - [x] 1.4 Create `BackendMessages` object with all backend response and error messages
    - Create file `src/main/kotlin/com/occasi/application/constants/BackendMessages.kt` in the Backend project
    - Define nested objects: Auth, Artist, Booking, CardOrder, CardReview, Upload, Validation, General
    - Include format function `Validation.validationFailed(fields: String)` for dynamic segments
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.7, 9.4_

  - [x] 1.5 Write property tests for `ApiEndpoints` (Properties 1 and 2)
    - **Property 1: Parameterized endpoint functions embed their argument**
    - **Property 2: All endpoint constants are relative paths (no "://")**
    - **Validates: Requirements 1.4, 1.6**

  - [x] 1.6 Write property tests for `BackendMessages` format functions (Property 3)
    - **Property 3: Format functions produce strings containing their dynamic arguments**
    - **Validates: Requirements 3.1, 4.7**

- [x] 2. Create frontend utilities (SafeApiCall, SafeApiFlow, ApiClient.postMultipart)
  - [x] 2.1 Create `safeApiCall` utility function
    - Create file `composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/SafeApiCall.kt`
    - Implement connectivity check, try/catch for ApiException and general Exception
    - Use CrashlyticsReporter.logException and ErrorMapper for error mapping
    - Return `Result<T>` wrapping success or mapped failure
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.6_

  - [x] 2.2 Create `safeApiFlow` utility function
    - Create file `composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/SafeApiFlow.kt`
    - Implement cache-first-then-network pattern with connectivity checks
    - Accept cacheKey, ttlMillis, connectivityMonitor, cacheManager, json, deserialize, serialize, networkCall parameters
    - Handle cache hit → emit → revalidate → update/304 flow
    - Handle cache miss + offline → emit failure
    - Handle cache miss + online → fetch → cache → emit
    - _Requirements: 7.1, 7.2, 7.3, 7.4_

  - [x] 2.3 Add `postMultipart` method to `ApiClient`
    - Add new inline method to existing `ApiClient.kt`
    - Accept endpoint string, FormBuilder lambda, optional onUpload progress callback
    - Return typed response `R`
    - _Requirements: 8.1, 8.2_

  - [x] 2.4 Write property tests for `safeApiCall` (Properties 4, 5, and 6)
    - **Property 4: safeApiCall wraps successful results**
    - **Property 5: safeApiCall offline guard**
    - **Property 6: safeApiCall exception mapping**
    - **Validates: Requirements 6.1, 6.2, 6.3, 6.4**

  - [x] 2.5 Write property tests for `safeApiFlow` (Properties 7 and 8)
    - **Property 7: safeApiFlow emits failure on cache miss with no connectivity**
    - **Property 8: safeApiFlow swallows network errors after cache hit**
    - **Validates: Requirements 7.2, 7.3**

- [x] 3. Checkpoint - Verify constants and utilities compile
  - Ensure all tests pass, ask the user if questions arise.

- [x] 4. Migrate backend controllers and services to use constants
  - [x] 4.1 Migrate `AuthController` to use `BackendRoutes` and `BackendMessages`
    - Replace all inline route path strings with `BackendRoutes.Auth.*` constants
    - Replace all inline success/error message strings with `BackendMessages.Auth.*` constants
    - _Requirements: 5.3, 4.6, 10.3_

  - [x] 4.2 Migrate `ArtistAuthController` to use `BackendRoutes` and `BackendMessages`
    - Replace all inline route path strings with `BackendRoutes.ArtistAuth.*` constants
    - Replace all inline success/error message strings with `BackendMessages.Auth.*` and `BackendMessages.Artist.*` constants
    - _Requirements: 5.3, 4.6, 10.3_

  - [x] 4.3 Migrate `BookingController` to use `BackendRoutes` and `BackendMessages`
    - Replace all inline route path strings with `BackendRoutes.Bookings.*` constants
    - Replace all inline error/validation messages with `BackendMessages.Booking.*` constants
    - _Requirements: 5.3, 4.6, 10.3_

  - [x] 4.4 Migrate remaining controllers to use `BackendRoutes` and `BackendMessages`
    - Migrate `HennaArtistController`, `HennaDesignController`, `ImageUploadController`, `InvitationCardController`, `FavouritesController`, `TagController`, `CardOrderController`, `CardReviewController`, `ArtistPortfolioController`, `ArtistPricingController`, `ArtistProfileController`, `UserController`, `HomeController`
    - Replace all inline route path strings with appropriate `BackendRoutes.*` constants
    - Replace all inline message strings with appropriate `BackendMessages.*` constants
    - _Requirements: 5.3, 4.6, 10.3_

  - [x] 4.5 Migrate `GlobalExceptionHandler` to use `BackendMessages`
    - Replace all inline error response message strings with `BackendMessages.*` constants
    - _Requirements: 4.6, 10.4_

  - [x] 4.6 Migrate backend service classes to use `BackendMessages`
    - Migrate `AuthService`, `ArtistAuthService`, `BookingService`, `CardOrderService`, `CardReviewService`, `ImageStorageService`, `ArtistPortfolioService`, `ArtistPricingService`, `ArtistProfileService`, `UserService`
    - Replace all inline validation/exception message strings with `BackendMessages.*` constants
    - _Requirements: 4.4, 4.6, 10.5_

- [x] 5. Checkpoint - Verify backend compiles and tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 6. Migrate frontend repositories to use constants and utilities
  - [x] 6.1 Migrate `AuthRepositoryImpl` to use `ApiEndpoints`, `AppMessages`, and `safeApiCall`
    - Replace endpoint path strings with `ApiEndpoints.Auth.*` constants
    - Replace error messages with `AppMessages.*` constants
    - Wrap standard methods with `safeApiCall`, keeping custom error-handling (e.g., logout) inline
    - _Requirements: 1.3, 2.6, 6.5, 6.7, 8.1, 10.1, 10.2_

  - [x] 6.2 Migrate `ArtistAuthRepositoryImpl` to use `ApiEndpoints`, `AppMessages`, `safeApiCall`, and `ApiClient` helpers
    - Replace endpoint path strings with `ApiEndpoints.ArtistAuth.*` constants
    - Replace error messages with `AppMessages.*` constants
    - Refactor methods currently using `apiClient.client.post(...)` to use `apiClient.post(...)` helper
    - Wrap standard methods with `safeApiCall`
    - _Requirements: 1.3, 2.6, 6.5, 8.3, 8.4, 10.1, 10.2_

  - [x] 6.3 Migrate `BookingRepositoryImpl` to use `ApiEndpoints`, `AppMessages`, `safeApiCall`, and `safeApiFlow`
    - Replace endpoint path strings with `ApiEndpoints.Bookings.*` constants
    - Replace error messages with `AppMessages.*` constants
    - Use `safeApiFlow` for cached flow methods, `safeApiCall` for standard methods
    - _Requirements: 1.3, 2.6, 6.5, 7.5, 10.1, 10.2_

  - [x] 6.4 Migrate `HennaArtistRepositoryImpl` and `HennaDesignRepositoryImpl` to use `ApiEndpoints`, `AppMessages`, and `safeApiFlow`
    - Replace endpoint path strings with `ApiEndpoints.HennaArtists.*` and `ApiEndpoints.HennaDesigns.*` constants
    - Replace error messages with `AppMessages.*` constants
    - Use `safeApiFlow` for cached flow methods
    - _Requirements: 1.3, 2.6, 7.5, 10.1, 10.2_

  - [x] 6.5 Migrate `ImageUploadRepositoryImpl` to use `ApiEndpoints`, `AppMessages`, and `ApiClient.postMultipart`
    - Replace endpoint path strings with `ApiEndpoints.Images.*` constants
    - Replace "Upload failed" and other inline messages with `AppMessages.Upload.*` constants
    - Refactor to use `apiClient.postMultipart(...)` instead of `apiClient.client.post(...)`
    - _Requirements: 1.3, 2.4, 2.6, 8.1, 8.2, 8.4, 10.1, 10.2_

  - [x] 6.6 Migrate remaining repositories to use `ApiEndpoints`, `AppMessages`, and `safeApiCall`
    - Migrate `UserRepositoryImpl`, `FavouritesRepositoryImpl`, `InvitationCardsRepositoryImpl`, `TagRepositoryImpl`
    - Replace all endpoint path strings with corresponding `ApiEndpoints.*` constants
    - Replace error messages with `AppMessages.*` constants
    - Use `safeApiCall` or `safeApiFlow` as appropriate
    - _Requirements: 1.3, 2.6, 6.5, 7.5, 10.1, 10.2_

- [x] 7. Checkpoint - Verify frontend compiles with migrated repositories
  - Ensure all tests pass, ask the user if questions arise.

- [x] 8. Create UiStrings and migrate Compose UI screens
  - [x] 8.1 Create `UiStrings` object with all UI text constants
    - Create file `composeApp/src/commonMain/kotlin/org/occasi/project/presentation/strings/UiStrings.kt`
    - Define nested objects: Login, Onboarding, ArtistProfile, Booking, Home, Verification, Dialogs
    - Define format functions for dynamic content (e.g., `imageCount`, `resendCountdown`)
    - Include contentDescription strings for accessibility
    - _Requirements: 3.1, 3.2, 3.4, 3.5, 3.6, 9.2_

  - [x] 8.2 Migrate auth and onboarding UI screens to use `UiStrings`
    - Migrate all Composable files in `presentation/auth/` and `presentation/onboarding/`
    - Replace inline text strings with `UiStrings.Login.*`, `UiStrings.Onboarding.*`, `UiStrings.Verification.*`
    - _Requirements: 3.3, 3.4, 10.6_

  - [x] 8.3 Migrate artist and profile UI screens to use `UiStrings`
    - Migrate all Composable files in `presentation/artist/` and `presentation/profile/`
    - Replace inline text strings with `UiStrings.ArtistProfile.*`, `UiStrings.Dialogs.*`
    - Replace dialog messages (e.g., logout confirmation) with `UiStrings.Dialogs.*`
    - _Requirements: 3.3, 3.5, 10.6_

  - [x] 8.4 Migrate booking, home, and remaining UI screens to use `UiStrings`
    - Migrate all Composable files in `presentation/bookingcreation/`, `presentation/bookingdetail/`, `presentation/bookingdetails/`, `presentation/home/`, `presentation/henna/`, `presentation/designs/`, `presentation/favourites/`, `presentation/invitation/`, `presentation/cardorder/`, `presentation/orderdetail/`, `presentation/orderhistory/`, `presentation/myservices/`, `presentation/writereview/`, `presentation/imageviewer/`, `presentation/splash/`, `presentation/components/`
    - Replace all inline user-visible text with `UiStrings.*` constants or format functions
    - _Requirements: 3.3, 3.6, 10.6_

  - [x] 8.5 Write property test for `UiStrings` format functions (Property 3)
    - **Property 3: Format functions produce strings containing their dynamic arguments**
    - **Validates: Requirements 3.1, 3.6**

- [x] 9. Final checkpoint - Full compilation and verification
  - Ensure all tests pass, ask the user if questions arise.
  - Run frontend build: `./gradlew :composeApp:compileDebugKotlinAndroid --no-daemon`
  - Run backend build: `./gradlew compileKotlin --no-daemon`
  - Verify zero inline string literals remain in repositories, controllers, services, exception handlers, and UI screens per Requirements 10.1–10.6

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation after each major phase
- Property tests validate universal correctness properties from the design document
- The refactoring preserves all existing runtime behavior — no functional changes
- Backend routes use `const val` for Spring annotation compatibility
- `safeApiCall` is NOT applied to methods requiring custom error recovery (e.g., logout clearing tokens)
- `safeApiFlow` is only applied to repositories with the cache-first-then-network pattern (HennaArtist, HennaDesign, InvitationCards, Booking)

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1", "1.2", "1.3", "1.4"] },
    { "id": 1, "tasks": ["1.5", "1.6", "2.1", "2.2", "2.3"] },
    { "id": 2, "tasks": ["2.4", "2.5", "4.1", "4.2", "4.3", "4.4"] },
    { "id": 3, "tasks": ["4.5", "4.6"] },
    { "id": 4, "tasks": ["6.1", "6.2", "6.3", "6.4", "6.5", "6.6"] },
    { "id": 5, "tasks": ["8.1"] },
    { "id": 6, "tasks": ["8.2", "8.3", "8.4", "8.5"] }
  ]
}
```
