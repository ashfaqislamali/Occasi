# Requirements Document

## Introduction

The Occasi henna booking platform currently uses a fixed-price model where each design carries a single price and bookings use `design.price` directly. Artist onboarding collects only basic fields (name, email, phone, password, portfolio images) without profile photo, city, or pricing information. The booking flow navigates from a single entry point and the booking creation screen uses placeholder data.

This feature overhauls the pricing and booking system to support complexity-based artist pricing, improved artist onboarding, dual booking entry flows, and a redesigned multi-step booking UI. A new `ArtistPricing` entity allows each artist to set their own rate per complexity tier (Simple, Mid, Complex, Bridal). The booking price is resolved as the artist's rate for the selected design's complexity, with fallback to `design.price` for backward compatibility. Artist onboarding is extended with profile photo upload, city input, and 4-tier pricing input. Two booking entry flows are supported: Artist → Design → Book and Design → Artist → Book. The booking creation screen is redesigned as a 3-step flow (Date/Time → User Details → Payment Summary) with full validation and back navigation.

## Glossary

- **Booking_System**: The combined frontend and backend components that manage booking creation, pricing resolution, and the multi-step booking UI flow.
- **ArtistPricing_Entity**: The JPA entity that stores per-artist, per-complexity pricing. One row per artist per complexity tier, with a unique constraint on (artist_id, complexity).
- **ComplexityTier**: The backend enum representing design complexity levels: SIMPLE, MID, COMPLEX, BRIDAL.
- **Complexity_Enum**: The frontend Kotlin enum representing design complexity levels with display names: Simple, Mid, Complex, Bridal.
- **Price_Resolver**: The backend service function that determines the booking price by looking up the artist's ArtistPricing row for the design's complexity tier, falling back to design.price if no row exists.
- **BookingCreation_Screen**: The Compose Multiplatform UI that presents the 3-step booking creation flow (Date/Time, User Details, Payment Summary).
- **BookingCreation_ViewModel**: The ViewModel that manages the BookingCreationState across the three booking steps, handles validation, and submits the booking.
- **Onboarding_Screen**: The artist registration UI that collects name, email, phone, password, profile photo, city, pricing tiers, and portfolio images.
- **Verification_Screen**: The screen that displays all onboarding data for artist review, handles OTP verification, and submits the registration request.
- **Artist_Registration_API**: The backend endpoint (POST /artist-auth/register) that creates a HennaArtist record with optional coverImage, cityName, and pricing tiers.
- **ArtistDetail_Screen**: The frontend screen displaying an artist's profile, designs, and pricing tiers, serving as entry point for the Artist → Design → Book flow.
- **DesignDetail_Screen**: The frontend screen displaying a design's details and nearby artists with their rates, serving as entry point for the Design → Artist → Book flow.
- **Starting_Price**: The minimum of all an artist's pricing tier values, displayed on artist cards and listings.
- **BookingStep**: The enum representing the three booking creation steps: DATE_TIME, USER_DETAILS, PAYMENT_SUMMARY.

## Requirements

### Requirement 1: ArtistPricing Entity and Storage

**User Story:** As a platform operator, I want each artist to have individual pricing per complexity tier, so that artists can set competitive rates based on design complexity.

#### Acceptance Criteria

1. THE ArtistPricing_Entity SHALL store an artist reference, a ComplexityTier value, and a positive integer price in ₹.
2. THE ArtistPricing_Entity SHALL enforce a unique constraint on the combination of artist ID and ComplexityTier, ensuring at most one pricing row per artist per complexity.
3. THE Booking_System SHALL support exactly four ComplexityTier values: SIMPLE, MID, COMPLEX, and BRIDAL on the backend.
4. WHEN an ArtistPricing row is created, THE Booking_System SHALL validate that the price value is greater than zero.

### Requirement 2: Complexity Tier Extension

**User Story:** As a platform operator, I want a BRIDAL complexity tier added across the full stack, so that bridal henna designs can be priced and booked separately.

#### Acceptance Criteria

1. THE ComplexityTier backend enum SHALL contain exactly the values SIMPLE, MID, COMPLEX, and BRIDAL.
2. THE Complexity_Enum frontend enum SHALL contain exactly the values SIMPLE, MID, COMPLEX, and BRIDAL with display names "Simple", "Mid", "Complex", and "Bridal" respectively.
3. WHEN the HennaDesign entity validates its complexity field, THE Booking_System SHALL accept "Bridal" in addition to "Simple", "Mid", and "Complex".
4. WHEN the Complexity_Enum parses a string value, THE Complexity_Enum SHALL map "bridal" (case-insensitive) to the BRIDAL variant and return SIMPLE for unrecognized values.

