# Design Document: Design Tag Filter

## Overview

This feature introduces a tag-based filtering system for both the Mehndi Designs list screen and the Invitation Cards list screen in the Occasi app. The current screens display items in horizontal carousel sections grouped by complexity/category/price. The redesign replaces this with a vertical tag sidebar on the left, a reusable search bar at the top, and a 2-column grid layout for items. Each design and invitation card will carry a list of tags (e.g., WEDDING, BRIDAL, ARABIC, MINIMAL) stored in the backend and fetched dynamically — nothing is hardcoded on the client.

The `category` field is removed entirely from `HennaDesign` on both backend and frontend. Tags fully replace category's role for classifying designs. The `Category` enum is deleted. The `complexity` field (SIMPLE, MID, COMPLEX) is retained as it is orthogonal to tags. A new `name` field is added to `HennaDesign` for display purposes. The `tags` field is stored as a comma-separated string in the backend and parsed into `List<String>` in the frontend domain model.

The onboarding screen (artist profile setup) is updated so that when an artist adds a design during onboarding, they provide a design name, select complexity, choose tags from a multi-select dropdown, set a price, and upload an image. The `DesignItem` model, `OnboardingEvent` sealed interface, and `DesignUploadCard` composable are all updated accordingly.

The backend models (`HennaDesign` and `InvitationCard`) are extended with a `tags` field stored as a comma-separated string in the database. A new `/tags` endpoint serves the distinct set of available tags. The frontend fetches tags on screen load, displays them in a vertical sidebar, and filters items client-side based on the selected tag and search query. A shared `SearchBar` composable is reused across both screens.

## Architecture

```mermaid
graph TD
    subgraph Backend ["Spring Boot Backend"]
        TC[TagController<br>/tags]
        DC[HennaDesignController<br>/designs]
        IC[InvitationCardController<br>/invitation-cards]
        TS[TagService]
        DS[HennaDesignService]
        IS[InvitationCardService]
        DR[HennaDesignRepository]
        IR[InvitationCardRepository]
        DB[(PostgreSQL)]
    end

    subgraph Frontend ["KMP Compose App"]
        OS[OnboardingScreen]
        DPS[DesignPortfolioSection]
        DUC[DesignUploadCard]
        TMSD[TagMultiSelectDropdown]
        AS[AllDesignsScreen]
        ICS[InvitationCardsScreen]
        SB[SearchBar Component]
        TSB[TagSidebar Component]
        DG[DesignGridCard Component]
        ICG[InvitationGridCard Component]
        OVM[OnboardingViewModel]
        DVM[HennaDesignsViewModel]
        ICVM[InvitationCardsViewModel]
        REPO_D[HennaDesignRepository]
        REPO_IC[InvitationCardsRepository]
        API[ApiClient]
    end

    OS --> DPS
    DPS --> DUC
    DUC --> TMSD
    OS --> OVM

    AS --> SB
    AS --> TSB
    AS --> DG
    AS --> DVM
    ICS --> SB
    ICS --> TSB
    ICS --> ICG
    ICS --> ICVM

    DVM --> REPO_D
    ICVM --> REPO_IC
    REPO_D --> API
    REPO_IC --> API

    API -->|HTTP GET| TC
    API -->|HTTP GET| DC
    API -->|HTTP GET| IC

    TC --> TS
    DC --> DS
    IC --> IS
    TS --> DR
    TS --> IR
    DS --> DR
    IS --> IR
    DR --> DB
    IR --> DB
```

## Sequence Diagrams

### Tag Filtering Flow

```mermaid
sequenceDiagram
    participant U as User
    participant S as Screen (AllDesigns / InvitationCards)
    participant VM as ViewModel
    participant R as Repository
    participant API as ApiClient
    participant BE as Backend

    U->>S: Opens screen
    S->>VM: init → loadTags() + loadItems()
    
    par Fetch Tags
        VM->>R: getTags()
        R->>API: GET /tags?type=design
        API->>BE: HTTP Request
        BE-->>API: ["ALL","WEDDING","BRIDAL",...]
        API-->>R: List<String>
        R-->>VM: Result<List<String>>
    and Fetch Items
        VM->>R: getItems()
        R->>API: GET /designs (or /invitation-cards)
        API->>BE: HTTP Request
        BE-->>API: List<ItemDto> (with tags, name, complexity — no category)
        API-->>R: List<ItemDto>
        R-->>VM: Result<List<Item>>
    end

    VM->>S: Update UI state (tags + items)
    S->>U: Render sidebar + grid

    U->>S: Taps "BRIDAL" tag
    S->>VM: onTagSelected("BRIDAL")
    VM->>VM: Filter cached items where tags contain "BRIDAL"
    VM->>S: Update filtered items
    S->>U: Grid shows only BRIDAL items

    U->>S: Types "flower" in search bar
    S->>VM: onSearchQueryChanged("flower")
    VM->>VM: Filter by tag AND search query (name + tags match)
    VM->>S: Update filtered items
    S->>U: Grid shows matching items
```

