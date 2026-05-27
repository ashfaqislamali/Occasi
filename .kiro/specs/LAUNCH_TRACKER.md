# Occasi — Launch Readiness Tracker

This file tracks all gaps identified during the launch readiness analysis, their implementation status, and the order in which they will be addressed. Each gap has a corresponding spec (or will get one when we start working on it).

## Status Legend
- ✅ Complete — Spec created, tasks implemented
- 🔧 Spec Ready — Spec created (requirements + design + tasks), not yet implemented
- 📋 Planned — Identified as a gap, spec not yet created
- ⏳ In Progress — Currently being worked on

---

## Gap Tracker

| # | Gap / Feature | Priority | Status | Spec Directory |
|---|---|---|---|---|
| 1 | Authentication & Security | Critical | ✅ Complete | `authentication-security/` |
| 2 | Booking Flow & Payments | Critical | ✅ Complete | `booking-flow-payments/` |
| 3 | Navigation Menu & Order Management | Critical | ✅ Complete | `navigation-order-management/` |
| 4 | Artist Onboarding & Dashboard | High | ✅ Complete | `artist-dashboard-panel/` |
| 5 | Booking UI Improvements | High | ✅ Complete | `booking-ui-improvements/` |
| 6 | Image Handling | High | ✅ Complete | `image-handling/` |
| 7 | Error Handling & Crash Reporting | Medium | ✅ Complete | `error-handling-crash-reporting/` |
| 8 | Input Validations | Medium | ✅ Complete | `input-validations/` |
| 9 | API Documentation (Swagger) | Low | ⏭️ Deferred (post-launch) | — |
| 10 | Testing Coverage | Low | ⏭️ Deferred (post-launch) | — |
| 11 | Production Readiness | Critical | ⏳ In Progress | — |
| 12 | Saved / Favourites | Medium | ✅ Complete | `saved-favourites/` |
| 13 | Invitation Card Ordering | High | ✅ Complete | `invitation-cards-ordering/` |
| 14 | Data Caching & Offline Support | Medium | ✅ Complete | `data-caching-offline/` |
| 15 | OTP Delivery (SMS + Email) | Critical | 📋 Planned | — |

---

## Detailed Gap Descriptions

### 1. Authentication & Security 🔧
Phone OTP login, Google Sign-In, JWT access/refresh tokens, Spring Security filter chain, CORS, role-based access (CUSTOMER/ARTIST), session persistence, logout, auth screen compilation fixes.

**What was wrong:** No real authentication — phone registration just created a user record. No tokens, no sessions, no security. Google Sign-In button did nothing. Auth screen had compilation errors.

**Spec:** `Occasi/.kiro/specs/authentication-security/`

---

### 2. Booking Flow & Payments 📋
Wire up the booking screen end-to-end with real data (design/artist context passed in), Razorpay payment gateway integration, cancellation policy (free >4hrs, 50% refund 1-4hrs, no refund <1hr), refund processing, booking confirmation.

**What is wrong:** BookingDetailsScreen has hardcoded price (₹5,000), hardcoded user details ("Jane Doe"), no ViewModel, no backend integration. "Complete Booking" button does nothing. No payment gateway. No cancellation/refund logic. Screen doesn't know what is being booked.

---

### 3. Navigation Menu & Order Management 📋
Bottom sheet profile menu (triggered by profile icon tap), order history list screen, booking detail/status view, order status tracking (PENDING → CONFIRMED → COMPLETED → CANCELLED).

**What is wrong:** No menu/navigation system beyond the home screen. No way to view past bookings. No order status tracking. Profile icon does nothing. No bottom navigation bar.

---

### 4. Artist Onboarding & Dashboard 📋
Complete artist registration backend endpoint, image upload for design portfolio, artist dashboard (bookings, earnings, profile management), artist verification workflow.

**What is wrong:** OnboardingViewModel has TODO: "Implement backend API call to save profile and designs". No backend endpoint for artist submission. No image upload. No artist dashboard after onboarding.

---

