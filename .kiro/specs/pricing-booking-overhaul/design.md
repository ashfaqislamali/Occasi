# Design Document: Pricing & Booking Overhaul

## Overview

This feature overhauls the Occasi henna booking platform to support complexity-based artist pricing, improved artist onboarding (profile photo, city, pricing tiers), and a redesigned multi-step booking UI. Currently, designs carry a fixed price and bookings use `design.price` directly. The new model introduces an `ArtistPricing` entity where each artist sets their own rate per complexity tier (Simple, Mid, Complex, Bridal). The final booking price is resolved as the artist's rate for the selected design's complexity. A new BRIDAL complexity tier is added across the full stack.

Two booking entry flows are supported: (1) Artist → Design → Book, where the user picks an artist first, then a design, and the price is the artist's rate for that design's complexity; and (2) Design → Artist → Book, where the user picks a design first, then sees nearby artists with their rate for that complexity, picks one, and proceeds to book. The booking creation screen is redesigned as a 3-step flow (Date/Time → User Details → Payment Summary) with full validation, back navigation, and real data binding.

Artist onboarding is extended with profile photo upload (stored as `coverImage`), a city input field, and a 4-tier pricing input (₹ per tier). All new fields flow through the verification screen to the registration endpoint.

## Architecture

```mermaid
graph TD
    subgraph Frontend ["KMP Compose Frontend"]
        OS[OnboardingScreen] --> AVS[ArtistVerificationScreen]
        ADS[ArtistDetailScreen] --> BCS[BookingCreationScreen]
        DDS[DesignDetailScreen] --> BCS
        BCS --> S1[Step 1: Date/Time]
        BCS --> S2[Step 2: User Details]
        BCS --> S3[Step 3: Payment Summary]
    end

    subgraph Backend ["Spring Boot Backend"]
        AAC[ArtistAuthController] --> AAS[ArtistAuthService]
        AAS --> APR[ArtistPricingRepository]
        AAS --> HAR[HennaArtistRepository]
        BC[BookingController] --> BS[BookingService]
        BS --> APR
        BS --> HDR[HennaDesignRepository]
        BS --> HAR
        HAC[HennaArtistController] --> HAS[HennaArtistService]
        HAS --> APR
        HDC[HennaDesignController] --> HDS[HennaDesignService]
    end

    subgraph Database ["H2 Database"]
        HA_T[henna_artist]
        HD_T[henna_design]
        AP_T[artist_pricing]
        B_T[booking]
        HA_T --- AP_T
        AP_T --- HD_T
        B_T --- HA_T
        B_T --- HD_T
    end

    Frontend --> Backend
    Backend --> Database
```

## Sequence Diagrams

### Flow 1: Artist → Design → Book

```mermaid
sequenceDiagram
    participant U as User
    participant ADS as ArtistDetailScreen
    participant API as Backend API
    participant BCS as BookingCreationScreen

    U->>ADS: Tap artist card
    ADS->>API: GET /henna-artists/{id}
    API-->>ADS: Artist + designs + pricing tiers
    U->>ADS: Tap design from artist's gallery
    ADS->>ADS: Resolve price = artist.pricing[design.complexity]
    ADS->>BCS: Navigate(designId, artistId, computedPrice)
    BCS->>BCS: Step 1: Date/Time picker
    U->>BCS: Select date & time, tap Next
    BCS->>BCS: Step 2: User details form
    U->>BCS: Fill details, tap Next
    BCS->>BCS: Step 3: Payment summary
    U->>BCS: Confirm booking
    BCS->>API: POST /bookings (with computedPrice)
    API-->>BCS: BookingResponse
```

### Flow 2: Design → Artist → Book

```mermaid
sequenceDiagram
    participant U as User
    participant DDS as DesignDetailScreen
    participant API as Backend API
    participant BCS as BookingCreationScreen

    U->>DDS: Tap design card
    DDS->>API: GET /designs/{id}
    API-->>DDS: Design (with complexity)
    DDS->>API: GET /henna-artists?complexity={complexity}
    API-->>DDS: Artists with their rate for this complexity
    U->>DDS: Tap artist from list
    DDS->>DDS: Resolve price = selectedArtist.rateForComplexity
    DDS->>BCS: Navigate(designId, artistId, computedPrice)
    BCS->>BCS: 3-step booking flow
    U->>BCS: Confirm booking
    BCS->>API: POST /bookings (with computedPrice)
    API-->>BCS: BookingResponse
```