### Onboarding Design Upload Flow

```mermaid
sequenceDiagram
    participant A as Artist
    participant OS as OnboardingScreen
    participant DUC as DesignUploadCard
    participant TMSD as TagMultiSelectDropdown
    participant VM as OnboardingViewModel

    A->>OS: Navigates to onboarding
    OS->>A: Shows PersonalInfoSection + DesignPortfolioSection

    A->>DUC: Enters design name
    DUC->>VM: OnboardingEvent.UpdateDesignName(id, "Royal Bridal")

    A->>DUC: Selects complexity from dropdown
    DUC->>VM: OnboardingEvent.UpdateDesignComplexity(id, "COMPLEX")

    A->>TMSD: Opens tag multi-select dropdown
    TMSD->>A: Shows search field + available tags with checkboxes
    A->>TMSD: Types "BRI" in search field
    TMSD->>TMSD: Filters tag list to show only matching tags (e.g., "BRIDAL")
    A->>TMSD: Selects "BRIDAL", clears search, selects "WEDDING", "TRADITIONAL"
    TMSD->>VM: OnboardingEvent.UpdateDesignTags(id, ["BRIDAL","WEDDING","TRADITIONAL"])

    A->>DUC: Selects price
    DUC->>VM: OnboardingEvent.UpdateDesignPrice(id, "₹500")

    A->>DUC: Uploads image
    DUC->>VM: OnboardingEvent.UpdateDesignImage(id, imageUri)

    A->>OS: Taps "Continue"
    OS->>VM: OnboardingEvent.SubmitProfile
    VM->>VM: Validates all designs have name, complexity, tags, price, image
```

### Search Flow

```mermaid
sequenceDiagram
    participant U as User
    participant SB as SearchBar
    participant VM as ViewModel

    U->>SB: Types query text
    SB->>VM: onSearchQueryChanged(query)
    VM->>VM: Debounce (300ms)
    VM->>VM: Filter items by selectedTag + query (name + tags match)
    VM-->>SB: Updated filtered list via StateFlow
```

## Components and Interfaces

### Component 1: TagController (Backend)

**Purpose**: Serves the list of distinct tags available across designs and/or invitation cards.

```kotlin
@RestController
@RequestMapping("/tags")
class TagController(private val tagService: TagService) {

    @GetMapping
    fun getTags(
        @RequestParam(required = false) type: String?  // "design", "invitation", or null for all
    ): List<String>
}
```

**Responsibilities**:
- Return distinct tags from the database
- Optionally filter by item type (design vs invitation card)
- Always include "ALL" as the first tag

### Component 2: TagService (Backend)

**Purpose**: Aggregates distinct tags from both HennaDesign and InvitationCard tables.

```kotlin
@Service
class TagService(
    private val hennaDesignRepository: HennaDesignRepository,
    private val invitationCardRepository: InvitationCardRepository
) {
    fun getDesignTags(): List<String>
    fun getInvitationCardTags(): List<String>
    fun getAllTags(): List<String>
}
```

**Responsibilities**:
- Query distinct tags from each repository
- Parse comma-separated tag strings into individual tags
- Deduplicate and sort alphabetically
- Prepend "ALL" to the result list

### Component 3: SearchBar (Frontend — Reusable Composable)

**Purpose**: A reusable search input component shared between AllDesignsScreen and InvitationCardsScreen.

```kotlin
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search...",
    modifier: Modifier = Modifier
)
```

**Responsibilities**:
- Display a text input with search icon and placeholder
- Emit query changes to the parent via callback
- Show a clear button when query is non-empty
- Use the app's existing color scheme (primary = 0xFF962D37, surfaceVariant = 0xFFF4DDDD)

### Component 4: TagSidebar (Frontend — Reusable Composable)

**Purpose**: A vertical scrollable list of tag chips displayed on the left side of the screen.

```kotlin
@Composable
fun TagSidebar(
    tags: List<String>,
    selectedTag: String,
    onTagSelected: (String) -> Unit,
    modifier: Modifier = Modifier
)
```

**Responsibilities**:
- Display tags in a vertical `LazyColumn`
- Highlight the selected tag with the primary color
- Scroll vertically when tags overflow the screen
- "ALL" is always the first tag and selected by default

### Component 5: DesignGridCard (Frontend — Composable)

**Purpose**: A card component optimized for the 2-column grid layout, showing design image, price, name, tag chips, and a favorite icon.

```kotlin
@Composable
fun DesignGridCard(
    design: HennaDesign,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
)
```

**Responsibilities**:
- Display design image via AsyncImage
- Show price badge
- Show design name
- Display tag chips at the bottom of the card
- Favorite/heart icon toggle

### Component 6: InvitationGridCard (Frontend — Composable)

**Purpose**: A card component for invitation cards in the 2-column grid layout, matching the design grid card style.

```kotlin
@Composable
fun InvitationGridCard(
    card: InvitationCard,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
)
```

