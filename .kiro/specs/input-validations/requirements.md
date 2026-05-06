# Requirements Document

## Introduction

This feature adds comprehensive input validation across the Occasi marketplace — both on the Spring Boot backend (Jakarta Bean Validation annotations, input sanitization) and the KMP Compose frontend (inline error display, real-time validation, submit-button gating). The goal is to ensure data integrity, prevent XSS attacks, and provide immediate user feedback when inputs are invalid. The error-handling spec already defines the `VALIDATION_ERROR` response format; this spec focuses on the validation rules themselves and the UX for surfacing errors.

## Glossary

- **Validation_Engine**: A shared utility module (Kotlin object) in the frontend `commonMain` that contains all field validation functions, returning either null (valid) or an error message string.
- **Backend_Validator**: The combination of Jakarta Bean Validation annotations on request DTOs and the `@Valid` annotation on controller parameters that triggers automatic constraint checking.
- **Input_Sanitizer**: A backend utility that strips HTML/script tags from text inputs before persistence to prevent stored XSS.
- **Inline_Error**: A validation error message displayed directly below the input field it relates to, styled in the error color.
- **Field_Error_Map**: A `Map<String, String>` in ViewModel UI state where keys are field identifiers and values are error messages, used to drive inline error display.
- **Debounced_Validation**: Validation triggered after the user stops typing for a short delay (300ms), providing real-time feedback without excessive recomposition.

## Requirements

### Requirement 1: Shared Validation Engine

**User Story:** As a developer, I want a single source of truth for all validation rules in the frontend, so that validation logic is consistent across all screens and testable in isolation.

#### Acceptance Criteria

1. THE Validation_Engine SHALL expose a pure function `validatePhone(input: String): String?` that returns null when the input is exactly 10 decimal digits, and returns an error message otherwise.
2. THE Validation_Engine SHALL expose a pure function `validateEmail(input: String): String?` that returns null when the input matches a standard email format (local@domain.tld with at least one character before @, at least one character between @ and dot, and at least two characters after the last dot), and returns an error message otherwise.
3. THE Validation_Engine SHALL expose a pure function `validateName(input: String): String?` that returns null when the input is between 2 and 100 characters (inclusive, after trimming), and returns an error message otherwise.
4. THE Validation_Engine SHALL expose a pure function `validateAddress(input: String): String?` that returns null when the input is between 5 and 500 characters (inclusive, after trimming), and returns an error message otherwise.
5. THE Validation_Engine SHALL expose a pure function `validateOtp(input: String): String?` that returns null when the input is exactly 6 decimal digits, and returns an error message otherwise.
6. THE Validation_Engine SHALL expose a pure function `validatePrice(input: String): String?` that returns null when the input parses to a positive integer (greater than zero), and returns an error message otherwise.
7. THE Validation_Engine SHALL expose a pure function `validateQuantity(input: String, min: Int, max: Int): String?` that returns null when the input parses to an integer within the specified range (inclusive), and returns an error message otherwise.

### Requirement 2: Backend Request DTO Validation

**User Story:** As a backend developer, I want all request DTOs annotated with Jakarta Bean Validation constraints, so that invalid data is rejected before reaching service logic.

#### Acceptance Criteria

