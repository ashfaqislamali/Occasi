# Design Document: Booking Flow & Payments

## Overview

This design transforms the hardcoded BookingDetailsScreen and minimal backend Booking model into a fully functional booking and payment system. The backend gains an enhanced Booking entity with scheduling, payment tracking, cancellation, and refund fields; a BookingService with Razorpay integration, status lifecycle management, and a tiered cancellation engine; and new/updated REST endpoints. The frontend gains a BookingViewModel that manages multi-step state, parameterized navigation from detail screens, Razorpay checkout via platform `expect/actual`, and a confirmation screen.

### Key Design Decisions

1. **Razorpay server-side order creation**: The backend creates a Razorpay Order via the Razorpay Java SDK, returns the order ID to the client, and verifies the payment signature server-side. This prevents amount tampering — the client never controls the payment amount.

2. **Platform `expect/actual` for Razorpay checkout**: KMP's expect/actual mechanism wraps the Razorpay Android SDK on Android and Razorpay iOS SDK on iOS. The common layer defines a `RazorpayCheckout` interface that the ViewModel calls; platform implementations handle the native SDK lifecycle.

3. **Enum-based status fields**: `BookingStatus`, `PaymentStatus`, `PaymentMethod`, and `CancelledBy` are JPA `@Enumerated(EnumType.STRING)` enums. This gives type safety and readable DB values, consistent with the existing `UserRole` enum pattern.

4. **Cancellation engine as a pure function**: The refund percentage calculation is a stateless function `calculateRefundPercentage(serviceTime, cancelledBy)` that takes the scheduled time and canceller identity. This makes it trivially testable with property-based tests.

5. **Price from design record, not client**: The backend always reads the price from the `HennaDesign` entity, never trusting the client-submitted price. The client sends `designId`; the server resolves the price.

6. **Booking fields on the Booking entity directly**: Customer name, phone, email, and address are stored directly on the Booking record (not via a join to User) because the customer may enter a different service address or contact for each booking.

## Architecture

### Backend Architecture

```mermaid
graph TD
    subgraph "Spring Boot Backend"
        A[SecurityFilterChain + JwtAuthFilter] --> B[BookingController]
        B --> C[BookingService]
        C --> D[CancellationEngine]
        C --> E[RazorpayService]
        C --> F[BookingRepository]
        C --> G[UserRepository]
        C --> H[HennaArtistRepository]
        C --> I[HennaDesignRepository]
        E --> J[Razorpay Java SDK]
    end

    subgraph "External"
        J --> K[Razorpay API]
    end
```

### Booking Flow Sequence

```mermaid
sequenceDiagram
    participant App as Mobile App
    participant VM as BookingViewModel
    participant API as ApiClient
    participant BE as BookingController
    participant BS as BookingService
    participant RP as RazorpayService
    participant RPay as Razorpay API

    Note over App: Step 1 — Date/Time
    App->>VM: selectDate(date), selectTime(hour, min, amPm)
    VM->>VM: Validate not in past
    VM->>App: Update UI state

    Note over App: Step 2 — User Details
    App->>VM: setName, setPhone, setEmail, setAddress
    VM->>VM: Validate required fields
    VM->>App: Update UI state

    Note over App: Step 3 — Payment
    App->>VM: selectPaymentMethod(ONLINE | PAY_AFTER_SERVICE)

    alt Pay Online
        VM->>API: POST /bookings (paymentMethod=ONLINE)
        API->>BE: Forward
        BE->>BS: createBooking(request)
        BS->>RP: createOrder(amount)
        RP->>RPay: Create Order
        RPay-->>RP: orderId
        BS-->>BE: BookingResponse with razorpayOrderId
        BE-->>API: 201 Created
        API-->>VM: BookingResponse
        VM->>App: Launch Razorpay Checkout
        App->>RPay: Native SDK payment
        RPay-->>App: paymentId, orderId, signature
        App->>VM: onPaymentSuccess(paymentId, orderId, signature)
        VM->>API: POST /bookings/{id}/verify-payment
        API->>BE: Forward
        BE->>BS: verifyPayment(id, paymentId, orderId, signature)
        BS->>RP: verifySignature(orderId, paymentId, signature)
        BS->>BS: Update status → CONFIRMED, PAID
        BE-->>API: Updated BookingResponse
        API-->>VM: Success
        VM->>App: Navigate to ConfirmationScreen
    else Pay After Service
        VM->>API: POST /bookings (paymentMethod=PAY_AFTER_SERVICE)
        API->>BE: Forward
        BE->>BS: createBooking(request)
        BS-->>BE: BookingResponse (status=CONFIRMED, PAY_AFTER_SERVICE)
        BE-->>API: 201 Created
        API-->>VM: BookingResponse
        VM->>App: Navigate to ConfirmationScreen
    end
```