**Responsibilities**:
- Display card image via AsyncImage
- Show price badge
- Show card name
- Display tag chips at the bottom
- Favorite/heart icon toggle

### Component 7: TagMultiSelectDropdown (Frontend — Onboarding Composable)

**Purpose**: A beautiful multi-select dropdown for artists to choose tags when adding a design during onboarding, with a built-in search/filter field to quickly find tags.

```kotlin
@Composable
fun TagMultiSelectDropdown(
    availableTags: List<String>,
    selectedTags: List<String>,
    onTagsChanged: (List<String>) -> Unit,
    modifier: Modifier = Modifier
)
```

**Internal State**:
- `expanded: Boolean` — whether the dropdown menu is open
- `searchQuery: String` — the current text in the search/filter field inside the dropdown
- `filteredTags: List<String>` — derived from `availableTags` filtered by `searchQuery` (case-insensitive contains match)

**Responsibilities**:
- Display a dropdown trigger showing selected tag count or tag chips
- On tap, expand to show a search text field at the top followed by a scrollable list of available tags with checkboxes
- The search field filters the tag list in real-time as the artist types (case-insensitive match)
- Allow multiple tag selection/deselection
- Show selected tags as small chips below the dropdown when collapsed
- Clear the search query when the dropdown is dismissed
- Use the app's color scheme (primary = 0xFF962D37, accent = 0xFFFF9800)
- Dismiss dropdown on outside tap

### Component 8: DesignUploadCard (Frontend — Updated Onboarding Composable)

**Purpose**: Updated design upload card in onboarding that now includes name input, complexity dropdown, and tag multi-select in addition to existing price and image upload.

```kotlin
@Composable
fun DesignUploadCard(
    design: DesignItem,
    availableTags: List<String>,
    onRemoveCard: (() -> Unit)? = null,
    onNameChanged: (String) -> Unit,
    onComplexityChanged: (String) -> Unit,
    onTagsChanged: (List<String>) -> Unit,
    onImageSelected: () -> Unit,
    onImageRemoved: () -> Unit,
    onPriceSelected: (String) -> Unit,
    modifier: Modifier = Modifier
)
```

**Responsibilities**:
- Design name text input field
- Complexity dropdown (SIMPLE, MID, COMPLEX)
- Tag multi-select dropdown (using TagMultiSelectDropdown)
- Price chip selection (existing)
- Image upload area (existing)
- Remove card button for non-first cards (existing)

### Component 9: DesignPortfolioSection (Frontend — Updated Onboarding Composable)

**Purpose**: Updated portfolio section that passes new callbacks for name, complexity, and tags to each DesignUploadCard.

```kotlin
@Composable
fun DesignPortfolioSection(
    designs: List<DesignItem>,
    availableTags: List<String>,
    onAddDesign: () -> Unit,
    onRemoveDesign: (Long) -> Unit,
    onNameChanged: (Long, String) -> Unit,
    onComplexityChanged: (Long, String) -> Unit,
    onTagsChanged: (Long, List<String>) -> Unit,
    onPriceSelected: (Long, String) -> Unit,
    onImageSelected: (Long) -> Unit,
    onImageRemoved: (Long) -> Unit,
    modifier: Modifier = Modifier
)
```

**Responsibilities**:
- Render a list of DesignUploadCards with all new fields
- Pass available tags to each card for the multi-select dropdown
- "Add Design" dashed button at the bottom

## Data Models

### Backend: HennaDesign (Updated — category REMOVED)

```kotlin
@Entity
data class HennaDesign(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var imageUrl: String,
    var name: String = "",           // NEW: design name for display
    var price: Int,
    var complexity: String,          // KEPT: "Simple", "Mid", "Complex" — orthogonal to tags
    // category: String             // REMOVED: replaced entirely by tags
    var tags: String = "",           // NEW: comma-separated tags e.g. "BRIDAL,ARABIC,WEDDING"
    var likes: Int = 0,
    var numberOfPeopleBooked: Int = 0
) {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id")
    @JsonBackReference
    var artist: HennaArtist? = null
}
```

**Validation Rules**:
- `tags` is a comma-separated uppercase string
- Each individual tag must be non-empty and trimmed
- `name` must be non-empty
- `complexity` must be one of "Simple", "Mid", "Complex"
- `category` field is removed from the entity, database column, and all queries

### Backend: InvitationCard (Updated)

```kotlin
@Entity
data class InvitationCard(
    // ... existing fields ...
    var tags: String = "",           // NEW: comma-separated tags e.g. "WEDDING,ENGAGEMENT,ELEGANT"
    // ... rest of existing fields ...
)
```

**Validation Rules**:
- Same tag format rules as HennaDesign

### Frontend: HennaDesign Domain Model (Updated — category REMOVED)

