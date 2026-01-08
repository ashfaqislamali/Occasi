# Design Document: Henna Designs API Integration

## Overview

This design integrates the backend Henna Designs API with the Occasi mobile app using clean architecture principles. The implementation follows the existing patterns in the codebase: Ktor for networking, Koin for dependency injection, and MVVM for presentation layer.

The solution involves:
1. Creating a DTO and mapper for API responses
2. Implementing a repository for data access
3. Creating a ViewModel for design data with category/complexity/price grouping logic
4. Updating Home Screen to display real designs with enhanced shimmer loading
5. Creating a new All Designs Screen with discovery-focused horizontal carousel sections

## Architecture

```mermaid
flowchart TB
    subgraph Presentation
        HS[HomeScreen]
        ADS[AllDesignsScreen]
        DVM[HennaDesignsViewModel]
        SDC[ShimmerDesignCard]
        DC[DesignCard]
    end
    
    subgraph Domain
        REPO_IF[HennaDesignRepository Interface]
        MODEL[HennaDesign Domain Model]
        UC[GetHennaDesignsUseCase]
    end
    
    subgraph Data
        REPO[HennaDesignRepositoryImpl]
        DTO[HennaDesignDto]
        MAPPER[HennaDesignMapper]
        API[ApiClient]
    end
    
    subgraph Backend
        BE[Spring Boot API /designs]
    end
    
    HS --> DVM
    ADS --> DVM
    DVM --> UC
    UC --> REPO_IF
    REPO_IF -.-> REPO
    REPO --> API
    REPO --> MAPPER
    API --> BE
    MAPPER --> DTO
    MAPPER --> MODEL
    
    HS --> SDC
    ADS --> SDC
    HS --> DC
    ADS --> DC
```

## Components and Interfaces

### 1. Data Layer

#### HennaDesignDto
```kotlin
// Location: data/remote/dto/HennaDesignDto.kt
@Serializable
data class HennaDesignDto(
    val id: Long,
    val imageUrl: String,
    val price: Int,
    val complexity: String,  // "Simple", "Mid", "Complex"
    val category: String,    // "Bridal", "Party", "Festival", "Traditional", "Arabic", "Indo-Arabic"
    val likes: Int = 0,
    val numberOfPeopleBooked: Int = 0
)
```

#### HennaDesignMapper
```kotlin
// Location: data/mapper/HennaDesignMapper.kt
fun HennaDesignDto.toDomain(): HennaDesign = HennaDesign(
    id = id,
    imageUrl = imageUrl,
    price = price,
    complexity = Complexity.fromString(complexity),
    category = Category.fromString(category),
    likes = likes,
    bookingCount = numberOfPeopleBooked
)

fun List<HennaDesignDto>.toDomain(): List<HennaDesign> = map { it.toDomain() }
```

#### HennaDesignRepositoryImpl
```kotlin
// Location: data/repository/HennaDesignRepositoryImpl.kt
class HennaDesignRepositoryImpl(
    private val apiClient: ApiClient
) : HennaDesignRepository {
    
    override suspend fun getHennaDesigns(): Result<List<HennaDesign>> {
        return try {
            val dtos: List<HennaDesignDto> = apiClient.get("designs")
            Result.success(dtos.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### 2. Domain Layer

#### HennaDesign Domain Model
```kotlin
// Location: domain/model/HennaDesign.kt
data class HennaDesign(
    val id: Long,
    val imageUrl: String,
    val price: Int,
    val complexity: Complexity,
    val category: Category,
    val likes: Int,
    val bookingCount: Int
)

enum class Complexity(val displayName: String) {
    SIMPLE("Simple"),
    MID("Mid"),
    COMPLEX("Complex");
    
    companion object {
        fun fromString(value: String): Complexity = when (value.lowercase()) {
            "simple" -> SIMPLE
            "mid" -> MID
            "complex" -> COMPLEX
            else -> SIMPLE
        }
    }
}

enum class Category(val displayName: String) {
    BRIDAL("Bridal"),
    PARTY("Party"),
    FESTIVAL("Festival"),
    TRADITIONAL("Traditional"),
    ARABIC("Arabic"),
    INDO_ARABIC("Indo-Arabic");
    
