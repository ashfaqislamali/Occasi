# Design Document: Booking UI Improvements

## Overview

This feature decouples henna designs from artists, correcting the incorrect `artist_id` FK on `HennaDesign` that implies artist ownership. Designs are platform-owned catalog content — any artist can perform any design. The price is determined by the artist's `ArtistPricing` row for the design's complexity tier, not by a design-artist ownership link.

The two booking entry flows are redesigned:
1. **Artist → Design → Book**: Customer picks an artist, browses the global design catalog filtered by the artist's offered complexity tiers (derived from `ArtistPricing` keys), picks a design, and proceeds to the 3-step booking flow.
2. **Design → Artist → Book**: Customer picks a design, sees artists who have `ArtistPricing` for that design's complexity tier (via `GET /henna-artists?complexity={complexity}`), picks an artist, and proceeds to book.

The existing 3-step `BookingCreationScreen` is enhanced with: a `designImageUrl` parameter for design preview, proper date/time pickers replacing text inputs, improved validation UX with inline errors, and a design image in the payment summary. The "Book Appointment" button on `ArtistDetailScreen` stops sending `designId=0` and instead requires design selection. The "Book This Design" button on `DesignDetailScreen` requires artist selection.

Backend changes are minimal: make `artist_id` nullable on `HennaDesign`, exclude it from API responses, and update the `DataSeeder` to create designs without artist assignment. The existing `GET /henna-artists?complexity={complexity}` endpoint, `ArtistPricing` entity, and `resolveBookingPrice()` already work correctly.

## Architecture

```mermaid
graph TD
    subgraph Frontend ["KMP Compose Frontend"]
        ADS[ArtistDetailScreen] -->|"artist selected, browse catalog"| GC[Global Design Catalog]
        GC -->|"design tapped"| BCS[BookingCreationScreen]
        DDS[DesignDetailScreen] -->|"design loaded"| AFC[Artists-for-Complexity Query]
        AFC -->|"artist tapped"| BCS
        BCS --> S1[Step 1: Date/Time Picker]
        BCS --> S2[Step 2: User Details]
        BCS --> S3[Step 3: Payment Summary + Design Preview]
    end

    subgraph Backend ["Spring Boot Backend"]
        HDC[HennaDesignController] --> HDS[HennaDesignService]
        HAC[HennaArtistController] --> HAS[HennaArtistService]
        HAS --> APR[ArtistPricingRepository]
        BC[BookingController] --> BS[BookingService]
        BS --> APR
    end

    subgraph Database ["H2 Database"]
        HD_T["henna_design (artist_id nullable, unused)"]
        AP_T[artist_pricing]
        HA_T[henna_artist]
        HA_T --- AP_T
    end

    Frontend --> Backend
    Backend --> Database
```

### Key Architectural Decisions

1. **artist_id fully removed from HennaDesign**: The `artist` field, `@ManyToOne` relationship, `@JoinColumn`, and `@JsonBackReference` are completely removed from the `HennaDesign` entity. The corresponding `designs` `@OneToMany` back-reference is removed from `HennaArtist`. The H2 database file is deleted so Hibernate recreates the schema without the `artist_id` column. This is a clean break — no nullable columns left behind.

2. **Frontend drives catalog filtering**: The `ArtistDetailViewModel` fetches the full global design catalog and filters client-side by the artist's offered complexity tiers (keys of `pricingTiers`). This avoids a new backend endpoint and reuses the existing `GET /designs` endpoint.

3. **Existing complexity endpoint reused**: The `GET /henna-artists?complexity={complexity}` endpoint already returns `ArtistWithPriceDto` sorted by price. The `DesignDetailViewModel` switches from filtering by `designIds` to calling this endpoint.

4. **designImageUrl added to navigation params**: The `Screen.BookingCreation` data class gains a `designImageUrl: String` parameter. This flows through to `BookingCreationState` and is displayed in the context header and payment summary.

## Sequence Diagrams

### Flow 1: Artist → Design → Book (Updated)