```kotlin
data class HennaDesign(
    val id: Long,
    val imageUrl: String,
    val name: String,                // NEW: design display name
    val price: Int,
    val complexity: Complexity,      // KEPT: SIMPLE, MID, COMPLEX
    // category: Category            // REMOVED: Category enum deleted entirely
    val tags: List<String>,          // NEW: parsed from comma-separated string, replaces category
    val likes: Int,
    val bookingCount: Int
)
```

### Frontend: Category Enum — DELETED

The `Category` enum (`org.occasi.project.domain.model.Category`) is removed entirely. All references to `Category` across the codebase (imports, model fields, ViewModel grouping, DTO mapping) must be deleted. Tags fully replace category's classification role.

```kotlin
// DELETED — this file is removed:
// enum class Category(val displayName: String) {
//     BRIDAL("Bridal"), PARTY("Party"), FESTIVAL("Festival"),
//     TRADITIONAL("Traditional"), ARABIC("Arabic"), INDO_ARABIC("Indo-Arabic")
// }
```

### Frontend: Complexity Enum — KEPT (unchanged)

```kotlin
enum class Complexity(val displayName: String) {
    SIMPLE("Simple"),
    MID("Mid"),
    COMPLEX("Complex");

    companion object {
        fun fromString(value: String): Complexity = when (value.lowercase()) {
            "simple" -> SIMPLE
            "mid" -> MID
            "complex" -> COMPLEX
            else -> SIMPLE
        }
    }
}
```

### Frontend: HennaDesignDto (Updated — category REMOVED)

```kotlin
@Serializable
data class HennaDesignDto(
    val id: Long,
    val imageUrl: String,
    val name: String = "",           // NEW
    val price: Int,
    val complexity: String,          // KEPT
    // category: String              // REMOVED
    val tags: String = "",           // NEW: raw comma-separated from backend
    val likes: Int = 0,
    val numberOfPeopleBooked: Int = 0
)
```

### Frontend: InvitationCardDto (Updated)

```kotlin
@Serializable
data class InvitationCardDto(
    // ... existing fields ...
    val tags: String = "",           // NEW: raw comma-separated from backend
    // ... rest of existing fields ...
)
```

### Frontend: Onboarding DesignItem (Updated)

The `DesignItem` data class used in onboarding state is updated to include `name`, `complexity`, and `tags` fields so artists can provide full design metadata during profile setup.

```kotlin
data class DesignItem(
    val id: Long = System.currentTimeMillis(),
    val name: String = "",                    // NEW: design display name
    val complexity: String? = null,           // NEW: "SIMPLE", "MID", or "COMPLEX"
    val tags: List<String> = emptyList(),     // NEW: selected tags for this design
    val selectedPrice: String? = null,
    val imageUri: String? = null
)
```

### Frontend: OnboardingEvent (Updated)

New events are added to the sealed interface for the new design fields:

```kotlin
sealed interface OnboardingEvent {
    data class UpdateFullName(val name: String) : OnboardingEvent
    data class UpdatePhoneNumber(val number: String) : OnboardingEvent
    data class UpdateEmail(val email: String) : OnboardingEvent
    data object AddDesign : OnboardingEvent
    data class RemoveDesign(val designId: Long) : OnboardingEvent
    data class UpdateDesignName(val designId: Long, val name: String) : OnboardingEvent           // NEW
    data class UpdateDesignComplexity(val designId: Long, val complexity: String) : OnboardingEvent // NEW
    data class UpdateDesignTags(val designId: Long, val tags: List<String>) : OnboardingEvent      // NEW
    data class UpdateDesignPrice(val designId: Long, val price: String) : OnboardingEvent
    data class UpdateDesignImage(val designId: Long, val imageUri: String?) : OnboardingEvent
    data object SubmitProfile : OnboardingEvent
}
```

### Frontend: OnboardingState (Updated)

```kotlin
data class OnboardingState(
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val designs: List<DesignItem> = listOf(DesignItem()),
    val availableTags: List<String> = emptyList(),  // NEW: fetched from backend for tag dropdown
    val isLoading: Boolean = false,
    val error: String? = null
)
```

### Frontend: UI State Models

```kotlin
data class TagFilterUiState(
    val allTags: List<String> = emptyList(),
    val selectedTag: String = "ALL",
    val searchQuery: String = "",
    val isLoadingTags: Boolean = true
)
```

## Key Functions with Formal Specifications

### Function 1: TagService.getDesignTags()

```kotlin
fun getDesignTags(): List<String>
```

**Preconditions:**
- Database connection is available
- `HennaDesignRepository` is initialized

**Postconditions:**
- Returns a list starting with "ALL"
- All subsequent tags are distinct, non-empty, uppercase, and sorted alphabetically
- If no designs exist, returns `["ALL"]`
- No duplicates in the returned list

### Function 2: ViewModel.filterItems()

```kotlin
fun filterItems(
    allItems: List<T>,
    selectedTag: String,
    searchQuery: String
): List<T>
```

**Preconditions:**
- `allItems` is a valid list (may be empty)
- `selectedTag` is either "ALL" or a valid tag string
- `searchQuery` is a non-null string (may be empty)

