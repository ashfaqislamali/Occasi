# Implementation Plan: Booking UI Improvements

## Overview

Decouple designs from artists (backend + frontend), update both booking entry flows to use the global design catalog and complexity-based artist queries, enhance the BookingCreationScreen with design image preview, Material3 date/time pickers, improved validation UX, and step indicator checkmarks.

## Tasks

- [x] 1. Backend — Remove artist field from HennaDesign entity and HennaArtist back-reference
  - [x] 1.1 Remove `artist` field, `@ManyToOne`, `@JoinColumn`, and `@JsonBackReference` from `HennaDesign` entity in `application/src/main/kotlin/com/occasi/application/model/HennaDesign.kt`
    - Remove the `artist` property, the `@ManyToOne(fetch = FetchType.LAZY)`, `@JoinColumn(name = "artist_id")`, and `@JsonBackReference` annotations
    - Keep the `init` block validation and all other fields unchanged
    - _Requirements: 1.1, 1.4, 1.5, 11.1, 11.2_
  - [x] 1.2 Remove `designs` back-reference from `HennaArtist` entity in `application/src/main/kotlin/com/occasi/application/model/HennaArtist.kt`
    - Remove the `designs: List<HennaDesign>` property and its `@OneToMany(mappedBy = "artist", cascade = [CascadeType.ALL])` and `@JsonManagedReference` annotations
    - Keep `portfolioImages` and `pricingTiers` relationships unchanged
    - _Requirements: 1.1, 1.4, 11.1_
  - [x] 1.3 Delete the H2 database file so Hibernate recreates the schema without the `artist_id` column
    - Delete `application/data/` directory contents (H2 `.mv.db` and `.trace.db` files)
    - _Requirements: 1.1_

- [x] 2. Frontend — Remove designIds from domain model and mapper
  - [x] 2.1 Remove `designIds` field from `HennaArtist` domain model in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/HennaArtist.kt`
    - Remove `val designIds: List<Long> = emptyList()` from the data class
    - _Requirements: 12.1, 12.2_
  - [x] 2.2 Remove `designs` field from `HennaArtistDto` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/HennaArtistDto.kt`
    - Remove `val designs: List<ArtistDesignDto> = emptyList()` from the DTO
    - Remove the `ArtistDesignDto` data class (no longer needed)
    - _Requirements: 1.4, 12.1_
  - [x] 2.3 Update `HennaArtistMapper` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/HennaArtistMapper.kt`
    - Remove the `designIds = designs.map { it.id }` mapping line
    - _Requirements: 12.1_

- [x] 3. Frontend — Update ArtistDetailViewModel and ArtistDetailUiState for catalog filtering
  - [x] 3.1 Update `ArtistDetailUiState.Success` to use `catalogDesigns` instead of `artistDesigns` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/henna/ArtistDetailUiState.kt`
    - Rename `artistDesigns` to `catalogDesigns` in the `Success` data class
    - _Requirements: 2.1, 12.1_
  - [x] 3.2 Update `ArtistDetailViewModel.loadArtistDetail()` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/henna/ArtistDetailViewModel.kt`
    - Replace `val artistDesigns = allDesigns.filter { it.id in artist.designIds }` with filtering by artist's `pricingTiers` keys: `val offeredComplexities = artist.pricingTiers.keys; val catalogDesigns = if (offeredComplexities.isEmpty()) emptyList() else allDesigns.filter { it.complexity in offeredComplexities }`
    - Update the `ArtistDetailUiState.Success(...)` construction to use `catalogDesigns` instead of `artistDesigns`
    - _Requirements: 2.1, 2.2, 2.3, 12.1, 12.3_
  - [x] 3.3 Write property test for catalog filtering by artist's offered complexities
    - **Property 1: Catalog Filtering by Artist's Offered Complexities**
    - Generate random artists with random `pricingTiers` keys and random design lists with random complexities. Assert all filtered results have complexity in the artist's offered set, all matching designs are included, and empty tiers yield empty results.
    - **Validates: Requirements 1.2, 2.1, 2.2, 2.3, 12.1, 12.3**

- [x] 4. Frontend — Update DesignDetailViewModel and DesignDetailUiState for artists-by-complexity
  - [x] 4.1 Update `DesignDetailUiState.Success` to remove `artistsForDesign` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/designs/DesignDetailUiState.kt`
    - Remove `val artistsForDesign: List<HennaArtist> = emptyList()` from the `Success` data class
    - Keep `artistsForComplexity: List<ArtistWithPriceDto>` as the primary artist list
    - _Requirements: 3.1, 12.2_
  - [x] 4.2 Update `DesignDetailViewModel.loadDesignDetail()` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/designs/DesignDetailViewModel.kt`
    - Remove the `artistsForDesign = allArtists.filter { artist -> artist.designIds.contains(designId) }` logic
    - Remove the `allArtists` fetch (no longer needed for designIds filtering)
    - Use `artistsForComplexity` as the sole artist list, already sorted by `priceForComplexity`
    - Update `DesignDetailUiState.Success(...)` construction to remove `artistsForDesign`
    - _Requirements: 3.1, 3.3, 12.2_
  - [x] 4.3 Write property test for artists-for-complexity filtering
    - **Property 2: Artists-for-Complexity Filtering**
    - Generate random `ArtistWithPriceDto` lists and a random complexity tier. Assert all results have pricing for the queried complexity and no non-matching artists appear.
    - **Validates: Requirements 1.3, 3.1, 3.5, 12.2**
  - [x] 4.4 Write property test for artists-for-complexity sorting
    - **Property 3: Artists-for-Complexity Sorting**
    - Generate random `ArtistWithPriceDto` lists. Sort by `priceForComplexity`. Assert ascending order for every consecutive pair.
    - **Validates: Requirements 3.3**

- [x] 5. Checkpoint — Verify backend and data model changes
  - Ensure all tests pass, ask the user if questions arise.

- [x] 6. Frontend — Update DesignDetailScreen to use artistsForComplexity
  - [x] 6.1 Update `DesignDetailContent` and `ArtistsForDesignSection` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/designs/DesignDetailScreen.kt`
    - Remove `artistsForDesign` parameter from `DesignDetailContent`
    - Update `ArtistsForDesignSection` to accept `List<ArtistWithPriceDto>` instead of `List<HennaArtist>`
    - Display `priceForComplexity` instead of `startingPrice` for each artist
    - On artist tap, navigate to `BookingCreation` with `priceForComplexity` as the price and include `designImageUrl`
    - _Requirements: 3.1, 3.2, 3.3, 3.4_
  - [x] 6.2 Update `DesignBookButton` to scroll to artists section instead of navigating directly
    - Replace direct navigation with scroll-to-artists-section behavior
    - Disable button with message when no artists are available for the design's complexity
    - _Requirements: 9.1, 9.2, 9.3_

