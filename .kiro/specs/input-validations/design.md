# Design Document: Input Validations

## Overview

This design adds comprehensive input validation to the Occasi marketplace across both the Spring Boot backend and the KMP Compose frontend. The backend gains Jakarta Bean Validation annotations on all request DTOs and an `InputSanitizer` utility that strips HTML/script content before persistence. The frontend gains a shared `ValidationEngine` object with pure validation functions, debounced real-time validation in ViewModels, inline error display via a reusable composable, and submit-button gating based on form validity.

### Key Design Decisions

1. **`ValidationEngine` as a Kotlin `object` in `commonMain`**: A stateless singleton containing all validation functions ensures a single source of truth. Each function is pure (`(String) -> String?`) making them trivially testable with property-based tests. No DI needed — direct static calls from ViewModels.

2. **Jakarta Bean Validation annotations (not custom validators)**: The DTOs already exist without annotations. Adding `@NotBlank`, `@Pattern`, `@Size`, `@Email`, `@Min`, `@Max` is the standard Spring approach and integrates with the existing `GlobalExceptionHandler` which already handles `MethodArgumentNotValidException` → `VALIDATION_ERROR` response.

3. **`InputSanitizer` as a backend utility object**: A simple Kotlin `object` with a `sanitize(input: String): String` function that uses regex to strip HTML tags and script blocks. Applied in service-layer methods before persistence rather than as a Bean Validation constraint — sanitization transforms data, it doesn't reject it.

4. **`Field_Error_Map` pattern in ViewModel state**: Each form ViewModel holds a `Map<String, String>` of field errors in its UI state. This decouples validation logic from UI rendering — the composable simply checks if a key exists and displays the value. Consistent across all screens.

5. **Debounce via `kotlinx.coroutines.delay` in ViewModel**: A `Job` per field is cancelled and relaunched on each keystroke. After 300ms of inactivity, validation runs. On blur (focus-lost), validation runs immediately by cancelling the debounce job and validating synchronously. This avoids external debounce libraries.

6. **`ValidatedTextField` reusable composable**: A wrapper around `OutlinedTextField` that accepts an optional error string and renders the inline error below the field with Material error color and fade-in animation. All screens use this instead of raw `OutlinedTextField`.

## Architecture

### Validation Flow

```mermaid
sequenceDiagram
    participant User
    participant UI as ValidatedTextField
    participant VM as ViewModel
    participant VE as ValidationEngine
    participant API as ApiClient
    participant BE as Backend Controller
    participant BV as Jakarta Validator
    participant IS as InputSanitizer
    participant SVC as Service Layer
    participant DB as Database

    Note over User,UI: Frontend Real-Time Validation
    User->>UI: Types in field
    UI->>VM: onValueChange(field, value)
    VM->>VM: Cancel previous debounce job
    VM->>VM: Start 300ms debounce
    VM->>VE: validateField(value)
    VE-->>VM: null or error message
    VM->>VM: Update fieldErrors map
    VM-->>UI: Recompose with error

    Note over User,UI: Frontend Blur Validation
    User->>UI: Leaves field (focus lost)
    UI->>VM: onFieldBlur(field)
    VM->>VE: validateField(value) immediately
    VE-->>VM: null or error message
    VM-->>UI: Recompose with error

    Note over User,BE: Backend Validation
    User->>UI: Taps Submit (enabled only if no errors)
    UI->>VM: onSubmit()
    VM->>API: POST request with DTO
    API->>BE: HTTP Request
    BE->>BV: @Valid triggers constraint check
    alt Validation passes
        BV->>IS: Sanitize text fields
        IS-->>SVC: Clean data
        SVC->>DB: Persist
        SVC-->>BE: Success response
    else Validation fails
        BV-->>BE: MethodArgumentNotValidException
        BE-->>API: 400 VALIDATION_ERROR
        API-->>VM: Error response
        VM-->>UI: Show error
    end
```

### Component Architecture

```mermaid
graph TD
    subgraph "Frontend (KMP commonMain)"
        A[ValidationEngine object] --> B[validatePhone]
        A --> C[validateEmail]
        A --> D[validateName]
        A --> E[validateAddress]
        A --> F[validateOtp]
        A --> G[validatePrice]
        A --> H[validateQuantity]
        
        I[ValidatedTextField Composable] --> J[InlineError Composable]
        
        K[AuthViewModel] --> A
        L[BookingCreationViewModel] --> A
        M[OnboardingViewModel] --> A
        N[CardOrderViewModel] --> A
        O[ProfileViewModel] --> A
    end

    subgraph "Backend (Spring Boot)"
        P[Request DTOs + Jakarta Annotations]
        Q[@Valid on Controller params]
        R[GlobalExceptionHandler]
        S[InputSanitizer object]
        T[Service Layer]
        
        Q --> R
        P --> Q
        T --> S
    end
```

