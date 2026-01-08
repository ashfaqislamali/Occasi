# Implementation Plan: Henna Designs API Integration

## Overview

This implementation integrates the backend Henna Designs API with the Occasi mobile app, following the existing clean architecture patterns. The plan covers backend API verification, data layer implementation, domain layer, presentation layer with the new All Designs Screen, and Home Screen updates.

## Tasks

- [x] 1. Verify Backend API and Create Data Layer
  - [x] 1.1 Verify the `/designs` endpoint returns expected data structure
    - Test the endpoint manually or via curl to confirm response format
    - Verify fields: id, imageUrl, price, complexity, category, likes, numberOfPeopleBooked
    - _Requirements: 1.1_

  - [x] 1.2 Create HennaDesignDto data class
    - Create `data/remote/dto/HennaDesignDto.kt`
    - Add @Serializable annotation for Ktor serialization
    - Map all backend fields: id, imageUrl, price, complexity, category, likes, numberOfPeopleBooked
    - _Requirements: 9.1_

  - [x] 1.3 Write property test for DTO serialization round-trip
    - **Property 1: DTO to Domain Mapping Round-Trip**
    - **Validates: Requirements 1.2, 9.2, 9.3**

- [x] 2. Create Domain Layer
  - [x] 2.1 Create Complexity and Category enums
    - Create `domain/model/Complexity.kt` with SIMPLE, MID, COMPLEX values
    - Create `domain/model/Category.kt` with BRIDAL, PARTY, FESTIVAL, TRADITIONAL, ARABIC, INDO_ARABIC values
    - Add fromString companion functions with default fallbacks
    - _Requirements: 9.4_

  - [x] 2.2 Create HennaDesign domain model
    - Create `domain/model/HennaDesign.kt`
    - Include: id, imageUrl, price, complexity (enum), category (enum), likes, bookingCount
    - _Requirements: 9.1, 9.2_

  - [x] 2.3 Create HennaDesignMapper
    - Create `data/mapper/HennaDesignMapper.kt`
    - Implement toDomain() extension function for HennaDesignDto
    - Handle null optional fields with default values (0 for likes/bookingCount)
    - _Requirements: 9.2, 9.4_

  - [x] 2.4 Write property test for null optional fields handling
    - **Property 10: Null Optional Fields Default Handling**
    - **Validates: Requirements 9.4**

- [x] 3. Create Repository Layer
  - [x] 3.1 Create HennaDesignRepository interface
    - Create `domain/repository/HennaDesignRepository.kt`
    - Define suspend fun getHennaDesigns(): Result<List<HennaDesign>>
    - _Requirements: 1.2, 1.3, 1.4_

  - [x] 3.2 Create HennaDesignRepositoryImpl
    - Create `data/repository/HennaDesignRepositoryImpl.kt`
    - Inject ApiClient
    - Implement getHennaDesigns() calling GET /designs
    - Return Result.success with mapped domain models on success
    - Return Result.failure with exception on error
    - _Requirements: 1.1, 1.2, 1.3, 1.4_

  - [x] 3.3 Write property test for repository success handling
    - **Property 2: Repository Success Handling**
    - **Validates: Requirements 1.4**

  - [x] 3.4 Write property test for repository error handling
    - **Property 3: Repository Error Handling**
    - **Validates: Requirements 1.3**

- [x] 4. Create Use Case and ViewModel
  - [x] 4.1 Create GetHennaDesignsUseCase
    - Create `domain/usecase/GetHennaDesignsUseCase.kt`
    - Inject HennaDesignRepository
    - Implement invoke() operator function
    - _Requirements: 1.4_

  - [x] 4.2 Create HennaDesignsUiState sealed class
    - Create `presentation/designs/HennaDesignsUiState.kt`
    - Define Loading, Success(designs), Error(message) states
    - _Requirements: 10.1_

  - [x] 4.3 Create DesignSection data class
    - Create `presentation/designs/DesignSection.kt`
    - Include title: String and designs: List<HennaDesign>
    - _Requirements: 4.4, 5.1, 6.1, 7.1_

  - [x] 4.4 Create HennaDesignsViewModel
    - Create `presentation/designs/HennaDesignsViewModel.kt`
    - Inject GetHennaDesignsUseCase
    - Expose uiState: StateFlow<HennaDesignsUiState>
    - Implement loadDesigns() with caching logic
    - Implement retry() function
    - Add getDesignsByComplexity(), getDesignsByCategory(), getDesignsByPriceRange() grouping functions
    - _Requirements: 2.1, 4.1, 10.1, 10.3, 10.4_

  - [x] 4.5 Write property test for complexity filtering
    - **Property 6: Complexity Filtering Produces Correct Subsets**
    - **Validates: Requirements 5.1, 5.2, 5.3**

  - [x] 4.6 Write property test for category filtering
    - **Property 7: Category Filtering Produces Correct Subsets**
    - **Validates: Requirements 6.1, 6.2, 6.3, 6.4**

  - [x] 4.7 Write property test for price range filtering
    - **Property 8: Price Range Filtering Produces Correct Subsets**
    - **Validates: Requirements 7.1, 7.2, 7.3**

  - [x] 4.8 Write property test for ViewModel data preservation during refresh
    - **Property 9: ViewModel Preserves Data During Refresh**
    - **Validates: Requirements 10.4**

