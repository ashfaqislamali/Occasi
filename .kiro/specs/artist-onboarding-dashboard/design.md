# Design Document: Artist Onboarding Dashboard

## Overview

This design simplifies the artist onboarding flow from a complex design-upload system (with price, complexity, tags, name per design) to a streamlined portfolio-image-only upload, wires it end-to-end to the backend, and adds an "Artist Portfolio" section to the artist detail screen. The backend gains a new `ArtistPortfolioImage` JPA entity, a `POST /images/upload` endpoint for base64 image persistence, and an updated `POST /henna-artists` registration contract that accepts `portfolioImageUrls` instead of nested design objects. The DataSeeder is cleaned up to remove artist/design seeding while keeping invitation card seeding intact.

### Key Design Decisions

1. **Separate `ArtistPortfolioImage` entity**: Portfolio images are stored as a new entity with only `id`, `imageUrl`, and an artist foreign key. This keeps them completely separate from `HennaDesign` (admin-curated, priced designs). The main design catalog is unaffected.

2. **Base64 image upload for MVP**: Images are sent as base64-encoded strings in a JSON body to `POST /images/upload`. The backend decodes and writes them to the local filesystem under `./data/uploads/`, returning a URL like `/uploads/{filename}`. This avoids multipart complexity for MVP.

3. **Static file serving via Spring resource handler**: A `WebMvcConfigurer` bean maps `/uploads/**` to the `./data/uploads/` directory. The SecurityConfig permits `/uploads/**` and `/images/**` without authentication.

4. **Simplified OnboardingState**: The frontend `OnboardingState` replaces `designs: List<DesignItem>` with `portfolioImages: List<String>` (image URIs from the gallery picker). The complex `DesignItem` data class and all design-related events are removed.

5. **Platform expect/actual for gallery picker**: KMP's expect/actual mechanism provides `ImagePicker` on each platform. Android uses `ActivityResultContracts.GetContent()`, iOS uses `PHPickerViewController`. The common layer gets image bytes back.

6. **Sequential upload then register**: On submit, the ViewModel uploads each image to `POST /images/upload` sequentially, collects the returned URLs, then sends a single `POST /henna-artists` with all URLs. If any upload fails, the process stops and shows an error.

## Architecture

### Backend Architecture

```mermaid
graph TD
    subgraph "Spring Boot Backend"
        A[SecurityFilterChain] --> B[HennaArtistController]
        A --> C[ImageUploadController]
        B --> D[HennaArtistService]
        C --> E[ImageStorageService]
        D --> F[HennaArtistRepository]
        D --> G[ArtistPortfolioImageRepository]
        E --> H[Local Filesystem ./data/uploads/]
    end

    subgraph "Static Serving"
        I[WebMvcConfigurer] --> H
    end
```

### Image Upload & Registration Flow

```mermaid
sequenceDiagram
    participant App as Mobile App
    participant VM as OnboardingViewModel
    participant API as ApiClient
    participant IC as ImageUploadController
    participant IS as ImageStorageService
    participant AC as HennaArtistController
    participant AS as HennaArtistService

    Note over App: Artist fills personal info + selects images
    App->>VM: addPortfolioImage(uri)
    VM->>VM: Store URI in OnboardingState.portfolioImages

    Note over App: Artist taps "Continue"
    App->>VM: submitProfile()
    VM->>VM: Validate fields + at least 1 image

    loop For each portfolio image
        VM->>API: POST /images/upload {base64Data, fileName}
        API->>IC: Forward
        IC->>IS: store(base64Data, fileName)
        IS->>IS: Decode base64, write to ./data/uploads/
        IS-->>IC: /uploads/{uuid}.jpg
        IC-->>API: {imageUrl: "/uploads/{uuid}.jpg"}
        API-->>VM: imageUrl
    end

    VM->>API: POST /henna-artists {name, email, mobileNumber, portfolioImageUrls}
    API->>AC: Forward
    AC->>AS: registerArtist(request)
    AS->>AS: Create HennaArtist + ArtistPortfolioImage entities
    AS-->>AC: HennaArtist with id
    AC-->>API: 201 Created
    API-->>VM: Success
    VM->>App: Navigate to Home
```

### Frontend Architecture