### Requirement 3: Price Resolution

**User Story:** As a customer, I want the booking price to reflect the selected artist's rate for the design's complexity, so that I pay the correct amount for the specific artist I chose.

#### Acceptance Criteria

1. WHEN a booking is created for an artist and design combination, THE Price_Resolver SHALL look up the ArtistPricing row matching the artist ID and the design's ComplexityTier.
2. WHEN an ArtistPricing row exists for the artist and complexity, THE Price_Resolver SHALL return the ArtistPricing price as the booking price.
3. WHEN no ArtistPricing row exists for the artist and complexity, THE Price_Resolver SHALL fall back to the design's own price field for backward compatibility.
4. THE Price_Resolver SHALL log a warning when falling back to design.price, so that missing pricing tiers can be monitored.
5. THE Price_Resolver SHALL return a price that is always greater than zero.

### Requirement 4: Starting Price Computation

**User Story:** As a customer browsing artists, I want to see each artist's starting price, so that I can quickly compare affordability.

#### Acceptance Criteria

1. WHEN an artist has one or more ArtistPricing rows, THE Booking_System SHALL compute the Starting_Price as the minimum of all the artist's pricing tier values.
2. WHEN an artist has no ArtistPricing rows, THE Booking_System SHALL set the Starting_Price to zero.
3. WHEN pricing tiers are created or updated during artist registration, THE Artist_Registration_API SHALL recompute and persist the Starting_Price on the HennaArtist record.
4. THE Starting_Price SHALL be less than or equal to every individual pricing tier value for that artist.

### Requirement 5: Artist Onboarding — Profile Photo

**User Story:** As an artist, I want to upload a profile photo during onboarding, so that customers can see my photo on my artist profile.

#### Acceptance Criteria

1. THE Onboarding_Screen SHALL display a profile photo upload control that accepts an image and converts it to a base64-encoded string.
2. WHEN the artist uploads a profile photo, THE Onboarding_Screen SHALL store the base64 string in the onboarding state as the profilePhoto field.
3. WHEN the artist proceeds to the Verification_Screen, THE Verification_Screen SHALL display the uploaded profile photo for review.
4. WHEN the registration request is submitted, THE Artist_Registration_API SHALL store the coverImage field on the HennaArtist record.
5. WHEN the coverImage is provided during registration, THE Booking_System SHALL return the coverImage in all artist API responses (detail, listing).

### Requirement 6: Artist Onboarding — City Input

**User Story:** As an artist, I want to enter my city during onboarding, so that customers can find artists in their area.

#### Acceptance Criteria

1. THE Onboarding_Screen SHALL display a text input field for the artist's city name.
2. WHEN the artist enters a city name, THE Onboarding_Screen SHALL store the value in the onboarding state as the city field.
3. WHEN the registration request is submitted, THE Artist_Registration_API SHALL store the cityName field on the HennaArtist record.

### Requirement 7: Artist Onboarding — Pricing Tiers

**User Story:** As an artist, I want to set my pricing for each complexity tier during onboarding, so that customers see my rates when browsing designs.

#### Acceptance Criteria

1. THE Onboarding_Screen SHALL display four pricing input fields labeled Simple, Mid, Complex, and Bridal, each accepting a positive integer amount in ₹.
2. WHEN the artist enters pricing values, THE Onboarding_Screen SHALL validate that each entered value is a positive integer.
3. WHEN the artist proceeds to the Verification_Screen, THE Verification_Screen SHALL display all four pricing tier values for review.
4. WHEN the registration request is submitted with pricing tiers, THE Artist_Registration_API SHALL create exactly one ArtistPricing row per provided tier for the newly registered artist.
5. WHEN the registration request is submitted with pricing tiers, THE Artist_Registration_API SHALL compute the Starting_Price as the minimum of all provided tier values and persist it on the HennaArtist record.
6. IF any pricing tier value is zero or negative, THEN THE Artist_Registration_API SHALL return a 400 Bad Request response with a descriptive error message.
7. IF any pricing tier key is not a valid ComplexityTier name, THEN THE Artist_Registration_API SHALL return a 400 Bad Request response with a descriptive error message.

### Requirement 8: Artist Registration Validation

