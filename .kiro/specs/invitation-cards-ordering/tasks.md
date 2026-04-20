# Implementation Plan: Invitation Cards Ordering

## Overview

This plan restructures the InvitationCard entity, adds CardOrder and CardReview entities with full service/controller layers, updates the DataSeeder, adds backend property-based and unit tests (Kotest), updates the KMP Compose frontend models/DTOs/mappers, builds new screens (CardOrderScreen, WriteReviewScreen, CardOrderHistoryScreen, CardOrderDetailScreen), and adds frontend tests. Tasks follow the order: backend model restructure → backend new entities/services → backend tests → frontend model update → frontend new screens → frontend tests → checkpoints.

## Tasks

- [x] 1. Restructure InvitationCard backend entity and update existing layers
  - [x] 1.1 Restructure the InvitationCard entity
    - In `application/src/main/kotlin/com/occasi/application/model/InvitationCard.kt`, drop fields: `priceRange`, `width`, `height`, `paperType`, `printQuality`, `isCustomizable`
    - Add new fields: `finish` (String), `printType` (String), `size` (String), `averageRating` (Double, default 0.0), `reviewCount` (Int, default 0)
    - Keep existing fields: `id`, `name`, `description`, `imageUrl`, `price`, `material`, `paperWeight`, `minOrderQuantity`, `tags`, `numberOfOrders`
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 1.9_

  - [x] 1.2 Update InvitationCardRepository
    - In `application/src/main/kotlin/com/occasi/application/repository/InvitationCardRepository.kt`, remove `findByPriceRange`, `findByPriceBetween`, `findByPaperType` methods
    - Add `findByFinish(finish: String): List<InvitationCard>` method
    - Keep `findByMaterial`
    - _Requirements: 2.4, 2.5_

  - [x] 1.3 Update InvitationCardService
    - In `application/src/main/kotlin/com/occasi/application/service/InvitationCardService.kt`, remove `getCardsByPriceRange`, `getCardsByPriceBetween`, `getCardsByPaperType` methods
    - Add `getCardsByFinish(finish: String)`, `incrementOrderCount(cardId: Long)`, `recalculateRating(cardId: Long, newRating: Int)` methods
    - Add validation in `saveCard` that `price > 0` and `minOrderQuantity > 0`
    - _Requirements: 1.10, 1.11, 2.4, 2.5, 4.3, 9.3_

  - [x] 1.4 Update InvitationCardController
    - In `application/src/main/kotlin/com/occasi/application/controller/InvitationCardController.kt`, replace filter params with `material` and `finish` query params
    - Remove `/price-range/{range}`, `/material/{material}`, `/paper-type/{paperType}` path-based endpoints
    - Keep `GET /invitation-cards` (with optional `material` and `finish` query params) and `GET /invitation-cards/{id}`
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6_

  - [x] 1.5 Update DataSeeder for new InvitationCard fields
    - In `application/src/main/kotlin/com/occasi/application/config/DataSeeder.kt`, replace `paperTypes`/`printQualities` lists with `finishes` (MATTE, GLOSSY, TEXTURED, EMBOSSED, FOIL_STAMPED) and `printTypes` (DIGITAL, OFFSET, SCREEN_PRINT, LETTERPRESS)
    - Replace `width`/`height` generation with `size` string (e.g. "5×7 inches")
    - Remove `priceRange`, `isCustomizable`, `printQuality`, `paperType`, `width`, `height` from card generation
    - Add `averageRating` (default 0.0) and `reviewCount` (default 0) to generated cards
    - _Requirements: 1.1, 1.9_

