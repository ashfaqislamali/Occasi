# Requirements Document

## Introduction

This feature completes the artist onboarding flow end-to-end: wiring the existing OnboardingScreen to the backend `POST /henna-artists` endpoint, enabling real image uploads from the device gallery, adding an "Artist Portfolio" section to the artist detail screen, and removing seeded/hardcoded artist data so the henna artists section is driven entirely by real registrations. Artist-uploaded portfolio images are past work samples shown only on the artist's detail page — they are not priced designs and do not appear in the main design catalog.

## Glossary

- **Onboarding_System**: The KMP Compose frontend onboarding flow (OnboardingScreen, OnboardingViewModel, OnboardingState) that collects artist personal info and portfolio images
- **Backend_API**: The Spring Boot REST API serving `POST /henna-artists` and related endpoints
- **Image_Upload_Service**: The backend component responsible for receiving image data from the frontend and persisting it as accessible URLs
- **Artist_Detail_Screen**: The HennaArtistDetailScreen composable that displays artist information, gallery, reviews, and similar artists
- **DataSeeder**: The Spring Boot CommandLineRunner that seeds initial data into the H2 database on startup
- **Design_Catalog**: The main "All Designs" section of the app showing admin-curated henna designs
- **Artist_Portfolio**: The collection of past work images uploaded by an artist during onboarding, displayed exclusively on the artist's detail page — these are NOT priced designs, just image samples of the artist's work
- **Portfolio_Image**: A single image uploaded by the artist representing their past henna work — contains only the image URL, no price, complexity, tags, or name
- **OnboardingState**: The frontend state object holding fullName, phoneNumber, email, and a list of portfolio image URIs

## Requirements

### Requirement 1: Submit Artist Profile to Backend

**User Story:** As an artist, I want to submit my profile and portfolio images through the onboarding flow, so that I am registered in the system and visible to customers.

#### Acceptance Criteria

1. WHEN the artist taps "Continue" on the onboarding screen with all fields completed, THE Onboarding_System SHALL send a POST request to `POST /henna-artists` with the artist's name, phone number, email, and list of portfolio image URLs
2. WHILE the Onboarding_System is submitting the profile, THE Onboarding_System SHALL display a loading indicator and disable the "Continue" button
3. WHEN the Backend_API returns a successful response, THE Onboarding_System SHALL navigate the artist to the Home screen
4. IF the Backend_API returns an error response, THEN THE Onboarding_System SHALL display the error message to the artist and re-enable the "Continue" button
5. IF the network request fails due to connectivity issues, THEN THE Onboarding_System SHALL display a descriptive error message indicating the connection problem
6. THE Onboarding_System SHALL validate that all required fields (fullName, phoneNumber, email) are non-blank before submitting
7. THE Onboarding_System SHALL validate that at least one portfolio image has been uploaded before submitting

### Requirement 2: Image Upload from Device Gallery

**User Story:** As an artist, I want to select images from my device gallery during onboarding, so that I can upload real photos of my past henna work.

#### Acceptance Criteria

1. WHEN the artist taps the image upload area, THE Onboarding_System SHALL open the device gallery picker for image selection
2. WHEN the artist selects an image from the gallery, THE Onboarding_System SHALL display a preview of the selected image in the upload card
3. WHEN the artist taps the remove button on a selected image, THE Onboarding_System SHALL clear the image and restore the upload placeholder
4. THE Onboarding_System SHALL allow the artist to upload multiple portfolio images (add more image slots)
5. WHEN the artist submits the profile, THE Onboarding_System SHALL upload each selected image to the Image_Upload_Service before sending the artist registration request
6. WHEN the Image_Upload_Service receives an image, THE Image_Upload_Service SHALL persist the image and return an accessible URL
7. IF an image upload fails, THEN THE Onboarding_System SHALL display an error message identifying which image failed to upload
8. THE Image_Upload_Service SHALL accept image data as base64-encoded content in the request body for MVP
9. THE Image_Upload_Service SHALL store uploaded images on the local filesystem and serve them via a static file URL

### Requirement 3: Simplified Onboarding UI — Portfolio Images Only

**User Story:** As an artist, I want to upload portfolio images of my past work without needing to fill in price, complexity, or tags for each image, so that onboarding is quick and simple.