### Artist Onboarding with New Fields

```mermaid
sequenceDiagram
    participant U as Artist
    participant OS as OnboardingScreen
    participant AVS as ArtistVerificationScreen
    participant API as Backend API

    U->>OS: Fill name, phone, email, password
    U->>OS: Upload profile photo (base64)
    U->>OS: Enter city name
    U->>OS: Set pricing per tier (Simple, Mid, Complex, Bridal)
    U->>OS: Add portfolio images
    U->>OS: Tap Continue
    OS->>AVS: Navigate with all fields
    AVS->>AVS: Verify email OTP + phone OTP
    U->>AVS: Tap Finish
    AVS->>API: POST /artist-auth/register (with coverImage, cityName, pricingTiers)
    API->>API: Create HennaArtist + ArtistPricing rows
    API->>API: Compute startingPrice = min(pricingTiers)
    API-->>AVS: ArtistAuthResponse
    AVS->>AVS: Navigate to ArtistDashboard
```

## Components and Interfaces

### Component 1: ArtistPricing Entity (Backend)

**Purpose**: Stores per-artist, per-complexity pricing. One row per artist per complexity tier.

```kotlin
@Entity
data class ArtistPricing(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    var artist: HennaArtist,

    @Enumerated(EnumType.STRING)
    var complexity: ComplexityTier,

    var price: Int
)

enum class ComplexityTier {
    SIMPLE, MID, COMPLEX, BRIDAL
}
```

**Responsibilities**:
- Store artist-specific pricing per complexity tier
- Enforce unique constraint on (artist_id, complexity)
- Provide lookup by artist and complexity

### Component 2: ArtistPricingRepository (Backend)

**Purpose**: Data access for artist pricing.

```kotlin
interface ArtistPricingRepository : JpaRepository<ArtistPricing, Long> {
    fun findByArtistId(artistId: Long): List<ArtistPricing>
    fun findByArtistIdAndComplexity(artistId: Long, complexity: ComplexityTier): ArtistPricing?
    fun findByComplexity(complexity: ComplexityTier): List<ArtistPricing>
}
```

### Component 3: Updated BookingService (Backend)

**Purpose**: Resolves booking price from ArtistPricing instead of design.price.

```kotlin
// In BookingService.createBooking():
// OLD: price = design.price
// NEW: price = artistPricingRepository
//        .findByArtistIdAndComplexity(artist.id!!, ComplexityTier.valueOf(design.complexity.uppercase()))
//        ?.price ?: throw ArtistPricingNotFoundException(...)
```

### Component 4: BookingCreationScreen (Frontend)

**Purpose**: 3-step booking creation flow with real data binding.

```kotlin
// Navigation parameter — updated Screen sealed class
data class BookingCreation(
    val designId: Long,
    val artistId: Long,
    val price: Int,
    val designName: String,
    val artistName: String,
    val complexity: String
) : Screen()
```

**Responsibilities**:
- Step 1: Date/Time picker with validation (no past dates, business hours)
- Step 2: User details form (name, phone, email, address) with field validation
- Step 3: Payment summary showing design, artist, price, payment method selection
- Back navigation between steps
- State management via BookingCreationViewModel

### Component 5: Updated OnboardingScreen (Frontend)

**Purpose**: Extended artist onboarding with profile photo, city, and pricing tiers.

**New fields added to OnboardingState**:
```kotlin
data class OnboardingState(
    // ... existing fields ...
    val profilePhoto: String? = null,       // Base64 encoded image
    val city: String = "",
    val pricingSimple: String = "",         // ₹ amount as string for text field
    val pricingMid: String = "",
    val pricingComplex: String = "",
    val pricingBridal: String = "",
)
```

## Data Models

### Backend: Updated ArtistRegisterRequest DTO

