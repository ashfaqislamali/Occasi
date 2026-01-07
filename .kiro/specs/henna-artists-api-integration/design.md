# Design Document: Henna Artists API Integration

## Overview

This design integrates the backend Henna Artists API with the Occasi mobile app using clean architecture principles. The implementation follows the existing patterns in the codebase: Ktor for networking, Koin for dependency injection, and MVVM for presentation layer.

The solution involves:
1. Creating a DTO and mapper for API responses
2. Implementing a repository for data access
3. Creating a shared ViewModel for artist data
4. Updating Home and Browse screens to use real data with shimmer loading states

## Architecture

```mermaid
flowchart TB
    subgraph Presentation
        HS[HomeScreen]
        ALS[ArtistsListScreen]
        VM[HennaArtistsViewModel]
        SC[ShimmerCard]
    end
    
    subgraph Domain
        REPO_IF[HennaArtistRepository Interface]
        MODEL[HennaArtist Domain Model]
        UC[GetHennaArtistsUseCase]
    end
    
    subgraph Data
        REPO[HennaArtistRepositoryImpl]
        DTO[HennaArtistDto]
        MAPPER[HennaArtistMapper]
        API[ApiClient]
    end
    
    subgraph Backend
        BE[Spring Boot API]
    end
    
    HS --> VM
    ALS --> VM
    VM --> UC
    UC --> REPO_IF
    REPO_IF -.-> REPO
    REPO --> API
    REPO --> MAPPER
    API --> BE
    MAPPER --> DTO
    MAPPER --> MODEL
    
    HS --> SC
    ALS --> SC
```

## Components and Interfaces

### 1. Data Layer

#### HennaArtistDto
```kotlin
// Location: data/remote/dto/HennaArtistDto.kt
@Serializable
data class HennaArtistDto(
    val id: Long,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val cityName: String,
    val location: String,
    val rating: Short,
    val reviews: Int,
    val coverImage: String?,
    val startingPrice: Int,
    val designs: List<HennaDesignDto> = emptyList()
)

@Serializable
data class HennaDesignDto(
    val id: Long,
    val name: String,
    val price: Int,
    val imageUrl: String?
)
```

#### HennaArtistMapper
```kotlin
// Location: data/mapper/HennaArtistMapper.kt
fun HennaArtistDto.toDomain(): HennaArtist = HennaArtist(
    id = id,
    name = name,
    location = location,
    rating = rating.toFloat(),
    reviewCount = reviews,
    startingPrice = startingPrice,
    coverImage = coverImage ?: "",
    isPopular = rating >= 4 && reviews >= 100
)

fun List<HennaArtistDto>.toDomain(): List<HennaArtist> = map { it.toDomain() }
```

#### HennaArtistRepositoryImpl
```kotlin
// Location: data/repository/HennaArtistRepositoryImpl.kt
class HennaArtistRepositoryImpl(
    private val apiClient: ApiClient
) : HennaArtistRepository {
    
    override suspend fun getHennaArtists(): Result<List<HennaArtist>> {
        return try {
            val dtos: List<HennaArtistDto> = apiClient.get("henna-artists")
            Result.success(dtos.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### 2. Domain Layer

#### HennaArtist Domain Model
```kotlin
// Location: domain/model/HennaArtist.kt
data class HennaArtist(
    val id: Long,
    val name: String,
    val location: String,
    val rating: Float,
    val reviewCount: Int,
    val startingPrice: Int,
    val coverImage: String,
    val isPopular: Boolean
)
```

#### HennaArtistRepository Interface
```kotlin
// Location: domain/repository/HennaArtistRepository.kt
interface HennaArtistRepository {
    suspend fun getHennaArtists(): Result<List<HennaArtist>>
}
```

#### GetHennaArtistsUseCase
```kotlin
// Location: domain/usecase/GetHennaArtistsUseCase.kt
class GetHennaArtistsUseCase(
    private val repository: HennaArtistRepository
) {
    suspend operator fun invoke(): Result<List<HennaArtist>> {
        return repository.getHennaArtists()
    }
}
```

### 3. Presentation Layer

#### HennaArtistsUiState
```kotlin
// Location: presentation/henna/HennaArtistsUiState.kt
sealed class HennaArtistsUiState {
    object Loading : HennaArtistsUiState()
    data class Success(val artists: List<HennaArtist>) : HennaArtistsUiState()
    data class Error(val message: String) : HennaArtistsUiState()
}
```

#### HennaArtistsViewModel
```kotlin
// Location: presentation/henna/HennaArtistsViewModel.kt
class HennaArtistsViewModel(
    private val getHennaArtistsUseCase: GetHennaArtistsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<HennaArtistsUiState>(HennaArtistsUiState.Loading)
    val uiState: StateFlow<HennaArtistsUiState> = _uiState.asStateFlow()
    
    private var cachedArtists: List<HennaArtist> = emptyList()
    
    init {
        loadArtists()
    }
    
    fun loadArtists() {
        viewModelScope.launch {
            if (cachedArtists.isEmpty()) {
                _uiState.value = HennaArtistsUiState.Loading
            }
            
            getHennaArtistsUseCase()
                .onSuccess { artists ->
                    cachedArtists = artists
                    _uiState.value = HennaArtistsUiState.Success(artists)
                }
                .onFailure { error ->
                    _uiState.value = HennaArtistsUiState.Error(
                        error.message ?: "Failed to load artists"
                    )
                }
        }
    }
    
    fun retry() {
        loadArtists()
    }
}
```

#### ShimmerArtistCard Component
```kotlin
// Location: presentation/components/ShimmerArtistCard.kt
@Composable
fun ShimmerArtistCard() {
    // Shimmer effect matching ArtistCard layout
    // - 80dp image placeholder with shimmer
    // - Text placeholders for name, location, rating, price
}

