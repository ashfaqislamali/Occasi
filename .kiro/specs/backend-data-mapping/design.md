# Design Document: Backend Data Mapping for Detail Screens

## Overview

The Occasi app currently has three detail screens — `DesignDetailScreen` (henna design details), `ArtistDetailScreen` (henna artist details), and `InvitationCardDetailScreen` — that display entirely hardcoded data. The backend already serves all the necessary data through REST endpoints (`/designs`, `/henna-artists`, `/invitation-cards/{id}`), and the frontend already has DTOs, mappers, domain models, repositories, and ViewModels for list screens. However, the detail screens are not wired to any of this infrastructure.

This feature bridges that gap by: (1) adding ID-based navigation so detail screens know *which* item to display, (2) creating detail-specific UI state and ViewModel logic to fetch/resolve individual items, and (3) replacing every hardcoded string, image, and value in the three screens with data bound from the backend response. The existing clean architecture (DTO → Mapper → Domain Model → Repository → UseCase → ViewModel → Screen) will be extended, not replaced.

The backend already exposes `GET /invitation-cards/{id}` for single-item fetch. For henna designs and henna artists, the detail data will be resolved from the already-fetched list (cached in repositories/ViewModels), with a fallback to a dedicated API call if needed. New backend endpoints `GET /designs/{id}` and `GET /henna-artists/{id}` will be added to support direct detail fetches.

## Architecture

```mermaid
graph TD
    subgraph "Navigation Layer"
        NAV[AppNavigator] --> |"Screen.DesignDetail(id)"| DDS[DesignDetailScreen]
        NAV --> |"Screen.ArtistDetail(id)"| ADS[ArtistDetailScreen]
        NAV --> |"Screen.InvitationCardDetail(id)"| ICDS[InvitationCardDetailScreen]
    end

    subgraph "Presentation Layer"
        DDS --> DDVM[DesignDetailViewModel]
        ADS --> ADVM[ArtistDetailViewModel]
        ICDS --> ICDVM[InvitationCardDetailViewModel]
    end

    subgraph "Domain Layer"
        DDVM --> GDDUC[GetHennaDesignByIdUseCase]
        ADVM --> GAAUC[GetHennaArtistByIdUseCase]
        ICDVM --> GICUC[GetInvitationCardByIdUseCase]

        GDDUC --> HDR[HennaDesignRepository]
        GAAUC --> HAR[HennaArtistRepository]
        GICUC --> ICR[InvitationCardsRepository]
    end

    subgraph "Data Layer"
        HDR --> HDRI[HennaDesignRepositoryImpl]
        HAR --> HARI[HennaArtistRepositoryImpl]
        ICR --> ICRI[InvitationCardsRepositoryImpl]

        HDRI --> API[ApiClient]
        HARI --> API
        ICRI --> ICAS[InvitationCardsApiService]
        ICAS --> API
    end

    subgraph "Backend"
        API --> |"GET /designs/{id}"| DC[HennaDesignController]
        API --> |"GET /henna-artists/{id}"| HAC[HennaArtistController]
        API --> |"GET /invitation-cards/{id}"| ICC[InvitationCardController]
    end
```

## Sequence Diagrams

### Detail Screen Data Flow (Generic)

```mermaid
sequenceDiagram
    participant ListScreen
    participant Navigator as AppNavigator
    participant DetailScreen
    participant ViewModel as DetailViewModel
    participant UseCase
    participant Repository
    participant API as ApiClient/Backend

    ListScreen->>Navigator: navigateTo(Screen.XxxDetail(id))
    Navigator->>DetailScreen: render with id
    DetailScreen->>ViewModel: init(id) / loadDetail(id)
    ViewModel->>UseCase: invoke(id)
    UseCase->>Repository: getById(id)

    alt Item in cache
        Repository-->>UseCase: Result.success(item)
    else Cache miss
        Repository->>API: GET /endpoint/{id}
        API-->>Repository: DTO response
        Repository->>Repository: dto.toDomain()
        Repository-->>UseCase: Result.success(item)
    end

    UseCase-->>ViewModel: Result<DomainModel>

    alt Success
        ViewModel->>ViewModel: _uiState = Success(item)
        ViewModel-->>DetailScreen: UiState.Success
        DetailScreen->>DetailScreen: Render with real data
    else Failure
        ViewModel->>ViewModel: _uiState = Error(message)
        ViewModel-->>DetailScreen: UiState.Error
        DetailScreen->>DetailScreen: Show error + retry
    end
```

