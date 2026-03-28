# Design Document: Authentication & Security

## Overview

This design introduces real authentication and security to the Occasi marketplace, replacing the current placeholder flow (phone registration creates a user record with no verification, no tokens, no session). The system will support two login methods — phone-based OTP and Google Sign-In — both producing JWT access/refresh token pairs. The backend gains Spring Security with a JWT filter chain, CORS configuration, and role-based access control (CUSTOMER / ARTIST). The frontend gains an OTP verification screen, platform-specific secure token storage, automatic token attachment and refresh in the API client, and session-aware splash routing.

### Key Design Decisions

1. **OTP storage in H2**: OTP codes are stored in the existing H2 database with expiry timestamps rather than using Redis/in-memory cache. This keeps the stack simple and consistent with the current persistence approach. A scheduled cleanup task purges expired OTPs.

2. **HMAC-SHA256 for JWT signing**: Symmetric signing is simpler to configure and sufficient for a single-backend deployment. The secret is stored in `application.properties` (and overridden via environment variables in production).

3. **Refresh token stored in DB**: Refresh tokens are persisted in a `refresh_tokens` table so they can be explicitly invalidated on logout. This is critical for Requirement 10.

4. **Platform `expect/actual` for token storage**: KMP's expect/actual mechanism provides `SharedPreferences` on Android and `NSUserDefaults` on iOS for persisting tokens, matching the existing `BASE_URL` pattern in the codebase.

5. **Ktor `HttpClientPlugin` for auth interceptor**: A custom Ktor plugin attaches the Bearer token and handles 401 → refresh → retry logic transparently, keeping repository code unchanged.

6. **OTP_Provider as an interface**: The SMS gateway is abstracted behind an interface so the backend can use a logging-only stub in development and swap in a real provider (Twilio, MSG91, etc.) in production.

## Architecture

```mermaid
sequenceDiagram
    participant App as Mobile App
    participant API as ApiClient (Ktor)
    participant BE as Spring Boot Backend
    participant DB as H2 Database
    participant Google as Google OAuth
    participant SMS as OTP Provider

    Note over App: Phone OTP Flow
    App->>API: POST /auth/send-otp {phone}
    API->>BE: Forward request
    BE->>DB: Store OTP with expiry
    BE->>SMS: Send OTP via provider
    BE-->>API: {message: "OTP sent"}
    API-->>App: Show OTP Screen

    App->>API: POST /auth/verify-otp {phone, otp}
    API->>BE: Forward request
    BE->>DB: Validate OTP, find/create user
    BE-->>API: {accessToken, refreshToken, user}
    API-->>App: Store tokens, navigate Home

    Note over App: Google Sign-In Flow
    App->>Google: Platform-native Google Sign-In
    Google-->>App: Google ID Token
    App->>API: POST /auth/google {idToken}
    API->>BE: Forward request
    BE->>Google: Verify ID token
    BE->>DB: Find/create user by email
    BE-->>API: {accessToken, refreshToken, user}
    API-->>App: Store tokens, navigate Home

    Note over App: Authenticated Request
    App->>API: GET /designs (auto-attaches Bearer token)
    API->>BE: Authorization: Bearer <accessToken>
    BE->>BE: JwtAuthFilter validates token
    BE-->>API: 200 OK + data

    Note over App: Token Refresh
    App->>API: Request returns 401
    API->>BE: POST /auth/refresh {refreshToken}
    BE->>DB: Validate refresh token
    BE-->>API: {accessToken}
    API->>BE: Retry original request
    BE-->>API: 200 OK + data
```

### Backend Architecture

```mermaid
graph TD
    subgraph "Spring Boot Backend"
        A[SecurityFilterChain] --> B[JwtAuthFilter]
        B --> C[AuthController]
        B --> D[Existing Controllers]
        C --> E[AuthService]
        E --> F[JwtService]
        E --> G[OtpService]
        E --> H[GoogleAuthService]
        E --> I[UserRepository]
        G --> J[OtpRepository]
        G --> K[OtpProvider Interface]
        F --> L[RefreshTokenRepository]
    end
    
    subgraph "External"
        K --> M[SMS Gateway / Stub]
        H --> N[Google OAuth2 Servers]
    end
```