- [x] 2. Create CardOrder backend entity, service, and controller
  - [x] 2.1 Create CardOrder entity and OrderStatus enum
    - Create `application/src/main/kotlin/com/occasi/application/model/CardOrder.kt` with fields: `id`, `cardId`, `customerId`, `quantity`, `isSample`, `totalPrice`, `status` (OrderStatus enum), `deliveryAddress`, `orderDate`, `razorpayOrderId`, `razorpayPaymentId`
    - Create `OrderStatus` enum: PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    - _Requirements: 8.1, 8.2, 8.3_

  - [x] 2.2 Create CardOrderRepository
    - Create `application/src/main/kotlin/com/occasi/application/repository/CardOrderRepository.kt` with `findByCustomerIdOrderByOrderDateDesc` and `findByCardIdAndCustomerIdAndIsSampleAndStatusNot` methods
    - _Requirements: 8.7_

  - [x] 2.3 Create CardOrder request/response DTOs
    - Create `application/src/main/kotlin/com/occasi/application/dto/CardOrderDtos.kt` with `CreateCardOrderRequest`, `CreateSampleOrderRequest`, `VerifyPaymentRequest` (reuse or create), `UpdateOrderStatusRequest`, and `CardOrderResponse`
    - _Requirements: 9.1, 9.2_

  - [x] 2.4 Create CardOrder exception classes
    - Create `application/src/main/kotlin/com/occasi/application/exception/CardOrderExceptions.kt` with `CardOrderNotFoundException`, `DuplicateSampleOrderException`, `InvalidOrderQuantityException`, `InvalidOrderStatusTransitionException`
    - Register all four exceptions in `GlobalExceptionHandler` with appropriate HTTP status codes (404, 409, 400, 400)
    - _Requirements: 6.5, 8.4, 9.5_

  - [x] 2.5 Create CardOrderService
    - Create `application/src/main/kotlin/com/occasi/application/service/CardOrderService.kt` following the BookingService pattern
    - Implement `createOrder` (validate quantity ≥ minOrderQuantity for non-sample, calculate totalPrice = quantity × price, set status PENDING, create Razorpay order, increment card numberOfOrders)
    - Implement `createSampleOrder` (enforce quantity=1, check for duplicate non-cancelled sample, totalPrice = card price, increment card numberOfOrders)
    - Implement `verifyPayment` (verify Razorpay signature, update status to CONFIRMED)
    - Implement `updateStatus` with transition validation (PENDING→CONFIRMED→PROCESSING→SHIPPED→DELIVERED, or PENDING/CONFIRMED/PROCESSING→CANCELLED)
    - Implement cancellation refund logic: CONFIRMED/PROCESSING → full Razorpay refund; PENDING → no refund
    - Implement `getOrder`, `getCustomerOrders`, `hasSampleOrder`
    - _Requirements: 6.1, 6.2, 6.5, 7.2, 7.4, 8.3, 8.4, 8.5, 8.6, 9.1, 9.2, 9.3, 9.4, 9.5_

  - [x] 2.6 Create CardOrderController
    - Create `application/src/main/kotlin/com/occasi/application/controller/CardOrderController.kt` with endpoints:
      - `POST /card-orders` — create order
      - `POST /card-orders/{orderId}/verify-payment` — verify Razorpay payment
      - `PATCH /card-orders/{orderId}/status` — update status
      - `GET /card-orders/{orderId}` — get single order
      - `GET /card-orders/customer/{customerId}` — get customer orders
      - `GET /card-orders/sample-check?cardId=&customerId=` — check sample order existence
    - _Requirements: 8.7, 8.8, 9.1, 9.2_

- [x] 3. Create CardReview backend entity, service, and controller
  - [x] 3.1 Create CardReview entity
    - Create `application/src/main/kotlin/com/occasi/application/model/CardReview.kt` with fields: `id`, `cardId`, `orderId`, `customerId`, `overallRating`, `designAccuracyRating`, `printQualityRating`, `paperFeelRating`, `packagingRating`, `reviewText`, `photoUrls`, `createdAt`
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5_

  - [x] 3.2 Create CardReviewRepository
    - Create `application/src/main/kotlin/com/occasi/application/repository/CardReviewRepository.kt` with `findByCardIdOrderByCreatedAtDesc` and `findByOrderId` methods
    - _Requirements: 5.3_

  - [x] 3.3 Create CardReview request/response DTOs
    - Create `application/src/main/kotlin/com/occasi/application/dto/CardReviewDtos.kt` with `CreateReviewRequest` and `CardReviewResponse`
    - `CardReviewResponse` must include `customerName` for display
    - _Requirements: 5.4_

  - [x] 3.4 Create CardReview exception classes
    - Create `application/src/main/kotlin/com/occasi/application/exception/CardReviewExceptions.kt` with `ReviewNotEligibleException`, `DuplicateReviewException`, `InvalidRatingException`
    - Register in `GlobalExceptionHandler` with HTTP 403, 409, 400 respectively
    - _Requirements: 3.6, 4.1, 4.2, 4.4_

  - [x] 3.5 Create CardReviewService
    - Create `application/src/main/kotlin/com/occasi/application/service/CardReviewService.kt`
    - Implement `createReview`: validate overallRating 1–5, validate each non-null category rating 1–5, verify customer has DELIVERED order for card, verify no existing review for order, save review, recalculate card averageRating and increment reviewCount
    - Implement `getReviewsForCard`: return reviews sorted by createdAt descending, include customer name
    - _Requirements: 3.6, 4.1, 4.2, 4.3, 4.4, 5.3, 5.4_

  - [x] 3.6 Create CardReviewController
    - Create `application/src/main/kotlin/com/occasi/application/controller/CardReviewController.kt` with endpoints:
      - `POST /invitation-cards/{cardId}/reviews` — create review
      - `GET /invitation-cards/{cardId}/reviews` — get reviews for card
    - _Requirements: 5.1, 5.2_