### Henna Design Detail — Artists & Similar Designs

```mermaid
sequenceDiagram
    participant Screen as DesignDetailScreen
    participant VM as DesignDetailViewModel
    participant DesignUC as GetHennaDesignByIdUseCase
    participant ArtistRepo as HennaArtistRepository
    participant DesignRepo as HennaDesignRepository

    Screen->>VM: init(designId)
    VM->>DesignUC: invoke(designId)
    DesignUC-->>VM: Result<HennaDesign>

    par Fetch artists for this design
        VM->>ArtistRepo: getArtistsForDesign(designId)
        ArtistRepo-->>VM: Result<List<HennaArtist>>
    and Fetch similar designs
        VM->>DesignRepo: getSimilarDesigns(designId, tags, complexity)
        DesignRepo-->>VM: Result<List<HennaDesign>>
    end

    VM->>VM: Combine into DetailUiState.Success
    VM-->>Screen: Render design + artists + similar
```

## Components and Interfaces

### 1. Navigation — Parameterized Screens

**Purpose**: Enable detail screens to receive the ID of the item to display.

```kotlin
sealed class Screen {
    // ... existing screens unchanged ...

    // CHANGED: from data object to data class with id parameter
    data class DesignDetailScreen(val designId: Long) : Screen()
    data class HennaArtistDetailScreen(val artistId: Long) : Screen()
    data class InvitationCardDetailScreen(val cardId: Long) : Screen()
}
```

**Responsibilities**:
- Carry the item ID from list screen to detail screen
- Enable NavHost to pass the ID to the correct composable

### 2. Detail ViewModels

**Purpose**: Fetch and expose a single item's data for the detail screen.

```kotlin
// DesignDetailViewModel
class DesignDetailViewModel(
    private val designId: Long,
    private val getDesignByIdUseCase: GetHennaDesignByIdUseCase,
    private val hennaArtistRepository: HennaArtistRepository,
    private val hennaDesignRepository: HennaDesignRepository
) : ViewModel()

// ArtistDetailViewModel
class ArtistDetailViewModel(
    private val artistId: Long,
    private val getArtistByIdUseCase: GetHennaArtistByIdUseCase
) : ViewModel()

// InvitationCardDetailViewModel
class InvitationCardDetailViewModel(
    private val cardId: Long,
    private val getCardByIdUseCase: GetInvitationCardByIdUseCase,
    private val invitationCardsRepository: InvitationCardsRepository
) : ViewModel()
```

**Responsibilities**:
- Load item by ID on init
- Expose `StateFlow<DetailUiState>` for the screen to collect
- Handle loading, success, and error states
- Provide retry capability

### 3. Use Cases (By-ID)

**Purpose**: Single-responsibility fetch of one item by ID.

```kotlin
class GetHennaDesignByIdUseCase(
    private val repository: HennaDesignRepository
) {
    suspend operator fun invoke(id: Long): Result<HennaDesign> =
        repository.getHennaDesignById(id)
}

class GetHennaArtistByIdUseCase(
    private val repository: HennaArtistRepository
) {
    suspend operator fun invoke(id: Long): Result<HennaArtist> =
        repository.getHennaArtistById(id)
}

class GetInvitationCardByIdUseCase(
    private val repository: InvitationCardsRepository
) {
    suspend operator fun invoke(id: Long): Result<InvitationCard> =
        repository.getInvitationCardById(id)
}
```

### 4. Repository Extensions (By-ID methods)

**Purpose**: Add `getById` methods to existing repositories with cache-first strategy.

```kotlin
// HennaDesignRepository interface addition
interface HennaDesignRepository {
    suspend fun getHennaDesigns(): Result<List<HennaDesign>>
    suspend fun getHennaDesignById(id: Long): Result<HennaDesign>  // NEW
}

// HennaArtistRepository interface addition
interface HennaArtistRepository {
    suspend fun getHennaArtists(): Result<List<HennaArtist>>
    suspend fun getHennaArtistById(id: Long): Result<HennaArtist>  // NEW
}
```