1. WHEN a request body is submitted to any controller endpoint, THE Backend_Validator SHALL trigger validation via the `@Valid` annotation on the controller method parameter.
2. THE Backend_Validator SHALL annotate `SendOtpRequest.phone` with `@NotBlank` and `@Pattern(regexp = "^\\d{10}$")`.
3. THE Backend_Validator SHALL annotate `VerifyOtpRequest.phone` with `@NotBlank` and `@Pattern(regexp = "^\\d{10}$")`, and `VerifyOtpRequest.otp` with `@NotBlank` and `@Pattern(regexp = "^\\d{6}$")`.
4. THE Backend_Validator SHALL annotate `CreateBookingRequest.customerName` with `@NotBlank`, `@Size(min = 2, max = 100)`.
5. THE Backend_Validator SHALL annotate `CreateBookingRequest.customerPhone` with `@NotBlank`, `@Pattern(regexp = "^\\d{10}$")`.
6. THE Backend_Validator SHALL annotate `CreateBookingRequest.serviceAddress` with `@NotBlank`, `@Size(min = 5, max = 500)`.
7. THE Backend_Validator SHALL annotate `CreateBookingRequest.customerEmail` with `@Email` when the value is non-null.
8. THE Backend_Validator SHALL annotate `CreateBookingRequest.scheduledDateTime` with `@NotBlank`.
9. THE Backend_Validator SHALL annotate `CreateBookingRequest.paymentMethod` with `@NotBlank`.
10. THE Backend_Validator SHALL annotate `ArtistRegisterRequest.name` with `@NotBlank`, `@Size(min = 2, max = 100)`.
11. THE Backend_Validator SHALL annotate `ArtistRegisterRequest.email` with `@NotBlank`, `@Email`.
12. THE Backend_Validator SHALL annotate `ArtistRegisterRequest.mobileNumber` with `@NotBlank`, `@Pattern(regexp = "^\\d{10}$")`.
13. THE Backend_Validator SHALL annotate `ArtistRegisterRequest.password` with `@NotBlank`, `@Size(min = 8, max = 128)`.
14. THE Backend_Validator SHALL annotate `CreateCardOrderRequest.quantity` with `@Min(1)`, `@Max(10000)`.
15. THE Backend_Validator SHALL annotate `CreateCardOrderRequest.deliveryAddress` with `@NotBlank`, `@Size(min = 5, max = 500)`.
16. THE Backend_Validator SHALL annotate `CreateReviewRequest.overallRating` with `@Min(1)`, `@Max(5)`.
17. THE Backend_Validator SHALL annotate `ArtistLoginRequest.email` with `@NotBlank`, `@Email` and `ArtistLoginRequest.password` with `@NotBlank`.
18. THE Backend_Validator SHALL annotate `SendEmailOtpRequest.email` with `@NotBlank`, `@Email`.
19. THE Backend_Validator SHALL annotate `RefreshTokenRequest.refreshToken` and `LogoutRequest.refreshToken` with `@NotBlank`.
20. WHEN validation fails, THE Backend_Validator SHALL return a 400 response with error code `VALIDATION_ERROR` and a message listing the invalid fields, as already handled by the `GlobalExceptionHandler`.

### Requirement 3: Input Sanitization

**User Story:** As a security engineer, I want all user-provided text inputs sanitized before storage, so that stored XSS attacks are prevented.

#### Acceptance Criteria

1. THE Input_Sanitizer SHALL strip all HTML tags from text input strings before they are persisted to the database.
2. THE Input_Sanitizer SHALL remove `<script>` blocks (including content between opening and closing script tags) from text inputs.
3. THE Input_Sanitizer SHALL preserve plain text content that does not contain HTML markup.
4. THE Input_Sanitizer SHALL be applied to all string fields in request DTOs that accept free-form user text (names, addresses, review text, cancellation reasons).
5. IF a text input contains only HTML tags with no plain text content, THEN THE Input_Sanitizer SHALL return an empty string.

### Requirement 4: Frontend Phone Validation

**User Story:** As a user, I want immediate feedback when I enter an invalid phone number, so that I can correct it before submitting.

#### Acceptance Criteria

1. WHEN the user types in a phone number field and pauses for 300ms, THE Validation_Engine SHALL validate the current input and display an Inline_Error if invalid.
2. WHEN the user leaves a phone number field (blur event), THE Validation_Engine SHALL validate the current input and display an Inline_Error if invalid.
3. WHILE the phone number field contains fewer than 10 characters or non-numeric characters, THE Inline_Error SHALL display "Phone number must be exactly 10 digits".
4. WHEN the phone number field contains exactly 10 numeric digits, THE Inline_Error SHALL be cleared.
5. THE phone number field SHALL restrict input to numeric characters only (digits 0-9).

### Requirement 5: Frontend Email Validation

**User Story:** As a user, I want immediate feedback when I enter an invalid email address, so that I can correct it before submitting.

#### Acceptance Criteria

1. WHEN the user leaves an email field (blur event), THE Validation_Engine SHALL validate the current input and display an Inline_Error if invalid.
2. WHILE the email field contains text that does not match a valid email format, THE Inline_Error SHALL display "Please enter a valid email address".
3. WHEN the email field contains a valid email format, THE Inline_Error SHALL be cleared.
4. WHERE the email field is optional (e.g., booking flow), THE Validation_Engine SHALL only validate when the field is non-empty.

### Requirement 6: Frontend Name Validation

**User Story:** As a user, I want immediate feedback when my name entry is too short or too long, so that I can correct it before submitting.

#### Acceptance Criteria

1. WHEN the user leaves a name field (blur event), THE Validation_Engine SHALL validate the current input and display an Inline_Error if invalid.
2. WHILE the name field (after trimming) contains fewer than 2 characters, THE Inline_Error SHALL display "Name must be at least 2 characters".
3. WHILE the name field (after trimming) contains more than 100 characters, THE Inline_Error SHALL display "Name must be at most 100 characters".
4. WHEN the name field contains between 2 and 100 characters (inclusive, after trimming), THE Inline_Error SHALL be cleared.

### Requirement 7: Frontend Address Validation

**User Story:** As a user, I want immediate feedback when my address entry is too short or too long, so that I can correct it before submitting.

#### Acceptance Criteria