### Cancellation Flow

```mermaid
sequenceDiagram
    participant App as Mobile App
    participant API as ApiClient
    participant BE as BookingController
    participant BS as BookingService
    participant CE as CancellationEngine
    participant RP as RazorpayService

    App->>API: POST /bookings/{id}/cancel {reason, cancelledBy}
    API->>BE: Forward
    BE->>BS: cancelBooking(id, reason, cancelledBy)
    BS->>BS: Validate status != COMPLETED
    BS->>CE: calculateRefundPercentage(serviceTime, cancelledBy)
    CE-->>BS: refundPercent (100, 50, or 0)
    BS->>BS: refundAmount = price * refundPercent / 100

    alt refundAmount > 0 AND paymentStatus == PAID
        BS->>RP: initiateRefund(razorpayPaymentId, refundAmount)
        RP-->>BS: refundId
        BS->>BS: Update paymentStatus → REFUND_INITIATED
    end

    BS->>BS: Update bookingStatus → CANCELLED
    BS-->>BE: Updated BookingResponse
    BE-->>API: 200 OK
    API-->>App: Show cancellation result
```

### Frontend Architecture

```mermaid
graph TD
    subgraph "KMP Compose Frontend"
        A[DesignDetailScreen / ArtistDetailScreen] -->|designId, artistId, price| B[BookingScreen]
        B --> C[BookingViewModel]
        C --> D[CreateBookingUseCase]
        C --> E[VerifyPaymentUseCase]
        C --> F[CancelBookingUseCase]
        D --> G[BookingRepository]
        E --> G
        F --> G
        G --> H[ApiClient]
        C --> I[RazorpayCheckout expect/actual]
    end

    B --> J[ConfirmationScreen]
```

## Components and Interfaces

### Backend Components

#### 1. BookingController (Updated)

```kotlin
@RestController
@RequestMapping("/bookings")
class BookingController(private val bookingService: BookingService) {

    @PostMapping
    fun createBooking(@RequestBody request: CreateBookingRequest): ResponseEntity<BookingResponse>

    @PostMapping("/{id}/verify-payment")
    fun verifyPayment(@PathVariable id: Long, @RequestBody request: VerifyPaymentRequest): ResponseEntity<BookingResponse>

    @PostMapping("/{id}/cancel")
    fun cancelBooking(@PathVariable id: Long, @RequestBody request: CancelBookingRequest): ResponseEntity<BookingResponse>

    @PutMapping("/{id}/status")
    fun updateStatus(@PathVariable id: Long, @RequestBody request: UpdateStatusRequest): ResponseEntity<BookingResponse>

    @GetMapping("/{id}")
    fun getBooking(@PathVariable id: Long): ResponseEntity<BookingResponse>

    @GetMapping("/user/{userId}")
    fun getUserBookings(@PathVariable userId: Long): ResponseEntity<List<BookingResponse>>
}
```

#### 2. BookingService (Updated)

Orchestrates booking lifecycle:
- `createBooking(request)`: Validates fields, resolves design/artist/user, creates Booking with PENDING status. If paymentMethod is ONLINE, calls RazorpayService to create an order. If PAY_AFTER_SERVICE, sets status to CONFIRMED and paymentStatus to PAY_AFTER_SERVICE.
- `verifyPayment(bookingId, paymentId, orderId, signature)`: Delegates signature verification to RazorpayService, updates booking to CONFIRMED/PAID on success.
- `cancelBooking(bookingId, reason, cancelledBy)`: Validates status is not COMPLETED, calls CancellationEngine for refund percentage, initiates refund via RazorpayService if applicable, updates booking to CANCELLED.
- `updateStatus(bookingId, newStatus)`: Validates the transition is allowed per the lifecycle rules, updates status.
- `getBooking(id)`: Returns full booking details or throws NotFoundException.
- `getBookingsByUser(userId)`: Returns bookings sorted by scheduledDateTime descending.

