# Design Document: Saved Favourites

## Overview

This design adds a persistent favourites system spanning both the Spring Boot backend and the KMP Compose frontend. The system enables users to like/unlike HennaArtist, HennaDesign, and InvitationCard items with instant visual feedback, persistent server-side storage, offline local caching, and a dedicated Saved screen.

### Key Design Decisions

1. **Shared FavouritesViewModel via Koin `single`**: A single ViewModel instance is injected across all screens so that toggling a like on the home screen is immediately reflected on detail screens and the Saved screen. This replaces the current per-screen `remember { mutableStateOf }` pattern.

2. **Optimistic UI with revert-on-failure**: The toggle updates local state immediately. If the backend rejects the operation, the state reverts and a snackbar error is shown. An in-flight set prevents double-taps from causing race conditions.

3. **Separate SQLDelight `Favourite` table**: Favourites have different semantics from the generic `CacheEntry` table (they represent user intent, not cached API responses). A dedicated table with `synced` flag enables offline queuing and conflict resolution.

4. **Backend returns full item details on GET /api/favourites**: The response joins `UserFavourite` with the actual entity tables (HennaArtist, HennaDesign, InvitationCard) so the Saved screen can render cards without additional API calls. This avoids N+1 requests on the client.

5. **DELETE uses request body (not path param)**: Since favourites are identified by the composite key (item_id, item_type) rather than a surrogate ID, the DELETE endpoint accepts a JSON body matching the POST structure. This keeps the API symmetric and avoids encoding enums in URL paths.

6. **ConnectivityMonitor drives sync**: The existing `ConnectivityMonitor.isOnline` StateFlow triggers sync of unsynced operations when the device comes back online, reusing the established pattern from the caching spec.

7. **FavouritesViewModel loaded eagerly after login**: On successful authentication, the ViewModel fetches the full favourites list from the backend. This ensures like states are correct before the user navigates to any screen with cards.

## Architecture

### System Flow

```mermaid
sequenceDiagram
    participant UI as Card Composable
    participant VM as FavouritesViewModel
    participant DB as SQLDelight (Favourite)
    participant API as ApiClient
    participant BE as Spring Boot Backend

    UI->>VM: toggle(DESIGN, 42)
    VM->>VM: Check in-flight set
    VM->>VM: Optimistic state flip
    VM->>DB: Insert/Delete with synced=false
    VM->>API: POST/DELETE /api/favourites
    API->>BE: Authenticated request
    BE-->>API: 201/204
    API-->>VM: Success
    VM->>DB: Update synced=true
    Note over UI,VM: UI already shows new state

    alt Backend rejects
        API-->>VM: Error (4xx)
        VM->>VM: Revert optimistic state
        VM->>DB: Undo local change
        VM-->>UI: Emit error event (snackbar)
    end
```

### Offline Sync Flow

```mermaid
sequenceDiagram
    participant CM as ConnectivityMonitor
    participant VM as FavouritesViewModel
    participant DB as SQLDelight (Favourite)
    participant API as ApiClient

    CM->>VM: isOnline = true
    VM->>DB: Query all synced=false
    loop For each unsynced operation
        VM->>API: POST or DELETE /api/favourites
        alt Success
            API-->>VM: 201/204
            VM->>DB: Update synced=true
        else Failure (item gone)
            API-->>VM: 404/409
            VM->>DB: Remove local record
            VM-->>VM: Emit notification
        end
    end
```

### Saved Screen Data Flow

```mermaid
sequenceDiagram
    participant SS as SavedScreen
    participant VM as FavouritesViewModel
    participant API as ApiClient
    participant BE as Backend (JOIN query)

    SS->>VM: Observe favouritedItems StateFlow
    VM->>API: GET /api/favourites
    API->>BE: Authenticated request
    BE->>BE: JOIN UserFavourite with entity tables
    BE-->>API: List<FavouriteItemResponse>
    API-->>VM: Full item details
    VM-->>SS: Emit grouped items
```

