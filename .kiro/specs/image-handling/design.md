# Design Document: Image Handling

## Overview

This design replaces the current local-filesystem image storage (`./data/uploads/`) and base64 JSON upload approach with a production-ready image handling pipeline. The backend gains Firebase Admin SDK integration for cloud storage, a multipart file upload endpoint with validation (size, format), and public CDN URL generation. The frontend gains a platform-specific image compressor (expect/actual), Ktor multipart upload with progress tracking via `onUpload`, per-image upload state in the onboarding ViewModel, and integration with the existing Coil3 image loader for caching.

The existing `ImageStorageService` (local filesystem) and `ImageUploadController` (base64 JSON body) are replaced. The existing `rememberImagePicker` expect/actual and `OnboardingState.portfolioImages` remain but the upload pipeline changes from base64-in-JSON to multipart with compressed bytes.

### Key Design Decisions

1. **Firebase Admin SDK on backend, not client SDK**: Uploads go through the Spring Boot backend, which uses the Firebase Admin SDK (`firebase-admin` Java SDK) and `google-cloud-storage` to write to the bucket and generate public download URLs. This keeps Firebase credentials server-side and lets the backend enforce validation (size, format, auth) before anything reaches storage.

2. **Multipart file upload replaces base64 JSON**: The current `POST /images/upload` accepts a JSON body with `base64Data`. This is replaced with a standard `multipart/form-data` upload using Spring's `@RequestParam("file") MultipartFile`. This is more efficient (no 33% base64 overhead), supports streaming, and enables Spring's built-in `maxFileSize` validation.

3. **Client-side compression before upload**: A new `ImageCompressor` expect/actual compresses images to JPEG ≤1 MB and scales down images exceeding 2048px on either axis. This reduces upload time and storage costs. Android uses `Bitmap.compress()`, iOS uses `UIImage` JPEG compression.

4. **Ktor `onUpload` for progress tracking**: Ktor's `HttpRequestBuilder.onUpload` callback provides byte-level progress during multipart upload. This feeds into per-image `UploadState` objects in the ViewModel, giving the UI real-time progress percentages.

5. **Sequential upload with fail-fast**: During onboarding submission, images are uploaded one at a time. If any upload fails, the sequence stops immediately and the user sees which image failed. This is simpler than parallel upload and avoids partial state issues.

6. **Firebase Storage public URLs via `signUrl` or `makePublic`**: After uploading a blob, the backend makes it publicly readable and constructs the public URL (`https://storage.googleapis.com/{bucket}/{object}`). This avoids signed URL expiry issues on the Spark plan.

7. **Coil3 handles all image loading unchanged**: Coil3 already loads from any HTTPS URL with built-in memory and disk caching. No Coil configuration changes are needed — Firebase Storage URLs work identically to the current Unsplash/picsum URLs.

## Architecture

### Backend Architecture

```mermaid
graph TD
    subgraph "Spring Boot Backend"
        A[SecurityFilterChain + JwtAuthFilter] --> B[ImageUploadController]
        B --> C[FirebaseStorageService]
        C --> D[Firebase Admin SDK]
        D --> E[Firebase Storage Bucket]
        A --> F[HennaArtistController]
        F --> G[HennaArtistService]
        G --> H[ArtistPortfolioImageRepository]
    end

    subgraph "Firebase Cloud"
        E --> I[CDN / Public URL]
    end
```

### Image Upload Flow