### 5. Booking UI Improvements ✅
Redesign the 3-step booking flow (date/time picker, user details form, payment summary). Decouple designs from artists (platform-owned catalog). Two booking entry flows: Artist → Choose Design → Book, and Design → Choose Artist → Book. Material3 date/time pickers, design image preview, step indicator checkmarks, validation UX improvements, View Artist/Design links on booking screen.

**What was wrong:** DateTimeStep calendar was basic text input. Designs were incorrectly linked to artists via artist_id FK. BookButton navigated with designId=0. Gallery images incorrectly navigated to booking. No proper design/artist selection flow.

**Spec:** `Occasi/.kiro/specs/booking-ui-improvements/`

---

### 6. Image Handling ✅
Image upload from device (camera/gallery), image compression before upload, cloud storage service (AWS S3), image URL generation, proper image caching strategy.

**What was wrong:** No image upload capability anywhere. Artist onboarding could select images but couldn't upload them. All images were URLs from picsum.photos (placeholder service).

**What was done:** Multipart upload endpoint (`POST /api/images/upload`) with size/format validation, AWS S3 storage service (replacing initial Firebase attempt — Blaze plan required), KMP expect/actual `ImageCompressor` (Android: Bitmap, iOS: UIImage) for client-side JPEG compression to ≤1 MB, Ktor multipart upload with progress tracking, sequential upload orchestration in `OnboardingViewModel`, `ImageUploadHint` composable, 10 property-based tests covering all correctness properties. S3 is disabled by default (`aws.s3.enabled=false`) until AWS credentials are configured.

**Spec:** `Occasi/.kiro/specs/image-handling/`

---

### 7. Error Handling & Crash Reporting ✅
Global error handling middleware (backend), user-friendly error messages, network error handling, timeout handling, crash reporting (Firebase Crashlytics), structured logging, reusable error UI.

**What was wrong:** Generic error messages. No error logging/analytics. Exceptions bubble up as raw 500s on backend. No crash reporting. No retry logic for transient failures. No offline detection.

**What was done:**
- **Backend:** Created `ErrorResponse` DTO and `ErrorCode` enum with 26 error codes mapped to HTTP statuses. Refactored `GlobalExceptionHandler` to return structured `{"error": "...", "code": "ERROR_CODE"}` responses with WARN logging for 4xx and ERROR logging for 5xx (no stack trace leakage). Added `logback-spring.xml` with dev (human-readable) and prod (JSON) profiles. Added `RequestLoggingFilter` with configurable HTTP request/response logging and Authorization header redaction. 3 property tests + 6 unit tests.
- **Frontend:** Added `ErrorResponseDto`, `ApiException`, and `ErrorMapper` with user-friendly messages for all 26 error codes. Added `HttpTimeout` (15s/30s/20s) and retry with exponential backoff (1s/2s/4s, max 3 retries, no POST retry) to `ApiClient`. Added error response parsing for 4xx/5xx. Added `CrashlyticsReporter` expect/actual (Android: Firebase SDK, iOS: stub). Added `ConnectivityMonitor` expect/actual (Android: ConnectivityManager, iOS: NWPathMonitor). Added global `CoroutineExceptionHandler` and Android `Thread.UncaughtExceptionHandler`. Updated all 9 repositories with error mapping, offline detection, and Crashlytics logging. Updated all ViewModels with breadcrumb logging and `setUserId` after auth. Added `ErrorStateView` composable replacing inline error UI across 6 screens. 5 property/unit test files.

**Spec:** `Occasi/.kiro/specs/error-handling-crash-reporting/`

---

### 8. Input Validations ✅
Comprehensive input validation across all forms — phone number, email, name, address, OTP, price, quantity. Backend request validation with Jakarta Bean Validation. Frontend real-time validation with debounce. Input sanitization against XSS.

**What was wrong:** Minimal validation. No email format validation. No comprehensive field validation on booking or onboarding forms. Backend controllers accepted any input. No XSS protection.

