# Implementation Plan: Image Handling

## Overview

Replace the current local-filesystem image storage and base64 JSON upload with a production-ready pipeline: Firebase Admin SDK on the backend for cloud storage, multipart file upload with validation, client-side image compression via KMP expect/actual, Ktor multipart upload with progress tracking, and integration into the artist onboarding flow. Implementation proceeds backend-first (Firebase service → controller → security), then frontend data layer (compressor → repository → DTOs), then ViewModel/UI wiring, and finally integration testing.

## Tasks

- [x] 1. Backend: Firebase Storage service and configuration
  - [x] 1.1 Add Firebase Admin SDK dependency and configure application.properties
    - Add `implementation("com.google.firebase:firebase-admin:9.4.3")` to `application/build.gradle.kts`
    - Add `firebase.credentials.path`, `firebase.storage.bucket`, and multipart limits (`spring.servlet.multipart.max-file-size=5MB`, `spring.servlet.multipart.max-request-size=5MB`) to `application/src/main/resources/application.properties`
    - Place a placeholder `firebase-service-account.json` in `application/src/main/resources/` (or document that the real file must be provided)
    - _Requirements: 1.1, 1.2, 9.1_

  - [x] 1.2 Create FirebaseStorageService replacing ImageStorageService
    - Create `application/src/main/kotlin/com/occasi/application/service/FirebaseStorageService.kt`
    - Implement `@PostConstruct init()` that reads credentials from classpath, initializes Firebase Admin SDK, and obtains the Storage bucket
    - Implement `upload(bytes: ByteArray, contentType: String, originalFileName: String?): String` that uploads to `images/{UUID}.{ext}`, makes the blob publicly readable via ACL, and returns the public URL
    - If credentials file is missing/invalid, log a descriptive error and let startup fail
    - _Requirements: 1.1, 1.3, 1.4, 1.5, 2.3_

  - [x] 1.3 Write unit tests for FirebaseStorageService
    - Test upload returns URL with `images/` prefix and correct extension
    - Test two uploads with same filename produce distinct URLs
    - Test missing credentials causes startup failure
    - _Requirements: 1.3, 1.4, 1.5_

- [x] 2. Backend: Multipart image upload controller and security
  - [x] 2.1 Replace ImageUploadController with multipart endpoint
    - Rewrite `application/src/main/kotlin/com/occasi/application/controller/ImageUploadController.kt`
    - Change path from `/images/upload` to `/api/images/upload`
    - Accept `@RequestParam("file") MultipartFile` instead of JSON body
    - Add validation: empty file → 400, unsupported content type → 400, size > 5 MB → 400
    - Delegate to `FirebaseStorageService.upload()` on success, return `{"imageUrl": "..."}` as JSON
    - Catch exceptions from Firebase upload → return 500 with `{"error": "Failed to upload image. Please try again."}`
    - Remove the old `ImageUploadRequest` and `ImageUploadResponse` data classes (response is now a simple map)
    - _Requirements: 2.1, 2.2, 2.4, 2.5, 2.6, 2.8_

  - [x] 2.2 Add MaxUploadSizeExceededException handler to GlobalExceptionHandler
    - Add a handler for `org.springframework.web.multipart.MaxUploadSizeExceededException` in `GlobalExceptionHandler.kt`
    - Return HTTP 400 with `{"error": "File size exceeds the 5 MB limit"}`
    - _Requirements: 2.4, 9.1_

  - [x] 2.3 Update SecurityConfig for authenticated image uploads
    - In `application/src/main/kotlin/com/occasi/application/config/SecurityConfig.kt`, remove `.requestMatchers("/images/**").permitAll()`
    - Add `.requestMatchers("/api/images/**").authenticated()` before the `.anyRequest().authenticated()` line
    - Keep `.requestMatchers("/uploads/**").permitAll()` for legacy static files
    - _Requirements: 2.7, 10.1, 10.2_

  - [x] 2.4 Write property tests for ImageUploadController (Properties 1, 2, 3)
    - Create `application/src/test/kotlin/com/occasi/application/controller/ImageUploadControllerPropertyTest.kt`
    - **Property 1: Upload response contains unique URL with correct path prefix**
    - **Validates: Requirements 1.4, 2.2, 2.3**
    - **Property 2: File size validation rejects oversized uploads**
    - **Validates: Requirements 2.4, 9.1**
    - **Property 3: Content type validation accepts only supported formats**
    - **Validates: Requirements 2.5, 9.2**

  - [x] 2.5 Write unit tests for ImageUploadController edge cases
    - Create `application/src/test/kotlin/com/occasi/application/controller/ImageUploadControllerTest.kt`
    - Test empty file → 400, missing file field → 400, Firebase failure → 500
    - Test auth required: 401 without token, 200 with valid token
    - _Requirements: 2.6, 2.7, 2.8, 10.1_

