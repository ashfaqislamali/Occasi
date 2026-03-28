# Implementation Plan: Authentication & Security

## Overview

Replace the placeholder auth flow with real phone OTP and Google Sign-In authentication, JWT token management, Spring Security, CORS, session persistence, and logout. Backend first (dependencies, models, services, security), then frontend (token storage, auth repository, screens, API interceptor, navigation).

## Tasks

- [x] 1. Backend dependencies and configuration
  - [x] 1.1 Add Spring Security, JJWT, and Google API Client dependencies to `application/build.gradle.kts`
    - Add `spring-boot-starter-security`, `jjwt-api`, `jjwt-impl`, `jjwt-jackson`, `google-api-client`, `spring-security-test`
    - _Requirements: 4.6, 7.1_

  - [x] 1.2 Add JWT, CORS, Google, and OTP configuration properties to `application/src/main/resources/application.properties`
    - Add `jwt.secret`, `jwt.access-token-expiry`, `jwt.refresh-token-expiry`, `cors.allowed-origins`, `google.client-id`, `otp.expiry-minutes`, `otp.length`
    - _Requirements: 4.1, 4.2, 4.6, 8.1_

- [x] 2. Backend data models and repositories
  - [x] 2.1 Update the `User` entity to add `role` (UserRole enum) and `googleId` fields in `application/src/main/kotlin/com/occasi/application/model/User.kt`
    - Add `UserRole` enum (CUSTOMER, ARTIST) and `@Enumerated(EnumType.STRING) var role: UserRole = UserRole.CUSTOMER`, `var googleId: String? = null`
    - Update `UserRepository` to add `findByGoogleId(googleId: String): User?`
    - _Requirements: 9.1, 9.2, 3.5_

  - [x] 2.2 Create `OtpRecord` entity and `OtpRecordRepository` in `application/src/main/kotlin/com/occasi/application/model/OtpRecord.kt` and `application/src/main/kotlin/com/occasi/application/repository/OtpRecordRepository.kt`
    - Fields: id, phone, otp, expiresAt, createdAt
    - Repository methods: `findByPhoneAndOtp`, `deleteByPhone`, `deleteByExpiresAtBefore`
    - _Requirements: 1.1, 1.4, 2.1_

  - [x] 2.3 Create `RefreshToken` entity and `RefreshTokenRepository` in `application/src/main/kotlin/com/occasi/application/model/RefreshToken.kt` and `application/src/main/kotlin/com/occasi/application/repository/RefreshTokenRepository.kt`
    - Fields: id, token, user (ManyToOne), expiresAt, createdAt
    - Repository methods: `findByToken`, `deleteByToken`, `deleteByUser`
    - _Requirements: 4.2, 4.4, 10.3_

  - [x] 2.4 Create auth request/response DTOs in `application/src/main/kotlin/com/occasi/application/dto/`
    - `SendOtpRequest`, `VerifyOtpRequest`, `GoogleSignInRequest`, `RefreshTokenRequest`, `LogoutRequest`
    - `AuthResponse`, `TokenResponse`, `MessageResponse`, `UserDto`
    - _Requirements: 1.1, 2.1, 3.3, 4.4, 10.3_

