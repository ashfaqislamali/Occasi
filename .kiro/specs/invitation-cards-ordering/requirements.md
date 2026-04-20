# Requirements Document

## Introduction

This feature restructures and extends the existing invitation cards feature in the Occasi app for production launch. It covers a model redesign (dropping deprecated fields, renaming/replacing physical property fields, combining dimensions), a customer review system, sample ordering, bulk ordering with Razorpay payment integration, a new CardOrder entity with status tracking, and UI updates to the detail and list screens to reflect the restructured model and real data.

## Glossary

- **Invitation_Card**: The restructured backend entity representing an invitation card product with fields: name, description, imageUrl, price, finish, printType, size, material, paperWeight, minOrderQuantity, tags, numberOfOrders, averageRating, reviewCount
- **Card_Review**: A customer review for a specific invitation card, linked to a completed CardOrder, containing an overall rating, optional category ratings, optional text, and optional photos
- **Card_Order**: An order placed by a customer for one or more units of an invitation card, tracking quantity, sample flag, total price, status, delivery address, and payment details
- **Customer**: An authenticated user of the Occasi app who can place orders and write reviews
- **Detail_Screen**: The frontend screen displaying full card information, reviews, and order actions
- **List_Screen**: The frontend screen displaying all invitation cards in a filterable grid
- **Finish**: The surface treatment of the card (Matte, Glossy, Textured, Embossed, Foil-stamped) — replaces the former paperType field
- **Print_Type**: The printing method used (Digital, Offset, Screen Print, Letterpress) — replaces the former printQuality field
- **Card_Material**: The base material of the card (Cardstock, Cotton, Velvet, Acrylic, Wood)
- **Order_Status**: The lifecycle state of a CardOrder (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED)
- **Razorpay_Service**: The existing payment gateway integration used for online payments
- **Category_Rating**: An optional sub-rating within a review for a specific quality dimension (Design Accuracy, Print Quality, Paper Feel, Packaging)

## Requirements

### Requirement 1: Invitation Card Model Restructure

**User Story:** As a developer, I want the InvitationCard entity restructured with production-ready fields, so that the data model accurately represents the card product without deprecated or deferred fields.

#### Acceptance Criteria

1. THE Invitation_Card entity SHALL include the fields: id, name, description, imageUrl, price, finish, printType, size, material, paperWeight, minOrderQuantity, tags, numberOfOrders, averageRating, reviewCount
2. THE Invitation_Card entity SHALL store finish as one of: MATTE, GLOSSY, TEXTURED, EMBOSSED, FOIL_STAMPED
3. THE Invitation_Card entity SHALL store printType as one of: DIGITAL, OFFSET, SCREEN_PRINT, LETTERPRESS
4. THE Invitation_Card entity SHALL store size as a single string combining width and height (e.g. "5×7 inches")
5. THE Invitation_Card entity SHALL store material as one of: CARDSTOCK, COTTON, VELVET, ACRYLIC, WOOD
6. THE Invitation_Card entity SHALL store tags as a comma-separated string for filtering
7. THE Invitation_Card entity SHALL store paperWeight as an integer representing GSM
8. THE Invitation_Card entity SHALL store averageRating as a decimal value between 0.0 and 5.0
9. THE Invitation_Card entity SHALL NOT include the fields: priceRange, width, height, paperType, printQuality, isCustomizable, customizableFields
10. WHEN an Invitation_Card is created, THE Backend SHALL validate that price is a positive integer
11. WHEN an Invitation_Card is created, THE Backend SHALL validate that minOrderQuantity is a positive integer

### Requirement 2: Invitation Card API Update

**User Story:** As a developer, I want the invitation card API endpoints updated to serve the restructured model, so that the frontend receives the correct field structure.

#### Acceptance Criteria

1. THE Backend SHALL provide GET /invitation-cards returning all cards with the restructured fields
2. THE Backend SHALL provide GET /invitation-cards/{id} returning a single card with the restructured fields
3. WHEN a card is requested by id and the card does not exist, THE Backend SHALL return HTTP 404
4. THE Backend SHALL support filtering cards by material via GET /invitation-cards?material={value}
5. THE Backend SHALL support filtering cards by finish via GET /invitation-cards?finish={value}
6. THE Backend SHALL serialize the Invitation_Card response as JSON with all fields from Requirement 1

### Requirement 3: Card Review Entity and Storage

**User Story:** As a developer, I want a CardReview entity to persist customer reviews, so that review data is stored and retrievable from the database.

#### Acceptance Criteria