```kotlin
data class ArtistRegisterRequest(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val coverImage: String? = null,                    // NEW: base64 profile photo
    val portfolioImageUrls: List<String> = emptyList(),
    val pricingTiers: Map<String, Int>? = null         // NEW: e.g. {"SIMPLE": 300, "MID": 800, ...}
)
```

**Validation Rules**:
- `name` must be non-blank
- `email` must be valid email format
- `mobileNumber` must be non-blank
- `password` must be >= 8 characters
- `pricingTiers` if provided, each value must be > 0
- `pricingTiers` keys must be valid ComplexityTier names
- `coverImage` if provided, must be valid base64 string

### Backend: Updated HennaDesign Complexity

The `HennaDesign.complexity` field and its `init` block must accept "Bridal" in addition to "Simple", "Mid", "Complex".

```kotlin
// Updated init block in HennaDesign entity:
init {
    require(name.isNotBlank()) { "Design name must not be empty" }
    require(complexity in listOf("Simple", "Mid", "Complex", "Bridal")) {
        "Complexity must be Simple, Mid, Complex, or Bridal"
    }
    require(tags.isNotBlank()) { "Tags must not be empty" }
    tags.split(",").forEach { tag ->
        require(tag.trim().isNotEmpty()) { "Each tag must be non-empty after trimming" }
    }
}
```

### Frontend: Updated Complexity Enum

```kotlin
enum class Complexity(val displayName: String) {
    SIMPLE("Simple"),
    MID("Mid"),
    COMPLEX("Complex"),
    BRIDAL("Bridal");

    companion object {
        fun fromString(value: String): Complexity = when (value.lowercase()) {
            "simple" -> SIMPLE
            "mid" -> MID
            "complex" -> COMPLEX
            "bridal" -> BRIDAL
            else -> SIMPLE
        }
    }
}
```

### Frontend: ArtistPricingDto

```kotlin
@Serializable
data class ArtistPricingDto(
    val complexity: String,  // "SIMPLE", "MID", "COMPLEX", "BRIDAL"
    val price: Int
)
```

### Frontend: Updated HennaArtist Domain Model

```kotlin
data class HennaArtist(
    val id: Long,
    val name: String,
    val email: String = "",
    val mobileNumber: String = "",
    val cityName: String = "",
    val location: String,
    val rating: Float,
    val reviewCount: Int,
    val startingPrice: Int,
    val coverImage: String,
    val isPopular: Boolean,
    val designIds: List<Long> = emptyList(),
    val portfolioImageUrls: List<String> = emptyList(),
    val pricingTiers: Map<Complexity, Int> = emptyMap()  // NEW
)
```

### Frontend: Updated ArtistRegisterRequestDto

```kotlin
@Serializable
data class ArtistRegisterRequestDto(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val coverImage: String? = null,                     // NEW
    val portfolioImageUrls: List<String> = emptyList(),
    val pricingTiers: Map<String, Int>? = null          // NEW
)
```

### Frontend: BookingCreationState

```kotlin
data class BookingCreationState(
    val currentStep: BookingStep = BookingStep.DATE_TIME,
    // Context
    val designId: Long = 0,
    val artistId: Long = 0,
    val designName: String = "",
    val artistName: String = "",
    val complexity: String = "",
    val price: Int = 0,
    // Step 1: Date/Time
    val selectedDate: String = "",       // ISO date string
    val selectedTime: String = "",       // HH:mm format
    val dateError: String? = null,
    val timeError: String? = null,
    // Step 2: User Details
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val serviceAddress: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val addressError: String? = null,
    // Step 3: Payment
    val paymentMethod: String = "ONLINE",  // "ONLINE" or "PAY_AFTER_SERVICE"
    // General
    val isLoading: Boolean = false,
    val error: String? = null,
    val bookingSuccess: Boolean = false,
    val bookingId: Long? = null
)

enum class BookingStep { DATE_TIME, USER_DETAILS, PAYMENT_SUMMARY }
```



## Key Functions with Formal Specifications

### Function 1: resolveBookingPrice()

```kotlin
fun resolveBookingPrice(artistId: Long, designComplexity: String): Int
```

