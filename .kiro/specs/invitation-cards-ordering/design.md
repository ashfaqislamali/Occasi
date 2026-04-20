# Design Document: Invitation Cards Ordering

## Overview

This design covers the end-to-end restructuring and extension of the invitation cards feature in Occasi. It spans four major areas:

1. **Model Restructure** — Drop deprecated fields (`priceRange`, `width`, `height`, `paperType`, `printQuality`, `isCustomizable`, `customizableFields`), add new fields (`finish`, `printType`, `size`, `averageRating`, `reviewCount`), and rename fields for production accuracy.
2. **Card Ordering** — A new `CardOrder` entity following the existing `Booking` pattern, supporting both sample orders (quantity=1, `isSample=true`, duplicate prevention) and bulk orders (quantity ≥ `minOrderQuantity`, Razorpay payment, delivery address).
3. **Card Reviews** — A new `CardReview` entity linked to delivered orders, with overall + optional category ratings, text, and customer photos via the existing S3 upload pipeline.
4. **Frontend Updates** — Restructured domain models/DTOs/mappers, redesigned detail screen with real review data and working order buttons, updated list screen, new order history screen, and review submission form.

The architecture follows existing patterns: Spring Boot + JPA backend with H2, KMP Compose Multiplatform frontend, Razorpay for payments, S3 for image uploads, and Koin for DI.

## Architecture

### High-Level Data Flow

```mermaid
graph TD
    subgraph Frontend [KMP Compose App]
        LS[List Screen]
        DS[Detail Screen]
        OF[Order Flow]
        RF[Review Form]
        OH[Order History]
    end

    subgraph Backend [Spring Boot API]
        ICC[InvitationCardController]
        COC[CardOrderController]
        CRC[CardReviewController]
        ICS[InvitationCardService]
        COS[CardOrderService]
        CRS[CardReviewService]
        RPS[RazorpayService]
        S3S[S3StorageService]
    end

    subgraph DB [H2 Database]
        ICT[(invitation_card)]
        COT[(card_order)]
        CRT[(card_review)]
    end

    LS --> ICC
    DS --> ICC
    DS --> CRC
    OF --> COC
    OF --> RPS
    RF --> CRC
    RF --> S3S
    OH --> COC

    ICC --> ICS --> ICT
    COC --> COS --> COT
    CRC --> CRS --> CRT
    COS --> RPS
    COS --> ICS
    CRS --> ICS
```

### Status Lifecycle — CardOrder

```mermaid
stateDiagram-v2
    [*] --> PENDING: Order created
    PENDING --> CONFIRMED: Payment verified
    CONFIRMED --> PROCESSING: Fulfillment started
    PROCESSING --> SHIPPED: Shipped
    SHIPPED --> DELIVERED: Delivered
    PENDING --> CANCELLED: Cancelled (no refund)
    CONFIRMED --> CANCELLED: Cancelled (full refund)
    PROCESSING --> CANCELLED: Cancelled (full refund)
```

## Components and Interfaces

### Backend Components

#### 1. Restructured InvitationCard Entity

```kotlin
// application/src/main/kotlin/com/occasi/application/model/InvitationCard.kt
@Entity
data class InvitationCard(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var name: String,
    var description: String? = null,
    var imageUrl: String,
    var price: Int,                    // positive integer, validated
    var finish: String,                // MATTE, GLOSSY, TEXTURED, EMBOSSED, FOIL_STAMPED
    var printType: String,             // DIGITAL, OFFSET, SCREEN_PRINT, LETTERPRESS
    var size: String,                  // e.g. "5×7 inches"
    var material: String,              // CARDSTOCK, COTTON, VELVET, ACRYLIC, WOOD
    var paperWeight: Int,              // GSM
    var minOrderQuantity: Int = 1,     // positive integer, validated
    var tags: String = "",             // comma-separated
    var numberOfOrders: Int = 0,
    var averageRating: Double = 0.0,   // 0.0–5.0
    var reviewCount: Int = 0
)
```