## Components and Interfaces

### Frontend Components

#### 1. ValidationEngine (New)

```kotlin
// commonMain - domain/validation/ValidationEngine.kt
object ValidationEngine {

    fun validatePhone(input: String): String? {
        val trimmed = input.trim()
        return if (trimmed.matches(Regex("^\\d{10}$"))) null
        else "Phone number must be exactly 10 digits"
    }

    fun validateEmail(input: String): String? {
        val trimmed = input.trim()
        // local@domain.tld: at least 1 char before @, at least 1 between @ and dot, at least 2 after last dot
        val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")
        return if (trimmed.matches(emailRegex)) null
        else "Please enter a valid email address"
    }

    fun validateName(input: String): String? {
        val trimmed = input.trim()
        return when {
            trimmed.length < 2 -> "Name must be at least 2 characters"
            trimmed.length > 100 -> "Name must be at most 100 characters"
            else -> null
        }
    }

    fun validateAddress(input: String): String? {
        val trimmed = input.trim()
        return when {
            trimmed.length < 5 -> "Address must be at least 5 characters"
            trimmed.length > 500 -> "Address must be at most 500 characters"
            else -> null
        }
    }

    fun validateOtp(input: String): String? {
        val trimmed = input.trim()
        return if (trimmed.matches(Regex("^\\d{6}$"))) null
        else "OTP must be exactly 6 digits"
    }

    fun validatePrice(input: String): String? {
        val trimmed = input.trim()
        val value = trimmed.toIntOrNull()
        return if (value != null && value > 0) null
        else "Price must be a positive number"
    }

    fun validateQuantity(input: String, min: Int, max: Int): String? {
        val trimmed = input.trim()
        val value = trimmed.toIntOrNull()
        return if (value != null && value in min..max) null
        else "Quantity must be between $min and $max"
    }
}
```

#### 2. ValidatedTextField Composable (New)

```kotlin
// commonMain - presentation/components/ValidatedTextField.kt
@Composable
fun ValidatedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    onFocusLost: (() -> Unit)? = null,
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            maxLines = maxLines,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (!focusState.isFocused) {
                        onFocusLost?.invoke()
                    }
                }
        )
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(start = 16.dp, top = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}
```

#### 3. Debounced Validation Helper (New)

```kotlin
// commonMain - presentation/util/DebouncedValidator.kt
class DebouncedValidator(
    private val scope: CoroutineScope,
    private val delayMs: Long = 300L
) {
    private val jobs = mutableMapOf<String, Job>()

    fun validate(
        fieldKey: String,
        value: String,
        validator: (String) -> String?,
        onResult: (String?) -> Unit
    ) {
        jobs[fieldKey]?.cancel()
        jobs[fieldKey] = scope.launch {
            delay(delayMs)
            onResult(validator(value))
        }
    }

    fun validateImmediate(
        fieldKey: String,
        value: String,
        validator: (String) -> String?,
        onResult: (String?) -> Unit
    ) {
        jobs[fieldKey]?.cancel()
        onResult(validator(value))
    }

    fun cancel(fieldKey: String) {
        jobs[fieldKey]?.cancel()
    }
}
```

#### 4. Updated ViewModel Pattern (Example: BookingCreationViewModel)

Each form ViewModel gains:
- A `fieldErrors: Map<String, String>` in its UI state
- A `touchedFields: Set<String>` to track user interaction
- A `DebouncedValidator` instance
- `onFieldChanged(field, value)` and `onFieldBlur(field)` methods
- An `isFormValid: Boolean` derived property for submit gating

```kotlin
// Pattern applied to BookingCreationViewModel, OnboardingViewModel, AuthViewModel, etc.
data class FormUiState(
    // ... existing fields ...
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet()
) {
    val isFormValid: Boolean
        get() = fieldErrors.isEmpty() && /* all required fields non-empty */
}
```

### Backend Components

#### 5. InputSanitizer (New)

```kotlin
// application/src/main/kotlin/com/occasi/application/util/InputSanitizer.kt
object InputSanitizer {

    private val SCRIPT_BLOCK_REGEX = Regex("<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL or RegexOption.IGNORE_CASE)
    private val HTML_TAG_REGEX = Regex("<[^>]+>")

    /**
     * Strips HTML tags and script blocks from input text.
     * Returns the plain text content, or empty string if input was only HTML.
     */
    fun sanitize(input: String): String {
        // First remove script blocks (including content between tags)
        val withoutScripts = SCRIPT_BLOCK_REGEX.replace(input, "")
        // Then remove remaining HTML tags
        val withoutTags = HTML_TAG_REGEX.replace(withoutScripts, "")
        return withoutTags.trim()
    }
}
```

