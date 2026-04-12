# Requirements Document

## Introduction

The Occasi henna booking platform has a working 3-step BookingCreationScreen (Date/Time → User Details → Payment Summary) with backend integration, but the booking entry flows and data model carry an incorrect assumption: designs are linked to specific artists via an `artist_id` foreign key on the `HennaDesign` entity. In reality, designs are platform-owned catalog content — any artist can perform any design. The `artist_id` FK on `HennaDesign` is wrong and must be decoupled.

This feature corrects the data model, redesigns both booking entry flows to reflect the platform-owned design catalog, and polishes the 3-step booking UI. The "Design → Artist → Book" flow lets a customer pick a design, then see artists who offer that complexity tier (via `ArtistPricing`), then pick an artist and proceed to book. The "Artist → Book" flow lets a customer pick an artist, browse the global design catalog filtered by complexities the artist offers, pick a design, and proceed to book. The artist detail screen replaces "artist's designs" with the global catalog filtered by the artist's offered complexity tiers. The design detail screen replaces the old artist-linked section with a list of artists who have pricing for that design's complexity. The booking creation UI gains proper date/time pickers, improved validation UX, and a design image preview in the payment summary step.

## Glossary

- **Design_Catalog**: The global collection of platform-owned henna designs. Designs are not owned by individual artists; any artist can perform any design.
- **HennaDesign_Entity**: The backend JPA entity representing a henna design. Currently has an `artist_id` FK that incorrectly links designs to artists.
- **ArtistPricing_Entity**: The JPA entity storing per-artist, per-complexity pricing. One row per artist per complexity tier (Simple, Mid, Complex, Bridal).
- **Complexity_Tier**: One of four design complexity levels: Simple, Mid, Complex, Bridal. Artists set their own price per tier via ArtistPricing.
- **BookingCreation_Screen**: The Compose Multiplatform 3-step booking UI (Date/Time, User Details, Payment Summary).
- **BookingCreation_ViewModel**: The ViewModel managing BookingCreationState across the three booking steps, handling validation and submission.
- **ArtistDetail_Screen**: The frontend screen displaying an artist's profile, pricing tiers, portfolio, and the global design catalog filtered by the artist's offered complexities.
- **DesignDetail_Screen**: The frontend screen displaying a design's details, similar designs, and a list of artists who have ArtistPricing for that design's Complexity_Tier.
- **Artist_Gallery_Section**: The section on the ArtistDetail_Screen that displays designs. Currently shows "artist's designs" via `designIds`; must be replaced with the global Design_Catalog filtered by the artist's offered Complexity_Tiers.
- **Artists_For_Design_Section**: The section on the DesignDetail_Screen that displays artists available for a design. Must show artists who have ArtistPricing for the design's Complexity_Tier, not artists linked via `artist_id`.
- **Design_Preview**: A thumbnail image of the selected design shown in the booking context header and payment summary step.
- **Booking_Context**: The set of parameters passed into the BookingCreation_Screen: design ID, artist ID, price, design name, artist name, complexity, and design image URL.

## Requirements

### Requirement 1: Decouple Designs from Artists

**User Story:** As a platform operator, I want designs to be platform-owned catalog content not linked to specific artists, so that any artist can perform any design and the catalog is managed independently.

#### Acceptance Criteria

1. THE HennaDesign_Entity SHALL treat the `artist_id` foreign key as nullable and unused for business logic, so that designs exist independently of any artist.
2. WHEN the ArtistDetail_Screen loads an artist's profile, THE ArtistDetail_Screen SHALL fetch designs from the global Design_Catalog instead of filtering by `artist.designIds`.
3. WHEN the DesignDetail_Screen loads a design, THE DesignDetail_Screen SHALL fetch available artists by querying ArtistPricing for the design's Complexity_Tier instead of filtering by `artist_id`.
4. WHEN the backend returns design data via the API, THE backend SHALL omit the `artist_id` field from the design response, so that the frontend does not receive or depend on artist-design ownership.
5. THE DataSeeder SHALL create designs without assigning them to specific artists, so that seed data reflects the platform-owned catalog model.

### Requirement 2: Artist Detail Screen — Global Design Catalog

**User Story:** As a customer viewing an artist's profile, I want to see designs from the global catalog that match the artist's offered complexity tiers, so that I can pick any design the artist is qualified to perform.

#### Acceptance Criteria