**Postconditions:**
- If `selectedTag == "ALL"` and `searchQuery.isEmpty()`: returns `allItems` unchanged
- If `selectedTag == "ALL"` and `searchQuery.isNotEmpty()`: returns items whose name OR any tag contains `searchQuery` (case-insensitive)
- If `selectedTag != "ALL"` and `searchQuery.isEmpty()`: returns items whose `tags` list contains `selectedTag`
- If `selectedTag != "ALL"` and `searchQuery.isNotEmpty()`: returns items matching BOTH the tag filter AND the search query (where search matches name OR any tag, case-insensitive)
- Result is always a subset of `allItems`
- Order of items is preserved from `allItems`

**Loop Invariants:**
- For each processed item: inclusion decision is based solely on that item's tags and name
- No mutation of `allItems`

### Function 3: parseTags()

```kotlin
fun String.parseTags(): List<String>
```

**Preconditions:**
- Input is a non-null string (may be empty)

**Postconditions:**
- Empty string returns `emptyList()`
- Splits by comma, trims whitespace, converts to uppercase
- Filters out empty strings after trimming
- Returns list with no duplicates
- Order matches first occurrence in input

### Function 4: HennaDesignMapper.toDomain() (Updated — no category mapping)

```kotlin
fun HennaDesignDto.toDomain(): HennaDesign
```

**Preconditions:**
- `HennaDesignDto` has valid `id`, `imageUrl`, `price`, `complexity` fields
- `tags` field is a comma-separated string or empty
- `name` field is a string (may be empty)
- No `category` field exists on the DTO

**Postconditions:**
- Returns `HennaDesign` with `tags` parsed into `List<String>`
- `name` field is mapped directly
- `complexity` is mapped via `Complexity.fromString()`
- No `category` mapping — field does not exist
- `tags` list contains no empty strings

### Function 5: OnboardingViewModel.onEvent() — New Design Field Handlers

```kotlin
// Handles UpdateDesignName, UpdateDesignComplexity, UpdateDesignTags events
fun onEvent(event: OnboardingEvent)
```

**Preconditions:**
- `_state` contains a valid `OnboardingState`
- `event.designId` matches an existing `DesignItem.id` in `state.designs`

**Postconditions:**
- `UpdateDesignName`: The matching design's `name` is updated to `event.name`
- `UpdateDesignComplexity`: The matching design's `complexity` is updated to `event.complexity`
- `UpdateDesignTags`: The matching design's `tags` is updated to `event.tags`
- Non-matching designs remain unchanged
- State update is atomic via `_state.update {}`

### Function 6: HennaDesignsViewModel — getDesignsByCategory() REMOVED

```kotlin
// REMOVED — this function is deleted from HennaDesignsViewModel
// fun getDesignsByCategory(designs: List<HennaDesign>): List<DesignSection>
```

**Rationale**: Category-based grouping is replaced by tag-based filtering via the TagSidebar and `filterItems()`. The `getDesignsByComplexity()` and `getDesignsByPriceRange()` functions remain unchanged since complexity is orthogonal to tags.

## Algorithmic Pseudocode

### Tag Filtering Algorithm

```kotlin
/**
 * Filters a list of items based on selected tag and search query.
 * Used by both HennaDesignsViewModel and InvitationCardsViewModel.
 *
 * ASSERT: selectedTag == "ALL" || selectedTag in allAvailableTags
 */
fun <T> filterItems(
    allItems: List<T>,
    selectedTag: String,
    searchQuery: String,
    getItemTags: (T) -> List<String>,
    getItemName: (T) -> String
): List<T> {
    // Step 1: Filter by tag
    val tagFiltered = if (selectedTag == "ALL") {
        allItems
    } else {
        allItems.filter { item ->
            selectedTag in getItemTags(item)
        }
    }

    // Step 2: Filter by search query (matches against BOTH name AND tags)
    val result = if (searchQuery.isBlank()) {
        tagFiltered
    } else {
        val normalizedQuery = searchQuery.trim().lowercase()
        tagFiltered.filter { item ->
            getItemName(item).lowercase().contains(normalizedQuery) ||
                getItemTags(item).any { tag -> tag.lowercase().contains(normalizedQuery) }
        }
    }

    // ASSERT: result is a subset of allItems
    // ASSERT: result preserves relative order from allItems
    return result
}
```

### Tag Parsing Algorithm

```kotlin
/**
 * Parses a comma-separated tag string into a list of distinct uppercase tags.
 *
 * ASSERT: input is non-null
 */
fun String.parseTags(): List<String> {
    if (this.isBlank()) return emptyList()

    return this.split(",")
        .map { it.trim().uppercase() }
        .filter { it.isNotEmpty() }
        .distinct()
    // ASSERT: result contains no empty strings
    // ASSERT: result contains no duplicates
}
```

### Tag Aggregation Algorithm (Backend)

