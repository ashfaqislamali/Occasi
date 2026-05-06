# Implementation Plan: Input Validations

## Overview

This plan implements comprehensive input validation across the Occasi marketplace. It starts with the shared frontend `ValidationEngine`, then adds backend DTO annotations and `InputSanitizer`, followed by the reusable `ValidatedTextField` composable, debounced validation infrastructure, and finally integrates validation into each screen's ViewModel and UI. Tasks are ordered so each step builds on the previous — no orphaned code.

## Tasks

- [x] 1. Create the shared ValidationEngine object
  - [x] 1.1 Create `ValidationEngine.kt` in `commonMain/kotlin/org/occasi/project/domain/validation/`
    - Implement `validatePhone`, `validateEmail`, `validateName`, `validateAddress`, `validateOtp`, `validatePrice`, `validateQuantity` as pure functions returning `String?`
    - Each function trims input before validation
    - Use exact error messages specified in the design
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7_

  - [x] 1.2 Write property tests for ValidationEngine (Properties 1–7)
    - Create `ValidationEnginePropertyTest.kt` in `commonTest/kotlin/org/occasi/project/domain/validation/`
    - **Property 1: Phone validation correctness** — verify returns null iff trimmed input is exactly 10 digits
    - **Property 2: Email validation correctness** — verify returns null iff trimmed input matches email pattern
    - **Property 3: Name validation correctness** — verify returns null iff trimmed length is 2–100, correct error for too-short vs too-long
    - **Property 4: Address validation correctness** — verify returns null iff trimmed length is 5–500, correct error messages
    - **Property 5: OTP validation correctness** — verify returns null iff trimmed input is exactly 6 digits
    - **Property 6: Price validation correctness** — verify returns null iff trimmed input parses to positive integer
    - **Property 7: Quantity validation correctness** — verify returns null iff trimmed input parses to integer within [min, max]
    - **Validates: Requirements 1.1–1.7, 4.3, 4.4, 5.2, 5.3, 6.2–6.4, 7.2–7.4, 8.2, 8.3, 9.2, 9.3, 9.5**