**Responsibilities**:
- Check in-memory cache first (from list fetch)
- Fall back to API call `GET /endpoint/{id}` on cache miss
- Map DTO to domain model

### 5. Backend Endpoints (New)

**Purpose**: Support single-item fetch for henna designs and henna artists.

```kotlin
// HennaDesignController — NEW endpoint
@GetMapping("/{id}")
fun getDesignById(@PathVariable id: Long): ResponseEntity<HennaDesign>

// HennaArtistController — NEW endpoint
@GetMapping("/{id}")
fun getArtistById(@PathVariable id: Long): ResponseEntity<HennaArtist>
```

## Data Models

### Detail UI State (per screen)

```kotlin
sealed interface DesignDetailUiState {
    data object Loading : DesignDetailUiState
    data class Success(
        val design: HennaDesign,
        val artistsForDesign: List<HennaArtist> = emptyList(),
        val similarDesigns: List<HennaDesign> = emptyList()
    ) : DesignDetailUiState
    data class Error(val message: String) : DesignDetailUiState
}

sealed interface ArtistDetailUiState {
    data object Loading : ArtistDetailUiState
    data class Success(
        val artist: HennaArtist,
        val artistDesigns: List<HennaDesign> = emptyList(),
        val reviews: List<Review> = emptyList()
    ) : ArtistDetailUiState
    data class Error(val message: String) : ArtistDetailUiState
}

sealed interface InvitationCardDetailUiState {
    data object Loading : InvitationCardDetailUiState
    data class Success(
        val card: InvitationCard,
        val similarCards: List<InvitationCard> = emptyList()
    ) : InvitationCardDetailUiState
    data class Error(val message: String) : InvitationCardDetailUiState
}
```

**Validation Rules**:
- `design.id`, `artist.id`, `card.id` must be > 0
- `design.imageUrl`, `artist.coverImage`, `card.imageUrl` must be non-blank for image rendering (fallback placeholder if blank)
- `design.price`, `card.price` must be > 0
- `artist.rating` must be in range 0.0..5.0

### Hardcoded-to-Backend Field Mapping

#### DesignDetailScreen

| Hardcoded Value | Backend Field | Domain Model Field |
|---|---|---|
| `"Bridal Henna Design"` | `HennaDesign.name` | `design.name` |
| `"₹ 2,500"` | `HennaDesign.price` | `design.price` (formatted) |
| `"Bridal"` category badge | `HennaDesign.tags` | `design.tags.first()` or primary tag |
| `"Complex"` complexity badge | `HennaDesign.complexity` | `design.complexity.displayName` |
| `"1.2k likes"` | `HennaDesign.likes` | `design.likes` (formatted) |
| `"320 bookings"` | `HennaDesign.numberOfPeopleBooked` | `design.bookingCount` (formatted) |
| `"Bridal"` in specs | `HennaDesign.tags` | `design.tags` (primary tag) |
| `"Complex"` in specs | `HennaDesign.complexity` | `design.complexity.displayName` |
| `"2-3 hours"` estimated time | Not in backend | Derive from complexity or add field |
| `"Full hand (front & back)"` coverage | Not in backend | Derive from tags or add field |
| `"Traditional with modern elements"` style | Not in backend | Derive from tags |
| `Res.drawable.mehndi_designer_banner` | `HennaDesign.imageUrl` | `design.imageUrl` (AsyncImage) |
| Hardcoded artist list | `HennaArtist` entities | Fetched from artist repository |
| Hardcoded similar designs (5 items) | `HennaDesign` entities | Filtered by matching tags/complexity |

#### ArtistDetailScreen (HennaArtistDesignDetailScreen)

