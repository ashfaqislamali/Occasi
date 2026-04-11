# Implementation Plan: Pricing & Booking Overhaul

## Overview

Backend-first implementation: introduce the `ComplexityTier` enum and `ArtistPricing` entity, update price resolution in `BookingService`, extend artist registration with `coverImage`/`pricingTiers`, add the artists-by-complexity endpoint, and update the `DataSeeder`. Then frontend: add `BRIDAL` to the `Complexity` enum, extend onboarding with profile photo/city/pricing, build the 3-step `BookingCreationScreen`, update `ArtistDetailScreen` and `DesignDetailScreen` for dual booking flows, wire DI and navigation.

## Tasks

- [x] 1. Backend: ComplexityTier enum, ArtistPricing entity, and repository
  - [x] 1.1 Create `ComplexityTier` enum in `application/src/main/kotlin/com/occasi/application/model/`
    - Enum with values: `SIMPLE`, `MID`, `COMPLEX`, `BRIDAL`
    - _Requirements: 1.3, 2.1_

  - [x] 1.2 Create `ArtistPricing` JPA entity in `application/src/main/kotlin/com/occasi/application/model/ArtistPricing.kt`
    - Fields: `id`, `artist` (`@ManyToOne` to `HennaArtist`), `complexity` (`@Enumerated(EnumType.STRING)`), `price` (Int, > 0)
    - Add unique constraint on `(artist_id, complexity)`
    - Add `@OneToMany` back-reference on `HennaArtist` for `pricingTiers`
    - _Requirements: 1.1, 1.2, 1.4_

  - [x] 1.3 Create `ArtistPricingRepository` in `application/src/main/kotlin/com/occasi/application/repository/ArtistPricingRepository.kt`
    - Methods: `findByArtistId`, `findByArtistIdAndComplexity`, `findByComplexity`
    - _Requirements: 1.1, 1.2_

  - [x] 1.4 Write property test: Pricing Tier Uniqueness and Count (Property 5)
    - **Property 5: Pricing Tier Uniqueness and Count**
    - For any artist registered with N pricing tiers, exactly N ArtistPricing rows exist, and at most one per (artist_id, complexity)
    - **Validates: Requirements 1.2, 7.4**

  - [x] 1.5 Write property test: Price Positivity Invariant (Property 3)
    - **Property 3: Price Positivity Invariant**
    - For any valid ArtistPricing entity, the price value is > 0
    - **Validates: Requirements 1.4, 3.5**

- [x] 2. Backend: Update HennaDesign complexity validation and extend ArtistRegisterRequest DTO
  - [x] 2.1 Update `HennaDesign.init` block in `application/src/main/kotlin/com/occasi/application/model/HennaDesign.kt`
    - Add `"Bridal"` to the allowed complexity values: `listOf("Simple", "Mid", "Complex", "Bridal")`
    - _Requirements: 2.3, 17.2_

  - [x] 2.2 Update `ArtistRegistrationRequest` DTO in `application/src/main/kotlin/com/occasi/application/dto/ArtistRegistrationRequest.kt`
    - Add fields: `password: String`, `coverImage: String? = null`, `pricingTiers: Map<String, Int>? = null`
    - _Requirements: 5.4, 7.4, 8.1, 8.2, 8.3_

  - [x] 2.3 Add `ArtistPricingNotFoundException` to `application/src/main/kotlin/com/occasi/application/exception/ArtistExceptions.kt`
    - _Requirements: 3.1_

- [x] 3. Backend: Price resolution in BookingService
  - [x] 3.1 Add `ArtistPricingRepository` dependency to `BookingService` constructor
    - _Requirements: 3.1_

  - [x] 3.2 Implement `resolveBookingPrice(artistId: Long, designId: Long): Int` in `BookingService`
    - Look up design to get complexity, convert to `ComplexityTier`, look up `ArtistPricing`
    - Return `artistPricing.price` if found, else fall back to `design.price`
    - Log a warning on fallback
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5_

  - [x] 3.3 Update `createBooking()` in `BookingService` to use `resolveBookingPrice()` instead of `design.price`
    - Replace `price = design.price` with `price = resolveBookingPrice(request.artistId, request.designId)`
    - Also use resolved price for Razorpay order amount
    - _Requirements: 15.1, 15.2, 15.3_

  - [x] 3.4 Write property test: Price Resolution Consistency (Property 1)
    - **Property 1: Price Resolution Consistency**
    - For any artist+design where ArtistPricing exists, resolved price equals ArtistPricing.price
    - **Validates: Requirements 3.1, 3.2, 9.2, 10.4, 15.1, 15.2**

  - [x] 3.5 Write property test: Price Fallback to Design Price (Property 2)
    - **Property 2: Price Fallback to Design Price**
    - For any artist+design where no ArtistPricing exists, resolved price equals design.price
    - **Validates: Requirements 3.3, 10.5, 15.3, 17.1**