1. WHEN the ArtistDetail_Screen loads, THE Artist_Gallery_Section SHALL display designs from the global Design_Catalog filtered to only include designs whose Complexity_Tier matches one of the artist's ArtistPricing tiers.
2. WHEN the artist has ArtistPricing rows for multiple Complexity_Tiers, THE Artist_Gallery_Section SHALL include designs from all matching tiers.
3. WHEN the artist has no ArtistPricing rows, THE Artist_Gallery_Section SHALL display a message indicating no designs are available for this artist.
4. WHEN a customer taps a design in the Artist_Gallery_Section, THE ArtistDetail_Screen SHALL resolve the price as the artist's ArtistPricing rate for that design's Complexity_Tier.
5. IF the artist has no ArtistPricing for the tapped design's Complexity_Tier, THEN THE ArtistDetail_Screen SHALL fall back to the artist's starting price.
6. WHEN the price is resolved, THE ArtistDetail_Screen SHALL navigate to the BookingCreation_Screen passing the design ID, artist ID, computed price, design name, artist name, complexity, and design image URL.

### Requirement 3: Design Detail Screen — Artists by Complexity

**User Story:** As a customer viewing a design, I want to see which artists can perform this design and their rates, so that I can compare prices and choose an artist.

#### Acceptance Criteria

1. WHEN the DesignDetail_Screen loads, THE Artists_For_Design_Section SHALL fetch and display artists who have an ArtistPricing row for the design's Complexity_Tier.
2. THE Artists_For_Design_Section SHALL display each artist's name, profile photo, rating, and their rate for the design's Complexity_Tier.
3. THE Artists_For_Design_Section SHALL sort the artist list by price ascending.
4. WHEN a customer taps an artist in the Artists_For_Design_Section, THE DesignDetail_Screen SHALL navigate to the BookingCreation_Screen passing the design ID, artist ID, the artist's rate for the design's Complexity_Tier, design name, artist name, complexity, and design image URL.
5. WHEN no artists have ArtistPricing for the design's Complexity_Tier, THE Artists_For_Design_Section SHALL display a message indicating no artists are available for this design's complexity.

### Requirement 4: Booking Context with Design Image

**User Story:** As a customer in the booking flow, I want to see a preview of the design I selected, so that I can confirm I am booking the correct design.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL accept a design image URL as part of the Booking_Context navigation parameters.
2. THE BookingCreation_Screen SHALL display the Design_Preview as a thumbnail image in the context header across all three booking steps.
3. THE BookingCreation_Screen SHALL display the Design_Preview alongside the design name, artist name, complexity, and price in the payment summary step.
4. IF the design image URL is empty or fails to load, THEN THE BookingCreation_Screen SHALL display a placeholder image in place of the Design_Preview.

### Requirement 5: Date/Time Picker Improvements

**User Story:** As a customer, I want a proper date picker and time picker instead of plain text fields, so that I can select dates and times without typing and without format errors.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL present a calendar-style date picker for date selection on the Date/Time step, replacing the current text input field.
2. THE date picker SHALL disable dates in the past, preventing the customer from selecting them.
3. THE BookingCreation_Screen SHALL present a time picker for time selection on the Date/Time step, replacing the current text input field.
4. WHEN the customer selects a date and time using the pickers, THE BookingCreation_ViewModel SHALL store the selected values in the booking state in ISO date format (yyyy-MM-dd) and time format (HH:mm).
5. WHEN the customer has not selected a date or time and taps "Next", THE BookingCreation_Screen SHALL display an inline error message prompting the customer to make a selection.

### Requirement 6: Validation UX Improvements

**User Story:** As a customer, I want clear and immediate feedback when I enter invalid data, so that I can correct mistakes before proceeding.

#### Acceptance Criteria

1. WHEN a validation error occurs on any booking step, THE BookingCreation_Screen SHALL display the error message directly below the corresponding input field in a distinct error color.
2. WHEN the customer corrects an invalid field, THE BookingCreation_Screen SHALL clear the error message for that field immediately upon input change.
3. THE BookingCreation_Screen SHALL visually highlight invalid fields with an error border or outline, so that the customer can identify which fields need attention.
4. WHEN the customer taps "Next" with multiple validation errors, THE BookingCreation_Screen SHALL display all error messages simultaneously rather than one at a time.

### Requirement 7: Payment Summary Design Preview