- [x] 5. Checkpoint - Ensure data layer tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 6. Create UI Components
  - [x] 6.1 Create ShimmerDesignCard component
    - Create `presentation/components/ShimmerDesignCard.kt`
    - Implement left-to-right shimmer animation using infinite transition
    - Match design card layout with image placeholder, price placeholder, likes placeholder
    - Ensure animation runs at least one full cycle
    - _Requirements: 2.2, 4.2_

  - [x] 6.2 Create DesignCard component
    - Create `presentation/components/DesignCard.kt`
    - Display large AsyncImage for design image
    - Show complexity badge overlay (Simple/Mid/Complex)
    - Display price with ₹ symbol
    - Display likes count with heart icon
    - Add like button with toggle state
    - _Requirements: 2.6, 8.1, 8.2, 8.3, 8.4, 8.5_

  - [x] 6.3 Write property test for design card required fields
    - **Property 5: Design Card Displays Required Fields**
    - **Validates: Requirements 2.6, 8.2, 8.3, 8.5**

  - [x] 6.4 Create DesignSectionRow component
    - Create `presentation/components/DesignSectionRow.kt`
    - Display section header with title
    - Implement 2-row horizontally scrollable grid using LazyRow with chunked items
    - Both rows scroll together as a unit
    - _Requirements: 5.4, 6.5, 7.4_

- [x] 7. Create All Designs Screen
  - [x] 7.1 Add AllDesigns to Screen sealed class
    - Update `navigation/Screen.kt` to add AllDesigns object
    - _Requirements: 3.1_

  - [x] 7.2 Create AllDesignsScreen composable
    - Create `presentation/designs/AllDesignsScreen.kt`
    - Inject HennaDesignsViewModel via koinViewModel()
    - Implement pull-to-refresh using PullToRefreshBox
    - Handle Loading state with shimmer placeholders
    - Handle Success state with LazyColumn of DesignSectionRow components
    - Handle Error state with error message and retry button
    - Display sections: complexity, category, price range
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 5.1, 5.2, 5.3, 6.1, 6.2, 6.3, 6.4, 7.1, 7.2, 7.3, 10.5_

  - [x] 7.3 Add navigation route for AllDesignsScreen
    - Update `navigation/AppNavigation.kt` to add composable route
    - _Requirements: 3.1, 3.2_

- [x] 8. Update Home Screen
  - [x] 8.1 Integrate HennaDesignsViewModel into HomeScreen
    - Add HennaDesignsViewModel injection alongside existing HennaArtistsViewModel
    - Collect designsUiState from the ViewModel
    - _Requirements: 2.1_

  - [x] 8.2 Update Popular Designs section with real data
    - Replace hardcoded designs with data from designsUiState
    - Show ShimmerDesignCard during Loading state
    - Show up to 4 DesignCards on Success state
    - Show error with retry on Error state
    - Use larger design images for better visibility
    - _Requirements: 2.2, 2.3, 2.4, 2.5, 2.6_

  - [x] 8.3 Write property test for Home Screen max 4 designs
    - **Property 4: Home Screen Displays Maximum 4 Designs**
    - **Validates: Requirements 2.3**

  - [x] 8.4 Wire "Browse All Designs" button to navigate
    - Update onClick to call AppNavigator.navigateTo(Screen.AllDesigns)
    - _Requirements: 3.1_

- [x] 9. Update Dependency Injection
  - [x] 9.1 Register design components in AppModule
    - Add HennaDesignRepositoryImpl binding to HennaDesignRepository interface
    - Add GetHennaDesignsUseCase singleton
    - Add HennaDesignsViewModel to viewModelOf
    - _Requirements: 1.1, 2.1, 4.1_

- [x] 10. Final Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.
  - Verify Home Screen displays real designs from API
  - Verify All Designs Screen shows all sections correctly
  - Verify navigation between screens works

## Notes

- All tasks are required for comprehensive implementation
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- Follow existing code patterns from henna-artists-api-integration for consistency