## Components and Interfaces

### Backend Components

#### 1. ItemType Enum

```kotlin
// model/ItemType.kt
enum class ItemType {
    ARTIST, DESIGN, CARD
}
```

#### 2. UserFavourite Entity

```kotlin
// model/UserFavourite.kt
@Entity
@Table(
    name = "user_favourites",
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "item_id", "item_type"])]
)
data class UserFavourite(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @Column(name = "item_id", nullable = false)
    var itemId: Long,

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false)
    var itemType: ItemType,

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
)
```

#### 3. UserFavouriteRepository (Spring Data JPA)

```kotlin
// repository/UserFavouriteRepository.kt
interface UserFavouriteRepository : JpaRepository<UserFavourite, Long> {
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<UserFavourite>
    fun findByUserIdAndItemTypeOrderByCreatedAtDesc(userId: Long, itemType: ItemType): List<UserFavourite>
    fun findByUserIdAndItemIdAndItemType(userId: Long, itemId: Long, itemType: ItemType): UserFavourite?
    fun deleteByUserIdAndItemIdAndItemType(userId: Long, itemId: Long, itemType: ItemType)
}
```

#### 4. FavouritesService

```kotlin
// service/FavouritesService.kt
@Service
class FavouritesService(
    private val favouriteRepository: UserFavouriteRepository,
    private val hennaArtistRepository: HennaArtistRepository,
    private val hennaDesignRepository: HennaDesignRepository,
    private val invitationCardRepository: InvitationCardRepository
) {
    fun addFavourite(userId: Long, itemId: Long, itemType: ItemType): UserFavourite {
        val existing = favouriteRepository.findByUserIdAndItemIdAndItemType(userId, itemId, itemType)
        if (existing != null) return existing
        return favouriteRepository.save(UserFavourite(userId = userId, itemId = itemId, itemType = itemType))
    }

    @Transactional
    fun removeFavourite(userId: Long, itemId: Long, itemType: ItemType) {
        favouriteRepository.deleteByUserIdAndItemIdAndItemType(userId, itemId, itemType)
    }

    fun getFavourites(userId: Long, itemType: ItemType?): List<FavouriteItemResponse> {
        val favourites = if (itemType != null) {
            favouriteRepository.findByUserIdAndItemTypeOrderByCreatedAtDesc(userId, itemType)
        } else {
            favouriteRepository.findByUserIdOrderByCreatedAtDesc(userId)
        }
        return favourites.mapNotNull { fav -> toResponse(fav) }
    }

    private fun toResponse(fav: UserFavourite): FavouriteItemResponse? {
        return when (fav.itemType) {
            ItemType.ARTIST -> hennaArtistRepository.findById(fav.itemId).orElse(null)?.let {
                FavouriteItemResponse(
                    itemId = it.id!!, itemType = "ARTIST", createdAt = fav.createdAt.toString(),
                    name = it.name, imageUrl = it.coverImage, price = it.startingPrice
                )
            }
            ItemType.DESIGN -> hennaDesignRepository.findById(fav.itemId).orElse(null)?.let {
                FavouriteItemResponse(
                    itemId = it.id!!, itemType = "DESIGN", createdAt = fav.createdAt.toString(),
                    name = it.name, imageUrl = it.imageUrl, price = it.price
                )
            }
            ItemType.CARD -> invitationCardRepository.findById(fav.itemId).orElse(null)?.let {
                FavouriteItemResponse(
                    itemId = it.id!!, itemType = "CARD", createdAt = fav.createdAt.toString(),
                    name = it.name, imageUrl = it.imageUrl, price = it.price
                )
            }
        }
    }
}
```

#### 5. FavouritesController

