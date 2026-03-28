# Requirements Document

## Introduction

The Occasi marketplace currently has a BookingDetailsScreen with three hardcoded steps (date/time, user details, payment) that do not connect to any backend logic. The price is fixed at ₹5,000, user details are static placeholders, and the "Complete Booking" button performs no action. The backend Booking model stores minimal fields and the BookingService only creates a record without handling payments, scheduling, cancellations, or refunds.

This feature replaces the placeholder booking flow with a fully functional end-to-end system. The screen receives real context (design, artist, price) from detail screens, a BookingViewModel manages multi-step state, the backend gains scheduling, payment tracking, cancellation policies, and refund logic, and Razorpay is integrated as the payment gateway for the India market. Users can pay online or choose to pay cash after service. A tiered cancellation policy protects both customers and artists.

## Glossary

- **Booking_System**: The combined frontend and backend components that manage the lifecycle of a booking from creation through completion or cancellation.
- **BookingViewModel**: The Kotlin Multiplatform ViewModel that manages UI state across the three booking steps (date/time, user details, payment) and communicates with the data layer.
- **Booking_API**: The Spring Boot REST controller and service layer that handles booking CRUD operations, status transitions, payment verification, and cancellation/refund logic.
- **Payment_Gateway**: The Razorpay payment integration that processes online payments, generates order IDs, verifies payment signatures, and processes refunds.
- **Booking_Screen**: The Compose Multiplatform UI that presents the three-step booking flow (date/time selection, user details entry, payment method selection and confirmation).
- **Cancellation_Engine**: The backend component that evaluates cancellation eligibility based on time-before-service rules and calculates refund amounts.
- **Confirmation_Screen**: The UI displayed after a successful booking, showing booking ID, scheduled date/time, artist and design details, payment status, and a summary.
- **Booking_Status**: The lifecycle state of a booking, one of: PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED.
- **Payment_Status**: The payment state of a booking, one of: UNPAID, PAID, REFUND_INITIATED, REFUNDED, PAY_AFTER_SERVICE.
- **Service_Time**: The scheduled date and time when the henna artist is expected to arrive and perform the service.

## Requirements

### Requirement 1: Booking Context Navigation

**User Story:** As a customer, I want the booking screen to know which design and artist I selected, so that I see the correct price and service details throughout the booking flow.

#### Acceptance Criteria

1. WHEN a customer navigates to the Booking_Screen from a design detail or artist detail screen, THE Booking_Screen SHALL receive the design ID, artist ID, and price as navigation parameters.
2. WHEN the Booking_Screen loads with valid navigation parameters, THE BookingViewModel SHALL fetch the design name, artist name, and price from the backend and display them in the booking summary.
3. IF the Booking_Screen receives invalid or missing navigation parameters, THEN THE Booking_Screen SHALL display an error message and navigate the customer back to the previous screen.
4. THE Booking_Screen SHALL display the actual price from the design record instead of a hardcoded value.

### Requirement 2: Date and Time Selection

**User Story:** As a customer, I want to select a date and time for my henna service, so that the artist knows when to arrive.

#### Acceptance Criteria

1. THE Booking_Screen SHALL allow the customer to select a Service_Time consisting of a date and a time (hour, minute, AM/PM).
2. WHEN a customer selects a date, THE Booking_Screen SHALL prevent selection of dates in the past.
3. WHEN a customer selects a date that is today, THE Booking_Screen SHALL prevent selection of time slots that have already passed.
4. THE BookingViewModel SHALL store the selected date and time as part of the booking state and include the Service_Time in the booking submission.

### Requirement 3: User Details Collection

**User Story:** As a customer, I want to enter my contact details and service address, so that the artist can reach me.

#### Acceptance Criteria

1. THE Booking_Screen SHALL display editable fields for name, phone number, email address, and service address.
2. WHILE the customer is authenticated, THE BookingViewModel SHALL pre-populate the name, phone number, and email fields from the logged-in user profile.
3. WHEN the customer attempts to proceed from the user details step, THE BookingViewModel SHALL validate that name, phone number, and service address fields are non-empty.
4. WHEN the customer enters a phone number, THE BookingViewModel SHALL validate that the phone number contains exactly 10 digits.
5. IF any required field fails validation, THEN THE Booking_Screen SHALL display an inline error message next to the invalid field and prevent progression to the next step.

### Requirement 4: BookingViewModel State Management