#### 2. New CardOrder Entity

```kotlin
// application/src/main/kotlin/com/occasi/application/model/CardOrder.kt
@Entity
data class CardOrder(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var cardId: Long,
    var customerId: Long,
    var quantity: Int,
    var isSample: Boolean = false,
    var totalPrice: Int,
    @Enumerated(EnumType.STRING)
    var status: OrderStatus = OrderStatus.PENDING,
    var deliveryAddress: String,
    var orderDate: LocalDateTime = LocalDateTime.now(),
    var razorpayOrderId: String? = null,
    var razorpayPaymentId: String? = null
)

enum class OrderStatus {
    PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
}
```

#### 3. New CardReview Entity

```kotlin
// application/src/main/kotlin/com/occasi/application/model/CardReview.kt
@Entity
data class CardReview(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var cardId: Long,
    var orderId: Long,
    var customerId: Long,
    var overallRating: Int,                    // 1–5, required
    var designAccuracyRating: Int? = null,     // 1–5, optional
    var printQualityRating: Int? = null,       // 1–5, optional
    var paperFeelRating: Int? = null,          // 1–5, optional
    var packagingRating: Int? = null,          // 1–5, optional
    var reviewText: String? = null,
    var photoUrls: String? = null,             // comma-separated S3 URLs
    var createdAt: LocalDateTime = LocalDateTime.now()
)
```

#### 4. Repositories

```kotlin
// CardOrderRepository.kt
@Repository
interface CardOrderRepository : JpaRepository<CardOrder, Long> {
    fun findByCustomerIdOrderByOrderDateDesc(customerId: Long): List<CardOrder>
    fun findByCardIdAndCustomerIdAndIsSampleAndStatusNot(
        cardId: Long, customerId: Long, isSample: Boolean, status: OrderStatus
    ): List<CardOrder>
}

// CardReviewRepository.kt
@Repository
interface CardReviewRepository : JpaRepository<CardReview, Long> {
    fun findByCardIdOrderByCreatedAtDesc(cardId: Long): List<CardReview>
    fun findByOrderId(orderId: Long): CardReview?
}

// Updated InvitationCardRepository.kt
@Repository
interface InvitationCardRepository : JpaRepository<InvitationCard, Long> {
    fun findByMaterial(material: String): List<InvitationCard>
    fun findByFinish(finish: String): List<InvitationCard>
}
```

#### 5. Service Layer

**CardOrderService** — follows the `BookingService` pattern:

```kotlin
@Service
class CardOrderService(
    private val cardOrderRepository: CardOrderRepository,
    private val invitationCardService: InvitationCardService,
    private val razorpayService: RazorpayService
) {
    fun createOrder(request: CreateCardOrderRequest): CardOrderResponse
    fun createSampleOrder(request: CreateSampleOrderRequest): CardOrderResponse
    fun verifyPayment(orderId: Long, request: VerifyPaymentRequest): CardOrderResponse
    fun updateStatus(orderId: Long, newStatus: OrderStatus): CardOrderResponse
    fun getOrder(orderId: Long): CardOrderResponse
    fun getCustomerOrders(customerId: Long): List<CardOrderResponse>
    fun hasSampleOrder(cardId: Long, customerId: Long): Boolean
}
```

**CardReviewService**:

```kotlin
@Service
class CardReviewService(
    private val cardReviewRepository: CardReviewRepository,
    private val cardOrderRepository: CardOrderRepository,
    private val invitationCardService: InvitationCardService
) {
    fun createReview(cardId: Long, request: CreateReviewRequest): CardReviewResponse
    fun getReviewsForCard(cardId: Long): List<CardReviewResponse>
}
```

**Updated InvitationCardService**:

```kotlin
@Service
class InvitationCardService(private val repository: InvitationCardRepository) {
    fun getAllCards(): List<InvitationCard>
    fun getCardById(id: Long): InvitationCard?
    fun getCardsByMaterial(material: String): List<InvitationCard>
    fun getCardsByFinish(finish: String): List<InvitationCard>
    fun incrementOrderCount(cardId: Long)
    fun recalculateRating(cardId: Long, newRating: Int)
    fun saveCard(card: InvitationCard): InvitationCard
}
```

