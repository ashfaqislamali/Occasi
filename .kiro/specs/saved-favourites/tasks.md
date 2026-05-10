# Implementation Plan: Saved Favourites

## Overview

This plan implements a persistent favourites system across the Spring Boot backend and KMP Compose frontend. The backend provides REST endpoints for managing user favourites with JPA persistence. The frontend introduces a shared FavouritesViewModel with optimistic UI, offline caching via SQLDelight, and a dedicated Saved screen. Tasks are ordered so backend is built first, then frontend data layer, then ViewModel, then UI integration.

## Tasks

- [x] 1. Backend: Entity, Repository, and Service
  - [x] 1.1 Create ItemType enum and UserFavourite JPA entity
    - Create `model/ItemType.kt` enum with values ARTIST, DESIGN, CARD
    - Create `model/UserFavourite.kt` entity with id, userId, itemId, itemType, createdAt fields
    - Add unique constraint on (user_id, item_id, item_type)
    - _Requirements: 1.1, 1.2_

  - [x] 1.2 Create UserFavouriteRepository interface
    - Create `repository/UserFavouriteRepository.kt` extending JpaRepository
    - Add query methods: findByUserIdOrderByCreatedAtDesc, findByUserIdAndItemTypeOrderByCreatedAtDesc, findByUserIdAndItemIdAndItemType, deleteByUserIdAndItemIdAndItemType
    - _Requirements: 1.2, 2.1, 2.2, 2.3, 2.4_

  - [x] 1.3 Create FavouritesService with business logic
    - Create `service/FavouritesService.kt` with addFavourite, removeFavourite, getFavourites methods
    - Implement idempotent add (return existing if duplicate)
    - Implement JOIN logic in toResponse to return full item details (name, imageUrl, price)
    - Inject HennaArtistRepository, HennaDesignRepository, InvitationCardRepository for entity lookups
    - _Requirements: 1.3, 2.1, 2.2, 2.3, 2.4_

- [x] 2. Backend: Controller, DTOs, and Error Handling
  - [x] 2.1 Create FavouriteDtos (request and response)
    - Create `dto/FavouriteRequest.kt` with itemId (Long, NotNull) and itemType (String, NotBlank)
    - Create `dto/FavouriteItemResponse.kt` with itemId, itemType, createdAt, name, imageUrl, price
    - _Requirements: 2.1, 2.2, 2.3_

  - [x] 2.2 Create FavouritesController with REST endpoints
    - Create `controller/FavouritesController.kt` with @RequestMapping("/api/favourites")
    - Implement POST endpoint returning 201 with created favourite details
    - Implement DELETE endpoint with JSON body returning 204 No Content
    - Implement GET endpoint with optional item_type query parameter, returning sorted list
    - Extract authenticated userId from SecurityContext
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.7_

  - [x] 2.3 Create InvalidItemTypeException and register in GlobalExceptionHandler
    - Create `exception/InvalidItemTypeException.kt`
    - Add @ExceptionHandler in GlobalExceptionHandler returning 400 with INVALID_ITEM_TYPE code
    - _Requirements: 2.6_

  - [x] 2.4 Write property tests for backend FavouritesService
    - **Property 1: Add favourite is idempotent**
    - **Property 2: Add/Remove round-trip**
    - **Property 3: Favourites list sorted descending by created_at**
    - **Property 4: Type filter returns only matching items**
    - **Validates: Requirements 1.2, 1.3, 2.1, 2.2, 2.3, 2.4**

  - [x] 2.5 Write property tests for backend controller validation
    - **Property 5: Invalid item_type is rejected**
    - **Property 6: Delete non-existent favourite is idempotent**
    - **Validates: Requirements 2.6, 2.7**

- [x] 3. Checkpoint - Backend complete
  - Ensure all tests pass, ask the user if questions arise.

- [x] 4. Frontend: SQLDelight schema and local data source
  - [x] 4.1 Add Favourite table to SQLDelight schema
    - Add CREATE TABLE Favourite with item_id, item_type, created_at, synced, pending_action columns
    - Add named queries: insertFavourite, deleteFavourite, selectAll, selectByType, selectUnsynced, isLiked, updateSynced, deleteAllFavourites
    - Primary key on (item_id, item_type)
    - _Requirements: 8.1_

  - [x] 4.2 Create FavouritesLocalDataSource class
    - Create `data/local/FavouritesLocalDataSource.kt`
    - Implement isLiked, getAllFavourites, getFavouritesByType, getUnsynced, insertFavourite, deleteFavourite, markSynced, clearAll methods
    - Wire to OccasiCache database queries
    - _Requirements: 8.1, 8.2, 8.3, 8.5_