- [x] 4. Checkpoint — Backend compilation and smoke test
  - Ensure all backend code compiles. Ensure all tests pass, ask the user if questions arise.

- [x] 5. Backend property-based tests (Kotest)
  - [x] 5.1 Write property test for tag comma-separated round-trip
    - **Property 1: Tag comma-separated round-trip**
    - Create `application/src/test/kotlin/com/occasi/application/TagParsingPropertyTest.kt`
    - For any list of non-empty tag strings (no commas), joining with commas and splitting by commas produces the original list
    - **Validates: Requirements 1.6**

  - [x] 5.2 Write property test for photoUrl comma-separated round-trip
    - **Property 2: PhotoUrl comma-separated round-trip**
    - In `TagParsingPropertyTest.kt`, add test for S3 URL strings round-trip
    - **Validates: Requirements 3.4**

  - [x] 5.3 Write property test for InvitationCard positive field validation
    - **Property 3: InvitationCard positive field validation**
    - Create `application/src/test/kotlin/com/occasi/application/InvitationCardServicePropertyTest.kt`
    - For any integer values of price and minOrderQuantity, validation accepts iff both > 0
    - **Validates: Requirements 1.10, 1.11**

  - [x] 5.4 Write property test for review rating validation
    - **Property 4: Review rating validation**
    - Create `application/src/test/kotlin/com/occasi/application/CardReviewServicePropertyTest.kt`
    - For any overallRating and nullable category ratings, validation accepts iff overallRating in [1,5] and every non-null category in [1,5]
    - **Validates: Requirements 3.2, 3.3, 3.6**

  - [x] 5.5 Write property test for review eligibility requires delivered order
    - **Property 5: Review eligibility requires delivered order**
    - In `CardReviewServicePropertyTest.kt`, test that review creation succeeds only when customer has DELIVERED order
    - **Validates: Requirements 4.1, 4.4**

  - [x] 5.6 Write property test for one review per order
    - **Property 6: One review per order**
    - In `CardReviewServicePropertyTest.kt`, test that a second review for the same order is rejected
    - **Validates: Requirements 4.2**

  - [x] 5.7 Write property test for rating recalculation correctness
    - **Property 7: Rating recalculation correctness**
    - In `CardReviewServicePropertyTest.kt`, for any sequence of ratings, averageRating equals arithmetic mean and reviewCount equals count
    - **Validates: Requirements 4.3, 1.8**

  - [x] 5.8 Write property test for card filter correctness
    - **Property 8: Card filter correctness**
    - In `InvitationCardServicePropertyTest.kt`, for any filter value, returned cards all match and no matching cards are excluded
    - **Validates: Requirements 2.4, 2.5**

  - [x] 5.9 Write property test for sample order invariants
    - **Property 11: Sample order invariants**
    - Create `application/src/test/kotlin/com/occasi/application/CardOrderServicePropertyTest.kt`
    - For any sample order, quantity=1, isSample=true, totalPrice=card price
    - **Validates: Requirements 6.1, 6.2, 9.4**

  - [x] 5.10 Write property test for duplicate sample order rejection
    - **Property 12: Duplicate sample order rejection**
    - In `CardOrderServicePropertyTest.kt`, test that a second sample order for same customer+card is rejected with 409
    - **Validates: Requirements 6.5**

  - [x] 5.11 Write property test for bulk order total price calculation
    - **Property 13: Bulk order total price calculation**
    - In `CardOrderServicePropertyTest.kt`, for any quantity and price, totalPrice = quantity × price
    - **Validates: Requirements 7.2**

  - [x] 5.12 Write property test for order initial status is PENDING
    - **Property 15: Order initial status is PENDING**
    - In `CardOrderServicePropertyTest.kt`, for any new order, initial status is PENDING
    - **Validates: Requirements 8.3**

  - [x] 5.13 Write property test for order status transition validation
    - **Property 16: Order status transition validation**
    - In `CardOrderServicePropertyTest.kt`, for any current status S and target T, transition succeeds iff it follows the allowed graph
    - **Validates: Requirements 8.4**

  - [x] 5.14 Write property test for order creation increments numberOfOrders
    - **Property 17: Order creation increments numberOfOrders**
    - In `CardOrderServicePropertyTest.kt`, for any successful order creation, card numberOfOrders increases by 1
    - **Validates: Requirements 9.3**

  - [x] 5.15 Write property test for non-sample order minimum quantity validation
    - **Property 18: Non-sample order minimum quantity validation**
    - In `CardOrderServicePropertyTest.kt`, for any non-sample order with quantity < minOrderQuantity, request is rejected
    - **Validates: Requirements 9.5**

  - [x] 5.16 Write property test for reviews sorted by createdAt descending
    - **Property 10: Reviews sorted by createdAt descending**
    - In `CardReviewServicePropertyTest.kt`, for any set of reviews, returned list is sorted descending by createdAt
    - **Validates: Requirements 5.3**

