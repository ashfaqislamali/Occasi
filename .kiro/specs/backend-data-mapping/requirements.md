# Requirements Document

## Introduction

This feature replaces all hardcoded data in the three detail screens (DesignDetailScreen, ArtistDetailScreen, InvitationCardDetailScreen) with real backend data. It introduces parameterized navigation with item IDs, detail-specific ViewModels with Loading/Success/Error states, cache-first repository fetch strategies, new backend endpoints for single-item retrieval, and field-by-field mapping from backend responses to UI elements. The existing clean architecture (DTO → Mapper → Domain Model → Repository → UseCase → ViewModel → Screen) is extended, not replaced.

## Glossary

- **Detail_Screen**: A composable screen that displays full information about a single item (design, artist, or invitation card)
- **Detail_ViewModel**: A ViewModel responsible for fetching and exposing a single item's data to its corresponding Detail_Screen
- **Detail_UiState**: A sealed interface representing the current state of a Detail_Screen — one of Loading, Success, or Error
- **Cache_First_Strategy**: A data retrieval approach where the repository checks in-memory cache before making a network request
- **Similar_Items**: A list of items related to the currently displayed item, determined by shared tags (designs) or price range (invitation cards)
- **Price_Formatter**: A utility that converts an integer price value into a display string with Indian rupee symbol and comma-separated grouping (e.g., "₹ 2,500")
- **Count_Formatter**: A utility that converts an integer count into a compact display string with K suffix for values >= 1000 (e.g., "1.2k")
- **Navigation_Screen**: A sealed class variant that carries an item ID from a list screen to a Detail_Screen
- **By_Id_UseCase**: A use case that fetches a single domain model by its ID through the repository
- **Backend_Detail_Endpoint**: A REST API endpoint that returns a single item by ID (e.g., GET /designs/{id})

## Requirements

### Requirement 1: Parameterized Navigation to Detail Screens

**User Story:** As a user, I want to tap on an item in a list and see its full details, so that I can learn more about a specific design, artist, or invitation card.

#### Acceptance Criteria

1. WHEN a user taps on a henna design in a list screen, THE Navigation_Screen SHALL carry the design's ID to the DesignDetailScreen
2. WHEN a user taps on a henna artist in a list screen, THE Navigation_Screen SHALL carry the artist's ID to the ArtistDetailScreen
3. WHEN a user taps on an invitation card in a list screen, THE Navigation_Screen SHALL carry the card's ID to the InvitationCardDetailScreen
4. THE Navigation_Screen SHALL preserve the exact item ID passed during navigation without mutation
5. WHEN the user presses back from a Detail_Screen, THE System SHALL return to the previous list screen without data loss

### Requirement 2: Detail ViewModel State Management

**User Story:** As a user, I want clear feedback while detail data is loading, so that I understand the app's status and can act on errors.

#### Acceptance Criteria

1. WHEN a Detail_Screen is opened, THE Detail_ViewModel SHALL transition the Detail_UiState to Loading
2. WHEN the data fetch succeeds, THE Detail_ViewModel SHALL transition the Detail_UiState to Success with the fetched item
3. WHEN the data fetch fails, THE Detail_ViewModel SHALL transition the Detail_UiState to Error with a descriptive message
4. THE Detail_UiState SHALL always be exactly one of Loading, Success, or Error
5. WHEN the Detail_UiState is Success, THE Detail_ViewModel SHALL provide a non-null primary item whose ID matches the requested ID
6. WHEN the Detail_UiState is Error, THE Detail_ViewModel SHALL provide a non-blank error message

### Requirement 3: Error Recovery via Retry

**User Story:** As a user, I want to retry loading when an error occurs, so that I can recover from transient network failures.

#### Acceptance Criteria

1. WHEN the Detail_UiState is Error, THE Detail_Screen SHALL display a retry button
2. WHEN the user taps the retry button, THE Detail_ViewModel SHALL transition the Detail_UiState to Loading and re-fetch the data
3. WHEN retry is invoked, THE Detail_ViewModel SHALL transition to either Success or Error after the fetch completes

