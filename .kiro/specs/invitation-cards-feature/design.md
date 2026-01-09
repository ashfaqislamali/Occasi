# Design Document: Invitation Cards Feature

## Overview

This design document outlines the architecture and implementation approach for the invitation cards feature in the Occasi app. The feature includes both backend API development and mobile app implementation. The mobile app follows the established clean architecture pattern used for henna designs, with a domain model, repository layer, ViewModel, and Compose UI components. The implementation includes both a home screen section and a dedicated "All Invitation Cards" screen with dual categorization modes (price and occasion).

**Note**: The backend API needs to be developed as part of this feature. Initially, the mobile app will use mock data, then integrate with the backend once the API is ready.

## Architecture

### Backend Architecture (Spring Boot)

The backend follows the existing Spring Boot architecture in the `application` project:

```
┌─────────────────────────────────────────────────────────────────┐
│                      Backend (Spring Boot)                       │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │ InvitationCard  │  │ InvitationCard  │  │ InvitationCard  │  │
│  │   Controller    │──│    Service      │──│   Repository    │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
│           │                                         │            │
│           ▼                                         ▼            │
│      REST API                                   Database         │
└─────────────────────────────────────────────────────────────────┘
```

### Mobile App Architecture (Kotlin Multiplatform)

```
┌─────────────────────────────────────────────────────────────────┐
│                      Presentation Layer                          │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │   HomeScreen    │  │ AllInvitations  │  │ InvitationCard  │  │
│  │   (Section)     │  │    Screen       │  │   Component     │  │
│  └────────┬────────┘  └────────┬────────┘  └─────────────────┘  │
│           │                    │                                 │
│           └────────┬───────────┘                                 │
│                    ▼                                             │
│           ┌─────────────────┐                                    │
│           │ InvitationCards │                                    │
│           │   ViewModel     │                                    │
│           └────────┬────────┘                                    │
└────────────────────┼────────────────────────────────────────────┘
                     │
┌────────────────────┼────────────────────────────────────────────┐
│                    ▼           Domain Layer                      │
│           ┌─────────────────┐                                    │
│           │ InvitationCard  │                                    │
│           │     Model       │                                    │
│           └────────┬────────┘                                    │
│                    │                                             │
│           ┌─────────────────┐                                    │
│           │ InvitationCards │                                    │
│           │   Repository    │                                    │
│           │   (Interface)   │                                    │
│           └────────┬────────┘                                    │
└────────────────────┼────────────────────────────────────────────┘
                     │
┌────────────────────┼────────────────────────────────────────────┐
│                    ▼            Data Layer                       │
│           ┌─────────────────┐                                    │
│           │ InvitationCards │                                    │
│           │ RepositoryImpl  │                                    │
│           └────────┬────────┘                                    │
│                    │                                             │
│           ┌─────────────────┐                                    │
│           │ InvitationCards │                                    │
│           │   ApiService    │                                    │
│           └────────┬────────┘                                    │
└────────────────────┼────────────────────────────────────────────┘
                     │
                     ▼
              ┌─────────────┐
              │  Backend    │
              │    API      │
              └─────────────┘
```

## Components and Interfaces

### Backend Components (Spring Boot)

#### 1. Entity - InvitationCard

```kotlin
@Entity
data class InvitationCard(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    
    var imageUrl: String,
    var price: Int,
    var occasionCategory: String,  // "WEDDING", "ENGAGEMENT", "MEHNDI", "RECEPTION"
    var priceRange: String,        // "UNDER_100", "RANGE_100_200", "ABOVE_200"
    
    // Card Physical Properties
    var width: Double,             // Width in inches (e.g., 5.0)
    var height: Double,            // Height in inches (e.g., 7.0)
    var paperType: String,         // "MATTE", "GLOSSY", "TEXTURED", "HANDMADE", "RECYCLED"
    var paperWeight: Int,          // GSM (grams per square meter), e.g., 300
    var material: String,          // "CARDSTOCK", "COTTON", "VELVET", "ACRYLIC", "WOOD"
    var printQuality: String,      // "STANDARD", "PREMIUM", "LUXURY"
    
    // Additional Details
    var name: String,              // Card design name
    var description: String?,      // Optional description
    var isCustomizable: Boolean = false,  // Whether text can be customized
    var minOrderQuantity: Int = 1, // Minimum order quantity
    var numberOfOrders: Int = 0    // Total number of orders placed for this card
)
```