```mermaid
sequenceDiagram
    participant UI as OnboardingScreen
    participant VM as OnboardingViewModel
    participant Repo as ImageUploadRepository
    participant API as ApiClient (Ktor)
    participant BE as ImageUploadController
    participant FS as FirebaseStorageService
    participant FB as Firebase Storage

    Note over UI: Artist selects image from gallery
    UI->>VM: AddPortfolioImage(uri)
    VM->>VM: Store URI in portfolioImages

    Note over UI: Artist taps Submit
    UI->>VM: SubmitProfile
    VM->>VM: Validate fields

    loop For each portfolio image
        VM->>VM: Update uploadStates[i] = Uploading(0%)
        VM->>Repo: uploadImage(compressedBytes)
        Repo->>Repo: ImageCompressor.compress(bytes)
        Repo->>API: POST /api/images/upload (multipart)
        API->>API: onUpload callback → progress
        Repo-->>VM: Progress updates via Flow
        VM->>VM: Update uploadStates[i] = Uploading(progress%)
        API->>BE: multipart/form-data with file
        BE->>BE: Validate size ≤5MB, format JPEG/PNG/WebP
        BE->>FS: upload(bytes, contentType)
        FS->>FB: Blob.create(bytes)
        FS->>FS: Make blob public
        FB-->>FS: Public URL
        FS-->>BE: imageUrl
        BE-->>API: {"imageUrl": "https://storage.googleapis.com/..."}
        API-->>Repo: imageUrl
        Repo-->>VM: imageUrl
        VM->>VM: Update uploadStates[i] = Completed(url)
    end

    VM->>API: POST /henna-artists {name, email, ..., portfolioImageUrls}
    API->>BE: Forward
    BE-->>API: 201 Created
    VM->>UI: Navigate to verification/home
```

### Frontend Architecture

```mermaid
graph TD
    subgraph "KMP Compose Frontend"
        A[OnboardingScreen] --> B[OnboardingViewModel]
        B --> C[ImageUploadRepository]
        C --> D[ImageCompressor expect/actual]
        C --> E[ApiClient - Ktor Multipart]
        B --> F[rememberImagePicker expect/actual]
    end

    subgraph "Platform: Android"
        D --> G[Bitmap.compress JPEG]
        F --> H[ActivityResultContracts.GetContent]
    end

    subgraph "Platform: iOS"
        D --> I[UIImage jpegData]
        F --> J[PHPickerViewController]
    end
```

## Components and Interfaces

### Backend Components

#### 1. FirebaseStorageService (Replaces ImageStorageService)

Replaces the current local-filesystem `ImageStorageService`. Uses Firebase Admin SDK to upload files to a Firebase Storage bucket and return public URLs.

```kotlin
@Service
class FirebaseStorageService(
    @Value("\${firebase.storage.bucket}") private val bucketName: String,
    @Value("\${firebase.credentials.path}") private val credentialsPath: String
) {
    private lateinit var bucket: Bucket

    @PostConstruct
    fun init() {
        val credentialsStream = ClassPathResource(credentialsPath).inputStream
        val options = FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(credentialsStream))
            .setStorageBucket(bucketName)
            .build()

        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseApp.initializeApp(options)
        }

        bucket = StorageClient.getInstance().bucket()
    }

    fun upload(bytes: ByteArray, contentType: String, originalFileName: String?): String {
        val extension = when (contentType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val objectName = "images/${UUID.randomUUID()}.$extension"

        val blob = bucket.create(
            objectName,
            bytes,
            contentType,
            Bucket.BlobTargetOption.doesNotExist()
        )

        // Make publicly readable
        blob.createAcl(Acl.of(Acl.User.ofAllUsers(), Acl.Role.READER))

        return "https://storage.googleapis.com/${bucket.name}/$objectName"
    }
}
```

#### 2. ImageUploadController (Updated — Multipart)

Replaces the current base64 JSON body approach with standard multipart file upload. Adds validation for file size (5 MB), content type, and empty file.

```kotlin
@RestController
@RequestMapping("/api/images")
class ImageUploadController(private val firebaseStorageService: FirebaseStorageService) {

    companion object {
        const val MAX_FILE_SIZE = 5 * 1024 * 1024L // 5 MB
        val ALLOWED_CONTENT_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }

    @PostMapping("/upload")
    fun uploadImage(
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<Any> {
        // Validate file presence
        if (file.isEmpty) {
            return ResponseEntity.badRequest()
                .body(mapOf("error" to "No image file provided"))
        }

        // Validate content type
        val contentType = file.contentType ?: ""
        if (contentType !in ALLOWED_CONTENT_TYPES) {
            return ResponseEntity.badRequest()
                .body(mapOf("error" to "Unsupported image format. Supported formats: JPEG, PNG, WebP"))
        }

        // Validate file size
        if (file.size > MAX_FILE_SIZE) {
            return ResponseEntity.badRequest()
                .body(mapOf("error" to "File size exceeds the 5 MB limit"))
        }

        return try {
            val imageUrl = firebaseStorageService.upload(
                bytes = file.bytes,
                contentType = contentType,
                originalFileName = file.originalFilename
            )
            ResponseEntity.ok(mapOf("imageUrl" to imageUrl))
        } catch (e: Exception) {
            ResponseEntity.internalServerError()
                .body(mapOf("error" to "Failed to upload image. Please try again."))
        }
    }
}
```