### Requirement 4: Cache-First Repository Fetch

**User Story:** As a user, I want detail screens to load quickly when I've already browsed the list, so that I don't wait for redundant network requests.

#### Acceptance Criteria

1. WHEN a getById request is made and the item exists in the repository's in-memory cache, THE Repository SHALL return the cached item without making a network request
2. WHEN a getById request is made and the item is not in the cache, THE Repository SHALL fetch the item from the Backend_Detail_Endpoint
3. WHEN the cached item is returned, THE Repository SHALL return an item whose ID matches the requested ID
4. IF the Backend_Detail_Endpoint call fails, THEN THE Repository SHALL return a failure result with the original exception preserved

### Requirement 5: Backend Detail Endpoints

**User Story:** As a developer, I want single-item REST endpoints for henna designs and henna artists, so that the app can fetch individual items when the cache is empty.

#### Acceptance Criteria

1. THE Backend SHALL provide a REST endpoint GET /designs/{id} that returns a single henna design by ID
2. THE Backend SHALL provide a REST endpoint GET /henna-artists/{id} that returns a single henna artist by ID
3. WHEN a valid ID is provided, THE Backend_Detail_Endpoint SHALL return the item as a JSON object with all required fields
4. IF the requested ID does not exist, THEN THE Backend_Detail_Endpoint SHALL return HTTP 404 with a descriptive error message
5. IF a database error occurs, THEN THE Backend_Detail_Endpoint SHALL return an appropriate HTTP error status

### Requirement 6: DTO-to-Domain Mapping for Detail Data

**User Story:** As a developer, I want complete and correct mapping from backend DTOs to domain models, so that no data is lost between the API response and the UI.

#### Acceptance Criteria

1. WHEN a HennaDesignDto is received from the backend, THE Mapper SHALL produce a HennaDesign domain model with every non-optional field populated
2. WHEN a HennaArtistDto is received from the backend, THE Mapper SHALL produce a HennaArtist domain model with every non-optional field populated
3. WHEN an InvitationCardDto is received from the backend, THE Mapper SHALL produce an InvitationCard domain model with every non-optional field populated
4. THE Mapper SHALL produce a domain model where serializing then deserializing the DTO yields an equivalent domain model (round-trip consistency)


### Requirement 7: Design Detail Screen Data Binding

**User Story:** As a user, I want to see real design data on the detail screen, so that I can make informed decisions about henna designs.

#### Acceptance Criteria

1. WHEN the DesignDetailScreen is in Success state, THE Detail_Screen SHALL display the design name from the backend instead of hardcoded "Bridal Henna Design"
2. WHEN the DesignDetailScreen is in Success state, THE Detail_Screen SHALL display the design price formatted with the Price_Formatter instead of hardcoded "₹ 2,500"
3. WHEN the DesignDetailScreen is in Success state, THE Detail_Screen SHALL display the primary tag from the backend instead of hardcoded "Bridal"
4. WHEN the DesignDetailScreen is in Success state, THE Detail_Screen SHALL display the complexity from the backend instead of hardcoded "Complex"
5. WHEN the DesignDetailScreen is in Success state, THE Detail_Screen SHALL display the likes count formatted with the Count_Formatter instead of hardcoded "1.2k likes"
6. WHEN the DesignDetailScreen is in Success state, THE Detail_Screen SHALL display the booking count from the backend instead of hardcoded "320 bookings"
7. WHEN the DesignDetailScreen is in Success state, THE Detail_Screen SHALL load the cover image from the backend imageUrl using AsyncImage instead of a hardcoded drawable resource
8. IF the design imageUrl is blank, THEN THE Detail_Screen SHALL display a placeholder image

### Requirement 8: Artist Detail Screen Data Binding

**User Story:** As a user, I want to see real artist data on the detail screen, so that I can evaluate henna artists based on actual information.

#### Acceptance Criteria