- [x] 4. Backend: Update ArtistAuthService.registerArtist with coverImage and pricingTiers
  - [x] 4.1 Add `ArtistPricingRepository` dependency to `ArtistAuthService` constructor
    - _Requirements: 7.4_

  - [x] 4.2 Update `registerArtist()` in `ArtistAuthService`
    - Set `coverImage` from request on the `HennaArtist` entity
    - After saving artist, if `pricingTiers` provided: validate all values > 0 and keys are valid `ComplexityTier` names, create `ArtistPricing` rows, compute `startingPrice = min(tiers.values)`, save artist again
    - If no `pricingTiers`, set `startingPrice = 0`
    - Add password validation (>= 8 chars)
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 5.4, 6.3, 7.4, 7.5, 7.6, 7.7, 8.1, 8.2, 8.3, 17.3_

  - [x] 4.3 Write property test: Starting Price Minimality (Property 4)
    - **Property 4: Starting Price Minimality**
    - For any artist with pricing tiers, startingPrice equals min of all tier values and is <= every tier price
    - **Validates: Requirements 4.1, 4.4, 7.5**

  - [x] 4.4 Write property test: Registration Data Round-Trip (Property 13)
    - **Property 13: Registration Data Round-Trip**
    - For any registration with coverImage and cityName, persisted record contains the same values
    - **Validates: Requirements 5.4, 6.3**

  - [x] 4.5 Write property test: Registration Validation Rejects Invalid Inputs (Property 14)
    - **Property 14: Registration Validation Rejects Invalid Inputs**
    - Zero/negative pricing tier values, invalid tier keys, invalid email, short password all rejected
    - **Validates: Requirements 7.6, 7.7, 8.2, 8.3**

- [x] 5. Backend: Artists-by-complexity endpoint and DataSeeder update
  - [x] 5.1 Create `ArtistWithPriceDto` in `application/src/main/kotlin/com/occasi/application/dto/`
    - Fields: `artistId`, `artistName`, `coverImage`, `rating`, `priceForComplexity`
    - _Requirements: 16.2_

  - [x] 5.2 Add `getArtistsForComplexity(complexity: String)` to `HennaArtistService`
    - Query `ArtistPricingRepository.findByComplexity()`, map to `ArtistWithPriceDto`, sort by price ascending
    - _Requirements: 16.1, 16.2, 16.3, 16.4_

  - [x] 5.3 Add `GET /henna-artists?complexity={complexity}` query parameter handling to `HennaArtistController`
    - When `complexity` param is present, delegate to `getArtistsForComplexity()`; otherwise return all artists as before
    - _Requirements: 16.1, 16.3_

  - [x] 5.4 Update `DataSeeder` to seed `ArtistPricing` rows
    - For each seeded artist, create pricing rows for all four `ComplexityTier` values with realistic prices
    - Compute and set `startingPrice` on each artist
    - Requires seeding `HennaArtist` records in the seeder (add if not present) and linking designs to artists
    - _Requirements: 18.1, 18.2_

  - [x] 5.5 Write property test: Artists-for-Complexity Filtering (Property 11)
    - **Property 11: Artists-for-Complexity Filtering**
    - All returned artists have a pricing row for the queried complexity; artists without one are excluded
    - **Validates: Requirements 16.1, 16.2, 16.3**

  - [x] 5.6 Write property test: Artists-for-Complexity Sorting (Property 12)
    - **Property 12: Artists-for-Complexity Sorting**
    - Results are sorted by price ascending
    - **Validates: Requirements 10.3, 16.4**

- [x] 6. Backend checkpoint
  - Ensure all backend tests pass, ask the user if questions arise.