- [x] 5. Frontend: Domain and data layer
  - [x] 5.1 Create ItemType enum and DTOs in common module
    - Create `domain/model/ItemType.kt` enum with ARTIST, DESIGN, CARD
    - Create `data/remote/dto/FavouriteItemDto.kt` (Serializable)
    - Create `data/remote/dto/FavouriteRequestDto.kt` (Serializable)
    - _Requirements: 3.1, 3.2_

  - [x] 5.2 Add DELETE with body extension to ApiClient
    - Add `suspend inline fun <reified T> delete(endpoint: String, body: T)` method to ApiClient
    - Use HttpMethod.Delete with JSON body serialization
    - _Requirements: 2.2_

  - [x] 5.3 Create FavouritesRepository interface and implementation
    - Create `domain/repository/FavouritesRepository.kt` interface with fetchFavourites, addFavourite, removeFavourite
    - Create `data/repository/FavouritesRepositoryImpl.kt` using ApiClient for network calls
    - Handle ApiException mapping via ErrorMapper
    - _Requirements: 2.1, 2.2, 2.3, 3.4_

- [x] 6. Frontend: FavouritesViewModel
  - [x] 6.1 Create FavouritesViewModel with core state management
    - Create `presentation/favourites/FavouritesViewModel.kt`
    - Implement _favourites StateFlow (Set of Pair<ItemType, Long>)
    - Implement _count StateFlow<Int>
    - Implement _errorEvents SharedFlow<String>
    - Implement isLiked(itemType, itemId) function
    - Implement inFlight set for double-tap prevention
    - _Requirements: 3.1, 3.5, 4.5, 10.1_

  - [x] 6.2 Implement toggle with optimistic UI and revert-on-failure
    - Implement toggle(itemType, itemId) with immediate state flip
    - Write to local DB with synced=false before network call
    - On success: mark synced or delete local record
    - On failure: revert state, undo local change, emit error event
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

  - [x] 6.3 Implement loadFavourites and loadSavedItems
    - Implement loadFavourites() to fetch from backend and populate local state + DB
    - Implement loadSavedItems() to fetch full item details for Saved screen
    - Expose _savedItems StateFlow<List<FavouriteItemDto>>
    - _Requirements: 3.4, 6.1, 6.2_

  - [x] 6.4 Implement offline sync and clearOnLogout
    - Observe ConnectivityMonitor.isOnline StateFlow
    - On online transition: query unsynced records, sync each to backend
    - Handle sync failures (404 → remove local record, emit notification)
    - Implement clearOnLogout() to clear in-memory state, local DB, and cancel pending jobs
    - _Requirements: 8.4, 8.5, 8.6, 9.1, 9.2, 9.3_

  - [x] 6.5 Write property tests for FavouritesViewModel
    - **Property 7: isLiked matches set membership**
    - **Property 8: Toggle flips liked state exactly once**
    - **Property 9: Failed toggle reverts state**
    - **Property 10: Failed toggle emits error event**
    - **Property 11: In-flight guard prevents double toggle**
    - **Property 17: Count equals favourites set size**
    - **Validates: Requirements 3.1, 3.2, 4.1, 4.2, 4.3, 4.4, 4.5, 10.1**

- [x] 7. Checkpoint - ViewModel and data layer complete
  - Ensure all tests pass, ask the user if questions arise.

- [x] 8. Frontend: Koin DI registration
  - [x] 8.1 Register favourites dependencies in AppModule
    - Register FavouritesLocalDataSource as single
    - Register FavouritesRepositoryImpl binding FavouritesRepository
    - Register FavouritesViewModel as single (not viewModelOf) for shared instance
    - _Requirements: 3.3_

- [x] 9. Frontend: UI integration — rewire like buttons
  - [x] 9.1 Rewire HennaArtist card like button to FavouritesViewModel
    - Inject FavouritesViewModel via Koin
    - Replace local remember state with viewModel.isLiked(ARTIST, artistId)
    - Replace onClick with viewModel.toggle(ARTIST, artistId)
    - _Requirements: 5.1, 5.4, 5.5_

  - [x] 9.2 Rewire HennaDesign card like button to FavouritesViewModel
    - Inject FavouritesViewModel via Koin
    - Replace local remember state with viewModel.isLiked(DESIGN, designId)
    - Replace onClick with viewModel.toggle(DESIGN, designId)
    - _Requirements: 5.2, 5.4, 5.5_

  - [x] 9.3 Rewire InvitationCard card like button to FavouritesViewModel
    - Inject FavouritesViewModel via Koin
    - Replace local remember state with viewModel.isLiked(CARD, cardId)
    - Replace onClick with viewModel.toggle(CARD, cardId)
    - _Requirements: 5.3, 5.4, 5.5_

