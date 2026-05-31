# Implementation Plan: Secure Artist Onboarding

## Overview
Restructure artist onboarding into a secure 3-step flow with authenticated image uploads, dashboard portfolio/cover/pricing management, shared image viewer, and forgot-password flow. 18 tasks total, backend-first ordering.

## Tasks

- [x] 1. Backend — Revert SecurityConfig to require authentication for image uploads. Remove `.requestMatchers("/api/images/**").permitAll()` from SecurityConfig.kt. Add `authentication: Authentication` parameter to `ImageUploadController.uploadImage` to extract artist ID. Add portfolio limit pre-check: query `ArtistPortfolioImageRepository.countByArtistId(artistId)` and reject with HTTP 400 if count >= 6. Add `fun countByArtistId(artistId: Long): Long` to repository. Verify build compiles.
- [x] 2. Backend — Remove portfolioImageUrls from registration endpoint. Remove `portfolioImageUrls` field from `ArtistRegisterRequest` DTO. Remove portfolio image creation logic from `ArtistAuthService.registerArtist()`. Verify build compiles.
- [x] 3. Backend — Create portfolio association endpoint `POST /artist-auth/portfolio`. Create `PortfolioDtos.kt` with `AssociatePortfolioRequest` and `PortfolioResponse`. Create `ArtistPortfolioService.kt` with `associateImages(artistId, imageUrls)` that enforces 6-image limit with @Transactional. Create `ArtistPortfolioController.kt` with authenticated POST endpoint. Verify build compiles.
- [x] 4. Backend — Create pricing update endpoint `PUT /artist-auth/pricing`. Create `PricingDtos.kt` with `UpdatePricingRequest` and `PricingResponse`. Create `ArtistPricingService.kt` with `updatePricing(artistId, pricingTiers)` that validates values > 0, validates ComplexityTier keys, upserts rows, and updates startingPrice. Create `ArtistPricingController.kt`. Add `deleteByArtistId` to repository. Verify build compiles.
- [x] 5. Backend — Create cover image update endpoint `PUT /artist-auth/cover-image`. Create `CoverImageDtos.kt` with request/response. Create `ArtistProfileService.kt` with `updateCoverImage(artistId, url)`. Create `ArtistProfileController.kt`. Cover image does NOT count toward portfolio limit. Verify build compiles.
- [x] 6. Backend — Create forgot password and reset password endpoints. Add `ForgotPasswordRequest` and `ResetPasswordRequest` DTOs. Add `forgotPassword(email)` to ArtistAuthService with anti-enumeration (always return 200). Add `resetPassword(email, otp, newPassword)` with OTP verification, BCrypt hashing, and refresh token invalidation. Add controller endpoints. Add `deleteByArtistId` to ArtistRefreshTokenRepository. Verify build compiles.
- [x] 7. Backend — Update rate limiter for new endpoints. Update `RateLimitInterceptor.resolveGroup()` to route forgot-password/reset-password to "otp" group (5/min). Fix path prefix matching to use `/artist-auth` not `/api/artist-auth`. Verify build compiles.
- [x] 8. Frontend — Refactor OnboardingViewModel for 3-step flow. Add `currentStep`, OTP state fields, `RegistrationPhase` enum to OnboardingState. Remove old `submitWithUploads()`/`submitWithoutUploads()`/`onContinue()`. Add `proceedToStep2()`, `proceedToStep3()`, `goBackToStep()`. Add OTP methods with 60s cooldown timer. Add `register()` orchestrating: register → upload images → associate portfolio → navigate. Update constructor to inject `ArtistAuthRepository`.
- [x] 9. Frontend — Update ArtistAuthRepository with new API methods. Remove `portfolioImageUrls` from `ArtistRegisterRequestDto`. Add new DTOs: `AssociatePortfolioRequestDto`, `UpdatePricingRequestDto`, `UpdateCoverImageRequestDto`, `ForgotPasswordRequestDto`, `ResetPasswordRequestDto`. Add repository interface methods. Implement in `ArtistAuthRepositoryImpl` with authenticated Ktor HTTP calls.
- [x] 10. Frontend — Create Onboarding Step 1 screen ("Your Information"). Create `OnboardingStep1Screen.kt`. Create reusable `StepProgressIndicator` composable. Add form fields with validation wiring. Add "Next" button calling `viewModel.proceedToStep2()`. Verify build compiles.
- [x] 11. Frontend — Create Onboarding Step 2 screen ("Upload Portfolio Images"). Create `OnboardingStep2Screen.kt` with gallery picker (max 6), image preview grid with remove buttons, image counter "X/6 images", disabled picker at max, "Next" and "Back" buttons. Verify build compiles.
- [x] 12. Frontend — Create Onboarding Step 3 screen ("Verify"). Create `OnboardingStep3Screen.kt` with email OTP auto-send on entry, OTP input + verify, phone OTP section after email verified, "Resend" button with 60s cooldown countdown, "Register" button after both verified, themed progress indicator showing registration phases, error display with retry, "Back" button. Verify build compiles.
- [x] 13. Frontend — Create shared ImageViewer screen. Create `ImageViewerScreen.kt` with full-screen black background, AsyncImage (remote URLs + local URIs), close button, swipe-down dismiss gesture. Add `ImageViewer(imageUrl)` to Screen sealed class. Wire in main navigation composable. Verify build compiles.
- [x] 14. Frontend — Create ForgotPassword flow screen. Create `ForgotPasswordViewModel.kt` with 3-stage state (EMAIL → OTP → NEW_PASSWORD), cooldown timer, and API calls. Create `ForgotPasswordScreen.kt` with multi-stage UI. Add "Forgot Password?" link in ArtistLoginScreen. Register VM in DI. Verify build compiles.
- [x] 15. Frontend — Dashboard portfolio management. Refactor portfolio section to show image grid. Add "+" button when count < 6. On tap, open gallery picker (max remaining slots). Upload selected images + call associatePortfolio. Tap any image → ImageViewer. Handle loading/error states. Verify build compiles.
- [x] 16. Frontend — Dashboard cover image management. Make cover image tappable. Show AlertDialog with "View Cover Image" / "Edit Cover Image". View → ImageViewer. Edit → gallery picker → upload → updateCoverImage API. Add loading/error states in ViewModel. Verify build compiles.
- [x] 17. Frontend — Dashboard pricing edit bottom sheet. Add pencil icon on starting price card. On tap, show ModalBottomSheet with 4 pricing fields pre-populated. "Update" button validates positive integers, calls updatePricing API. On success dismiss and refresh. On failure show inline errors. Verify build compiles.
- [x] 18. Frontend/Backend — Wire navigation, DI, and remove old screens. Add new Screen types (OnboardingStep1/2/3, ForgotPassword, ImageViewer). Update main navigation to render new screens. Update Koin DI for new ViewModels. Remove/archive old OnboardingScreen and ArtistVerificationScreen. Wire ImageViewer to artist profile (customer view) portfolio/cover taps. Verify both projects compile end-to-end.

## Task Dependency Graph

```json
{
  "waves": [
    {"tasks": ["1", "2", "3", "4", "5", "6", "7"]},
    {"tasks": ["8", "9"]},
    {"tasks": ["10", "11", "12", "13", "14"]},
    {"tasks": ["15", "16", "17"]},
    {"tasks": ["18"]}
  ]
}
```

## Notes

- Backend tasks (1–7) have no dependencies on each other and can be done in parallel
- Frontend tasks (8–9) establish the foundation for all UI tasks (10–18)
- Task 18 is the final integration step that wires everything together
- Every task includes a compile verification step — code quality and robustness is enforced throughout
- The portfolio 6-image limit is enforced at 3 levels: frontend UI (picker disabled), upload endpoint (pre-check), portfolio endpoint (hard enforcement with @Transactional)