**What was done:**
- **Backend:** Created `InputSanitizer` utility to strip HTML/script tags before persistence. Added Jakarta Bean Validation annotations (`@NotBlank`, `@Pattern`, `@Size`, `@Email`, `@Min`, `@Max`) to all request DTOs (Auth, ArtistAuth, Booking, CardOrder, CardReview). Added `@Valid` to all controller endpoints. Integrated sanitization in service layer (BookingService, ArtistAuthService, CardOrderService, CardReviewService). Property-based test for sanitizer (Kotest, 100 iterations). 120 backend tests passing.
- **Frontend:** Created `ValidationEngine` object in `commonMain` with 7 pure validation functions (phone, email, name, address, OTP, price, quantity). Created `ValidatedTextField` composable with inline error display, `AnimatedVisibility` fade transitions, focus-lost detection, and `liveRegion` accessibility. Created `DebouncedValidator` with 300ms coroutine-based debounce and immediate mode. Created `FieldKeys` constants. Integrated validation into all 6 screens (Auth, OTP, Booking Creation, Artist Onboarding, Card Order, Profile Edit) with consistent pattern: `fieldErrors` map, `touchedFields` set, `isFormValid` derived property, submit-button gating. Property tests for all 9 correctness properties (700+ iterations total). Unit tests for debounce timing and cancellation. 410 frontend tests passing.

**Spec:** `Occasi/.kiro/specs/input-validations/`

---

### 9. API Documentation (Swagger) 📋
OpenAPI/Swagger setup for all backend endpoints. API versioning strategy. Request/response documentation.

**What is wrong:** No API documentation at all. No Swagger UI. No way for frontend devs to discover available endpoints.

---

### 10. Testing Coverage 📋
Unit tests for all services, integration tests for controllers, UI tests for critical flows, increase overall test coverage to 70%+.

**What is wrong:** Only property-based tests for mappers and some ViewModels. No integration tests. No UI tests. No backend service tests beyond auth.

---

### 11. Production Readiness ⏳
Database migration (Flyway), environment configuration (dev/staging/prod profiles), logging configuration, monitoring, CI/CD pipeline, Docker containerization, rate limiting, security headers, input sanitization.

**What was wrong:** H2 file-based database (not production-grade). No environment profiles. No database migrations. No CI/CD. No Docker. No rate limiting. No monitoring.

**Current progress:**
- ✅ EC2 instance (t3.micro, ap-south-1) — running, SSH access confirmed
- ✅ RDS PostgreSQL (db.t4g.micro, ap-south-1) — status: Available
- ✅ EC2 ↔ RDS security group connectivity established
- ✅ Java 17 (Corretto) installed on EC2
- ✅ JAR built and uploaded to EC2 (`/home/ec2-user/occasi.jar`)
- ✅ Flyway disabled, Hibernate ddl-auto=update managing schema
- ✅ All 13 database tables created by Hibernate
- ✅ .env file configured (DB, JWT, placeholders for Google/Razorpay/S3)
- ✅ systemd service created and enabled (auto-restart on boot)
- ✅ Port 8080 open — app reachable from internet
- ✅ App running successfully on `http://13.201.66.163:8080`
- 📋 Google OAuth Client ID (Web type) — not yet created
- 📋 Razorpay keys — not yet obtained
- 📋 AWS S3 bucket + IAM credentials — not yet set up
- 📋 OTP delivery (SMS/Email via SNS/SES) — not yet set up
- 📋 Domain name + HTTPS (optional for launch) — not planned yet
- 📋 CI/CD pipeline — deferred post-launch

---

### 13. Invitation Card Ordering ✅
Full invitation card ordering system: model restructure, card ordering (sample + bulk), customer reviews, 3-step order flow, email/phone OTP verification, profile management.

**What was wrong:** InvitationCard entity had deprecated fields (priceRange, width, height, paperType, printQuality, isCustomizable). No ordering capability. No reviews. No payment integration for cards. Card detail screen showed hardcoded data.