```kotlin
// controller/FavouritesController.kt
@RestController
@RequestMapping("/api/favourites")
class FavouritesController(private val favouritesService: FavouritesService) {

    @PostMapping
    fun addFavourite(@Valid @RequestBody request: FavouriteRequest): ResponseEntity<FavouriteItemResponse> {
        val userId = getAuthenticatedUserId()
        val itemType = parseItemType(request.itemType)
        val favourite = favouritesService.addFavourite(userId, request.itemId, itemType)
        // Return 201 with the created favourite details
        return ResponseEntity.status(HttpStatus.CREATED).body(
            favouritesService.getFavourites(userId, itemType).first { it.itemId == request.itemId }
        )
    }

    @DeleteMapping
    fun removeFavourite(@Valid @RequestBody request: FavouriteRequest): ResponseEntity<Void> {
        val userId = getAuthenticatedUserId()
        val itemType = parseItemType(request.itemType)
        favouritesService.removeFavourite(userId, request.itemId, itemType)
        return ResponseEntity.noContent().build()
    }

    @GetMapping
    fun getFavourites(@RequestParam(required = false) item_type: String?): ResponseEntity<List<FavouriteItemResponse>> {
        val userId = getAuthenticatedUserId()
        val itemType = item_type?.let { parseItemType(it) }
        return ResponseEntity.ok(favouritesService.getFavourites(userId, itemType))
    }

    private fun getAuthenticatedUserId(): Long {
        val auth = SecurityContextHolder.getContext().authentication
        return auth.principal as Long
    }

    private fun parseItemType(value: String): ItemType {
        return try {
            ItemType.valueOf(value.uppercase())
        } catch (e: IllegalArgumentException) {
            throw InvalidItemTypeException(value)
        }
    }
}
```

#### 6. DTOs

```kotlin
// dto/FavouriteDtos.kt
data class FavouriteRequest(
    @field:NotNull val itemId: Long,
    @field:NotBlank val itemType: String
)

data class FavouriteItemResponse(
    val itemId: Long,
    val itemType: String,
    val createdAt: String,
    val name: String,
    val imageUrl: String,
    val price: Int
)
```

#### 7. SecurityConfig Update

Add `/api/favourites/**` to authenticated routes (already covered by `.anyRequest().authenticated()`).

### Frontend Components

#### 8. ItemType Enum (Common)

```kotlin
// domain/model/ItemType.kt
enum class ItemType {
    ARTIST, DESIGN, CARD
}
```

#### 9. SQLDelight Favourite Table

```sql
-- Added to OccasiCache.sq

CREATE TABLE Favourite (
    item_id INTEGER NOT NULL,
    item_type TEXT NOT NULL,
    created_at INTEGER NOT NULL,
    synced INTEGER NOT NULL DEFAULT 0,
    pending_action TEXT NOT NULL DEFAULT 'ADD',
    PRIMARY KEY (item_id, item_type)
);

insertFavourite:
INSERT OR REPLACE INTO Favourite (item_id, item_type, created_at, synced, pending_action)
VALUES (?, ?, ?, ?, ?);

deleteFavourite:
DELETE FROM Favourite WHERE item_id = ? AND item_type = ?;

selectAll:
SELECT * FROM Favourite WHERE pending_action != 'REMOVE' ORDER BY created_at DESC;

selectByType:
SELECT * FROM Favourite WHERE item_type = ? AND pending_action != 'REMOVE' ORDER BY created_at DESC;

selectUnsynced:
SELECT * FROM Favourite WHERE synced = 0;

isLiked:
SELECT COUNT(*) FROM Favourite WHERE item_id = ? AND item_type = ? AND pending_action != 'REMOVE';

updateSynced:
UPDATE Favourite SET synced = 1 WHERE item_id = ? AND item_type = ?;

deleteAllFavourites:
DELETE FROM Favourite;
```

#### 10. FavouritesRepository Interface