- [x] 3. Backend auth services
  - [x] 3.1 Create `JwtService` in `application/src/main/kotlin/com/occasi/application/service/JwtService.kt`
    - `generateAccessToken(user)`: 15-min expiry, includes userId and role claims, HMAC-SHA256 signing
    - `generateRefreshToken(user)`: 7-day expiry
    - `validateToken(token)`: parse and validate, return claims or null
    - `getUserIdFromToken(token)`, `getRoleFromToken(token)`
    - Read secret and expiry values from `@Value` properties
    - _Requirements: 4.1, 4.2, 4.3, 4.6_

  - [x] 3.2 Write property tests for JwtService
    - **Property 8: JWT token generation correctness**
    - **Validates: Requirements 4.1, 4.2, 4.3, 4.6, 9.4**
    - Create `application/src/test/kotlin/com/occasi/application/service/JwtServicePropertyTest.kt`

  - [x] 3.3 Create `OtpProvider` interface and `LoggingOtpProvider` in `application/src/main/kotlin/com/occasi/application/service/OtpProvider.kt`
    - Interface with `sendOtp(phone: String, otp: String): Boolean`
    - `LoggingOtpProvider` annotated with `@Component` that logs OTP to console
    - _Requirements: 1.1, 1.3_

  - [x] 3.4 Create `OtpService` in `application/src/main/kotlin/com/occasi/application/service/OtpService.kt`
    - `generateAndSend(phone)`: generate 6-digit OTP, store with 5-min expiry, send via OtpProvider
    - `verify(phone, otp)`: validate match and expiry, delete on success
    - _Requirements: 1.1, 1.4, 2.1, 2.2, 2.3_

  - [x] 3.5 Create `GoogleAuthService` in `application/src/main/kotlin/com/occasi/application/service/GoogleAuthService.kt`
    - `verifyIdToken(idToken)`: verify Google ID token, return email/name/sub
    - _Requirements: 3.3, 3.4_

  - [x] 3.6 Create `AuthService` in `application/src/main/kotlin/com/occasi/application/service/AuthService.kt`
    - `sendOtp(phone)`: validate phone, delegate to OtpService
    - `verifyOtp(phone, otp)`: verify OTP, find or create User (CUSTOMER role), generate JWT pair, store refresh token
    - `googleSignIn(idToken)`: verify via GoogleAuthService, find or create User by email, generate JWT pair
    - `refreshToken(refreshToken)`: validate from DB, issue new access token
    - `logout(refreshToken)`: delete refresh token from DB
    - _Requirements: 1.1, 2.1, 2.4, 2.5, 3.3, 3.5, 3.6, 4.4, 4.5, 9.1, 10.3_

  - [x] 3.7 Write property tests for AuthService
    - **Property 2: OTP generation stores a 6-digit code with 5-minute expiry**
    - **Property 3: Correct OTP verification returns tokens and creates CUSTOMER user**
    - **Property 4: Incorrect OTP is rejected**
    - **Property 5: Existing user authentication does not create duplicates**
    - **Property 7: Google Sign-In with new email creates CUSTOMER user and returns tokens**
    - **Validates: Requirements 1.1, 1.4, 2.1, 2.2, 2.4, 2.5, 3.3, 3.5, 3.6, 9.1**
    - Create `application/src/test/kotlin/com/occasi/application/service/AuthServicePropertyTest.kt`