### Frontend Architecture

```mermaid
graph TD
    subgraph "KMP Compose Frontend"
        A[SplashScreen] --> B{Token exists?}
        B -->|Yes, valid| C[HomeScreen]
        B -->|Yes, expired access| D[Silent Refresh]
        D -->|Success| C
        D -->|Fail| E[AuthScreen]
        B -->|No| E
        E -->|Phone submit| F[OtpScreen]
        E -->|Google Sign-In| G[Google Flow]
        F -->|OTP verified| H[TokenStore.save]
        G -->|Token received| H
        H --> C
    end

    subgraph "Data Layer"
        I[AuthRepository] --> J[ApiClient + AuthPlugin]
        J --> K[TokenStore expect/actual]
    end
```

## Components and Interfaces

### Backend Components

#### 1. AuthController
New REST controller at `/auth` with four endpoints:

```kotlin
@RestController
@RequestMapping("/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("/send-otp")
    fun sendOtp(@RequestBody request: SendOtpRequest): ResponseEntity<MessageResponse>

    @PostMapping("/verify-otp")
    fun verifyOtp(@RequestBody request: VerifyOtpRequest): ResponseEntity<AuthResponse>

    @PostMapping("/google")
    fun googleSignIn(@RequestBody request: GoogleSignInRequest): ResponseEntity<AuthResponse>

    @PostMapping("/refresh")
    fun refreshToken(@RequestBody request: RefreshTokenRequest): ResponseEntity<TokenResponse>

    @PostMapping("/logout")
    fun logout(@RequestBody request: LogoutRequest): ResponseEntity<MessageResponse>
}
```

#### 2. AuthService
Orchestrates authentication logic:
- `sendOtp(phone)`: Validates phone, generates 6-digit OTP, stores with 5-min expiry, delegates to OtpProvider
- `verifyOtp(phone, otp)`: Validates OTP, finds or creates User, generates JWT pair, stores refresh token
- `googleSignIn(idToken)`: Verifies Google ID token, finds or creates User by email, generates JWT pair
- `refreshToken(refreshToken)`: Validates refresh token from DB, issues new access token
- `logout(refreshToken)`: Deletes refresh token from DB

#### 3. JwtService
Handles JWT creation and validation:
- `generateAccessToken(user)`: Creates 15-min token with userId and role claims
- `generateRefreshToken(user)`: Creates 7-day token
- `validateToken(token)`: Parses and validates, returns claims or null
- `getUserIdFromToken(token)`: Extracts user ID claim
- `getRoleFromToken(token)`: Extracts role claim

#### 4. OtpService
Manages OTP lifecycle:
- `generateAndSend(phone)`: Creates OTP, persists to DB, sends via OtpProvider
- `verify(phone, otp)`: Checks OTP matches and hasn't expired, deletes on success

#### 5. OtpProvider (Interface)
```kotlin
interface OtpProvider {
    fun sendOtp(phone: String, otp: String): Boolean
}
```
- `LoggingOtpProvider`: Development stub that logs OTP to console
- Production implementation swappable via Spring profile

#### 6. GoogleAuthService
- `verifyIdToken(idToken)`: Calls Google's tokeninfo endpoint or uses Google API client library to verify the token, returns email/name/sub

#### 7. JwtAuthFilter (OncePerRequestFilter)
- Extracts Bearer token from Authorization header
- Validates via JwtService
- Sets `SecurityContextHolder` with user principal (userId + role)
- Skips auth endpoints and H2 console

#### 8. SecurityConfig
```kotlin
@Configuration
@EnableWebSecurity
class SecurityConfig {
    @Bean
    fun securityFilterChain(http: HttpSecurity, jwtAuthFilter: JwtAuthFilter): SecurityFilterChain
    // Permits: /auth/**, /h2-console/**
    // Requires auth: everything else
    // Disables CSRF (stateless JWT)
    // Adds JwtAuthFilter before UsernamePasswordAuthenticationFilter
}
```