#### 6. Updated Request DTOs with Jakarta Annotations

```kotlin
// AuthDtos.kt
data class SendOtpRequest(
    @field:NotBlank(message = "Phone number is required")
    @field:Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits")
    val phone: String
)

data class VerifyOtpRequest(
    @field:NotBlank(message = "Phone number is required")
    @field:Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits")
    val phone: String,
    @field:NotBlank(message = "OTP is required")
    @field:Pattern(regexp = "^\\d{6}$", message = "OTP must be exactly 6 digits")
    val otp: String
)

data class RefreshTokenRequest(
    @field:NotBlank(message = "Refresh token is required")
    val refreshToken: String
)

data class LogoutRequest(
    @field:NotBlank(message = "Refresh token is required")
    val refreshToken: String
)
```

```kotlin
// BookingDtos.kt
data class CreateBookingRequest(
    val userId: Long,
    val artistId: Long,
    val designId: Long,
    @field:NotBlank(message = "Scheduled date/time is required")
    val scheduledDateTime: String,
    @field:NotBlank(message = "Customer name is required")
    @field:Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    val customerName: String,
    @field:NotBlank(message = "Customer phone is required")
    @field:Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits")
    val customerPhone: String,
    @field:Email(message = "Invalid email format")
    val customerEmail: String?,
    @field:NotBlank(message = "Service address is required")
    @field:Size(min = 5, max = 500, message = "Address must be between 5 and 500 characters")
    val serviceAddress: String,
    @field:NotBlank(message = "Payment method is required")
    val paymentMethod: String
)
```

```kotlin
// ArtistAuthDtos.kt
data class ArtistLoginRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String,
    @field:NotBlank(message = "Password is required")
    val password: String
)

data class ArtistRegisterRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    val name: String,
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String,
    @field:NotBlank(message = "Mobile number is required")
    @field:Pattern(regexp = "^\\d{10}$", message = "Mobile number must be exactly 10 digits")
    val mobileNumber: String,
    @field:NotBlank(message = "Password is required")
    @field:Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val coverImage: String? = null,
    val portfolioImageUrls: List<String> = emptyList(),
    val pricingTiers: Map<String, Int>? = null
)

data class SendEmailOtpRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String
)
```

```kotlin
// CardOrderDtos.kt
data class CreateCardOrderRequest(
    val cardId: Long,
    val customerId: Long,
    @field:Min(value = 1, message = "Quantity must be at least 1")
    @field:Max(value = 10000, message = "Quantity must be at most 10000")
    val quantity: Int,
    val isSample: Boolean = false,
    @field:NotBlank(message = "Delivery address is required")
    @field:Size(min = 5, max = 500, message = "Address must be between 5 and 500 characters")
    val deliveryAddress: String,
    val selectedSize: String = ""
)
```

```kotlin
// CardReviewDtos.kt
data class CreateReviewRequest(
    val orderId: Long,
    val customerId: Long,
    @field:Min(value = 1, message = "Rating must be at least 1")
    @field:Max(value = 5, message = "Rating must be at most 5")
    val overallRating: Int,
    val designAccuracyRating: Int? = null,
    val printQualityRating: Int? = null,
    val paperFeelRating: Int? = null,
    val packagingRating: Int? = null,
    val reviewText: String? = null,
    val photoUrls: List<String>? = null
)
```

#### 7. @Valid on Controller Parameters

All controller methods that accept request bodies gain `@Valid`:

```kotlin
@PostMapping("/send-otp")
fun sendOtp(@Valid @RequestBody request: SendOtpRequest): ResponseEntity<MessageResponse>

@PostMapping
fun createBooking(@Valid @RequestBody request: CreateBookingRequest): ResponseEntity<BookingResponse>

// ... same pattern for all endpoints accepting annotated DTOs
```

#### 8. InputSanitizer Integration in Service Layer

The `InputSanitizer.sanitize()` is called on free-form text fields in service methods before persistence:

```kotlin
// In BookingService.createBooking():
val sanitizedName = InputSanitizer.sanitize(request.customerName)
val sanitizedAddress = InputSanitizer.sanitize(request.serviceAddress)

// In ArtistAuthService.register():
val sanitizedName = InputSanitizer.sanitize(request.name)

// In CardReviewService.createReview():
val sanitizedReviewText = request.reviewText?.let { InputSanitizer.sanitize(it) }
```

