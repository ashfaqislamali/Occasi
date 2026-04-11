# Design Document: Artist Dashboard Panel

## Overview

This design introduces a complete, independent artist authentication and dashboard system to the Occasi marketplace. Artists and Users (customers) are entirely separate entities — no `artistId` on User, no role field linking them, no shared auth. The HennaArtist entity gains a `passwordHash` field and its own JWT-based email+password authentication via dedicated `/artist-auth` endpoints. The customer auth system (OTP + Google Sign-In via the User entity) remains completely untouched.

The system adds: an Artist Login screen, an updated onboarding flow with a separate verification screen (email OTP + phone OTP), an Artist Dashboard with tab-based booking management, an Artist Profile screen, a separate ArtistTokenStore, and session-aware splash routing that checks artist sessions first.

### Key Design Decisions

1. **Completely separate auth systems**: Artists authenticate via email+password against HennaArtist.passwordHash. Customers authenticate via OTP/Google against User. No shared entities, no role field bridging them. The ArtistAuthService is a new service class that does not touch UserRepository or AuthService.

2. **Separate ArtistTokenStore**: A new `expect/actual` class `ArtistTokenStore` uses the same platform mechanism (SharedPreferences on Android, NSUserDefaults on iOS) but with a distinct preferences file (`"artist_auth_tokens"`) and distinct keys. This ensures clearing artist tokens never affects customer tokens and vice versa.

3. **Separate ArtistRefreshToken entity**: Artist refresh tokens are stored in a dedicated `artist_refresh_tokens` table with a `@ManyToOne` to HennaArtist (not User). This keeps the two token stores completely independent at the database level.

4. **Two-screen registration flow**: Screen 1 (Onboarding) collects name, phone, email, portfolio images, and password. Screen 2 (ArtistVerificationScreen) collects email OTP and phone OTP. Both must be verified before the backend registers the artist. This is a new `Screen.ArtistVerification` in the navigation system.

5. **Reuse existing JwtService signing key**: Artist JWTs use the same HMAC-SHA256 signing key as customer JWTs (from `jwt.secret`), but the claims contain `artistId` instead of `userId`, and `type: "artist"` instead of a role claim. The `JwtAuthFilter` is updated to recognize both token types.

6. **Booking categorization is client-side**: The backend returns all bookings for an artist sorted by `scheduledDateTime` descending. The frontend `ArtistDashboardViewModel` categorizes them into Today's/Ongoing, Upcoming, and Past/Completed based on date and status.

## Architecture

### System Architecture

```mermaid
graph TD
    subgraph "KMP Compose Frontend"
        A[SplashScreen] --> B{ArtistTokenStore has session?}
        B -->|Yes| C[ArtistDashboard]
        B -->|No| D{CustomerTokenStore has session?}
        D -->|Yes| E[Home]
        D -->|No| F[AuthScreen]
        F -->|Continue as Artist| G[ArtistLoginScreen]
        G -->|Register| H[OnboardingScreen]
        H -->|Continue| I[ArtistVerificationScreen]
        I -->|Verified| C
        G -->|Login| C
        C -->|Profile icon| J[ArtistProfileScreen]
        C -->|Switch to User| F
    end
```

### Backend Architecture

```mermaid
graph TD
    subgraph "Spring Boot Backend"
        A[SecurityFilterChain + JwtAuthFilter] --> B[ArtistAuthController]
        A --> C[Existing Controllers]
        B --> D[ArtistAuthService]
        D --> E[JwtService - shared signing key]
        D --> F[OtpService - reused]
        D --> G[HennaArtistRepository]
        D --> H[ArtistRefreshTokenRepository]
        C --> I[BookingController - new artist endpoint]
        I --> J[BookingService]
    end
```

### Artist Registration Flow