#### 3. RazorpayService (New)

```kotlin
@Service
class RazorpayService(
    @Value("\${razorpay.key-id}") private val keyId: String,
    @Value("\${razorpay.key-secret}") private val keySecret: String
) {
    fun createOrder(amountInPaise: Int, bookingId: Long): String  // returns Razorpay orderId

    fun verifySignature(orderId: String, paymentId: String, signature: String): Boolean

    fun initiateRefund(paymentId: String, amountInPaise: Int): String  // returns refundId
}
```

- Uses the official `com.razorpay:razorpay-java` SDK
- `createOrder`: Creates an order with `amount`, `currency=INR`, `receipt=booking_{id}`
- `verifySignature`: Computes `HMAC-SHA256(orderId|paymentId, keySecret)` and compares with the provided signature
- `initiateRefund`: Calls Razorpay Refund API with the payment ID and partial/full amount

#### 4. CancellationEngine (New)

```kotlin
@Component
class CancellationEngine {
    fun calculateRefundPercentage(serviceTime: LocalDateTime, cancelledBy: CancelledBy): Int
}
```

Pure function logic:
- If `cancelledBy == ARTIST` → return 100
- If hours until serviceTime > 4 → return 100
- If hours until serviceTime in 1..4 → return 50
- If hours until serviceTime < 1 → return 0

#### 5. Custom Exceptions (New)

```kotlin
class BookingNotFoundException(message: String) : RuntimeException(message)
class InvalidStatusTransitionException(message: String) : RuntimeException(message)
class PaymentVerificationException(message: String) : RuntimeException(message)
class RefundFailedException(message: String) : RuntimeException(message)
class InvalidBookingRequestException(message: String) : RuntimeException(message)
```

Added to `GlobalExceptionHandler`:
- `BookingNotFoundException` → 404
- `InvalidStatusTransitionException` → 400
- `PaymentVerificationException` → 400
- `RefundFailedException` → 500
- `InvalidBookingRequestException` → 400

### Frontend Components

#### 1. Navigation Update

```kotlin
sealed class Screen {
    // ... existing screens ...
    data class BookingDetails(
        val designId: Long,
        val artistId: Long,
        val price: Int
    ) : Screen()
    data class BookingConfirmation(val bookingId: Long) : Screen()
}
```

The current `data object BookingDetails` becomes a `data class` with parameters. Detail screens pass these when navigating.

#### 2. BookingViewModel (New)

```kotlin
class BookingViewModel(
    private val designId: Long,
    private val artistId: Long,
    private val price: Int,
    private val createBookingUseCase: CreateBookingUseCase,
    private val verifyPaymentUseCase: VerifyPaymentUseCase
) : ViewModel() {
    val uiState: StateFlow<BookingUiState>

    fun selectDate(date: LocalDate)
    fun selectTime(hour: Int, minute: Int, isAm: Boolean)
    fun setName(name: String)
    fun setPhone(phone: String)
    fun setEmail(email: String)
    fun setAddress(address: String)
    fun selectPaymentMethod(method: PaymentMethod)
    fun nextStep()
    fun previousStep()
    fun submitBooking()
    fun onPaymentSuccess(paymentId: String, orderId: String, signature: String)
    fun onPaymentFailure(errorMessage: String)
}
```

#### 3. BookingUiState

```kotlin
data class BookingUiState(
    val currentStep: Int = 0,  // 0, 1, 2
    val designName: String = "",
    val artistName: String = "",
    val price: Int = 0,
    val selectedDate: LocalDate? = null,
    val selectedHour: Int = 12,
    val selectedMinute: Int = 0,
    val isAm: Boolean = true,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val serviceAddress: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.ONLINE,
    val isLoading: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val bookingResult: BookingResult? = null,
    val razorpayOrderId: String? = null
)

enum class PaymentMethod { ONLINE, PAY_AFTER_SERVICE }

data class BookingResult(
    val bookingId: Long,
    val status: String,
    val paymentStatus: String
)
```