```kotlin
// domain/repository/FavouritesRepository.kt
interface FavouritesRepository {
    suspend fun fetchFavourites(): Result<List<FavouriteItemDto>>
    suspend fun addFavourite(itemId: Long, itemType: ItemType): Result<Unit>
    suspend fun removeFavourite(itemId: Long, itemType: ItemType): Result<Unit>
}
```

#### 11. FavouritesRepositoryImpl

```kotlin
// data/repository/FavouritesRepositoryImpl.kt
class FavouritesRepositoryImpl(
    private val apiClient: ApiClient,
    private val json: Json
) : FavouritesRepository {

    override suspend fun fetchFavourites(): Result<List<FavouriteItemDto>> {
        return try {
            val items: List<FavouriteItemDto> = apiClient.get("api/favourites")
            Result.success(items)
        } catch (e: ApiException) {
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addFavourite(itemId: Long, itemType: ItemType): Result<Unit> {
        return try {
            apiClient.post<FavouriteRequestDto, FavouriteItemDto>(
                "api/favourites",
                FavouriteRequestDto(itemId = itemId, itemType = itemType.name)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeFavourite(itemId: Long, itemType: ItemType): Result<Unit> {
        return try {
            apiClient.delete<FavouriteRequestDto>(
                "api/favourites",
                FavouriteRequestDto(itemId = itemId, itemType = itemType.name)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

#### 12. FavouritesLocalDataSource

```kotlin
// data/local/FavouritesLocalDataSource.kt
class FavouritesLocalDataSource(driverFactory: DatabaseDriverFactory) {

    private val database = OccasiCache(driverFactory.createDriver())
    private val queries = database.occasiCacheQueries

    fun isLiked(itemId: Long, itemType: ItemType): Boolean {
        return queries.isLiked(itemId, itemType.name).executeAsOne() > 0
    }

    fun getAllFavourites(): List<Favourite> {
        return queries.selectAll().executeAsList()
    }

    fun getFavouritesByType(itemType: ItemType): List<Favourite> {
        return queries.selectByType(itemType.name).executeAsList()
    }

    fun getUnsynced(): List<Favourite> {
        return queries.selectUnsynced().executeAsList()
    }

    fun insertFavourite(itemId: Long, itemType: ItemType, createdAt: Long, synced: Boolean, pendingAction: String = "ADD") {
        queries.insertFavourite(itemId, itemType.name, createdAt, if (synced) 1L else 0L, pendingAction)
    }

    fun deleteFavourite(itemId: Long, itemType: ItemType) {
        queries.deleteFavourite(itemId, itemType.name)
    }

    fun markSynced(itemId: Long, itemType: ItemType) {
        queries.updateSynced(itemId, itemType.name)
    }