```mermaid
sequenceDiagram
    participant App as Mobile App
    participant OS as OnboardingScreen
    participant VS as ArtistVerificationScreen
    participant API as ApiClient
    participant BE as ArtistAuthController
    participant AS as ArtistAuthService

    Note over OS: Screen 1: Onboarding
    OS->>OS: Collect name, phone, email, portfolio images, password
    OS->>OS: Validate all fields + password >= 8 chars
    OS->>App: Navigate to ArtistVerificationScreen

    Note over VS: Screen 2: Verification
    VS->>API: POST /artist-auth/send-email-otp {email}
    API->>BE: Forward
    BE->>AS: sendEmailOtp(email)
    AS-->>BE: OTP sent
    BE-->>API: {message: "OTP sent"}

    VS->>API: POST /artist-auth/send-phone-otp {phone}
    API->>BE: Forward
    BE->>AS: sendPhoneOtp(phone)
    AS-->>BE: OTP sent
    BE-->>API: {message: "OTP sent"}

    VS->>VS: Artist enters email OTP + phone OTP
    VS->>API: POST /artist-auth/verify-email-otp {email, otp}
    API->>BE: Forward
    BE->>AS: verifyEmailOtp(email, otp)
    AS-->>BE: Verified

    VS->>API: POST /artist-auth/verify-phone-otp {phone, otp}
    API->>BE: Forward
    BE->>AS: verifyPhoneOtp(phone, otp)
    AS-->>BE: Verified

    Note over VS: Both verified → register
    VS->>API: POST /artist-auth/register {name, email, phone, password, portfolioImageUrls}
    API->>BE: Forward
    BE->>AS: registerArtist(request)
    AS->>AS: Check email not taken
    AS->>AS: Hash password with bcrypt
    AS->>AS: Create HennaArtist + portfolio images
    AS->>AS: Generate artist JWT tokens
    AS-->>BE: {accessToken, refreshToken, artist}
    BE-->>API: 201 Created
    API-->>App: Save to ArtistTokenStore
    App->>App: Navigate to ArtistDashboard (clear back stack)
```

### Artist Login Flow

```mermaid
sequenceDiagram
    participant App as ArtistLoginScreen
    participant API as ApiClient
    participant BE as ArtistAuthController
    participant AS as ArtistAuthService

    App->>API: POST /artist-auth/login {email, password}
    API->>BE: Forward
    BE->>AS: login(email, password)
    AS->>AS: Find HennaArtist by email
    AS->>AS: Verify password against passwordHash (bcrypt)
    AS->>AS: Generate artist JWT tokens
    AS->>AS: Store ArtistRefreshToken
    AS-->>BE: {accessToken, refreshToken, artist}
    BE-->>API: 200 OK
    API-->>App: Save to ArtistTokenStore
    App->>App: Navigate to ArtistDashboard
```


## Components and Interfaces

### Backend Components

#### 1. ArtistAuthController (New)

```kotlin
@RestController
@RequestMapping("/artist-auth")
class ArtistAuthController(private val artistAuthService: ArtistAuthService) {

    @PostMapping("/login")
    fun login(@RequestBody request: ArtistLoginRequest): ResponseEntity<ArtistAuthResponse>

    @PostMapping("/register")
    fun register(@RequestBody request: ArtistRegisterRequest): ResponseEntity<ArtistAuthResponse>

    @PostMapping("/send-email-otp")
    fun sendEmailOtp(@RequestBody request: SendEmailOtpRequest): ResponseEntity<MessageResponse>

    @PostMapping("/verify-email-otp")
    fun verifyEmailOtp(@RequestBody request: VerifyEmailOtpRequest): ResponseEntity<MessageResponse>

    @PostMapping("/send-phone-otp")
    fun sendPhoneOtp(@RequestBody request: SendPhoneOtpRequest): ResponseEntity<MessageResponse>

    @PostMapping("/verify-phone-otp")
    fun verifyPhoneOtp(@RequestBody request: VerifyPhoneOtpRequest): ResponseEntity<MessageResponse>

    @PostMapping("/refresh")
    fun refreshToken(@RequestBody request: ArtistRefreshTokenRequest): ResponseEntity<TokenResponse>

    @PostMapping("/logout")
    fun logout(@RequestBody request: ArtistLogoutRequest): ResponseEntity<MessageResponse>
}
```

#### 2. ArtistAuthService (New)

Orchestrates artist authentication — completely independent from the customer `AuthService`:

- `login(email, password)`: Finds HennaArtist by email, verifies bcrypt password, generates artist JWT pair, stores ArtistRefreshToken
- `registerArtist(request)`: Checks email uniqueness, hashes password with bcrypt, creates HennaArtist with portfolio images, generates artist JWT pair
- `sendEmailOtp(email)`: Delegates to OtpService (reuses existing OTP infrastructure, stores OTP keyed by email)
- `verifyEmailOtp(email, otp)`: Delegates to OtpService verification
- `sendPhoneOtp(phone)`: Delegates to OtpService (stores OTP keyed by phone)
- `verifyPhoneOtp(phone, otp)`: Delegates to OtpService verification
- `refreshToken(refreshToken)`: Validates ArtistRefreshToken from DB, generates new access token
- `logout(refreshToken)`: Deletes ArtistRefreshToken from DB

```kotlin
@Service
class ArtistAuthService(
    private val hennaArtistRepository: HennaArtistRepository,
    private val artistRefreshTokenRepository: ArtistRefreshTokenRepository,
    private val otpService: OtpService,
    private val jwtService: JwtService,
    private val passwordEncoder: BCryptPasswordEncoder
) {
    // Artist JWT generation uses JwtService with artistId claim
    fun generateArtistAccessToken(artist: HennaArtist): String
    fun generateArtistRefreshToken(artist: HennaArtist): String
}
```