```mermaid
graph TD
    subgraph "KMP Compose Frontend"
        A[OnboardingScreen] --> B[OnboardingViewModel]
        B --> C[ApiClient]
        C --> D[POST /images/upload]
        C --> E[POST /henna-artists]
        B --> F[ImagePicker expect/actual]
    end

    subgraph "Artist Detail"
        G[HennaArtistDetailScreen] --> H[ArtistDetailViewModel]
        H --> I[HennaArtistRepository]
        I --> C
    end
```

## Components and Interfaces

### Backend Components

#### 1. ArtistPortfolioImage Entity (New)

```kotlin
@Entity
data class ArtistPortfolioImage(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var imageUrl: String
) {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id")
    @JsonBackReference("artist-portfolio")
    var artist: HennaArtist? = null
}
```

#### 2. HennaArtist Entity (Updated)

Add a new `@OneToMany` relationship for portfolio images alongside the existing `designs` relationship:

```kotlin
@Entity
data class HennaArtist(
    // ... existing fields unchanged ...
) {
    @OneToMany(mappedBy = "artist", cascade = [CascadeType.ALL])
    @JsonManagedReference
    var designs: List<HennaDesign> = ArrayList()

    @OneToMany(mappedBy = "artist", cascade = [CascadeType.ALL])
    @JsonManagedReference("artist-portfolio")
    var portfolioImages: List<ArtistPortfolioImage> = ArrayList()
}
```

#### 3. ArtistPortfolioImageRepository (New)

```kotlin
@Repository
interface ArtistPortfolioImageRepository : JpaRepository<ArtistPortfolioImage, Long> {
    fun findByArtistId(artistId: Long): List<ArtistPortfolioImage>
}
```

#### 4. ImageStorageService (New)

```kotlin
@Service
class ImageStorageService {
    private val uploadDir = Path("./data/uploads")

    @PostConstruct
    fun init() { Files.createDirectories(uploadDir) }

    fun store(base64Data: String, originalFileName: String?): String {
        val bytes = Base64.getDecoder().decode(base64Data)
        val extension = originalFileName?.substringAfterLast('.', "jpg") ?: "jpg"
        val fileName = "${UUID.randomUUID()}.$extension"
        Files.write(uploadDir.resolve(fileName), bytes)
        return "/uploads/$fileName"
    }
}
```

#### 5. ImageUploadController (New)

```kotlin
@RestController
@RequestMapping("/images")
class ImageUploadController(private val imageStorageService: ImageStorageService) {

    @PostMapping("/upload")
    fun uploadImage(@RequestBody request: ImageUploadRequest): ResponseEntity<ImageUploadResponse> {
        val imageUrl = imageStorageService.store(request.base64Data, request.fileName)
        return ResponseEntity.ok(ImageUploadResponse(imageUrl = imageUrl))
    }
}

data class ImageUploadRequest(val base64Data: String, val fileName: String? = null)
data class ImageUploadResponse(val imageUrl: String)
```

#### 6. HennaArtistService (Updated)

Update `registerArtist` to accept a DTO with portfolio image URLs instead of nested `HennaDesign` objects:

```kotlin
fun registerArtist(request: ArtistRegistrationRequest): HennaArtist {
    val artist = HennaArtist(
        name = request.name,
        email = request.email,
        mobileNumber = request.mobileNumber,
        cityName = request.cityName ?: "Unknown",
        location = request.location ?: "Unknown"
    )
    val portfolioImages = request.portfolioImageUrls.map { url ->
        ArtistPortfolioImage(imageUrl = url).also { it.artist = artist }
    }
    artist.portfolioImages = portfolioImages
    return repository.save(artist)
}
```

#### 7. HennaArtistController (Updated)

```kotlin
@PostMapping
fun registerArtist(@RequestBody request: ArtistRegistrationRequest): ResponseEntity<Any> {
    if (request.name.isBlank() || request.email.isBlank() || request.mobileNumber.isBlank()) {
        return ResponseEntity.badRequest().body(mapOf("error" to "Name, email, and mobile number are required"))
    }
    val artist = service.registerArtist(request)
    return ResponseEntity.status(201).body(artist)
}
```

#### 8. Backend DTOs (New)

```kotlin
data class ArtistRegistrationRequest(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val cityName: String? = null,
    val location: String? = null,
    val portfolioImageUrls: List<String> = emptyList()
)
```

#### 9. WebMvcConfigurer for Static Files (New)