**User Story:** As a developer, I want a ViewModel to manage the booking flow state, so that data persists across the three steps and the UI reacts to state changes.

#### Acceptance Criteria

1. THE BookingViewModel SHALL maintain the current step index (0, 1, or 2) and expose it as observable state.
2. THE BookingViewModel SHALL maintain the selected date/time, user details, and payment method as observable state.
3. WHEN the customer taps "Next", THE BookingViewModel SHALL validate the current step before advancing to the next step.
4. WHEN the customer taps "Back" or swipes backward, THE BookingViewModel SHALL return to the previous step without losing entered data.
5. THE BookingViewModel SHALL expose a loading state and an error state for asynchronous operations (booking creation, payment initiation).

### Requirement 5: Payment Method Selection

**User Story:** As a customer, I want to choose between paying online or paying cash after the service, so that I can use my preferred payment method.

#### Acceptance Criteria

1. THE Booking_Screen SHALL present two payment options: "Pay Online" and "Pay After Service".
2. WHEN the customer selects "Pay Online", THE Booking_Screen SHALL display the Razorpay payment flow upon booking submission.
3. WHEN the customer selects "Pay After Service", THE Booking_System SHALL create the booking with Payment_Status set to PAY_AFTER_SERVICE and skip the payment gateway flow.
4. THE BookingViewModel SHALL store the selected payment method as part of the booking state.

### Requirement 6: Razorpay Payment Integration

**User Story:** As a customer, I want to pay securely through Razorpay, so that my online payment is processed reliably.

#### Acceptance Criteria

1. WHEN the customer submits a booking with "Pay Online" selected, THE Booking_API SHALL create a Razorpay order with the booking amount in INR (paise).
2. WHEN the Razorpay order is created, THE Booking_Screen SHALL launch the Razorpay checkout with the order ID, amount, customer name, email, and phone number.
3. WHEN Razorpay returns a successful payment response, THE Booking_Screen SHALL send the payment ID, order ID, and signature to the Booking_API for verification.
4. WHEN the Booking_API receives payment verification data, THE Booking_API SHALL verify the Razorpay signature using HMAC-SHA256 with the Razorpay key secret.
5. WHEN the signature verification succeeds, THE Booking_API SHALL update the booking Payment_Status to PAID and Booking_Status to CONFIRMED.
6. IF the signature verification fails, THEN THE Booking_API SHALL reject the payment, keep the booking in PENDING status, and return an error response.
7. IF the Razorpay checkout is cancelled or fails on the client side, THEN THE Booking_Screen SHALL display an error message and allow the customer to retry payment or change the payment method.

### Requirement 7: Booking Creation API

**User Story:** As a developer, I want the backend to accept complete booking data, so that bookings are persisted with all required fields.

#### Acceptance Criteria

1. WHEN the Booking_API receives a booking creation request, THE Booking_API SHALL validate that the user ID, artist ID, design ID, scheduled date/time, customer name, phone number, and service address are present.
2. WHEN all fields are valid, THE Booking_API SHALL create a Booking record with Booking_Status set to PENDING and the price taken from the design record.
3. IF any required field is missing or invalid, THEN THE Booking_API SHALL return a 400 Bad Request response with a descriptive error message.
4. THE Booking_API SHALL store the scheduled Service_Time, customer name, phone number, email, and service address on the Booking record.
5. WHEN a booking is created with "Pay Online" selected, THE Booking_API SHALL return the Razorpay order ID in the response so the client can initiate payment.

### Requirement 8: Booking Status Lifecycle

**User Story:** As a customer, I want my booking to progress through clear statuses, so that I know the current state of my service.

#### Acceptance Criteria

1. THE Booking_System SHALL support the following Booking_Status transitions: PENDING → CONFIRMED, CONFIRMED → IN_PROGRESS, IN_PROGRESS → COMPLETED, and any status except COMPLETED → CANCELLED.
2. WHEN a booking payment is verified (online) or confirmed (pay after service), THE Booking_API SHALL transition the Booking_Status from PENDING to CONFIRMED.
3. WHEN an artist marks a booking as started, THE Booking_API SHALL transition the Booking_Status from CONFIRMED to IN_PROGRESS.
4. WHEN an artist marks a booking as finished, THE Booking_API SHALL transition the Booking_Status from IN_PROGRESS to COMPLETED.
5. IF a status transition request violates the allowed transitions, THEN THE Booking_API SHALL return a 400 Bad Request response with the message "Invalid status transition".