1. WHEN the user leaves an address field (blur event), THE Validation_Engine SHALL validate the current input and display an Inline_Error if invalid.
2. WHILE the address field (after trimming) contains fewer than 5 characters, THE Inline_Error SHALL display "Address must be at least 5 characters".
3. WHILE the address field (after trimming) contains more than 500 characters, THE Inline_Error SHALL display "Address must be at most 500 characters".
4. WHEN the address field contains between 5 and 500 characters (inclusive, after trimming), THE Inline_Error SHALL be cleared.

### Requirement 8: Frontend OTP Validation

**User Story:** As a user, I want immediate feedback when I enter an invalid OTP code, so that I can correct it before submitting.

#### Acceptance Criteria

1. WHEN the user types in the OTP field, THE Validation_Engine SHALL validate the current input in real-time (no debounce needed for short fixed-length fields).
2. WHILE the OTP field contains fewer than 6 characters or non-numeric characters, THE Inline_Error SHALL display "OTP must be exactly 6 digits".
3. WHEN the OTP field contains exactly 6 numeric digits, THE Inline_Error SHALL be cleared.
4. THE OTP field SHALL restrict input to numeric characters only (digits 0-9).

### Requirement 9: Frontend Price and Quantity Validation

**User Story:** As a user, I want immediate feedback when I enter an invalid price or quantity, so that I can correct it before submitting.

#### Acceptance Criteria

1. WHEN the user leaves a price field (blur event), THE Validation_Engine SHALL validate the current input and display an Inline_Error if invalid.
2. WHILE the price field contains a value that is not a positive integer, THE Inline_Error SHALL display "Price must be a positive number".
3. WHEN the price field contains a valid positive integer, THE Inline_Error SHALL be cleared.
4. WHEN the user leaves a quantity field (blur event), THE Validation_Engine SHALL validate the current input and display an Inline_Error if invalid.
5. WHILE the quantity field contains a value outside the allowed range, THE Inline_Error SHALL display "Quantity must be between {min} and {max}".

### Requirement 10: Submit Button Gating

**User Story:** As a user, I want the submit button disabled until all required fields pass validation, so that I cannot accidentally submit invalid data.

#### Acceptance Criteria

1. WHILE any required field in the current form has a validation error or is empty, THE submit button SHALL be visually disabled and non-interactive.
2. WHEN all required fields in the current form pass validation, THE submit button SHALL become enabled and interactive.
3. THE submit button gating SHALL apply to: Auth screen Continue button, OTP screen Verify button, Booking flow Next/Submit buttons, Artist onboarding Continue button, Card order Next/Submit buttons, and Profile edit Save button.

### Requirement 11: Inline Error Display

**User Story:** As a user, I want validation errors shown next to the field they relate to, so that I can quickly identify and fix problems.

#### Acceptance Criteria

1. THE Inline_Error SHALL be displayed directly below the input field it relates to, with the error text styled in the Material theme error color.
2. THE Inline_Error SHALL appear with a fade-in animation when a validation error is detected.
3. THE Inline_Error SHALL disappear when the field value becomes valid.
4. THE Inline_Error SHALL be announced to screen readers for accessibility compliance.

### Requirement 12: Real-Time Validation Trigger

**User Story:** As a user, I want validation to happen as I type (with a short delay) or when I leave a field, so that I get feedback without waiting for form submission.

#### Acceptance Criteria

1. WHEN the user types in a text field, THE Validation_Engine SHALL debounce validation by 300ms before displaying an Inline_Error.
2. WHEN the user leaves a field (blur/focus-lost event), THE Validation_Engine SHALL immediately validate the field without debounce.
3. THE Validation_Engine SHALL NOT display errors for a field that the user has not yet interacted with (no errors on initial screen load).
4. WHEN the user submits the form, THE Validation_Engine SHALL validate all fields immediately regardless of interaction state.

### Requirement 13: Consistent Validation Across Screens

**User Story:** As a developer, I want all screens to use the same validation rules and error display patterns, so that the user experience is uniform.

#### Acceptance Criteria

1. THE Auth screen SHALL validate the phone number field using `Validation_Engine.validatePhone` and display an Inline_Error on failure.
2. THE OTP screen SHALL validate the OTP field using `Validation_Engine.validateOtp` and display an Inline_Error on failure.
3. THE Booking flow user details step SHALL validate name using `validateName`, phone using `validatePhone`, email using `validateEmail` (when non-empty), and address using `validateAddress`.
4. THE Artist onboarding screen SHALL validate name using `validateName`, phone using `validatePhone`, email using `validateEmail`, and pricing fields using `validatePrice`.
5. THE Card order details step SHALL validate name using `validateName`, phone using `validatePhone`, and delivery address using `validateAddress`.
6. THE Artist dashboard profile edit SHALL validate name using `validateName`, phone using `validatePhone`, and email using `validateEmail`.
