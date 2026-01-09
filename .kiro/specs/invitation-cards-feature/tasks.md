# Implementation Plan: Invitation Cards Feature

## Overview

This implementation plan covers both the backend API development (Spring Boot) and mobile app integration (Kotlin Multiplatform). The tasks are organized to build the backend first, then integrate with the mobile app, following the established patterns in the codebase.

## Tasks

- [x] 1. Backend: Create InvitationCard Entity and Repository
  - [x] 1.1 Create InvitationCard entity class with all fields (id, imageUrl, price, occasionCategory, priceRange, width, height, paperType, paperWeight, material, printQuality, name, description, isCustomizable, minOrderQuantity, numberOfOrders)
    - Create file at `application/src/main/kotlin/com/occasi/application/model/InvitationCard.kt`
    - Use JPA annotations matching existing HennaDesign pattern
    - _Requirements: 1.1, 1.2, 1.3_
  - [x] 1.2 Create InvitationCardRepository interface extending JpaRepository
    - Create file at `application/src/main/kotlin/com/occasi/application/repository/InvitationCardRepository.kt`
    - Add query methods: findByOccasionCategory, findByPriceRange
    - _Requirements: 2.1, 2.2_

- [x] 2. Backend: Create InvitationCard Service and Controller
  - [x] 2.1 Create InvitationCardService with business logic
    - Create file at `application/src/main/kotlin/com/occasi/application/service/InvitationCardService.kt`
    - Implement getAllCards, getCardById, getCardsByOccasion, getCardsByPriceRange methods
    - _Requirements: 2.1, 2.2, 2.3_
  - [x] 2.2 Create InvitationCardController with REST endpoints
    - Create file at `application/src/main/kotlin/com/occasi/application/controller/InvitationCardController.kt`
    - Implement GET /invitation-cards, GET /invitation-cards/{id}, GET /invitation-cards/occasion/{category}, GET /invitation-cards/price-range/{range}
    - _Requirements: 2.1, 2.2, 2.3, 2.4_

- [x] 3. Backend: Add Sample Data
  - [x] 3.1 Create data initialization for invitation cards
    - Add sample invitation cards covering all occasion categories and price ranges
    - Include variety of paper types, materials, and print qualities
    - _Requirements: 2.1, 2.2_

- [x] 4. Checkpoint - Backend API Ready
  - Verify all endpoints work correctly
  - Test API responses contain all required fields
  - Ensure error handling works properly

- [x] 5. Mobile: Update Domain Model
  - [x] 5.1 Update InvitationCard domain model with new fields and enums
    - Update file at `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/InvitationCard.kt`
    - Add OccasionCategory, PriceRange, PaperType, CardMaterial, PrintQuality enums
    - Add all new fields: width, height, paperType, paperWeight, material, printQuality, name, description, isCustomizable, minOrderQuantity, numberOfOrders
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7_
  - [x] 5.2 Write property test for InvitationCard serialization round-trip
    - **Property 1: Serialization Round-Trip**
    - **Validates: Requirements 1.1, 1.4**

- [x] 6. Mobile: Create Repository Layer
  - [x] 6.1 Create InvitationCardsRepository interface
    - Create file at `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/repository/InvitationCardsRepository.kt`
    - Define getInvitationCards() and getInvitationCardById(id) methods
    - _Requirements: 2.1, 2.5_
  - [x] 6.2 Create InvitationCardsApiService interface and implementation
    - Create files in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/`
    - Implement HTTP client calls to backend API
    - _Requirements: 2.1, 2.2, 2.5_
  - [x] 6.3 Create InvitationCardsRepositoryImpl with caching
    - Create file at `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/repository/InvitationCardsRepositoryImpl.kt`
    - Implement caching logic to minimize API calls
    - _Requirements: 2.5, 2.6_

- [x] 7. Mobile: Create ViewModel
  - [x] 7.1 Create InvitationCardsUiState sealed class
    - Create file at `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/invitation/InvitationCardsUiState.kt`
    - Define Loading, Success, Error states
    - _Requirements: 8.1, 8.2_
  - [x] 7.2 Create InvitationCardsViewModel
    - Create file at `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/invitation/InvitationCardsViewModel.kt`
    - Implement loadInvitationCards, setFilterMode, getCardsByPriceRange, getCardsByOccasion, retry methods
    - Add FilterMode enum and CardSection data class
    - _Requirements: 4.1, 5.1, 6.1, 6.2, 6.3, 6.4, 8.3, 8.4_
  - [x] 7.3 Write property test for grouping correctness
    - **Property 5: Grouping Correctness**
    - **Validates: Requirements 4.1, 5.1**

- [x] 8. Mobile: Create UI Components
  - [x] 8.1 Create InvitationCardItem composable component
    - Create file at `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/InvitationCardItem.kt`
    - Display card image with same dimensions as henna design cards
    - Show price badge (bottom-left) and occasion tag (top-right)
    - Include like/favorite button
    - _Requirements: 3.2, 3.3, 3.4, 7.2, 7.3_
  - [x] 8.2 Create ShimmerInvitationCard composable for loading state
    - Add to existing shimmer components file or create new
    - Match dimensions of InvitationCardItem
    - _Requirements: 3.6, 8.1_
  - [x] 8.3 Create FilterToggle composable component
    - Create segmented button for "By Price" / "By Occasion" selection
    - _Requirements: 6.1, 6.2_

- [x] 9. Mobile: Update Home Screen
  - [x] 9.1 Add InvitationCardsViewModel to HomeScreen
    - Inject ViewModel using Koin
    - Collect uiState as Compose state
    - _Requirements: 3.1_
  - [x] 9.2 Update Invitation Cards section in HomeScreen
    - Replace hardcoded data with ViewModel data
    - Display cards in two-row horizontally scrollable grid
    - Handle loading, success, and error states
    - _Requirements: 3.1, 3.5, 3.6, 3.7_
  - [x] 9.3 Connect "Browse All" button to InvitationCardsScreen
    - Update navigation to use AppNavigator.navigateTo(Screen.InvitationCards)
    - _Requirements: 3.5_

- [x] 10. Mobile: Update All Invitation Cards Screen
  - [x] 10.1 Update InvitationCardsScreen with ViewModel integration
    - Replace mock data loading with ViewModel
    - Add FilterToggle component at top
    - _Requirements: 4.1, 5.1, 6.1, 6.4_
  - [x] 10.2 Implement price categorization view
    - Group cards by price range when FilterMode is PRICE
    - Display each price range as horizontal scrollable section with two-row layout
    - _Requirements: 4.1, 4.2, 4.3, 4.4_
  - [x] 10.3 Implement occasion categorization view
    - Group cards by occasion when FilterMode is OCCASION
    - Display each occasion as horizontal scrollable section with two-row layout
    - _Requirements: 5.1, 5.2, 5.3, 5.4_
  - [x] 10.4 Add loading and error states
    - Show shimmer cards while loading
    - Show error message with retry button on failure
    - _Requirements: 8.1, 8.2, 8.3, 8.4_

- [x] 11. Mobile: Register Dependencies
  - [x] 11.1 Update Koin module with InvitationCards dependencies
    - Register InvitationCardsApiService, InvitationCardsRepository, InvitationCardsViewModel
    - _Requirements: 2.5_

- [x] 12. Checkpoint - Integration Complete
  - Ensure all tests pass
  - Verify home screen displays invitation cards correctly
  - Verify all cards screen works with both filter modes
  - Ask the user if questions arise

## Notes

- All tasks including property-based tests are required for comprehensive coverage
- Backend tasks (1-4) should be completed before mobile integration tasks (5-11)
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