```kotlin
@Configuration
class WebConfig : WebMvcConfigurer {
    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        registry.addResourceHandler("/uploads/**")
            .addResourceLocations("file:./data/uploads/")
    }
}
```

#### 10. SecurityConfig (Updated)

Add `/uploads/**` and `/images/**` to permitted endpoints:

```kotlin
.requestMatchers("/uploads/**").permitAll()
.requestMatchers("/images/**").permitAll()
```

#### 11. DataSeeder (Updated)

Remove the `initDatabase` bean that seeds artists and designs. Keep the `initInvitationCards` bean unchanged.

### Frontend Components

#### 1. OnboardingState (Simplified)

```kotlin
data class OnboardingState(
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val portfolioImages: List<String> = emptyList(), // image URIs from gallery
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface OnboardingEvent {
    data class UpdateFullName(val name: String) : OnboardingEvent
    data class UpdatePhoneNumber(val number: String) : OnboardingEvent
    data class UpdateEmail(val email: String) : OnboardingEvent
    data class AddPortfolioImage(val imageUri: String) : OnboardingEvent
    data class RemovePortfolioImage(val imageUri: String) : OnboardingEvent
    data object SubmitProfile : OnboardingEvent
}
```

Removed: `DesignItem`, `availableTags`, all design-related events (AddDesign, RemoveDesign, UpdateDesignName, UpdateDesignComplexity, UpdateDesignTags, UpdateDesignPrice, UpdateDesignImage).

#### 2. OnboardingViewModel (Simplified)

```kotlin
class OnboardingViewModel(
    private val apiClient: ApiClient
) : ViewModel() {
    // No longer needs TagRepository
    // Handles: addPortfolioImage, removePortfolioImage, submitProfile
    // submitProfile: validate → upload images → register artist → navigate Home
}
```

#### 3. ArtistRegistrationRequestDto (New)

```kotlin
@Serializable
data class ArtistRegistrationRequestDto(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val portfolioImageUrls: List<String> = emptyList()
)
```

#### 4. ImageUploadRequestDto / ImageUploadResponseDto (New)

```kotlin
@Serializable
data class ImageUploadRequestDto(
    val base64Data: String,
    val fileName: String? = null
)

@Serializable
data class ImageUploadResponseDto(
    val imageUrl: String
)
```

#### 5. HennaArtistDto (Updated)

Add `portfolioImages` field:

```kotlin
@Serializable
data class HennaArtistDto(
    // ... existing fields ...
    val portfolioImages: List<PortfolioImageDto> = emptyList()
)

@Serializable
data class PortfolioImageDto(
    val id: Long,
    val imageUrl: String
)
```

#### 6. HennaArtist Domain Model (Updated)

```kotlin
data class HennaArtist(
    // ... existing fields ...
    val portfolioImageUrls: List<String> = emptyList()
)
```

#### 7. HennaArtistMapper (Updated)

```kotlin
fun HennaArtistDto.toDomain(): HennaArtist = HennaArtist(
    // ... existing mappings ...
    portfolioImageUrls = portfolioImages.map { it.imageUrl }
)
```

#### 8. ArtistDetailUiState (Updated)

```kotlin
sealed interface ArtistDetailUiState {
    data object Loading : ArtistDetailUiState
    data class Success(
        val artist: HennaArtist,
        val artistDesigns: List<HennaDesign> = emptyList(),
        val similarArtists: List<HennaArtist> = emptyList(),
        val portfolioImages: List<String> = emptyList()
    ) : ArtistDetailUiState
    data class Error(val message: String) : ArtistDetailUiState
}
```

#### 9. UI Components (Replaced/New)

- **Remove**: `DesignUploadCard`, `DesignPortfolioSection`, `TagMultiSelectDropdown`, `PriceChip`, `DashedAddDesignButton`
- **New**: `PortfolioImageGrid` — a simple grid of image thumbnails with add/remove capability
- **New**: `ArtistPortfolioSection` — composable for the artist detail screen showing portfolio images in a grid
- **Updated**: `OnboardingScreen` — uses `PortfolioImageGrid` instead of `DesignPortfolioSection`
- **Updated**: `HennaArtistDetailScreen` — adds `ArtistPortfolioSection` between the Book button and the existing gallery

#### 10. ImagePicker (expect/actual, New)

```kotlin
// commonMain
expect class ImagePicker {
    fun pickImage(onResult: (ByteArray?) -> Unit)
}
```