- [x] 6. Checkpoint — Backend tests
  - Ensure all tests pass, ask the user if questions arise.

- [x] 7. Update frontend domain models, DTOs, and mappers
  - [x] 7.1 Restructure frontend InvitationCard domain model
    - In `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/InvitationCard.kt`:
    - Remove `PriceRange`, `PaperType`, `PrintQuality` enums
    - Remove fields: `priceRange`, `width`, `height`, `paperType`, `printQuality`, `isCustomizable`
    - Add `Finish` enum (MATTE, GLOSSY, TEXTURED, EMBOSSED, FOIL_STAMPED) and `PrintType` enum (DIGITAL, OFFSET, SCREEN_PRINT, LETTERPRESS)
    - Add fields: `finish` (Finish), `printType` (PrintType), `size` (String), `averageRating` (Double), `reviewCount` (Int)
    - Keep `CardMaterial` enum unchanged
    - _Requirements: 14.1, 14.4, 14.5, 14.6_

  - [x] 7.2 Update frontend InvitationCardDto
    - In `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/InvitationCardDto.kt`:
    - Remove deprecated fields: `priceRange`, `width`, `height`, `paperType`, `printQuality`, `isCustomizable`
    - Add new fields: `finish` (String), `printType` (String), `size` (String), `averageRating` (Double), `reviewCount` (Int)
    - _Requirements: 14.2_

  - [x] 7.3 Update frontend InvitationCardMapper
    - In `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/InvitationCardMapper.kt`:
    - Map `finish` → `Finish.valueOf(finish)`, `printType` → `PrintType.valueOf(printType)`, `size` directly, `averageRating`, `reviewCount`
    - Remove mappings for deprecated fields
    - _Requirements: 14.3_

  - [x] 7.4 Create frontend CardOrder domain model and DTO
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/CardOrder.kt` with `CardOrder` data class and `OrderStatus` enum
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/CardOrderDto.kt`
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/CardOrderMapper.kt`
    - _Requirements: 8.1, 8.2_

  - [x] 7.5 Create frontend CardReview domain model and DTO
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/CardReview.kt` with `CardReview` data class
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/CardReviewDto.kt`
    - Create `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/CardReviewMapper.kt`
    - _Requirements: 3.1, 5.4_

  - [x] 7.6 Create frontend API service methods for card orders and reviews
    - Add card order API methods (create order, verify payment, get orders, get order detail, sample check) to the API service layer
    - Add card review API methods (create review, get reviews for card) to the API service layer
    - _Requirements: 9.1, 9.2, 5.1, 5.2_

  - [x] 7.7 Add navigation routes for new screens
    - Add `CardOrder`, `WriteReview`, `CardOrderHistory`, `CardOrderDetail` routes to the Screen sealed class / navigation graph
    - Wire navigation in the NavHost
    - _Requirements: 10.5, 10.6, 10.7, 13.4_

- [x] 8. Checkpoint — Frontend model compilation
  - Ensure all frontend code compiles. Ensure all tests pass, ask the user if questions arise.

- [x] 9. Build frontend screens
  - [x] 9.1 Redesign InvitationCardDetailScreen
    - Update card specifications section to display: finish, printType, size, material, paperWeight
    - Display averageRating and reviewCount from card data
    - Display individual CardReview entries (overall rating, category ratings, text, photos)
    - Replace hardcoded "Real Images" gallery with customer review photos
    - Add "Order This Card" button → navigates to bulk order flow
    - Add "Order Sample" button → initiates sample order flow; disable with "Sample Ordered" if non-cancelled sample exists (check via sample-check API)
    - Add "Write a Review" button → navigates to WriteReviewScreen
    - Show loading indicator while reviews load
    - Display "Same-day delivery" messaging for sample orders
    - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5, 10.6, 10.7, 10.8, 6.3, 6.4, 6.6_

  - [x] 9.2 Build CardOrderScreen (sample + bulk)
    - Quantity selector enforcing minOrderQuantity as minimum (for bulk); fixed quantity=1 for sample
    - Calculate and display totalPrice = quantity × price
    - Order summary: card name, quantity, unit price, total price
    - Delivery address input field
    - Razorpay checkout integration (reuse existing Razorpay pattern)
    - Handle payment success (verify payment, navigate to order detail) and failure (show error, allow retry)
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 6.1, 6.2_

  - [x] 9.3 Build WriteReviewScreen
    - 5-star rating selector for overall rating (required)
    - Optional 5-star selectors for: Design Accuracy, Print Quality, Paper Feel, Packaging
    - Optional text input for written review
    - Photo upload using existing S3 upload pipeline
    - Submit sends data to POST /invitation-cards/{cardId}/reviews
    - On failure: show error message, retain form data
    - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.5, 11.6_

  - [x] 9.4 Build CardOrderHistoryScreen
    - List all CardOrders for authenticated customer
    - Display card name, quantity, total price, order date, current status per order
    - Visually distinguish sample orders from bulk orders
    - Tap order → navigate to CardOrderDetailScreen
    - Show loading indicator while data loads
    - Show error message with retry on load failure
    - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5, 13.6_

  - [x] 9.5 Build CardOrderDetailScreen
    - Display full order information: card name, quantity, sample/bulk, total price, delivery address, order date, status
    - Display status timeline visualization
    - Show cancel button for PENDING/CONFIRMED/PROCESSING orders
    - _Requirements: 13.4, 8.4_

  - [x] 9.6 Update InvitationCardsListScreen
    - Grid cards display: card name, price, imageUrl, averageRating
    - Support tag-based filtering using restructured tags field
    - Remove deprecated field displays (priceRange badge, paperType, printQuality)
    - Show "No ratings yet" when card has no reviews
    - _Requirements: 12.1, 12.2, 12.3, 12.4_

- [x] 10. Checkpoint — Frontend screens
  - Ensure all frontend code compiles. Ensure all tests pass, ask the user if questions arise.

- [x] 11. Frontend property-based and unit tests
  - [x] 11.1 Write property test for DTO serialization round-trip
    - **Property 20: DTO serialization round-trip**
    - Create `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/InvitationCardMapperPropertyTest.kt`
    - For any valid InvitationCardDto, serialize to JSON and deserialize back produces equivalent DTO
    - **Validates: Requirements 14.2**

  - [x] 11.2 Write property test for mapper enum correctness
    - **Property 21: Mapper enum correctness**
    - In `InvitationCardMapperPropertyTest.kt`, for any valid DTO with valid enum strings, mapper produces correct enum values
    - **Validates: Requirements 14.3**

  - [x] 11.3 Write property test for tag-based filtering on list screen
    - **Property 19: Tag-based filtering on list screen**
    - In `InvitationCardMapperPropertyTest.kt`, for any selected tag, filtered list contains exactly cards with that tag
    - **Validates: Requirements 12.2**

  - [x] 11.4 Write property test for quantity selector enforces minimum
    - **Property 14: Quantity selector enforces minimum**
    - Test that for any card with minOrderQuantity=N, the selector does not accept values < N
    - **Validates: Requirements 7.1**

- [x] 12. Final checkpoint — Full integration
  - Ensure all backend and frontend tests pass. Ensure all code compiles across both workspaces. Ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation after each major phase
- Property tests validate universal correctness properties from the design document
- Backend tests use Kotest with kotest-property; frontend tests use kotlin-test
- The existing Razorpay integration (RazorpayService) and S3 upload pipeline are reused, not rebuilt
