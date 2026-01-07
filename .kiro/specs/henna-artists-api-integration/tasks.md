# Implementation Plan: Henna Artists API Integration

## Overview

This plan implements the integration of the backend Henna Artists API with the Occasi mobile app. Tasks follow clean architecture patterns and build incrementally from data layer to presentation layer.

## Tasks

- [x] 1. Create Data Layer Components
  - [x] 1.1 Create HennaArtistDto and HennaDesignDto
    - Create `data/remote/dto/HennaArtistDto.kt`
    - Add @Serializable annotations for Ktor JSON parsing
    - Include all backend fields: id, name, email, mobileNumber, cityName, location, rating, reviews, coverImage, startingPrice, designs
    - _Requirements: 4.1_

  - [x] 1.2 Create HennaArtistMapper
    - Create `data/mapper/HennaArtistMapper.kt`
    - Implement `HennaArtistDto.toDomain()` extension function
    - Map location field (not cityName) to domain model
    - Derive isPopular from rating >= 4 && reviews >= 100
    - Handle null coverImage with empty string default
    - _Requirements: 4.2, 4.4_

  - [x] 1.3 Write property test for DTO to Domain mapping
    - **Property 2: DTO to Domain Mapping Round-Trip**
    - Generate random valid DTOs, verify mapping preserves essential fields
    - **Validates: Requirements 4.2, 4.3**

- [x] 2. Create Domain Layer Components
  - [x] 2.1 Update HennaArtist domain model
    - Update `domain/model/HennaArtist.kt` (or create new file)
    - Add fields: id, name, location, rating, reviewCount, startingPrice, coverImage, isPopular
    - Ensure compatibility with existing MehndiDesigner if needed
    - _Requirements: 4.2_

  - [x] 2.2 Create HennaArtistRepository interface
    - Create `domain/repository/HennaArtistRepository.kt`
    - Define `suspend fun getHennaArtists(): Result<List<HennaArtist>>`
    - _Requirements: 1.1_

  - [x] 2.3 Create GetHennaArtistsUseCase
    - Create `domain/usecase/GetHennaArtistsUseCase.kt`
    - Implement invoke operator calling repository
    - _Requirements: 1.1_

- [x] 3. Implement Repository
  - [x] 3.1 Create HennaArtistRepositoryImpl
    - Create `data/repository/HennaArtistRepositoryImpl.kt`
    - Inject ApiClient via constructor
    - Implement getHennaArtists() calling GET /henna-artists
    - Return Result.success with mapped domain models
    - Return Result.failure on exceptions
    - _Requirements: 1.1, 1.2, 1.3, 1.4_

  - [x] 3.2 Write property test for Repository success handling
    - **Property 1: Repository Success Handling**
    - Verify repository returns Success with correct count of domain models
    - **Validates: Requirements 1.2, 1.4**

- [x] 4. Checkpoint - Verify Data Layer
  - Ensure all data layer components compile
  - Ensure mapper tests pass
  - Ask the user if questions arise

- [x] 5. Create Presentation Layer Components
  - [x] 5.1 Create HennaArtistsUiState
    - Create `presentation/henna/HennaArtistsUiState.kt`
    - Define sealed class with Loading, Success(artists), Error(message) states
    - _Requirements: 5.1_

  - [x] 5.2 Create HennaArtistsViewModel
    - Create `presentation/henna/HennaArtistsViewModel.kt`
    - Inject GetHennaArtistsUseCase
    - Expose StateFlow<HennaArtistsUiState>
    - Implement loadArtists() with cached data preservation
    - Implement retry() function
    - Load artists on init
    - _Requirements: 2.1, 3.1, 5.1, 5.3, 5.4_

  - [x] 5.3 Write property test for ViewModel data preservation
    - **Property 6: ViewModel Preserves Data During Refresh**
    - Verify cached data maintained until new data arrives
    - **Validates: Requirements 5.4**

- [x] 6. Create Shimmer Components
  - [x] 6.1 Create ShimmerArtistCard for Home Screen
    - Create `presentation/components/ShimmerArtistCard.kt`
    - Match ArtistCard layout with shimmer placeholders
    - Include image, name, location, rating, price placeholders
    - _Requirements: 2.2_

  - [x] 6.2 Create ShimmerFeaturedMehndiCard for Browse Screen
    - Add to shimmer components file
    - Match FeaturedMehndiCard layout with shimmer placeholders
    - Include full card image and bottom info bar placeholders
    - _Requirements: 3.2_

- [x] 7. Update Dependency Injection
  - [x] 7.1 Register new components in AppModule
    - Add HennaArtistRepositoryImpl binding to HennaArtistRepository
    - Add GetHennaArtistsUseCase singleton
    - Add HennaArtistsViewModel
    - _Requirements: 1.1, 2.1, 3.1_

- [x] 8. Checkpoint - Verify Presentation Setup
  - Ensure ViewModel compiles and DI is configured
  - Ensure shimmer components render correctly
  - Ask the user if questions arise

- [-] 9. Update Home Screen
  - [x] 9.1 Integrate ViewModel with HomeScreen
    - Inject HennaArtistsViewModel using koinViewModel()
    - Collect uiState as Compose state
    - _Requirements: 2.1_

  - [x] 9.2 Implement loading state with shimmer
    - Show 3 ShimmerArtistCard components while loading
    - _Requirements: 2.2_

  - [x] 9.3 Implement success state with real data
    - Display up to 3 artists from API response
    - Update ArtistCard to use location field
    - Pass correct data: name, location, rating, reviews, startingPrice
    - _Requirements: 2.3, 2.5_

  - [x] 9.4 Implement error state with retry
    - Show error message in artists section
    - Add retry button that calls viewModel.retry()
    - _Requirements: 2.4_

  - [x] 9.5 Write property test for Home Screen max 3 artists
    - **Property 3: Home Screen Displays Maximum 3 Artists**
    - Verify min(N, 3) artists displayed for any list size
    - **Validates: Requirements 2.3**

- [x] 10. Update Artists List Screen
  - [x] 10.1 Integrate ViewModel with HennaArtistsScreen
    - Inject shared HennaArtistsViewModel
    - Collect uiState as Compose state
    - _Requirements: 3.1_

  - [x] 10.2 Implement loading state with shimmer
    - Show multiple ShimmerFeaturedMehndiCard components while loading
    - _Requirements: 3.2_

  - [x] 10.3 Implement success state with all artists
    - Display all artists from API response
    - Update FeaturedMehndiCard to use HennaArtist model
    - _Requirements: 3.3_

  - [x] 10.4 Implement error state with retry
    - Show error message with retry button
    - _Requirements: 3.4_

  - [x] 10.5 Implement pull-to-refresh
    - Add SwipeRefresh or pullRefresh modifier
    - Call viewModel.loadArtists() on refresh
    - _Requirements: 3.5_

  - [x] 10.6 Write property test for Browse Screen displays all artists
    - **Property 4: Browse Screen Displays All Artists**
    - Verify all N artists displayed for any list size
    - **Validates: Requirements 3.3**

- [x] 11. Final Checkpoint
  - Ensure all tests pass
  - Verify Home Screen loads and displays artists from API
  - Verify Browse Screen loads and displays all artists
  - Verify shimmer loading states work correctly
  - Verify error states and retry functionality
  - Ask the user if questions arise

## Notes

- All tasks including property-based tests are required
- The implementation uses Kotlin Multiplatform Compose
- Property tests should use Kotest or similar PBT library
- Each task references specific requirements for traceability