**Preconditions:**
- `artistId` references an existing HennaArtist
- `designComplexity` is one of "Simple", "Mid", "Complex", "Bridal"
- An ArtistPricing row exists for this artist and complexity

**Postconditions:**
- Returns a positive integer representing the price in ₹
- The returned price equals the ArtistPricing.price for the given (artistId, complexity) pair
- If no pricing row exists, throws `ArtistPricingNotFoundException`

**Loop Invariants:** N/A

### Function 2: computeStartingPrice()

```kotlin
fun computeStartingPrice(artistId: Long): Int
```

**Preconditions:**
- `artistId` references an existing HennaArtist
- At least one ArtistPricing row exists for this artist

**Postconditions:**
- Returns `min(allPricingTiers.map { it.price })`
- Result is always > 0
- If no pricing tiers exist, returns 0

**Loop Invariants:**
- For each tier checked: `currentMin <= previousMin`

### Function 3: registerArtistWithPricing()

```kotlin
fun registerArtist(request: ArtistRegisterRequest): ArtistAuthResponse
```

**Preconditions:**
- `request.email` is not already registered
- `request.name` is non-blank
- `request.password.length >= 8`
- If `request.pricingTiers` is provided, all values are > 0

**Postconditions:**
- A new HennaArtist is persisted with coverImage and cityName set
- If pricingTiers provided: one ArtistPricing row per tier is created
- `artist.startingPrice` = min of all pricing tier values (or 0 if none)
- Returns valid ArtistAuthResponse with JWT tokens

**Loop Invariants:**
- For each pricing tier being saved: artist reference is consistent

### Function 4: validateBookingStep()

```kotlin
fun validateStep(step: BookingStep, state: BookingCreationState): BookingCreationState
```

**Preconditions:**
- `state` is a valid BookingCreationState
- `step` matches `state.currentStep`

**Postconditions:**
- If DATE_TIME: `selectedDate` is non-empty and not in the past; `selectedTime` is non-empty and in valid HH:mm format
- If USER_DETAILS: `customerName` is non-blank; `customerPhone` matches 10-digit pattern; `serviceAddress` is non-blank
- If validation passes: error fields are null and step advances
- If validation fails: appropriate error fields are set, step does not advance

**Loop Invariants:** N/A

### Function 5: getArtistsForComplexity()

```kotlin
fun getArtistsForComplexity(complexity: String): List<ArtistWithPriceDto>
```

**Preconditions:**
- `complexity` is a valid ComplexityTier name

**Postconditions:**
- Returns list of artists who have a pricing tier for the given complexity
- Each result includes the artist's rate for that specific complexity
- Results are sorted by price ascending
- Artists without a pricing row for this complexity are excluded

**Loop Invariants:** N/A

## Algorithmic Pseudocode

### Price Resolution Algorithm

```kotlin
/**
 * Resolves the booking price for a given artist and design combination.
 * The price comes from the artist's pricing tier matching the design's complexity.
 *
 * ALGORITHM:
 * 1. Look up the design to get its complexity
 * 2. Look up the artist's pricing for that complexity
 * 3. Return the artist's price, or fall back to design.price for backward compatibility
 */
fun resolveBookingPrice(artistId: Long, designId: Long): Int {
    val design = designRepository.findById(designId)
        .orElseThrow { BookingNotFoundException("Design not found") }

    val complexityTier = ComplexityTier.valueOf(design.complexity.uppercase())

    val artistPricing = artistPricingRepository
        .findByArtistIdAndComplexity(artistId, complexityTier)

    // Fallback to design.price for backward compatibility (artists without pricing tiers)
    return artistPricing?.price ?: design.price
}
```

**Preconditions:**
- artistId and designId reference existing entities

**Postconditions:**
- Returns artist-specific price if ArtistPricing exists
- Falls back to design.price if no ArtistPricing row found
- Result is always > 0

### Booking Creation Algorithm (Updated)