1. WHEN the ArtistDetailScreen is in Success state, THE Detail_Screen SHALL display the artist name from the backend instead of hardcoded "Sanyukta Bridal Henna"
2. WHEN the ArtistDetailScreen is in Success state, THE Detail_Screen SHALL display the starting price formatted with the Price_Formatter instead of hardcoded "₹ 5,000"
3. WHEN the ArtistDetailScreen is in Success state, THE Detail_Screen SHALL display the rating and review count from the backend instead of hardcoded "(5.0) 230 Reviews"
4. WHEN the ArtistDetailScreen is in Success state, THE Detail_Screen SHALL render star icons based on the backend rating value instead of hardcoded 5 filled stars
5. WHEN the ArtistDetailScreen is in Success state, THE Detail_Screen SHALL load the cover image from the backend coverImage URL using AsyncImage instead of a hardcoded drawable resource
6. WHEN the ArtistDetailScreen is in Success state, THE Detail_Screen SHALL display the artist's designs as gallery images from the backend instead of hardcoded placeholders
7. IF the artist coverImage URL is blank, THEN THE Detail_Screen SHALL display a placeholder image

### Requirement 9: Invitation Card Detail Screen Data Binding

**User Story:** As a user, I want to see real invitation card data on the detail screen, so that I can evaluate cards based on actual specifications.

#### Acceptance Criteria

1. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL display the card name from the backend instead of hardcoded "Floral Watercolor Invitation"
2. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL display the card price formatted with the Price_Formatter instead of hardcoded "₹ 1,800"
3. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL display the number of orders from the backend instead of hardcoded "150 ordered"
4. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL display the material from the backend instead of hardcoded "Cardstock"
5. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL display the dimensions from backend width and height instead of hardcoded "5\" x 7\""
6. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL display the print quality from the backend instead of hardcoded "Digital printing"
7. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL display the customization option based on the backend isCustomizable field instead of hardcoded "Text customization"
8. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_Screen SHALL load the cover image from the backend imageUrl using AsyncImage instead of a hardcoded drawable resource
9. IF the card imageUrl is blank, THEN THE Detail_Screen SHALL display a placeholder image

### Requirement 10: Similar Designs Algorithm

**User Story:** As a user, I want to see designs similar to the one I'm viewing, so that I can discover related options.

#### Acceptance Criteria

1. WHEN the DesignDetailScreen is in Success state, THE Detail_ViewModel SHALL compute a list of Similar_Items based on shared tags with the current design
2. THE Similar_Items list SHALL NOT contain the currently displayed design
3. THE Similar_Items list SHALL be sorted by the number of shared tags in descending order
4. THE Similar_Items list SHALL contain a maximum of 10 items
5. WHEN no designs share tags with the current design, THE Similar_Items list SHALL be empty

### Requirement 11: Similar Invitation Cards Algorithm

**User Story:** As a user, I want to see invitation cards similar to the one I'm viewing, so that I can compare options in the same price range.

#### Acceptance Criteria

1. WHEN the InvitationCardDetailScreen is in Success state, THE Detail_ViewModel SHALL compute a list of Similar_Items based on matching price range with the current card
2. THE Similar_Items list SHALL NOT contain the currently displayed card
3. THE Similar_Items list SHALL contain a maximum of 10 items

### Requirement 12: Price and Count Formatting

**User Story:** As a user, I want prices and counts displayed in a familiar Indian format, so that I can quickly understand monetary values and popularity metrics.

#### Acceptance Criteria

1. THE Price_Formatter SHALL format a positive integer into a string starting with "₹ " followed by the number with Indian comma grouping
2. THE Price_Formatter SHALL produce the same output string for the same input integer on every invocation
3. THE Count_Formatter SHALL format integers >= 1000 with a "k" suffix (e.g., 1200 becomes "1.2k")
4. THE Count_Formatter SHALL format integers < 1000 as plain number strings without suffix

### Requirement 13: Artists for Design

**User Story:** As a user, I want to see which artists offer the design I'm viewing, so that I can choose an artist to book.

#### Acceptance Criteria

1. WHEN the DesignDetailScreen is in Success state, THE Detail_ViewModel SHALL provide a list of artists associated with the current design
2. THE artists list SHALL contain only artists whose portfolio includes the current design
