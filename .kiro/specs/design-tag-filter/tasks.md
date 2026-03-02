# Implementation Plan: Design Tag Filter

## Overview

Replace category-based classification with a flexible tag-based filtering system across both Mehndi Designs and Invitation Cards screens. Update backend entities with tags, create a `/tags` endpoint, build reusable UI components (SearchBar, TagSidebar, grid cards, TagMultiSelectDropdown), redesign list screens with sidebar + grid layout, and update the onboarding flow for tag-aware design uploads. Remove the `Category` enum and all category references entirely.

## Tasks

- [x] 1. Backend: Update entities and create tag infrastructure
  - [x] 1.1 Update HennaDesign entity — remove `category` field, add `tags` (comma-separated String) and `name` (String) fields
    - Modify `application/src/main/kotlin/com/occasi/application/model/HennaDesign.kt`
    - Add validation for non-empty `name`, valid `complexity`, and non-empty trimmed tags
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.6, 1.7, 1.8_

  - [x] 1.2 Update InvitationCard entity — add `tags` field (comma-separated String)
    - Modify `application/src/main/kotlin/com/occasi/application/model/InvitationCard.kt`
    - _Requirements: 1.5_

  - [x] 1.3 Create TagService with `getDesignTags()`, `getInvitationCardTags()`, and `getAllTags()` methods
    - Create `application/src/main/kotlin/com/occasi/application/service/TagService.kt`
    - Parse comma-separated tags from all records, deduplicate, sort alphabetically, prepend "ALL"
    - Return `["ALL"]` when no items exist
    - _Requirements: 2.4, 2.5, 2.6, 2.7_

  - [x] 1.4 Create TagController with GET `/tags` endpoint accepting optional `?type=` query parameter
    - Create `application/src/main/kotlin/com/occasi/application/controller/TagController.kt`
    - Route `type=design` to `getDesignTags()`, `type=invitation` to `getInvitationCardTags()`, no param to `getAllTags()`
    - _Requirements: 2.1, 2.2, 2.3_

  - [x] 1.5 Update HennaDesignService — remove any category-based query methods
    - Modify `application/src/main/kotlin/com/occasi/application/service/HennaDesignService.kt`
    - _Requirements: 3.2, 3.5_

  - [x] 1.6 Update DataSeeder to seed designs and invitation cards with `tags` and `name` fields (no `category`)
    - Modify `application/src/main/kotlin/com/occasi/application/config/DataSeeder.kt`
    - _Requirements: 1.1, 1.2, 1.4, 1.5_

- [x] 2. Checkpoint — Backend compilation and verification
  - Ensure all backend code compiles, ask the user if questions arise.

- [x] 3. Frontend: Remove Category and update domain models
  - [x] 3.1 Delete the `Category` enum file and remove all imports referencing it
    - Delete `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/Category.kt`
    - Remove all `Category` imports across the codebase
    - _Requirements: 3.1, 3.6_

  - [x] 3.2 Update HennaDesign domain model — remove `category`, add `tags: List<String>` and `name: String`
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/HennaDesign.kt`
    - _Requirements: 3.4, 4.1, 4.2, 4.3_

  - [x] 3.3 Update InvitationCard domain model — add `tags: List<String>`
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/InvitationCard.kt`
    - _Requirements: 4.4_

  - [x] 3.4 Create `parseTags()` extension function on String
    - Create in a shared utility file (e.g., `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/common/TagUtils.kt`)
    - Split by comma, trim, uppercase, filter empty, distinct, preserve first-occurrence order
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5_

  - [ ]* 3.5 Write property tests for parseTags()
    - **Property 1: parseTags correctness** — every element is non-empty, uppercase, trimmed; no duplicates; first-occurrence order preserved
    - **Property 2: parseTags round-trip** — joining valid tags with commas then parsing produces the same set
    - **Validates: Requirements 5.2, 5.3, 5.4, 5.5**

  - [x] 3.6 Update HennaDesignDto — remove `category`, add `tags: String` and `name: String`
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/HennaDesignDto.kt`
    - _Requirements: 3.3, 4.5_

  - [x] 3.7 Update InvitationCardDto — add `tags: String`
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/InvitationCardDto.kt`
    - _Requirements: 4.6_

  - [x] 3.8 Update HennaDesignMapper — use `parseTags()` for tags, map `name` directly, map `complexity` via `Complexity.fromString()`, remove category mapping
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/HennaDesignMapper.kt`
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.6_

  - [x] 3.9 Update InvitationCardMapper — use `parseTags()` for tags
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/InvitationCardMapper.kt`
    - _Requirements: 6.5, 6.6_