#### 3. SecurityConfig (Updated)

The `/api/images/upload` endpoint requires authentication. Update the security config to require auth for this path (remove the blanket `/images/**` permitAll, add the new `/api/images/**` as authenticated).

```kotlin
.authorizeHttpRequests { auth ->
    auth
        // ... existing public endpoints ...
        .requestMatchers("/uploads/**").permitAll()  // legacy static files
        .requestMatchers("/api/images/**").authenticated()  // NEW: require auth
        .anyRequest().authenticated()
}
```

#### 4. Spring Multipart Configuration (application.properties)

```properties
# Firebase Storage
firebase.credentials.path=firebase-service-account.json
firebase.storage.bucket=occasi-app.firebasestorage.app

# Multipart upload limits
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB
```

#### 5. Backend Dependencies (build.gradle.kts additions)

```kotlin
implementation("com.google.firebase:firebase-admin:9.4.3")
```

The `firebase-admin` SDK transitively includes `google-cloud-storage`, so no separate dependency is needed.

### Frontend Components

#### 1. ImageCompressor (expect/actual — New)

```kotlin
// commonMain
expect class ImageCompressor() {
    /**
     * Compresses image bytes to JPEG format.
     * - If already under 1 MB, returns original bytes.
     * - Scales down if either dimension exceeds 2048px.
     * - Targets output ≤1 MB via iterative quality reduction.
     * Returns null if compression fails (corrupt/unsupported format).
     */
    fun compress(imageBytes: ByteArray): ByteArray?
}
```

**Android actual** (`androidMain`):
```kotlin
actual class ImageCompressor actual constructor() {
    actual fun compress(imageBytes: ByteArray): ByteArray? {
        return try {
            if (imageBytes.size <= 1_048_576) return imageBytes

            var bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                ?: return null

            // Scale down if needed
            val maxDim = maxOf(bitmap.width, bitmap.height)
            if (maxDim > 2048) {
                val scale = 2048f / maxDim
                bitmap = Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt(),
                    (bitmap.height * scale).toInt(),
                    true
                )
            }

            // Iterative quality reduction
            var quality = 90
            var output: ByteArray
            do {
                val stream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                output = stream.toByteArray()
                quality -= 10
            } while (output.size > 1_048_576 && quality > 10)

            output
        } catch (e: Exception) {
            null
        }
    }
}
```

**iOS actual** (`iosMain`):
```kotlin
actual class ImageCompressor actual constructor() {
    actual fun compress(imageBytes: ByteArray): ByteArray? {
        return try {
            if (imageBytes.size <= 1_048_576) return imageBytes

            val nsData = imageBytes.toNSData()
            var uiImage = UIImage(data = nsData) ?: return null

            // Scale down if needed
            val maxDim = maxOf(uiImage.size.width, uiImage.size.height)
            if (maxDim > 2048.0) {
                val scale = 2048.0 / maxDim
                val newSize = CGSizeMake(
                    uiImage.size.width * scale,
                    uiImage.size.height * scale
                )
                UIGraphicsBeginImageContextWithOptions(newSize, false, 1.0)
                uiImage.drawInRect(CGRectMake(0.0, 0.0, newSize.width, newSize.height))
                uiImage = UIGraphicsGetImageFromCurrentImageContext() ?: return null
                UIGraphicsEndImageContext()
            }

            // Iterative quality reduction
            var quality = 0.9
            var data: NSData?
            do {
                data = UIImageJPEGRepresentation(uiImage, quality)
                quality -= 0.1
            } while ((data?.length?.toInt() ?: 0) > 1_048_576 && quality > 0.1)

            data?.toByteArray()
        } catch (e: Exception) {
            null
        }
    }
}
```