**User Story:** As a customer reviewing the booking summary, I want to see the design image alongside the booking details, so that I have full visual confirmation before confirming.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL display the Design_Preview image in the payment summary card alongside the design name, artist name, and complexity.
2. THE payment summary card SHALL display the selected date, time, customer name, phone, email (if provided), and service address.
3. THE payment summary card SHALL display the total price prominently with the ₹ currency symbol.
4. IF the design image URL is empty or fails to load, THEN THE BookingCreation_Screen SHALL display a placeholder image in the payment summary card.

### Requirement 8: Book Appointment Button — Artist Detail

**User Story:** As a customer on an artist's profile, I want the "Book Appointment" button to start a proper booking flow where I pick a design first, so that I am not sent to a booking screen with a placeholder design.

#### Acceptance Criteria

1. WHEN a customer taps "Book Appointment" on the ArtistDetail_Screen, THE ArtistDetail_Screen SHALL navigate the customer to a design selection step showing the global Design_Catalog filtered by the artist's offered Complexity_Tiers.
2. WHEN the customer selects a design from the filtered catalog, THE ArtistDetail_Screen SHALL resolve the price and navigate to the BookingCreation_Screen with the full Booking_Context.
3. THE ArtistDetail_Screen SHALL stop navigating to the BookingCreation_Screen with `designId=0` and `designName="General Booking"`.

### Requirement 9: Book This Design Button — Design Detail

**User Story:** As a customer on a design's detail page, I want the "Book This Design" button to let me pick an artist before proceeding to the booking flow, so that I choose who will perform the design.

#### Acceptance Criteria

1. WHEN a customer taps "Book This Design" on the DesignDetail_Screen, THE DesignDetail_Screen SHALL scroll to or highlight the Artists_For_Design_Section, prompting the customer to select an artist.
2. IF no artists are available for the design's Complexity_Tier, THEN THE DesignDetail_Screen SHALL display a message indicating no artists are available and disable the booking action.
3. WHEN the customer selects an artist from the Artists_For_Design_Section, THE DesignDetail_Screen SHALL navigate to the BookingCreation_Screen with the full Booking_Context including the design image URL.

### Requirement 10: Step Indicator and Navigation Polish

**User Story:** As a customer, I want a clear visual indicator of my progress through the booking steps, so that I know where I am and how many steps remain.

#### Acceptance Criteria

1. THE BookingCreation_Screen SHALL display a step indicator showing all three steps with labels (Date/Time, Details, Confirm) and visual distinction between completed, current, and upcoming steps.
2. WHEN the customer completes a step and advances, THE step indicator SHALL mark the completed step with a checkmark or filled state.
3. WHEN the customer navigates back to a previous step, THE BookingCreation_ViewModel SHALL preserve all entered data and the step indicator SHALL reflect the current position.
4. THE BookingCreation_Screen SHALL display a "Back" button on steps 2 and 3 that returns to the previous step without data loss.

### Requirement 11: Backend — Remove Design-Artist Ownership from API

**User Story:** As a developer, I want the backend API to stop exposing design-artist ownership, so that the frontend does not depend on the incorrect `artist_id` relationship.

#### Acceptance Criteria

1. WHEN the backend returns a list of designs via the designs API, THE backend SHALL return designs without filtering by artist ownership.
2. WHEN the backend returns a single design by ID, THE backend SHALL omit the `artist_id` field from the response.
3. THE backend SHALL continue to support the `GET /henna-artists?complexity={complexity}` endpoint for querying artists by Complexity_Tier.
4. THE ArtistDetail_Screen backend response SHALL include the artist's ArtistPricing tiers, so that the frontend can determine which Complexity_Tiers the artist offers.

### Requirement 12: Frontend — Remove designIds from Artist Model

**User Story:** As a developer, I want the frontend artist model to stop using `designIds` for determining which designs an artist can perform, so that the global catalog model is used instead.

#### Acceptance Criteria

1. THE ArtistDetailViewModel SHALL fetch designs from the global Design_Catalog and filter by the artist's offered Complexity_Tiers (derived from `pricingTiers` keys) instead of filtering by `designIds`.
2. THE DesignDetailViewModel SHALL fetch available artists using the `GET /henna-artists?complexity={complexity}` endpoint instead of filtering by `artist.designIds.contains(designId)`.
3. WHEN the ArtistDetailViewModel filters designs by complexity, THE ArtistDetailViewModel SHALL include designs from all Complexity_Tiers for which the artist has an ArtistPricing row.
