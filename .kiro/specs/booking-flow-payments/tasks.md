# Implementation Plan: Booking Flow & Payments

## Overview

This plan implements the full booking flow and payment system across the Spring Boot backend and KMP Compose frontend. Tasks are ordered so that backend foundations (model, enums, DTOs) come first, then backend services (Razorpay, cancellation, booking lifecycle), then frontend data layer, ViewModel, UI screens, and finally integration wiring. Each task builds on the previous ones with no orphaned code.

## Tasks

- [x] 1. Backend model and enum foundations
  - [x] 1.1 Create backend enums and update Booking entity
    - Create `BookingStatus`, `PaymentStatus`, `PaymentMethod`, `CancelledBy` enums in `application/src/main/kotlin/com/occasi/application/model/`
    - Update `Booking.kt` entity: replace `status: String` with `bookingStatus: BookingStatus`, add `paymentStatus`, `paymentMethod`, `scheduledDateTime`, `customerName`, `customerPhone`, `customerEmail`, `serviceAddress`, `razorpayOrderId`, `razorpayPaymentId`, `refundAmount`, `refundId`, `cancellationReason`, `cancelledBy` fields with JPA `@Enumerated(EnumType.STRING)` annotations
    - Update `BookingRepository` with `findByUserIdOrderByScheduledDateTimeDesc` and `findByArtistId` queries
    - _Requirements: 13.1, 13.2, 13.3_

  - [x] 1.2 Create backend DTOs and custom exceptions
    - Create `CreateBookingRequest`, `VerifyPaymentRequest`, `CancelBookingRequest`, `UpdateStatusRequest`, `BookingResponse` DTOs in `application/src/main/kotlin/com/occasi/application/dto/`
    - Create custom exceptions: `BookingNotFoundException`, `InvalidStatusTransitionException`, `PaymentVerificationException`, `RefundFailedException`, `InvalidBookingRequestException` in `application/src/main/kotlin/com/occasi/application/exception/`
    - Add exception handlers to `GlobalExceptionHandler` for all new exceptions with correct HTTP status codes (404, 400, 500)
    - _Requirements: 7.3, 8.5, 12.3_

- [x] 2. Backend Razorpay and cancellation services
  - [x] 2.1 Add Razorpay dependency and configuration
    - Add `implementation("com.razorpay:razorpay-java:1.4.6")` to `application/build.gradle.kts`
    - Add `razorpay.key-id` and `razorpay.key-secret` properties to `application.properties`
    - _Requirements: 6.1_

  - [x] 2.2 Implement RazorpayService
    - Create `RazorpayService` in `application/src/main/kotlin/com/occasi/application/service/`
    - Implement `createOrder(amountInPaise, bookingId)` using Razorpay Java SDK to create an order with `currency=INR` and `receipt=booking_{id}`
    - Implement `verifySignature(orderId, paymentId, signature)` using HMAC-SHA256 comparison
    - Implement `initiateRefund(paymentId, amountInPaise)` using Razorpay Refund API
    - _Requirements: 6.1, 6.4, 10.1_

  - [x] 2.3 Write property test for Razorpay signature verification
    - **Property 10: Razorpay signature verification correctness**
    - **Validates: Requirements 6.4**
    - File: `application/src/test/kotlin/com/occasi/application/service/RazorpayServicePropertyTest.kt`

  - [x] 2.4 Implement CancellationEngine
    - Create `CancellationEngine` in `application/src/main/kotlin/com/occasi/application/service/`
    - Implement `calculateRefundPercentage(serviceTime, cancelledBy)` as a pure function: ARTIST → 100%, CUSTOMER >4h → 100%, CUSTOMER 1-4h → 50%, CUSTOMER <1h → 0%
    - _Requirements: 9.1, 9.2, 9.3, 9.4_

  - [x] 2.5 Write property test for CancellationEngine
    - **Property 1: Cancellation refund percentage follows tiered policy**
    - **Validates: Requirements 9.1, 9.2, 9.3, 9.4**
    - File: `application/src/test/kotlin/com/occasi/application/service/CancellationEnginePropertyTest.kt`