```mermaid
sequenceDiagram
    participant U as User
    participant ADS as ArtistDetailScreen
    participant API as Backend API
    participant BCS as BookingCreationScreen

    U->>ADS: Tap artist card
    ADS->>API: GET /henna-artists/{id}
    API-->>ADS: Artist (with pricingTiers)
    ADS->>API: GET /designs
    API-->>ADS: All designs (global catalog)
    ADS->>ADS: Filter designs by artist's pricingTiers keys
    Note over ADS: Show designs matching artist's complexity tiers
    U->>ADS: Tap design from filtered catalog
    ADS->>ADS: price = artist.pricingTiers[design.complexity] ?? artist.startingPrice
    ADS->>BCS: Navigate(designId, artistId, price, designName, artistName, complexity, designImageUrl)
    BCS->>BCS: 3-step booking flow with design preview
    U->>BCS: Confirm booking
    BCS->>API: POST /bookings
    API-->>BCS: BookingResponse
```

### Flow 2: Design → Artist → Book (Updated)

```mermaid
sequenceDiagram
    participant U as User
    participant DDS as DesignDetailScreen
    participant API as Backend API
    participant BCS as BookingCreationScreen

    U->>DDS: Tap design card
    DDS->>API: GET /designs/{id}
    API-->>DDS: Design (with complexity, imageUrl)
    DDS->>API: GET /henna-artists?complexity={design.complexity}
    API-->>DDS: Artists with priceForComplexity (sorted by price asc)
    Note over DDS: Show artists who offer this complexity tier
    U->>DDS: Tap artist from list
    DDS->>DDS: price = selectedArtist.priceForComplexity
    DDS->>BCS: Navigate(designId, artistId, price, designName, artistName, complexity, designImageUrl)
    BCS->>BCS: 3-step booking flow with design preview
    U->>BCS: Confirm booking
    BCS->>API: POST /bookings
    API-->>BCS: BookingResponse
```

### "Book Appointment" Button Flow (Artist Detail)

```mermaid
sequenceDiagram
    participant U as User
    participant ADS as ArtistDetailScreen

    U->>ADS: Tap "Book Appointment"
    ADS->>ADS: Scroll to Artist_Gallery_Section
    Note over ADS: Prompt user to select a design first
    U->>ADS: Tap a design from filtered catalog
    ADS->>ADS: Resolve price, navigate to BookingCreationScreen
```

### "Book This Design" Button Flow (Design Detail)

```mermaid
sequenceDiagram
    participant U as User
    participant DDS as DesignDetailScreen

    U->>DDS: Tap "Book This Design"
    DDS->>DDS: Scroll to Artists_For_Design_Section
    Note over DDS: Prompt user to select an artist first
    U->>DDS: Tap an artist from the list
    DDS->>DDS: Resolve price, navigate to BookingCreationScreen
```

## Components and Interfaces

### Component 1: Remove artist field from HennaDesign (Backend)

**Purpose**: Fully remove `artist` field — designs are platform-owned, not artist-owned.

**Changes**: Remove the `artist` field, `@ManyToOne`, `@JoinColumn`, and `@JsonBackReference` from `HennaDesign`. Remove the `designs` `@OneToMany` back-reference from `HennaArtist`. Delete the H2 database file so Hibernate recreates the schema without the `artist_id` column.

```kotlin
// HennaDesign.kt — artist field REMOVED entirely
@Entity
data class HennaDesign(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var imageUrl: String,
    var name: String = "",
    var price: Int,
    var complexity: String,
    var tags: String = "",
    var likes: Int = 0,
    var numberOfPeopleBooked: Int = 0
)
// No artist field. No @ManyToOne. No @JoinColumn. No @JsonBackReference.
```

### Component 2: Updated ArtistDetailViewModel (Frontend)

**Purpose**: Fetch global design catalog and filter by artist's offered complexity tiers instead of `designIds`.

**Current logic** (to be replaced):
```kotlin
val artistDesigns = allDesigns.filter { it.id in artist.designIds }
```