- [x] 3. Checkpoint — Backend compilation and tests
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 4. Frontend: Image compressor expect/actual
  - [x] 4.1 Create ImageCompressor expect declaration in commonMain
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/platform/ImageCompressor.kt`
    - Declare `expect class ImageCompressor()` with `fun compress(imageBytes: ByteArray): ByteArray?`
    - Document: returns original bytes if ≤1 MB, scales down if >2048px on either axis, compresses to JPEG ≤1 MB, returns null on failure
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

  - [x] 4.2 Implement Android actual ImageCompressor
    - Create `Occasi/composeApp/src/androidMain/kotlin/org/occasi/project/platform/ImageCompressor.android.kt`
    - Use `BitmapFactory.decodeByteArray` to decode, `Bitmap.createScaledBitmap` for scaling, `Bitmap.compress(JPEG, quality, stream)` with iterative quality reduction
    - Return original bytes if size ≤1 MB, return null on decode failure
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

  - [x] 4.3 Implement iOS actual ImageCompressor
    - Create `Occasi/composeApp/src/iosMain/kotlin/org/occasi/project/platform/ImageCompressor.ios.kt`
    - Use `UIImage(data:)` to decode, `UIGraphicsBeginImageContextWithOptions` for scaling, `UIImageJPEGRepresentation` with iterative quality reduction
    - Return original bytes if size ≤1 MB, return null on decode failure
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

  - [x] 4.4 Write property tests for ImageCompressor (Properties 4, 5, 6)
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/platform/ImageCompressorPropertyTest.kt`
    - **Property 4: Compression produces JPEG output within size and dimension constraints**
    - **Validates: Requirements 4.2, 4.4, 9.3**
    - **Property 5: Small image passthrough**
    - **Validates: Requirements 4.3**
    - **Property 6: Corrupt or non-image input returns null**
    - **Validates: Requirements 4.5**

- [x] 5. Frontend: Image upload data layer
  - [x] 5.1 Create UploadProgress sealed interface and ImageUploadResponseDto
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/ImageUploadDtos.kt`
    - Define `sealed interface UploadProgress` with `InProgress(percentage: Int)`, `Completed(imageUrl: String)`, `Failed(error: String)`
    - Define `@Serializable data class ImageUploadResponseDto(val imageUrl: String)`
    - _Requirements: 5.1, 5.3_

  - [x] 5.2 Create ImageUploadRepository interface and implementation
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/repository/ImageUploadRepository.kt` with `fun uploadImage(imageBytes: ByteArray, fileName: String): Flow<UploadProgress>`
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/repository/ImageUploadRepositoryImpl.kt`
    - Use `apiClient.client.post` with `MultiPartFormDataContent` and `formData { append("file", ...) }`
    - Use `onUpload { bytesSentTotal, contentLength -> ... }` for progress tracking
    - Parse success response as `ImageUploadResponseDto`, parse error response for error message
    - Catch exceptions and emit `UploadProgress.Failed`
    - _Requirements: 5.1, 5.2, 5.3, 10.3_

  - [x] 5.3 Write property test for ImageUploadRepository (Property 7)
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/data/repository/ImageUploadRepositoryPropertyTest.kt`
    - **Property 7: Upload progress values are bounded 0..100**
    - **Validates: Requirements 5.1, 5.2**

- [x] 6. Checkpoint — Frontend data layer compilation
  - Ensure all tests pass, ask the user if questions arise.

- [x] 7. Frontend: ViewModel and UI integration
  - [x] 7.1 Create ImageUploadState data class and update OnboardingState
    - Add `ImageUploadState` data class (imageUri, progress, status, resultUrl, error) and `UploadStatus` enum (PENDING, UPLOADING, COMPLETED, FAILED) to `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/onboarding/OnboardingState.kt`
    - Add `uploadStates: List<ImageUploadState> = emptyList()` and `isUploading: Boolean = false` fields to the existing `OnboardingState` data class
    - _Requirements: 5.4, 6.4_

  - [x] 7.2 Update OnboardingViewModel with upload orchestration
    - Add `ImageUploadRepository` and `ImageCompressor` as constructor dependencies to `OnboardingViewModel`
    - Implement `submitWithUploads()` method: validate fields, initialize upload states, loop through portfolio images sequentially, compress each image, upload with progress tracking, collect URLs, stop on first failure with error identifying the failed image
    - After all uploads succeed, proceed with artist registration using the collected Firebase Storage URLs
    - Prevent duplicate submissions by checking `isUploading` flag
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

  - [x] 7.3 Update DI registration in AppModule.kt
    - Register `ImageCompressor` as a singleton via `singleOf(::ImageCompressor)`
    - Register `ImageUploadRepositoryImpl` bound to `ImageUploadRepository` via `singleOf(::ImageUploadRepositoryImpl) bind ImageUploadRepository::class`
    - Update `OnboardingViewModel` factory to inject `ImageUploadRepository` and `ImageCompressor`: `viewModel { OnboardingViewModel(get(), get()) }`
    - _Requirements: 6.1_

  - [x] 7.4 Create ImageUploadHint composable for format/size guidance
    - Create a small `ImageUploadHint` composable in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/ImageUploadHint.kt`
    - Display "Supported: JPEG, PNG, WebP • Max 5 MB per image" using `MaterialTheme.typography.bodySmall`
    - Add this composable to the onboarding screen above the image picker area
    - _Requirements: 9.4_

  - [x] 7.5 Write property tests for OnboardingViewModel upload logic (Properties 8, 9, 10)
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/presentation/onboarding/OnboardingViewModelUploadPropertyTest.kt`
    - **Property 8: Upload state list matches portfolio images**
    - **Validates: Requirements 5.4, 6.4**
    - **Property 9: Successful upload sequence preserves URLs in registration**
    - **Validates: Requirements 6.1, 6.2**
    - **Property 10: Upload failure stops sequence immediately**
    - **Validates: Requirements 6.3**

- [x] 8. Final checkpoint — Full build and all tests
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- Unit tests validate specific examples and edge cases
- The existing `ImageStorageService` and old `ImageUploadController` are replaced in-place — no new files needed for those
- The existing `rememberImagePicker` expect/actual (Requirement 3) is already implemented in `platform/ImagePicker.kt` and does not need changes
- Coil3 image loading (Requirements 7, 8) works unchanged with Firebase Storage HTTPS URLs — no code changes needed