#### 9. CorsConfig
```kotlin
@Configuration
class CorsConfig : WebMvcConfigurer {
    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/**")
            .allowedOrigins("*") // configurable via properties
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("Authorization", "Content-Type", "Accept")
            .allowCredentials(false) // true when origins are specific
    }
}
```

### Frontend Components

#### 1. TokenStore (expect/actual)
```kotlin
// commonMain
expect class TokenStore {
    fun saveAccessToken(token: String)
    fun saveRefreshToken(token: String)
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun clearTokens()
    fun hasTokens(): Boolean
}
```
- Android: `SharedPreferences` implementation
- iOS: `NSUserDefaults` implementation

#### 2. AuthRepository
New repository replacing current `UserRepositoryImpl.registerUser`:
```kotlin
interface AuthRepository {
    suspend fun sendOtp(phone: String): Result<Unit>
    suspend fun verifyOtp(phone: String, otp: String): Result<AuthTokens>
    suspend fun googleSignIn(idToken: String): Result<AuthTokens>
    suspend fun refreshToken(): Result<String> // returns new access token
    suspend fun logout(): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getAccessToken(): String?
}
```

#### 3. Auth Use Cases
- `SendOtpUseCase`: Validates 10-digit phone, calls `authRepository.sendOtp`
- `VerifyOtpUseCase`: Validates 6-digit OTP format, calls `authRepository.verifyOtp`, saves tokens
- `GoogleSignInUseCase`: Sends Google ID token to backend, saves tokens
- `LogoutUseCase`: Calls backend logout, clears TokenStore, navigates to Auth
- `CheckSessionUseCase`: Checks TokenStore, attempts refresh if access token expired

#### 4. OtpScreen (New)
Compose screen with:
- 6-digit OTP input field (numeric keyboard)
- Countdown timer (30s cooldown for resend)
- Resend OTP button (enabled after cooldown)
- Verify button
- Loading and error states

#### 5. AuthViewModel (Updated)
Expanded to manage both phone OTP flow and Google Sign-In:
- New states: `OtpSent`, `OtpVerified`
- New actions: `sendOtp(phone)`, `verifyOtp(phone, otp)`, `googleSignIn(idToken)`, `logout()`
- Manages OTP resend cooldown timer

#### 6. ApiClient Auth Plugin
Ktor `HttpClientPlugin` that:
- Reads access token from TokenStore
- Attaches `Authorization: Bearer <token>` header to requests
- Intercepts 401 responses → calls refresh endpoint → retries once
- On refresh failure → clears tokens, triggers navigation to Auth

#### 7. Updated Screens
- **SplashScreen**: Checks `CheckSessionUseCase` instead of hardcoded delay → routes to Home or Auth
- **AuthScreen**: Phone validation (10 digits), navigates to OtpScreen on success, Google Sign-In triggers platform flow
- **Navigation**: Add `Screen.Otp(phone: String)` to sealed class


## Data Models

### Backend Models

#### User Entity (Updated)
```kotlin
@Entity
@Table(name = "app_users")
data class User(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var name: String = "",
    var email: String = "",
    var mobileNumber: String = "",
    @Enumerated(EnumType.STRING)
    var role: UserRole = UserRole.CUSTOMER,
    var googleId: String? = null
)

enum class UserRole {
    CUSTOMER, ARTIST
}
```

#### OtpRecord Entity (New)
```kotlin
@Entity
@Table(name = "otp_records")
data class OtpRecord(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var phone: String,
    var otp: String,
    var expiresAt: LocalDateTime,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
```

#### RefreshToken Entity (New)
```kotlin
@Entity
@Table(name = "refresh_tokens")
data class RefreshToken(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var token: String,
    @ManyToOne
    @JoinColumn(name = "user_id")
    var user: User,
    var expiresAt: LocalDateTime,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
```

### Backend DTOs

