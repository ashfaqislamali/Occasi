# Implementation Plan: Artist Onboarding Dashboard

## Overview

This plan implements the artist onboarding flow end-to-end: backend image upload and artist registration with portfolio images, simplified frontend onboarding UI, artist portfolio section on the detail screen, and DataSeeder cleanup. Tasks are ordered so each step builds on the previous, starting with backend entities/services, then frontend DTOs/state, then UI, then wiring and cleanup.

## Tasks

- [x] 1. Backend: ArtistPortfolioImage entity and repository
  - [x] 1.1 Create `ArtistPortfolioImage` JPA entity in `application/src/main/kotlin/com/occasi/application/model/ArtistPortfolioImage.kt`
    - Fields: `id: Long?` (auto-generated), `imageUrl: String`, `artist: HennaArtist?` (ManyToOne, LAZY, JsonBackReference)
    - _Requirements: 7.5_
  - [x] 1.2 Update `HennaArtist` entity to add `portfolioImages: List<ArtistPortfolioImage>` OneToMany relationship with cascade ALL and JsonManagedReference
    - File: `application/src/main/kotlin/com/occasi/application/model/HennaArtist.kt`
    - _Requirements: 7.5_
  - [x] 1.3 Create `ArtistPortfolioImageRepository` interface extending `JpaRepository<ArtistPortfolioImage, Long>` with `findByArtistId(artistId: Long)` method
    - File: `application/src/main/kotlin/com/occasi/application/repository/ArtistPortfolioImageRepository.kt`
    - _Requirements: 7.5_

- [x] 2. Backend: Image upload service and controller
  - [x] 2.1 Create `ImageStorageService` in `application/src/main/kotlin/com/occasi/application/service/ImageStorageService.kt`
    - `store(base64Data: String, originalFileName: String?): String` — decodes base64, writes to `./data/uploads/`, returns `/uploads/{uuid}.ext`
    - `@PostConstruct init()` creates the upload directory
    - _Requirements: 2.6, 2.8, 2.9_
  - [x] 2.2 Write property test for ImageStorageService (Kotest)
    - **Property 3: Image storage round-trip**
    - **Validates: Requirements 2.6, 2.8, 2.9**
    - File: `application/src/test/kotlin/com/occasi/application/service/ImageStorageServicePropertyTest.kt`
  - [x] 2.3 Create `ImageUploadController` in `application/src/main/kotlin/com/occasi/application/controller/ImageUploadController.kt`
    - `POST /images/upload` accepting `ImageUploadRequest(base64Data, fileName?)`, returning `ImageUploadResponse(imageUrl)`
    - Handle `IllegalArgumentException` from Base64 → 400, `IOException` → 500
    - _Requirements: 2.6, 2.8_
  - [x] 2.4 Create `WebConfig` in `application/src/main/kotlin/com/occasi/application/config/WebConfig.kt`
    - Implement `WebMvcConfigurer.addResourceHandlers` mapping `/uploads/**` to `file:./data/uploads/`
    - _Requirements: 2.9_
  - [x] 2.5 Update `SecurityConfig` to permit `/uploads/**` and `/images/**` endpoints
    - File: `application/src/main/kotlin/com/occasi/application/config/SecurityConfig.kt`
    - _Requirements: 2.9_

- [x] 3. Backend: Updated artist registration endpoint
  - [x] 3.1 Create `ArtistRegistrationRequest` DTO in `application/src/main/kotlin/com/occasi/application/dto/ArtistRegistrationRequest.kt`
    - Fields: `name`, `email`, `mobileNumber`, `cityName?`, `location?`, `portfolioImageUrls: List<String>`
    - _Requirements: 7.1_
  - [x] 3.2 Update `HennaArtistService.registerArtist` to accept `ArtistRegistrationRequest` instead of `HennaArtist`
    - Create `HennaArtist` from DTO fields, set default cityName/location when null, create `ArtistPortfolioImage` entities from URLs
    - File: `application/src/main/kotlin/com/occasi/application/service/HennaArtistService.kt`
    - _Requirements: 7.1, 7.2, 7.4, 7.5_
  - [x] 3.3 Update `HennaArtistController.registerArtist` to accept `ArtistRegistrationRequest`, validate required fields, return 400 for missing fields, 201 on success
    - File: `application/src/main/kotlin/com/occasi/application/controller/HennaArtistController.kt`
    - _Requirements: 7.1, 7.2, 7.3_
  - [x] 3.4 Write property tests for artist registration (Kotest)
    - **Property 5: Artist registration round-trip**
    - **Validates: Requirements 7.1, 7.2, 7.5**
    - File: `application/src/test/kotlin/com/occasi/application/service/HennaArtistServicePropertyTest.kt`
  - [x] 3.5 Write property test for missing required fields
    - **Property 6: Missing required fields return 400**
    - **Validates: Requirements 7.3**
    - File: `application/src/test/kotlin/com/occasi/application/controller/HennaArtistControllerPropertyTest.kt`
  - [x] 3.6 Write property test for default values on optional fields
    - **Property 7: Default values for optional fields**
    - **Validates: Requirements 7.4**
    - File: `application/src/test/kotlin/com/occasi/application/service/HennaArtistServicePropertyTest.kt`