- [x] 7. Frontend — Update HennaArtistDetailScreen to use catalogDesigns and scroll-to-gallery
  - [x] 7.1 Update `ArtistDetailContent` and `GallerySection` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/henna/HennaArtistDetailScreen.kt`
    - Rename `artistDesigns` parameter to `catalogDesigns` throughout
    - On design tap in gallery, include `designImageUrl` in the `BookingCreation` navigation
    - _Requirements: 2.1, 2.4, 2.5, 2.6_
  - [x] 7.2 Update `BookButton` to scroll to gallery section instead of navigating with `designId=0`
    - Replace direct navigation to `BookingCreation(designId = 0L, ...)` with scroll-to-gallery behavior
    - Show message when no designs match the artist's complexity tiers
    - _Requirements: 8.1, 8.2, 8.3_
  - [x] 7.3 Write property test for price resolution from artist pricing
    - **Property 4: Price Resolution from Artist Pricing**
    - Generate random artists with pricing tiers and random designs. Assert resolved price equals `pricingTiers[complexity]` when present, falls back to `startingPrice` otherwise.
    - **Validates: Requirements 2.4, 2.5, 3.4**

- [x] 8. Frontend — Add designImageUrl to navigation and state
  - [x] 8.1 Add `designImageUrl: String = ""` parameter to `Screen.BookingCreation` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/navigation/Screens.kt`
    - _Requirements: 4.1_
  - [x] 8.2 Add `designImageUrl: String = ""` field to `BookingCreationState` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/bookingcreation/BookingCreationState.kt`
    - _Requirements: 4.1, 4.2_
  - [x] 8.3 Update `BookingCreationViewModel` constructor to accept and store `designImageUrl` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/bookingcreation/BookingCreationViewModel.kt`
    - Add `designImageUrl` parameter and pass it to the initial `BookingCreationState`
    - _Requirements: 4.1_
  - [x] 8.4 Update all `Screen.BookingCreation(...)` navigation call sites to pass `designImageUrl`
    - Update calls in `HennaArtistDetailScreen.kt` (GallerySection design tap)
    - Update calls in `DesignDetailScreen.kt` (ArtistsForDesignSection artist tap)
    - _Requirements: 2.6, 3.4, 9.3_
  - [x] 8.5 Write property test for booking context assembly completeness
    - **Property 5: Booking Context Assembly Completeness**
    - Generate random designs and artists with resolved prices. Assert all navigation parameters are non-zero/non-blank: designId, artistId, price, designName, artistName, complexity, designImageUrl.
    - **Validates: Requirements 2.6, 3.4, 9.3**