1. THE Card_Review entity SHALL include the fields: id, cardId, orderId, customerId, overallRating, designAccuracyRating, printQualityRating, paperFeelRating, packagingRating, reviewText, photoUrls, createdAt
2. THE Card_Review entity SHALL store overallRating as an integer between 1 and 5 (inclusive)
3. THE Card_Review entity SHALL store each Category_Rating as a nullable integer between 1 and 5 (inclusive)
4. THE Card_Review entity SHALL store photoUrls as a comma-separated string of S3 URLs
5. THE Card_Review entity SHALL store reviewText as a nullable string
6. WHEN a Card_Review is created, THE Backend SHALL validate that overallRating is between 1 and 5

### Requirement 4: Review Creation Rules

**User Story:** As a customer, I want to write a review only after completing an order for a card, so that reviews reflect genuine purchase experiences.

#### Acceptance Criteria

1. WHEN a Customer submits a review, THE Backend SHALL verify that the Customer has a Card_Order with status DELIVERED for the referenced card
2. WHEN a Customer submits a review for a Card_Order that already has a review, THE Backend SHALL reject the request with an appropriate error
3. WHEN a review is successfully created, THE Backend SHALL recalculate the Invitation_Card averageRating and increment reviewCount
4. IF a Customer submits a review without a valid delivered order, THEN THE Backend SHALL return HTTP 403

### Requirement 5: Review API Endpoints

**User Story:** As a developer, I want API endpoints for creating and fetching reviews, so that the frontend can display and submit review data.

#### Acceptance Criteria

1. THE Backend SHALL provide POST /invitation-cards/{cardId}/reviews to create a new review
2. THE Backend SHALL provide GET /invitation-cards/{cardId}/reviews to fetch all reviews for a card
3. WHEN reviews are fetched, THE Backend SHALL return reviews sorted by createdAt in descending order
4. THE Backend SHALL include the customer name in each review response for display purposes

### Requirement 6: Sample Ordering

**User Story:** As a customer, I want to order a single sample of an invitation card, so that I can evaluate the card quality before placing a bulk order.

#### Acceptance Criteria

1. WHEN a Customer taps "Order Sample" on the Detail_Screen, THE System SHALL create a Card_Order with quantity=1 and isSample=true
2. THE System SHALL set the sample order totalPrice equal to the card price (no discount applied)
3. WHEN the Detail_Screen loads, THE System SHALL check whether the Customer already has a non-cancelled sample order for this card
4. WHEN the Customer already has a non-cancelled sample order for this card, THE Detail_Screen SHALL replace the "Order Sample" button with a disabled "Sample Ordered" state so the Customer cannot enter the sample order flow again
5. THE Backend SHALL also reject duplicate sample requests as a safety net, returning HTTP 409 with an appropriate error message
6. THE Detail_Screen SHALL display "Same-day delivery" messaging for sample orders

### Requirement 7: Bulk Ordering Flow

**User Story:** As a customer, I want to place a bulk order for invitation cards with quantity selection and payment, so that I can purchase cards for my event.

#### Acceptance Criteria

1. THE Detail_Screen SHALL display a quantity selector that enforces the card minOrderQuantity as the minimum value
2. THE System SHALL calculate totalPrice as quantity multiplied by the card price
3. THE System SHALL display an order summary showing card name, quantity, unit price, and total price before checkout
4. WHEN the Customer confirms the order, THE System SHALL initiate payment via the existing Razorpay_Service
5. WHEN Razorpay payment is completed, THE System SHALL create a Card_Order with the payment details and status CONFIRMED
6. THE System SHALL collect a delivery address from the Customer before order confirmation
7. IF Razorpay payment fails, THEN THE System SHALL display an error message and allow the Customer to retry payment

### Requirement 8: Card Order Entity and Status Tracking

**User Story:** As a developer, I want a CardOrder entity with lifecycle status tracking, so that orders can be managed from creation through delivery.

#### Acceptance Criteria

1. THE Card_Order entity SHALL include the fields: id, cardId, customerId, quantity, isSample, totalPrice, status, deliveryAddress, orderDate, razorpayOrderId, razorpayPaymentId
2. THE Card_Order entity SHALL store status as one of: PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
3. WHEN a Card_Order is created, THE Backend SHALL set the initial status to PENDING
4. WHEN a Card_Order status changes, THE Backend SHALL validate that the transition follows the allowed sequence: PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED, or PENDING/CONFIRMED/PROCESSING → CANCELLED (cancellation is not allowed once an order is SHIPPED or DELIVERED)
5. WHEN a CONFIRMED or PROCESSING order is cancelled, THE Backend SHALL initiate a full refund via the Razorpay_Service
6. WHEN a PENDING order is cancelled, THE Backend SHALL NOT initiate a refund (payment has not been made)
7. THE Backend SHALL provide GET /card-orders/customer/{customerId} to fetch all orders for a customer
8. THE Backend SHALL provide GET /card-orders/{orderId} to fetch a single order by id

### Requirement 9: Card Order API Endpoints