| Hardcoded Value | Backend Field | Domain Model Field |
|---|---|---|
| `"Sanyukta Bridal Henna"` | `HennaArtist.name` | `artist.name` |
| `"₹ 5,000"` | `HennaArtist.startingPrice` | `artist.startingPrice` (formatted) |
| `"(5.0) 230 Reviews"` | `HennaArtist.rating`, `HennaArtist.reviews` | `artist.rating`, `artist.reviewCount` |
| 5 filled stars | `HennaArtist.rating` | `artist.rating` (render stars) |
| `"Work done by Sanyukta"` | `HennaArtist.name` | `"Work done by ${artist.name}"` |
| `Res.drawable.mehndi_designer_banner` | `HennaArtist.coverImage` | `artist.coverImage` (AsyncImage) |
| Hardcoded reviews list | Not in backend yet | Future: Review entity; Now: placeholder or empty |
| Gallery images (6 placeholders) | `HennaArtist.designs[].imageUrl` | Artist's design images |

#### InvitationCardDetailScreen

| Hardcoded Value | Backend Field | Domain Model Field |
|---|---|---|
| `"Floral Watercolor Invitation"` | `InvitationCard.name` | `card.name` |
| `"₹ 1,800"` | `InvitationCard.price` | `card.price` (formatted) |
| `"150 ordered"` | `InvitationCard.numberOfOrders` | `card.numberOfOrders` (formatted) |
| `"Delivery in 7-10 days"` | Not in backend | Static or future field |
| `"Free shipping"` | Not in backend | Static or future field |
| `"Cardstock"` | `InvitationCard.material` | `card.material.displayName` |
| `"5\" x 7\""` | `InvitationCard.width`, `height` | `"${card.width}\" x ${card.height}\""` |
| `"Digital printing"` | `InvitationCard.printQuality` | `card.printQuality.displayName` |
| `"Text customization"` | `InvitationCard.isCustomizable` | Show if `card.isCustomizable` |
| Hardcoded ratings (Packaging, etc.) | Not in backend | Static placeholder for now |
| Gallery images | Not in backend | Static placeholder for now |
| Similar cards (5 items) | `InvitationCard` entities | Filtered by matching priceRange |


## Key Functions with Formal Specifications

### Function 1: DesignDetailViewModel.loadDesignDetail()

```kotlin
fun loadDesignDetail(designId: Long)
```

**Preconditions:**
- `designId > 0`
- `getDesignByIdUseCase` is initialized and repository is available
- ViewModel scope is active (not cancelled)

**Postconditions:**
- `_uiState.value` is `DesignDetailUiState.Loading` during fetch
- On success: `_uiState.value` is `DesignDetailUiState.Success` with non-null `design` where `design.id == designId`
- On success: `artistsForDesign` contains only artists whose designs include the given designId (may be empty)
- On success: `similarDesigns` contains designs sharing at least one tag with the fetched design, excluding the design itself
- On failure: `_uiState.value` is `DesignDetailUiState.Error` with non-blank message
- No mutation of any cached list data

**Loop Invariants:** N/A

### Function 2: HennaDesignRepositoryImpl.getHennaDesignById()

```kotlin
suspend fun getHennaDesignById(id: Long): Result<HennaDesign>
```

**Preconditions:**
- `id > 0`
- `apiClient` is configured with valid BASE_URL

**Postconditions:**
- If item exists in `cachedDesigns`: returns `Result.success(design)` where `design.id == id`, no network call made
- If item not in cache: makes `GET /designs/{id}` call, maps DTO to domain, returns `Result.success(design)`
- If API call fails: returns `Result.failure(exception)` with original exception preserved
- Cache is not modified by this operation (single-item fetch does not populate list cache)

**Loop Invariants:** N/A

### Function 3: InvitationCardDetailViewModel.loadCardDetail()

```kotlin
fun loadCardDetail(cardId: Long)
```

**Preconditions:**
- `cardId > 0`
- Repository and use case are initialized

**Postconditions:**
- On success: `_uiState.value` is `InvitationCardDetailUiState.Success` with `card.id == cardId`
- On success: `similarCards` contains cards with same `priceRange` as the fetched card, excluding the card itself, limited to 10 items
- On failure: `_uiState.value` is `InvitationCardDetailUiState.Error`
- The fetched card's `material`, `paperType`, `printQuality` are valid enum values (guaranteed by mapper)

**Loop Invariants:** N/A

### Function 4: ArtistDetailViewModel.loadArtistDetail()

```kotlin
fun loadArtistDetail(artistId: Long)
```

**Preconditions:**
- `artistId > 0`
- Repository is initialized