#### 4. BookingRepository (Frontend, New)

```kotlin
interface BookingRepository {
    suspend fun createBooking(request: CreateBookingRequestDto): Result<BookingResponseDto>
    suspend fun verifyPayment(bookingId: Long, request: VerifyPaymentRequestDto): Result<BookingResponseDto>
    suspend fun cancelBooking(bookingId: Long, request: CancelBookingRequestDto): Result<BookingResponseDto>
    suspend fun getBooking(bookingId: Long): Result<BookingResponseDto>
    suspend fun getUserBookings(userId: Long): Result<List<BookingResponseDto>>
}
```

#### 5. Use Cases (Frontend, New)

- `CreateBookingUseCase`: Validates inputs, calls `bookingRepository.createBooking`
- `VerifyPaymentUseCase`: Calls `bookingRepository.verifyPayment`
- `CancelBookingUseCase`: Calls `bookingRepository.cancelBooking`
- `GetBookingUseCase`: Calls `bookingRepository.getBooking`
- `GetUserBookingsUseCase`: Calls `bookingRepository.getUserBookings`

#### 6. RazorpayCheckout (expect/actual)

```kotlin
// commonMain
expect class RazorpayCheckout {
    fun startPayment(
        orderId: String,
        amount: Int,  // in paise
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
        onFailure: (errorMessage: String) -> Unit
    )
}
```

- Android: Uses `com.razorpay.Checkout` with the Activity context
- iOS: Uses `razorpay-pod` CocoaPods integration

#### 7. BookingConfirmationScreen (New)

Displays:
- Booking ID
- Design name, artist name
- Scheduled date and time
- Service address
- Payment method and amount
- Booking status
- "Back to Home" button

#### 8. Updated BookingDetailsScreen

The existing `BookingFlowScreen` composable is refactored to:
- Accept `BookingViewModel` from Koin
- Read state from `BookingUiState` instead of local `remember` variables
- Delegate all actions to the ViewModel
- Show real price, design name, artist name from ViewModel state
- Launch Razorpay checkout when `razorpayOrderId` is set

## Data Models

### Backend Enums (New)

```kotlin
enum class BookingStatus {
    PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED
}

enum class PaymentStatus {
    UNPAID, PAID, REFUND_INITIATED, REFUNDED, PAY_AFTER_SERVICE
}

enum class PaymentMethod {
    ONLINE, PAY_AFTER_SERVICE
}

enum class CancelledBy {
    CUSTOMER, ARTIST
}
```

### Booking Entity (Updated)

```kotlin
@Entity
data class Booking(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "user_id")
    var user: User,

    @ManyToOne
    @JoinColumn(name = "artist_id")
    var artist: HennaArtist,

    @ManyToOne
    @JoinColumn(name = "design_id")
    var design: HennaDesign,

    var price: Int,

    @Enumerated(EnumType.STRING)
    var bookingStatus: BookingStatus = BookingStatus.PENDING,

    @Enumerated(EnumType.STRING)
    var paymentStatus: PaymentStatus = PaymentStatus.UNPAID,

    @Enumerated(EnumType.STRING)
    var paymentMethod: PaymentMethod = PaymentMethod.ONLINE,

    var scheduledDateTime: LocalDateTime,
    var bookingDate: LocalDateTime = LocalDateTime.now(),

    // Customer details (per-booking, may differ from User record)
    var customerName: String,
    var customerPhone: String,
    var customerEmail: String = "",
    var serviceAddress: String,

    // Razorpay fields
    var razorpayOrderId: String? = null,
    var razorpayPaymentId: String? = null,

    // Cancellation/refund fields
    var refundAmount: Int? = null,
    var refundId: String? = null,
    var cancellationReason: String? = null,

    @Enumerated(EnumType.STRING)
    var cancelledBy: CancelledBy? = null
)
```

### Backend DTOs