#### 6. Controllers

**Updated InvitationCardController**:

```kotlin
@RestController
@RequestMapping("/invitation-cards")
class InvitationCardController(private val service: InvitationCardService) {
    @GetMapping
    fun getAllCards(
        @RequestParam(required = false) material: String?,
        @RequestParam(required = false) finish: String?
    ): List<InvitationCard>

    @GetMapping("/{id}")
    fun getCardById(@PathVariable id: Long): ResponseEntity<InvitationCard>
}
```

**New CardOrderController**:

```kotlin
@RestController
@RequestMapping("/card-orders")
class CardOrderController(private val service: CardOrderService) {
    @PostMapping
    fun createOrder(@RequestBody request: CreateCardOrderRequest): ResponseEntity<CardOrderResponse>

    @PostMapping("/{orderId}/verify-payment")
    fun verifyPayment(@PathVariable orderId: Long, @RequestBody request: VerifyPaymentRequest): ResponseEntity<CardOrderResponse>

    @PatchMapping("/{orderId}/status")
    fun updateStatus(@PathVariable orderId: Long, @RequestBody request: UpdateOrderStatusRequest): ResponseEntity<CardOrderResponse>

    @GetMapping("/{orderId}")
    fun getOrder(@PathVariable orderId: Long): ResponseEntity<CardOrderResponse>

    @GetMapping("/customer/{customerId}")
    fun getCustomerOrders(@PathVariable customerId: Long): ResponseEntity<List<CardOrderResponse>>

    @GetMapping("/sample-check")
    fun hasSampleOrder(@RequestParam cardId: Long, @RequestParam customerId: Long): ResponseEntity<Boolean>
}
```

**New CardReviewController**:

```kotlin
@RestController
@RequestMapping("/invitation-cards/{cardId}/reviews")
class CardReviewController(private val service: CardReviewService) {
    @PostMapping
    fun createReview(@PathVariable cardId: Long, @RequestBody request: CreateReviewRequest): ResponseEntity<CardReviewResponse>

    @GetMapping
    fun getReviews(@PathVariable cardId: Long): ResponseEntity<List<CardReviewResponse>>
}
```

#### 7. DTOs (Backend)

```kotlin
// Request DTOs
data class CreateCardOrderRequest(
    val cardId: Long,
    val customerId: Long,
    val quantity: Int,
    val isSample: Boolean = false,
    val deliveryAddress: String
)

data class CreateSampleOrderRequest(
    val cardId: Long,
    val customerId: Long,
    val deliveryAddress: String
)

data class CreateReviewRequest(
    val orderId: Long,
    val customerId: Long,
    val overallRating: Int,
    val designAccuracyRating: Int? = null,
    val printQualityRating: Int? = null,
    val paperFeelRating: Int? = null,
    val packagingRating: Int? = null,
    val reviewText: String? = null,
    val photoUrls: List<String>? = null
)

data class UpdateOrderStatusRequest(val status: String)

// Response DTOs
data class CardOrderResponse(
    val id: Long,
    val cardId: Long,
    val cardName: String,
    val customerId: Long,
    val quantity: Int,
    val isSample: Boolean,
    val totalPrice: Int,
    val status: String,
    val deliveryAddress: String,
    val orderDate: String,
    val razorpayOrderId: String?
)

data class CardReviewResponse(
    val id: Long,
    val cardId: Long,
    val orderId: Long,
    val customerName: String,
    val overallRating: Int,
    val designAccuracyRating: Int?,
    val printQualityRating: Int?,
    val paperFeelRating: Int?,
    val packagingRating: Int?,
    val reviewText: String?,
    val photoUrls: List<String>,
    val createdAt: String
)
```

### Frontend Components

#### 1. Restructured Domain Model