**Postconditions:**
- On success: `_uiState.value` is `ArtistDetailUiState.Success` with `artist.id == artistId`
- On success: `artist.rating` is in range `0.0f..5.0f`
- On success: `artistDesigns` contains designs belonging to this artist (from nested `designs` in API response)
- On failure: `_uiState.value` is `ArtistDetailUiState.Error`

**Loop Invariants:** N/A

### Function 5: Screen Navigation with ID

```kotlin
// From list screen
AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = design.id))

// In NavHost
is Screen.DesignDetailScreen -> DesignDetailScreen(designId = (currentScreen as Screen.DesignDetailScreen).designId)
```

**Preconditions:**
- `design.id` is a valid Long > 0 (guaranteed by backend auto-generation)
- `currentScreen` is the correct Screen subtype when pattern-matched

**Postconditions:**
- Detail screen receives the exact ID that was passed during navigation
- Back navigation returns to the previous screen without data loss
- Screen stack correctly maintains history

**Loop Invariants:** N/A

## Algorithmic Pseudocode

### Cache-First Repository Fetch

```kotlin
// Algorithm: getItemById with cache-first strategy
// Used by all three repository implementations

suspend fun getItemById(id: Long): Result<DomainModel> {
    // Step 1: Check in-memory cache
    val cached = cachedItems?.find { it.id == id }
    if (cached != null) {
        return Result.success(cached)
    }

    // Step 2: Cache miss — fetch from API
    return try {
        val dto = apiClient.get<Dto>("endpoint/$id")
        val domainModel = dto.toDomain()
        Result.success(domainModel)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

### Similar Items Resolution

```kotlin
// Algorithm: Find similar designs by tag overlap
// Used by DesignDetailViewModel

fun findSimilarDesigns(
    currentDesign: HennaDesign,
    allDesigns: List<HennaDesign>,
    limit: Int = 10
): List<HennaDesign> {
    val currentTags = currentDesign.tags.toSet()

    return allDesigns
        .filter { it.id != currentDesign.id }
        .map { design ->
            val overlap = design.tags.count { it in currentTags }
            design to overlap
        }
        .filter { (_, overlap) -> overlap > 0 }
        .sortedByDescending { (_, overlap) -> overlap }
        .take(limit)
        .map { (design, _) -> design }
}
```

### Price Formatting

```kotlin
// Algorithm: Format price with Indian numbering (₹ X,XXX)
fun Int.formatAsPrice(): String {
    val str = this.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in str.length - 1 downTo 0) {
        sb.append(str[i])
        count++
        if (count == 3 && i != 0) {
            sb.append(',')
        } else if (count > 3 && (count - 3) % 2 == 0 && i != 0) {
            sb.append(',')
        }
    }
    return "₹ ${sb.reverse()}"
}