- **Android**: Uses `ActivityResultContracts.GetContent("image/*")`, reads bytes from content URI
- **iOS**: Uses `PHPickerViewController`, reads bytes from selected asset

## Data Models

### Backend — New Entity

| Entity | Fields |
|---|---|
| `ArtistPortfolioImage` | `id: Long` (auto), `imageUrl: String`, `artist: HennaArtist` (ManyToOne) |

### Backend — Updated Entity

| Entity | Change |
|---|---|
| `HennaArtist` | Add `portfolioImages: List<ArtistPortfolioImage>` (OneToMany, cascade ALL) |

### Backend — New DTOs

| DTO | Fields |
|---|---|
| `ArtistRegistrationRequest` | `name`, `email`, `mobileNumber`, `cityName?`, `location?`, `portfolioImageUrls: List<String>` |
| `ImageUploadRequest` | `base64Data: String`, `fileName: String?` |
| `ImageUploadResponse` | `imageUrl: String` |

### Frontend — Updated Models

| Model | Change |
|---|---|
| `OnboardingState` | Replace `designs: List<DesignItem>` with `portfolioImages: List<String>`. Remove `availableTags`. |
| `HennaArtist` (domain) | Add `portfolioImageUrls: List<String>` |
| `HennaArtistDto` | Add `portfolioImages: List<PortfolioImageDto>` |
| `ArtistDetailUiState.Success` | Add `portfolioImages: List<String>` |

### Frontend — New DTOs

| DTO | Fields |
|---|---|
| `ArtistRegistrationRequestDto` | `name`, `email`, `mobileNumber`, `portfolioImageUrls: List<String>` |
| `ImageUploadRequestDto` | `base64Data: String`, `fileName: String?` |
| `ImageUploadResponseDto` | `imageUrl: String` |
| `PortfolioImageDto` | `id: Long`, `imageUrl: String` |


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Submission validation rejects incomplete profiles

*For any* OnboardingState where at least one of fullName, phoneNumber, or email is blank, OR where portfolioImages is empty, calling submitProfile shall not trigger any API call and shall set an error message in the state.

**Validates: Requirements 1.6, 1.7, 3.4**

### Property 2: Portfolio image list add/remove consistency

*For any* OnboardingState with N portfolio images (N ≥ 0), adding a new image URI shall result in exactly N+1 images with the new URI present. For any state with N portfolio images (N ≥ 1), removing an existing image URI shall result in exactly N-1 images with the removed URI absent.

**Validates: Requirements 2.3, 2.4, 3.3**

### Property 3: Image storage round-trip

*For any* valid base64-encoded byte sequence, storing it via ImageStorageService and then reading the file at the returned path shall yield the exact same bytes after decoding.

**Validates: Requirements 2.6, 2.8, 2.9**

### Property 4: Portfolio images excluded from design catalog

*For any* artist registered with portfolio images, querying the design listing endpoint (`GET /designs`) shall return zero results that reference any of that artist's portfolio image URLs. Portfolio images shall only be accessible through the artist's own record.

**Validates: Requirements 6.1, 6.3**

### Property 5: Artist registration round-trip

*For any* valid ArtistRegistrationRequest with non-blank name, email, mobileNumber, and a list of portfolio image URLs, registering the artist via `POST /henna-artists` and then fetching the artist by the returned ID shall yield an artist with the same name, email, mobileNumber, and the same set of portfolio image URLs.

**Validates: Requirements 7.1, 7.2, 7.5**

### Property 6: Missing required fields return 400

*For any* ArtistRegistrationRequest where at least one of name, email, or mobileNumber is blank, the `POST /henna-artists` endpoint shall return a 400 status code with a descriptive error message.

**Validates: Requirements 7.3**

### Property 7: Default values for optional fields

*For any* valid ArtistRegistrationRequest that omits cityName and location, the created HennaArtist entity shall have cityName and location set to their default values (not null or blank).

**Validates: Requirements 7.4**

### Property 8: ArtistRegistrationRequestDto serialization round-trip

*For any* valid ArtistRegistrationRequestDto with non-blank name, email, mobileNumber, and any list of portfolio image URL strings, serializing to JSON and then deserializing shall produce an equivalent DTO.

**Validates: Requirements 8.1, 8.3**

### Property 9: OnboardingState to DTO mapping preserves all fields