**New logic**:
```kotlin
fun loadArtistDetail() {
    // ... fetch artist ...
    val offeredComplexities: Set<Complexity> = artist.pricingTiers.keys
    val allDesigns = hennaDesignRepository.getHennaDesigns().getOrDefault(emptyList())
    val catalogDesigns = if (offeredComplexities.isEmpty()) {
        emptyList()
    } else {
        allDesigns.filter { it.complexity in offeredComplexities }
    }
    // ... rest unchanged, use catalogDesigns instead of artistDesigns ...
}
```

### Component 3: Updated DesignDetailViewModel (Frontend)

**Purpose**: Fetch artists by complexity instead of filtering by `designIds`.

**Current logic** (to be replaced):
```kotlin
val artistsForDesign = allArtists.filter { artist ->
    artist.designIds.contains(designId)
}
```

**New logic**: Already partially implemented — the VM fetches `artistsForComplexity` via `hennaArtistRepository.getArtistsByComplexity()`. The change is to use `artistsForComplexity` as the primary artist list and remove the `artistsForDesign` filtering by `designIds`.

```kotlin
fun loadDesignDetail() {
    // ... fetch design ...
    val artistsForComplexity = hennaArtistRepository
        .getArtistsByComplexity(design.complexity.name)
        .getOrDefault(emptyList())
        .sortedBy { it.priceForComplexity }
    // Remove: val artistsForDesign = allArtists.filter { it.designIds.contains(designId) }
    // Use artistsForComplexity as the artist list
}
```

### Component 4: Updated Screen.BookingCreation (Navigation)

**Purpose**: Add `designImageUrl` parameter.

```kotlin
data class BookingCreation(
    val designId: Long,
    val artistId: Long,
    val price: Int,
    val designName: String,
    val artistName: String,
    val complexity: String,
    val designImageUrl: String = ""  // NEW
) : Screen()
```

### Component 5: Updated BookingCreationState

**Purpose**: Add `designImageUrl` to state for display in context header and payment summary.

```kotlin
data class BookingCreationState(
    // ... existing fields ...
    val designImageUrl: String = "",  // NEW — design preview image
    // ... rest unchanged ...
)
```

### Component 6: Updated BookingCreationScreen — Date/Time Pickers

**Purpose**: Replace `OutlinedTextField` for date and time with proper Material3 pickers.

**Date picker**: Use `DatePickerDialog` with `rememberDatePickerState()`. Disable past dates via `SelectableDates` that rejects dates before today.

**Time picker**: Use `TimePickerDialog` with `rememberTimePickerState()`. Display selected time in HH:mm format.

**Interaction**: Tapping the date/time field opens the respective picker dialog. Selected values are stored in `BookingCreationState.selectedDate` (yyyy-MM-dd) and `selectedTime` (HH:mm).

### Component 7: Updated BookingCreationScreen — Design Preview

**Purpose**: Show design thumbnail in context header and payment summary.

**Context header change**: Add an `AsyncImage` (or placeholder) to the left of the design name/artist/price card. Size: 64×64dp, rounded corners.

**Payment summary change**: Add the design image alongside the booking summary card, larger (80×80dp).

### Component 8: Updated DesignDetailScreen — Artists Section

**Purpose**: Replace `ArtistsForDesignSection` to use `artistsForComplexity` (from `ArtistWithPriceDto`) instead of `artistsForDesign` (from `HennaArtist` filtered by `designIds`).

**Changes**:
- Accept `List<ArtistWithPriceDto>` instead of `List<HennaArtist>`
- Display `priceForComplexity` instead of `startingPrice`
- On tap, navigate to `BookingCreation` with `priceForComplexity` as the price and include `designImageUrl`

### Component 9: Updated "Book This Design" Button

**Purpose**: Instead of navigating directly to `BookingCreation` with the first artist, scroll to the artists section.

**Current behavior**: `DesignBookButton` navigates to `BookingCreation` with `artistsForDesign.firstOrNull()`.