    fun clearAll() {
        queries.deleteAllFavourites()
    }
}
```

#### 13. FavouritesViewModel

```kotlin
// presentation/favourites/FavouritesViewModel.kt
class FavouritesViewModel(
    private val repository: FavouritesRepository,
    private val localDataSource: FavouritesLocalDataSource,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    // Set of (ItemType, itemId) pairs currently liked
    private val _favourites = MutableStateFlow<Set<Pair<ItemType, Long>>>(emptySet())
    val favourites: StateFlow<Set<Pair<ItemType, Long>>> = _favourites.asStateFlow()

    // Total count
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    // Error events for snackbar
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents.asSharedFlow()

    // In-flight toggles to prevent double-tap
    private val inFlight = mutableSetOf<Pair<ItemType, Long>>()

    // Full item details for Saved screen
    private val _savedItems = MutableStateFlow<List<FavouriteItemDto>>(emptyList())
    val savedItems: StateFlow<List<FavouriteItemDto>> = _savedItems.asStateFlow()

    init {
        // Observe connectivity for sync
        viewModelScope.launch {
            connectivityMonitor.isOnline.collect { online ->
                if (online) syncUnsynced()
            }
        }
    }

    fun isLiked(itemType: ItemType, itemId: Long): Boolean {
        return _favourites.value.contains(itemType to itemId)
    }

    fun toggle(itemType: ItemType, itemId: Long) {
        val key = itemType to itemId
        if (key in inFlight) return

        inFlight.add(key)
        val wasLiked = _favourites.value.contains(key)

        // Optimistic update
        _favourites.value = if (wasLiked) _favourites.value - key else _favourites.value + key
        _count.value = _favourites.value.size

        viewModelScope.launch {
            val result = if (wasLiked) {
                localDataSource.insertFavourite(itemId, itemType, currentTimeMillis(), false, "REMOVE")
                repository.removeFavourite(itemId, itemType)
            } else {
                localDataSource.insertFavourite(itemId, itemType, currentTimeMillis(), false, "ADD")
                repository.addFavourite(itemId, itemType)
            }

            if (result.isSuccess) {
                if (wasLiked) {
                    localDataSource.deleteFavourite(itemId, itemType)
                } else {
                    localDataSource.markSynced(itemId, itemType)
                }
            } else {
                // Revert optimistic state
                _favourites.value = if (wasLiked) _favourites.value + key else _favourites.value - key
                _count.value = _favourites.value.size
                localDataSource.deleteFavourite(itemId, itemType) // undo local
                _errorEvents.emit(result.exceptionOrNull()?.message ?: "Failed to update favourite")
            }

            inFlight.remove(key)
        }
    }

    fun loadFavourites() { /* fetch from backend, populate local + state */ }
    fun loadSavedItems() { /* fetch full details for Saved screen */ }
    fun clearOnLogout() { /* clear state + local DB + cancel jobs */ }
    private suspend fun syncUnsynced() { /* sync pending operations */ }
}
```

#### 14. Koin DI Registration

```kotlin
// di/FavouritesModule.kt (added to appModule)
single { FavouritesLocalDataSource(get()) }
singleOf(::FavouritesRepositoryImpl) bind FavouritesRepository::class
single { FavouritesViewModel(get(), get(), get()) }  // single instance, not viewModelOf
```

#### 15. ApiClient DELETE Extension

```kotlin
// Added to ApiClient.kt
suspend inline fun <reified T> delete(endpoint: String, body: T): Unit {
    val response = client.request("$BASE_URL/$endpoint") {
        method = HttpMethod.Delete
        contentType(ContentType.Application.Json)
        setBody(body)
    }
    checkResponse(response)
}
```

#### 16. SavedScreen Composable

```kotlin
// presentation/favourites/SavedScreen.kt
@Composable
fun SavedScreen(viewModel: FavouritesViewModel) {
    // Observes viewModel.savedItems
    // Groups by itemType with section headers
    // Each item renders as a card (reuses existing card composables)
    // Tap navigates to detail screen
    // Unlike removes with animation (AnimatedVisibility)
    // Empty state: "No saved items yet" + browse prompt
}
```

#### 17. Screen.Saved Navigation Route

```kotlin
// Added to Screens.kt
data object Saved : Screen()
```

## Data Models

### Backend

#### UserFavourite Table (H2/PostgreSQL)

| Column | Type | Constraints |
|--------|------|-------------|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | NOT NULL, FK → users.id |
| `item_id` | BIGINT | NOT NULL |
| `item_type` | VARCHAR | NOT NULL (ARTIST, DESIGN, CARD) |
| `created_at` | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**Unique constraint**: `(user_id, item_id, item_type)`

#### FavouriteItemResponse (API Response)

```json
{
  "itemId": 42,
  "itemType": "DESIGN",
  "createdAt": "2024-01-15T10:30:00",
  "name": "Bridal Mehndi",
  "imageUrl": "https://...",
  "price": 2500
}
```

### Frontend

#### Favourite Table (SQLDelight)

| Column | Type | Description |
|--------|------|-------------|
| `item_id` | INTEGER | Item identifier |
| `item_type` | TEXT | ARTIST, DESIGN, or CARD |
| `created_at` | INTEGER | Unix timestamp millis when liked |
| `synced` | INTEGER | 0 = pending sync, 1 = confirmed by backend |
| `pending_action` | TEXT | ADD or REMOVE (for offline queue) |

**Primary key**: `(item_id, item_type)`

#### FavouriteItemDto (Ktor Response Model)

```kotlin
@Serializable
data class FavouriteItemDto(
    val itemId: Long,
    val itemType: String,
    val createdAt: String,
    val name: String,
    val imageUrl: String,
    val price: Int
)
```

#### FavouriteRequestDto

```kotlin
@Serializable
data class FavouriteRequestDto(
    val itemId: Long,
    val itemType: String
)
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Add favourite is idempotent