#### Acceptance Criteria

1. THE Onboarding_System SHALL collect only the image for each portfolio entry — no price, complexity, tags, or design name fields
2. THE Onboarding_System SHALL display a simple image upload grid or list where the artist can add and remove portfolio images
3. THE Onboarding_System SHALL allow the artist to add additional image upload slots via an "Add More" button
4. THE Onboarding_System SHALL require at least one portfolio image before allowing submission
5. THE Onboarding_System SHALL remove the existing DesignUploadCard with price chips, complexity dropdown, tag selector, and design name field — replacing it with a simpler image-only upload card

### Requirement 4: Artist Portfolio Section on Artist Detail Screen

**User Story:** As a customer, I want to see the artist's own portfolio on the artist detail page, so that I can evaluate the artist's past work.

#### Acceptance Criteria

1. THE Artist_Detail_Screen SHALL display an "Artist Portfolio" section showing past work images uploaded by the artist during onboarding
2. THE Artist_Detail_Screen SHALL display the "Artist Portfolio" section separately from the existing "Work done by [artist]" section labeled "(Shared by our customers)"
3. WHEN the artist has uploaded portfolio images, THE Artist_Detail_Screen SHALL render each portfolio image in a grid layout
4. WHEN the artist has zero portfolio images, THE Artist_Detail_Screen SHALL hide the "Artist Portfolio" section
5. THE Artist_Detail_Screen SHALL display the "Artist Portfolio" section between the "Book Appointment" button and the existing customer gallery section

### Requirement 5: Remove Seeded Artist Data

**User Story:** As a developer, I want the henna artists section to be driven entirely by real onboarding registrations, so that the app reflects actual artist data.

#### Acceptance Criteria

1. THE DataSeeder SHALL retain invitation card seeding logic unchanged
2. THE DataSeeder SHALL remove all artist and design seeding logic from the `initDatabase` CommandLineRunner
3. WHEN the application starts with zero artists in the database, THE Backend_API SHALL return an empty list from `GET /henna-artists`
4. THE DataSeeder SHALL remove the tag backfill logic for existing designs since seeded designs will no longer exist

### Requirement 6: Hybrid Design Source Model

**User Story:** As a product owner, I want artist-uploaded portfolio images to appear only on the artist's detail page, so that the main design catalog remains admin-curated.

#### Acceptance Criteria

1. THE Design_Catalog SHALL continue to display only admin-curated designs and SHALL NOT include artist-uploaded portfolio images
2. THE Artist_Detail_Screen SHALL display artist-uploaded images exclusively in the "Artist Portfolio" section
3. WHEN a new artist registers with portfolio images, THE Backend_API SHALL store the images associated with the artist but SHALL NOT surface them in the general design listing endpoint

### Requirement 7: Backend Artist Registration Request/Response Contract

**User Story:** As a developer, I want a well-defined request/response contract for artist registration, so that the frontend and backend communicate reliably.

#### Acceptance Criteria

1. THE Backend_API SHALL accept a JSON request body at `POST /henna-artists` containing: name (String), email (String), mobileNumber (String), and portfolioImages (array of image URL strings)
2. THE Backend_API SHALL return the created HennaArtist object with a generated id and the persisted portfolio image URLs
3. IF the request body is missing required fields, THEN THE Backend_API SHALL return a 400 status code with a descriptive error message
4. THE Backend_API SHALL set the cityName and location fields to default values when not provided in the registration request
5. THE Backend_API SHALL store portfolio images as a new `ArtistPortfolioImage` entity associated with the artist (separate from the existing `HennaDesign` entity which is for admin-curated designs)

### Requirement 8: Onboarding DTO and Mapper

**User Story:** As a developer, I want proper DTOs and mappers for the onboarding submission, so that the frontend state maps cleanly to the backend API contract.

#### Acceptance Criteria

1. THE Onboarding_System SHALL define a serializable ArtistRegistrationRequestDto containing name, email, mobileNumber, and portfolioImageUrls (List of String)
2. THE Onboarding_System SHALL map the OnboardingState portfolio images to the ArtistRegistrationRequestDto before submission
3. FOR ALL valid OnboardingState objects, mapping to ArtistRegistrationRequestDto and then serializing and deserializing SHALL produce an equivalent DTO (round-trip property)