- [x] 2. Create backend InputSanitizer and DTO annotations
  - [x] 2.1 Create `InputSanitizer.kt` in `application/src/main/kotlin/com/occasi/application/util/`
    - Implement `sanitize(input: String): String` that strips `<script>...</script>` blocks first, then all HTML tags, then trims
    - Use `RegexOption.DOT_MATCHES_ALL` and `RegexOption.IGNORE_CASE` for script block regex
    - _Requirements: 3.1, 3.2, 3.3, 3.5_

  - [x] 2.2 Write property test for InputSanitizer (Property 8)
    - Create `InputSanitizerPropertyTest.kt` in `application/src/test/kotlin/com/occasi/application/util/`
    - **Property 8: Input sanitizer HTML removal and plain text preservation**
    - Generate plain text strings (no `<` or `>`) and verify output equals trimmed input
    - Generate strings with HTML tags and `<script>` blocks and verify output contains no HTML patterns
    - **Validates: Requirements 3.1, 3.2, 3.3, 3.5**

  - [x] 2.3 Add Jakarta Bean Validation annotations to `AuthDtos.kt`
    - Annotate `SendOtpRequest.phone` with `@field:NotBlank` and `@field:Pattern(regexp = "^\\d{10}$")`
    - Annotate `VerifyOtpRequest.phone` with `@field:NotBlank`, `@field:Pattern(regexp = "^\\d{10}$")`; `otp` with `@field:NotBlank`, `@field:Pattern(regexp = "^\\d{6}$")`
    - Annotate `RefreshTokenRequest.refreshToken` and `LogoutRequest.refreshToken` with `@field:NotBlank`
    - Add Jakarta validation imports
    - _Requirements: 2.2, 2.3, 2.19_

  - [x] 2.4 Add Jakarta Bean Validation annotations to `ArtistAuthDtos.kt`
    - Annotate `ArtistLoginRequest.email` with `@field:NotBlank`, `@field:Email`; `password` with `@field:NotBlank`
    - Annotate `ArtistRegisterRequest.name` with `@field:NotBlank`, `@field:Size(min=2, max=100)`
    - Annotate `ArtistRegisterRequest.email` with `@field:NotBlank`, `@field:Email`
    - Annotate `ArtistRegisterRequest.mobileNumber` with `@field:NotBlank`, `@field:Pattern(regexp = "^\\d{10}$")`
    - Annotate `ArtistRegisterRequest.password` with `@field:NotBlank`, `@field:Size(min=8, max=128)`
    - Annotate `SendEmailOtpRequest.email` with `@field:NotBlank`, `@field:Email`
    - _Requirements: 2.10, 2.11, 2.12, 2.13, 2.17, 2.18_

  - [x] 2.5 Add Jakarta Bean Validation annotations to `BookingDtos.kt`
    - Annotate `CreateBookingRequest.customerName` with `@field:NotBlank`, `@field:Size(min=2, max=100)`
    - Annotate `CreateBookingRequest.customerPhone` with `@field:NotBlank`, `@field:Pattern(regexp = "^\\d{10}$")`
    - Annotate `CreateBookingRequest.customerEmail` with `@field:Email` (nullable, only validates when non-null)
    - Annotate `CreateBookingRequest.serviceAddress` with `@field:NotBlank`, `@field:Size(min=5, max=500)`
    - Annotate `CreateBookingRequest.scheduledDateTime` with `@field:NotBlank`
    - Annotate `CreateBookingRequest.paymentMethod` with `@field:NotBlank`
    - _Requirements: 2.4, 2.5, 2.6, 2.7, 2.8, 2.9_

  - [x] 2.6 Add Jakarta Bean Validation annotations to `CardOrderDtos.kt` and `CardReviewDtos.kt`
    - Annotate `CreateCardOrderRequest.quantity` with `@field:Min(1)`, `@field:Max(10000)`
    - Annotate `CreateCardOrderRequest.deliveryAddress` with `@field:NotBlank`, `@field:Size(min=5, max=500)`
    - Annotate `CreateReviewRequest.overallRating` with `@field:Min(1)`, `@field:Max(5)`
    - _Requirements: 2.14, 2.15, 2.16_

  - [x] 2.7 Add `@Valid` annotation to all controller method parameters that accept annotated DTOs
    - `AuthController`: `sendOtp`, `verifyOtp`, `refreshToken`, `logout` methods
    - `ArtistAuthController`: `login`, `register`, `sendEmailOtp`, `refreshToken`, `logout` methods
    - `BookingController`: `createBooking` method
    - `CardOrderController`: `createOrder` method
    - `CardReviewController`: `createReview` method
    - Add `jakarta.validation.Valid` import to each controller
    - _Requirements: 2.1, 2.20_

  - [x] 2.8 Integrate InputSanitizer in service layer before persistence
    - In `BookingService.createBooking()`: sanitize `customerName`, `serviceAddress`
    - In `ArtistAuthService.register()`: sanitize `name`
    - In `CardReviewService.createReview()`: sanitize `reviewText` (when non-null)
    - In `CardOrderService.createOrder()`: sanitize `deliveryAddress`
    - _Requirements: 3.4_

- [x] 3. Checkpoint — Ensure backend compiles and tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 4. Create frontend validation infrastructure
  - [x] 4.1 Create `FieldKeys.kt` in `commonMain/kotlin/org/occasi/project/presentation/util/`
    - Define constants: `PHONE`, `EMAIL`, `NAME`, `ADDRESS`, `OTP`, `PRICE`, `QUANTITY`, `PASSWORD`
    - _Requirements: 13.1–13.6_

  - [x] 4.2 Create `DebouncedValidator.kt` in `commonMain/kotlin/org/occasi/project/presentation/util/`
    - Implement `validate(fieldKey, value, validator, onResult)` with 300ms debounce using coroutine `delay`
    - Implement `validateImmediate(fieldKey, value, validator, onResult)` that cancels pending job and validates synchronously
    - Implement `cancel(fieldKey)` to cancel pending validation
    - Use `mutableMapOf<String, Job>()` to track per-field debounce jobs
    - _Requirements: 12.1, 12.2_

  - [x] 4.3 Create `ValidatedTextField.kt` composable in `commonMain/kotlin/org/occasi/project/presentation/components/`
    - Wrap `OutlinedTextField` with error display below
    - Accept `error: String?` parameter; show error text in `MaterialTheme.colorScheme.error` color
    - Use `AnimatedVisibility` with `fadeIn()`/`fadeOut()` for error appearance
    - Add `onFocusChanged` modifier to detect blur and invoke `onFocusLost` callback
    - Add `semantics { liveRegion = LiveRegionMode.Polite }` for accessibility
    - Accept `keyboardType` parameter for numeric-only fields
    - _Requirements: 11.1, 11.2, 11.3, 11.4_