*For any* valid user ID, item ID, and item type, calling `addFavourite` twice with the same parameters SHALL result in exactly one `UserFavourite` record in the database, and both calls SHALL return the same record.

**Validates: Requirements 1.2, 1.3**

### Property 2: Add/Remove round-trip

*For any* valid user ID, item ID, and item type, adding a favourite and then removing it SHALL result in the favourite no longer existing — `getFavourites` SHALL not include the item, and `isLiked` SHALL return false.

**Validates: Requirements 2.1, 2.2**

### Property 3: Favourites list sorted descending by created_at

*For any* user with multiple favourites created at different times, `getFavourites` SHALL return items where each item's `created_at` is greater than or equal to the next item's `created_at` (descending order).

**Validates: Requirements 2.3**

### Property 4: Type filter returns only matching items

*For any* user with favourites of mixed item types, calling `getFavourites` with an `item_type` filter SHALL return only items whose `itemType` matches the filter, and SHALL return all items of that type.

**Validates: Requirements 2.4**

### Property 5: Invalid item_type is rejected

*For any* string that is not one of "ARTIST", "DESIGN", or "CARD" (case-insensitive), a POST to `/api/favourites` with that string as `item_type` SHALL return HTTP 400 Bad Request.

**Validates: Requirements 2.6**

### Property 6: Delete non-existent favourite is idempotent

*For any* valid item ID and item type that the user has NOT favourited, a DELETE request SHALL return HTTP 204 No Content without error, and the user's favourites list SHALL remain unchanged.

**Validates: Requirements 2.7**

### Property 7: isLiked matches set membership

*For any* set of favourited items and any query (itemType, itemId), `isLiked(itemType, itemId)` SHALL return `true` if and only if the item is in the current favourites set.

**Validates: Requirements 3.1**

### Property 8: Toggle flips liked state exactly once

*For any* item (itemType, itemId), calling `toggle` SHALL immediately flip the `isLiked` state to the opposite value. When the backend confirms success, the state SHALL remain at the new value without any intermediate changes.

**Validates: Requirements 3.2, 4.1, 4.2**

### Property 9: Failed toggle reverts state

*For any* item (itemType, itemId) with initial liked state S, if `toggle` is called and the backend returns an error, the `isLiked` state SHALL revert to S.

**Validates: Requirements 4.3**

### Property 10: Failed toggle emits error event

*For any* toggle operation that fails due to a backend error, the `errorEvents` SharedFlow SHALL emit exactly one error message string that is non-empty.

**Validates: Requirements 4.4**

### Property 11: In-flight guard prevents double toggle

*For any* item (itemType, itemId) with a toggle operation currently in-flight, calling `toggle` again for the same item SHALL be a no-op — the liked state SHALL not change, and no additional network request SHALL be made.

**Validates: Requirements 4.5**

### Property 12: Favourites grouped by type and sorted within groups

*For any* list of favourite items with mixed types and timestamps, grouping by `itemType` SHALL produce sections for each present type, and within each section items SHALL be sorted by `created_at` descending.

**Validates: Requirements 6.1, 6.2**

### Property 13: Sync flag correctness