#### 2. ImageUploadRepository (New)

Handles multipart upload via Ktor with progress tracking. Exposes a `Flow` for progress updates.

```kotlin
// commonMain
interface ImageUploadRepository {
    /**
     * Uploads compressed image bytes to the backend.
     * Emits progress values 0..100 and finally the image URL on success.
     */
    fun uploadImage(imageBytes: ByteArray, fileName: String): Flow<UploadProgress>
}

sealed interface UploadProgress {
    data class InProgress(val percentage: Int) : UploadProgress
    data class Completed(val imageUrl: String) : UploadProgress
    data class Failed(val error: String) : UploadProgress
}
```

**Implementation**:
```kotlin
class ImageUploadRepositoryImpl(
    private val apiClient: ApiClient
) : ImageUploadRepository {

    override fun uploadImage(imageBytes: ByteArray, fileName: String): Flow<UploadProgress> = callbackFlow {
        try {
            val response = apiClient.client.post("$BASE_URL/api/images/upload") {
                // Auth header attached automatically by ApiClient interceptor
                setBody(MultiPartFormDataContent(
                    formData {
                        append("file", imageBytes, Headers.build {
                            append(HttpHeaders.ContentType, "image/jpeg")
                            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                        })
                    }
                ))
                onUpload { bytesSentTotal, contentLength ->
                    val progress = if (contentLength > 0) {
                        ((bytesSentTotal.toFloat() / contentLength) * 100).toInt()
                    } else 0
                    trySend(UploadProgress.InProgress(progress))
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val body: ImageUploadResponseDto = response.body()
                trySend(UploadProgress.Completed(body.imageUrl))
            } else {
                val errorBody: Map<String, String> = response.body()
                trySend(UploadProgress.Failed(errorBody["error"] ?: "Upload failed"))
            }
        } catch (e: Exception) {
            trySend(UploadProgress.Failed(e.message ?: "Network error"))
        }
        close()
    }
}
```

#### 3. UploadState Data Model (New)

Per-image upload state tracked in the ViewModel.

```kotlin
data class ImageUploadState(
    val imageUri: String,
    val progress: Int = 0,          // 0..100
    val status: UploadStatus = UploadStatus.PENDING,
    val resultUrl: String? = null,
    val error: String? = null
)

enum class UploadStatus {
    PENDING, UPLOADING, COMPLETED, FAILED
}
```

#### 4. OnboardingState (Updated)

Add `uploadStates` to track per-image upload progress:

```kotlin
data class OnboardingState(
    // ... existing fields unchanged ...
    val portfolioImages: List<String> = emptyList(),
    val uploadStates: List<ImageUploadState> = emptyList(),  // NEW
    val isUploading: Boolean = false,                         // NEW
    val isLoading: Boolean = false,
    val error: String? = null,
    // ... rest unchanged ...
)
```

#### 5. OnboardingViewModel (Updated)

Add image upload orchestration. The ViewModel gains `ImageUploadRepository` and `ImageCompressor` dependencies.