- [x] 9. Frontend — Add design image preview to BookingCreationScreen
  - [x] 9.1 Update `ContextHeader` in `BookingCreationScreen.kt` to show design thumbnail
    - Add `AsyncImage` (64×64dp, rounded corners) to the left of the design name/artist/price card
    - Show placeholder image (`mehndi_designer_banner`) when `designImageUrl` is empty or fails to load
    - _Requirements: 4.2, 4.4_
  - [x] 9.2 Update `PaymentSummaryStep` to show design image in the booking summary card
    - Add design image (80×80dp) alongside the design name, artist name, and complexity in the summary card
    - Show placeholder when image URL is empty or fails
    - _Requirements: 7.1, 7.4_

- [x] 10. Frontend — Replace date/time text inputs with Material3 pickers
  - [x] 10.1 Replace date `OutlinedTextField` with `DatePickerDialog` in `DateTimeStep`
    - Use `rememberDatePickerState()` and `DatePickerDialog`
    - Disable past dates via `SelectableDates` that rejects dates before today
    - Display selected date in a read-only field that opens the picker on tap
    - Store selected date in `yyyy-MM-dd` format via `viewModel.updateDate()`
    - _Requirements: 5.1, 5.2, 5.4_
  - [x] 10.2 Replace time `OutlinedTextField` with `TimePickerDialog` in `DateTimeStep`
    - Use `rememberTimePickerState()` and `TimePickerDialog`
    - Display selected time in a read-only field that opens the picker on tap
    - Store selected time in `HH:mm` format via `viewModel.updateTime()`
    - _Requirements: 5.3, 5.4_
  - [x] 10.3 Write property test for date/time format storage
    - **Property 6: Date/Time Format Storage**
    - Generate random valid dates and times. Assert stored `selectedDate` matches `yyyy-MM-dd` regex and `selectedTime` matches `HH:mm` regex.
    - **Validates: Requirements 5.4**

- [x] 11. Frontend — Improve validation UX with inline errors and error clearing
  - [x] 11.1 Ensure inline error messages display below each invalid field with error color and error border highlighting
    - Verify `OutlinedTextField` `isError` prop is set for all validated fields (already partially done)
    - Ensure error text appears directly below the corresponding field
    - _Requirements: 6.1, 6.3_
  - [x] 11.2 Verify error clearing on input change is working correctly in `BookingCreationViewModel`
    - Confirm each `update*` function clears the corresponding error field (already implemented: `updateDate` clears `dateError`, etc.)
    - Ensure no regressions after adding date/time pickers
    - _Requirements: 6.2_
  - [x] 11.3 Verify simultaneous validation errors are displayed for all invalid fields
    - Confirm `validateAndAdvance()` sets errors on ALL invalid fields at once (already implemented)
    - Ensure the step does not advance when any field is invalid
    - _Requirements: 5.5, 6.4_
  - [x] 11.4 Write property test for error clearing on input change
    - **Property 7: Error Clearing on Input Change**
    - Generate random `BookingCreationState` with non-null errors. Call each update function. Assert the corresponding error is cleared to null while other fields remain unchanged.
    - **Validates: Requirements 6.2**
  - [x] 11.5 Write property test for simultaneous validation errors
    - **Property 8: Simultaneous Validation Errors**
    - Generate random states with multiple invalid fields on DATE_TIME or USER_DETAILS step. Call `validateAndAdvance()`. Assert all error fields are set simultaneously and step does not advance.
    - **Validates: Requirements 5.5, 6.4**

- [x] 12. Frontend — Update step indicator with checkmarks for completed steps
  - [x] 12.1 Update `StepIndicator` composable in `BookingCreationScreen.kt`
    - When `index < currentIndex`, display a checkmark icon (e.g., `Icons.Default.Check`) inside the step circle instead of the step number
    - Keep current step showing the step number with active color
    - Keep future steps showing the step number with inactive color
    - _Requirements: 10.1, 10.2_
  - [x] 12.2 Write property test for back navigation data preservation
    - **Property 9: Back Navigation Data Preservation**
    - Generate random `BookingCreationState` with data across steps. Call `goBack()` then `validateAndAdvance()`. Assert all field values are preserved after the round-trip.
    - **Validates: Requirements 10.3, 10.4**

- [x] 13. Final checkpoint — Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- Unit tests validate specific examples and edge cases
- The backend DataSeeder already creates designs without artist assignment — no seeder changes needed