```kotlin
// domain/model/InvitationCard.kt
@Serializable
data class InvitationCard(
    val id: Long,
    val name: String,
    val description: String? = null,
    val imageUrl: String,
    val price: Int,
    val finish: Finish,
    val printType: PrintType,
    val size: String,
    val material: CardMaterial,
    val paperWeight: Int,
    val minOrderQuantity: Int = 1,
    val tags: List<String> = emptyList(),
    val numberOfOrders: Int = 0,
    val averageRating: Double = 0.0,
    val reviewCount: Int = 0
)

@Serializable
enum class Finish { MATTE, GLOSSY, TEXTURED, EMBOSSED, FOIL_STAMPED }

@Serializable
enum class PrintType { DIGITAL, OFFSET, SCREEN_PRINT, LETTERPRESS }

// CardMaterial enum stays the same (CARDSTOCK, COTTON, VELVET, ACRYLIC, WOOD)
// PriceRange, PaperType, PrintQuality enums are REMOVED
```

#### 2. New Domain Models

```kotlin
// domain/model/CardOrder.kt
@Serializable
data class CardOrder(
    val id: Long,
    val cardId: Long,
    val cardName: String,
    val quantity: Int,
    val isSample: Boolean,
    val totalPrice: Int,
    val status: OrderStatus,
    val deliveryAddress: String,
    val orderDate: String,
    val razorpayOrderId: String? = null
)

@Serializable
enum class OrderStatus { PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED }

// domain/model/CardReview.kt
@Serializable
data class CardReview(
    val id: Long,
    val cardId: Long,
    val orderId: Long,
    val customerName: String,
    val overallRating: Int,
    val designAccuracyRating: Int? = null,
    val printQualityRating: Int? = null,
    val paperFeelRating: Int? = null,
    val packagingRating: Int? = null,
    val reviewText: String? = null,
    val photoUrls: List<String> = emptyList(),
    val createdAt: String
)
```

#### 3. Updated DTOs and Mappers

```kotlin
// data/remote/dto/InvitationCardDto.kt
@Serializable
data class InvitationCardDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val imageUrl: String,
    val price: Int,
    val finish: String,
    val printType: String,
    val size: String,
    val material: String,
    val paperWeight: Int,
    val minOrderQuantity: Int = 1,
    val tags: String = "",
    val numberOfOrders: Int = 0,
    val averageRating: Double = 0.0,
    val reviewCount: Int = 0
)

// data/mapper/InvitationCardMapper.kt
fun InvitationCardDto.toDomain(): InvitationCard = InvitationCard(
    id = id, name = name, description = description, imageUrl = imageUrl,
    price = price, finish = Finish.valueOf(finish),
    printType = PrintType.valueOf(printType), size = size,
    material = CardMaterial.valueOf(material), paperWeight = paperWeight,
    minOrderQuantity = minOrderQuantity, tags = tags.parseTags(),
    numberOfOrders = numberOfOrders, averageRating = averageRating,
    reviewCount = reviewCount
)
```

#### 4. New Screens and ViewModels

| Screen | ViewModel | Purpose |
|--------|-----------|---------|
| `InvitationCardDetailScreen` (redesigned) | `InvitationCardDetailViewModel` | Card specs, reviews, order buttons |
| `CardOrderScreen` | `CardOrderViewModel` | Quantity selector, address, Razorpay checkout (sample + bulk) |
| `WriteReviewScreen` | `WriteReviewViewModel` | Star ratings, text, photo upload |
| `CardOrderHistoryScreen` | `CardOrderHistoryViewModel` | List of customer orders |
| `CardOrderDetailScreen` | `CardOrderDetailViewModel` | Single order detail + status timeline |

#### 5. New Navigation Routes

```kotlin
// Added to Screen sealed class
data class CardOrder(val cardId: Long, val cardName: String, val price: Int, val minQty: Int, val isSample: Boolean = false) : Screen()
data class WriteReview(val cardId: Long, val orderId: Long) : Screen()
data object CardOrderHistory : Screen()
data class CardOrderDetail(val orderId: Long) : Screen()
```