#### 2. Repository - InvitationCardRepository

```kotlin
@Repository
interface InvitationCardRepository : JpaRepository<InvitationCard, Long> {
    fun findByOccasionCategory(category: String): List<InvitationCard>
    fun findByPriceRange(priceRange: String): List<InvitationCard>
    fun findByPriceBetween(minPrice: Int, maxPrice: Int): List<InvitationCard>
}
```

#### 3. Service - InvitationCardService

```kotlin
@Service
class InvitationCardService(private val repository: InvitationCardRepository) {
    
    fun getAllCards(): List<InvitationCard> = repository.findAll()
    
    fun getCardById(id: Long): InvitationCard? = repository.findById(id).orElse(null)
    
    fun getCardsByOccasion(category: String): List<InvitationCard> = 
        repository.findByOccasionCategory(category)
    
    fun getCardsByPriceRange(priceRange: String): List<InvitationCard> = 
        repository.findByPriceRange(priceRange)
}
```

#### 4. Controller - InvitationCardController

```kotlin
@RestController
@RequestMapping("/invitation-cards")
class InvitationCardController(private val service: InvitationCardService) {
    
    @GetMapping
    fun getAllCards(): List<InvitationCard> = service.getAllCards()
    
    @GetMapping("/{id}")
    fun getCardById(@PathVariable id: Long): InvitationCard? = service.getCardById(id)
    
    @GetMapping("/occasion/{category}")
    fun getByOccasion(@PathVariable category: String): List<InvitationCard> = 
        service.getCardsByOccasion(category)
    
    @GetMapping("/price-range/{range}")
    fun getByPriceRange(@PathVariable range: String): List<InvitationCard> = 
        service.getCardsByPriceRange(range)
}
```

### Mobile App Components (Kotlin Multiplatform)

### Mobile App Components (Kotlin Multiplatform)

### 1. Domain Model - InvitationCard

Enhanced data class representing an invitation card:

```kotlin
@Serializable
data class InvitationCard(
    val id: Long,
    val imageUrl: String,
    val price: Int,
    val occasionCategory: OccasionCategory,
    val priceRange: PriceRange,
    
    // Card Physical Properties
    val width: Double,             // Width in inches
    val height: Double,            // Height in inches
    val paperType: PaperType,
    val paperWeight: Int,          // GSM
    val material: CardMaterial,
    val printQuality: PrintQuality,
    
    // Additional Details
    val name: String,
    val description: String? = null,
    val isCustomizable: Boolean = false,
    val minOrderQuantity: Int = 1,
    val numberOfOrders: Int = 0    // Total number of orders placed for this card
)

@Serializable
enum class OccasionCategory {
    WEDDING,
    ENGAGEMENT,
    MEHNDI,
    RECEPTION
}

@Serializable
enum class PriceRange {
    UNDER_100,      // Under ₹100
    RANGE_100_200,  // ₹100-₹200
    ABOVE_200       // ₹200+
}

@Serializable
enum class PaperType {
    MATTE,
    GLOSSY,
    TEXTURED,
    HANDMADE,
    RECYCLED
}

@Serializable
enum class CardMaterial {
    CARDSTOCK,
    COTTON,
    VELVET,
    ACRYLIC,
    WOOD
}

@Serializable
enum class PrintQuality {
    STANDARD,
    PREMIUM,
    LUXURY
}
```

### 2. Repository Interface

```kotlin
interface InvitationCardsRepository {
    suspend fun getInvitationCards(): Result<List<InvitationCard>>
    suspend fun getInvitationCardById(id: Long): Result<InvitationCard>
}
```

### 3. Repository Implementation

```kotlin
class InvitationCardsRepositoryImpl(
    private val apiService: InvitationCardsApiService
) : InvitationCardsRepository {
    
    private var cachedCards: List<InvitationCard>? = null
    
    override suspend fun getInvitationCards(): Result<List<InvitationCard>> {
        cachedCards?.let { return Result.success(it) }
        
        return try {
            val response = apiService.getInvitationCards()
            cachedCards = response
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getInvitationCardById(id: Long): Result<InvitationCard> {
        return getInvitationCards().mapCatching { cards ->
            cards.find { it.id == id } 
                ?: throw NoSuchElementException("Card not found")
        }
    }
}
```

### 4. API Service