- [x] 4. Checkpoint — Backend core
  - Ensure all tests pass, ask the user if questions arise.

- [x] 5. Backend: DataSeeder cleanup
  - [x] 5.1 Remove artist/design seeding logic from `DataSeeder.initDatabase` bean and the tag backfill logic — keep `initInvitationCards` bean unchanged
    - Remove `generateArtist`, `generateDesigns`, and all artist-related seed data (firstNames, studioSuffixes, cities, designTags, complexities, designNames)
    - Remove the `initDatabase` bean entirely
    - File: `application/src/main/kotlin/com/occasi/application/config/DataSeeder.kt`
    - _Requirements: 5.1, 5.2, 5.3, 5.4_
  - [x] 5.2 Write property test for portfolio images excluded from design catalog
    - **Property 4: Portfolio images excluded from design catalog**
    - **Validates: Requirements 6.1, 6.3**
    - File: `application/src/test/kotlin/com/occasi/application/service/HennaArtistServicePropertyTest.kt`

- [x] 6. Frontend: DTOs and mappers
  - [x] 6.1 Create `ArtistRegistrationRequestDto` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/ArtistRegistrationRequestDto.kt`
    - `@Serializable` data class with `name`, `email`, `mobileNumber`, `portfolioImageUrls: List<String>`
    - _Requirements: 8.1_
  - [x] 6.2 Create `ImageUploadRequestDto` and `ImageUploadResponseDto` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/ImageUploadDtos.kt`
    - `@Serializable` data classes for base64 upload request/response
    - _Requirements: 2.8_
  - [x] 6.3 Create `PortfolioImageDto` and update `HennaArtistDto` to include `portfolioImages: List<PortfolioImageDto>`
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/HennaArtistDto.kt`
    - _Requirements: 4.1, 7.2_
  - [x] 6.4 Update `HennaArtist` domain model to add `portfolioImageUrls: List<String>`
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/HennaArtist.kt`
    - _Requirements: 4.1_
  - [x] 6.5 Update `HennaArtistMapper` to map `portfolioImages` from DTO to domain `portfolioImageUrls`
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/HennaArtistMapper.kt`
    - _Requirements: 4.1, 8.2_
  - [x] 6.6 Write property test for DTO serialization round-trip (kotlin.test)
    - **Property 8: ArtistRegistrationRequestDto serialization round-trip**
    - **Validates: Requirements 8.1, 8.3**
    - File: `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/remote/dto/ArtistRegistrationRequestDtoPropertyTest.kt`
  - [x] 6.7 Write property test for OnboardingState to DTO mapping (kotlin.test)
    - **Property 9: OnboardingState to DTO mapping preserves all fields**
    - **Validates: Requirements 8.2**
    - File: `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/mapper/OnboardingMapperPropertyTest.kt`

- [x] 7. Frontend: Simplified OnboardingState and ViewModel
  - [x] 7.1 Simplify `OnboardingState` — replace `designs: List<DesignItem>` with `portfolioImages: List<String>`, remove `availableTags`, update events to `AddPortfolioImage`, `RemovePortfolioImage`, remove all design-related events
    - Remove `DesignItem` data class
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/OnboardingState.kt`
    - _Requirements: 3.1, 3.5_
  - [x] 7.2 Rewrite `OnboardingViewModel` — remove `TagRepository` dependency, add `ApiClient` dependency, implement `submitProfile()` with sequential image upload then artist registration, handle loading/error states
    - Validate fullName, phoneNumber, email non-blank and at least 1 portfolio image
    - Upload each image via `POST /images/upload`, collect URLs
    - Register artist via `POST /henna-artists` with collected URLs
    - Navigate to Home on success, set error on failure
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/OnboardingViewModel.kt`
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 2.5, 2.7_
  - [x] 7.3 Update `AppModule` DI registration for `OnboardingViewModel` — change constructor dependency from `TagRepository` to `ApiClient`
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/di/AppModule.kt`
    - _Requirements: 1.1_
  - [x] 7.4 Write property test for submission validation (kotlin.test)
    - **Property 1: Submission validation rejects incomplete profiles**
    - **Validates: Requirements 1.6, 1.7, 3.4**
    - File: `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/presentation/onboarding/OnboardingViewModelPropertyTest.kt`
  - [x] 7.5 Write property test for portfolio image list add/remove (kotlin.test)
    - **Property 2: Portfolio image list add/remove consistency**
    - **Validates: Requirements 2.3, 2.4, 3.3**
    - File: `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/presentation/onboarding/OnboardingStatePropertyTest.kt`
  - [x] 7.6 Write property test for submission state lifecycle (kotlin.test)
    - **Property 10: Submission state lifecycle**
    - **Validates: Requirements 1.2, 1.4**
    - File: `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/presentation/onboarding/OnboardingViewModelPropertyTest.kt`