```kotlin
class OnboardingViewModel(
    private val imageUploadRepository: ImageUploadRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {

    // ... existing event handling unchanged ...

    fun submitWithUploads() {
        viewModelScope.launch {
            // Validate fields first
            if (!validateFields()) return@launch

            _state.update { it.copy(isUploading = true, error = null) }

            // Initialize upload states
            val initialUploadStates = _state.value.portfolioImages.map { uri ->
                ImageUploadState(imageUri = uri)
            }
            _state.update { it.copy(uploadStates = initialUploadStates) }

            val uploadedUrls = mutableListOf<String>()

            for ((index, imageUri) in _state.value.portfolioImages.withIndex()) {
                // Read and compress image bytes
                val rawBytes = readImageBytes(imageUri) // platform helper
                if (rawBytes == null) {
                    updateUploadState(index, UploadStatus.FAILED, error = "Failed to read image")
                    _state.update { it.copy(isUploading = false, error = "Failed to read image ${index + 1}") }
                    return@launch
                }

                val compressed = imageCompressor.compress(rawBytes)
                if (compressed == null) {
                    updateUploadState(index, UploadStatus.FAILED, error = "Unsupported image format")
                    _state.update { it.copy(isUploading = false, error = "Image ${index + 1}: unsupported format") }
                    return@launch
                }

                // Upload with progress tracking
                updateUploadState(index, UploadStatus.UPLOADING)
                var uploadFailed = false

                imageUploadRepository.uploadImage(compressed, "portfolio_$index.jpg")
                    .collect { progress ->
                        when (progress) {
                            is UploadProgress.InProgress -> {
                                updateUploadProgress(index, progress.percentage)
                            }
                            is UploadProgress.Completed -> {
                                updateUploadState(index, UploadStatus.COMPLETED, resultUrl = progress.imageUrl)
                                uploadedUrls.add(progress.imageUrl)
                            }
                            is UploadProgress.Failed -> {
                                updateUploadState(index, UploadStatus.FAILED, error = progress.error)
                                uploadFailed = true
                            }
                        }
                    }

                if (uploadFailed) {
                    _state.update {
                        it.copy(
                            isUploading = false,
                            error = "Failed to upload image ${index + 1}. Please retry."
                        )
                    }
                    return@launch
                }
            }

            // All uploads succeeded — proceed with registration
            _state.update { it.copy(isUploading = false, isLoading = true) }
            // ... send registration request with uploadedUrls ...
        }
    }
}
```

#### 6. ImageUploadResponseDto (New)

```kotlin
@Serializable
data class ImageUploadResponseDto(
    val imageUrl: String
)
```

#### 7. DI Registration (AppModule.kt updates)

```kotlin
// New registrations
singleOf(::ImageCompressor)
singleOf(::ImageUploadRepositoryImpl) bind ImageUploadRepository::class

// Updated OnboardingViewModel with dependencies
viewModel { OnboardingViewModel(get(), get()) }
```

#### 8. UI Hints Component (New)

A small composable that displays supported formats and max file size before image selection, satisfying Requirement 9.4.

```kotlin
@Composable
fun ImageUploadHint() {
    Text(
        text = "Supported: JPEG, PNG, WebP • Max 5 MB per image",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
```

## Data Models

### Backend Changes

| Component | Change |
|---|---|
| `ImageStorageService` | **Replaced** by `FirebaseStorageService` — uploads to Firebase Storage bucket instead of local filesystem |
| `ImageUploadController` | **Updated** — accepts `MultipartFile` instead of JSON body with `base64Data`. Adds size/format validation. Path changes to `/api/images/upload` |
| `SecurityConfig` | **Updated** — `/api/images/**` requires authentication |
| `application.properties` | **Updated** — adds `firebase.credentials.path`, `firebase.storage.bucket`, multipart limits |
| `build.gradle.kts` | **Updated** — adds `firebase-admin:9.4.3` dependency |

### Frontend Changes

| Component | Change |
|---|---|
| `ImageCompressor` | **New** expect/actual — compresses images to JPEG ≤1 MB, scales ≥2048px |
| `ImageUploadRepository` | **New** — Ktor multipart upload with progress Flow |
| `ImageUploadState` | **New** data class — per-image progress/status tracking |
| `UploadProgress` | **New** sealed interface — InProgress/Completed/Failed |
| `ImageUploadResponseDto` | **New** — deserializes `{"imageUrl": "..."}` response |
| `OnboardingState` | **Updated** — adds `uploadStates: List<ImageUploadState>`, `isUploading: Boolean` |
| `OnboardingViewModel` | **Updated** — gains `ImageUploadRepository` + `ImageCompressor` deps, `submitWithUploads()` method |
| `AppModule.kt` | **Updated** — registers `ImageCompressor`, `ImageUploadRepository`, updated `OnboardingViewModel` factory |

### New Backend Configuration

```properties
# Firebase Storage
firebase.credentials.path=firebase-service-account.json
firebase.storage.bucket=occasi-app.firebasestorage.app

# Multipart upload limits
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB
```

### New Backend Dependency

```kotlin
implementation("com.google.firebase:firebase-admin:9.4.3")
```


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Upload response contains unique URL with correct path prefix