## Data Models

### Entity Relationship Diagram

```mermaid
erDiagram
    InvitationCard {
        Long id PK
        String name
        String description
        String imageUrl
        Int price
        String finish
        String printType
        String size
        String material
        Int paperWeight
        Int minOrderQuantity
        String tags
        Int numberOfOrders
        Double averageRating
        Int reviewCount
    }

    CardOrder {
        Long id PK
        Long cardId FK
        Long customerId FK
        Int quantity
        Boolean isSample
        Int totalPrice
        String status
        String deliveryAddress
        LocalDateTime orderDate
        String razorpayOrderId
        String razorpayPaymentId
    }

    CardReview {
        Long id PK
        Long cardId FK
        Long orderId FK
        Long customerId FK
        Int overallRating
        Int designAccuracyRating
        Int printQualityRating
        Int paperFeelRating
        Int packagingRating
        String reviewText
        String photoUrls
        LocalDateTime createdAt
    }

    User {
        Long id PK
        String name
    }

    InvitationCard ||--o{ CardOrder : "has orders"
    InvitationCard ||--o{ CardReview : "has reviews"
    CardOrder ||--o| CardReview : "may have review"
    User ||--o{ CardOrder : "places"
    User ||--o{ CardReview : "writes"
```

### Validation Rules

| Field | Rule |
|-------|------|
| `InvitationCard.price` | Must be > 0 |
| `InvitationCard.minOrderQuantity` | Must be > 0 |
| `CardOrder.quantity` | Must be 1 if `isSample=true`; must be ≥ card's `minOrderQuantity` if `isSample=false` |
| `CardReview.overallRating` | Must be 1–5 inclusive |
| `CardReview.categoryRatings` | Each nullable, but if present must be 1–5 inclusive |
| `OrderStatus` transitions | PENDING→CONFIRMED→PROCESSING→SHIPPED→DELIVERED; PENDING/CONFIRMED/PROCESSING→CANCELLED (not SHIPPED or DELIVERED) |

### Key Business Rules

1. **Sample duplicate prevention**: One non-cancelled sample order per customer per card. Frontend disables button; backend returns HTTP 409 as safety net.
2. **Review eligibility**: Only customers with a DELIVERED order for the card can submit a review. One review per order. Backend returns HTTP 403 if no valid order.
3. **Rating recalculation**: On review creation, `averageRating = (old_avg * old_count + new_rating) / (old_count + 1)` and `reviewCount++`.
4. **Order count**: `numberOfOrders` on `InvitationCard` increments on every order creation (both sample and bulk).
5. **Cancellation policy**: Orders can only be cancelled before shipping (PENDING, CONFIRMED, PROCESSING). PENDING cancellations require no refund (payment not yet made). CONFIRMED and PROCESSING cancellations trigger a full Razorpay refund. SHIPPED and DELIVERED orders cannot be cancelled.


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Tag comma-separated round-trip

*For any* list of non-empty tag strings (containing no commas), joining them with commas and then splitting by commas should produce the original list.

**Validates: Requirements 1.6**

### Property 2: PhotoUrl comma-separated round-trip

*For any* list of valid S3 URL strings (containing no commas), joining them with commas into a `photoUrls` string and then splitting by commas should produce the original list.

**Validates: Requirements 3.4**

### Property 3: InvitationCard positive field validation

*For any* integer values for `price` and `minOrderQuantity`, the backend validation SHALL accept the values if and only if both are strictly greater than zero.

**Validates: Requirements 1.10, 1.11**

### Property 4: Review rating validation

*For any* `overallRating` integer and any set of nullable category rating integers (`designAccuracyRating`, `printQualityRating`, `paperFeelRating`, `packagingRating`), the backend validation SHALL accept the review if and only if `overallRating` is in [1, 5] and every non-null category rating is in [1, 5].

**Validates: Requirements 3.2, 3.3, 3.6**

### Property 5: Review eligibility requires delivered order