    companion object {
        fun fromString(value: String): Category = when (value.lowercase()) {
            "bridal" -> BRIDAL
            "party" -> PARTY
            "festival" -> FESTIVAL
            "traditional" -> TRADITIONAL
            "arabic" -> ARABIC
            "indo-arabic" -> INDO_ARABIC
            else -> PARTY
        }
    }
}
```

#### HennaDesignRepository Interface
```kotlin
// Location: domain/repository/HennaDesignRepository.kt
interface HennaDesignRepository {
    suspend fun getHennaDesigns(): Result<List<HennaDesign>>
}
```

#### GetHennaDesignsUseCase
```kotlin
// Location: domain/usecase/GetHennaDesignsUseCase.kt
class GetHennaDesignsUseCase(
    private val repository: HennaDesignRepository
) {
    suspend operator fun invoke(): Result<List<HennaDesign>> {
        return repository.getHennaDesigns()
    }
}
```

### 3. Presentation Layer

#### HennaDesignsUiState
```kotlin
// Location: presentation/designs/HennaDesignsUiState.kt
sealed class HennaDesignsUiState {
    object Loading : HennaDesignsUiState()
    data class Success(val designs: List<HennaDesign>) : HennaDesignsUiState()
    data class Error(val message: String) : HennaDesignsUiState()
}
```

#### DesignSection Data Class
```kotlin
// Location: presentation/designs/DesignSection.kt
data class DesignSection(
    val title: String,
    val designs: List<HennaDesign>
)
```

#### HennaDesignsViewModel
```kotlin
// Location: presentation/designs/HennaDesignsViewModel.kt
class HennaDesignsViewModel(
    private val getHennaDesignsUseCase: GetHennaDesignsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<HennaDesignsUiState>(HennaDesignsUiState.Loading)
    val uiState: StateFlow<HennaDesignsUiState> = _uiState.asStateFlow()
    
    private var cachedDesigns: List<HennaDesign> = emptyList()
    
    init {
        loadDesigns()
    }
    
    fun loadDesigns() {
        viewModelScope.launch {
            if (cachedDesigns.isEmpty()) {
                _uiState.value = HennaDesignsUiState.Loading
            }
            
            getHennaDesignsUseCase()
                .onSuccess { designs ->
                    cachedDesigns = designs
                    _uiState.value = HennaDesignsUiState.Success(designs)
                }
                .onFailure { error ->
                    _uiState.value = HennaDesignsUiState.Error(
                        error.message ?: "Failed to load designs"
                    )
                }
        }
    }
    
    fun retry() {
        loadDesigns()
    }
    
    // Grouping functions for All Designs Screen
    fun getDesignsByComplexity(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Quick & Simple", designs.filter { it.complexity == Complexity.SIMPLE }),
            DesignSection("Detailed Artistry", designs.filter { it.complexity == Complexity.MID }),
            DesignSection("Intricate Masterpieces", designs.filter { it.complexity == Complexity.COMPLEX })
        ).filter { it.designs.isNotEmpty() }
    }
    
    fun getDesignsByCategory(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Bridal Collection", designs.filter { it.category == Category.BRIDAL }),
            DesignSection("Everyday Elegance", designs.filter { it.category in listOf(Category.PARTY, Category.FESTIVAL) }),
            DesignSection("Traditional Favorites", designs.filter { it.category == Category.TRADITIONAL }),
            DesignSection("Arabic & Fusion", designs.filter { it.category in listOf(Category.ARABIC, Category.INDO_ARABIC) })
        ).filter { it.designs.isNotEmpty() }
    }
    
    fun getDesignsByPriceRange(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Budget Friendly", designs.filter { it.price < 500 }),
            DesignSection("Premium Picks", designs.filter { it.price in 500..1500 }),
            DesignSection("Luxury Collection", designs.filter { it.price > 1500 })
        ).filter { it.designs.isNotEmpty() }
    }
}
```

#### ShimmerDesignCard Component
```kotlin
// Location: presentation/components/ShimmerDesignCard.kt
@Composable
fun ShimmerDesignCard(
    modifier: Modifier = Modifier
) {
    // Shimmer effect with left-to-right animation
    // - Large image placeholder (prominent size for design visibility)
    // - Price placeholder
    // - Likes placeholder
    // Animation runs at least once before data shows
}