*For any* valid image file (≤5 MB, content type JPEG/PNG/WebP), uploading it to the endpoint shall return a response containing an `imageUrl` string that includes the `images/` path prefix. Furthermore, *for any* two uploads (even with the same original filename), the returned URLs shall be distinct.

**Validates: Requirements 1.4, 2.2, 2.3**

### Property 2: File size validation rejects oversized uploads

*For any* file with size greater than 5 MB, the upload endpoint shall return HTTP 400 with the error message "File size exceeds the 5 MB limit". *For any* file with size ≤5 MB and a valid content type, the endpoint shall not reject it due to size.

**Validates: Requirements 2.4, 9.1**

### Property 3: Content type validation accepts only supported formats

*For any* content type string that is not one of `image/jpeg`, `image/png`, or `image/webp`, the upload endpoint shall return HTTP 400 with the error message "Unsupported image format. Supported formats: JPEG, PNG, WebP". *For any* file with one of the three allowed content types (and valid size), the endpoint shall accept it.

**Validates: Requirements 2.5, 9.2**

### Property 4: Compression produces JPEG output within size and dimension constraints

*For any* valid image byte array larger than 1 MB, the compressor shall produce output that is: (a) in JPEG format (starts with 0xFF 0xD8 magic bytes), (b) ≤1 MB in size, and (c) has no dimension exceeding 2048 pixels on either axis.

**Validates: Requirements 4.2, 4.4, 9.3**

### Property 5: Small image passthrough

*For any* byte array with size ≤1 MB, the compressor shall return the exact same byte array without modification.

**Validates: Requirements 4.3**

### Property 6: Corrupt or non-image input returns null

*For any* byte array that does not represent a valid image (random bytes, empty array, truncated data), the compressor shall return null.

**Validates: Requirements 4.5**

### Property 7: Upload progress values are bounded 0..100

*For any* image upload (successful or failed), all emitted `InProgress` percentage values shall be integers in the range [0, 100]. A successful upload shall emit a `Completed` state as its final emission.

**Validates: Requirements 5.1, 5.2**

### Property 8: Upload state list matches portfolio images

*For any* OnboardingState with N portfolio images, when the upload sequence begins, the `uploadStates` list shall have exactly N entries, each with `imageUri` matching the corresponding portfolio image URI, and `isUploading` shall be true while any upload is in progress.

**Validates: Requirements 5.4, 6.4**

### Property 9: Successful upload sequence preserves URLs in registration

*For any* set of N portfolio images where all uploads succeed, the registration request shall contain exactly N URLs matching the URLs returned by the upload responses, and the registration API call shall occur only after all N uploads have completed.

**Validates: Requirements 6.1, 6.2**

### Property 10: Upload failure stops sequence immediately

*For any* upload sequence of N images where image at index K (0 ≤ K < N) fails, no upload for images at indices > K shall be attempted, and the ViewModel shall set `isUploading` to false and `error` to a message identifying the failed image.

**Validates: Requirements 6.3**

## Error Handling

### Backend Error Handling

| Scenario | HTTP Status | Response Body |
|---|---|---|
| Missing or empty `file` field | 400 Bad Request | `{"error": "No image file provided"}` |
| Unsupported content type | 400 Bad Request | `{"error": "Unsupported image format. Supported formats: JPEG, PNG, WebP"}` |
| File exceeds 5 MB | 400 Bad Request | `{"error": "File size exceeds the 5 MB limit"}` |
| Missing/invalid JWT token | 401 Unauthorized | `{"error": "Authentication required"}` |
| Firebase Storage upload failure | 500 Internal Server Error | `{"error": "Failed to upload image. Please try again."}` |
| Firebase credentials missing at startup | Startup failure | Log: "Firebase service account credentials not found at: {path}" |

Error handling in `ImageUploadController`:
- Validate file presence → 400 before any processing
- Validate content type → 400 before upload
- Validate file size → 400 before upload
- Catch all exceptions from `FirebaseStorageService.upload()` → 500
- Spring's `MaxUploadSizeExceededException` handled by `GlobalExceptionHandler` → 400

### Frontend Error Handling