*For any* customer and card combination, review creation SHALL succeed only when the customer has a `CardOrder` with status `DELIVERED` for that card. All other order statuses (PENDING, CONFIRMED, PROCESSING, SHIPPED, CANCELLED) SHALL result in rejection.

**Validates: Requirements 4.1, 4.4**

### Property 6: One review per order

*For any* `CardOrder` that already has an associated `CardReview`, attempting to create a second review for the same order SHALL be rejected.

**Validates: Requirements 4.2**

### Property 7: Rating recalculation correctness

*For any* sequence of `overallRating` values (each in [1, 5]) applied to an `InvitationCard`, the card's `averageRating` SHALL equal the arithmetic mean of all ratings, and `reviewCount` SHALL equal the total number of reviews.

**Validates: Requirements 4.3, 1.8**

### Property 8: Card filter correctness

*For any* set of `InvitationCard` entities and any filter value for `material` or `finish`, all cards returned by the filter SHALL have the matching field value, and no cards with that field value SHALL be excluded.

**Validates: Requirements 2.4, 2.5**

### Property 9: InvitationCard JSON serialization round-trip

*For any* valid `InvitationCard` entity, serializing it to JSON and deserializing back SHALL produce an equivalent entity with all fields preserved.

**Validates: Requirements 2.6**

### Property 10: Reviews sorted by createdAt descending

*For any* set of `CardReview` entities for a card, the list returned by `getReviewsForCard` SHALL be sorted such that each review's `createdAt` is greater than or equal to the next review's `createdAt`.

**Validates: Requirements 5.3**

### Property 11: Sample order invariants

*For any* sample order creation request, the resulting `CardOrder` SHALL have `quantity=1`, `isSample=true`, and `totalPrice` equal to the associated card's `price`.

**Validates: Requirements 6.1, 6.2, 9.4**

### Property 12: Duplicate sample order rejection

*For any* customer and card combination where a non-cancelled sample order already exists, a subsequent sample order request SHALL be rejected with HTTP 409.

**Validates: Requirements 6.5**

### Property 13: Bulk order total price calculation

*For any* positive integer `quantity` and positive integer card `price`, the `totalPrice` of a bulk order SHALL equal `quantity * price`.

**Validates: Requirements 7.2**

### Property 14: Quantity selector enforces minimum

*For any* `InvitationCard` with `minOrderQuantity = N`, the bulk order quantity selector SHALL not accept values less than N.

**Validates: Requirements 7.1**

### Property 15: Order initial status is PENDING

*For any* newly created `CardOrder`, the initial `status` SHALL be `PENDING`.

**Validates: Requirements 8.3**

### Property 16: Order status transition validation

*For any* `CardOrder` with current status S and attempted new status T, the transition SHALL succeed if and only if: (S=PENDING, T=CONFIRMED) or (S=CONFIRMED, T=PROCESSING) or (S=PROCESSING, T=SHIPPED) or (S=SHIPPED, T=DELIVERED) or (T=CANCELLED and S is one of PENDING, CONFIRMED, PROCESSING).

**Validates: Requirements 8.4**

### Property 17: Order creation increments numberOfOrders

*For any* successful `CardOrder` creation (sample or bulk), the associated `InvitationCard`'s `numberOfOrders` SHALL increase by exactly 1.

**Validates: Requirements 9.3**

### Property 18: Non-sample order minimum quantity validation

*For any* non-sample order creation request where `quantity` is less than the card's `minOrderQuantity`, the backend SHALL reject the request with a validation error.

**Validates: Requirements 9.5**

### Property 19: Tag-based filtering on list screen

*For any* selected tag and set of cards, the filtered list SHALL contain exactly the cards whose `tags` list includes the selected tag (or all cards if tag is "ALL").

**Validates: Requirements 12.2**

### Property 20: DTO serialization round-trip

*For any* valid `InvitationCardDto`, serializing to JSON and deserializing back SHALL produce an equivalent DTO with all fields preserved.

**Validates: Requirements 14.2**