```kotlin
// Requests
data class SendOtpRequest(val phone: String)
data class VerifyOtpRequest(val phone: String, val otp: String)
data class GoogleSignInRequest(val idToken: String)
data class RefreshTokenRequest(val refreshToken: String)
data class LogoutRequest(val refreshToken: String)

// Responses
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)
data class TokenResponse(val accessToken: String)
data class MessageResponse(val message: String)
data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val role: String
)
```

### Frontend Models

#### AuthTokens (New)
```kotlin
@Serializable
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String
)
```

#### AuthResponse DTO (New)
```kotlin
@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)
```

#### Updated AuthUiState
```kotlin
sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class OtpSent(val phone: String) : AuthUiState
    data object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}
```

#### OtpUiState (New)
```kotlin
sealed interface OtpUiState {
    data object Idle : OtpUiState
    data object Loading : OtpUiState
    data object Verified : OtpUiState
    data class Error(val message: String) : OtpUiState
    data class CooldownActive(val secondsRemaining: Int) : OtpUiState
}
```

### Backend Repository Interfaces

```kotlin
@Repository
interface OtpRecordRepository : JpaRepository<OtpRecord, Long> {
    fun findByPhoneAndOtp(phone: String, otp: String): OtpRecord?
    fun deleteByPhone(phone: String)
    fun deleteByExpiresAtBefore(time: LocalDateTime)
}

@Repository
interface RefreshTokenRepository : JpaRepository<RefreshToken, Long> {
    fun findByToken(token: String): RefreshToken?
    fun deleteByToken(token: String)
    fun deleteByUser(user: User)
}
```

### Updated Backend UserRepository
```kotlin
@Repository
interface UserRepository : JpaRepository<User, Long> {
    fun findByEmail(email: String): User?
    fun findByMobileNumber(mobileNumber: String): User?
    fun findByGoogleId(googleId: String): User?
}
```

### New Dependencies

#### Backend (build.gradle.kts additions)
```kotlin
implementation("org.springframework.boot:spring-boot-starter-security")
implementation("io.jsonwebtoken:jjwt-api:0.12.6")
runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")
implementation("com.google.api-client:google-api-client:2.7.2")
testImplementation("org.springframework.security:spring-security-test")
```

#### Frontend (build.gradle.kts additions)
- No new KMP dependencies needed — Ktor client and kotlinx.serialization already present
- Platform-specific Google Sign-In SDKs configured in androidMain/iosMain build files

### Configuration Properties (application.properties additions)
```properties
# JWT
jwt.secret=<base64-encoded-256-bit-secret>
jwt.access-token-expiry=900000
jwt.refresh-token-expiry=604800000

# CORS
cors.allowed-origins=http://localhost:3000,http://10.0.2.2:8080

# Google OAuth
google.client-id=<google-client-id>

# OTP
otp.expiry-minutes=5
otp.length=6
```


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Phone validation rejects non-10-digit inputs

*For any* string that is not exactly 10 decimal digits, the phone validation function shall return invalid, and no network request shall be initiated.

**Validates: Requirements 1.2**

### Property 2: OTP generation stores a 6-digit code with 5-minute expiry

*For any* valid 10-digit phone number, calling sendOtp shall create an OTP record in the database where the OTP is exactly 6 digits and the expiry timestamp is 5 minutes from creation time (±1 second tolerance).

**Validates: Requirements 1.1, 1.4**

### Property 3: Correct OTP verification returns tokens and creates CUSTOMER user

*For any* valid 10-digit phone number that does not have an existing user record, after generating an OTP and then verifying with the correct OTP code before expiry, the system shall return both an access token and a refresh token, and a new user record shall exist with the CUSTOMER role.

**Validates: Requirements 2.1, 2.4, 9.1**

### Property 4: Incorrect OTP is rejected

*For any* phone number with a stored OTP, submitting a different 6-digit code shall result in an authentication error, and no tokens shall be returned.

**Validates: Requirements 2.2**

### Property 5: Existing user authentication does not create duplicates

*For any* existing user (whether registered via phone or Google), authenticating again via the same method shall return tokens for the existing user and the total user count shall remain unchanged.

**Validates: Requirements 2.5, 3.6**

### Property 6: OTP resend cooldown enforcement