```kotlin
// Requests
data class CreateBookingRequest(
    val userId: Long,
    val artistId: Long,
    val designId: Long,
    val scheduledDateTime: String,  // ISO-8601
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String?,
    val serviceAddress: String,
    val paymentMethod: String  // "ONLINE" or "PAY_AFTER_SERVICE"
)

data class VerifyPaymentRequest(
    val razorpayPaymentId: String,
    val razorpayOrderId: String,
    val razorpaySignature: String
)

data class CancelBookingRequest(
    val reason: String,
    val cancelledBy: String  // "CUSTOMER" or "ARTIST"
)

data class UpdateStatusRequest(
    val status: String  // target BookingStatus name
)

// Response
data class BookingResponse(
    val id: Long,
    val designId: Long,
    val designName: String,
    val artistId: Long,
    val artistName: String,
    val price: Int,
    val bookingStatus: String,
    val paymentStatus: String,
    val paymentMethod: String,
    val scheduledDateTime: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val serviceAddress: String,
    val razorpayOrderId: String?,
    val refundAmount: Int?,
    val cancellationReason: String?,
    val cancelledBy: String?,
    val bookingDate: String
)
```

### Frontend DTOs

```kotlin
@Serializable
data class CreateBookingRequestDto(
    val userId: Long,
    val artistId: Long,
    val designId: Long,
    val scheduledDateTime: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String?,
    val serviceAddress: String,
    val paymentMethod: String
)

@Serializable
data class VerifyPaymentRequestDto(
    val razorpayPaymentId: String,
    val razorpayOrderId: String,
    val razorpaySignature: String
)

@Serializable
data class CancelBookingRequestDto(
    val reason: String,
    val cancelledBy: String
)

@Serializable
data class BookingResponseDto(
    val id: Long,
    val designId: Long,
    val designName: String,
    val artistId: Long,
    val artistName: String,
    val price: Int,
    val bookingStatus: String,
    val paymentStatus: String,
    val paymentMethod: String,
    val scheduledDateTime: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val serviceAddress: String,
    val razorpayOrderId: String? = null,
    val refundAmount: Int? = null,
    val cancellationReason: String? = null,
    val cancelledBy: String? = null,
    val bookingDate: String
)
```

### Frontend Domain Model

```kotlin
data class BookingDetail(
    val id: Long,
    val designId: Long,
    val designName: String,
    val artistId: Long,
    val artistName: String,
    val price: Int,
    val bookingStatus: String,
    val paymentStatus: String,
    val paymentMethod: String,
    val scheduledDateTime: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val serviceAddress: String,
    val razorpayOrderId: String?,
    val refundAmount: Int?,
    val cancellationReason: String?,
    val cancelledBy: String?,
    val bookingDate: String
)
```

### Backend Repository Updates

```kotlin
@Repository
interface BookingRepository : JpaRepository<Booking, Long> {
    fun findByUserId(userId: Long): List<Booking>
    fun findByArtistId(artistId: Long): List<Booking>
    fun findByUserIdOrderByScheduledDateTimeDesc(userId: Long): List<Booking>
}
```

### New Backend Dependencies

```kotlin
// build.gradle.kts addition
implementation("com.razorpay:razorpay-java:1.4.6")
```

### Configuration Properties Additions

```properties
# Razorpay
razorpay.key-id=rzp_test_xxxxxxxxxxxx
razorpay.key-secret=your_razorpay_key_secret
```

### Koin DI Updates

```kotlin
// New registrations in appModule
singleOf(::BookingRepositoryImpl) bind BookingRepository::class
singleOf(::CreateBookingUseCase)
singleOf(::VerifyPaymentUseCase)
singleOf(::CancelBookingUseCase)
singleOf(::GetBookingUseCase)
singleOf(::GetUserBookingsUseCase)
viewModel { (designId: Long, artistId: Long, price: Int) ->
    BookingViewModel(designId, artistId, price, get(), get())
}
```


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Cancellation refund percentage follows tiered policy

*For any* scheduled service time and canceller identity, the CancellationEngine shall return: 100% if cancelledBy is ARTIST (regardless of timing), 100% if cancelledBy is CUSTOMER and serviceTime is more than 4 hours away, 50% if cancelledBy is CUSTOMER and serviceTime is between 1 and 4 hours away, and 0% if cancelledBy is CUSTOMER and serviceTime is less than 1 hour away.

**Validates: Requirements 9.1, 9.2, 9.3, 9.4**