```kotlin
/**
 * Creates a booking using artist-complexity pricing.
 *
 * ALGORITHM:
 * 1. Validate all required fields
 * 2. Resolve entities (user, artist, design)
 * 3. Resolve price via ArtistPricing (fallback to design.price)
 * 4. Create booking with resolved price
 * 5. Handle payment method (Razorpay for ONLINE, auto-confirm for PAY_AFTER_SERVICE)
 * 6. Update design booking stats
 * 7. Return booking response
 */
fun createBooking(request: CreateBookingRequest): BookingResponse {
    // Step 1: Validate
    require(request.customerName.isNotBlank()) { "Customer name is required" }
    require(request.customerPhone.isNotBlank()) { "Customer phone is required" }
    require(request.serviceAddress.isNotBlank()) { "Service address is required" }
    require(request.scheduledDateTime.isNotBlank()) { "Scheduled date/time is required" }

    // Step 2: Resolve entities
    val user = userRepository.findById(request.userId).orElseThrow { ... }
    val artist = artistRepository.findById(request.artistId).orElseThrow { ... }
    val design = designRepository.findById(request.designId).orElseThrow { ... }

    // Step 3: Resolve price — NEW LOGIC
    val resolvedPrice = resolveBookingPrice(request.artistId, request.designId)

    // Step 4: Create booking with resolved price
    val booking = Booking(
        user = user,
        artist = artist,
        design = design,
        price = resolvedPrice,  // Was: design.price
        // ... rest unchanged
    )

    // Steps 5-7: unchanged from current implementation
    return toBookingResponse(bookingRepository.save(booking))
}
```

### Artist Registration Algorithm (Updated)

```kotlin
/**
 * Registers a new artist with optional pricing tiers and cover image.
 *
 * ALGORITHM:
 * 1. Check email uniqueness
 * 2. Create HennaArtist with coverImage and cityName
 * 3. Create portfolio images
 * 4. If pricingTiers provided, create ArtistPricing rows
 * 5. Compute startingPrice = min of all tier prices
 * 6. Save artist and generate auth tokens
 */
fun registerArtist(request: ArtistRegisterRequest): ArtistAuthResponse {
    if (hennaArtistRepository.findByEmail(request.email) != null) {
        throw DuplicateArtistEmailException()
    }

    val artist = HennaArtist(
        name = request.name,
        email = request.email,
        mobileNumber = request.mobileNumber,
        cityName = request.cityName ?: "",
        location = request.location ?: "",
        coverImage = request.coverImage,  // NEW
        passwordHash = passwordEncoder.encode(request.password)
    )

    // Portfolio images
    val portfolioImages = request.portfolioImageUrls.map { url ->
        ArtistPortfolioImage(imageUrl = url).also { it.artist = artist }
    }
    artist.portfolioImages = portfolioImages

    val savedArtist = hennaArtistRepository.save(artist)

    // NEW: Create pricing tiers
    request.pricingTiers?.let { tiers ->
        val pricingEntities = tiers.map { (complexity, price) ->
            ArtistPricing(
                artist = savedArtist,
                complexity = ComplexityTier.valueOf(complexity.uppercase()),
                price = price
            )
        }
        artistPricingRepository.saveAll(pricingEntities)

        // Compute and set startingPrice
        savedArtist.startingPrice = tiers.values.minOrNull() ?: 0
        hennaArtistRepository.save(savedArtist)
    }

    return generateArtistAuthResponse(savedArtist)
}
```

### Frontend Step Validation Algorithm