// Algorithm: Format count with K suffix
fun Int.formatAsCount(): String = when {
    this >= 1000 -> "${(this / 100) / 10.0}k"
    else -> this.toString()
}
```

## Example Usage

### Navigating to Design Detail

```kotlin
// In AllDesignsScreen or HomeScreen — when user taps a design card
DesignGridCard(
    design = design,
    onClick = {
        AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = design.id))
    }
)
```

### DesignDetailScreen consuming ViewModel state

```kotlin
@Composable
fun DesignDetailScreen(designId: Long) {
    val viewModel: DesignDetailViewModel = koinViewModel(
        parameters = { parametersOf(designId) }
    )
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is DesignDetailUiState.Loading -> ShimmerDetailScreen()
        is DesignDetailUiState.Error -> ErrorScreen(
            message = state.message,
            onRetry = viewModel::retry
        )
        is DesignDetailUiState.Success -> {
            val design = state.design
            // Title section — was hardcoded "Bridal Henna Design"
            Text(text = design.name)
            // Price — was hardcoded "₹ 2,500"
            Text(text = design.price.formatAsPrice())
            // Category badge — was hardcoded "Bridal"
            CategoryBadge(design.tags.firstOrNull() ?: "")
            // Complexity badge — was hardcoded "Complex"
            ComplexityBadge(design.complexity.displayName)
            // Likes — was hardcoded "1.2k likes"
            Text(text = "${design.likes.formatAsCount()} likes")
            // Bookings — was hardcoded "320 bookings"
            Text(text = "${design.bookingCount} bookings")
            // Cover image — was Res.drawable.mehndi_designer_banner
            AsyncImage(model = design.imageUrl, ...)
            // Artists section — was hardcoded list of 4 artists
            state.artistsForDesign.forEach { artist -> ArtistRow(artist) }
            // Similar designs — was hardcoded 5 items
            state.similarDesigns.forEach { similar -> SimilarDesignCard(similar) }
        }
    }
}
```

### InvitationCardDetailScreen consuming ViewModel state

```kotlin
@Composable
fun InvitationCardDetailScreen(cardId: Long) {
    val viewModel: InvitationCardDetailViewModel = koinViewModel(
        parameters = { parametersOf(cardId) }
    )
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is InvitationCardDetailUiState.Success -> {
            val card = state.card
            // Name — was "Floral Watercolor Invitation"
            Text(text = card.name)
            // Price — was "₹ 1,800"
            Text(text = card.price.formatAsPrice())
            // Orders — was "150 ordered"
            Text(text = "${card.numberOfOrders} ordered")
            // Specs — were hardcoded "Cardstock", "5\" x 7\"", etc.
            CardFeatureItem(card.material.displayName)
            CardFeatureItem("${card.width}\" x ${card.height}\"")
            CardFeatureItem(card.printQuality.displayName)
            if (card.isCustomizable) CardFeatureItem("Text customization")
            // Cover image — was Res.drawable.invitation_card
            AsyncImage(model = card.imageUrl, ...)
            // Similar cards
            state.similarCards.forEach { similar -> SimilarCardItem(similar) }
        }
        // ... Loading, Error states
    }
}
```

## Correctness Properties

### Property 1: Navigation ID Integrity

*For any* valid item ID passed to `AppNavigator.navigateTo(Screen.XxxDetail(id))`, the detail screen SHALL receive the exact same ID, and the ViewModel SHALL request data for that exact ID.

**Validates**: Navigation correctness, no ID mutation during screen transition.

### Property 2: Cache-First Consistency

*For any* item ID where the item exists in the repository's in-memory cache, calling `getById(id)` SHALL return the cached item without making a network request, and the returned item SHALL have `item.id == id`.

**Validates**: Cache lookup correctness, no unnecessary network calls.

### Property 3: DTO-to-Domain Mapping Completeness

*For any* valid `HennaDesignDto`, `HennaArtistDto`, or `InvitationCardDto` returned from the backend, the `toDomain()` mapper SHALL produce a domain model where every non-optional field is populated and no data is lost in translation.

**Validates**: Mapper correctness, field mapping completeness.

### Property 4: UI State Exhaustiveness

*For any* detail ViewModel, the `uiState` SHALL always be exactly one of `Loading`, `Success`, or `Error` — never null, never an intermediate state. On successful fetch, `Success` SHALL contain a non-null primary item.

**Validates**: State machine correctness, no undefined states.

### Property 5: Similar Items Exclusion

*For any* item displayed on a detail screen, the "similar items" list SHALL NOT contain the item itself. Every item in the similar list SHALL share at least one tag (for designs) or the same price range (for invitation cards) with the displayed item.

**Validates**: Similar items algorithm correctness.

### Property 6: Price Formatting Consistency

*For any* positive integer price value, `formatAsPrice()` SHALL produce a string starting with "₹ " followed by the correctly comma-separated number. `formatAsPrice()` applied to the same integer SHALL always produce the same string.

**Validates**: Display formatting determinism.

### Property 7: Error State Recoverability

*For any* error state reached by a detail ViewModel, calling `retry()` SHALL transition the state to `Loading` and then to either `Success` or `Error` — the ViewModel SHALL NOT remain stuck in an error state after retry is invoked.

**Validates**: Error recovery, retry mechanism.

## Error Handling

### Error Scenario 1: Network Failure on Detail Fetch

**Condition**: API call to `GET /endpoint/{id}` fails due to network timeout, DNS failure, or server error.
**Response**: ViewModel transitions to `Error` state with user-friendly message ("Failed to load details. Please check your connection.").
**Recovery**: User taps "Retry" button → ViewModel calls `loadDetail()` again → transitions to `Loading` then `Success` or `Error`.

### Error Scenario 2: Item Not Found (404)

**Condition**: Backend returns 404 for the requested ID (item deleted or invalid ID).
**Response**: ViewModel transitions to `Error` state with message "Item not found."
**Recovery**: User taps back button to return to list screen. Retry is available but will likely fail again for deleted items.

### Error Scenario 3: Invalid/Corrupt DTO

**Condition**: Backend returns a response with missing required fields or invalid enum values (e.g., `complexity: "UNKNOWN"`).
**Response**: Ktor deserialization fails → exception caught in repository → `Result.failure()` → ViewModel shows `Error` state.
**Recovery**: This indicates a backend bug. User can retry, but fix requires backend correction. `ignoreUnknownKeys = true` in ApiClient helps with extra fields but not missing required ones.

### Error Scenario 4: Empty Image URL

**Condition**: Backend returns an item with blank or null `imageUrl`/`coverImage`.
**Response**: UI renders a placeholder image (existing drawable resource) instead of attempting to load a blank URL.
**Recovery**: No user action needed. Placeholder is shown gracefully.

## Testing Strategy

### Unit Testing Approach

1. **ViewModel Tests**: Verify state transitions (Loading → Success, Loading → Error), verify retry resets state, verify correct ID is passed to use case.
2. **Repository Tests**: Verify cache-first behavior (cached item returned without API call), verify cache-miss triggers API call, verify error propagation.
3. **Mapper Tests**: Verify all fields mapped correctly from DTO to domain model for each entity type.
4. **Use Case Tests**: Verify delegation to repository, verify Result propagation.
5. **Navigation Tests**: Verify Screen data classes carry correct IDs, verify NavHost routes to correct composable.

### Property-Based Testing Approach

**Property Test Library**: Kotest property testing (consistent with existing test suite in the project).

- **Minimum 100 iterations per property test**

1. **Property 1 Test**: Generate random Long IDs, pass through navigation, verify ID equality at ViewModel.
2. **Property 2 Test**: Generate random domain models, populate cache, call getById, verify cache hit returns correct item.
3. **Property 3 Test**: Generate random valid DTOs, map to domain, verify all fields preserved.
4. **Property 4 Test**: Generate random success/failure Results, feed to ViewModel, verify state is always one of the three sealed variants.
5. **Property 5 Test**: Generate random design lists with tags, compute similar designs, verify exclusion and tag overlap.
6. **Property 6 Test**: Generate random positive integers, format as price, verify format pattern and determinism.
7. **Property 7 Test**: Simulate error state, call retry, verify state transitions away from Error.

### Integration Testing Approach

- End-to-end test: List screen → tap item → detail screen loads correct data
- Verify backend `GET /designs/{id}`, `GET /henna-artists/{id}`, `GET /invitation-cards/{id}` return correct single items
- Verify Koin DI correctly injects parameterized ViewModels with IDs

## Performance Considerations

- **Cache-first strategy** avoids redundant network calls when navigating from list to detail (list data already fetched)
- **Parallel loading** in `DesignDetailViewModel`: design, artists, and similar designs fetched concurrently using `async`
- **Image loading**: Replace local drawable resources with `AsyncImage` (Coil) which handles caching, memory management, and placeholder display
- **Similar items computation**: Done client-side from cached list data, no additional API call needed in most cases
- **Lazy loading**: Detail screens use `LazyColumn` — only visible items are composed

## Security Considerations

- All API calls use the existing `ApiClient` with `ignoreUnknownKeys = true` — resilient to backend adding new fields
- No sensitive data (passwords, tokens) is displayed on detail screens
- Image URLs from backend should be validated/sanitized before loading (Coil handles this gracefully)
- ID parameters are `Long` type — no injection risk from string-based IDs

## Dependencies

- **Existing**: Ktor (HTTP client), Kotlinx Serialization, Koin (DI), Coil (image loading), Compose Multiplatform
- **No new dependencies required** — all needed libraries are already in the project
- **Backend**: Spring Boot, JPA — existing infrastructure, only new endpoints added
- **Coil AsyncImage**: Already used in `HennaArtistsListScreen` — will be used in detail screens to replace hardcoded drawable resources