- [x] 3. Backend BookingService and BookingController
  - [x] 3.1 Implement updated BookingService
    - Rewrite `BookingService` in `application/src/main/kotlin/com/occasi/application/service/BookingService.kt`
    - Implement `createBooking(request)`: validate required fields, resolve user/artist/design, set price from design, create Razorpay order if ONLINE, set CONFIRMED + PAY_AFTER_SERVICE if pay-after-service
    - Implement `verifyPayment(bookingId, paymentId, orderId, signature)`: delegate to RazorpayService, update to CONFIRMED/PAID on success
    - Implement `cancelBooking(bookingId, reason, cancelledBy)`: validate not COMPLETED, calculate refund via CancellationEngine, initiate refund via RazorpayService if PAID and refund > 0, set CANCELLED
    - Implement `updateStatus(bookingId, newStatus)`: validate transition per lifecycle rules (PENDING→CONFIRMED, CONFIRMED→IN_PROGRESS, IN_PROGRESS→COMPLETED, any except COMPLETED→CANCELLED)
    - Implement `getBooking(id)` and `getBookingsByUser(userId)` (sorted by scheduledDateTime desc)
    - _Requirements: 7.1, 7.2, 7.4, 7.5, 6.5, 6.6, 8.1, 8.2, 8.3, 8.4, 8.5, 9.5, 9.6, 9.7, 10.1, 10.2, 10.5, 12.1, 12.2, 12.3_

  - [x] 3.2 Write property tests for BookingService
    - **Property 6: Booking creation persists all fields with correct defaults**
    - **Property 7: Missing required fields return 400**
    - **Property 8: PAY_AFTER_SERVICE booking skips payment gateway**
    - **Property 9: Online booking returns Razorpay order ID**
    - **Property 11: Payment verification updates status based on signature validity**
    - **Property 12: Cancellation updates booking correctly**
    - **Property 13: PAY_AFTER_SERVICE cancellation skips refund processing**
    - **Property 14: Refund initiation for PAID bookings**
    - **Validates: Requirements 7.1, 7.2, 7.4, 5.2, 5.3, 6.5, 6.6, 9.5, 9.7, 10.1**
    - File: `application/src/test/kotlin/com/occasi/application/service/BookingServicePropertyTest.kt`

  - [x] 3.3 Implement updated BookingController
    - Rewrite `BookingController` in `application/src/main/kotlin/com/occasi/application/controller/BookingController.kt`
    - Add endpoints: `POST /bookings`, `POST /bookings/{id}/verify-payment`, `POST /bookings/{id}/cancel`, `PUT /bookings/{id}/status`, `GET /bookings/{id}`, `GET /bookings/user/{userId}`
    - Return proper `ResponseEntity` with correct HTTP status codes
    - _Requirements: 7.1, 7.5, 6.3, 9.5, 8.1, 12.1, 12.2_

  - [x] 3.4 Write property tests for BookingController
    - **Property 5: Booking status transitions follow lifecycle rules**
    - **Property 15: Booking retrieval round trip**
    - **Property 16: User bookings sorted by scheduled time descending**
    - **Validates: Requirements 8.1, 8.5, 12.1, 12.2**
    - File: `application/src/test/kotlin/com/occasi/application/controller/BookingControllerTest.kt`

- [x] 4. Checkpoint — Backend complete
  - Ensure all tests pass, ask the user if questions arise.

- [x] 5. Frontend data layer
  - [x] 5.1 Create frontend DTOs and domain model
    - Create `CreateBookingRequestDto`, `VerifyPaymentRequestDto`, `CancelBookingRequestDto`, `BookingResponseDto` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/remote/dto/BookingDtos.kt` with `@Serializable` annotations
    - Create `BookingDetail` domain model in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/model/BookingDetail.kt`
    - Create `BookingMapper` to map `BookingResponseDto` → `BookingDetail` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/mapper/BookingMapper.kt`
    - _Requirements: 12.1, 13.1_

  - [x] 5.2 Implement frontend BookingRepository
    - Create `BookingRepository` interface in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/repository/BookingRepository.kt`
    - Create `BookingRepositoryImpl` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/repository/BookingRepositoryImpl.kt` using `ApiClient` for HTTP calls to `/bookings` endpoints
    - Implement `createBooking`, `verifyPayment`, `cancelBooking`, `getBooking`, `getUserBookings` methods returning `Result<T>`
    - _Requirements: 7.1, 6.3, 9.5, 12.1, 12.2_

  - [x] 5.3 Create frontend use cases
    - Create `CreateBookingUseCase`, `VerifyPaymentUseCase`, `CancelBookingUseCase`, `GetBookingUseCase`, `GetUserBookingsUseCase` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/domain/usecase/`
    - Each use case wraps the corresponding repository method
    - _Requirements: 7.1, 6.3, 9.5, 12.1, 12.2_