```kotlin
/**
 * Validates the current booking step and advances if valid.
 *
 * ALGORITHM:
 * 1. Match current step
 * 2. Run step-specific validations
 * 3. If all pass: clear errors, advance to next step
 * 4. If any fail: set error messages, stay on current step
 */
fun validateAndAdvance() {
    val current = _state.value
    when (current.currentStep) {
        BookingStep.DATE_TIME -> {
            val dateError = if (current.selectedDate.isBlank()) "Please select a date" else null
            val timeError = if (current.selectedTime.isBlank()) "Please select a time" else null
            // Additional: check date is not in the past
            val isPastDate = current.selectedDate.isNotBlank() &&
                LocalDate.parse(current.selectedDate) < Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date

            if (dateError == null && timeError == null && !isPastDate) {
                _state.update { it.copy(
                    currentStep = BookingStep.USER_DETAILS,
                    dateError = null, timeError = null
                )}
            } else {
                _state.update { it.copy(
                    dateError = dateError ?: if (isPastDate) "Date cannot be in the past" else null,
                    timeError = timeError
                )}
            }
        }
        BookingStep.USER_DETAILS -> {
            val nameError = if (current.customerName.isBlank()) "Name is required" else null
            val phoneError = if (!current.customerPhone.matches(Regex("^\\d{10}$")))
                "Enter valid 10-digit phone" else null
            val addressError = if (current.serviceAddress.isBlank()) "Address is required" else null

            if (nameError == null && phoneError == null && addressError == null) {
                _state.update { it.copy(
                    currentStep = BookingStep.PAYMENT_SUMMARY,
                    nameError = null, phoneError = null, addressError = null
                )}
            } else {
                _state.update { it.copy(
                    nameError = nameError, phoneError = phoneError, addressError = addressError
                )}
            }
        }
        BookingStep.PAYMENT_SUMMARY -> {
            // Final step — submit booking
            submitBooking()
        }
    }
}
```

## Example Usage

### Backend: Querying Artist Price for a Complexity

```kotlin
// In a controller or service:
val artistId = 1L
val complexity = ComplexityTier.COMPLEX

val pricing = artistPricingRepository.findByArtistIdAndComplexity(artistId, complexity)
val price = pricing?.price ?: throw ArtistPricingNotFoundException(
    "Artist $artistId has no pricing for $complexity"
)
// price = 2500 (₹)
```

### Backend: Getting Artists for a Design's Complexity

```kotlin
// GET /henna-artists?complexity=COMPLEX
val artists = artistPricingRepository.findByComplexity(ComplexityTier.COMPLEX)
val result = artists.map { pricing ->
    ArtistWithPriceDto(
        artistId = pricing.artist.id!!,
        artistName = pricing.artist.name,
        coverImage = pricing.artist.coverImage,
        rating = pricing.artist.rating,
        priceForComplexity = pricing.price
    )
}.sortedBy { it.priceForComplexity }
```

### Frontend: Navigating to Booking from Artist Detail

```kotlin
// In ArtistDetailScreen, after user taps a design:
val design = artistDesigns[selectedIndex]
val priceForDesign = artist.pricingTiers[design.complexity] ?: artist.startingPrice

AppNavigator.navigateTo(
    Screen.BookingCreation(
        designId = design.id,
        artistId = artist.id,
        price = priceForDesign,
        designName = design.name,
        artistName = artist.name,
        complexity = design.complexity.displayName
    )
)
```

### Frontend: Navigating to Booking from Design Detail