**New behavior**: `DesignBookButton` triggers a scroll to the `ArtistsForDesignSection`. If no artists are available, the button is disabled with a tooltip "No artists available for this complexity".

### Component 10: Updated "Book Appointment" Button (Artist Detail)

**Purpose**: Instead of navigating to `BookingCreation` with `designId=0`, scroll to the gallery section.

**Current behavior**: `BookButton` navigates to `Screen.BookingCreation(designId = 0L, ...)`.

**New behavior**: `BookButton` triggers a scroll to the `GallerySection`. If no designs match the artist's complexity tiers, show a message.

### Component 11: Updated Step Indicator

**Purpose**: Show checkmarks for completed steps instead of just filled circles.

**Changes**: When `index < currentIndex`, display a checkmark icon inside the step circle instead of the step number.

### Component 12: Updated DataSeeder (Backend)

**Purpose**: Create designs without assigning them to artists.

**Current state**: `generateDesign()` already creates designs without setting `artist`. The `HennaDesign` entity's `artist` field defaults to `null`. No change needed in the seeder — designs are already created independently.

## Data Models

### Updated Screen.BookingCreation

```kotlin
data class BookingCreation(
    val designId: Long,
    val artistId: Long,
    val price: Int,
    val designName: String,
    val artistName: String,
    val complexity: String,
    val designImageUrl: String = ""  // NEW
) : Screen()
```

### Updated BookingCreationState

```kotlin
data class BookingCreationState(
    val currentStep: BookingStep = BookingStep.DATE_TIME,
    val designId: Long = 0,
    val artistId: Long = 0,
    val designName: String = "",
    val artistName: String = "",
    val complexity: String = "",
    val price: Int = 0,
    val designImageUrl: String = "",  // NEW
    val selectedDate: String = "",
    val selectedTime: String = "",
    val dateError: String? = null,
    val timeError: String? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val serviceAddress: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val addressError: String? = null,
    val paymentMethod: String = "ONLINE",
    val isLoading: Boolean = false,
    val error: String? = null,
    val bookingSuccess: Boolean = false,
    val bookingId: Long? = null
)
```

### Updated DesignDetailUiState

```kotlin
sealed interface DesignDetailUiState {
    data object Loading : DesignDetailUiState
    data class Success(
        val design: HennaDesign,
        val artistsForComplexity: List<ArtistWithPriceDto> = emptyList(),  // PRIMARY artist list
        val similarDesigns: List<HennaDesign> = emptyList()
        // REMOVED: artistsForDesign: List<HennaArtist> — no longer needed
    ) : DesignDetailUiState
    data class Error(val message: String) : DesignDetailUiState
}
```

### Updated ArtistDetailUiState

```kotlin
sealed interface ArtistDetailUiState {
    data object Loading : ArtistDetailUiState
    data class Success(
        val artist: HennaArtist,
        val catalogDesigns: List<HennaDesign> = emptyList(),  // RENAMED from artistDesigns
        val similarArtists: List<HennaArtist> = emptyList(),
        val portfolioImages: List<String> = emptyList()
    ) : ArtistDetailUiState
    data class Error(val message: String) : ArtistDetailUiState
}
```

### Backend HennaDesign Entity (Updated)

```kotlin
@Entity
data class HennaDesign(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var imageUrl: String,
    var name: String = "",
    var price: Int,
    var complexity: String,
    var tags: String = "",
    var likes: Int = 0,
    var numberOfPeopleBooked: Int = 0
)
// artist field fully removed — no @ManyToOne, no artist_id column
```

No new backend DTOs or entities are needed. The existing `ArtistWithPriceDto`, `ArtistPricing`, `ComplexityTier`, and `resolveBookingPrice()` all work as-is.


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Catalog Filtering by Artist's Offered Complexities

*For any* artist with a set of offered complexity tiers (derived from `pricingTiers` keys) and *for any* global design catalog, the filtered designs shown on the artist detail screen SHALL all have a complexity that is a member of the artist's offered complexity set, and every design in the catalog whose complexity matches an offered tier SHALL be included in the result. When the artist has no pricing tiers, the result SHALL be empty.