*For any* valid OnboardingState with non-blank fullName, phoneNumber, email, and a non-empty list of portfolio image URIs, mapping to ArtistRegistrationRequestDto shall produce a DTO where name equals fullName, mobileNumber equals phoneNumber, email equals email, and portfolioImageUrls equals the portfolio image list.

**Validates: Requirements 8.2**

### Property 10: Submission state lifecycle

*For any* OnboardingState, when submitProfile is called and passes validation, the state shall transition to isLoading=true. When the API returns success, isLoading shall become false and navigation shall occur. When the API returns an error, isLoading shall become false and error shall contain the error message.

**Validates: Requirements 1.2, 1.4**

## Error Handling

### Backend Error Handling

| Scenario | HTTP Status | Response Body |
|---|---|---|
| Missing required registration field (name, email, mobileNumber) | 400 Bad Request | `{"error": "Name, email, and mobile number are required"}` |
| Invalid base64 data in image upload | 400 Bad Request | `{"error": "Invalid image data"}` |
| Image storage write failure (disk full, permissions) | 500 Internal Server Error | `{"error": "Failed to store image"}` |
| Artist not found by ID | 404 Not Found | `{"error": "Henna artist with id X not found"}` |

Error handling in `ImageUploadController`:
- Catch `IllegalArgumentException` from Base64 decoding → 400
- Catch `IOException` from file write → 500

Error handling in `HennaArtistController`:
- Validate required fields before calling service → 400
- Existing 404 handling for `getArtistById` remains unchanged

### Frontend Error Handling

- **Validation errors**: Displayed via `OnboardingState.error` — checked before any API call
- **Image upload failure**: Each image upload is wrapped in try/catch. On failure, the error message identifies the failed image index (e.g., "Failed to upload image 2 of 3")
- **Registration API failure**: Caught in ViewModel, error message set in state, isLoading reset to false
- **Network connectivity**: Ktor client throws on connection failure; caught and surfaced as "Unable to connect. Please check your internet connection."
- **Gallery picker cancellation**: No-op — the picker returns null, ViewModel ignores it

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` for both backend (JVM) and frontend (KMP common).

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each property test must be tagged with a comment referencing the design property:
- Tag format: **Feature: artist-onboarding-dashboard, Property {number}: {property_text}**

### Unit Tests

Unit tests cover specific examples, edge cases, and integration points:

- **Backend**:
  - `ImageStorageService`: Test with a known base64 string, verify file exists and content matches
  - `HennaArtistService.registerArtist`: Test with valid request, verify artist and portfolio images are persisted
  - `HennaArtistController`: Test 400 response for missing fields
  - `DataSeeder`: Verify no artists are seeded, invitation cards still seeded

- **Frontend**:
  - `OnboardingViewModel`: Test submitProfile with valid state (mock API), verify navigation
  - `OnboardingViewModel`: Test submitProfile with invalid state, verify error message
  - `OnboardingViewModel`: Test image upload failure handling
  - `ArtistDetailViewModel`: Test portfolio images populated in Success state

### Property Tests

Each correctness property maps to a single property-based test:

| Property | Test Location | Generator Strategy |
|---|---|---|
| P1: Submission validation | `OnboardingViewModelPropertyTest` | Generate OnboardingState with random blank/non-blank field combinations |
| P2: Portfolio image list management | `OnboardingStatePropertyTest` | Generate random URI lists, random add/remove operations |
| P3: Image storage round-trip | `ImageStorageServicePropertyTest` | Generate random byte arrays, base64 encode them |
| P4: Portfolio images excluded from catalog | `HennaArtistServicePropertyTest` | Register artists with random portfolio URLs, query designs endpoint |
| P5: Artist registration round-trip | `HennaArtistServicePropertyTest` | Generate random valid registration requests |
| P6: Missing fields return 400 | `HennaArtistControllerPropertyTest` | Generate requests with random blank field combinations |
| P7: Default values for optional fields | `HennaArtistServicePropertyTest` | Generate requests with null cityName/location |
| P8: DTO serialization round-trip | `ArtistRegistrationRequestDtoPropertyTest` | Generate random DTOs with Kotest Arb |
| P9: State-to-DTO mapping | `OnboardingMapperPropertyTest` | Generate random valid OnboardingState objects |
| P10: Submission state lifecycle | `OnboardingViewModelPropertyTest` | Generate valid states, mock success/failure API responses |