*For any* OTP request, the resend button shall be disabled for exactly 30 seconds after the request, and the cooldown seconds remaining shall decrease monotonically from 30 to 0.

**Validates: Requirements 2.6**

### Property 7: Google Sign-In with new email creates CUSTOMER user and returns tokens

*For any* valid Google ID token containing an email that does not have an existing user record, the system shall create a new user with the CUSTOMER role, populate name and email from the Google profile, and return both an access token and a refresh token.

**Validates: Requirements 3.3, 3.5**

### Property 8: JWT token generation correctness

*For any* user with any role, the generated access token shall: (a) be verifiable using HMAC-SHA256 with the server secret, (b) contain the correct user ID in claims, (c) contain the correct user role in claims, (d) have an expiry of 15 minutes from issuance. The generated refresh token shall have an expiry of 7 days from issuance.

**Validates: Requirements 4.1, 4.2, 4.3, 4.6, 9.4**

### Property 9: Token refresh returns new access token

*For any* valid, non-expired refresh token stored in the database, submitting it to the refresh endpoint shall return a new valid access token.

**Validates: Requirements 4.4**

### Property 10: Token storage round trip

*For any* pair of access and refresh token strings, saving them to the TokenStore and then reading them back shall return the exact same strings.

**Validates: Requirements 5.1**

### Property 11: Session check routes correctly based on token state

*For any* TokenStore state, the session check shall navigate to Home if a valid access token or refresh token exists, and navigate to Auth if no tokens exist.

**Validates: Requirements 5.2, 5.3, 5.4**

### Property 12: ApiClient attaches Bearer token

*For any* HTTP request made through the ApiClient when a non-null access token exists in the TokenStore, the request's Authorization header shall equal "Bearer {accessToken}".

**Validates: Requirements 6.1**

### Property 13: ApiClient retries on 401 after refresh

*For any* API request that receives a 401 response, the ApiClient shall attempt to refresh the access token and retry the original request exactly once.

**Validates: Requirements 6.2**

### Property 14: Protected endpoints require valid token