- [x] 5. Integrate validation into Auth and OTP screens
  - [x] 5.1 Update `AuthViewModel` with validation support
    - Add `fieldErrors: Map<String, String>` and `touchedFields: Set<String>` to UI state
    - Add `DebouncedValidator` instance
    - Add `onPhoneChanged(value)` that filters non-digits, updates state, and triggers debounced `validatePhone`
    - Add `onPhoneBlur()` that triggers immediate validation
    - Add `isFormValid` derived property (phone passes validation and is non-empty)
    - Only show errors for touched fields; mark all touched on submit
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 10.1, 10.2, 12.3, 12.4, 13.1_

  - [x] 5.2 Update Auth screen composable to use `ValidatedTextField`
    - Replace phone input with `ValidatedTextField` passing `error = state.fieldErrors[FieldKeys.PHONE]`
    - Set `keyboardType = KeyboardType.Number`
    - Wire `onFocusLost` to ViewModel's `onPhoneBlur()`
    - Disable Continue button when `!state.isFormValid`
    - _Requirements: 4.1, 4.2, 10.3, 11.1_

  - [x] 5.3 Update `OtpViewModel` with validation support
    - Add `fieldErrors` and `touchedFields` to UI state
    - Add real-time (no debounce) validation on each keystroke for OTP field
    - Filter non-digit input for OTP field
    - Add `isFormValid` derived property (OTP passes validation)
    - _Requirements: 8.1, 8.2, 8.3, 8.4, 10.1, 10.2, 13.2_

  - [x] 5.4 Update OTP screen composable to use `ValidatedTextField`
    - Replace OTP input with `ValidatedTextField` passing error state
    - Set `keyboardType = KeyboardType.Number`
    - Disable Verify button when `!state.isFormValid`
    - _Requirements: 8.1, 10.3, 11.1_

- [x] 6. Integrate validation into Booking Creation flow
  - [x] 6.1 Update `BookingCreationViewModel` with validation support
    - Add `fieldErrors: Map<String, String>` and `touchedFields: Set<String>` to UI state
    - Add `DebouncedValidator` instance
    - Add field change handlers: `onNameChanged`, `onPhoneChanged`, `onEmailChanged`, `onAddressChanged`
    - Add blur handlers: `onNameBlur`, `onPhoneBlur`, `onEmailBlur`, `onAddressBlur`
    - Filter non-digits for phone input
    - Email validation only when non-empty (optional field)
    - Add `isFormValid` derived property checking all required fields
    - Mark all fields touched on submit
    - _Requirements: 4.1–4.5, 5.1–5.4, 6.1–6.4, 7.1–7.4, 10.1, 10.2, 12.1–12.4, 13.3_

  - [x] 6.2 Update Booking Creation screen composables to use `ValidatedTextField`
    - Replace name, phone, email, address inputs with `ValidatedTextField`
    - Wire `onFocusLost` callbacks to blur handlers
    - Set appropriate `keyboardType` for each field
    - Disable Next/Submit buttons when `!state.isFormValid`
    - _Requirements: 10.3, 11.1–11.4, 13.3_