**Validates: Requirements 1.2, 2.1, 2.2, 2.3, 12.1, 12.3**

### Property 2: Artists-for-Complexity Filtering

*For any* complexity tier query, all returned artists SHALL have an `ArtistPricing` row for that complexity tier, and no artist without pricing for that complexity SHALL appear in the results. When no artists have pricing for the queried complexity, the result SHALL be empty.

**Validates: Requirements 1.3, 3.1, 3.5, 12.2**

### Property 3: Artists-for-Complexity Sorting

*For any* list of artists returned for a complexity tier query, the list SHALL be sorted by `priceForComplexity` in ascending order — that is, for every consecutive pair of elements, the first element's price SHALL be less than or equal to the second element's price.

**Validates: Requirements 3.3**

### Property 4: Price Resolution from Artist Pricing

*For any* artist and *for any* design, the resolved price SHALL equal the artist's `ArtistPricing` rate for the design's complexity tier when such a pricing row exists. When the artist has no pricing for the design's complexity, the resolved price SHALL fall back to the artist's `startingPrice` (on the artist detail screen) or the design's own `price` field (on the design detail screen).

**Validates: Requirements 2.4, 2.5, 3.4**

### Property 5: Booking Context Assembly Completeness

*For any* resolved booking context (design + artist + price), the navigation parameters passed to `BookingCreationScreen` SHALL include: a non-zero `designId`, a non-zero `artistId`, a positive `price`, a non-blank `designName`, a non-blank `artistName`, a non-blank `complexity`, and the design's `imageUrl` as `designImageUrl`.

**Validates: Requirements 2.6, 3.4, 9.3**

### Property 6: Date/Time Format Storage

*For any* valid date selected via the date picker, the stored `selectedDate` value SHALL match the ISO date format `yyyy-MM-dd`. *For any* valid time selected via the time picker, the stored `selectedTime` value SHALL match the format `HH:mm`.

**Validates: Requirements 5.4**

### Property 7: Error Clearing on Input Change

*For any* `BookingCreationState` that has a non-null error on a field (dateError, timeError, nameError, phoneError, addressError), updating that field's value SHALL result in the corresponding error being cleared to null, while all other state fields remain unchanged.

**Validates: Requirements 6.2**

### Property 8: Simultaneous Validation Errors

*For any* `BookingCreationState` on the DATE_TIME or USER_DETAILS step with multiple invalid fields, calling `validateAndAdvance()` SHALL set error messages on ALL invalid fields simultaneously, not just the first one encountered. The step SHALL not advance.

**Validates: Requirements 5.5, 6.4**

### Property 9: Back Navigation Data Preservation

*For any* `BookingCreationState` with data entered across steps (date, time, customer name, phone, email, address, payment method), navigating back via `goBack()` and then forward via `validateAndAdvance()` SHALL preserve all previously entered data — every field value after the round-trip SHALL equal the field value before.

**Validates: Requirements 10.3, 10.4**

## Error Handling

### Error Scenario 1: No Artists for Design's Complexity

**Condition**: A design's complexity tier has no artists with `ArtistPricing` for that tier.
**Response**: The `Artists_For_Design_Section` displays "No artists are available for this design's complexity." The "Book This Design" button is disabled.
**Recovery**: Artists can add pricing tiers from their dashboard. The design remains browsable.

### Error Scenario 2: No Designs for Artist's Complexity Tiers

**Condition**: An artist has `ArtistPricing` rows, but no designs in the catalog match any of their offered complexity tiers.
**Response**: The `Artist_Gallery_Section` displays "No designs available for this artist's offered complexities." The "Book Appointment" button scrolls to the empty gallery section with the message.
**Recovery**: Platform operators can add designs to the catalog. The artist profile remains viewable.

### Error Scenario 3: Design Image URL Empty or Failed