### Property 2: Past date rejection

*For any* date strictly before today, the date validation function shall return invalid and prevent the date from being stored in the booking state.

**Validates: Requirements 2.2**

### Property 3: User details validation rejects invalid inputs

*For any* combination of name, phone, and service address where at least one required field is empty or the phone number is not exactly 10 digits, the BookingViewModel step validation shall fail and prevent progression to the next step.

**Validates: Requirements 3.3, 3.4**

### Property 4: Step index is bounded and back preserves data

*For any* sequence of nextStep and previousStep calls on the BookingViewModel, the current step index shall always remain in the range [0, 2], and navigating backward shall not alter any previously entered field values (date, time, name, phone, email, address, payment method).

**Validates: Requirements 4.1, 4.4**

### Property 5: Booking status transitions follow lifecycle rules

*For any* pair of (currentStatus, targetStatus) from the BookingStatus enum, the status transition shall be allowed only if it matches one of: PENDING→CONFIRMED, CONFIRMED→IN_PROGRESS, IN_PROGRESS→COMPLETED, or {PENDING,CONFIRMED,IN_PROGRESS,CANCELLED}→CANCELLED. All other transitions shall be rejected with "Invalid status transition".

**Validates: Requirements 8.1, 8.5**

### Property 6: Booking creation persists all fields with correct defaults

*For any* valid CreateBookingRequest with existing user, artist, and design IDs, the created Booking record shall have: bookingStatus=PENDING (for ONLINE payment), price equal to the design's price (not client-submitted), and all customer fields (name, phone, email, address, scheduledDateTime) matching the request values.

**Validates: Requirements 7.2, 7.4**

### Property 7: Missing required fields return 400

*For any* CreateBookingRequest where at least one required field (userId, artistId, designId, scheduledDateTime, customerName, customerPhone, serviceAddress) is missing or blank, the Booking_API shall return a 400 Bad Request response.

**Validates: Requirements 7.1**

### Property 8: PAY_AFTER_SERVICE booking skips payment gateway

*For any* valid booking request with paymentMethod=PAY_AFTER_SERVICE, the created booking shall have bookingStatus=CONFIRMED, paymentStatus=PAY_AFTER_SERVICE, and razorpayOrderId=null.

**Validates: Requirements 5.3**

### Property 9: Online booking returns Razorpay order ID

*For any* valid booking request with paymentMethod=ONLINE, the booking response shall contain a non-null razorpayOrderId, and the Razorpay order shall be created with amount equal to price × 100 (paise).

**Validates: Requirements 5.2, 6.1**

### Property 10: Razorpay signature verification correctness

*For any* orderId, paymentId, and keySecret, the verifySignature function shall return true only when the provided signature equals HMAC-SHA256(orderId + "|" + paymentId, keySecret). For any other signature value, it shall return false.

**Validates: Requirements 6.4**

### Property 11: Payment verification updates status based on signature validity

*For any* PENDING booking with a razorpayOrderId, submitting a valid signature shall update the booking to bookingStatus=CONFIRMED and paymentStatus=PAID. Submitting an invalid signature shall leave the booking in bookingStatus=PENDING and paymentStatus=UNPAID and return an error.

**Validates: Requirements 6.5, 6.6**

### Property 12: Cancellation updates booking correctly

*For any* non-COMPLETED booking, cancellation shall set bookingStatus=CANCELLED, store the cancellation reason and cancelledBy value, and set refundAmount to (price × refundPercentage / 100).

**Validates: Requirements 9.5**

### Property 13: PAY_AFTER_SERVICE cancellation skips refund processing

*For any* booking with paymentStatus=PAY_AFTER_SERVICE, cancellation shall set bookingStatus=CANCELLED without initiating any refund (refundId remains null, paymentStatus remains PAY_AFTER_SERVICE).

**Validates: Requirements 9.7**

### Property 14: Refund initiation for PAID bookings

*For any* PAID booking being cancelled with a refund amount greater than zero, the system shall call the payment gateway refund API with the razorpayPaymentId and the calculated refund amount in paise, and update paymentStatus to REFUND_INITIATED.

**Validates: Requirements 10.1**

### Property 15: Booking retrieval round trip