```kotlin
// In DesignDetailScreen, after user taps an artist:
val selectedArtist = artistsForDesign[selectedIndex]
val priceForDesign = selectedArtist.pricingTiers[design.complexity] ?: design.price

AppNavigator.navigateTo(
    Screen.BookingCreation(
        designId = design.id,
        artistId = selectedArtist.id,
        price = priceForDesign,
        designName = design.name,
        artistName = selectedArtist.name,
        complexity = design.complexity.displayName
    )
)
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Price Resolution Consistency

*For any* artist and design combination where an ArtistPricing row exists for the artist and the design's complexity tier, the resolved booking price SHALL equal the ArtistPricing price for that (artist, complexity) pair.

**Validates: Requirements 3.1, 3.2, 9.2, 10.4, 15.1, 15.2**

### Property 2: Price Fallback to Design Price

*For any* artist and design combination where no ArtistPricing row exists for the artist and the design's complexity tier, the resolved booking price SHALL equal the design's own price field.

**Validates: Requirements 3.3, 10.5, 15.3, 17.1**

### Property 3: Price Positivity Invariant

*For any* valid ArtistPricing entity, the price value SHALL be greater than zero. Additionally, for any price resolution (whether from ArtistPricing or design fallback), the resolved price SHALL be greater than zero.

**Validates: Requirements 1.4, 3.5**

### Property 4: Starting Price Minimality

*For any* artist with one or more ArtistPricing rows, the artist's startingPrice SHALL equal the minimum of all their pricing tier values, and SHALL be less than or equal to every individual tier price.

**Validates: Requirements 4.1, 4.4, 7.5**

### Property 5: Pricing Tier Uniqueness and Count

*For any* artist registered with N pricing tiers, exactly N ArtistPricing rows SHALL exist for that artist, and at most one ArtistPricing row SHALL exist for each (artist_id, complexity) combination.

**Validates: Requirements 1.2, 7.4**

### Property 6: Complexity Enum Round-Trip

*For any* Complexity enum value, converting it to its displayName string and parsing it back via `Complexity.fromString()` SHALL return the original enum value. For any unrecognized string, `Complexity.fromString()` SHALL return SIMPLE.

**Validates: Requirements 2.3, 2.4**

### Property 7: Date/Time Step Validation

*For any* BookingCreationState on the DATE_TIME step: if the selectedDate is blank, validation SHALL produce a date error and not advance; if the selectedTime is blank, validation SHALL produce a time error and not advance; if the selectedDate is in the past, validation SHALL produce a date error and not advance; if both date and time are valid and the date is not in the past, validation SHALL clear errors and advance to USER_DETAILS.

**Validates: Requirements 12.2, 12.3, 12.4, 12.5**

### Property 8: User Details Step Validation

*For any* BookingCreationState on the USER_DETAILS step: if customerName is blank, validation SHALL produce a name error and not advance; if customerPhone does not match the 10-digit pattern, validation SHALL produce a phone error and not advance; if serviceAddress is blank, validation SHALL produce an address error and not advance; if all fields are valid, validation SHALL clear errors and advance to PAYMENT_SUMMARY.

**Validates: Requirements 13.2, 13.3, 13.4, 13.5**

### Property 9: Back Navigation Data Preservation

*For any* BookingCreationState with data entered on any step, navigating back to the previous step and then forward again SHALL preserve all previously entered data (date, time, customer name, phone, email, address, payment method).

**Validates: Requirements 11.5**

### Property 10: Step Advancement Requires Validation

*For any* BookingCreationState, the step SHALL only advance from the current step to the next step when all validation rules for the current step pass. If any validation rule fails, the step SHALL remain unchanged.

**Validates: Requirements 11.4**

### Property 11: Artists-for-Complexity Filtering

*For any* complexity tier query, all returned artists SHALL have an ArtistPricing row for that complexity tier, and each result SHALL include the artist's rate for that specific complexity. Artists without a pricing row for the queried complexity SHALL be excluded.

**Validates: Requirements 16.1, 16.2, 16.3**

### Property 12: Artists-for-Complexity Sorting

*For any* list of artists returned for a complexity tier query, the results SHALL be sorted by price in ascending order.

**Validates: Requirements 10.3, 16.4**

### Property 13: Registration Data Round-Trip

*For any* artist registration request containing a coverImage and cityName, the persisted HennaArtist record SHALL contain the same coverImage and cityName values that were provided in the request.

**Validates: Requirements 5.4, 6.3**

### Property 14: Registration Validation Rejects Invalid Inputs

*For any* artist registration request: if any pricing tier value is zero or negative, the request SHALL be rejected; if any pricing tier key is not a valid ComplexityTier name, the request SHALL be rejected; if the email format is invalid, the request SHALL be rejected; if the password is shorter than 8 characters, the request SHALL be rejected.

**Validates: Requirements 7.6, 7.7, 8.2, 8.3**

### Property 15: Submission Failure Preserves Form Data

*For any* BookingCreationState where booking submission fails, all form data (date, time, customer details, address, payment method) SHALL be preserved in the state, allowing the user to retry without re-entering data.

**Validates: Requirements 14.5**

## Error Handling

### Error Scenario 1: Artist Has No Pricing for Complexity

**Condition**: User tries to book a design whose complexity has no ArtistPricing row for the selected artist
**Response**: Fall back to `design.price` for backward compatibility. Log a warning for monitoring.
**Recovery**: Artist can add missing pricing tiers from their dashboard. System continues to function with fallback pricing.

### Error Scenario 2: Invalid Pricing Tier During Registration

**Condition**: Artist submits pricing tiers with invalid complexity names or non-positive prices
**Response**: Return 400 Bad Request with descriptive error message listing invalid fields
**Recovery**: Frontend validates pricing inputs before submission (positive integers, all 4 tiers filled)

### Error Scenario 3: Booking Validation Failure

**Condition**: User tries to advance a booking step with invalid/missing data
**Response**: Display inline error messages on the specific fields that failed validation. Do not advance to next step.
**Recovery**: User corrects the fields and taps Next again. Previous valid data is preserved.

### Error Scenario 4: Past Date Selection

**Condition**: User selects a date in the past for booking
**Response**: Show "Date cannot be in the past" error on the date field
**Recovery**: User selects a future date

### Error Scenario 5: Network Failure During Booking Submission

**Condition**: POST /bookings fails due to network error
**Response**: Show error snackbar with "Booking failed. Please try again." message. Keep all form data intact.
**Recovery**: User taps "Confirm" again to retry. No duplicate booking risk because the backend hasn't persisted anything.

## Testing Strategy

### Unit Testing Approach

- **resolveBookingPrice()**: Test with existing ArtistPricing, missing ArtistPricing (fallback), invalid complexity
- **computeStartingPrice()**: Test with multiple tiers, single tier, no tiers
- **registerArtist()**: Test with pricingTiers, without pricingTiers, with coverImage, duplicate email
- **validateAndAdvance()**: Test each step's validation rules — valid input, missing fields, invalid formats
- **Complexity.fromString()**: Test all 4 tiers + unknown input fallback

### Property-Based Testing Approach

**Property Test Library**: Kotlin `kotlin-faker` + custom generators for property-based tests (or `kotest` property testing)

- **Price positivity**: For any valid ArtistPricing, the resolved price is always > 0
- **Starting price minimality**: For any set of pricing tiers, startingPrice ≤ every individual tier price
- **Step validation idempotency**: Validating the same step twice with the same state produces the same errors
- **Complexity round-trip**: For any Complexity enum value, `Complexity.fromString(c.displayName) == c`
- **Pricing tier uniqueness**: After registration with N tiers, exactly N ArtistPricing rows exist for that artist

### Integration Testing Approach

- **End-to-end booking flow**: Register artist with pricing → create design → create booking → verify price matches artist's tier
- **Backward compatibility**: Create booking for artist without pricing tiers → verify fallback to design.price
- **Onboarding flow**: Submit registration with all new fields → verify artist entity has coverImage, cityName, and pricing rows

## Performance Considerations

- **ArtistPricing queries**: Add database index on `(artist_id, complexity)` for fast lookups during booking creation
- **Artist list with pricing**: When listing artists for a complexity, use a single JOIN query rather than N+1 queries
- **Cover image storage**: Base64 images stored in DB (consistent with existing portfolio image approach). Consider size limits (~500KB max for profile photos)
- **Pricing tier caching**: Artist pricing tiers are relatively static — consider caching on the frontend after first fetch

## Security Considerations

- **Price tampering prevention**: The frontend sends `artistId` and `designId` to the booking endpoint. The backend independently resolves the price from ArtistPricing. The frontend-computed price is for display only — the backend is the source of truth.
- **Artist-only pricing modification**: Only authenticated artists can set/update their own pricing tiers (enforced via JWT artist token)
- **Input sanitization**: All pricing values validated as positive integers on both frontend and backend
- **Cover image validation**: Validate base64 string format and enforce maximum size limit before storage

## Dependencies

- **Existing**: Spring Boot, JPA/Hibernate, H2 Database, Ktor HttpClient, Koin DI, Compose Multiplatform, Coil (image loading)
- **New entity**: `ArtistPricing` JPA entity with `ArtistPricingRepository`
- **New backend enum**: `ComplexityTier` enum (SIMPLE, MID, COMPLEX, BRIDAL)
- **Updated frontend enum**: `Complexity` enum gains BRIDAL variant
- **DataSeeder update**: Seed ArtistPricing rows for existing seeded artists