- **Image compression failure**: `ImageCompressor.compress()` returns null → ViewModel sets error "Image {N}: unsupported format" and stops upload sequence
- **Image read failure**: Platform `readImageBytes()` returns null → ViewModel sets error "Failed to read image {N}"
- **Upload network error**: Ktor throws on connection failure → `UploadProgress.Failed` emitted with "Network error" message
- **Upload HTTP error**: Non-200 response → error message extracted from response body
- **401 during upload**: Handled by existing ApiClient interceptor — attempts token refresh and retry once
- **Gallery picker cancellation**: Returns null → ViewModel ignores (no-op)
- **Duplicate submission prevention**: Submit button disabled while `isUploading` or `isLoading` is true

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` for both backend (JVM) and frontend (KMP common).

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each property test is tagged with a comment referencing the design property:
- Tag format: **Feature: image-handling, Property {number}: {property_text}**

### Unit Tests

Unit tests cover specific examples, edge cases, and integration points:

**Backend:**
- `FirebaseStorageService`: Integration test with mock Firebase bucket — upload returns valid URL
- `ImageUploadController`: Test empty file → 400, missing file → 400, Firebase failure → 500
- `SecurityConfig`: Test `/api/images/upload` requires auth (401 without token, 200 with valid token)
- Startup failure test: Missing credentials file prevents application context from loading

**Frontend:**
- `OnboardingViewModel`: Test `submitWithUploads` with valid state and mocked successful uploads → navigation occurs
- `OnboardingViewModel`: Test duplicate submission prevention — second call while uploading is no-op
- `ImageUploadRepository`: Test with mocked 401 response → verify retry behavior
- `ImageCompressor`: Platform-specific tests with known test images

### Property Tests

Each correctness property maps to a single property-based test:

| Property | Test Location | Generator Strategy |
|---|---|---|
| P1: Upload response uniqueness + path prefix | `ImageUploadControllerPropertyTest` | Generate random valid image bytes (small JPEGs), upload multiple times, verify unique URLs with "images/" prefix |
| P2: File size validation | `ImageUploadControllerPropertyTest` | Generate random byte arrays of sizes around 5 MB boundary (4.5–5.5 MB), verify accept/reject |
| P3: Content type validation | `ImageUploadControllerPropertyTest` | Generate random MIME type strings from a pool of valid + invalid types, verify accept/reject |
| P4: Compression output constraints | `ImageCompressorPropertyTest` | Generate random valid Bitmap/UIImage bytes >1 MB with various dimensions, verify output is JPEG ≤1 MB with dims ≤2048 |
| P5: Small image passthrough | `ImageCompressorPropertyTest` | Generate random byte arrays <1 MB, verify identity |
| P6: Corrupt input rejection | `ImageCompressorPropertyTest` | Generate random non-image byte arrays, verify null return |
| P7: Upload progress bounds | `ImageUploadRepositoryPropertyTest` | Mock HTTP responses with various content lengths, collect progress emissions, verify 0..100 range |
| P8: Upload state list consistency | `OnboardingViewModelPropertyTest` | Generate random lists of image URIs (1–10), trigger upload, verify uploadStates length and URIs match |
| P9: Upload-then-register URL preservation | `OnboardingViewModelPropertyTest` | Generate random image lists, mock uploads returning random URLs, verify registration request contains exact URLs |
| P10: Fail-fast on upload failure | `OnboardingViewModelPropertyTest` | Generate random failure index K in 0..N-1, verify uploads stop at K and error identifies image K+1 |

### Test Organization

```
Backend:
  application/src/test/kotlin/com/occasi/application/
    controller/ImageUploadControllerPropertyTest.kt  — Properties 1, 2, 3
    controller/ImageUploadControllerTest.kt           — Edge cases, auth tests
    service/FirebaseStorageServiceTest.kt             — Integration test with mock bucket

Frontend:
  Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/
    data/repository/ImageUploadRepositoryPropertyTest.kt  — Property 7
    platform/ImageCompressorPropertyTest.kt               — Properties 4, 5, 6
    presentation/onboarding/OnboardingViewModelPropertyTest.kt — Properties 8, 9, 10
```
