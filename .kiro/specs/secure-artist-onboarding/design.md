# Technical Design: Secure Artist Onboarding

## Overview

This feature restructures the artist onboarding from a single-screen flow into a secure 3-step wizard (info → image selection → verification + registration). The critical change: image uploads now happen *after* registration using JWT authentication, closing the current security gap where `/api/images/upload` is publicly accessible. Additional features include dashboard portfolio/cover image management, editable pricing, a shared full-screen image viewer, and a forgot-password flow.

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Frontend (KMP Compose)                        │
│                                                                 │
│  OnboardingStep1Screen ─► OnboardingStep2Screen ─► OnboardingStep3Screen
│         │                        │                       │
│         └────────── OnboardingViewModel (shared) ────────┘
│                              │
│  ArtistDashboardScreen ◄─── ArtistDashboardViewModel
│  ForgotPasswordScreen  ◄─── ForgotPasswordViewModel
│  ImageViewerScreen     ◄─── (stateless, receives URL)
└────────────────────┬────────────────────────────────────────────┘
                     │ Ktor HTTP Client
                     ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Backend (Spring Boot 3.5)                     │
│                                                                 │
│  /artist-auth/register ──────► ArtistAuthService                │
│  /artist-auth/portfolio ─────► ArtistPortfolioService (NEW)     │
│  /artist-auth/pricing ───────► ArtistPricingService (NEW)       │
│  /artist-auth/cover-image ───► ArtistProfileService (NEW)       │
│  /artist-auth/forgot-password ► ArtistAuthService               │
│  /artist-auth/reset-password ─► ArtistAuthService               │
│  /api/images/upload ─────────► S3StorageService (now auth'd)    │
│                                                                 │
│  SecurityConfig: /api/images/** → authenticated                 │
│  RateLimitInterceptor: otp group for forgot-password            │
└──────────────┬──────────────────────────┬───────────────────────┘
               │                          │
               ▼                          ▼
        ┌────────────┐           ┌─────────────────┐
        │  AWS S3    │           │  PostgreSQL/RDS  │
        │  (images)  │           │  (artist data)   │
        └────────────┘           └─────────────────┘
```

**Flow summary:**
1. Artist fills info (Step 1) → selects images locally (Step 2) → verifies OTPs + registers (Step 3)
2. Registration returns JWT tokens
3. Frontend uploads images to `/api/images/upload` with JWT Bearer token
4. Frontend calls `/artist-auth/portfolio` to associate uploaded S3 URLs with the artist
5. Navigate to dashboard

---

## Components and Interfaces

### New API Endpoints

### POST /artist-auth/portfolio

Associates uploaded S3 image URLs with the authenticated artist's portfolio.

**Auth:** Bearer JWT (required)  
**Rate limit:** `auth` group (10/min)

```json
// Request
{
  "imageUrls": ["https://s3.../img1.jpg", "https://s3.../img2.jpg"]
}

// Response 201 Created
{
  "message": "Portfolio updated",
  "totalImages": 4
}

// Error 400
{
  "error": "Maximum portfolio image limit of 6 reached"
}

// Error 401 — missing/invalid JWT
```

**Backend logic:**
1. Extract artist ID from JWT
2. Count existing `ArtistPortfolioImage` rows for this artist
3. If `existing + newUrls.size > 6` → reject with 400
4. Create `ArtistPortfolioImage` entities for each URL, associate with artist
5. Return total count

---

### PUT /artist-auth/pricing

Update the authenticated artist's pricing tiers.

**Auth:** Bearer JWT (required)  
**Rate limit:** `auth` group (10/min)

```json
// Request
{
  "pricingTiers": {
    "SIMPLE": 500,
    "MID": 1000,
    "COMPLEX": 2000,
    "BRIDAL": 5000
  }
}

// Response 200
{
  "message": "Pricing updated",
  "startingPrice": 500
}

// Error 400
{
  "error": "All pricing values must be positive integers"
}
```

**Backend logic:**
1. Extract artist ID from JWT
2. Validate all values > 0
3. Upsert `ArtistPricing` rows (delete existing, insert new — within transaction)
4. Update `HennaArtist.startingPrice` to minimum of provided prices
5. Return updated starting price

---

### PUT /artist-auth/cover-image

Update the authenticated artist's cover image URL.

**Auth:** Bearer JWT (required)  
**Rate limit:** `auth` group (10/min)

```json
// Request
{
  "coverImageUrl": "https://s3.../cover.jpg"
}

// Response 200
{
  "message": "Cover image updated",
  "coverImageUrl": "https://s3.../cover.jpg"
}
```

**Backend logic:**
1. Extract artist ID from JWT
2. Update `HennaArtist.coverImage` field
3. Cover image does NOT count toward portfolio limit

---

### POST /artist-auth/forgot-password

Sends a password reset OTP to the provided email. Uses anti-enumeration pattern.

**Auth:** None (public)  
**Rate limit:** `otp` group (5/min)

```json
// Request
{
  "email": "artist@example.com"
}

// Response 200 (always, whether email exists or not)
{
  "message": "If this email is registered, an OTP has been sent"
}
```

**Backend logic:**
1. Look up artist by email
2. If found → generate OTP, store in same OTP table used for registration, send via email service
3. If not found → return same 200 response (anti-enumeration)
4. OTP expires after existing TTL (e.g., 10 minutes)

---

### POST /artist-auth/reset-password

Resets the artist's password after OTP verification.

**Auth:** None (public)  
**Rate limit:** `otp` group (5/min)

```json
// Request
{
  "email": "artist@example.com",
  "otp": "123456",
  "newPassword": "securepass123"
}

// Response 200
{
  "message": "Password reset successfully"
}

// Error 400
{
  "error": "Invalid or expired OTP"
}

// Error 400
{
  "error": "Password must be between 8 and 128 characters"
}
```

**Backend logic:**
1. Verify OTP for email (same verification logic as registration OTP)
2. Validate `newPassword` (8–128 chars)
3. Hash with BCrypt via `passwordEncoder`
4. Update `HennaArtist.passwordHash`
5. Invalidate all existing refresh tokens for this artist (force re-login on other devices)

---

## Modified Endpoints

### /artist-auth/register — Remove portfolioImageUrls

**Current:** Accepts `portfolioImageUrls` in request body and creates `ArtistPortfolioImage` entries during registration.

**New:** Remove `portfolioImageUrls` from the request DTO. Portfolio images are now associated post-registration via `POST /artist-auth/portfolio`.

```kotlin
// Before
data class ArtistRegisterRequest(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val coverImage: String? = null,
    val portfolioImageUrls: List<String> = emptyList(), // REMOVE
    val pricingTiers: Map<String, Int>? = null
)

// After
data class ArtistRegisterRequest(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val coverImage: String? = null,
    val pricingTiers: Map<String, Int>? = null
)
```

The `ArtistAuthService.registerArtist()` logic that creates `ArtistPortfolioImage` entities from `portfolioImageUrls` is removed.

---

### /api/images/upload — Add Portfolio Count Validation

**Current:** Accepts multipart upload, stores in S3, returns URL. No portfolio limit check.

**New:** Before uploading, check the authenticated artist's current portfolio count. If at 6, reject.

```kotlin
@PostMapping("/upload")
fun uploadImage(
    @RequestParam("file") file: MultipartFile,
    authentication: Authentication  // NEW: injected by Spring Security
): ResponseEntity<Any> {
    // ... existing validation (empty, content type, size) ...

    // NEW: Portfolio limit check
    val artistId = (authentication.principal as Long)
    val currentCount = portfolioImageRepository.countByArtistId(artistId)
    if (currentCount >= 6) {
        return ResponseEntity.badRequest()
            .body(mapOf("error" to "Maximum portfolio image limit of 6 reached"))
    }

    // ... existing S3 upload logic ...
}
```

Note: This is a soft check. The hard enforcement is in `POST /artist-auth/portfolio`. The upload endpoint check provides early feedback.

---

### SecurityConfig — Revert /api/images/** to Authenticated

```kotlin
// Before
.requestMatchers("/api/images/**").permitAll()

// After — REMOVE this line entirely
// /api/images/** will fall through to .anyRequest().authenticated()
```

This means the `JwtAuthFilter` will validate the Bearer token before the request reaches `ImageUploadController`.

---

## Frontend Architecture

### 3-Step Onboarding Structure

```
Screen.OnboardingStep1  ──►  Screen.OnboardingStep2  ──►  Screen.OnboardingStep3
     (info form)              (image picker)              (OTP verify + register + upload)
         ◄──────────────────────  ◄──────────────────────
                    (back navigation preserves state)
```

**Step indicator:** A composable `StepProgressIndicator(currentStep: Int, totalSteps: Int = 3)` displayed at the top of each step screen.

**Navigation:** Each step is a separate `Screen` in the sealed class. Back navigation uses `AppNavigator.goBack()`. The shared `OnboardingViewModel` (scoped to the onboarding flow via Koin) persists state across steps.

---

### OnboardingViewModel Refactoring

The existing `OnboardingViewModel` is restructured:

- **Remove:** `submitWithUploads()`, `submitWithoutUploads()`, `onContinue()` — upload logic moves to Step 3
- **Keep:** All field update handlers, validation logic, blur handlers, `DebouncedValidator`
- **Add:** Step-specific navigation methods, OTP state, registration + upload orchestration

```kotlin
class OnboardingViewModel(
    private val imageUploadRepository: ImageUploadRepository,
    private val imageCompressor: ImageCompressor,
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    // Step 1 → Step 2 navigation (validates info fields)
    fun proceedToStep2(): Boolean { ... }

    // Step 2 → Step 3 navigation (validates at least 1 image selected)
    fun proceedToStep3(): Boolean { ... }

    // Step 3: OTP, register, upload orchestration
    fun sendEmailOtp() { ... }
    fun verifyEmailOtp(otp: String) { ... }
    fun sendPhoneOtp() { ... }
    fun verifyPhoneOtp(otp: String) { ... }
    fun register() { ... }  // register → upload images → associate portfolio → navigate
}
```

---

### New Screen Definitions

```kotlin
sealed class Screen {
    // ... existing screens ...

    // Replace existing Onboarding with 3 steps
    data object OnboardingStep1 : Screen()  // "Your Information"
    data object OnboardingStep2 : Screen()  // "Upload Portfolio Images"
    data object OnboardingStep3 : Screen()  // "Verify"

    // New screens
    data object ForgotPassword : Screen()
    data object ResetPassword : Screen()
    data class ImageViewer(val imageUrl: String) : Screen()
}
```

The existing `Screen.Onboarding` and `Screen.ArtistVerification` are removed/replaced.

---

### Screen Responsibilities

| Screen | Responsibility |
|--------|---------------|
| `OnboardingStep1Screen` | Form fields: name, email, phone, password, confirm password, city, pricing tiers. "Next" validates and calls `viewModel.proceedToStep2()` |
| `OnboardingStep2Screen` | Image picker grid (max 6), image counter, remove buttons, preview. "Next" validates ≥1 image and calls `viewModel.proceedToStep3()` |
| `OnboardingStep3Screen` | Email OTP → Phone OTP → Register button. Shows progress: "Registering..." → "Uploading portfolio..." → navigate to dashboard |
| `ForgotPasswordScreen` | Email input → submit → OTP input → new password fields → submit |
| `ResetPasswordScreen` | (Combined into ForgotPasswordScreen as a multi-stage flow) |
| `ImageViewerScreen` | Full-screen image display, close/back button, swipe-to-dismiss |

---

### Shared ImageViewer Component

```kotlin
@Composable
fun ImageViewerScreen(imageUrl: String, onDismiss: () -> Unit) {
    // Full-screen Box with:
    // - AsyncImage (coil/kamel) loading from URL or local URI
    // - TopAppBar with close/back icon
    // - Swipe-down gesture detector for dismiss
    // - Black background
}
```

**Usage locations:**
- Dashboard: portfolio image tap → `ImageViewer(url)`
- Dashboard: "View Cover Image" → `ImageViewer(coverUrl)`
- Artist profile (customer view): portfolio/cover image tap → `ImageViewer(url)`

---

### Dashboard Modifications

**Portfolio section:**
- Display grid of portfolio images
- If count < 6: show "+" button at the end of the grid
- "+" opens gallery picker (remaining slots = 6 - current)
- On selection: upload → call `/artist-auth/portfolio`
- Tapping any image → navigate to `ImageViewer`

**Cover image:**
- Tapping cover image → `AlertDialog` with "View Cover Image" / "Edit Cover Image"
- "View" → `ImageViewer(coverUrl)`
- "Edit" → gallery picker → upload → call `PUT /artist-auth/cover-image`

**Pricing card:**
- Show pencil/edit icon on the starting price card
- Tap → `ModalBottomSheet` with 4 pricing fields (Simple, Mid, Complex, Bridal)
- Pre-populated with current values
- "Update" button → validate → call `PUT /artist-auth/pricing`
- On success → dismiss sheet, refresh dashboard data

---

### Forgot Password Flow

```
ArtistLoginScreen
    └─► "Forgot Password?" link
         └─► ForgotPasswordScreen
              ├─ Stage 1: Email input + "Send OTP" button
              ├─ Stage 2: OTP input + resend with cooldown
              └─ Stage 3: New password + confirm + "Reset" button
                   └─► Success → navigate to ArtistLogin with snackbar
```

**ForgotPasswordViewModel:**
```kotlin
data class ForgotPasswordState(
    val email: String = "",
    val otp: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val stage: ForgotPasswordStage = ForgotPasswordStage.EMAIL,
    val isLoading: Boolean = false,
    val error: String? = null,
    val cooldownSeconds: Int = 0
)

enum class ForgotPasswordStage { EMAIL, OTP, NEW_PASSWORD }
```

---

## Data Models

### New Backend DTOs

```kotlin
// Portfolio association
data class AssociatePortfolioRequest(
    val imageUrls: List<String>
)

data class PortfolioResponse(
    val message: String,
    val totalImages: Int
)

// Pricing update
data class UpdatePricingRequest(
    val pricingTiers: Map<String, Int>  // "SIMPLE" → 500, "MID" → 1000, etc.
)

data class PricingResponse(
    val message: String,
    val startingPrice: Int
)

// Cover image update
data class UpdateCoverImageRequest(
    val coverImageUrl: String
)

data class CoverImageResponse(
    val message: String,
    val coverImageUrl: String
)

// Forgot/Reset password
data class ForgotPasswordRequest(
    @field:NotBlank @field:Email
    val email: String
)

data class ResetPasswordRequest(
    @field:NotBlank @field:Email
    val email: String,
    @field:NotBlank
    val otp: String,
    @field:Size(min = 8, max = 128)
    val newPassword: String
)
```

---

### Modified Frontend DTOs

```kotlin
// Remove portfolioImageUrls from register request
@Serializable
data class ArtistRegisterRequestDto(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val coverImage: String? = null,
    val pricingTiers: Map<String, Int>? = null
    // portfolioImageUrls REMOVED
)

// New DTOs
@Serializable
data class AssociatePortfolioRequestDto(val imageUrls: List<String>)

@Serializable
data class UpdatePricingRequestDto(val pricingTiers: Map<String, Int>)

@Serializable
data class UpdateCoverImageRequestDto(val coverImageUrl: String)

@Serializable
data class ForgotPasswordRequestDto(val email: String)

@Serializable
data class ResetPasswordRequestDto(
    val email: String,
    val otp: String,
    val newPassword: String
)
```

---

### Modified OnboardingState

```kotlin
data class OnboardingState(
    // Existing fields (unchanged)
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val profilePhoto: String? = null,
    val city: String = "",
    val pricingSimple: String = "",
    val pricingMid: String = "",
    val pricingComplex: String = "",
    val pricingBridal: String = "",
    val portfolioImages: List<String> = emptyList(),  // local URIs/base64
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet(),
    val passwordError: String? = null,

    // Step 3: OTP state (NEW)
    val currentStep: Int = 1,
    val emailOtpSent: Boolean = false,
    val emailVerified: Boolean = false,
    val phoneOtpSent: Boolean = false,
    val phoneVerified: Boolean = false,
    val otpCooldownSeconds: Int = 0,

    // Step 3: Registration + upload state (RESTRUCTURED)
    val registrationPhase: RegistrationPhase = RegistrationPhase.IDLE,
    val uploadStates: List<ImageUploadState> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class RegistrationPhase {
    IDLE,
    REGISTERING,
    UPLOADING_PORTFOLIO,
    ASSOCIATING_PORTFOLIO,
    COMPLETE
}
```

---

## Security Considerations

### Authentication Changes
- `/api/images/**` reverts to authenticated (remove `permitAll()`)
- New endpoints `/artist-auth/portfolio`, `/artist-auth/pricing`, `/artist-auth/cover-image` require JWT
- `/artist-auth/forgot-password` and `/artist-auth/reset-password` remain public but rate-limited

### Rate Limiting
| Endpoint | Group | Limit |
|----------|-------|-------|
| `POST /artist-auth/forgot-password` | `otp` | 5/min per IP |
| `POST /artist-auth/reset-password` | `otp` | 5/min per IP |
| `POST /artist-auth/portfolio` | `auth` | 10/min per IP + user |
| `PUT /artist-auth/pricing` | `auth` | 10/min per IP + user |
| `PUT /artist-auth/cover-image` | `auth` | 10/min per IP + user |

Update `RateLimitInterceptor.resolveGroup()`:
```kotlin
private fun resolveGroup(path: String): String = when {
    path.contains("forgot-password") || path.contains("reset-password") ||
    path.contains("send-otp") || path.contains("send-email-otp") -> "otp"
    path.startsWith("/artist-auth") || path.startsWith("/auth") -> "auth"
    else -> "api"
}
```

### Anti-Enumeration
- `POST /artist-auth/forgot-password` always returns 200 with generic message regardless of whether email exists
- No timing difference between found/not-found cases (always perform OTP generation work or equivalent delay)

### JWT Validation
- `JwtAuthFilter` extracts artist ID from token for all authenticated endpoints
- Portfolio/pricing/cover-image endpoints use the JWT artist ID (not a request body field) to prevent IDOR
- Refresh token invalidation on password reset forces re-authentication

### Frontend OTP Cooldown
- 60-second cooldown timer after any OTP send (email, phone, forgot-password)
- Countdown displayed as "Resend in Xs"
- Timer runs client-side; backend OTP TTL is the source of truth for expiration

---

## Correctness Properties

### Property 1: Portfolio Limit Invariant
An artist can never have more than 6 portfolio images in the database, regardless of how many upload or association requests are made concurrently.
**Validates: Requirements 5.1, 5.2**

### Property 2: Authentication Invariant
No image upload can succeed without a valid JWT token after the SecurityConfig change is deployed.
**Validates: Requirements 6.1, 6.2**

### Property 3: OTP Single-Use
Each OTP can only be used once for verification (password reset or onboarding). After verification, the OTP record is consumed/deleted.
**Validates: Requirements 4.3, 11.4**

### Property 4: Password Hash Irreversibility
The raw password is never stored — only the BCrypt hash. Password reset replaces the hash; it never reveals the old password.
**Validates: Requirements 11.7**

### Property 5: Cover Image Independence
Cover image operations never affect the portfolio image count, and portfolio operations never affect the cover image.
**Validates: Requirements 5.3, 8.5**

### Property 6: Step Data Preservation
Navigating backward through onboarding steps does not lose any previously entered data or selected images.
**Validates: Requirements 1.4**

---

## Error Handling

| Scenario | Backend Response | Frontend Behavior |
|----------|-----------------|-------------------|
| Upload with no JWT | 401 Unauthorized | Show login prompt or "Session expired" |
| Upload with artist at 6 images | 400 "Maximum portfolio image limit of 6 reached" | Show inline error, disable upload button |
| S3 upload failure | 500 "Failed to upload image" | Show retry button for failed image |
| Invalid pricing values | 400 "All pricing values must be positive integers" | Show inline field errors |
| Forgot password with unknown email | 200 (generic message) | Show "Check your email" regardless |
| Invalid/expired OTP | 400 "Invalid or expired OTP" | Show error, allow retry |
| Registration with duplicate email | 409 "Artist with this email already exists" | Show error, allow correction |
| Network timeout during upload | Client-side timeout | Show retry for failed uploads, preserve successful ones |

---

## Testing Strategy

**Backend:**
- Unit tests for portfolio limit enforcement (countByArtistId, edge case at exactly 6)
- Unit tests for pricing update validation (negative values, zero, missing tiers)
- Unit tests for forgot-password (found/not-found email, OTP expiry)
- Integration tests for SecurityConfig (verify 401 on unauthenticated image upload)
- Property tests for password reset (any valid password passes, any <8 char fails)

**Frontend:**
- ViewModel tests for step navigation (proceedToStep2 validates, proceedToStep3 validates images)
- ViewModel tests for OTP cooldown timer behavior
- ViewModel tests for registration phase state transitions
- UI tests for image counter (verify "6/6" disables picker)
- UI tests for pricing bottom sheet validation

---

## Traceability

| Design Component | Requirements |
|-----------------|--------------|
| 3-step screen structure + step indicator | Req 1 (AC 1.1–1.5) |
| OnboardingStep1Screen (info fields + validation) | Req 2 (AC 2.1–2.4) |
| OnboardingStep2Screen (image picker, 6 limit, counter) | Req 3 (AC 3.1–3.5) |
| OnboardingStep3Screen (OTP → register → upload → portfolio) | Req 4 (AC 4.1–4.6) |
| `POST /artist-auth/portfolio` + upload endpoint limit check | Req 5 (AC 5.1–5.3) |
| SecurityConfig: remove permitAll for `/api/images/**` | Req 6 (AC 6.1–6.2) |
| Dashboard "+" button + gallery picker + upload flow | Req 7 (AC 7.1–7.4) |
| Cover image dialog + viewer + edit flow | Req 8 (AC 8.1–8.5) |
| Pricing bottom sheet + `PUT /artist-auth/pricing` | Req 9 (AC 9.1–9.8) |
| ImageViewerScreen (shared composable) | Req 10 (AC 10.1–10.5) |
| ForgotPasswordScreen + `POST /artist-auth/forgot-password` + `POST /artist-auth/reset-password` | Req 11 (AC 11.1–11.9) |
| OTP cooldown timer (all flows) | Req 12 (AC 12.1–12.4) |