Note: The `OtpService` is reused for both email and phone OTP. The existing `OtpRecord` entity stores OTPs keyed by a `phone` field — we reuse this field for email OTPs as well (it's just a string identifier). The `OtpProvider` interface already abstracts the delivery mechanism.

#### 3. HennaArtist Entity (Updated)

Add `passwordHash` field:

```kotlin
@Entity
data class HennaArtist(
    // ... existing fields ...
    var passwordHash: String? = null  // nullable for backward compat with existing seeded artists
) {
    // ... existing relationships unchanged ...
}
```

#### 4. ArtistRefreshToken Entity (New)

```kotlin
@Entity
@Table(name = "artist_refresh_tokens")
data class ArtistRefreshToken(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var token: String,
    @ManyToOne
    @JoinColumn(name = "artist_id")
    var artist: HennaArtist,
    var expiresAt: LocalDateTime,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
```

#### 5. ArtistRefreshTokenRepository (New)

```kotlin
@Repository
interface ArtistRefreshTokenRepository : JpaRepository<ArtistRefreshToken, Long> {
    fun findByToken(token: String): ArtistRefreshToken?
    fun deleteByToken(token: String)
    fun deleteByArtist(artist: HennaArtist)
}
```

#### 6. HennaArtistRepository (Updated)

Add `findByEmail` query:

```kotlin
@Repository
interface HennaArtistRepository : JpaRepository<HennaArtist, Long> {
    fun findByEmail(email: String): HennaArtist?
}
```

#### 7. JwtService (Updated)

Add artist-specific token generation methods that put `artistId` and `type: "artist"` in claims:

```kotlin
fun generateArtistAccessToken(artist: HennaArtist): String {
    val now = Date()
    return Jwts.builder()
        .subject(artist.id.toString())
        .claim("artistId", artist.id)
        .claim("type", "artist")
        .issuedAt(now)
        .expiration(Date(now.time + accessTokenExpiry))
        .signWith(signingKey)
        .compact()
}

fun generateArtistRefreshToken(artist: HennaArtist): String {
    val now = Date()
    return Jwts.builder()
        .subject(artist.id.toString())
        .claim("type", "artist")
        .issuedAt(now)
        .expiration(Date(now.time + refreshTokenExpiry))
        .signWith(signingKey)
        .compact()
}

fun getArtistIdFromToken(token: String): Long? {
    val claims = validateToken(token) ?: return null
    return claims["artistId"]?.let { (it as Number).toLong() }
}

fun getTokenType(token: String): String? {
    val claims = validateToken(token) ?: return null
    return claims["type"] as? String
}
```

#### 8. SecurityConfig (Updated)

Add `/artist-auth/**` to permitted endpoints:

```kotlin
.requestMatchers("/artist-auth/**").permitAll()
```

#### 9. BookingController (Updated)

Add artist-specific booking endpoint:

```kotlin
@GetMapping("/artist/{artistId}")
fun getArtistBookings(@PathVariable artistId: Long): ResponseEntity<List<BookingResponse>>
```

This endpoint requires a valid artist JWT token. The `BookingService` fetches bookings via `bookingRepository.findByArtistIdOrderByScheduledDateTimeDesc(artistId)`.

#### 10. BookingRepository (Updated)

Add sorted artist query:

```kotlin
fun findByArtistIdOrderByScheduledDateTimeDesc(artistId: Long): List<Booking>
```

### Frontend Components

#### 1. ArtistTokenStore (New, expect/actual)

```kotlin
// commonMain
expect class ArtistTokenStore {
    fun saveAccessToken(token: String)
    fun saveRefreshToken(token: String)
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun clearTokens()
    fun hasTokens(): Boolean

    fun saveArtistId(id: Long)
    fun saveArtistName(name: String)
    fun saveArtistEmail(email: String)
    fun getArtistId(): Long?
    fun getArtistName(): String?
    fun getArtistEmail(): String?
}
```

- Android: `SharedPreferences("artist_auth_tokens", MODE_PRIVATE)` with keys prefixed `artist_`
- iOS: `NSUserDefaults` with keys prefixed `artist_`
- Completely separate from the customer `TokenStore("auth_tokens")`

#### 2. ArtistAuthRepository (New)

```kotlin
interface ArtistAuthRepository {
    suspend fun login(email: String, password: String): Result<ArtistAuthTokens>
    suspend fun register(request: ArtistRegisterRequestDto): Result<ArtistAuthTokens>
    suspend fun sendEmailOtp(email: String): Result<Unit>
    suspend fun verifyEmailOtp(email: String, otp: String): Result<Unit>
    suspend fun sendPhoneOtp(phone: String): Result<Unit>
    suspend fun verifyPhoneOtp(phone: String, otp: String): Result<Unit>
    suspend fun refreshToken(): Result<String>
    suspend fun logout(): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getAccessToken(): String?
}
```

Implementation uses `ApiClient` to call `/artist-auth/*` endpoints and persists tokens in `ArtistTokenStore`.

#### 3. Screen Sealed Class (Updated)

```kotlin
sealed class Screen {
    // ... existing screens ...
    data object ArtistLogin : Screen()
    data object ArtistDashboard : Screen()
    data object ArtistProfile : Screen()
    data class ArtistVerification(
        val fullName: String,
        val phone: String,
        val email: String,
        val password: String,
        val portfolioImageUrls: List<String>
    ) : Screen()
}
```

#### 4. ArtistLoginViewModel (New)

```kotlin
class ArtistLoginViewModel(
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {
    val uiState: StateFlow<ArtistLoginUiState>

    fun login(email: String, password: String)
}

sealed interface ArtistLoginUiState {
    data object Idle : ArtistLoginUiState
    data object Loading : ArtistLoginUiState
    data object Success : ArtistLoginUiState
    data class Error(val message: String) : ArtistLoginUiState
}
```

#### 5. ArtistLoginScreen (New)

Compose screen with:
- Email input field
- Password input field
- "Login" button
- "Register as Artist" link → navigates to Onboarding
- Inline error display
- On success → navigate to ArtistDashboard

#### 6. OnboardingScreen (Updated)

The existing onboarding screen gains:
- Password input field (with confirmation field)
- Password validation (minimum 8 characters)
- "Continue" button now navigates to `Screen.ArtistVerification` instead of directly registering
- Passes all collected data (name, phone, email, password, portfolioImageUrls) to the verification screen

#### 7. ArtistVerificationScreen (New)

A new screen at `Screen.ArtistVerification`:
- Email OTP input field + "Send OTP" / "Resend" button
- Phone OTP input field + "Send OTP" / "Resend" button
- Both OTPs must be verified (green checkmark indicator per field)
- "Finish" button (enabled only when both verified)
- On finish: calls `/artist-auth/register` with all data → saves tokens → navigates to ArtistDashboard (clears back stack)

#### 8. ArtistVerificationViewModel (New)

```kotlin
class ArtistVerificationViewModel(
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {
    val uiState: StateFlow<ArtistVerificationUiState>

    fun sendEmailOtp(email: String)
    fun verifyEmailOtp(email: String, otp: String)
    fun sendPhoneOtp(phone: String)
    fun verifyPhoneOtp(phone: String, otp: String)
    fun register(request: ArtistRegisterRequestDto)
}

data class ArtistVerificationUiState(
    val emailOtp: String = "",
    val phoneOtp: String = "",
    val emailVerified: Boolean = false,
    val phoneVerified: Boolean = false,
    val emailOtpSent: Boolean = false,
    val phoneOtpSent: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val registrationSuccess: Boolean = false
)
```

#### 9. ArtistDashboardViewModel (New)

```kotlin
class ArtistDashboardViewModel(
    private val artistTokenStore: ArtistTokenStore,
    private val bookingRepository: BookingRepository
) : ViewModel() {
    val uiState: StateFlow<ArtistDashboardUiState>

    fun loadBookings()
    fun switchToUserAccount()
}

data class ArtistDashboardUiState(
    val artistName: String = "",
    val selectedTab: Int = 0,  // 0=Today, 1=Upcoming, 2=Past
    val todayBookings: List<BookingDetail> = emptyList(),
    val upcomingBookings: List<BookingDetail> = emptyList(),
    val pastBookings: List<BookingDetail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

Booking categorization logic (pure function, testable):
- **Today's/Ongoing**: `scheduledDateTime` is today OR `bookingStatus == IN_PROGRESS`
- **Upcoming**: `scheduledDateTime` is after today AND `bookingStatus` is PENDING or CONFIRMED
- **Past/Completed**: `bookingStatus` is COMPLETED or CANCELLED, OR `scheduledDateTime` is before today with a terminal status

#### 10. ArtistDashboardScreen (New)

Compose screen with:
- Top bar: artist name (from ArtistTokenStore), profile icon, "Switch to User Account" button
- Tab row: Today's/Ongoing | Upcoming | Past/Completed
- Booking cards list per tab
- Empty state per tab
- Booking card tap → navigate to existing `BookingDetailView(bookingId)`

#### 11. ArtistProfileViewModel (New)

```kotlin
class ArtistProfileViewModel(
    private val artistTokenStore: ArtistTokenStore,
    private val hennaArtistRepository: HennaArtistRepository
) : ViewModel() {
    val uiState: StateFlow<ArtistProfileUiState>

    fun loadProfile()
}

sealed interface ArtistProfileUiState {
    data object Loading : ArtistProfileUiState
    data class Success(
        val name: String,
        val email: String,
        val phone: String,
        val city: String,
        val portfolioImages: List<String>
    ) : ArtistProfileUiState
    data class Error(val message: String) : ArtistProfileUiState
}
```

#### 12. ArtistProfileScreen (New)

Compose screen with:
- Back button → ArtistDashboard
- Artist name, email, phone, city display
- Portfolio images grid
- Empty state for zero portfolio images

#### 13. SplashViewModel (Updated)

Updated to check artist session first:

```kotlin
class SplashViewModel(
    private val checkSessionUseCase: CheckSessionUseCase,
    private val artistTokenStore: ArtistTokenStore,
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {
    // Priority: artist session > customer session > auth screen
    private fun checkSession() {
        viewModelScope.launch {
            // 1. Check artist session
            if (artistTokenStore.hasTokens()) {
                if (artistTokenStore.getAccessToken() != null) {
                    _uiState.value = SplashUiState.NavigateToArtistDashboard
                    return@launch
                }
                // Try refresh
                val refreshResult = artistAuthRepository.refreshToken()
                if (refreshResult.isSuccess) {
                    _uiState.value = SplashUiState.NavigateToArtistDashboard
                    return@launch
                }
            }
            // 2. Check customer session (existing logic)
            val hasCustomerSession = checkSessionUseCase()
            _uiState.value = if (hasCustomerSession) {
                SplashUiState.NavigateToHome
            } else {
                SplashUiState.NavigateToAuth
            }
        }
    }
}
```

New state added: `SplashUiState.NavigateToArtistDashboard`

#### 14. Koin DI Updates

```kotlin
// New registrations
singleOf(::ArtistTokenStore)
singleOf(::ArtistAuthRepositoryImpl) bind ArtistAuthRepository::class
viewModelOf(::ArtistLoginViewModel)
viewModelOf(::ArtistVerificationViewModel)
viewModelOf(::ArtistDashboardViewModel)
viewModelOf(::ArtistProfileViewModel)
```

## Data Models

### Backend Models

#### HennaArtist Entity (Updated)

```kotlin
@Entity
data class HennaArtist(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var name: String,
    var email: String,
    var mobileNumber: String,
    var cityName: String,
    var location: String,
    var rating: Short = 0,
    var reviews: Int = 0,
    var coverImage: String? = null,
    var startingPrice: Int = 0,
    var passwordHash: String? = null  // NEW — bcrypt hash, nullable for existing records
) {
    @OneToMany(mappedBy = "artist", cascade = [CascadeType.ALL])
    @JsonManagedReference
    var designs: List<HennaDesign> = ArrayList()

    @OneToMany(mappedBy = "artist", cascade = [CascadeType.ALL])
    @JsonManagedReference("artist-portfolio")
    var portfolioImages: List<ArtistPortfolioImage> = ArrayList()
}
```

#### ArtistRefreshToken Entity (New)

```kotlin
@Entity
@Table(name = "artist_refresh_tokens")
data class ArtistRefreshToken(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var token: String,
    @ManyToOne
    @JoinColumn(name = "artist_id")
    var artist: HennaArtist,
    var expiresAt: LocalDateTime,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
```

### Backend DTOs (New)

```kotlin
// Requests
data class ArtistLoginRequest(val email: String, val password: String)

data class ArtistRegisterRequest(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val portfolioImageUrls: List<String> = emptyList()
)

data class SendEmailOtpRequest(val email: String)
data class VerifyEmailOtpRequest(val email: String, val otp: String)
data class SendPhoneOtpRequest(val phone: String)
data class VerifyPhoneOtpRequest(val phone: String, val otp: String)
data class ArtistRefreshTokenRequest(val refreshToken: String)
data class ArtistLogoutRequest(val refreshToken: String)

// Responses
data class ArtistAuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val artist: ArtistDto
)

data class ArtistDto(
    val id: Long,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val cityName: String
)
```

### Frontend DTOs (New)

```kotlin
@Serializable
data class ArtistLoginRequestDto(val email: String, val password: String)

@Serializable
data class ArtistRegisterRequestDto(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val portfolioImageUrls: List<String> = emptyList()
)

@Serializable
data class SendEmailOtpRequestDto(val email: String)

@Serializable
data class VerifyEmailOtpRequestDto(val email: String, val otp: String)

@Serializable
data class SendPhoneOtpRequestDto(val phone: String)

@Serializable
data class VerifyPhoneOtpRequestDto(val phone: String, val otp: String)

@Serializable
data class ArtistRefreshTokenRequestDto(val refreshToken: String)

@Serializable
data class ArtistLogoutRequestDto(val refreshToken: String)

@Serializable
data class ArtistAuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val artist: ArtistResponseDto
)

@Serializable
data class ArtistResponseDto(
    val id: Long,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val cityName: String
)

@Serializable
data class ArtistAuthTokens(
    val accessToken: String,
    val refreshToken: String
)
```

### Frontend Domain Models

No new domain models needed — the existing `HennaArtist` domain model and `BookingDetail` model are reused. The `ArtistTokenStore` stores artist metadata (id, name, email) directly.

### Configuration Properties Additions

```properties
# BCrypt (Spring Security provides BCryptPasswordEncoder, no extra config needed)
# The existing jwt.secret, jwt.access-token-expiry, jwt.refresh-token-expiry are reused for artist tokens
```

### New Backend Dependencies

```kotlin
// build.gradle.kts — BCryptPasswordEncoder is already available via spring-boot-starter-security
// No new dependencies needed
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Artist login credential validation

*For any* registered HennaArtist with a known email and password, calling POST /artist-auth/login with the correct email and password shall return a 200 response with valid artist JWT tokens. For any email not matching a HennaArtist record, or any correct email with an incorrect password, the endpoint shall return a 401 response with no tokens.

**Validates: Requirements 3.1, 3.5, 3.6**

### Property 2: Artist JWT token claims contain artistId and type

*For any* HennaArtist, the generated artist access token shall contain an `artistId` claim equal to the artist's ID and a `type` claim equal to `"artist"`. The token shall NOT contain a `userId` or `role` claim. The token shall be verifiable using the same HMAC-SHA256 signing key.

**Validates: Requirements 3.7**

### Property 3: Artist token persistence round-trip

*For any* pair of access token and refresh token strings, and any artist metadata (artistId, name, email), saving them to the ArtistTokenStore and then reading them back shall return the exact same values.

**Validates: Requirements 2.4, 4.11, 10.1**

### Property 4: Artist and customer token store independence

*For any* combination of artist tokens and customer tokens, saving artist tokens to ArtistTokenStore and customer tokens to TokenStore, then clearing ArtistTokenStore, shall leave all customer tokens in TokenStore unchanged. Conversely, clearing TokenStore shall leave all artist tokens in ArtistTokenStore unchanged.

**Validates: Requirements 10.1, 10.2, 10.3, 6.3**

### Property 5: Artist login input validation

*For any* email string that is empty or blank, OR any password string that is empty or blank, the ArtistLoginViewModel shall reject the login attempt without making any network request. For any non-blank email and non-blank password, the login request shall proceed.

**Validates: Requirements 2.7**

### Property 6: Artist registration password validation

*For any* password string shorter than 8 characters, the onboarding validation shall reject the submission. For any password string of 8 or more characters, the password validation shall pass.

**Validates: Requirements 4.14**

### Property 7: Artist registration creates artist with hashed password and returns tokens

*For any* valid ArtistRegisterRequest with non-blank name, email, mobileNumber, and password (≥8 chars), registering via POST /artist-auth/register shall create a HennaArtist record where `BCrypt.matches(originalPassword, storedPasswordHash)` returns true, and the response shall contain valid artist JWT tokens and artist profile data matching the request fields.

**Validates: Requirements 4.9, 4.10**

### Property 8: Duplicate artist email returns 409

*For any* email that already belongs to an existing HennaArtist, attempting to register a new artist with the same email via POST /artist-auth/register shall return a 409 Conflict status code.

**Validates: Requirements 4.13**

### Property 9: Artist token refresh returns new access token

*For any* valid, non-expired artist refresh token stored in the ArtistRefreshToken table, submitting it to POST /artist-auth/refresh shall return a new valid artist access token. For any expired or non-existent refresh token, the endpoint shall return 401.

**Validates: Requirements 3.2**

### Property 10: Artist logout invalidates refresh token

*For any* authenticated artist with a valid refresh token, calling POST /artist-auth/logout with that refresh token shall delete it from the database. A subsequent refresh attempt with the same token shall return 401.

**Validates: Requirements 3.3**

### Property 11: Splash routing priority

*For any* combination of ArtistTokenStore state and customer TokenStore state, the SplashViewModel shall navigate to: (1) ArtistDashboard if ArtistTokenStore has a valid session (access token or refreshable token), (2) Home if customer TokenStore has a valid session, (3) Auth screen if neither has a valid session. Artist session is always checked first.

**Validates: Requirements 5.1, 5.2, 5.3, 5.4, 5.5, 5.6**

### Property 12: Booking categorization

*For any* list of bookings with various scheduledDateTime values and bookingStatus values, the categorization function shall place each booking into exactly one category: Today's/Ongoing (scheduledDateTime is today OR status is IN_PROGRESS), Upcoming (scheduledDateTime is after today AND status is PENDING or CONFIRMED), or Past/Completed (status is COMPLETED or CANCELLED, or scheduledDateTime is before today with a terminal status). Every booking shall appear in exactly one category.

**Validates: Requirements 6.4, 7.4**

### Property 13: Artist bookings endpoint returns only that artist's bookings

*For any* artistId with associated bookings in the database, GET /bookings/artist/{artistId} shall return only bookings where the artist field matches the given artistId. No bookings belonging to other artists shall be included.

**Validates: Requirements 7.1**

### Property 14: Artist bookings sorted by scheduledDateTime descending

*For any* artist with multiple bookings, the list returned by GET /bookings/artist/{artistId} shall be sorted by scheduledDateTime in descending order (most recent first).

**Validates: Requirements 7.5**

### Property 15: Booking card data completeness

*For any* BookingDetail, the mapped booking card data shall contain non-null values for: customerName, designName, scheduledDateTime, bookingStatus, and price.

**Validates: Requirements 8.1**

### Property 16: Artist profile data completeness

*For any* HennaArtist fetched from the backend, the ArtistProfileUiState.Success shall contain the artist's name, email, phone (mobileNumber), city (cityName), and the complete list of portfolio image URLs.

**Validates: Requirements 9.1, 9.2, 9.5**

### Property 17: Artist login error propagation

*For any* error message returned by the backend on a failed login attempt, the ArtistLoginViewModel shall set the error in the UI state and shall NOT trigger navigation away from the login screen.

**Validates: Requirements 2.5**

### Property 18: Non-existent artist returns 404 for bookings

*For any* artistId that does not correspond to an existing HennaArtist, GET /bookings/artist/{artistId} shall return a 404 status code.

**Validates: Requirements 7.7**

## Error Handling

### Backend Error Handling

| Scenario | HTTP Status | Response Body |
|---|---|---|
| Artist login with non-existent email | 401 Unauthorized | `{"message": "Invalid email or password"}` |
| Artist login with wrong password | 401 Unauthorized | `{"message": "Invalid email or password"}` |
| Artist registration with duplicate email | 409 Conflict | `{"message": "An artist with this email already exists"}` |
| Artist registration with missing required fields | 400 Bad Request | `{"message": "Name, email, mobile number, and password are required"}` |
| Artist registration with password < 8 chars | 400 Bad Request | `{"message": "Password must be at least 8 characters"}` |
| Invalid/expired artist refresh token | 401 Unauthorized | `{"message": "Session expired. Please log in again."}` |
| Invalid email OTP | 401 Unauthorized | `{"message": "Invalid OTP"}` |
| Invalid phone OTP | 401 Unauthorized | `{"message": "Invalid OTP"}` |
| Expired OTP | 401 Unauthorized | `{"message": "OTP has expired. Please request a new one."}` |
| OTP send failure | 503 Service Unavailable | `{"message": "Unable to send OTP. Please try again later."}` |
| Artist bookings for non-existent artist | 404 Not Found | `{"message": "Artist not found"}` |
| Missing artist JWT on protected endpoint | 401 Unauthorized | `{"message": "Authentication required"}` |

New exceptions added to `GlobalExceptionHandler`:
- `ArtistNotFoundException` → 404
- `DuplicateArtistEmailException` → 409
- `InvalidArtistCredentialsException` → 401
- `InvalidArtistRefreshTokenException` → 401

### Frontend Error Handling

- **Login errors**: Displayed inline via `ArtistLoginUiState.Error` — email/password validation errors shown before network call, backend errors shown after
- **Registration errors**: Displayed via `ArtistVerificationUiState.error` — duplicate email (409) shown as "This email is already registered"
- **OTP errors**: Displayed inline on ArtistVerificationScreen — wrong OTP, expired OTP
- **Token refresh failure**: On splash, falls through to customer session check. On dashboard API call, clears artist tokens and navigates to auth
- **Network errors**: Caught in ArtistAuthRepositoryImpl, surfaced as `Result.failure` with user-friendly messages
- **Booking fetch errors**: Displayed via `ArtistDashboardUiState.error` with retry option
- **Profile fetch errors**: Displayed via `ArtistProfileUiState.Error` with retry option

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` for both backend (JVM) and frontend (KMP common).

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each test is tagged with a comment referencing the design property:
```
// Feature: artist-dashboard-panel, Property {N}: {property_text}
```

### Property Tests

| Property | Test Location | Generator Strategy |
|---|---|---|
| P1: Login credential validation | `ArtistAuthServicePropertyTest` | Generate random email/password pairs, register artists, test correct/incorrect credentials |
| P2: JWT claims contain artistId | `JwtServicePropertyTest` | Generate random HennaArtist objects, create tokens, decode and verify claims |
| P3: Token persistence round-trip | `ArtistTokenStorePropertyTest` | Generate random token strings and metadata, save/load, assert equality |
| P4: Token store independence | `ArtistTokenStorePropertyTest` | Generate random artist+customer tokens, save both, clear one, verify other unchanged |
| P5: Login input validation | `ArtistLoginViewModelPropertyTest` | Generate random strings including empty/blank, verify validation result |
| P6: Password length validation | `OnboardingViewModelPropertyTest` | Generate random strings of various lengths, verify validation matches length >= 8 |
| P7: Registration + password hash | `ArtistAuthServicePropertyTest` | Generate random valid registration requests, verify bcrypt match and response fields |
| P8: Duplicate email 409 | `ArtistAuthServicePropertyTest` | Register artist, attempt duplicate, verify 409 |
| P9: Token refresh | `ArtistAuthControllerPropertyTest` | Generate valid refresh tokens, call refresh, verify new access token |
| P10: Logout invalidation | `ArtistAuthControllerPropertyTest` | Login, logout, attempt refresh, verify 401 |
| P11: Splash routing | `SplashViewModelPropertyTest` | Generate all combinations of artist/customer token states, verify navigation target |
| P12: Booking categorization | `ArtistDashboardViewModelPropertyTest` | Generate random bookings with various dates/statuses, verify categorization |
| P13: Artist bookings filtering | `BookingServicePropertyTest` | Create bookings for multiple artists, query per artist, verify only matching bookings returned |
| P14: Bookings sorted descending | `BookingServicePropertyTest` | Create bookings with random dates, fetch, verify descending order |
| P15: Booking card completeness | `ArtistDashboardViewModelPropertyTest` | Generate random BookingDetail objects, verify all required fields present in card data |
| P16: Profile data completeness | `ArtistProfileViewModelPropertyTest` | Generate random artist data, verify all fields present in Success state |
| P17: Login error propagation | `ArtistLoginViewModelPropertyTest` | Generate random error messages, mock failed login, verify error in state and no navigation |
| P18: Non-existent artist 404 | `BookingControllerPropertyTest` | Generate random non-existent IDs, call endpoint, verify 404 |

### Unit Tests

Unit tests complement property tests for specific examples, edge cases, and integration points:

- **Backend**:
  - `ArtistAuthController`: Integration test for full login flow (register → login → get tokens → use on protected endpoint)
  - `ArtistAuthController`: Integration test for full registration flow (send OTPs → verify OTPs → register → get tokens)
  - `SecurityConfig`: Verify `/artist-auth/**` endpoints are accessible without auth token
  - `BookingController`: Verify GET /bookings/artist/{artistId} requires auth
  - Edge cases: empty portfolio images on registration, artist with no bookings

- **Frontend**:
  - `ArtistLoginScreen`: Verify UI elements (email field, password field, login button, register link)
  - `ArtistVerificationScreen`: Verify both OTP fields, send buttons, finish button enabled only when both verified
  - `ArtistDashboardScreen`: Verify tab layout, top bar elements, empty states
  - `ArtistProfileScreen`: Verify back button, placeholder for zero images
  - `AppNavigator`: Verify navigation to new screens and back stack clearing on "Switch to User Account"

### Test Organization

```
Backend:
  application/src/test/kotlin/com/occasi/application/
    service/ArtistAuthServicePropertyTest.kt    — Properties 1, 7, 8
    service/JwtServicePropertyTest.kt           — Property 2 (extend existing)
    service/BookingServicePropertyTest.kt       — Properties 13, 14
    controller/ArtistAuthControllerTest.kt      — Properties 9, 10, integration tests
    controller/BookingControllerTest.kt         — Property 18

Frontend:
  Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/
    data/local/ArtistTokenStorePropertyTest.kt              — Properties 3, 4
    presentation/artist/ArtistLoginViewModelPropertyTest.kt — Properties 5, 17
    presentation/artist/ArtistDashboardViewModelPropertyTest.kt — Properties 12, 15
    presentation/artist/ArtistProfileViewModelPropertyTest.kt   — Property 16
    presentation/onboarding/OnboardingViewModelPropertyTest.kt  — Property 6
    presentation/splash/SplashViewModelPropertyTest.kt          — Property 11
```