**Condition**: The `designImageUrl` passed to `BookingCreationScreen` is empty, or the image fails to load.
**Response**: A placeholder image (the existing `mehndi_designer_banner` resource) is displayed in both the context header and payment summary.
**Recovery**: No user action needed. The booking flow continues normally.

### Error Scenario 4: Price Resolution Fallback

**Condition**: An artist has no `ArtistPricing` row for the selected design's complexity tier.
**Response**: On the artist detail screen, the price falls back to `artist.startingPrice`. On the design detail screen, the price falls back to `design.price`. The backend `resolveBookingPrice()` logs a warning and falls back to `design.price`.
**Recovery**: The artist can add the missing pricing tier. The booking proceeds with the fallback price.

### Error Scenario 5: Booking Submission Failure

**Condition**: Network error or backend error during booking submission.
**Response**: The `BookingCreationViewModel` sets `error` with the failure message and preserves all form data. The user remains on the Payment Summary step and can retry.
**Recovery**: User taps "Confirm Booking" again to retry.

## Testing Strategy

### Property-Based Tests (Kotlin, using Kotest property testing)

Property-based tests validate universal properties across many generated inputs. Each test runs a minimum of 100 iterations.

**Library**: Kotest property testing (`io.kotest.property`)

**Tests to implement**:

1. **Catalog filtering test** — Generate random `HennaArtist` (with random `pricingTiers` keys) and random lists of `HennaDesign` (with random complexities). Apply the filtering logic. Assert all results have complexity in the artist's offered set, and all matching designs are included.
   - Tag: `Feature: booking-ui-improvements, Property 1: Catalog filtering by artist's offered complexities`

2. **Artists-for-complexity filtering test** — Generate random `ArtistPricing` data and a random complexity tier. Apply the filtering logic. Assert all results have pricing for the queried complexity and no non-matching artists are included.
   - Tag: `Feature: booking-ui-improvements, Property 2: Artists-for-complexity filtering`

3. **Artists-for-complexity sorting test** — Generate random lists of `ArtistWithPriceDto`. Sort by `priceForComplexity`. Assert ascending order.
   - Tag: `Feature: booking-ui-improvements, Property 3: Artists-for-complexity sorting`

4. **Price resolution test** — Generate random artists with pricing tiers and random designs. Apply price resolution. Assert correct price or fallback.
   - Tag: `Feature: booking-ui-improvements, Property 4: Price resolution from artist pricing`

5. **Booking context assembly test** — Generate random designs and artists with resolved prices. Assemble booking context. Assert all fields are correctly populated.
   - Tag: `Feature: booking-ui-improvements, Property 5: Booking context assembly completeness`

6. **Error clearing test** — Generate random `BookingCreationState` with errors. Call update functions. Assert corresponding error is cleared.
   - Tag: `Feature: booking-ui-improvements, Property 7: Error clearing on input change`

7. **Simultaneous validation errors test** — Generate random states with multiple invalid fields. Call `validateAndAdvance()`. Assert all error fields are set.
   - Tag: `Feature: booking-ui-improvements, Property 8: Simultaneous validation errors`

8. **Back navigation preservation test** — Generate random states with data. Call `goBack()` then `validateAndAdvance()`. Assert all data preserved.
   - Tag: `Feature: booking-ui-improvements, Property 9: Back navigation data preservation`

### Unit Tests (Example-Based)

- Verify `Screen.BookingCreation` accepts `designImageUrl` parameter
- Verify the "Book Appointment" button no longer passes `designId=0`
- Verify the "Book This Design" button triggers scroll behavior
- Verify backend design API omits `artist_id` from response
- Verify date picker disables past dates
- Verify placeholder image is shown when `designImageUrl` is empty

### Integration Tests

- End-to-end: Artist → Design → Book flow with real API calls
- End-to-end: Design → Artist → Book flow with real API calls
- Verify `GET /designs` returns all designs without artist filtering
- Verify `GET /henna-artists?complexity=COMPLEX` returns correct artists