- [x] 4. Checkpoint — Frontend models compile and category fully removed
  - Ensure all frontend code compiles with no references to `Category`, ask the user if questions arise.

- [x] 5. Frontend: Create reusable UI components
  - [x] 5.1 Create SearchBar composable
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/SearchBar.kt`
    - Text input with search icon, placeholder, clear button when non-empty
    - Use app color scheme (primary = 0xFF962D37, surfaceVariant = 0xFFF4DDDD)
    - _Requirements: 8.4, 8.5_

  - [x] 5.2 Create TagSidebar composable
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/TagSidebar.kt`
    - Vertical LazyColumn of tag chips, highlight selected tag with primary color, "ALL" always first
    - _Requirements: 9.1, 9.2, 9.3, 9.5, 9.6_

  - [x] 5.3 Create DesignGridCard composable
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/DesignGridCard.kt`
    - AsyncImage, price badge, design name, tag chips, toggleable favorite icon
    - _Requirements: 10.2, 10.3, 10.4, 10.5, 10.6_

  - [x] 5.4 Create InvitationGridCard composable
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/InvitationGridCard.kt`
    - AsyncImage, price badge, card name, tag chips, toggleable favorite icon
    - _Requirements: 11.2, 11.3, 11.4, 11.5, 11.6_

  - [x] 5.5 Create TagMultiSelectDropdown composable
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/components/TagMultiSelectDropdown.kt`
    - Trigger button with selected count, expandable dropdown with search field + checkbox list
    - Selected tags shown as removable chips below trigger when collapsed
    - Filter tags in real-time by search query (case-insensitive), clear search on dismiss
    - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5, 13.6, 13.7, 13.8_

- [x] 6. Frontend: Update ViewModels with tag filtering logic
  - [x] 6.1 Create a shared `filterItems()` utility function
    - Create in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/common/TagUtils.kt` (same file as parseTags)
    - Generic function filtering by selectedTag and searchQuery (matches name OR any tag, case-insensitive)
    - When selectedTag is "ALL" and query is empty, return all items unchanged
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7_

  - [ ]* 6.2 Write property tests for filterItems()
    - **Property 4: Filter identity** — selectedTag "ALL" + empty query returns original list
    - **Property 5: Filter correctness** — every result item matches tag and/or query conditions
    - **Property 6: Filter invariants** — result is subset, preserves order, no mutation
    - **Validates: Requirements 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 8.1**

  - [x] 6.3 Update HennaDesignsViewModel — remove `getDesignsByCategory()`, add `_selectedTag`, `_searchQuery` StateFlows, expose `filteredDesigns` via `combine`, add `onTagSelected()` and `onSearchQueryChanged()` with 300ms debounce, fetch tags in parallel with designs
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/designs/HennaDesignsViewModel.kt`
    - Update `HennaDesignsUiState` to include tags, selectedTag, searchQuery, isLoadingTags
    - _Requirements: 3.5, 8.1, 8.2, 8.3, 16.1, 16.2, 16.3, 16.4, 16.5_

  - [x] 6.4 Update InvitationCardsViewModel — add `_selectedTag`, `_searchQuery` StateFlows, expose `filteredCards` via `combine`, add `onTagSelected()` and `onSearchQueryChanged()` with 300ms debounce, fetch tags in parallel with cards
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/invitation/InvitationCardsViewModel.kt`
    - Update `InvitationCardsUiState` to include tags, selectedTag, searchQuery, isLoadingTags
    - _Requirements: 8.1, 8.2, 8.3, 16.1, 16.2, 16.3, 16.4, 16.5_

  - [x] 6.5 Add error handling to both ViewModels — handle tag fetch failure (show items without sidebar), empty tag list (show only "ALL"), items fetch failure (error state with retry), zero results (empty state message)
    - _Requirements: 17.1, 17.2, 17.3, 17.4_

  - [x] 6.6 Wire tag fetching into ApiClient and repositories — add `getTags(type: String?)` API call and repository methods
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/ApiClient.kt` (or create a tags API service)
    - Update relevant repositories to expose tag fetching
    - _Requirements: 9.7, 16.4_

- [x] 7. Checkpoint — ViewModels compile and filtering logic is wired
  - Ensure all tests pass, ask the user if questions arise.

- [x] 8. Frontend: Redesign list screens
  - [x] 8.1 Redesign AllDesignsScreen — replace category-grouped carousels with Row layout: TagSidebar (left, 80.dp) + Column (SearchBar + 2-column LazyVerticalGrid of DesignGridCards)
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/designs/AllDesignsScreen.kt`
    - Remove DesignSection/carousel usage, wire tag selection and search to ViewModel
    - "ALL" selected by default on load, navigate to detail on card tap
    - _Requirements: 9.4, 10.1, 10.7_

  - [x] 8.2 Redesign InvitationCardsScreen — replace existing layout with Row layout: TagSidebar (left) + Column (SearchBar + 2-column LazyVerticalGrid of InvitationGridCards)
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/invitation/InvitationCardsScreen.kt`
    - Wire tag selection and search to ViewModel
    - "ALL" selected by default on load, navigate to detail on card tap
    - _Requirements: 9.4, 11.1, 11.7_

- [x] 9. Frontend: Update onboarding flow
  - [x] 9.1 Update DesignItem, OnboardingEvent, and OnboardingState — add `name`, `complexity`, `tags` to DesignItem; add UpdateDesignName, UpdateDesignComplexity, UpdateDesignTags events; add `availableTags` to state
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/OnboardingState.kt`
    - _Requirements: 14.1, 14.2, 14.7_

  - [x] 9.2 Update OnboardingViewModel — handle new events (UpdateDesignName, UpdateDesignComplexity, UpdateDesignTags), fetch available tags on init, add validation for name/complexity/tags/price/image completeness
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/OnboardingViewModel.kt`
    - _Requirements: 14.3, 14.4, 14.5, 14.6, 15.1, 15.2, 15.3, 15.4, 15.5, 17.5_

  - [ ]* 9.3 Write property tests for onboarding design field update isolation
    - **Property 8: Onboarding design field update isolation** — updating one design's name/complexity/tags does not affect other designs or other fields of the same design
    - **Validates: Requirements 14.3, 14.4, 14.5, 14.6**

  - [ ]* 9.4 Write property tests for onboarding validation completeness
    - **Property 9: Onboarding validation completeness** — submission is rejected when any design is missing name, complexity, tags, price, or image
    - **Validates: Requirements 15.1, 15.2, 15.3, 15.4, 15.5**

  - [x] 9.5 Update DesignUploadCard — add name text input, complexity dropdown (SIMPLE/MID/COMPLEX), integrate TagMultiSelectDropdown, wire new callbacks
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/components/DesignUploadCard.kt`
    - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5, 12.6, 12.7, 17.6_

  - [x] 9.6 Update DesignPortfolioSection — pass `availableTags` and new callbacks (onNameChanged, onComplexityChanged, onTagsChanged) to each DesignUploadCard
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/components/DesignPortfolioSection.kt`
    - _Requirements: 12.3, 12.5, 12.6, 12.7_

  - [x] 9.7 Update OnboardingScreen — wire new events from DesignPortfolioSection to OnboardingViewModel, pass `state.availableTags`
    - Modify `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/OnboardingScreen.kt`
    - _Requirements: 12.5, 12.6, 12.7, 17.5_

- [x] 10. Final checkpoint — Full compilation and integration verification
  - Ensure all code compiles across both backend and frontend, all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document (Properties 1–9)
- The design uses Kotlin throughout — Spring Boot (backend) and Kotlin Multiplatform Compose (frontend)
- The `Category` enum and all category references are removed in task 3 before any new UI work begins