*For any* booking created through the API, fetching that booking by its ID shall return all fields matching the original creation data plus any subsequent status updates.

**Validates: Requirements 12.1**

### Property 16: User bookings sorted by scheduled time descending

*For any* user with multiple bookings, the getUserBookings endpoint shall return bookings sorted by scheduledDateTime in descending order (most recent first).

**Validates: Requirements 12.2**

### Property 17: Date and time selection stored in ViewModel state

*For any* valid date (today or future) and any time (hour 1-12, minute 0-59, AM/PM), calling selectDate and selectTime on the BookingViewModel shall result in the UI state reflecting those exact values.

**Validates: Requirements 2.1**

### Property 18: User profile pre-population

*For any* authenticated user with name, phone, and email, initializing the BookingViewModel shall pre-populate customerName, customerPhone, and customerEmail in the UI state with the user's profile values.

**Validates: Requirements 3.2**

## Error Handling

### Backend Error Handling

| Scenario | HTTP Status | Response Body |
|---|---|---|
| Missing required booking field | 400 Bad Request | `{"message": "Field X is required"}` |
| User/Artist/Design not found | 404 Not Found | `{"message": "X not found"}` |
| Booking not found | 404 Not Found | `{"message": "Booking not found"}` |
| Invalid status transition | 400 Bad Request | `{"message": "Invalid status transition"}` |
| Razorpay signature verification failed | 400 Bad Request | `{"message": "Payment verification failed"}` |
| Razorpay order creation failed | 500 Internal Server Error | `{"message": "Failed to create payment order"}` |
| Refund initiation failed | 500 Internal Server Error | `{"message": "Failed to initiate refund"}` |
| Cancel completed booking | 400 Bad Request | `{"message": "Completed bookings cannot be cancelled"}` |
| Invalid phone format | 400 Bad Request | `{"message": "Phone number must be exactly 10 digits"}` |

New exception handlers added to `GlobalExceptionHandler`:

```kotlin
@ExceptionHandler(BookingNotFoundException::class)
fun handleBookingNotFound(ex: BookingNotFoundException): ResponseEntity<MessageResponse> {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(MessageResponse(message = ex.message ?: "Booking not found"))
}

@ExceptionHandler(InvalidStatusTransitionException::class)
fun handleInvalidTransition(ex: InvalidStatusTransitionException): ResponseEntity<MessageResponse> {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(MessageResponse(message = ex.message ?: "Invalid status transition"))
}

@ExceptionHandler(PaymentVerificationException::class)
fun handlePaymentVerification(ex: PaymentVerificationException): ResponseEntity<MessageResponse> {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(MessageResponse(message = ex.message ?: "Payment verification failed"))
}

@ExceptionHandler(RefundFailedException::class)
fun handleRefundFailed(ex: RefundFailedException): ResponseEntity<MessageResponse> {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(MessageResponse(message = ex.message ?: "Failed to initiate refund"))
}

@ExceptionHandler(InvalidBookingRequestException::class)
fun handleInvalidBookingRequest(ex: InvalidBookingRequestException): ResponseEntity<MessageResponse> {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(MessageResponse(message = ex.message ?: "Invalid booking request"))
}
```

### Frontend Error Handling

