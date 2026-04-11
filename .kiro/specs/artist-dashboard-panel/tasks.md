# Implementation Plan: Artist Dashboard Panel

## Overview

This plan implements a complete, independent artist authentication and dashboard system. The backend gains artist-specific auth endpoints, JWT token generation, and booking queries. The frontend gains artist login, verification, dashboard, and profile screens with a separate token store. The two auth systems (artist and customer) remain fully independent.

## Tasks

- [x] 1. Backend: Artist entity updates and new models
  - [x] 1.1 Add passwordHash field to HennaArtist entity and add findByEmail to HennaArtistRepository
    - Add `passwordHash: String? = null` to `HennaArtist` entity
    - Add `findByEmail(email: String): HennaArtist?` to `HennaArtistRepository`
    - _Requirements: 3.4_
  - [x] 1.2 Create ArtistRefreshToken entity and ArtistRefreshTokenRepository
    - Create `ArtistRefreshToken` entity with id, token, artist (ManyToOne to HennaArtist), expiresAt, createdAt
    - Create `ArtistRefreshTokenRepository` with findByToken, deleteByToken, deleteByArtist
    - _Requirements: 3.9_
  - [x] 1.3 Create artist auth DTOs (requests and responses)
    - Create `ArtistLoginRequest`, `ArtistRegisterRequest`, `SendEmailOtpRequest`, `VerifyEmailOtpRequest`, `SendPhoneOtpRequest`, `VerifyPhoneOtpRequest`, `ArtistRefreshTokenRequest`, `ArtistLogoutRequest`
    - Create `ArtistAuthResponse`, `ArtistDto`
    - _Requirements: 3.1, 4.5, 4.6, 4.7, 4.8_
  - [x] 1.4 Create artist-specific exception classes and update GlobalExceptionHandler
    - Create `ArtistNotFoundException`, `DuplicateArtistEmailException`, `InvalidArtistCredentialsException`, `InvalidArtistRefreshTokenException`
    - Add exception handlers to `GlobalExceptionHandler` for 404, 409, 401 responses
    - _Requirements: 3.5, 3.6, 4.13, 7.7_

- [x] 2. Backend: JwtService updates and ArtistAuthService
  - [x] 2.1 Add artist token generation methods to JwtService
    - Add `generateArtistAccessToken(artist: HennaArtist)` with `artistId` and `type: "artist"` claims
    - Add `generateArtistRefreshToken(artist: HennaArtist)` with `type: "artist"` claim
    - Add `getArtistIdFromToken(token: String)` and `getTokenType(token: String)` helper methods
    - _Requirements: 3.7_
  - [x] 2.2 Write property test for artist JWT claims (Property 2)
    - **Property 2: Artist JWT token claims contain artistId and type**
    - **Validates: Requirements 3.7**
  - [x] 2.3 Create ArtistAuthService with login, register, OTP, refresh, and logout methods
    - Implement `login(email, password)`: find artist by email, verify bcrypt, generate tokens, store refresh token
    - Implement `registerArtist(request)`: check email uniqueness, hash password, create HennaArtist + portfolio images, generate tokens
    - Implement `sendEmailOtp`, `verifyEmailOtp`, `sendPhoneOtp`, `verifyPhoneOtp` delegating to OtpService
    - Implement `refreshToken(refreshToken)` and `logout(refreshToken)`
    - Register `BCryptPasswordEncoder` as a bean
    - _Requirements: 3.1, 3.2, 3.3, 4.5, 4.6, 4.7, 4.8, 4.9, 4.10, 4.13_
  - [x] 2.4 Write property tests for ArtistAuthService (Properties 1, 7, 8)
    - **Property 1: Artist login credential validation**
    - **Property 7: Artist registration creates artist with hashed password and returns tokens**
    - **Property 8: Duplicate artist email returns 409**
    - **Validates: Requirements 3.1, 3.5, 3.6, 4.9, 4.10, 4.13**