- [x] 6. Frontend ViewModel and navigation
  - [x] 6.1 Update navigation Screen sealed class
    - Change `data object BookingDetails` to `data class BookingDetails(val designId: Long, val artistId: Long, val price: Int)` in `Screens.kt`
    - Add `data class BookingConfirmation(val bookingId: Long)` to `Screen`
    - Update all navigation call sites (DesignDetailScreen, ArtistDetailScreen) to pass parameters
    - _Requirements: 1.1, 11.1_

  - [x] 6.2 Create BookingUiState and BookingViewModel
    - Create `BookingUiState` data class with step index, date/time, user details, payment method, loading, error, fieldErrors, bookingResult, razorpayOrderId in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/bookingdetails/BookingUiState.kt`
    - Create `BookingViewModel` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/bookingdetails/BookingViewModel.kt`
    - Implement `selectDate`, `selectTime`, `setName`, `setPhone`, `setEmail`, `setAddress`, `selectPaymentMethod`, `nextStep`, `previousStep`, `submitBooking`, `onPaymentSuccess`, `onPaymentFailure`
    - Validate date not in past, phone is 10 digits, required fields non-empty before step progression
    - Pre-populate user details from authenticated user profile
    - _Requirements: 1.2, 2.1, 2.2, 2.3, 2.4, 3.1, 3.2, 3.3, 3.4, 3.5, 4.1, 4.2, 4.3, 4.4, 4.5, 5.1, 5.2, 5.3, 5.4_

  - [x] 6.3 Write property tests for BookingViewModel
    - **Property 2: Past date rejection**
    - **Property 3: User details validation rejects invalid inputs**
    - **Property 4: Step index is bounded and back preserves data**
    - **Property 17: Date and time selection stored in ViewModel state**
    - **Property 18: User profile pre-population**
    - **Validates: Requirements 2.2, 3.3, 3.4, 4.1, 4.4, 2.1, 3.2**
    - File: `Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/presentation/booking/BookingViewModelPropertyTest.kt`

- [x] 7. Frontend UI screens
  - [x] 7.1 Refactor BookingDetailsScreen to use ViewModel
    - Rewrite `BookingFlowScreen` to accept `BookingViewModel` from Koin
    - Replace all `remember` state with ViewModel state via `collectAsState`
    - Wire `DateTimeStep` to ViewModel's `selectDate`/`selectTime` with past-date prevention
    - Wire `UserDetailsStep` to ViewModel's `setName`/`setPhone`/`setEmail`/`setAddress` with inline field error display
    - Wire `PaymentStep` to ViewModel's `selectPaymentMethod` showing real price, design name, artist name
    - Wire "Next"/"Complete Booking" button to ViewModel's `nextStep`/`submitBooking`
    - Wire "Back" navigation to ViewModel's `previousStep`
    - Show loading indicator during async operations
    - _Requirements: 1.2, 1.4, 2.1, 2.2, 3.1, 3.5, 4.1, 4.3, 4.4, 4.5, 5.1, 5.4_

  - [x] 7.2 Create RazorpayCheckout expect/actual
    - Create `expect class RazorpayCheckout` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/data/payment/RazorpayCheckout.kt` with `startPayment(orderId, amount, customerName, customerEmail, customerPhone, onSuccess, onFailure)`
    - Create `actual class RazorpayCheckout` for Android in `Occasi/composeApp/src/androidMain/` using `com.razorpay.Checkout` SDK
    - Create `actual class RazorpayCheckout` for iOS in `Occasi/composeApp/src/iosMain/` as a stub/placeholder
    - Wire Razorpay checkout launch in BookingViewModel when `razorpayOrderId` is set after online booking creation
    - _Requirements: 6.2, 6.7_

  - [x] 7.3 Create BookingConfirmationScreen
    - Create `BookingConfirmationScreen` in `Occasi/composeApp/src/commonMain/kotlin/org/occasi/project/presentation/bookingdetails/BookingConfirmationScreen.kt`
    - Display booking ID, design name, artist name, scheduled date/time, service address, payment method, amount, booking status
    - Add "Back to Home" button navigating to Home screen
    - _Requirements: 11.1, 11.2, 11.3_

- [x] 8. Wiring and DI integration
  - [x] 8.1 Update Koin DI module
    - Register `BookingRepositoryImpl` binding `BookingRepository` in `AppModule.kt`
    - Register `CreateBookingUseCase`, `VerifyPaymentUseCase`, `CancelBookingUseCase`, `GetBookingUseCase`, `GetUserBookingsUseCase`
    - Register parameterized `BookingViewModel` with `(designId, artistId, price)` parameters
    - _Requirements: 4.1, 4.2_

  - [x] 8.2 Wire navigation and screen routing
    - Update `AppNavigator` / main navigation composable to handle `Screen.BookingDetails(designId, artistId, price)` → `BookingFlowScreen` with ViewModel from Koin
    - Update navigation to handle `Screen.BookingConfirmation(bookingId)` → `BookingConfirmationScreen`
    - Update `DesignDetailScreen` and `ArtistDetailScreen` "Book Now" buttons to navigate with correct parameters
    - _Requirements: 1.1, 1.3, 11.1_

- [x] 9. Final checkpoint — Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- Backend tasks (1-4) are independent of frontend tasks (5-8) and can be developed in parallel after task 1 completes
- The Razorpay iOS actual implementation (7.2) can be a stub initially since the primary target is Android