- **Network errors**: Caught in `BookingRepositoryImpl`, surfaced as `Result.failure` with user-friendly messages, displayed via `BookingUiState.error`
- **Validation errors**: Displayed inline via `BookingUiState.fieldErrors` map (key = field name, value = error message)
- **Razorpay checkout failure/cancellation**: `onPaymentFailure` callback sets error state, user can retry or switch to PAY_AFTER_SERVICE
- **401 on booking API calls**: Handled by existing ApiClient auth interceptor (refresh token → retry → navigate to auth)
- **404 on booking fetch**: Displayed as error state with "Booking not found" message

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` for both backend (JVM) and frontend (KMP common).

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each test is tagged with a comment referencing the design property:
```
// Feature: booking-flow-payments, Property {N}: {property_text}
```

Each correctness property is implemented by a single property-based test.

Property tests to implement:

1. **Cancellation refund percentage** (Property 1): Generate random `LocalDateTime` service times (varying hours from now) and random `CancelledBy` values. Verify the returned percentage matches the tiered policy.
2. **Past date rejection** (Property 2): Generate random dates before today. Verify the validation function rejects all of them.
3. **User details validation** (Property 3): Generate random combinations of name/phone/address with some empty and some with invalid phone lengths. Verify validation fails when any required field is empty or phone is not 10 digits.
4. **Step index bounded + back preserves data** (Property 4): Generate random sequences of next/previous actions with random field data. Verify step stays in [0,2] and backward navigation preserves all fields.
5. **Status transition rules** (Property 5): Generate all pairs of (BookingStatus, BookingStatus). Verify only allowed transitions succeed and others throw InvalidStatusTransitionException.
6. **Booking creation fields** (Property 6): Generate random valid booking requests. Create bookings and verify all fields match, price comes from design, and default status is PENDING.
7. **Missing fields return 400** (Property 7): Generate booking requests with random required fields set to blank/null. Verify 400 response.
8. **PAY_AFTER_SERVICE booking** (Property 8): Generate valid requests with PAY_AFTER_SERVICE. Verify CONFIRMED status, PAY_AFTER_SERVICE payment status, null razorpayOrderId.
9. **Online booking returns order ID** (Property 9): Generate valid requests with ONLINE payment. Verify non-null razorpayOrderId and correct paise amount.
10. **Signature verification** (Property 10): Generate random orderId, paymentId, keySecret strings. Compute expected HMAC-SHA256 signature. Verify function accepts correct signature and rejects random strings.
11. **Payment verification status update** (Property 11): Create PENDING bookings with razorpayOrderId. Submit valid/invalid signatures. Verify status transitions accordingly.
12. **Cancellation updates booking** (Property 12): Create non-COMPLETED bookings. Cancel with random reasons. Verify CANCELLED status, reason stored, refund amount calculated.
13. **PAY_AFTER_SERVICE cancellation** (Property 13): Create PAY_AFTER_SERVICE bookings. Cancel them. Verify no refund initiated, paymentStatus unchanged.
14. **Refund initiation** (Property 14): Create PAID bookings. Cancel with refund > 0. Verify Razorpay refund API called with correct amount, paymentStatus=REFUND_INITIATED.
15. **Booking retrieval round trip** (Property 15): Create bookings with random data. Fetch by ID. Verify all fields match.
16. **User bookings sorted** (Property 16): Create multiple bookings for a user with random scheduledDateTimes. Fetch by userId. Verify descending order.
17. **Date/time selection** (Property 17): Generate random valid dates and times. Call selectDate/selectTime. Verify UI state matches.
18. **User profile pre-population** (Property 18): Generate random user profiles. Initialize ViewModel. Verify pre-populated fields match.

### Unit Testing

Unit tests complement property tests for specific examples, edge cases, and integration points:

- **Edge cases**: Cancellation exactly at 1-hour and 4-hour boundaries, cancellation of COMPLETED booking (should fail), booking with non-existent user/artist/design IDs, Razorpay order creation failure, refund initiation failure
- **Integration tests**: Full booking flow (create → verify payment → confirm), full cancellation flow (create → pay → cancel → refund), PAY_AFTER_SERVICE flow end-to-end
- **Razorpay mock tests**: Verify RazorpayService correctly calls the SDK, handles SDK exceptions gracefully
- **API endpoint tests**: Verify correct HTTP status codes, response shapes, and authentication requirements on all booking endpoints
- **Frontend ViewModel tests**: Verify loading/error state transitions during async operations, Razorpay checkout launch trigger

### Test Organization

```
Backend:
  application/src/test/kotlin/com/occasi/application/
    service/CancellationEnginePropertyTest.kt    — Property 1
    service/BookingServicePropertyTest.kt        — Properties 6, 7, 8, 9, 11, 12, 13, 14
    service/RazorpayServicePropertyTest.kt       — Property 10
    service/BookingServiceTest.kt                — Edge cases, integration tests
    controller/BookingControllerTest.kt          — Properties 5, 15, 16, API tests

Frontend:
  Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/
    presentation/booking/BookingViewModelPropertyTest.kt  — Properties 2, 3, 4, 17, 18
    data/repository/BookingRepositoryPropertyTest.kt      — Round-trip tests
```