**User Story:** As a platform operator, I want artist registration inputs validated, so that only valid data enters the system.

#### Acceptance Criteria

1. WHEN an artist registration request is received, THE Artist_Registration_API SHALL validate that the name field is non-blank.
2. WHEN an artist registration request is received, THE Artist_Registration_API SHALL validate that the email field contains a valid email format.
3. WHEN an artist registration request is received, THE Artist_Registration_API SHALL validate that the password field is at least 8 characters long.
4. IF the email is already registered, THEN THE Artist_Registration_API SHALL return an error indicating duplicate email.
5. IF the coverImage is provided, THE Artist_Registration_API SHALL validate that it is a valid base64-encoded string.

### Requirement 9: Booking Entry Flow — Artist to Design to Book

**User Story:** As a customer, I want to pick an artist first, then choose a design from their gallery, so that I can book with my preferred artist.

#### Acceptance Criteria

1. WHEN a customer views the ArtistDetail_Screen, THE ArtistDetail_Screen SHALL display the artist's designs along with the artist's pricing tiers.
2. WHEN a customer taps a design on the ArtistDetail_Screen, THE ArtistDetail_Screen SHALL resolve the price as the artist's ArtistPricing rate for that design's complexity tier.
3. IF the artist has no ArtistPricing for the design's complexity, THEN THE ArtistDetail_Screen SHALL fall back to the artist's Starting_Price.
4. WHEN the price is resolved, THE ArtistDetail_Screen SHALL navigate to the BookingCreation_Screen passing the design ID, artist ID, computed price, design name, artist name, and complexity.

### Requirement 10: Booking Entry Flow — Design to Artist to Book

**User Story:** As a customer, I want to pick a design first, then see nearby artists with their rate for that complexity, so that I can compare artist prices for the design I want.

#### Acceptance Criteria

1. WHEN a customer views the DesignDetail_Screen, THE DesignDetail_Screen SHALL fetch and display a list of artists who have an ArtistPricing row for the design's complexity tier.
2. THE DesignDetail_Screen SHALL display each artist's rate for the design's complexity alongside the artist's name, photo, and rating.
3. THE DesignDetail_Screen SHALL sort the artist list by price ascending.
4. WHEN a customer taps an artist on the DesignDetail_Screen, THE DesignDetail_Screen SHALL resolve the price as the selected artist's rate for the design's complexity.
5. IF the selected artist has no ArtistPricing for the design's complexity, THEN THE DesignDetail_Screen SHALL fall back to the design's own price field.
6. WHEN the price is resolved, THE DesignDetail_Screen SHALL navigate to the BookingCreation_Screen passing the design ID, artist ID, computed price, design name, artist name, and complexity.

### Requirement 11: Booking Creation — 3-Step Flow Structure

**User Story:** As a customer, I want a clear multi-step booking process, so that I can enter booking details in an organized manner.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL present a 3-step flow with steps: Date/Time (step 1), User Details (step 2), and Payment Summary (step 3).
2. THE BookingCreation_ViewModel SHALL maintain the current BookingStep and expose it as observable state.
3. THE BookingCreation_Screen SHALL display the design name, artist name, complexity, and price as context throughout all three steps.
4. WHEN the customer taps "Next", THE BookingCreation_ViewModel SHALL validate the current step before advancing to the next step.
5. WHEN the customer navigates back from any step after DATE_TIME, THE BookingCreation_ViewModel SHALL return to the previous step without losing any entered data.


### Requirement 12: Booking Creation — Date/Time Validation (Step 1)

**User Story:** As a customer, I want to select a valid date and time for my booking, so that the artist can be scheduled for a future appointment.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL allow the customer to select a date and a time for the booking.
2. WHEN the customer attempts to advance from the Date/Time step with an empty date, THE BookingCreation_ViewModel SHALL set a date error message "Please select a date" and prevent step advancement.
3. WHEN the customer attempts to advance from the Date/Time step with an empty time, THE BookingCreation_ViewModel SHALL set a time error message "Please select a time" and prevent step advancement.
4. WHEN the customer selects a date in the past, THE BookingCreation_ViewModel SHALL set a date error message "Date cannot be in the past" and prevent step advancement.
5. WHEN the date and time are valid, THE BookingCreation_ViewModel SHALL clear all error fields and advance to the USER_DETAILS step.

### Requirement 13: Booking Creation — User Details Validation (Step 2)