- [x] 4. Backend security and CORS
  - [x] 4.1 Create `JwtAuthFilter` in `application/src/main/kotlin/com/occasi/application/config/JwtAuthFilter.kt`
    - Extend `OncePerRequestFilter`
    - Extract Bearer token from Authorization header
    - Validate via JwtService, set SecurityContextHolder with userId + role
    - Skip auth endpoints (/auth/**) and H2 console (/h2-console/**)
    - _Requirements: 7.3, 7.4, 7.5_

  - [x] 4.2 Create `SecurityConfig` in `application/src/main/kotlin/com/occasi/application/config/SecurityConfig.kt`
    - Permit: `/auth/**`, `/h2-console/**`
    - Require auth: everything else
    - Disable CSRF (stateless JWT), disable frame options for H2 console
    - Add JwtAuthFilter before UsernamePasswordAuthenticationFilter
    - _Requirements: 7.1, 7.2, 7.3_

  - [x] 4.3 Create `CorsConfig` in `application/src/main/kotlin/com/occasi/application/config/CorsConfig.kt`
    - Allow configured origins from properties
    - Allow GET, POST, PUT, DELETE, OPTIONS methods
    - Allow Authorization, Content-Type, Accept headers
    - _Requirements: 8.1, 8.2, 8.3, 8.4_

  - [x] 4.4 Create `AuthController` in `application/src/main/kotlin/com/occasi/application/controller/AuthController.kt`
    - POST `/auth/send-otp`, `/auth/verify-otp`, `/auth/google`, `/auth/refresh`, `/auth/logout`
    - Global exception handler (`@RestControllerAdvice`) for consistent error responses
    - _Requirements: 1.1, 2.1, 3.3, 4.4, 10.3_

  - [x] 4.5 Write property tests for AuthController and SecurityConfig
    - **Property 9: Token refresh returns new access token**
    - **Property 14: Protected endpoints require valid token**
    - **Property 15: Role-based endpoint restriction**
    - **Property 16: Logout invalidates tokens**
    - **Validates: Requirements 4.4, 7.3, 7.5, 9.3, 10.1, 10.3**
    - Create `application/src/test/kotlin/com/occasi/application/controller/AuthControllerTest.kt`

- [x] 5. Checkpoint - Backend verification
  - Ensure all tests pass, ask the user if questions arise.

- [x] 6. Frontend token storage and auth data layer
  - [x] 6.1 Create `TokenStore` expect/actual in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/local/TokenStore.kt`, `Occasi/composeApp/src/androidMain/kotlin/org/occasi/project/data/local/TokenStore.android.kt`, `Occasi/composeApp/src/iosMain/kotlin/org/occasi/project/data/local/TokenStore.ios.kt`
    - Common: expect class with `saveAccessToken`, `saveRefreshToken`, `getAccessToken`, `getRefreshToken`, `clearTokens`, `hasTokens`
    - Android: `SharedPreferences` implementation
    - iOS: `NSUserDefaults` implementation
    - _Requirements: 5.1, 10.1_

  - [x] 6.2 Write property test for TokenStore
    - **Property 10: Token storage round trip**
    - **Validates: Requirements 5.1**
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/auth/TokenStorePropertyTest.kt`

  - [x] 6.3 Create frontend auth DTOs in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/AuthDtos.kt`
    - `AuthResponseDto`, `TokenResponseDto`, `SendOtpRequestDto`, `VerifyOtpRequestDto`, `GoogleSignInRequestDto`, `RefreshTokenRequestDto`, `LogoutRequestDto`, `MessageResponseDto`
    - All annotated with `@Serializable`
    - _Requirements: 1.1, 2.1, 3.3, 4.4_

  - [x] 6.4 Create `AuthRepository` interface and implementation in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/repository/AuthRepository.kt` and `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/repository/AuthRepositoryImpl.kt`
    - Methods: `sendOtp`, `verifyOtp`, `googleSignIn`, `refreshToken`, `logout`, `isLoggedIn`, `getAccessToken`
    - Implementation uses ApiClient and TokenStore
    - _Requirements: 1.1, 2.1, 3.2, 4.4, 5.1, 10.1_

  - [x] 6.5 Add Ktor auth interceptor plugin to `ApiClient` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/ApiClient.kt`
    - Attach Bearer token from TokenStore to all requests
    - Intercept 401 → call refresh endpoint → retry once
    - On refresh failure → clear tokens
    - Inject TokenStore into ApiClient
    - _Requirements: 6.1, 6.2, 6.3_

  - [x] 6.6 Write property tests for ApiClient auth interceptor
    - **Property 12: ApiClient attaches Bearer token**
    - **Property 13: ApiClient retries on 401 after refresh**
    - **Validates: Requirements 6.1, 6.2**
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/auth/AuthRepositoryPropertyTest.kt`

- [x] 7. Frontend auth use cases
  - [x] 7.1 Create auth use cases in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/usecase/`
    - `SendOtpUseCase`: validate 10-digit phone, call `authRepository.sendOtp`
    - `VerifyOtpUseCase`: validate 6-digit OTP format, call `authRepository.verifyOtp`
    - `GoogleSignInUseCase`: send Google ID token to backend via `authRepository.googleSignIn`
    - `LogoutUseCase`: call `authRepository.logout`, clear TokenStore
    - `CheckSessionUseCase`: check TokenStore, attempt refresh if access token expired
    - _Requirements: 1.2, 2.1, 3.2, 5.2, 5.5, 10.1_

  - [x] 7.2 Write property test for SendOtpUseCase phone validation
    - **Property 1: Phone validation rejects non-10-digit inputs**
    - **Validates: Requirements 1.2**
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/domain/usecase/SendOtpUseCasePropertyTest.kt`

- [x] 8. Frontend auth UI
  - [x] 8.1 Update `AuthUiState` and `AuthViewModel` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/auth/`
    - Add `OtpSent(phone)` state to `AuthUiState`
    - Replace `registerUser(phone)` with `sendOtp(phone)` that validates and calls `SendOtpUseCase`
    - Add `googleSignIn(idToken)` action using `GoogleSignInUseCase`
    - Add `logout()` action using `LogoutUseCase`
    - _Requirements: 1.1, 1.2, 1.5, 3.1, 10.1, 10.2_

  - [x] 8.2 Create `OtpUiState` and `OtpViewModel` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/auth/OtpViewModel.kt`
    - States: Idle, Loading, Verified, Error, CooldownActive
    - Actions: `verifyOtp(phone, otp)`, `resendOtp(phone)` with 30s cooldown timer
    - _Requirements: 2.1, 2.6, 2.7_

  - [x] 8.3 Create `OtpScreen` composable in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/auth/OtpScreen.kt`
    - 6-digit OTP input (numeric keyboard)
    - Countdown timer for resend cooldown
    - Resend button (enabled after cooldown)
    - Verify button with loading state
    - Error display
    - Navigate to Home on success
    - _Requirements: 2.1, 2.6, 2.7_

  - [x] 8.4 Write property tests for AuthViewModel and OtpViewModel
    - **Property 6: OTP resend cooldown enforcement**
    - **Property 11: Session check routes correctly based on token state**
    - **Validates: Requirements 2.6, 5.2, 5.3, 5.4**
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/presentation/auth/AuthViewModelPropertyTest.kt`

- [x] 9. Fix auth screen compilation errors and update navigation
  - [x] 9.1 Fix `AuthScreen.kt` compilation errors
    - Replace `Res.drawable.india_flag_icon` and `Res.drawable.ic_google` resource access to resolve internal visibility errors
    - Replace deprecated `Divider` with `HorizontalDivider`
    - Update Continue button to call `sendOtp` instead of `registerUser`
    - Wire Google Sign-In button to trigger platform-native flow
    - _Requirements: 11.1, 11.2, 11.3_

  - [x] 9.2 Add `Screen.Otp(phone: String)` to navigation sealed class in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/navigation/Screens.kt`
    - Add OTP screen route
    - Wire OtpScreen in the navigation host
    - _Requirements: 2.1_

  - [x] 9.3 Update `SplashScreen` to use `CheckSessionUseCase` instead of hardcoded delay
    - Check token state on launch
    - Route to Home if valid session, Auth if not
    - Attempt silent refresh if access token expired but refresh token exists
    - _Requirements: 5.2, 5.3, 5.4, 5.5_

- [x] 10. Dependency injection wiring
  - [x] 10.1 Update `AppModule.kt` to register all new auth components
    - Register `TokenStore`, `AuthRepository`/`AuthRepositoryImpl`, all auth use cases (`SendOtpUseCase`, `VerifyOtpUseCase`, `GoogleSignInUseCase`, `LogoutUseCase`, `CheckSessionUseCase`)
    - Register `OtpViewModel` (parameterized with phone)
    - Update `AuthViewModel` constructor injection with new use cases
    - Update `ApiClient` to accept `TokenStore`
    - _Requirements: 1.1, 2.1, 3.1, 5.2, 10.1_

- [x] 11. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Backend tasks (1–5) must be completed before frontend API integration tasks (6.4, 6.5)
- TokenStore (6.1) is a prerequisite for the API interceptor (6.5) and auth repository (6.4)
- Each task references specific requirements for traceability
- Property tests validate universal correctness properties from the design document