@Composable
fun ShimmerFeaturedMehndiCard() {
    // Shimmer effect matching FeaturedMehndiCard layout
    // - Full card image placeholder with shimmer
    // - Bottom info bar placeholder
}
```

### 4. Dependency Injection Updates

```kotlin
// Updates to: di/AppModule.kt
val appModule = module {
    // ... existing bindings
    
    // Henna Artists
    singleOf(::HennaArtistRepositoryImpl) bind HennaArtistRepository::class
    singleOf(::GetHennaArtistsUseCase)
    viewModelOf(::HennaArtistsViewModel)
}
```

## Data Models

### API Response Structure
```json
[
  {
    "id": 1,
    "name": "Priya Sharma",
    "email": "priya@example.com",
    "mobileNumber": "+91-9876543210",
    "cityName": "Mumbai",
    "location": "Andheri West, Mumbai",
    "rating": 5,
    "reviews": 234,
    "coverImage": "https://example.com/image.jpg",
    "startingPrice": 500,
    "designs": []
  }
]
```

### Domain Model
| Field | Type | Description |
|-------|------|-------------|
| id | Long | Unique identifier |
| name | String | Artist's display name |
| location | String | Full location (used instead of cityName) |
| rating | Float | Rating out of 5 |
| reviewCount | Int | Number of reviews |
| startingPrice | Int | Minimum price in INR |
| coverImage | String | URL to cover image |
| isPopular | Boolean | Derived: rating >= 4 && reviews >= 100 |

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Repository Success Handling
*For any* valid API response containing a list of henna artists, the repository SHALL return a Success result containing the same number of domain models as DTOs in the response.
**Validates: Requirements 1.2, 1.4**

### Property 2: DTO to Domain Mapping Round-Trip
*For any* valid HennaArtistDto, mapping to domain and comparing essential fields (id, name, location, rating, reviews, startingPrice) SHALL preserve all values correctly.
**Validates: Requirements 4.2, 4.3**

### Property 3: Home Screen Displays Maximum 3 Artists
*For any* list of N artists (where N >= 0), the Home Screen SHALL display exactly min(N, 3) artist cards.
**Validates: Requirements 2.3**

### Property 4: Browse Screen Displays All Artists
*For any* list of N artists (where N >= 0), the Browse Screen SHALL display exactly N artist cards.
**Validates: Requirements 3.3**

### Property 5: Artist Card Shows Correct Fields
*For any* HennaArtist domain model, the displayed card SHALL contain the artist's name, location (not cityName), rating, reviewCount, and startingPrice.
**Validates: Requirements 2.5**

### Property 6: ViewModel Preserves Data During Refresh
*For any* refresh operation while in Success state with cached data, the ViewModel SHALL maintain the previous Success state until new data arrives or an error occurs.
**Validates: Requirements 5.4**

## Error Handling

| Error Type | Handling Strategy |
|------------|-------------------|
| Network Error | Display error message with retry button |
| Timeout | Display "Connection timed out" with retry |
| Server Error (5xx) | Display "Server error" with retry |
| Empty Response | Display empty state (no artists available) |
| Parse Error | Display generic error with retry |

### Error State UI
- Error message displayed in place of artist cards
- Retry button to re-attempt the API call
- Previous data preserved if available (for refresh failures)

## Testing Strategy

### Unit Tests
- Repository returns Success for valid API responses
- Repository returns Failure for network errors
- Mapper correctly transforms DTO to domain model
- Mapper handles null optional fields with defaults
- ViewModel initializes in Loading state
- ViewModel transitions to Success state on successful fetch
- ViewModel transitions to Error state on failed fetch
- ViewModel retry triggers new fetch

### Property-Based Tests
Using a property-based testing library (e.g., Kotest property testing):

1. **Property 1**: Generate random lists of valid DTOs, verify repository returns Success with matching count
2. **Property 2**: Generate random valid DTOs, verify mapping preserves all essential fields
3. **Property 3**: Generate random artist lists of varying sizes, verify Home displays min(N, 3)
4. **Property 4**: Generate random artist lists, verify Browse displays all N artists
5. **Property 5**: Generate random HennaArtist models, verify card data binding includes all required fields
6. **Property 6**: Generate random Success states, simulate refresh, verify cached data preserved

### Test Configuration
- Minimum 100 iterations per property test
- Each test tagged with: **Feature: henna-artists-api-integration, Property {N}: {description}**