*For any* favourite toggled while online with backend confirmation, the local record SHALL have `synced = true`. *For any* favourite toggled while offline, the local record SHALL have `synced = false`. After successful sync on reconnection, the record SHALL have `synced = true`.

**Validates: Requirements 8.2, 8.3, 8.5**

### Property 14: Online transition syncs all unsynced operations

*For any* set of N unsynced local favourite operations (synced = false), when the device transitions from offline to online, the ViewModel SHALL attempt to sync all N operations to the backend.

**Validates: Requirements 8.4**

### Property 15: Failed sync removes local record and notifies

*For any* unsynced favourite operation where the backend sync fails (e.g., 404 item not found), the local record SHALL be removed from the database, and a notification event SHALL be emitted.

**Validates: Requirements 8.6**

### Property 16: Logout clears all favourites state

*For any* non-empty set of favourites (both in-memory and in the local database), calling `clearOnLogout` SHALL result in an empty in-memory favourites set (size = 0) AND zero records in the Favourite table.

**Validates: Requirements 9.1, 9.2**

### Property 17: Count equals favourites set size

*For any* sequence of toggle operations, the `count` StateFlow value SHALL always equal the size of the current `favourites` set.

**Validates: Requirements 10.1**

## Error Handling

### Backend Error Handling

| Scenario | HTTP Status | Error Code | Message |
|----------|-------------|------------|---------|
| Unauthenticated request | 401 | — | Handled by Spring Security `HttpStatusEntryPoint` |
| Invalid item_type in POST/DELETE | 400 | INVALID_ITEM_TYPE | "Invalid item type: '{value}'. Must be ARTIST, DESIGN, or CARD" |
| Duplicate favourite (POST) | 201 | — | Returns existing record (idempotent, not an error) |
| Delete non-existent favourite | 204 | — | No body (idempotent) |
| Item referenced by favourite no longer exists | — | — | `toResponse` returns null, item is filtered from GET response |
| Internal server error | 500 | INTERNAL_ERROR | Generic error via `GlobalExceptionHandler` |

#### InvalidItemTypeException

```kotlin
// exception/FavouriteExceptions.kt
class InvalidItemTypeException(value: String) : RuntimeException(
    "Invalid item type: '$value'. Must be ARTIST, DESIGN, or CARD"
)
```

Handled in `GlobalExceptionHandler`:
```kotlin
@ExceptionHandler(InvalidItemTypeException::class)
fun handleInvalidItemType(ex: InvalidItemTypeException): ResponseEntity<ErrorResponse> {
    return ResponseEntity.badRequest().body(
        ErrorResponse(code = "INVALID_ITEM_TYPE", error = ex.message ?: "Invalid item type")
    )
}
```

### Frontend Error Handling