```kotlin
interface InvitationCardsApiService {
    suspend fun getInvitationCards(): List<InvitationCard>
}

class InvitationCardsApiServiceImpl(
    private val httpClient: HttpClient
) : InvitationCardsApiService {
    
    override suspend fun getInvitationCards(): List<InvitationCard> {
        return httpClient.get("${BASE_URL}/api/invitation-cards").body()
    }
}
```

### 5. ViewModel

```kotlin
class InvitationCardsViewModel(
    private val repository: InvitationCardsRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<InvitationCardsUiState>(InvitationCardsUiState.Loading)
    val uiState: StateFlow<InvitationCardsUiState> = _uiState.asStateFlow()
    
    private val _filterMode = MutableStateFlow(FilterMode.PRICE)
    val filterMode: StateFlow<FilterMode> = _filterMode.asStateFlow()
    
    init {
        loadInvitationCards()
    }
    
    fun loadInvitationCards() {
        viewModelScope.launch {
            _uiState.value = InvitationCardsUiState.Loading
            repository.getInvitationCards()
                .onSuccess { cards ->
                    _uiState.value = InvitationCardsUiState.Success(cards)
                }
                .onFailure { error ->
                    _uiState.value = InvitationCardsUiState.Error(
                        error.message ?: "Failed to load invitation cards"
                    )
                }
        }
    }
    
    fun setFilterMode(mode: FilterMode) {
        _filterMode.value = mode
    }
    
    fun getCardsByPriceRange(cards: List<InvitationCard>): List<CardSection> {
        return PriceRange.entries.mapNotNull { range ->
            val filtered = cards.filter { it.priceRange == range }
            if (filtered.isNotEmpty()) {
                CardSection(
                    title = range.displayName,
                    cards = filtered
                )
            } else null
        }
    }
    
    fun getCardsByOccasion(cards: List<InvitationCard>): List<CardSection> {
        return OccasionCategory.entries.mapNotNull { category ->
            val filtered = cards.filter { it.occasionCategory == category }
            if (filtered.isNotEmpty()) {
                CardSection(
                    title = category.displayName,
                    cards = filtered
                )
            } else null
        }
    }
    
    fun retry() {
        loadInvitationCards()
    }
}

sealed class InvitationCardsUiState {
    data object Loading : InvitationCardsUiState()
    data class Success(val cards: List<InvitationCard>) : InvitationCardsUiState()
    data class Error(val message: String) : InvitationCardsUiState()
}

enum class FilterMode {
    PRICE,
    OCCASION
}

data class CardSection(
    val title: String,
    val cards: List<InvitationCard>
)
```

### 6. UI Components

#### InvitationCardItem Component

```kotlin
@Composable
fun InvitationCardItem(
    card: InvitationCard,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
)
```

Card displays:
- Card image (same aspect ratio as henna design cards)
- Price badge (bottom-left, yellow background)
- Occasion tag badge (top-right corner)
- Like/favorite button (top-right, overlapping occasion tag area)

#### Filter Toggle Component

```kotlin
@Composable
fun FilterToggle(
    selectedMode: FilterMode,
    onModeSelected: (FilterMode) -> Unit,
    modifier: Modifier = Modifier
)
```

Segmented button allowing selection between "By Price" and "By Occasion".

## Data Models

### API Response DTO

```kotlin
@Serializable
data class InvitationCardDto(
    val id: Long,
    @SerialName("image_url")
    val imageUrl: String,
    val price: Int,
    @SerialName("occasion_category")
    val occasionCategory: String,
    @SerialName("price_range")
    val priceRange: String
)
```

### Mapper

```kotlin
fun InvitationCardDto.toDomain(): InvitationCard {
    return InvitationCard(
        id = id,
        imageUrl = imageUrl,
        price = price,
        occasionCategory = OccasionCategory.valueOf(occasionCategory.uppercase()),
        priceRange = PriceRange.valueOf(priceRange.uppercase())
    )
}
```

### Display Name Extensions