## Data Models

### Frontend State Models

#### Field Error Map Pattern

All form ViewModels use this pattern in their UI state:

```kotlin
// Used in AuthViewModel, BookingCreationViewModel, OnboardingViewModel, CardOrderViewModel, ProfileViewModel
data class FormFieldState(
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet()
)
```

Field key constants per screen:

```kotlin
// commonMain - presentation/util/FieldKeys.kt
object FieldKeys {
    const val PHONE = "phone"
    const val EMAIL = "email"
    const val NAME = "name"
    const val ADDRESS = "address"
    const val OTP = "otp"
    const val PRICE = "price"
    const val QUANTITY = "quantity"
    const val PASSWORD = "password"
}
```

### Backend Models

No new entities are introduced. The changes are:
- Annotation additions to existing DTOs (no schema change)
- `InputSanitizer` utility object (no persistence)

### Dependency Changes

#### Backend — No new dependencies
`spring-boot-starter-validation` is already transitively available via `spring-boot-starter-web`. Jakarta Bean Validation annotations (`jakarta.validation.constraints.*`) are already on the classpath.

#### Frontend — No new dependencies
`kotlinx.coroutines` (for debounce) and Compose (for `AnimatedVisibility`, `onFocusChanged`) are already present.

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Phone validation correctness

*For any* string, `ValidationEngine.validatePhone` shall return null if and only if the string (after trimming) is exactly 10 decimal digit characters. For all other strings, it shall return the error message "Phone number must be exactly 10 digits".

**Validates: Requirements 1.1, 4.3, 4.4**

### Property 2: Email validation correctness

*For any* string, `ValidationEngine.validateEmail` shall return null if and only if the trimmed string matches the pattern `^[^@\s]+@[^@\s]+\.[^@\s]{2,}$` (at least one character before @, at least one character between @ and the last dot, at least two characters after the last dot). For all other strings, it shall return "Please enter a valid email address".

**Validates: Requirements 1.2, 5.2, 5.3**

### Property 3: Name validation correctness

*For any* string, `ValidationEngine.validateName` shall return null if and only if the trimmed string length is between 2 and 100 (inclusive). For strings shorter than 2 after trimming, it shall return "Name must be at least 2 characters". For strings longer than 100 after trimming, it shall return "Name must be at most 100 characters".

**Validates: Requirements 1.3, 6.2, 6.3, 6.4**

### Property 4: Address validation correctness

*For any* string, `ValidationEngine.validateAddress` shall return null if and only if the trimmed string length is between 5 and 500 (inclusive). For strings shorter than 5 after trimming, it shall return "Address must be at least 5 characters". For strings longer than 500 after trimming, it shall return "Address must be at most 500 characters".

**Validates: Requirements 1.4, 7.2, 7.3, 7.4**

### Property 5: OTP validation correctness

*For any* string, `ValidationEngine.validateOtp` shall return null if and only if the trimmed string is exactly 6 decimal digit characters. For all other strings, it shall return "OTP must be exactly 6 digits".

**Validates: Requirements 1.5, 8.2, 8.3**

### Property 6: Price validation correctness

*For any* string, `ValidationEngine.validatePrice` shall return null if and only if the trimmed string parses to an integer greater than zero. For all other strings (non-numeric, zero, negative, empty), it shall return "Price must be a positive number".

**Validates: Requirements 1.6, 9.2, 9.3**

### Property 7: Quantity validation correctness

*For any* string and any integer pair (min, max) where min ≤ max, `ValidationEngine.validateQuantity` shall return null if and only if the trimmed string parses to an integer within [min, max] inclusive. For all other strings, it shall return "Quantity must be between {min} and {max}".

**Validates: Requirements 1.7, 9.5**

### Property 8: Input sanitizer HTML removal and plain text preservation

*For any* string that contains no `<` or `>` characters, `InputSanitizer.sanitize` shall return the trimmed input unchanged. *For any* string containing HTML tags (including `<script>...</script>` blocks), the output shall contain no substrings matching `<[^>]+>` and no script block content.

**Validates: Requirements 3.1, 3.2, 3.3, 3.5**

### Property 9: Submit button gating correctness

*For any* form state where at least one required field fails its validation function (returns non-null) or is empty, the derived `isFormValid` property shall be false. *For any* form state where all required fields pass validation (return null) and are non-empty, `isFormValid` shall be true.

**Validates: Requirements 10.1, 10.2**

## Error Handling

### Backend Error Handling

Validation errors are handled by the existing `GlobalExceptionHandler`:

| Scenario | HTTP Status | Error Code | Response |
|---|---|---|---|
| DTO field fails Jakarta constraint | 400 | `VALIDATION_ERROR` | `{"error": "Validation failed: field: message, ...", "code": "VALIDATION_ERROR"}` |
| Request body cannot be parsed | 400 | `MALFORMED_REQUEST` | `{"error": "Request body could not be parsed", "code": "MALFORMED_REQUEST"}` |

No new exception handlers are needed — the existing `MethodArgumentNotValidException` handler in `GlobalExceptionHandler` already produces the correct response format with field-level error details.

### Frontend Error Handling

- **Inline errors**: Displayed via `ValidatedTextField` when `fieldErrors[fieldKey]` is non-null
- **Backend validation errors**: If the backend returns `VALIDATION_ERROR` (e.g., due to a race condition where frontend validation passed but backend rejected), the error message is displayed as a general form error via the existing `ErrorMapper`
- **No errors on untouched fields**: The `touchedFields` set ensures errors only appear after user interaction
- **Submit triggers full validation**: On submit, all fields are marked as touched and validated regardless of prior interaction

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` module for both backend (JVM) and frontend (KMP common).

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each test is tagged with a comment referencing the design property:
```
// Feature: input-validations, Property {N}: {property_text}
```

Property tests to implement (one test per property):

1. **Phone validation** (Property 1): Generate random strings using `Arb.string()` with varying lengths and character sets. Verify `validatePhone` returns null only for exactly-10-digit strings. Also generate valid 10-digit strings and verify they return null.

2. **Email validation** (Property 2): Generate random strings and structured email-like strings (with @, dots, varying lengths). Verify `validateEmail` returns null only for strings matching the email pattern.

3. **Name validation** (Property 3): Generate random strings with varying amounts of leading/trailing whitespace. Verify `validateName` returns null only when trimmed length is 2–100, and returns the correct error message for too-short vs too-long.

4. **Address validation** (Property 4): Generate random strings with varying lengths. Verify `validateAddress` returns null only when trimmed length is 5–500, with correct error messages.

5. **OTP validation** (Property 5): Generate random strings. Verify `validateOtp` returns null only for exactly-6-digit strings.

6. **Price validation** (Property 6): Generate random strings including numeric strings, zero, negatives, non-numeric. Verify `validatePrice` returns null only for positive integer strings.

7. **Quantity validation** (Property 7): Generate random strings and random (min, max) pairs. Verify `validateQuantity` returns null only for integers within the range.

8. **Input sanitizer** (Property 8): Generate random plain text strings (no `<` or `>`) and verify output equals trimmed input. Generate strings with injected HTML tags and `<script>` blocks and verify output contains no HTML patterns.

9. **Submit gating** (Property 9): Generate random form states (maps of field values). Apply validation functions to each field. Verify `isFormValid` is true only when all required fields pass.

### Unit Testing

Unit tests complement property tests for specific examples, edge cases, and integration:

**Frontend:**
- Debounce timing: Verify validation does NOT fire before 300ms, DOES fire after 300ms (coroutine test)
- Blur triggers immediate validation (no debounce)
- No errors displayed for untouched fields on initial load
- Submit marks all fields as touched and validates all
- Numeric-only input filter for phone and OTP fields
- Optional email field: empty string skips validation
- `ValidatedTextField` renders error text when error is non-null
- `ValidatedTextField` hides error text when error is null
- `AnimatedVisibility` fade-in/fade-out on error state change

**Backend:**
- Integration test: POST to `/auth/send-otp` with blank phone → 400 VALIDATION_ERROR
- Integration test: POST to `/bookings` with phone "abc" → 400 VALIDATION_ERROR listing phone field
- Integration test: POST to `/bookings` with valid data → 201 (validation passes)
- `InputSanitizer` edge cases: nested tags, self-closing tags, malformed HTML, unicode content
- `InputSanitizer` applied in BookingService (verify stored value is sanitized)
- `@Email` allows null for optional customerEmail field

### Test Organization

```
Frontend:
  Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/
    domain/validation/ValidationEnginePropertyTest.kt  — Properties 1–7
    presentation/util/SubmitGatingPropertyTest.kt      — Property 9
    domain/validation/ValidationEngineTest.kt          — Edge cases
    presentation/util/DebouncedValidatorTest.kt        — Timing tests

Backend:
  application/src/test/kotlin/com/occasi/application/
    util/InputSanitizerPropertyTest.kt                 — Property 8
    util/InputSanitizerTest.kt                         — Edge cases
    controller/ValidationIntegrationTest.kt            — DTO annotation integration tests
```