@Composable
fun rememberShimmerBrush(): Brush {
    // Animated shimmer brush that moves left to right
    // Uses infinite transition with linear easing
}
```

#### DesignCard Component
```kotlin
// Location: presentation/components/DesignCard.kt
@Composable
fun DesignCard(
    design: HennaDesign,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Card with:
    // - Large AsyncImage for design (prominent size)
    // - Complexity badge overlay (Simple/Mid/Complex)
    // - Price with ₹ symbol
    // - Likes count with heart icon
    // - Like button (toggles liked state)
}
```

#### DesignSectionRow Component
```kotlin
// Location: presentation/components/DesignSectionRow.kt
@Composable
fun DesignSectionRow(
    section: DesignSection,
    likedDesigns: Set<Long>,
    onLikeClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column {
        // Section header with title
        Text(section.title, style = header style)
        
        // 2-row horizontally scrollable grid
        // Both rows scroll together as a unit
        LazyRow {
            items(section.designs.chunked(2)) { pair ->
                Column {
                    pair.forEach { design ->
                        DesignCard(design, ...)
                    }
                }
            }
        }
    }
}
```

### 4. Screen Updates

#### HomeScreen Updates
```kotlin
// Updates to: presentation/home/HomeScreen.kt
// In Popular Designs section:
// - Replace hardcoded designs with viewModel.uiState
// - Show ShimmerDesignCard during Loading (with left-to-right animation)
// - Show DesignCard with larger images on Success
// - Show error with retry on Error
// - Wire "Browse All Designs" button to navigate to AllDesignsScreen
```

#### AllDesignsScreen
```kotlin
// Location: presentation/designs/AllDesignsScreen.kt
@Composable
fun AllDesignsScreen(
    viewModel: HennaDesignsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var likedDesigns by remember { mutableStateOf(setOf<Long>()) }
    
    // Pull-to-refresh wrapper
    PullToRefreshBox(
        isRefreshing = uiState is Loading,
        onRefresh = { viewModel.loadDesigns() }
    ) {
        when (uiState) {
            is Loading -> {
                // Shimmer placeholders for sections
                // Animation runs left-to-right at least once
            }
            is Success -> {
                val designs = (uiState as Success).designs
                
                LazyColumn {
                    // Complexity sections
                    viewModel.getDesignsByComplexity(designs).forEach { section ->
                        item { DesignSectionRow(section, likedDesigns, onLikeClick) }
                    }
                    
                    // Category sections
                    viewModel.getDesignsByCategory(designs).forEach { section ->
                        item { DesignSectionRow(section, likedDesigns, onLikeClick) }
                    }
                    
                    // Price range sections
                    viewModel.getDesignsByPriceRange(designs).forEach { section ->
                        item { DesignSectionRow(section, likedDesigns, onLikeClick) }
                    }
                }
            }
            is Error -> {
                // Error message with retry button
            }
        }
    }
}
```

### 5. Navigation Updates

```kotlin
// Updates to: navigation/Screen.kt
sealed class Screen {
    // ... existing screens
    object AllDesigns : Screen()
}