```kotlin
/**
 * Collects distinct tags from all designs in the database.
 * Category field no longer exists — tags are the sole classification mechanism.
 *
 * ASSERT: repository is connected and operational
 */
fun getDesignTags(): List<String> {
    val allDesigns = hennaDesignRepository.findAll()

    val distinctTags = allDesigns
        .flatMap { it.tags.split(",").map { tag -> tag.trim().uppercase() } }
        .filter { it.isNotEmpty() }
        .distinct()
        .sorted()

    // ASSERT: "ALL" is always first
    return listOf("ALL") + distinctTags
}
```

### Onboarding Design Field Update Algorithm

```kotlin
/**
 * Handles new onboarding events for design name, complexity, and tags.
 * Updates the matching DesignItem in the state's designs list.
 */
fun handleDesignFieldUpdate(event: OnboardingEvent) {
    _state.update { currentState ->
        val updatedDesigns = currentState.designs.map { design ->
            when {
                event is OnboardingEvent.UpdateDesignName && design.id == event.designId ->
                    design.copy(name = event.name)
                event is OnboardingEvent.UpdateDesignComplexity && design.id == event.designId ->
                    design.copy(complexity = event.complexity)
                event is OnboardingEvent.UpdateDesignTags && design.id == event.designId ->
                    design.copy(tags = event.tags)
                else -> design
            }
        }
        currentState.copy(designs = updatedDesigns)
    }
    // ASSERT: exactly one design is updated per event
    // ASSERT: all other designs remain unchanged
}
```

## Example Usage

### Backend: Fetching tags

```kotlin
// GET /tags?type=design
// Response: ["ALL", "ARABIC", "BRIDAL", "CLASSIC", "DIWALI", "EID", "HOLI", "MINIMAL", "SANGEET", "WEDDING"]

// GET /designs
// Response includes tags and name fields, NO category field:
// { "id": 1, "imageUrl": "...", "name": "Royal Bridal", "price": 2500, "complexity": "Complex",
//   "tags": "BRIDAL,WEDDING,TRADITIONAL", "likes": 120, "numberOfPeopleBooked": 45 }
```

### Frontend: ViewModel usage (tag-based filtering replaces category grouping)

```kotlin
// In HennaDesignsViewModel — getDesignsByCategory() is REMOVED
// Tag-based filtering replaces it:
private val _selectedTag = MutableStateFlow("ALL")
private val _searchQuery = MutableStateFlow("")

val filteredDesigns: StateFlow<List<HennaDesign>> = combine(
    _allDesigns, _selectedTag, _searchQuery
) { designs, tag, query ->
    filterItems(designs, tag, query, { it.tags }, { it.name })
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

fun onTagSelected(tag: String) { _selectedTag.value = tag }
fun onSearchQueryChanged(query: String) { _searchQuery.value = query }

// getDesignsByComplexity() and getDesignsByPriceRange() remain unchanged
```

### Frontend: AllDesignsScreen composition

```kotlin
// In AllDesignsScreen — uses tag sidebar instead of category sections
Row(modifier = Modifier.fillMaxSize()) {
    TagSidebar(
        tags = uiState.tags,
        selectedTag = uiState.selectedTag,
        onTagSelected = { viewModel.onTagSelected(it) },
        modifier = Modifier.width(80.dp)
    )

    Column(modifier = Modifier.weight(1f)) {
        SearchBar(
            query = uiState.searchQuery,
            onQueryChange = { viewModel.onSearchQueryChanged(it) },
            placeholder = "Search designs..."
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredDesigns) { design ->
                DesignGridCard(
                    design = design,
                    isLiked = likedDesigns.contains(design.id),
                    onLikeClick = { viewModel.toggleLike(design.id) },
                    onClick = { navigateToDetail(design.id) }
                )
            }
        }
    }
}
```

### Frontend: Onboarding DesignUploadCard with new fields

```kotlin
// Updated DesignUploadCard layout in onboarding:
@Composable
fun DesignUploadCard(design: DesignItem, availableTags: List<String>, ...) {
    Column {
        // Design name text input
        OutlinedTextField(
            value = design.name,
            onValueChange = { onNameChanged(it) },
            label = { Text("Design Name") },
            placeholder = { Text("e.g., Royal Bridal Mehndi") }
        )

        // Complexity dropdown
        ExposedDropdownMenuBox(...) {
            // Options: SIMPLE, MID, COMPLEX
            listOf("SIMPLE", "MID", "COMPLEX").forEach { complexity ->
                DropdownMenuItem(
                    text = { Text(complexity) },
                    onClick = { onComplexityChanged(complexity) }
                )
            }
        }

        // Tag multi-select dropdown
        TagMultiSelectDropdown(
            availableTags = availableTags,
            selectedTags = design.tags,
            onTagsChanged = { onTagsChanged(it) }
        )

        // Existing: Price chips + Image upload
        // ... (unchanged)
    }
}
```

### Frontend: OnboardingScreen passing new events