*For any* API endpoint not in the public whitelist (/auth/**, /h2-console/**), a request without a valid access token shall receive a 401 Unauthorized response.

**Validates: Requirements 7.3**

### Property 15: Role-based endpoint restriction

*For any* endpoint restricted to a specific UserRole, a request with a valid access token but a different role shall be rejected, while a request with the correct role shall be permitted.

**Validates: Requirements 7.5, 9.3**

### Property 16: Logout invalidates tokens

*For any* authenticated user, after logout: (a) the TokenStore shall contain no tokens, and (b) the previously stored refresh token shall no longer be valid on the server (refresh attempt returns 401).

**Validates: Requirements 10.1, 10.3**

## Error Handling

### Backend Error Handling

| Scenario | HTTP Status | Response Body |
|---|---|---|
| Invalid phone format (not 10 digits) | 400 Bad Request | `{"message": "Phone number must be exactly 10 digits"}` |
| OTP provider failure | 503 Service Unavailable | `{"message": "Unable to send OTP. Please try again later."}` |
| Invalid/wrong OTP | 401 Unauthorized | `{"message": "Invalid OTP"}` |
| Expired OTP | 401 Unauthorized | `{"message": "OTP has expired. Please request a new one."}` |
| Invalid Google ID token | 401 Unauthorized | `{"message": "Invalid Google credentials"}` |
| Expired/invalid refresh token | 401 Unauthorized | `{"message": "Session expired. Please log in again."}` |
| Missing Authorization header on protected endpoint | 401 Unauthorized | `{"message": "Authentication required"}` |
| Insufficient role for endpoint | 403 Forbidden | `{"message": "Access denied"}` |
| Malformed JWT | 401 Unauthorized | `{"message": "Invalid token"}` |

All error responses use a consistent `MessageResponse` format. A global `@RestControllerAdvice` exception handler maps domain exceptions to appropriate HTTP responses.

### Frontend Error Handling

- **Network errors**: Caught in repository layer, surfaced as `Result.failure` with user-friendly messages
- **401 on API call**: Intercepted by AuthPlugin → attempts token refresh → on failure, clears tokens and navigates to AuthScreen
- **OTP errors**: Displayed inline on OtpScreen via `OtpUiState.Error`
- **Google Sign-In cancellation**: User cancels native flow → no error shown, returns to AuthScreen idle state
- **Token storage errors**: Fallback to in-memory storage if platform storage fails (graceful degradation)

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with its property testing module (`kotest-property`) for both backend (JVM) and frontend (KMP common).

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each test is tagged with a comment referencing the design property:
```
// Feature: authentication-security, Property {N}: {property_text}
```

Property tests to implement (one test per property):

1. **Phone validation property** (Property 1): Generate random strings of various lengths and character compositions. Verify only exactly-10-digit strings pass validation.
2. **OTP generation property** (Property 2): Generate random valid phone numbers. Call sendOtp and verify OTP record has 6 digits and correct expiry.
3. **OTP verification + user creation property** (Property 3): Generate random phones, create OTPs, verify with correct code, assert tokens returned and CUSTOMER user created.
4. **Incorrect OTP rejection property** (Property 4): Generate random phone/OTP pairs, submit wrong OTP, assert error.
5. **No-duplicate user property** (Property 5): Pre-create users with random phones/emails, authenticate again, assert user count unchanged.
6. **Cooldown enforcement property** (Property 6): Test ViewModel cooldown state transitions from 30 to 0.
7. **Google sign-in user creation property** (Property 7): Mock Google verification with random profile data, assert CUSTOMER user created with correct fields.
8. **JWT generation correctness property** (Property 8): Generate tokens for random users/roles, verify all claims and expiry.
9. **Token refresh property** (Property 9): Create valid refresh tokens, call refresh endpoint, assert new access token returned.
10. **Token storage round trip property** (Property 10): Generate random token strings, save/load from TokenStore, assert equality.
11. **Session routing property** (Property 11): Set up various TokenStore states, run session check, assert correct navigation target.
12. **Bearer token attachment property** (Property 12): Set random tokens in store, make requests, assert Authorization header.
13. **401 retry property** (Property 13): Mock 401 responses, verify refresh attempt and retry.
14. **Protected endpoint rejection property** (Property 14): Hit protected endpoints without token, assert 401.
15. **Role restriction property** (Property 15): Create tokens with various roles, hit role-restricted endpoints, assert correct accept/reject.
16. **Logout invalidation property** (Property 16): Authenticate, logout, verify tokens cleared and refresh token invalid.

### Unit Testing

Unit tests complement property tests for specific examples, edge cases, and integration points:

- **Edge cases**: Expired OTP submission, expired refresh token, malformed JWT strings, empty phone number, whitespace-only inputs
- **Integration tests**: Full OTP flow (send → verify → get tokens → use token on protected endpoint), full Google flow, token refresh flow, logout flow
- **CORS tests**: Verify specific allowed origins, methods, and headers (Requirements 8.1–8.4)
- **Security filter tests**: Verify specific public endpoints are accessible without auth (Requirements 7.1, 7.2)
- **Error handling tests**: OTP provider failure returns 503, invalid Google token returns 401
- **Compilation fix verification**: Auth screen builds without errors after resource and Divider fixes (Requirements 11.1–11.3)

### Test Organization

```
Backend:
  application/src/test/kotlin/com/occasi/application/
    service/AuthServicePropertyTest.kt      — Properties 2, 3, 4, 5, 7
    service/JwtServicePropertyTest.kt       — Property 8
    service/AuthServiceTest.kt              — Edge cases, error handling
    controller/AuthControllerTest.kt        — Properties 9, 14, 15, 16
    config/SecurityConfigTest.kt            — Integration tests for filter chain

Frontend:
  Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/
    data/auth/AuthRepositoryPropertyTest.kt — Properties 12, 13
    data/auth/TokenStorePropertyTest.kt     — Property 10
    domain/usecase/SendOtpUseCasePropertyTest.kt — Property 1
    presentation/auth/AuthViewModelPropertyTest.kt — Properties 6, 11
```
