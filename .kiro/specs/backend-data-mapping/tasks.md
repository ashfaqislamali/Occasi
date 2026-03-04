# Implementation Plan: Backend Data Mapping for Detail Screens

## Overview

Replace all hardcoded data in the three detail screens (DesignDetailScreen, ArtistDetailScreen, InvitationCardDetailScreen) with real backend data. This involves adding backend endpoints for single-item fetch, extending repositories with cache-first getById methods, creating detail-specific ViewModels and use cases, updating navigation to carry item IDs, and rebinding all UI fields to backend data.

## Tasks

- [x] 1. Add backend single-item endpoints
  - [x] 1.1 Add GET /designs/{id} endpoint to HennaDesignController
    - Add `getDesignById(id)` method to `HennaDesignService`
    - Add `@GetMapping("/{id}")` to `HennaDesignController` returning `ResponseEntity<HennaDesign>`
    - Return 404 with descriptive message if ID not found
    - _Requirements: 5.1, 5.3, 5.4, 5.5_

  - [x] 1.2 Add GET /henna-artists/{id} endpoint to HennaArtistController
    - Add `getArtistById(id)` method to `HennaArtistService`
    - Add `@GetMapping("/{id}")` to `HennaArtistController` returning `ResponseEntity<HennaArtist>`
    - Return 404 with descriptive message if ID not found
    - _Requirements: 5.2, 5.3, 5.4, 5.5_

- [x] 2. Extend frontend repository interfaces and implementations with getById
  - [x] 2.1 Add `getHennaDesignById(id: Long)` to HennaDesignRepository interface and implement cache-first strategy in HennaDesignRepositoryImpl
    - Add in-memory cache (`cachedDesigns`) to `HennaDesignRepositoryImpl`, populated on `getHennaDesigns()`
    - Check cache first, fall back to `GET /designs/{id}` API call on miss
    - Map DTO to domain model, return `Result.success` or `Result.failure`
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

  - [x] 2.2 Add `getHennaArtistById(id: Long)` to HennaArtistRepository interface and implement cache-first strategy in HennaArtistRepositoryImpl
    - Add in-memory cache (`cachedArtists`) to `HennaArtistRepositoryImpl`, populated on `getHennaArtists()`
    - Check cache first, fall back to `GET /henna-artists/{id}` API call on miss
    - Map DTO to domain model, return `Result.success` or `Result.failure`
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

  - [ ]* 2.3 Write property test for cache-first repository fetch (HennaDesign)
    - **Property 2: Cache-First Consistency**
    - Verify that when an item exists in cache, `getById` returns it without network call and `item.id == requestedId`
    - **Validates: Requirements 4.1, 4.3**

- [x] 3. Create by-ID use cases
  - [x] 3.1 Create GetHennaDesignByIdUseCase
    - Single-responsibility use case: `suspend operator fun invoke(id: Long): Result<HennaDesign>`
    - Delegates to `HennaDesignRepository.getHennaDesignById(id)`
    - _Requirements: 4.1, 4.2_

  - [x] 3.2 Create GetHennaArtistByIdUseCase
    - Single-responsibility use case: `suspend operator fun invoke(id: Long): Result<HennaArtist>`
    - Delegates to `HennaArtistRepository.getHennaArtistById(id)`
    - _Requirements: 4.1, 4.2_

  - [x] 3.3 Create GetInvitationCardByIdUseCase
    - Single-responsibility use case: `suspend operator fun invoke(id: Long): Result<InvitationCard>`
    - Delegates to `InvitationCardsRepository.getInvitationCardById(id)`
    - _Requirements: 4.1, 4.2_

- [x] 4. Create Price and Count formatting utilities
  - [x] 4.1 Create `formatAsPrice()` and `formatAsCount()` extension functions
    - `Int.formatAsPrice()` → "₹ X,XXX" with Indian comma grouping
    - `Int.formatAsCount()` → "1.2k" for >= 1000, plain string otherwise
    - Place in a shared utility file (e.g., `common/FormatUtils.kt`)
    - _Requirements: 12.1, 12.2, 12.3, 12.4_

  - [ ]* 4.2 Write property test for Price Formatting
    - **Property 6: Price Formatting Consistency**
    - For any positive integer, `formatAsPrice()` produces a string starting with "₹ " and is deterministic
    - **Validates: Requirements 12.1, 12.2**

- [x] 5. Checkpoint - Backend and data layer
  - Ensure all tests pass, ask the user if questions arise.

- [x] 6. Update navigation to carry item IDs
  - [x] 6.1 Change Screen sealed class detail variants from `data object` to `data class` with ID parameters
    - `DesignDetailScreen(val designId: Long)`
    - `HennaArtistDetailScreen(val artistId: Long)`
    - `InvitationCardDetailScreen(val cardId: Long)`
    - Update all existing references in NavHost and list screens to pass the item ID on navigation
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5_

  - [ ]* 6.2 Write property test for Navigation ID Integrity
    - **Property 1: Navigation ID Integrity**
    - For any valid Long ID, the Screen data class preserves the exact ID through construction and access
    - **Validates: Requirements 1.4**

- [x] 7. Create detail UI state sealed interfaces
  - [x] 7.1 Create DesignDetailUiState, ArtistDetailUiState, and InvitationCardDetailUiState
    - Each with Loading, Success(item + related data), and Error(message) variants
    - `DesignDetailUiState.Success` includes `design`, `artistsForDesign`, `similarDesigns`
    - `ArtistDetailUiState.Success` includes `artist`, `artistDesigns`
    - `InvitationCardDetailUiState.Success` includes `card`, `similarCards`
    - _Requirements: 2.4, 2.5, 2.6_