// Updates to: navigation/AppNavigation.kt
composable<Screen.AllDesigns> {
    AllDesignsScreen()
}
```

### 6. Dependency Injection Updates

```kotlin
// Updates to: di/AppModule.kt
val appModule = module {
    // ... existing bindings
    
    // Henna Designs
    singleOf(::HennaDesignRepositoryImpl) bind HennaDesignRepository::class
    singleOf(::GetHennaDesignsUseCase)
    viewModelOf(::HennaDesignsViewModel)
}
```

## Data Models

### API Response Structure
```json
[
  {
    "id": 1,
    "imageUrl": "https://picsum.photos/id/101/300/300",
    "price": 500,
    "complexity": "Mid",
    "category": "Bridal",
    "likes": 342,
    "numberOfPeopleBooked": 15
  }
]
```

### Domain Model
| Field | Type | Description |
|-------|------|-------------|
| id | Long | Unique identifier |
| imageUrl | String | URL to design image |
| price | Int | Price in INR |
| complexity | Complexity | SIMPLE, MID, or COMPLEX |
| category | Category | BRIDAL, PARTY, FESTIVAL, TRADITIONAL, ARABIC, INDO_ARABIC |
| likes | Int | Number of likes |
| bookingCount | Int | Number of people who booked this design |

### Design Section Model
| Field | Type | Description |
|-------|------|-------------|
| title | String | Section header text |
| designs | List<HennaDesign> | Designs in this section |



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: DTO to Domain Mapping Round-Trip
*For any* valid HennaDesignDto, mapping to domain and comparing essential fields (id, imageUrl, price, complexity, category, likes, numberOfPeopleBooked) SHALL preserve all values correctly.
**Validates: Requirements 1.2, 9.2, 9.3**

### Property 2: Repository Success Handling
*For any* valid API response containing a list of henna designs, the repository SHALL return a Success result containing the same number of domain models as DTOs in the response.
**Validates: Requirements 1.4**

### Property 3: Repository Error Handling
*For any* API request that fails with an exception, the repository SHALL return a Failure result containing the error information.
**Validates: Requirements 1.3**

### Property 4: Home Screen Displays Maximum 4 Designs
*For any* list of N designs (where N >= 0), the Home Screen SHALL display exactly min(N, 4) design cards.
**Validates: Requirements 2.3**

### Property 5: Design Card Displays Required Fields
*For any* HennaDesign domain model, the displayed card SHALL contain the design's price with ₹ symbol, likes count, and complexity badge.
**Validates: Requirements 2.6, 8.2, 8.3, 8.5**

### Property 6: Complexity Filtering Produces Correct Subsets
*For any* list of designs, filtering by complexity SHALL produce subsets where:
- "Quick & Simple" contains only designs with complexity == SIMPLE
- "Detailed Artistry" contains only designs with complexity == MID
- "Intricate Masterpieces" contains only designs with complexity == COMPLEX
**Validates: Requirements 5.1, 5.2, 5.3**

### Property 7: Category Filtering Produces Correct Subsets
*For any* list of designs, filtering by category SHALL produce subsets where:
- "Bridal Collection" contains only designs with category == BRIDAL
- "Everyday Elegance" contains only designs with category in [PARTY, FESTIVAL]
- "Traditional Favorites" contains only designs with category == TRADITIONAL
- "Arabic & Fusion" contains only designs with category in [ARABIC, INDO_ARABIC]
**Validates: Requirements 6.1, 6.2, 6.3, 6.4**

### Property 8: Price Range Filtering Produces Correct Subsets
*For any* list of designs, filtering by price range SHALL produce subsets where:
- "Budget Friendly" contains only designs with price < 500
- "Premium Picks" contains only designs with price in [500, 1500]
- "Luxury Collection" contains only designs with price > 1500
**Validates: Requirements 7.1, 7.2, 7.3**

### Property 9: ViewModel Preserves Data During Refresh
*For any* refresh operation while in Success state with cached data, the ViewModel SHALL maintain the previous Success state until new data arrives or an error occurs.
**Validates: Requirements 10.4**

### Property 10: Null Optional Fields Default Handling
*For any* HennaDesignDto with null optional fields (likes, numberOfPeopleBooked), the mapper SHALL produce a valid domain model with sensible default values (0 for numeric fields).
**Validates: Requirements 9.4**

## Error Handling

| Error Type | Handling Strategy |
|------------|-------------------|
| Network Error | Display error message with retry button |
| Timeout | Display "Connection timed out" with retry |
| Server Error (5xx) | Display "Server error" with retry |
| Empty Response | Display empty state (no designs available) |
| Parse Error | Display generic error with retry |

### Error State UI
- Error message displayed in place of design cards/sections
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
- Complexity enum fromString handles all valid values
- Category enum fromString handles all valid values

### Property-Based Tests
Using a property-based testing library (e.g., Kotest property testing):

1. **Property 1**: Generate random valid DTOs, verify mapping preserves all essential fields
2. **Property 2**: Generate random lists of valid DTOs, verify repository returns Success with matching count
3. **Property 3**: Generate random exceptions, verify repository returns Failure
4. **Property 4**: Generate random design lists of varying sizes, verify Home displays min(N, 4)
5. **Property 5**: Generate random HennaDesign models, verify card data binding includes price with ₹, likes, complexity
6. **Property 6**: Generate random design lists, verify complexity filtering produces correct subsets
7. **Property 7**: Generate random design lists, verify category filtering produces correct subsets
8. **Property 8**: Generate random design lists with various prices, verify price range filtering produces correct subsets
9. **Property 9**: Generate random Success states, simulate refresh, verify cached data preserved
10. **Property 10**: Generate DTOs with null optional fields, verify mapping produces valid defaults

### Test Configuration
- Minimum 100 iterations per property test
- Each test tagged with: **Feature: henna-designs-api-integration, Property {N}: {description}**