**User Story:** As a customer, I want to enter my contact details and service address, so that the artist knows where and how to reach me.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL display editable fields for customer name, phone number, email, and service address.
2. WHEN the customer attempts to advance from the User Details step with a blank customer name, THE BookingCreation_ViewModel SHALL set a name error message "Name is required" and prevent step advancement.
3. WHEN the customer enters a phone number that does not match the 10-digit pattern, THE BookingCreation_ViewModel SHALL set a phone error message "Enter valid 10-digit phone" and prevent step advancement.
4. WHEN the customer attempts to advance from the User Details step with a blank service address, THE BookingCreation_ViewModel SHALL set an address error message "Address is required" and prevent step advancement.
5. WHEN all user detail fields are valid, THE BookingCreation_ViewModel SHALL clear all error fields and advance to the PAYMENT_SUMMARY step.

### Requirement 14: Booking Creation — Payment Summary and Submission (Step 3)

**User Story:** As a customer, I want to review my booking details and choose a payment method before confirming, so that I can verify everything is correct.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL display the design name, artist name, complexity, price, selected date/time, customer details, and service address on the Payment Summary step.
2. THE BookingCreation_Screen SHALL present two payment method options: "ONLINE" and "PAY_AFTER_SERVICE".
3. WHEN the customer confirms the booking on the Payment Summary step, THE BookingCreation_ViewModel SHALL submit the booking to the backend with all collected data including the resolved price.
4. WHEN the booking submission succeeds, THE BookingCreation_ViewModel SHALL set the bookingSuccess flag to true and store the returned booking ID.
5. IF the booking submission fails due to a network error, THEN THE BookingCreation_ViewModel SHALL display an error message and preserve all form data for retry.

### Requirement 15: Backend Booking Creation with Artist Pricing

**User Story:** As a developer, I want the backend to resolve booking price from ArtistPricing, so that bookings reflect the artist's actual rate for the design's complexity.

#### Acceptance Criteria

1. WHEN the Booking_System receives a booking creation request, THE Booking_System SHALL resolve the price by looking up the ArtistPricing row for the given artist ID and the design's ComplexityTier.
2. WHEN an ArtistPricing row exists, THE Booking_System SHALL use the ArtistPricing price as the booking price, ignoring any price sent from the frontend.
3. WHEN no ArtistPricing row exists for the artist and complexity, THE Booking_System SHALL fall back to the design's price field.
4. THE Booking_System SHALL validate that the customer name, customer phone, service address, and scheduled date/time are present in the booking creation request.
5. IF any required booking field is missing or invalid, THEN THE Booking_System SHALL return a 400 Bad Request response with a descriptive error message.

### Requirement 16: Artists Query by Complexity

**User Story:** As a customer browsing designs, I want to see which artists offer services for a specific complexity tier, so that I can choose an artist for the design I like.

#### Acceptance Criteria

1. WHEN the DesignDetail_Screen requests artists for a complexity tier, THE Booking_System SHALL return a list of artists who have an ArtistPricing row for that ComplexityTier.
2. THE Booking_System SHALL include each artist's rate for the requested complexity in the response.
3. THE Booking_System SHALL exclude artists who have no ArtistPricing row for the requested complexity from the results.
4. THE Booking_System SHALL sort the results by price ascending.

### Requirement 17: Backward Compatibility

**User Story:** As a platform operator, I want existing bookings and artists without pricing tiers to continue working, so that the system upgrade does not break current functionality.

#### Acceptance Criteria

1. WHEN a booking is created for an artist who has no ArtistPricing rows, THE Price_Resolver SHALL use the design's price field as the booking price.
2. THE Booking_System SHALL continue to accept HennaDesign entities with complexity values "Simple", "Mid", and "Complex" without requiring "Bridal".
3. WHEN an artist registers without providing pricingTiers, THE Artist_Registration_API SHALL create the artist record without any ArtistPricing rows and set Starting_Price to zero.
4. THE Booking_System SHALL not require existing artists to have ArtistPricing rows in order to appear in artist listings.

### Requirement 18: Data Seeding for ArtistPricing

**User Story:** As a developer, I want seed data to include ArtistPricing rows for existing seeded artists, so that the development environment demonstrates the new pricing model.

#### Acceptance Criteria

1. WHEN the DataSeeder runs, THE Booking_System SHALL create ArtistPricing rows for each seeded artist covering all four ComplexityTier values.
2. WHEN ArtistPricing seed rows are created, THE Booking_System SHALL compute and set the Starting_Price on each seeded artist as the minimum of their tier prices.
