# Requirements Document

## Introduction

This feature implements a complete invitation cards system for the Occasi app, including a home screen section displaying invitation cards with price and occasion tags, and an enhanced "All Invitation Cards" screen with filtering options by price range or occasion category. The implementation follows the same patterns established for henna designs, with backend API integration.

## Glossary

- **Invitation_Card**: A digital invitation card template with associated price, occasion type, physical properties (dimensions, paper, material), and image
- **Occasion_Category**: The type of event the invitation card is designed for (e.g., Wedding, Engagement, Mehndi, Reception)
- **Price_Range**: A grouping of invitation cards by price brackets (e.g., "Under ₹100", "₹100-₹200", "₹200+")
- **Paper_Type**: The type of paper used for the card (Matte, Glossy, Textured, Handmade, Recycled)
- **Card_Material**: The base material of the card (Cardstock, Cotton, Velvet, Acrylic, Wood)
- **Print_Quality**: The quality level of printing (Standard, Premium, Luxury)
- **Home_Section**: The invitation cards preview section displayed on the home screen
- **All_Cards_Screen**: The dedicated screen showing all invitation cards with filtering options
- **Filter_Mode**: The active categorization method (by price or by occasion)
- **Card_Component**: The UI component displaying a single invitation card with price tag and occasion badge

## Requirements

### Requirement 1: Invitation Card Data Model

**User Story:** As a developer, I want a comprehensive invitation card data model, so that I can store and retrieve all necessary card information from the backend.

#### Acceptance Criteria

1. THE Invitation_Card model SHALL include core fields: id, imageUrl, price, occasionCategory, and priceRange
2. THE Invitation_Card model SHALL include physical properties: width, height, paperType, paperWeight, material, and printQuality
3. THE Invitation_Card model SHALL include additional details: name, description, isCustomizable, minOrderQuantity, and numberOfOrders
4. THE Invitation_Card model SHALL support JSON serialization for API communication
5. WHEN an Invitation_Card is created, THE System SHALL validate that price is a positive integer
6. WHEN an Invitation_Card is created, THE System SHALL validate that occasionCategory is one of the predefined categories (Wedding, Engagement, Mehndi, Reception)
7. WHEN an Invitation_Card is created, THE System SHALL validate that paperType, material, and printQuality are valid enum values

### Requirement 2: Backend API Design and Implementation

**User Story:** As a developer, I want to design and implement the backend API for invitation cards, so that the mobile app can fetch real data.

#### Acceptance Criteria

1. THE Backend SHALL provide a REST API endpoint GET /api/invitation-cards to fetch all invitation cards
2. THE Backend SHALL store invitation cards with fields: id, imageUrl, price, occasionCategory, priceRange
3. WHEN the API is called, THE Backend SHALL return invitation cards as a JSON array with all required fields
4. IF the database query fails, THEN THE Backend SHALL return an appropriate HTTP error status and message
5. THE Mobile_App SHALL integrate with the backend API once available
6. WHILE the backend is not available, THE Mobile_App SHALL use local mock data for development

### Requirement 3: Home Screen Invitation Cards Section

**User Story:** As a user, I want to see invitation cards on the home screen, so that I can quickly browse available designs without navigating to a separate screen.

#### Acceptance Criteria

1. THE Home_Section SHALL display invitation cards in a horizontally scrollable two-row grid layout
2. THE Card_Component SHALL display the price prominently on the card
3. THE Card_Component SHALL display the occasion tag (Wedding, Engagement, etc.) on the card
4. THE Card_Component SHALL have the same dimensions as the henna design cards
5. WHEN the user taps "Browse All", THE System SHALL navigate to the All_Cards_Screen
6. WHILE invitation cards are loading, THE Home_Section SHALL display shimmer placeholder cards
7. IF loading fails, THEN THE Home_Section SHALL display an error message with a retry button

### Requirement 4: All Invitation Cards Screen - Price Categorization

**User Story:** As a user, I want to view invitation cards organized by price range, so that I can easily find cards within my budget.

#### Acceptance Criteria

1. WHEN Filter_Mode is set to "Price", THE All_Cards_Screen SHALL group cards by price range
2. THE System SHALL define price ranges as: "Under ₹100", "₹100-₹200", "₹200+"
3. WHEN displaying price categories, THE System SHALL show each category as a horizontal scrollable section
4. THE System SHALL display cards in a two-row layout within each price category section

### Requirement 5: All Invitation Cards Screen - Occasion Categorization

**User Story:** As a user, I want to view invitation cards organized by occasion type, so that I can find cards suitable for my specific event.

#### Acceptance Criteria

1. WHEN Filter_Mode is set to "Occasion", THE All_Cards_Screen SHALL group cards by occasion category
2. THE System SHALL support occasion categories: Wedding, Engagement, Mehndi, Reception
3. WHEN displaying occasion categories, THE System SHALL show each category as a horizontal scrollable section
4. THE System SHALL display cards in a two-row layout within each occasion category section

### Requirement 6: Filter Toggle

**User Story:** As a user, I want to switch between price and occasion categorization, so that I can browse cards in my preferred organization method.

#### Acceptance Criteria

1. THE All_Cards_Screen SHALL display a filter toggle allowing selection between "Price" and "Occasion" modes
2. WHEN the user selects a filter mode, THE System SHALL immediately reorganize the displayed cards
3. THE System SHALL persist the selected filter mode during the session
4. THE System SHALL default to "Price" filter mode when the screen is first opened

### Requirement 7: Card Interaction

**User Story:** As a user, I want to interact with invitation cards, so that I can view details and save favorites.

#### Acceptance Criteria

1. WHEN a user taps on an invitation card, THE System SHALL navigate to the card detail screen
2. THE Card_Component SHALL display a like/favorite button
3. WHEN a user taps the like button, THE System SHALL toggle the liked state visually
4. THE System SHALL maintain liked state during the session

### Requirement 8: Loading and Error States

**User Story:** As a user, I want clear feedback during loading and error states, so that I understand the app's status.

#### Acceptance Criteria

1. WHILE data is loading, THE All_Cards_Screen SHALL display shimmer placeholder cards
2. IF data loading fails, THEN THE All_Cards_Screen SHALL display an error message
3. WHEN an error is displayed, THE System SHALL provide a retry button
4. WHEN the user taps retry, THE System SHALL attempt to reload the data