- [x] 8. Implement DesignDetailViewModel
  - [x] 8.1 Create DesignDetailViewModel with loadDesignDetail logic
    - Accept `designId: Long` as constructor parameter
    - Expose `StateFlow<DesignDetailUiState>` starting as Loading
    - Fetch design via `GetHennaDesignByIdUseCase`, fetch artists and similar designs in parallel
    - Implement `retry()` method that resets to Loading and re-fetches
    - _Requirements: 2.1, 2.2, 2.3, 2.5, 3.2, 3.3, 13.1, 13.2_

  - [x] 8.2 Implement similar designs algorithm in DesignDetailViewModel
    - Filter designs sharing at least one tag with current design, exclude current design
    - Sort by number of shared tags descending, limit to 10
    - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5_

  - [ ]* 8.3 Write property test for Similar Items Exclusion (designs)
    - **Property 5: Similar Items Exclusion**
    - The similar designs list never contains the current design, and every item shares at least one tag
    - **Validates: Requirements 10.1, 10.2, 10.3**

  - [ ]* 8.4 Write property test for UI State Exhaustiveness (DesignDetail)
    - **Property 4: UI State Exhaustiveness**
    - The uiState is always exactly one of Loading, Success, or Error; Success contains non-null design with matching ID
    - **Validates: Requirements 2.4, 2.5**

- [x] 9. Implement ArtistDetailViewModel
  - [x] 9.1 Create ArtistDetailViewModel with loadArtistDetail logic
    - Accept `artistId: Long` as constructor parameter
    - Expose `StateFlow<ArtistDetailUiState>` starting as Loading
    - Fetch artist via `GetHennaArtistByIdUseCase`, include artist's designs
    - Implement `retry()` method
    - _Requirements: 2.1, 2.2, 2.3, 2.5, 3.2, 3.3_

- [x] 10. Implement InvitationCardDetailViewModel
  - [x] 10.1 Create InvitationCardDetailViewModel with loadCardDetail logic
    - Accept `cardId: Long` as constructor parameter
    - Expose `StateFlow<InvitationCardDetailUiState>` starting as Loading
    - Fetch card via `GetInvitationCardByIdUseCase`, compute similar cards by price range
    - Implement `retry()` method
    - _Requirements: 2.1, 2.2, 2.3, 2.5, 3.2, 3.3, 11.1, 11.2, 11.3_

  - [ ]* 10.2 Write property test for Similar Items Exclusion (invitation cards)
    - **Property 5: Similar Items Exclusion (cards)**
    - The similar cards list never contains the current card, and items share the same price range
    - **Validates: Requirements 11.1, 11.2, 11.3**

- [x] 11. Register new components in Koin DI module
  - [x] 11.1 Update AppModule.kt with new use cases and parameterized ViewModels
    - Register `GetHennaDesignByIdUseCase`, `GetHennaArtistByIdUseCase`, `GetInvitationCardByIdUseCase`
    - Register `DesignDetailViewModel`, `ArtistDetailViewModel`, `InvitationCardDetailViewModel` with parameterized factory
    - _Requirements: 2.1, 2.2_

- [x] 12. Checkpoint - ViewModels and DI wiring
  - Ensure all tests pass, ask the user if questions arise.

- [x] 13. Rebind DesignDetailScreen to ViewModel state
  - [x] 13.1 Replace all hardcoded values in DesignDetailScreen with backend data
    - Obtain `DesignDetailViewModel` via Koin with `designId` parameter
    - Collect `uiState` as state, render Loading/Success/Error branches
    - Replace hardcoded name, price, tags, complexity, likes, bookings, image with domain model fields
    - Use `AsyncImage` for cover image with placeholder fallback for blank URLs
    - Render artists list and similar designs from ViewModel state
    - Display retry button on Error state
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 7.8, 3.1, 13.1_

- [x] 14. Rebind ArtistDetailScreen to ViewModel state
  - [x] 14.1 Replace all hardcoded values in ArtistDetailScreen with backend data
    - Obtain `ArtistDetailViewModel` via Koin with `artistId` parameter
    - Collect `uiState` as state, render Loading/Success/Error branches
    - Replace hardcoded name, price, rating, reviews, stars, cover image, gallery with domain model fields
    - Use `AsyncImage` for cover image and gallery with placeholder fallback
    - Display retry button on Error state
    - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6, 8.7, 3.1_

- [x] 15. Rebind InvitationCardDetailScreen to ViewModel state
  - [x] 15.1 Replace all hardcoded values in InvitationCardDetailScreen with backend data
    - Obtain `InvitationCardDetailViewModel` via Koin with `cardId` parameter
    - Collect `uiState` as state, render Loading/Success/Error branches
    - Replace hardcoded name, price, orders, material, dimensions, print quality, customization, image with domain model fields
    - Use `AsyncImage` for cover image with placeholder fallback
    - Render similar cards from ViewModel state
    - Display retry button on Error state
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6, 9.7, 9.8, 9.9, 3.1_

- [x] 16. Wire list screens to pass item IDs on navigation
  - [x] 16.1 Update list screen onClick handlers to navigate with item IDs
    - Update `AllDesignsScreen` / `HomeScreen` design card clicks to use `Screen.DesignDetailScreen(designId = design.id)`
    - Update `HennaArtistsListScreen` artist card clicks to use `Screen.HennaArtistDetailScreen(artistId = artist.id)`
    - Update `InvitationCardsScreen` card clicks to use `Screen.InvitationCardDetailScreen(cardId = card.id)`
    - Update `NavHost` to extract IDs from Screen variants and pass to detail composables
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5_

- [x] 17. Final checkpoint - Full integration
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- The existing clean architecture (DTO → Mapper → Domain Model → Repository → UseCase → ViewModel → Screen) is extended, not replaced
- Kotlin is used throughout (Spring Boot backend + Kotlin Multiplatform frontend)