| Scenario | Behavior |
|----------|----------|
| Toggle fails (network error) | Revert optimistic state, emit error to snackbar: "Couldn't update favourite. Please try again." |
| Toggle fails (401 Unauthorized) | ApiClient interceptor handles token refresh; if refresh fails, propagate auth error |
| Toggle fails (400 Bad Request) | Revert state, emit error: "Invalid request" (shouldn't happen with enum-based ItemType) |
| Fetch favourites fails on login | Log error, start with empty state, retry on next screen visit |
| Sync fails for specific item (404) | Remove local record, emit: "An item you saved is no longer available" |
| Sync fails (network error) | Retain unsynced records, retry on next connectivity change |
| SQLDelight DB error | Catch exception, log to Crashlytics, fall back to network-only mode |

### Error State Recovery

The system is designed to be self-healing:
- **Optimistic revert**: Any failed toggle automatically restores the previous state
- **Sync retry**: Unsynced operations are retried every time connectivity changes to online
- **Stale removal**: Items that no longer exist on the backend are cleaned up during sync
- **Login refresh**: Full state is re-fetched from backend on every login, correcting any drift

## Testing Strategy

### Property-Based Testing

**Library**: Kotest with `kotest-property` module (supports Kotlin Multiplatform).

Each property test runs a minimum of **100 iterations** with randomly generated inputs.

Each test is tagged with a comment referencing the design property:
```
// Feature: saved-favourites, Property {N}: {property_text}
```

**Property tests to implement (one test per property):**

1. **Add favourite idempotence** (Property 1): Generate random `(userId, itemId, itemType)` tuples. Call `addFavourite` twice. Assert only one record exists and both return values are equal.

2. **Add/Remove round-trip** (Property 2): Generate random favourites. Add them, then remove them. Assert `getFavourites` no longer contains the item.

3. **Descending sort order** (Property 3): Generate N random favourites with distinct `createdAt` values. Fetch all. Assert each consecutive pair satisfies `list[i].createdAt >= list[i+1].createdAt`.

4. **Type filter correctness** (Property 4): Generate favourites with random types. Filter by a random type. Assert all results match the filter AND no matching items are missing.

5. **Invalid item_type rejection** (Property 5): Generate random strings excluding "ARTIST", "DESIGN", "CARD". POST with each. Assert 400 response.

6. **Delete non-existent idempotence** (Property 6): Generate random `(itemId, itemType)` not in the DB. DELETE. Assert 204 and favourites list unchanged.

7. **isLiked membership** (Property 7): Generate a random set of `(ItemType, Long)` pairs as the favourites set. Query random items (some in set, some not). Assert `isLiked` returns correct boolean.

8. **Toggle flips state** (Property 8): Generate random items with random initial states. Toggle each. Assert state is flipped. Simulate backend success. Assert state remains.

9. **Failed toggle reverts** (Property 9): Generate random items. Toggle with mock failure. Assert state equals original.

10. **Failed toggle emits error** (Property 10): Generate random items. Toggle with mock failure. Assert exactly one error event emitted with non-empty message.

11. **In-flight guard** (Property 11): Generate random items. Start toggle (delay mock response). Attempt second toggle. Assert state doesn't change again and only one network call is made.

12. **Grouping and sorting** (Property 12): Generate random `FavouriteItemDto` lists with mixed types and timestamps. Apply grouping logic. Assert correct sections and descending sort within each.

13. **Sync flag correctness** (Property 13): Generate random toggles. Execute online (mock success) → assert synced=true. Execute offline → assert synced=false. Simulate reconnect + sync → assert synced=true.

14. **Online transition syncs all** (Property 14): Generate N unsynced records. Simulate online transition. Assert N sync API calls are made.

15. **Failed sync cleanup** (Property 15): Generate unsynced records. Simulate sync failure (404). Assert records removed from DB and notification emitted.

16. **Logout cleanup** (Property 16): Generate random favourites in memory and DB. Call `clearOnLogout`. Assert empty set and zero DB records.

17. **Count consistency** (Property 17): Generate random sequences of toggle operations. After each operation, assert `count.value == favourites.value.size`.

### Unit Tests (Example-Based)

- Unauthenticated request returns 401
- Profile menu "Saved" item navigates to Screen.Saved
- Empty state shown when no favourites
- Badge shown when count > 0, hidden when count = 0
- Correct detail screen navigation for each item type
- Logout cancels pending sync coroutines

### Integration Tests

- End-to-end: login → add favourite → fetch favourites → verify item present
- End-to-end: add favourite → logout → login → verify favourites restored from backend
- Offline scenario: toggle offline → come online → verify synced to backend

### Test Dependencies

```toml
# Backend (build.gradle.kts)
testImplementation("io.kotest:kotest-runner-junit5:5.8.0")
testImplementation("io.kotest:kotest-property:5.8.0")
testImplementation("io.kotest:kotest-assertions-core:5.8.0")

# Frontend (composeApp/build.gradle.kts - commonTest)
implementation("io.kotest:kotest-property:5.8.0")
implementation("io.kotest:kotest-assertions-core:5.8.0")
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
```