- [x] 3. Backend: ArtistAuthController and SecurityConfig
  - [x] 3.1 Create ArtistAuthController with all 8 endpoints
    - POST /artist-auth/login, /artist-auth/register, /artist-auth/send-email-otp, /artist-auth/verify-email-otp, /artist-auth/send-phone-otp, /artist-auth/verify-phone-otp, /artist-auth/refresh, /artist-auth/logout
    - _Requirements: 3.1, 3.2, 3.3, 4.5, 4.6, 4.7, 4.8_
  - [x] 3.2 Update SecurityConfig to permit /artist-auth/** endpoints
    - Add `.requestMatchers("/artist-auth/**").permitAll()` to the security filter chain
    - _Requirements: 3.8_
  - [x] 3.3 Write property tests for ArtistAuthController (Properties 9, 10)
    - **Property 9: Artist token refresh returns new access token**
    - **Property 10: Artist logout invalidates refresh token**
    - **Validates: Requirements 3.2, 3.3**

- [x] 4. Backend: Artist booking endpoint
  - [x] 4.1 Add artist booking query to BookingRepository and update BookingController
    - Add `findByArtistIdOrderByScheduledDateTimeDesc(artistId: Long): List<Booking>` to BookingRepository
    - Add `GET /bookings/artist/{artistId}` endpoint to BookingController
    - Handle non-existent artist with 404
    - _Requirements: 7.1, 7.2, 7.5, 7.7_
  - [x] 4.2 Write property tests for artist booking queries (Properties 13, 14, 18)
    - **Property 13: Artist bookings endpoint returns only that artist's bookings**
    - **Property 14: Artist bookings sorted by scheduledDateTime descending**
    - **Property 18: Non-existent artist returns 404 for bookings**
    - **Validates: Requirements 7.1, 7.5, 7.7**

- [x] 5. Checkpoint — Backend complete
  - Ensure all backend tests pass, ask the user if questions arise.

- [x] 6. Frontend: ArtistTokenStore and DTOs
  - [x] 6.1 Create ArtistTokenStore expect/actual for Android and iOS
    - Create `expect class ArtistTokenStore` in commonMain with save/get/clear methods for tokens and artist metadata
    - Create Android `actual` using SharedPreferences("artist_auth_tokens", MODE_PRIVATE)
    - Create iOS `actual` using NSUserDefaults with `artist_` prefixed keys
    - _Requirements: 10.1, 10.2, 10.3, 10.4_
  - [x] 6.2 Write property tests for ArtistTokenStore (Properties 3, 4)
    - **Property 3: Artist token persistence round-trip**
    - **Property 4: Artist and customer token store independence**
    - **Validates: Requirements 2.4, 10.1, 10.2, 10.3, 4.11**
  - [x] 6.3 Create frontend artist auth DTOs
    - Create `ArtistLoginRequestDto`, `ArtistRegisterRequestDto`, `SendEmailOtpRequestDto`, `VerifyEmailOtpRequestDto`, `SendPhoneOtpRequestDto`, `VerifyPhoneOtpRequestDto`, `ArtistRefreshTokenRequestDto`, `ArtistLogoutRequestDto`
    - Create `ArtistAuthResponseDto`, `ArtistResponseDto`, `ArtistAuthTokens`
    - All with `@Serializable` annotation
    - _Requirements: 2.3, 4.9, 4.10_

- [x] 7. Frontend: ArtistAuthRepository and navigation updates
  - [x] 7.1 Create ArtistAuthRepository interface and implementation
    - Define interface with login, register, sendEmailOtp, verifyEmailOtp, sendPhoneOtp, verifyPhoneOtp, refreshToken, logout, isLoggedIn, getAccessToken
    - Implement using ApiClient to call /artist-auth/* endpoints, persist tokens in ArtistTokenStore
    - _Requirements: 2.3, 2.4, 3.1, 3.2, 3.3_
  - [x] 7.2 Update Screen sealed class with artist screen entries
    - Add `ArtistLogin`, `ArtistDashboard`, `ArtistProfile`, and `ArtistVerification(fullName, phone, email, password, portfolioImageUrls)` to Screen sealed class
    - _Requirements: 11.1, 11.2_

- [x] 8. Frontend: Artist Login screen
  - [x] 8.1 Create ArtistLoginViewModel with login logic and input validation
    - Implement login function calling ArtistAuthRepository
    - Validate non-empty email and password before network call
    - Expose ArtistLoginUiState (Idle, Loading, Success, Error)
    - _Requirements: 2.1, 2.3, 2.4, 2.5, 2.7_
  - [x] 8.2 Write property tests for ArtistLoginViewModel (Properties 5, 17)
    - **Property 5: Artist login input validation**
    - **Property 17: Artist login error propagation**
    - **Validates: Requirements 2.5, 2.7**
  - [x] 8.3 Create ArtistLoginScreen composable
    - Email input field, password input field, "Login" button
    - "Register as Artist" link navigating to Onboarding
    - Inline error display
    - On success navigate to ArtistDashboard
    - _Requirements: 2.1, 2.2, 2.5, 2.6_

- [x] 9. Frontend: Updated Onboarding and Verification screens
  - [x] 9.1 Update OnboardingScreen and OnboardingViewModel with password field
    - Add password input field with confirmation
    - Add password validation (minimum 8 characters)
    - Change "Continue" to navigate to Screen.ArtistVerification with all collected data
    - _Requirements: 4.1, 4.2, 4.14_
  - [x] 9.2 Write property test for password validation (Property 6)
    - **Property 6: Artist registration password validation**
    - **Validates: Requirements 4.14**
  - [x] 9.3 Create ArtistVerificationViewModel
    - Implement sendEmailOtp, verifyEmailOtp, sendPhoneOtp, verifyPhoneOtp, register methods
    - Track verification state for both email and phone OTPs
    - Call /artist-auth/register on finish when both verified
    - _Requirements: 4.3, 4.4, 4.5, 4.6, 4.7, 4.8, 4.9, 4.10_
  - [x] 9.4 Create ArtistVerificationScreen composable
    - Email OTP input + "Send OTP" / "Resend" button
    - Phone OTP input + "Send OTP" / "Resend" button
    - Green checkmark per verified field
    - "Finish" button enabled only when both verified
    - On success: save tokens, navigate to ArtistDashboard, clear back stack
    - _Requirements: 4.3, 4.4, 4.11, 4.12_

- [x] 10. Frontend: Artist Dashboard screen
  - [x] 10.1 Create ArtistDashboardViewModel with booking categorization
    - Fetch bookings via BookingRepository using artistId from ArtistTokenStore
    - Implement pure categorization function: Today's/Ongoing, Upcoming, Past/Completed
    - Implement switchToUserAccount (clear ArtistTokenStore, navigate to Auth)
    - _Requirements: 6.1, 6.3, 6.4, 6.5, 6.6, 7.3, 7.4_
  - [x] 10.2 Write property tests for ArtistDashboardViewModel (Properties 12, 15)
    - **Property 12: Booking categorization**
    - **Property 15: Booking card data completeness**
    - **Validates: Requirements 6.4, 7.4, 8.1**
  - [x] 10.3 Create ArtistDashboardScreen composable
    - Top bar: artist name, profile icon, "Switch to User Account" button
    - Tab row: Today's/Ongoing | Upcoming | Past/Completed
    - Booking cards list per tab with status indicator
    - Empty state per tab
    - Booking card tap navigates to BookingDetailView
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 8.1, 8.2, 8.3_

- [x] 11. Frontend: Artist Profile screen
  - [x] 11.1 Create ArtistProfileViewModel
    - Fetch artist data from HennaArtistRepository using artistId from ArtistTokenStore
    - Expose ArtistProfileUiState (Loading, Success, Error)
    - _Requirements: 9.1, 9.5_
  - [x] 11.2 Write property test for ArtistProfileViewModel (Property 16)
    - **Property 16: Artist profile data completeness**
    - **Validates: Requirements 9.1, 9.2, 9.5**
  - [x] 11.3 Create ArtistProfileScreen composable
    - Display name, email, phone, city
    - Portfolio images grid
    - Empty state for zero portfolio images
    - Back button to ArtistDashboard
    - _Requirements: 9.1, 9.2, 9.3, 9.4_

- [x] 12. Frontend: SplashViewModel update and DI wiring
  - [x] 12.1 Update SplashViewModel to check artist session first
    - Add ArtistTokenStore and ArtistAuthRepository dependencies
    - Check artist session before customer session
    - Add NavigateToArtistDashboard state
    - Attempt artist token refresh if access token expired but refresh token exists
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6_
  - [x] 12.2 Write property test for splash routing (Property 11)
    - **Property 11: Splash routing priority**
    - **Validates: Requirements 5.1, 5.2, 5.3, 5.4, 5.5, 5.6**
  - [x] 12.3 Add "Continue as Artist" button to customer auth screen
    - Add button below existing customer login options
    - Navigate to Screen.ArtistLogin on tap
    - Ensure existing customer auth functionality unchanged
    - _Requirements: 1.1, 1.2, 1.3_
  - [x] 12.4 Update AppModule with all new DI registrations
    - Register ArtistTokenStore, ArtistAuthRepositoryImpl, ArtistLoginViewModel, ArtistVerificationViewModel, ArtistDashboardViewModel, ArtistProfileViewModel
    - _Requirements: 11.1, 11.2_
  - [x] 12.5 Wire new screens into AppNavigator / main navigation host
    - Handle Screen.ArtistLogin, Screen.ArtistDashboard, Screen.ArtistProfile, Screen.ArtistVerification in the navigation composable
    - Implement back stack clearing for "Switch to User Account" flow
    - _Requirements: 11.2, 11.3_

- [x] 13. Final checkpoint — All tests pass
  - Ensure all backend and frontend tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- The backend is implemented first so frontend can integrate against real endpoints
- Artist auth is fully independent from customer auth — no shared entities or tokens