- [x] 7. Frontend: Complexity enum update and ArtistPricingDto
  - [x] 7.1 Add `BRIDAL` variant to the frontend `Complexity` enum
    - Add `BRIDAL("Bridal")` to the enum and update `fromString()` to handle `"bridal"`
    - Locate the existing enum in the frontend codebase (likely in domain/model or data/remote/dto)
    - _Requirements: 2.2, 2.4_

  - [x] 7.2 Create `ArtistPricingDto` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/`
    - `@Serializable data class ArtistPricingDto(val complexity: String, val price: Int)`
    - _Requirements: 1.1_

  - [x] 7.3 Write property test: Complexity Enum Round-Trip (Property 6)
    - **Property 6: Complexity Enum Round-Trip**
    - For any Complexity value, `fromString(c.displayName) == c`; unrecognized strings return SIMPLE
    - **Validates: Requirements 2.3, 2.4**

- [x] 8. Frontend: Update OnboardingScreen, OnboardingState, and OnboardingViewModel
  - [x] 8.1 Extend `OnboardingState` with new fields
    - Add: `profilePhoto: String? = null`, `city: String = ""`, `pricingSimple: String = ""`, `pricingMid: String = ""`, `pricingComplex: String = ""`, `pricingBridal: String = ""`
    - _Requirements: 5.2, 6.2, 7.1_

  - [x] 8.2 Add new `OnboardingEvent` variants and handlers in `OnboardingViewModel`
    - Events: `UpdateProfilePhoto`, `UpdateCity`, `UpdatePricingSimple`, `UpdatePricingMid`, `UpdatePricingComplex`, `UpdatePricingBridal`
    - Validate pricing values are positive integers before continuing
    - _Requirements: 5.1, 5.2, 6.1, 6.2, 7.1, 7.2_

  - [x] 8.3 Update `OnboardingScreen` UI
    - Add profile photo upload control (image picker → base64)
    - Add city text input field
    - Add four pricing input fields (Simple, Mid, Complex, Bridal) with ₹ prefix
    - _Requirements: 5.1, 6.1, 7.1_

  - [x] 8.4 Update `Screen.ArtistVerification` data class to include new fields
    - Add: `profilePhoto: String?`, `city: String`, `pricingSimple: String`, `pricingMid: String`, `pricingComplex: String`, `pricingBridal: String`
    - Update `onContinue()` in `OnboardingViewModel` to pass new fields
    - _Requirements: 5.3, 7.3_

- [x] 9. Frontend: Update ArtistVerificationScreen and ArtistRegisterRequestDto
  - [x] 9.1 Update `ArtistVerificationScreen` to display new fields for review
    - Show profile photo preview, city, and all four pricing tier values
    - _Requirements: 5.3, 7.3_

  - [x] 9.2 Update `ArtistRegisterRequestDto` in frontend DTOs
    - Add: `coverImage: String? = null`, `pricingTiers: Map<String, Int>? = null`
    - _Requirements: 5.4, 7.4_

  - [x] 9.3 Update `ArtistVerificationViewModel` (or the registration call site) to build the updated DTO
    - Map `profilePhoto` → `coverImage`, build `pricingTiers` map from the four pricing strings
    - Pass `city` as `cityName`
    - _Requirements: 5.4, 6.3, 7.4_

- [x] 10. Frontend: BookingCreationScreen, ViewModel, and State
  - [x] 10.1 Create `BookingCreationState` and `BookingStep` enum
    - In `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/bookingcreation/`
    - State fields as defined in design: currentStep, context fields, step 1/2/3 fields, loading/error/success
    - _Requirements: 11.1, 11.2, 11.3_

  - [x] 10.2 Create `BookingCreationViewModel`
    - Inject `CreateBookingUseCase` (or `BookingRepository`)
    - Implement `validateAndAdvance()` with step-specific validation per design spec
    - Implement `goBack()` preserving all entered data
    - Implement `submitBooking()` calling the backend with all collected data including resolved price
    - Implement field update functions for each input
    - _Requirements: 11.2, 11.4, 11.5, 12.2, 12.3, 12.4, 12.5, 13.2, 13.3, 13.4, 13.5, 14.3, 14.4, 14.5_

  - [x] 10.3 Create `BookingCreationScreen` Composable
    - 3-step UI: Step 1 (date picker + time picker), Step 2 (name, phone, email, address fields), Step 3 (summary + payment method selection + confirm button)
    - Display design name, artist name, complexity, price as context header across all steps
    - Show inline validation errors from state
    - Back button navigates to previous step
    - _Requirements: 11.1, 11.3, 11.5, 12.1, 13.1, 14.1, 14.2_

  - [x] 10.4 Write property test: Date/Time Step Validation (Property 7)
    - **Property 7: Date/Time Step Validation**
    - Blank date → date error, blank time → time error, past date → date error, valid → advance to USER_DETAILS
    - **Validates: Requirements 12.2, 12.3, 12.4, 12.5**

  - [x] 10.5 Write property test: User Details Step Validation (Property 8)
    - **Property 8: User Details Step Validation**
    - Blank name → name error, invalid phone → phone error, blank address → address error, valid → advance to PAYMENT_SUMMARY
    - **Validates: Requirements 13.2, 13.3, 13.4, 13.5**

  - [x] 10.6 Write property test: Back Navigation Data Preservation (Property 9)
    - **Property 9: Back Navigation Data Preservation**
    - Navigating back and forward preserves all entered data
    - **Validates: Requirements 11.5**

  - [x] 10.7 Write property test: Step Advancement Requires Validation (Property 10)
    - **Property 10: Step Advancement Requires Validation**
    - Step only advances when all validation rules pass; otherwise step remains unchanged
    - **Validates: Requirements 11.4**

  - [x] 10.8 Write property test: Submission Failure Preserves Form Data (Property 15)
    - **Property 15: Submission Failure Preserves Form Data**
    - On submission failure, all form data is preserved for retry
    - **Validates: Requirements 14.5**

- [x] 11. Frontend: Update ArtistDetailScreen for Artist → Design → Book flow
  - [x] 11.1 Update `ArtistDetailScreen` to display pricing tiers
    - Show the artist's pricing tiers (Simple, Mid, Complex, Bridal) on the detail screen
    - _Requirements: 9.1_

  - [x] 11.2 Update design tap handler on `ArtistDetailScreen`
    - Resolve price as `artist.pricingTiers[design.complexity] ?: artist.startingPrice`
    - Navigate to `Screen.BookingCreation(designId, artistId, price, designName, artistName, complexity)`
    - _Requirements: 9.2, 9.3, 9.4_

- [x] 12. Frontend: Update DesignDetailScreen for Design → Artist → Book flow
  - [x] 12.1 Fetch artists for the design's complexity on `DesignDetailScreen`
    - Call `GET /henna-artists?complexity={complexity}` and display the artist list with rates
    - Sort by price ascending
    - _Requirements: 10.1, 10.2, 10.3_

  - [x] 12.2 Add artist tap handler on `DesignDetailScreen`
    - Resolve price as `selectedArtist.pricingTiers[design.complexity] ?: design.price`
    - Navigate to `Screen.BookingCreation(designId, artistId, price, designName, artistName, complexity)`
    - _Requirements: 10.4, 10.5, 10.6_

- [x] 13. Frontend: Screen sealed class, DI wiring, and navigation
  - [x] 13.1 Add `BookingCreation` data class to `Screen` sealed class in `Screens.kt`
    - Fields: `designId: Long`, `artistId: Long`, `price: Int`, `designName: String`, `artistName: String`, `complexity: String`
    - _Requirements: 11.1_

  - [x] 13.2 Register `BookingCreationViewModel` in `AppModule.kt` Koin DI
    - Parameterized viewModel with designId, artistId, price, designName, artistName, complexity
    - _Requirements: 11.2_

  - [x] 13.3 Add `BookingCreation` route handling in `NavHost.kt`
    - Instantiate `BookingCreationScreen` with the ViewModel from Koin
    - _Requirements: 11.1_

- [x] 14. Frontend checkpoint
  - Ensure all frontend tests pass, ask the user if questions arise.

- [x] 15. Final integration checkpoint
  - Ensure all backend and frontend tests pass end-to-end, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Backend tasks (1–6) should be completed before frontend tasks (7–14)
- Each task references specific requirements for traceability
- Property tests validate universal correctness properties from the design document
- Checkpoints ensure incremental validation at backend, frontend, and integration boundaries
