# Requirements Document

## Introduction

This feature integrates the backend Henna Designs API with the Occasi mobile app. The goal is to replace the current hardcoded/mock data in the Home screen's "Popular Designs" section with real data fetched from the backend API endpoint (`GET /designs`). Additionally, a new "All Designs" screen will be created to showcase all designs in a discovery-focused layout with horizontal carousels organized by different criteria (complexity, price ranges, categories, top artists), providing users with an engaging browsing experience similar to modern content platforms.

## Glossary

- **Henna_Design**: A mehndi/henna design with attributes like image, price, complexity, category, likes, and booking count
- **Home_Screen**: The main landing screen of the app displaying top artists, popular designs, and invitation cards
- **All_Designs_Screen**: The dedicated screen showing all available henna designs organized in horizontal carousel sections by different criteria
- **Design_Section**: A horizontal carousel section containing designs grouped by a specific criterion (e.g., complexity, price range, category)
- **API_Client**: The Ktor-based HTTP client used for making network requests to the backend
- **Repository**: Data layer component that abstracts data sources and provides domain models to the presentation layer
- **ViewModel**: Presentation layer component that manages UI state and business logic for screens
- **Category**: Design classification such as "Bridal", "Party", "Festival", "Traditional", "Arabic", "Indo-Arabic"
- **Complexity**: Design difficulty level - "Simple", "Mid", or "Complex"

## Requirements

### Requirement 1: Fetch Henna Designs from Backend API

**User Story:** As a user, I want to see real henna designs from the backend, so that I can browse and select actual designs to order.

#### Acceptance Criteria

1. WHEN the app requests henna designs, THE API_Client SHALL make a GET request to the `/designs` endpoint
2. WHEN the backend returns design data, THE Repository SHALL transform the response into domain models
3. IF the API request fails, THEN THE Repository SHALL return an error result with the failure reason
4. WHEN design data is successfully fetched, THE Repository SHALL return a success result containing the list of designs

### Requirement 2: Display Popular Designs on Home Screen

**User Story:** As a user, I want to see popular henna designs on the home screen, so that I can quickly discover trending designs.

#### Acceptance Criteria

1. WHEN the Home_Screen loads, THE ViewModel SHALL fetch henna designs from the repository
2. WHILE designs are being loaded, THE Home_Screen SHALL display shimmer placeholder cards with animation running left-to-right at least once before showing data
3. WHEN designs are successfully loaded, THE Home_Screen SHALL display up to 4 popular designs in a horizontal scrollable row
4. IF the API takes longer than the shimmer animation cycle, THEN THE Home_Screen SHALL continue showing shimmer until data arrives
5. IF loading designs fails, THEN THE Home_Screen SHALL display an error message with a retry option
6. WHEN a design card is displayed, THE Home_Screen SHALL show the design's image (sized larger than current to give users a clear glimpse of the design), category, price, and likes count

### Requirement 3: Navigate to All Designs Screen

**User Story:** As a user, I want to tap "Browse All Designs" to see all available designs, so that I can explore the full catalog.

#### Acceptance Criteria

1. WHEN the user taps the "Browse All Designs" button, THE App SHALL navigate to the All_Designs_Screen
2. THE Navigation SHALL pass no parameters since all designs will be fetched fresh

### Requirement 4: Display All Designs in Discovery Layout

**User Story:** As a user, I want to see designs organized in themed horizontal carousels, so that I can discover designs by different criteria like complexity, price, and occasion.

#### Acceptance Criteria

1. WHEN the All_Designs_Screen loads, THE ViewModel SHALL fetch all henna designs from the repository
2. WHILE designs are being loaded, THE All_Designs_Screen SHALL display shimmer placeholder cards with animation running left-to-right at least once
3. IF the API takes longer than the shimmer animation cycle, THEN THE All_Designs_Screen SHALL continue showing shimmer until data arrives
4. WHEN designs are successfully loaded, THE All_Designs_Screen SHALL organize designs into multiple horizontal carousel sections
5. IF loading designs fails, THEN THE All_Designs_Screen SHALL display an error message with a retry option

### Requirement 5: Design Sections by Complexity

**User Story:** As a user, I want to browse designs by complexity level, so that I can find designs that match my time and budget constraints.

#### Acceptance Criteria

1. THE All_Designs_Screen SHALL display a "Quick & Simple" section header with Simple complexity designs
2. THE All_Designs_Screen SHALL display a "Detailed Artistry" section header with Mid complexity designs
3. THE All_Designs_Screen SHALL display an "Intricate Masterpieces" section header with Complex complexity designs
4. EACH complexity section SHALL display designs in a 2-row horizontally scrollable grid where both rows scroll together

### Requirement 6: Design Sections by Category

**User Story:** As a user, I want to browse designs by occasion category, so that I can find designs perfect for my event.

#### Acceptance Criteria

1. THE All_Designs_Screen SHALL display a "Bridal Collection" section with Bridal category designs
2. THE All_Designs_Screen SHALL display an "Everyday Elegance" section with Party and Festival category designs
3. THE All_Designs_Screen SHALL display a "Traditional Favorites" section with Traditional category designs
4. THE All_Designs_Screen SHALL display an "Arabic & Fusion" section with Arabic and Indo-Arabic category designs
5. EACH category section SHALL display designs in a 2-row horizontally scrollable grid where both rows scroll together

### Requirement 7: Design Sections by Price Range

**User Story:** As a user, I want to browse designs by price range, so that I can find designs within my budget.

#### Acceptance Criteria

1. THE All_Designs_Screen SHALL display a "Budget Friendly" section with designs under ₹500
2. THE All_Designs_Screen SHALL display a "Premium Picks" section with designs between ₹500-₹1500
3. THE All_Designs_Screen SHALL display a "Luxury Collection" section with designs above ₹1500
4. EACH price section SHALL display designs in a 2-row horizontally scrollable grid where both rows scroll together

### Requirement 8: Design Card Display

**User Story:** As a user, I want to see design details at a glance, so that I can quickly evaluate designs while browsing.

#### Acceptance Criteria

1. WHEN a design card is displayed, THE All_Designs_Screen SHALL show the design's image prominently (large enough to see design details)
2. THE Design_Card SHALL display the price with currency symbol (₹)
3. THE Design_Card SHALL display the likes count with a heart icon
4. THE Design_Card SHALL have a like button that toggles the liked state visually
5. THE Design_Card SHALL display a complexity badge (Simple/Mid/Complex)

### Requirement 9: Design Data Model Mapping

**User Story:** As a developer, I want consistent data mapping between API responses and domain models, so that the app handles design data reliably.

#### Acceptance Criteria

1. THE HennaDesign_DTO SHALL map all backend fields: id, imageUrl, price, complexity, category, likes, numberOfPeopleBooked
2. THE Mapper SHALL convert HennaDesign_DTO to the domain HennaDesign model
3. FOR ALL valid API responses, parsing then mapping SHALL produce valid domain objects (round-trip property)
4. WHEN optional fields are null in the response, THE Mapper SHALL provide sensible default values

### Requirement 10: State Management for Design Screens

**User Story:** As a user, I want smooth transitions between loading, success, and error states, so that I have a good user experience.

#### Acceptance Criteria

1. THE ViewModel SHALL expose a UI state that represents Loading, Success, or Error states
2. WHEN the state changes, THE Screen SHALL immediately reflect the new state in the UI
3. WHEN in Error state, THE ViewModel SHALL provide a retry action to re-fetch data
4. WHEN data is refreshed, THE ViewModel SHALL preserve the previous data until new data is available
5. THE All_Designs_Screen SHALL support pull-to-refresh to reload designs from the API