- [x] 8. Checkpoint — Frontend state and backend wiring
  - Ensure all tests pass, ask the user if questions arise.

- [x] 9. Frontend: Simplified onboarding UI components
  - [x] 9.1 Create `PortfolioImageGrid` composable — simple grid of image thumbnails with add/remove, replaces DesignPortfolioSection
    - Add button to trigger image picker, display selected images with remove overlay
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/components/PortfolioImageGrid.kt`
    - _Requirements: 3.1, 3.2, 3.3, 3.5_
  - [x] 9.2 Create `ImagePicker` expect/actual for gallery access
    - Common: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/platform/ImagePicker.kt`
    - Android: `Occasi/composeApp/src/androidMain/kotlin/org/occasi/project/platform/ImagePicker.android.kt` — use `ActivityResultContracts.GetContent("image/*")`
    - iOS: `Occasi/composeApp/src/iosMain/kotlin/org/occasi/project/platform/ImagePicker.ios.kt` — use `PHPickerViewController`
    - _Requirements: 2.1, 2.2_
  - [x] 9.3 Update `OnboardingScreen` to use `PortfolioImageGrid` instead of `DesignPortfolioSection`, wire new events
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/OnboardingScreen.kt`
    - _Requirements: 3.1, 3.2, 3.5_
  - [x] 9.4 Remove old onboarding components: `DesignUploadCard`, `DesignPortfolioSection`, `TagMultiSelectDropdown`, `PriceChip`, `DashedAddDesignButton`
    - Files in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/components/`
    - _Requirements: 3.5_

- [x] 10. Frontend: Artist Portfolio section on detail screen
  - [x] 10.1 Create `ArtistPortfolioSection` composable — grid of portfolio images for the artist detail screen
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/henna/components/ArtistPortfolioSection.kt`
    - _Requirements: 4.1, 4.3, 4.4_
  - [x] 10.2 Update `ArtistDetailUiState.Success` to include `portfolioImages: List<String>`
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/henna/ArtistDetailUiState.kt`
    - _Requirements: 4.1_
  - [x] 10.3 Update `ArtistDetailViewModel` to populate `portfolioImages` from the artist's `portfolioImageUrls`
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/henna/ArtistDetailViewModel.kt`
    - _Requirements: 4.1_
  - [x] 10.4 Update `HennaArtistDetailScreen` to render `ArtistPortfolioSection` between the Book button and the existing customer gallery section, hidden when empty
    - File: `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/henna/HennaArtistDetailScreen.kt`
    - _Requirements: 4.1, 4.2, 4.4, 4.5_

- [x] 11. Final checkpoint — Full integration
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- Unit tests validate specific examples and edge cases
- Backend uses Kotest for property tests, frontend uses kotlin.test with Random