- [x] 7. Integrate validation into Artist Onboarding screen
  - [x] 7.1 Update `OnboardingViewModel` with validation support
    - Add `fieldErrors: Map<String, String>` and `touchedFields: Set<String>` to state
    - Add `DebouncedValidator` instance
    - Add field change handlers for name, phone, email, and pricing fields
    - Add blur handlers for each field
    - Validate pricing fields using `validatePrice`
    - Add `isFormValid` derived property checking all required fields
    - Mark all fields touched on submit
    - _Requirements: 4.1–4.5, 5.1–5.3, 6.1–6.4, 9.1–9.3, 10.1, 10.2, 12.1–12.4, 13.4_

  - [x] 7.2 Update Onboarding screen composable to use `ValidatedTextField`
    - Replace name, phone, email, pricing inputs with `ValidatedTextField`
    - Wire `onFocusLost` callbacks to blur handlers
    - Set appropriate `keyboardType` for each field
    - Disable Continue button when `!state.isFormValid`
    - _Requirements: 10.3, 11.1–11.4, 13.4_

- [x] 8. Integrate validation into Card Order and Profile screens
  - [x] 8.1 Update `CardOrderViewModel` with validation support
    - Add `fieldErrors: Map<String, String>` and `touchedFields: Set<String>` to UI state
    - Add `DebouncedValidator` instance
    - Add field change and blur handlers for name, phone, address, quantity fields
    - Validate quantity using `validateQuantity(input, min, max)` with card-specific bounds
    - Add `isFormValid` derived property
    - _Requirements: 6.1–6.4, 7.1–7.4, 9.4, 9.5, 10.1, 10.2, 12.1–12.4, 13.5_

  - [x] 8.2 Update Card Order screen composables to use `ValidatedTextField`
    - Replace name, phone, address, quantity inputs with `ValidatedTextField`
    - Wire `onFocusLost` callbacks
    - Disable Next/Submit buttons when `!state.isFormValid`
    - _Requirements: 10.3, 11.1–11.4, 13.5_

  - [x] 8.3 Update `ProfileViewModel` with validation support
    - Add `fieldErrors: Map<String, String>` and `touchedFields: Set<String>` to UI state
    - Add `DebouncedValidator` instance
    - Add field change and blur handlers for name, phone, email fields
    - Add `isFormValid` derived property
    - _Requirements: 6.1–6.4, 4.1–4.5, 5.1–5.3, 10.1, 10.2, 12.1–12.4, 13.6_

  - [x] 8.4 Update Profile edit screen composable to use `ValidatedTextField`
    - Replace name, phone, email inputs with `ValidatedTextField`
    - Wire `onFocusLost` callbacks
    - Disable Save button when `!state.isFormValid`
    - _Requirements: 10.3, 11.1–11.4, 13.6_

- [x] 9. Checkpoint — Ensure frontend compiles and all screens render correctly
  - Ensure all tests pass, ask the user if questions arise.

- [x] 10. Write property test for submit button gating (Property 9)
  - Create `SubmitGatingPropertyTest.kt` in `commonTest/kotlin/org/occasi/project/presentation/util/`
  - **Property 9: Submit button gating correctness**
  - Generate random form states (maps of field values), apply validation functions, verify `isFormValid` is true only when all required fields pass and are non-empty
  - **Validates: Requirements 10.1, 10.2**

- [x] 11. Write unit tests for DebouncedValidator and ValidatedTextField
  - Create `DebouncedValidatorTest.kt` in `commonTest/kotlin/org/occasi/project/presentation/util/`
  - Test that validation does NOT fire before 300ms delay
  - Test that validation DOES fire after 300ms delay
  - Test that `validateImmediate` fires without delay
  - Test that rapid keystrokes cancel previous debounce jobs
  - Test that untouched fields show no errors on initial load
  - _Requirements: 12.1, 12.2, 12.3_

- [x] 12. Final checkpoint — Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- The `ValidationEngine` is a stateless Kotlin `object` — no DI registration needed
- The `InputSanitizer` is also a stateless `object` — called directly in service methods
- No new dependencies are required; Jakarta Bean Validation and kotlinx.coroutines are already on the classpath
- The existing `GlobalExceptionHandler` already handles `MethodArgumentNotValidException` → `VALIDATION_ERROR` response format