```kotlin
// In OnboardingScreen — updated event wiring:
DesignPortfolioSection(
    designs = state.designs,
    availableTags = state.availableTags,
    onAddDesign = { onEvent(OnboardingEvent.AddDesign) },
    onRemoveDesign = { id -> onEvent(OnboardingEvent.RemoveDesign(id)) },
    onNameChanged = { id, name -> onEvent(OnboardingEvent.UpdateDesignName(id, name)) },
    onComplexityChanged = { id, complexity -> onEvent(OnboardingEvent.UpdateDesignComplexity(id, complexity)) },
    onTagsChanged = { id, tags -> onEvent(OnboardingEvent.UpdateDesignTags(id, tags)) },
    onPriceSelected = { id, price -> onEvent(OnboardingEvent.UpdateDesignPrice(id, price)) },
    onImageSelected = { id -> onEvent(OnboardingEvent.UpdateDesignImage(id, "dummy_uri")) },
    onImageRemoved = { id -> onEvent(OnboardingEvent.UpdateDesignImage(id, null)) }
)
```

### Frontend: TagMultiSelectDropdown composable

```kotlin
// Beautiful multi-select dropdown for tag selection during onboarding
@Composable
fun TagMultiSelectDropdown(
    availableTags: List<String>,
    selectedTags: List<String>,
    onTagsChanged: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Filter available tags by search query
    val filteredTags = remember(availableTags, searchQuery) {
        if (searchQuery.isBlank()) availableTags
        else availableTags.filter { it.lowercase().contains(searchQuery.trim().lowercase()) }
    }

    Column(modifier = modifier) {
        // Trigger button showing selected count
        OutlinedButton(onClick = { expanded = !expanded }) {
            Text(
                if (selectedTags.isEmpty()) "Select Tags"
                else "${selectedTags.size} tags selected"
            )
            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
        }

        // Selected tags as chips
        if (selectedTags.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                selectedTags.forEach { tag ->
                    AssistChip(
                        onClick = { onTagsChanged(selectedTags - tag) },
                        label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = { Icon(Icons.Default.Close, "Remove $tag", Modifier.size(14.dp)) }
                    )
                }
            }
        }

        // Dropdown menu with search field and checkboxes
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false; searchQuery = "" }) {
            // Search/filter field at the top of the dropdown
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search tags...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search tags") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
            )

            // Filtered tag list with checkboxes
            filteredTags.forEach { tag ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = tag in selectedTags,
                                onCheckedChange = { checked ->
                                    onTagsChanged(
                                        if (checked) selectedTags + tag else selectedTags - tag
                                    )
                                }
                            )
                            Text(tag)
                        }
                    },
                    onClick = {
                        onTagsChanged(
                            if (tag in selectedTags) selectedTags - tag else selectedTags + tag
                        )
                    }
                )
            }
        }
    }
}
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: parseTags correctness

*For any* input string, `parseTags()` shall produce a list where every element is non-empty, uppercase, and trimmed, the list contains no duplicates, and first-occurrence order from the input is preserved.

**Validates: Requirements 5.2, 5.3, 5.4, 5.5**

### Property 2: parseTags round-trip

*For any* valid list of non-empty uppercase tag strings, joining them with commas and then calling `parseTags()` shall produce a list containing exactly the same tags (as a set).

**Validates: Requirements 5.2, 5.4**

### Property 3: Tag list format invariant

*For any* database state, the tag list returned by `TagService` shall have "ALL" as the first element, and all subsequent elements shall be distinct, non-empty, uppercase, and sorted alphabetically.

**Validates: Requirements 2.4, 2.5, 9.3**

### Property 4: Filter identity

*For any* list of items, calling `filterItems` with selectedTag "ALL" and an empty search query shall return the original list unchanged.

**Validates: Requirement 7.1**

### Property 5: Filter correctness

*For any* list of items, selected tag, and search query: every item in the filtered result shall have its tags list containing the selected tag (when tag is not "ALL"), and its name or any of its tags containing the search query case-insensitively (when query is non-empty). Both conditions must hold simultaneously when both are active.

**Validates: Requirements 7.2, 7.3, 7.4, 8.1**

### Property 6: Filter invariants

*For any* list of items, selected tag, and search query: the filtered result shall be a subset of the original list, preserve the relative order of items from the original list, and leave the original list unmutated.

**Validates: Requirements 7.5, 7.6, 7.7**

### Property 7: DTO-to-domain mapper correctness

*For any* valid HennaDesignDto (or InvitationCardDto), mapping to the domain model shall produce a `tags` list equal to `parseTags(dto.tags)`, a `name` equal to `dto.name`, a `complexity` equal to `Complexity.fromString(dto.complexity)`, and the `tags` list shall contain no empty strings.

**Validates: Requirements 6.1, 6.2, 6.3, 6.5, 6.6**

### Property 8: Onboarding design field update isolation

*For any* list of DesignItems and any design field update event (UpdateDesignName, UpdateDesignComplexity, or UpdateDesignTags), only the matching design's targeted field shall change; all other designs in the list and all other fields of the matching design shall remain unchanged.

**Validates: Requirements 14.3, 14.4, 14.5, 14.6**

### Property 9: Onboarding validation completeness

*For any* list of DesignItems where at least one item is missing a non-empty name, a non-null complexity, at least one tag, a selected price, or an image, submission shall be rejected.

**Validates: Requirements 15.1, 15.2, 15.3, 15.4, 15.5**

## Error Handling

### Error Scenario 1: Tags Endpoint Failure

**Condition**: `/tags` endpoint returns an error or is unreachable
**Response**: Show items without the tag sidebar; display a subtle error indicator
**Recovery**: Retry button or pull-to-refresh reloads both tags and items

### Error Scenario 2: Empty Tag List

**Condition**: Backend returns an empty tag list (no items have tags yet)
**Response**: Show only "ALL" in the sidebar; display all items in the grid
**Recovery**: Tags will appear once items are tagged in the backend

### Error Scenario 3: Items Endpoint Failure

**Condition**: `/designs` or `/invitation-cards` endpoint fails
**Response**: Show error state with retry button (existing pattern)
**Recovery**: User taps retry; ViewModel re-fetches items

### Error Scenario 4: No Search Results

**Condition**: Search query + tag filter combination yields zero results
**Response**: Show an empty state composable with "No results found" message
**Recovery**: User clears search or selects a different tag

### Error Scenario 5: Onboarding Tag Fetch Failure

**Condition**: Available tags cannot be fetched during onboarding
**Response**: Show the tag multi-select dropdown in a disabled state with a "Tags unavailable" message
**Recovery**: Retry fetching tags; allow artist to proceed without tags and add them later

### Error Scenario 6: Onboarding Incomplete Design Submission

**Condition**: Artist taps "Continue" but a design is missing name, complexity, tags, price, or image
**Response**: Highlight the incomplete fields with validation error messages
**Recovery**: Artist fills in the missing fields and retries submission

## Testing Strategy

### Unit Testing Approach

- Test `parseTags()` with various inputs: empty string, single tag, multiple tags, tags with whitespace, duplicate tags
- Test `filterItems()` with combinations of tag selection and search queries
- Test ViewModel state transitions: loading → success, loading → error, tag selection, search query changes
- Test mapper functions with the new `tags` and `name` fields, and verify no `category` mapping exists
- Test `OnboardingViewModel` handles `UpdateDesignName`, `UpdateDesignComplexity`, `UpdateDesignTags` events correctly
- Test `DesignItem` default values and copy behavior with new fields
- Verify `getDesignsByCategory()` is removed and no longer callable

### Property-Based Testing Approach

**Property Test Library**: kotlin-test with custom generators (or Kotest property testing)

- **Filter subset property**: For any tag and query, `filterItems(items, tag, query).size <= items.size`
- **ALL tag identity**: `filterItems(items, "ALL", "") == items`
- **Tag membership**: For any item in `filterItems(items, tag, "")`, `tag in item.tags`
- **Search containment**: For any item in `filterItems(items, "ALL", query)`, `query.lowercase() in item.name.lowercase()` OR `item.tags.any { query.lowercase() in it.lowercase() }`
- **Parse-format roundtrip**: `parseTags(tags.joinToString(","))` contains all original non-empty tags
- **Onboarding design field isolation**: Updating one design's name/complexity/tags does not affect other designs in the list

### Integration Testing Approach

- Test the `/tags` endpoint returns correct distinct tags from seeded database
- Test that `/designs` response includes `tags` and `name` fields and does NOT include `category`
- Test that `/invitation-cards` response includes the new `tags` field
- Test end-to-end flow: fetch tags → select tag → verify filtered results
- Test onboarding flow: create design with name, complexity, tags, price, image → submit → verify backend receives all fields

## Performance Considerations

- Client-side filtering is used instead of server-side to avoid network round-trips on each tag/search change
- All items are fetched once and cached in the ViewModel; filtering operates on the cached list
- Search debouncing (300ms) prevents excessive recomposition during typing
- `LazyVerticalGrid` ensures only visible cards are composed
- Tag list is small (typically <20 items) so no pagination needed for the sidebar
- Images use AsyncImage with Coil for efficient loading and caching
- Removing category eliminates one field from database queries and network payloads, slightly reducing payload size

## Security Considerations

- Tags are stored as plain strings; no user-generated content injection risk since tags are admin-managed
- Search queries are used only for client-side filtering — no SQL injection vector
- API endpoints follow existing authentication/authorization patterns
- Onboarding tag selection is constrained to available tags fetched from the backend — artists cannot inject arbitrary tags

## Dependencies

- **Existing**: Ktor (HTTP client), Kotlinx Serialization, Coil (image loading), Koin (DI), Compose Multiplatform
- **Existing**: Spring Boot, Spring Data JPA, PostgreSQL
- **No new dependencies required** — the feature uses existing libraries and patterns
- **Removed**: `Category` enum and all associated imports/references