**User Story:** As a developer, I want API endpoints for creating and managing card orders, so that the frontend can submit orders and track their status.

#### Acceptance Criteria

1. THE Backend SHALL provide POST /card-orders to create a new card order
2. THE Backend SHALL provide PATCH /card-orders/{orderId}/status to update order status
3. WHEN an order is created, THE Backend SHALL increment the numberOfOrders field on the associated Invitation_Card
4. WHEN an order is created with isSample=true, THE Backend SHALL enforce quantity=1
5. IF an order creation request has quantity less than the card minOrderQuantity and isSample is false, THEN THE Backend SHALL reject the request with a validation error

### Requirement 10: Detail Screen Redesign

**User Story:** As a customer, I want the card detail screen to show real review data, card specifications from the restructured model, and working order buttons, so that I can make informed purchase decisions.

#### Acceptance Criteria

1. THE Detail_Screen SHALL display card specifications using the restructured fields: finish, printType, size, material, paperWeight
2. THE Detail_Screen SHALL display the averageRating and reviewCount from the Invitation_Card data
3. THE Detail_Screen SHALL display individual Card_Review entries with overall rating, category ratings, review text, and customer photos
4. THE Detail_Screen SHALL replace the hardcoded "Real Images" gallery with photos from customer reviews
5. WHEN the Customer taps "Order This Card", THE Detail_Screen SHALL navigate to the bulk ordering flow
6. WHEN the Customer taps "Order Sample", THE Detail_Screen SHALL initiate the sample ordering flow
7. THE Detail_Screen SHALL display a "Write a Review" button that navigates to the review submission form
8. WHILE reviews are loading, THE Detail_Screen SHALL display a loading indicator in the reviews section

### Requirement 11: Review Submission UI

**User Story:** As a customer, I want a review submission form with star ratings and optional photo upload, so that I can share my experience with the card.

#### Acceptance Criteria

1. THE Review_Form SHALL display a 5-star rating selector for the overall rating (required)
2. THE Review_Form SHALL display optional 5-star rating selectors for: Design Accuracy, Print Quality, Paper Feel, Packaging
3. THE Review_Form SHALL display an optional text input for written review
4. THE Review_Form SHALL allow the Customer to upload photos using the existing S3 upload pipeline
5. WHEN the Customer submits the review, THE System SHALL send the review data to the POST /invitation-cards/{cardId}/reviews endpoint
6. IF the review submission fails, THEN THE System SHALL display the error message and retain the form data

### Requirement 12: List Screen Update

**User Story:** As a customer, I want the invitation cards list screen to reflect the restructured model fields, so that the grid cards show accurate and relevant information.

#### Acceptance Criteria

1. THE List_Screen grid cards SHALL display the card name, price, imageUrl, and averageRating
2. THE List_Screen SHALL support tag-based filtering using the restructured tags field
3. THE List_Screen grid cards SHALL NOT display deprecated fields (priceRange badge, paperType, printQuality)
4. WHEN a card has no reviews, THE List_Screen grid card SHALL display "No ratings yet" instead of a rating value

### Requirement 13: Order History and Status View

**User Story:** As a customer, I want to view my card order history and track order status, so that I can monitor my purchases.

#### Acceptance Criteria

1. THE System SHALL provide an order history screen listing all Card_Orders for the authenticated Customer
2. WHEN displaying an order, THE System SHALL show the card name, quantity, total price, order date, and current status
3. THE System SHALL visually distinguish sample orders from bulk orders in the order history
4. WHEN the Customer taps an order, THE System SHALL navigate to an order detail view showing full order information and status timeline
5. WHILE order data is loading, THE System SHALL display a loading indicator
6. IF order data loading fails, THEN THE System SHALL display an error message with a retry option

### Requirement 14: Frontend Model and DTO Update

**User Story:** As a developer, I want the frontend domain model, DTO, and mapper updated to match the restructured backend model, so that the app correctly parses and displays the new fields.

#### Acceptance Criteria

1. THE frontend InvitationCard domain model SHALL include the fields: id, name, description, imageUrl, price, finish, printType, size, material, paperWeight, minOrderQuantity, tags, numberOfOrders, averageRating, reviewCount
2. THE frontend InvitationCardDto SHALL map all restructured fields from the API JSON response
3. THE frontend mapper SHALL convert InvitationCardDto to InvitationCard domain model with correct enum mappings for finish, printType, and material
4. THE frontend domain model SHALL define Finish enum with values: MATTE, GLOSSY, TEXTURED, EMBOSSED, FOIL_STAMPED
5. THE frontend domain model SHALL define PrintType enum with values: DIGITAL, OFFSET, SCREEN_PRINT, LETTERPRESS
6. THE frontend domain model SHALL remove the deprecated enums: PriceRange, PaperType, PrintQuality