- [x] 10. Frontend: Saved screen and navigation
  - [x] 10.1 Add Screen.Saved to navigation sealed class
    - Add `data object Saved : Screen()` to Screens.kt
    - _Requirements: 6.6, 7.3_

  - [x] 10.2 Create SavedScreen composable
    - Create `presentation/favourites/SavedScreen.kt`
    - Observe viewModel.savedItems StateFlow
    - Group items by itemType with section headers ("Henna Artists", "Henna Designs", "Invitation Cards")
    - Sort within each section by created_at descending
    - Render each item as a card with image, name, price, and unlike button
    - Implement empty state: "No saved items yet" with browse prompt
    - Implement AnimatedVisibility for unlike removal animation
    - Handle navigation to detail screens on item tap
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

  - [x] 10.3 Update Profile menu to navigate to Saved screen
    - Replace "Coming Soon" placeholder with functional "Saved" menu item
    - Navigate to Screen.Saved on tap
    - Display favourites count badge when count > 0
    - _Requirements: 7.1, 7.2, 10.2, 10.3_

  - [x] 10.4 Wire Screen.Saved route in navigation host
    - Add composable destination for Screen.Saved in the navigation graph
    - Pass FavouritesViewModel and navigation callback
    - _Requirements: 6.6, 7.2_

  - [x] 10.5 Write property tests for Saved screen grouping and sorting
    - **Property 12: Favourites grouped by type and sorted within groups**
    - **Validates: Requirements 6.1, 6.2**

- [x] 11. Frontend: Login trigger and snackbar error display
  - [x] 11.1 Trigger loadFavourites on successful login
    - After successful authentication, call FavouritesViewModel.loadFavourites()
    - Handle fetch failure gracefully (log error, start with empty state)
    - _Requirements: 3.4_

  - [x] 11.2 Add snackbar error display for toggle failures
    - Collect FavouritesViewModel.errorEvents in a top-level composable
    - Display brief snackbar with error message
    - _Requirements: 4.4_

  - [x] 11.3 Call clearOnLogout from existing logout flow
    - In the existing LogoutUseCase or logout handler, call FavouritesViewModel.clearOnLogout()
    - _Requirements: 9.1, 9.2, 9.3_

- [x] 12. Write property tests for offline sync behaviour
  - [x] 12.1 Write property test for sync flag correctness
    - **Property 13: Sync flag correctness**
    - **Validates: Requirements 8.2, 8.3, 8.5**

  - [x] 12.2 Write property test for online transition syncs all
    - **Property 14: Online transition syncs all unsynced operations**
    - **Validates: Requirements 8.4**

  - [x] 12.3 Write property test for failed sync cleanup
    - **Property 15: Failed sync removes local record and notifies**
    - **Validates: Requirements 8.6**

  - [x] 12.4 Write property test for logout cleanup
    - **Property 16: Logout clears all favourites state**
    - **Validates: Requirements 9.1, 9.2**

- [x] 13. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- Unit tests validate specific examples and edge cases
- The FavouritesViewModel is registered as a Koin `single` (not `viewModelOf`) to share state across screens
- Backend uses existing Spring Security authentication — no new auth work needed
- Frontend reuses existing ConnectivityMonitor, ApiClient, and SQLDelight infrastructure

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1", "2.1", "5.1"] },
    { "id": 1, "tasks": ["1.2", "4.1"] },
    { "id": 2, "tasks": ["1.3", "4.2", "5.2"] },
    { "id": 3, "tasks": ["2.2", "2.3", "5.3"] },
    { "id": 4, "tasks": ["2.4", "2.5", "6.1"] },
    { "id": 5, "tasks": ["6.2"] },
    { "id": 6, "tasks": ["6.3"] },
    { "id": 7, "tasks": ["6.4", "6.5"] },
    { "id": 8, "tasks": ["8.1"] },
    { "id": 9, "tasks": ["9.1", "9.2", "9.3", "10.1"] },
    { "id": 10, "tasks": ["10.2", "10.3", "10.4"] },
    { "id": 11, "tasks": ["10.5", "11.1", "11.2", "11.3"] },
    { "id": 12, "tasks": ["12.1", "12.2", "12.3", "12.4"] }
  ]
}
```