### Requirement 9: Cancellation Policy

**User Story:** As a customer, I want a fair cancellation policy, so that I can cancel bookings with appropriate refund terms.

#### Acceptance Criteria

1. WHEN a customer requests cancellation more than 4 hours before the Service_Time, THE Cancellation_Engine SHALL approve a full refund (100% of the paid amount).
2. WHEN a customer requests cancellation between 1 and 4 hours before the Service_Time, THE Cancellation_Engine SHALL approve a partial refund (50% of the paid amount).
3. WHEN a customer requests cancellation less than 1 hour before the Service_Time, THE Cancellation_Engine SHALL approve cancellation with no refund (0% of the paid amount).
4. WHEN an artist cancels a booking or does not show up, THE Cancellation_Engine SHALL approve a full refund (100% of the paid amount) regardless of timing.
5. WHEN a cancellation is approved, THE Booking_API SHALL transition the Booking_Status to CANCELLED and record the refund amount and cancellation reason.
6. IF a customer attempts to cancel a booking with Booking_Status COMPLETED, THEN THE Booking_API SHALL reject the cancellation with the message "Completed bookings cannot be cancelled".
7. WHEN a booking has Payment_Status PAY_AFTER_SERVICE, THE Cancellation_Engine SHALL approve cancellation without refund processing regardless of timing.

### Requirement 10: Refund Processing

**User Story:** As a customer, I want refunds processed to my original payment method, so that I receive my money back after a valid cancellation.

#### Acceptance Criteria

1. WHEN a cancellation with a refund amount greater than zero is approved for a booking with Payment_Status PAID, THE Booking_API SHALL initiate a refund through the Payment_Gateway for the calculated refund amount.
2. WHEN the refund is initiated, THE Booking_API SHALL update the Payment_Status to REFUND_INITIATED.
3. WHEN the Payment_Gateway confirms the refund, THE Booking_API SHALL update the Payment_Status to REFUNDED.
4. IF the refund initiation fails, THEN THE Booking_API SHALL log the failure, keep Payment_Status as REFUND_INITIATED, and return an error message to the customer.
5. THE Booking_API SHALL store the refund ID returned by the Payment_Gateway on the Booking record.

### Requirement 11: Booking Confirmation Screen

**User Story:** As a customer, I want to see a confirmation after booking, so that I know my booking was successful and can review the details.

#### Acceptance Criteria

1. WHEN a booking is successfully created and payment is completed (or PAY_AFTER_SERVICE is selected), THE Booking_Screen SHALL navigate to the Confirmation_Screen.
2. THE Confirmation_Screen SHALL display the booking ID, design name, artist name, scheduled date and time, service address, payment method, amount paid, and Booking_Status.
3. THE Confirmation_Screen SHALL provide a button to navigate back to the home screen.

### Requirement 12: Booking Retrieval APIs

**User Story:** As a developer, I want APIs to retrieve booking details, so that the frontend can display booking history and individual booking status.

#### Acceptance Criteria

1. WHEN the Booking_API receives a request for a specific booking by ID, THE Booking_API SHALL return the full booking details including Booking_Status, Payment_Status, scheduled Service_Time, customer details, design name, artist name, price, and refund information.
2. WHEN the Booking_API receives a request for bookings by user ID, THE Booking_API SHALL return a list of bookings sorted by scheduled Service_Time in descending order.
3. IF a booking with the requested ID does not exist, THEN THE Booking_API SHALL return a 404 Not Found response.

### Requirement 13: Backend Booking Model Enhancement

**User Story:** As a developer, I want the Booking entity to store all required fields, so that the system can track scheduling, payment, cancellation, and refund data.

#### Acceptance Criteria

1. THE Booking_API SHALL store the following fields on each Booking record: scheduled Service_Time, customer name, customer phone, customer email, service address, Payment_Status, payment method (ONLINE or PAY_AFTER_SERVICE), Razorpay order ID, Razorpay payment ID, refund amount, refund ID, cancellation reason, and cancelled-by indicator (CUSTOMER or ARTIST).
2. THE Booking_API SHALL use enum types for Booking_Status, Payment_Status, payment method, and cancelled-by indicator.
3. THE Booking_API SHALL default new bookings to Booking_Status PENDING and Payment_Status UNPAID.