```kotlin
val PriceRange.displayName: String
    get() = when (this) {
        PriceRange.UNDER_100 -> "Under ₹100"
        PriceRange.RANGE_100_200 -> "₹100 - ₹200"
        PriceRange.ABOVE_200 -> "₹200+"
    }

val OccasionCategory.displayName: String
    get() = when (this) {
        OccasionCategory.WEDDING -> "Wedding"
        OccasionCategory.ENGAGEMENT -> "Engagement"
        OccasionCategory.MEHNDI -> "Mehndi"
        OccasionCategory.RECEPTION -> "Reception"
    }
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Serialization Round-Trip

*For any* valid InvitationCard object, serializing to JSON and then deserializing back SHALL produce an equivalent InvitationCard object with identical field values.

**Validates: Requirements 1.1, 1.2**

### Property 2: Price Validation

*For any* integer value provided as price, the InvitationCard creation SHALL succeed only when the price is a positive integer (greater than zero), and SHALL fail for zero or negative values.

**Validates: Requirements 1.3**

### Property 3: Occasion Category Validation

*For any* string value provided as occasionCategory, the InvitationCard creation SHALL succeed only when the value matches one of the predefined OccasionCategory enum values (WEDDING, ENGAGEMENT, MEHNDI, RECEPTION), and SHALL fail for any other string.

**Validates: Requirements 1.4**

### Property 4: API Response Field Completeness

*For any* InvitationCard returned from the API, all required fields (id, imageUrl, price, occasionCategory, priceRange) SHALL be present and non-null.

**Validates: Requirements 2.2**

### Property 5: Grouping Correctness

*For any* list of InvitationCards and any grouping criteria (price range or occasion category), when cards are grouped by that criteria, every card in each group SHALL have a matching value for the grouping field.

**Validates: Requirements 4.1, 5.1**

### Property 6: Filter Mode State Change

*For any* filter mode change from PRICE to OCCASION or vice versa, the ViewModel SHALL produce a different grouping structure where cards are organized according to the new filter mode.

**Validates: Requirements 6.2**

### Property 7: Like State Toggle

*For any* InvitationCard and any initial liked state (true or false), toggling the like state SHALL produce the opposite boolean value.

**Validates: Requirements 7.3**

## Error Handling

### API Errors

| Error Type | Handling Strategy |
|------------|-------------------|
| Network timeout | Display error message with retry button |
| Server error (5xx) | Display generic error message with retry button |
| Invalid response | Log error, display generic error message |
| No internet | Display offline message with retry button |

### Data Validation Errors

| Error Type | Handling Strategy |
|------------|-------------------|
| Invalid price | Reject card creation, log validation error |
| Invalid category | Reject card creation, log validation error |
| Missing required field | Reject card creation, log validation error |

### UI State Management

```kotlin
sealed class InvitationCardsUiState {
    data object Loading : InvitationCardsUiState()
    data class Success(val cards: List<InvitationCard>) : InvitationCardsUiState()
    data class Error(val message: String) : InvitationCardsUiState()
}
```

The ViewModel manages state transitions:
- Initial state: Loading
- On successful fetch: Success with cards list
- On failure: Error with user-friendly message
- On retry: Transition back to Loading, then Success or Error

## Testing Strategy

### Unit Tests

Unit tests verify specific examples and edge cases:

1. **Model Tests**
   - Test InvitationCard creation with valid data
   - Test serialization/deserialization with specific examples
   - Test validation rejection for invalid price (0, -1)
   - Test validation rejection for invalid category strings

2. **ViewModel Tests**
   - Test initial state is Loading
   - Test successful data load transitions to Success
   - Test failed data load transitions to Error
   - Test retry triggers reload
   - Test filter mode defaults to PRICE
   - Test filter mode change updates state

3. **Repository Tests**
   - Test caching behavior (second call returns cached data)
   - Test error propagation from API

### Property-Based Tests

Property-based tests verify universal properties across many generated inputs using a PBT library (e.g., Kotest property testing):

- **Minimum 100 iterations per property test**
- Each test tagged with: **Feature: invitation-cards-feature, Property {number}: {property_text}**

1. **Property 1 Test**: Generate random valid InvitationCard objects, serialize to JSON, deserialize, verify equality
2. **Property 2 Test**: Generate random integers, verify positive integers create valid cards, non-positive integers fail
3. **Property 3 Test**: Generate random strings, verify only valid enum values succeed
4. **Property 4 Test**: Generate mock API responses, verify all fields present
5. **Property 5 Test**: Generate random card lists, group by criteria, verify all cards in each group match criteria
6. **Property 6 Test**: Generate random card lists, change filter mode, verify grouping changes appropriately
7. **Property 7 Test**: Generate random boolean states, toggle, verify opposite value

### Integration Tests

- Test full flow from API call to UI state update
- Test navigation from home section to all cards screen
- Test navigation from card to detail screen
