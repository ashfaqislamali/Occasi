# Requirements Document

## Introduction

This feature integrates the backend Henna Artists API with the Occasi mobile app. The goal is to replace the current hardcoded/mock data in the Home screen's "Top Artists" section and the "Browse All Artists" screen with real data fetched from the backend API endpoint (`GET /henna-artists`).

## Glossary

- **Henna_Artist**: A professional mehndi/henna artist registered on the platform with attributes like name, location, rating, reviews, and pricing
- **Home_Screen**: The main landing screen of the app displaying top artists, popular designs, and invitation cards
- **Artists_List_Screen**: The dedicated screen showing all available henna artists when user clicks "Browse All Artists"
- **API_Client**: The Ktor-based HTTP client used for making network requests to the backend
- **Repository**: Data layer component that abstracts data sources and provides domain models to the presentation layer
- **ViewModel**: Presentation layer component that manages UI state and business logic for screens

## Requirements

### Requirement 1: Fetch Henna Artists from Backend API

**User Story:** As a user, I want to see real henna artists from the backend, so that I can browse and book actual professionals.

#### Acceptance Criteria

1. WHEN the app requests henna artists, THE API_Client SHALL make a GET request to the `/henna-artists` endpoint
2. WHEN the backend returns artist data, THE Repository SHALL transform the response into domain models
3. IF the API request fails, THEN THE Repository SHALL return an error result with the failure reason
4. WHEN artist data is successfully fetched, THE Repository SHALL return a success result containing the list of artists

### Requirement 2: Display Top Artists on Home Screen

**User Story:** As a user, I want to see top-rated henna artists on the home screen, so that I can quickly discover popular professionals.

#### Acceptance Criteria

1. WHEN the Home_Screen loads, THE ViewModel SHALL fetch henna artists from the repository
2. WHILE artists are being loaded, THE Home_Screen SHALL display shimmer placeholder cards that match the artist card design layout
3. WHEN artists are successfully loaded, THE Home_Screen SHALL display up to 3 top artists
4. IF loading artists fails, THEN THE Home_Screen SHALL display an error message with a retry option
5. WHEN an artist card is displayed, THE Home_Screen SHALL show the artist's name, location (not city name), rating, reviews count, and starting price

### Requirement 3: Display All Artists on Browse Screen

**User Story:** As a user, I want to browse all available henna artists, so that I can find the right professional for my needs.

#### Acceptance Criteria

1. WHEN the Artists_List_Screen loads, THE ViewModel SHALL fetch all henna artists from the repository
2. WHILE artists are being loaded, THE Artists_List_Screen SHALL display shimmer placeholder cards that match the artist card design layout
3. WHEN artists are successfully loaded, THE Artists_List_Screen SHALL display all artists in a scrollable list
4. IF loading artists fails, THEN THE Artists_List_Screen SHALL display an error message with a retry option
5. WHEN the user pulls to refresh, THE Artists_List_Screen SHALL reload the artists list from the API

### Requirement 4: Artist Data Model Mapping

**User Story:** As a developer, I want consistent data mapping between API responses and domain models, so that the app handles artist data reliably.

#### Acceptance Criteria

1. THE HennaArtist_DTO SHALL map all backend fields: id, name, email, mobileNumber, cityName, location, rating, reviews, coverImage, startingPrice
2. THE Mapper SHALL convert HennaArtist_DTO to the domain HennaArtist model
3. FOR ALL valid API responses, parsing then mapping SHALL produce valid domain objects (round-trip property)
4. WHEN optional fields are null in the response, THE Mapper SHALL provide sensible default values

### Requirement 5: State Management for Artist Screens

**User Story:** As a user, I want smooth transitions between loading, success, and error states, so that I have a good user experience.

#### Acceptance Criteria

1. THE ViewModel SHALL expose a UI state that represents Loading, Success, or Error states
2. WHEN the state changes, THE Screen SHALL immediately reflect the new state in the UI
3. WHEN in Error state, THE ViewModel SHALL provide a retry action to re-fetch data
4. WHEN data is refreshed, THE ViewModel SHALL preserve the previous data until new data is available