**What was done:**
- **Backend:** Restructured InvitationCard entity (finish, printType, availableSizes, averageRating, reviewCount). Created CardOrder entity with OrderStatus lifecycle and Razorpay integration. Created CardReview entity with overall + category ratings and eligibility checks. Added email OTP verification endpoints. Added user profile update endpoint. 17 property-based tests (Kotest).
- **Frontend:** 3-step card order flow (Review Order → Your Details → Payment) with quantity selector, size picker, order summary. Card detail screen with descriptive specs table, customer reviews, order/sample buttons. WriteReviewScreen with star ratings. CardOrderHistoryScreen and CardOrderDetailScreen with status timeline. Email/phone OTP verification inline in order flow and edit profile. Profile fields read-only when already set. 4 frontend property tests.

**Spec:** `Occasi/.kiro/specs/invitation-cards-ordering/`

---

### 14. Data Caching & Offline Support ✅
Persistent local caching with SQLDelight, cache-first-then-network strategy, offline mode with banner, ETag/Last-Modified conditional requests, configurable TTL, cache invalidation on mutations.

**What was wrong:** App used volatile in-memory caches lost on restart. No HTTP response caching. Error states shown when device is offline. Every screen load required a network request. No stale-while-revalidate pattern.

**What was done:**
- **Backend:** Added `CacheConfig` with `ConcurrentMapCacheManager` (7 cache names). Added `ETagConfig` with `ShallowEtagHeaderFilter` for list endpoints. Added `@Cacheable`/`@CacheEvict` annotations to all services (HennaArtist, HennaDesign, InvitationCard, Booking). Added `Last-Modified` header and `If-Modified-Since` handling to list controllers (304 Not Modified). 2 property tests (ETag, If-Modified-Since) + 8 unit tests.
- **Frontend:** Added SQLDelight database (`CacheEntry` table) with `DatabaseDriverFactory` expect/actual (Android/iOS). Created `LocalCacheManager`, `CacheTtl` (1h lists, 24h details), and `CacheKeys` utilities. Added `getWithEtag`/`getWithEtagResponse` to `ApiClient`. Refactored all 4 repositories (HennaArtist, HennaDesign, InvitationCards, Booking) to `Flow<Result<T>>` with cache-first-then-network pattern. Added cache invalidation on booking create/cancel and `clearAll()` on logout. Created `OfflineBanner` composable integrated into 4 main screens. Added connectivity-restore auto-refresh in all ViewModels. Wired DI (DatabaseDriverFactory + LocalCacheManager in platform modules). 12 property tests (Properties 1-10) + 11 unit tests.

**Spec:** `Occasi/.kiro/specs/data-caching-offline/`

---

## Implementation Order Rationale

1. **Auth** — Foundation for everything. Can't have bookings without knowing who the user is.
2. **Booking & Payments** — Core business flow. Users need to be able to book and pay.
3. **Navigation & Orders** — Users need to see their bookings and navigate the app properly.
4. **Artist Onboarding** — Supply side. Artists need to register and manage their profiles.
5. **Booking UI** — Polish the booking experience after the flow works end-to-end.
6. **Image Handling** — Required for artist portfolio uploads and real product images.
7. **Error Handling** — Stability and user experience improvements.
8. **Validations** — Data integrity and security hardening.
9. **API Docs** — Developer experience and maintainability.
10. **Testing** — Quality assurance before launch.
11. **Production Readiness** — Final deployment preparation.

---

### 15. OTP Delivery (SMS + Email) 📋
Replace the fake `LoggingOtpProvider` and `LoggingEmailOtpProvider` (which only print OTPs to server logs) with real delivery integrations.

**What is wrong:** Both OTP providers are stubs — they log the OTP to the console instead of sending it. In production, no user will ever receive an OTP, making the entire auth flow and email verification for card orders completely broken.

**What needs to be done:**
- **SMS OTP:** Integrate AWS SNS (or Twilio) to send real SMS messages
- **Email OTP:** Integrate AWS SES (or SendGrid) to send real emails
- Add provider config (credentials, sender address) to prod environment profile
- Keep `LoggingOtpProvider` active for dev profile only