### Property 21: Mapper enum correctness

*For any* valid `InvitationCardDto` with valid enum string values for `finish`, `printType`, and `material`, the mapper SHALL produce an `InvitationCard` domain model with the corresponding enum values.

**Validates: Requirements 14.3**

## Error Handling

### Backend Error Responses

| Scenario | HTTP Status | Error Message |
|----------|-------------|---------------|
| Card not found | 404 | "Invitation card not found" |
| Order not found | 404 | "Card order not found" |
| Review without delivered order | 403 | "You must have a delivered order to review this card" |
| Duplicate review for order | 409 | "A review already exists for this order" |
| Duplicate sample order | 409 | "You have already ordered a sample for this card" |
| Invalid status transition | 400 | "Invalid status transition from {current} to {new}" |
| Quantity below minimum | 400 | "Quantity must be at least {minOrderQuantity}" |
| Invalid rating value | 400 | "Rating must be between 1 and 5" |
| Non-positive price | 400 | "Price must be a positive integer" |
| Razorpay order creation failure | 500 | "Failed to create payment order. Please try again." |
| Payment verification failure | 400 | "Payment verification failed" |

### Backend Exception Classes

New exceptions following the existing pattern in `BookingExceptions.kt`:

```kotlin
// exception/CardOrderExceptions.kt
class CardOrderNotFoundException(message: String) : RuntimeException(message)
class DuplicateSampleOrderException(message: String) : RuntimeException(message)
class InvalidOrderQuantityException(message: String) : RuntimeException(message)
class InvalidOrderStatusTransitionException(message: String) : RuntimeException(message)

// exception/CardReviewExceptions.kt
class ReviewNotEligibleException(message: String) : RuntimeException(message)
class DuplicateReviewException(message: String) : RuntimeException(message)
class InvalidRatingException(message: String) : RuntimeException(message)
```

These are registered in `GlobalExceptionHandler` with appropriate HTTP status mappings.

### Frontend Error Handling

- Network errors: Show error message with retry button (existing pattern from `InvitationCardsScreen`)
- Payment failures: Show error dialog, retain order state, allow retry
- Review submission failures: Show error toast, retain form data
- Order history load failures: Show error with retry (same pattern as card list)

## Testing Strategy

### Property-Based Testing (Backend — Kotest Property)

The backend already uses `io.kotest:kotest-property:5.9.1`. Each correctness property maps to a property-based test with minimum 100 iterations.

**Test files:**
- `CardOrderServicePropertyTest.kt` — Properties 3, 11, 12, 13, 15, 16, 17, 18
- `CardReviewServicePropertyTest.kt` — Properties 4, 5, 6, 7, 10
- `InvitationCardServicePropertyTest.kt` — Properties 8, 9
- `TagParsingPropertyTest.kt` — Properties 1, 2

Each test is tagged: `// Feature: invitation-cards-ordering, Property N: <title>`

Configuration: `PropertyTesting.defaultIterationCount = 100`

### Property-Based Testing (Frontend — kotlin-test)

Frontend property tests for DTO/mapper layer:
- `InvitationCardMapperPropertyTest.kt` — Properties 19, 20, 21

### Unit Tests (Example-Based)

- Enum value verification (1.2, 1.3, 1.5, 8.2, 14.4, 14.5)
- 404 on missing card (2.3)
- 403 on review without delivered order (4.4)
- Sample order UI states (6.4, 6.6)
- Order summary display (7.3)
- Payment failure retry (7.7)
- Detail screen field display (10.1–10.8)
- Review form components (11.1–11.3, 11.6)
- List screen display (12.1, 12.3, 12.4)
- Order history display (13.2–13.6)

### Integration Tests

- API endpoint smoke tests (2.1, 2.2, 5.1, 5.2, 8.5, 8.6, 9.1, 9.2)
- Razorpay payment flow (7.4, 7.5)
- S3 photo upload in review (11.4, 11.5)
- Sample eligibility check on detail screen load (6.3)
- Order history fetch (13.1)
