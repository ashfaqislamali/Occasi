# Requirements Document

## Introduction

This document defines the requirements for the Design Tag Filter feature in the Occasi app. The feature replaces the existing category-based classification of henna designs with a flexible tag-based system, introduces tag filtering and search across both the Mehndi Designs and Invitation Cards screens, and updates the onboarding flow so artists can assign tags, names, and complexity when uploading designs. The `category` field and `Category` enum are removed entirely from the codebase.

## Glossary

- **HennaDesign**: A mehndi design entity stored in the backend and displayed in the app, containing image, name, price, complexity, tags, and engagement metrics.
- **InvitationCard**: An invitation card entity stored in the backend and displayed in the app, containing image, name, price, tags, and engagement metrics.
- **Tag**: An uppercase string label (e.g., "BRIDAL", "WEDDING", "ARABIC") used to classify designs and invitation cards. Stored as comma-separated strings in the database.
- **TagController**: The Spring Boot REST controller serving the `/tags` endpoint.
- **TagService**: The backend service that aggregates distinct tags from the database.
- **TagSidebar**: A vertical scrollable composable displaying available tags for filtering.
- **SearchBar**: A reusable composable providing text-based search input.
- **DesignGridCard**: A composable card for displaying a henna design in a 2-column grid layout.
- **InvitationGridCard**: A composable card for displaying an invitation card in a 2-column grid layout.
- **TagMultiSelectDropdown**: A composable dropdown allowing multi-selection of tags during onboarding.
- **DesignUploadCard**: The onboarding composable where artists enter design metadata including name, complexity, tags, price, and image.
- **DesignPortfolioSection**: The onboarding composable that renders a list of DesignUploadCards.
- **ViewModel**: The Kotlin ViewModel managing UI state, filtering logic, and data fetching for a screen.
- **parseTags**: An extension function on String that converts a comma-separated tag string into a `List<String>`.
- **Complexity**: An enum with values SIMPLE, MID, COMPLEX representing design difficulty level, orthogonal to tags.
- **DesignItem**: A data class used in onboarding state to hold design metadata before submission.
- **OnboardingEvent**: A sealed interface defining all user actions during the onboarding flow.
- **FilterItems**: A generic function that filters a list of items by selected tag and search query (matching against both item name and tags).

## Requirements

### Requirement 1: Backend Tag Storage

**User Story:** As a developer, I want henna designs and invitation cards to store tags as comma-separated strings in the database, so that items can be classified with multiple flexible labels.

#### Acceptance Criteria

1. THE HennaDesign entity SHALL include a `tags` field stored as a comma-separated uppercase string in the database.
2. THE HennaDesign entity SHALL include a `name` field that is non-empty for display purposes.
3. THE HennaDesign entity SHALL retain the `complexity` field with values "Simple", "Mid", or "Complex".
4. THE HennaDesign entity SHALL NOT include a `category` field.
5. THE InvitationCard entity SHALL include a `tags` field stored as a comma-separated uppercase string in the database.
6. WHEN a HennaDesign is persisted, THE backend SHALL validate that each individual tag within the comma-separated string is non-empty and trimmed.
7. WHEN a HennaDesign is persisted, THE backend SHALL validate that the `name` field is non-empty.
8. WHEN a HennaDesign is persisted, THE backend SHALL validate that the `complexity` field is one of "Simple", "Mid", or "Complex".

### Requirement 2: Tag Endpoint

**User Story:** As a frontend developer, I want a `/tags` endpoint that returns distinct available tags, so that the app can dynamically populate the tag sidebar without hardcoding tag values.

#### Acceptance Criteria

1. WHEN a GET request is made to `/tags` without a `type` parameter, THE TagController SHALL return distinct tags aggregated from both HennaDesign and InvitationCard tables.
2. WHEN a GET request is made to `/tags?type=design`, THE TagController SHALL return distinct tags from the HennaDesign table only.
3. WHEN a GET request is made to `/tags?type=invitation`, THE TagController SHALL return distinct tags from the InvitationCard table only.
4. THE TagService SHALL always include "ALL" as the first element in the returned tag list.
5. THE TagService SHALL return tags that are distinct, non-empty, uppercase, and sorted alphabetically after the "ALL" entry.
6. WHEN no items exist in the database, THE TagService SHALL return a list containing only "ALL".
7. THE TagService SHALL parse comma-separated tag strings from database records into individual tags before deduplication.

### Requirement 3: Category Removal

**User Story:** As a developer, I want the `Category` enum and all `category` field references removed from the codebase, so that tags fully replace category as the classification mechanism.

#### Acceptance Criteria

1. THE codebase SHALL NOT contain the `Category` enum definition.
2. THE HennaDesign backend entity SHALL NOT contain a `category` field or database column.
3. THE HennaDesignDto frontend model SHALL NOT contain a `category` field.
4. THE HennaDesign frontend domain model SHALL NOT contain a `category` field.
5. THE HennaDesignsViewModel SHALL NOT contain a `getDesignsByCategory()` function.
6. THE codebase SHALL NOT contain any import statements referencing the `Category` enum.

### Requirement 4: Frontend Domain Models

**User Story:** As a frontend developer, I want the HennaDesign and InvitationCard domain models updated with tags, so that the app can display and filter items by tag.

#### Acceptance Criteria

1. THE HennaDesign frontend domain model SHALL include a `tags` field of type `List<String>`.
2. THE HennaDesign frontend domain model SHALL include a `name` field of type `String`.
3. THE HennaDesign frontend domain model SHALL retain the `complexity` field of type `Complexity`.
4. THE InvitationCard frontend domain model SHALL include a `tags` field of type `List<String>`.
5. THE HennaDesignDto SHALL include a `tags` field as a raw comma-separated string and a `name` field as a string.
6. THE InvitationCardDto SHALL include a `tags` field as a raw comma-separated string.

### Requirement 5: Tag Parsing

**User Story:** As a frontend developer, I want a `parseTags()` extension function that reliably converts comma-separated tag strings into clean lists, so that DTO-to-domain mapping handles all edge cases correctly.

#### Acceptance Criteria

1. WHEN an empty string is provided, THE parseTags function SHALL return an empty list.
2. WHEN a comma-separated string is provided, THE parseTags function SHALL split by comma, trim whitespace, and convert each tag to uppercase.
3. WHEN the input contains empty segments after trimming, THE parseTags function SHALL filter them out.
4. WHEN the input contains duplicate tags, THE parseTags function SHALL return only distinct tags preserving first-occurrence order.
5. THE parseTags function SHALL produce a list containing no empty strings.

### Requirement 6: DTO-to-Domain Mapping

**User Story:** As a frontend developer, I want the DTO-to-domain mapper to correctly convert the new fields, so that domain models are always valid and consistent.

#### Acceptance Criteria

1. WHEN a HennaDesignDto is mapped to a HennaDesign domain model, THE mapper SHALL parse the `tags` comma-separated string into a `List<String>` using parseTags.
2. WHEN a HennaDesignDto is mapped to a HennaDesign domain model, THE mapper SHALL map the `name` field directly.
3. WHEN a HennaDesignDto is mapped to a HennaDesign domain model, THE mapper SHALL map the `complexity` field via `Complexity.fromString()`.
4. THE mapper SHALL NOT perform any `category` mapping.
5. WHEN an InvitationCardDto is mapped to an InvitationCard domain model, THE mapper SHALL parse the `tags` comma-separated string into a `List<String>` using parseTags.
6. THE mapped `tags` list SHALL contain no empty strings.

### Requirement 7: Client-Side Tag Filtering

**User Story:** As a user, I want to filter designs and invitation cards by selecting a tag from the sidebar, so that I can quickly find items matching a specific style or occasion.

#### Acceptance Criteria

1. WHEN the selectedTag is "ALL" and the searchQuery is empty, THE FilterItems function SHALL return all items unchanged.
2. WHEN the selectedTag is "ALL" and the searchQuery is non-empty, THE FilterItems function SHALL return items whose name OR any tag contains the search query (case-insensitive).
3. WHEN the selectedTag is a specific tag and the searchQuery is empty, THE FilterItems function SHALL return items whose tags list contains the selected tag.
4. WHEN both a specific tag and a non-empty search query are active, THE FilterItems function SHALL return items matching both the tag filter AND the search query, where the search query matches against the item's name OR any of its tags (case-insensitive).
5. THE FilterItems function SHALL always return a subset of the original item list.
6. THE FilterItems function SHALL preserve the relative order of items from the original list.
7. THE FilterItems function SHALL NOT mutate the original item list.

### Requirement 8: Search Functionality

**User Story:** As a user, I want to search designs and invitation cards by name, so that I can find specific items quickly.

#### Acceptance Criteria

1. WHEN a user types a query in the SearchBar, THE ViewModel SHALL filter items whose name OR any tag contains the query string (case-insensitive).
2. WHEN the user clears the search query, THE ViewModel SHALL restore the full list filtered only by the selected tag.
3. THE ViewModel SHALL debounce search input by 300 milliseconds to prevent excessive recomposition.
4. THE SearchBar SHALL display a clear button when the query is non-empty.
5. THE SearchBar SHALL display a search icon and placeholder text.

### Requirement 9: Tag Sidebar Display

**User Story:** As a user, I want to see available tags in a vertical sidebar, so that I can browse and select tags to filter the displayed items.

#### Acceptance Criteria

1. THE TagSidebar SHALL display tags in a vertical scrollable LazyColumn.
2. THE TagSidebar SHALL highlight the currently selected tag using the primary color.
3. THE TagSidebar SHALL always display "ALL" as the first tag.
4. WHEN the screen loads, THE TagSidebar SHALL have "ALL" selected by default.
5. WHEN a user taps a tag, THE TagSidebar SHALL notify the parent via the onTagSelected callback.
6. WHEN tags overflow the screen height, THE TagSidebar SHALL scroll vertically.
7. THE TagSidebar SHALL display tags fetched from the backend, not hardcoded values.

### Requirement 10: Design Grid Layout

**User Story:** As a user, I want designs displayed in a 2-column grid with image, price, name, tags, and a favorite icon, so that I can browse designs efficiently.

#### Acceptance Criteria

1. THE AllDesignsScreen SHALL display filtered designs in a 2-column LazyVerticalGrid.
2. THE DesignGridCard SHALL display the design image via AsyncImage.
3. THE DesignGridCard SHALL display the design price as a badge.
4. THE DesignGridCard SHALL display the design name.
5. THE DesignGridCard SHALL display tag chips at the bottom of the card.
6. THE DesignGridCard SHALL display a toggleable favorite/heart icon.
7. WHEN a user taps a DesignGridCard, THE screen SHALL navigate to the design detail screen.

### Requirement 11: Invitation Card Grid Layout

**User Story:** As a user, I want invitation cards displayed in a 2-column grid matching the design grid style, so that the browsing experience is consistent across screens.

#### Acceptance Criteria

1. THE InvitationCardsScreen SHALL display filtered invitation cards in a 2-column LazyVerticalGrid.
2. THE InvitationGridCard SHALL display the card image via AsyncImage.
3. THE InvitationGridCard SHALL display the card price as a badge.
4. THE InvitationGridCard SHALL display the card name.
5. THE InvitationGridCard SHALL display tag chips at the bottom of the card.
6. THE InvitationGridCard SHALL display a toggleable favorite/heart icon.
7. WHEN a user taps an InvitationGridCard, THE screen SHALL navigate to the card detail screen.

### Requirement 12: Onboarding Design Upload

**User Story:** As an artist, I want to provide a design name, select complexity, and choose tags when adding a design during onboarding, so that my designs are properly classified from the start.

#### Acceptance Criteria

1. THE DesignUploadCard SHALL display a text input field for the design name.
2. THE DesignUploadCard SHALL display a dropdown for selecting complexity (SIMPLE, MID, COMPLEX).
3. THE DesignUploadCard SHALL display a TagMultiSelectDropdown for selecting tags.
4. THE DesignUploadCard SHALL retain the existing price chip selection and image upload functionality.
5. WHEN an artist enters a design name, THE DesignUploadCard SHALL emit an OnboardingEvent.UpdateDesignName event.
6. WHEN an artist selects a complexity, THE DesignUploadCard SHALL emit an OnboardingEvent.UpdateDesignComplexity event.
7. WHEN an artist selects or deselects tags, THE DesignUploadCard SHALL emit an OnboardingEvent.UpdateDesignTags event.

### Requirement 13: Tag Multi-Select Dropdown

**User Story:** As an artist, I want a multi-select dropdown with a search/filter field for choosing tags, so that I can quickly find and assign multiple tags to each design during onboarding.

#### Acceptance Criteria

1. THE TagMultiSelectDropdown SHALL display a trigger button showing the count of selected tags or "Select Tags" when none are selected.
2. WHEN the trigger button is tapped, THE TagMultiSelectDropdown SHALL expand to show a search text field at the top followed by a scrollable list of available tags with checkboxes.
3. WHEN the artist types in the search field, THE TagMultiSelectDropdown SHALL filter the tag list in real-time to show only tags whose name contains the search text (case-insensitive).
4. WHEN a tag checkbox is toggled, THE TagMultiSelectDropdown SHALL add or remove the tag from the selection and notify the parent via onTagsChanged.
5. WHEN tags are selected and the dropdown is collapsed, THE TagMultiSelectDropdown SHALL display selected tags as removable chips below the trigger.
6. WHEN a chip remove icon is tapped, THE TagMultiSelectDropdown SHALL remove that tag from the selection.
7. WHEN the user taps outside the dropdown, THE TagMultiSelectDropdown SHALL dismiss the expanded menu and clear the search field.
8. WHEN the search field is cleared, THE TagMultiSelectDropdown SHALL show the full list of available tags again.

### Requirement 14: Onboarding State and Events

**User Story:** As a developer, I want the onboarding state and event models updated to support design name, complexity, and tags, so that the ViewModel can manage the full design metadata during onboarding.

#### Acceptance Criteria

1. THE DesignItem data class SHALL include `name`, `complexity`, and `tags` fields.
2. THE OnboardingEvent sealed interface SHALL include UpdateDesignName, UpdateDesignComplexity, and UpdateDesignTags event types.
3. WHEN an UpdateDesignName event is received, THE OnboardingViewModel SHALL update only the matching design's name field.
4. WHEN an UpdateDesignComplexity event is received, THE OnboardingViewModel SHALL update only the matching design's complexity field.
5. WHEN an UpdateDesignTags event is received, THE OnboardingViewModel SHALL update only the matching design's tags field.
6. WHEN a design field update event is received, THE OnboardingViewModel SHALL leave all non-matching designs unchanged.
7. THE OnboardingState SHALL include an `availableTags` field populated from the backend for the tag dropdown.

### Requirement 15: Onboarding Validation

**User Story:** As an artist, I want the app to validate that all design fields are complete before submission, so that I do not accidentally submit incomplete designs.

#### Acceptance Criteria

1. WHEN the artist taps "Continue" and a design is missing a non-empty name, THE OnboardingViewModel SHALL prevent submission and highlight the incomplete field.
2. WHEN the artist taps "Continue" and a design is missing a complexity selection, THE OnboardingViewModel SHALL prevent submission and highlight the incomplete field.
3. WHEN the artist taps "Continue" and a design has no tags selected, THE OnboardingViewModel SHALL prevent submission and highlight the incomplete field.
4. WHEN the artist taps "Continue" and a design is missing a price, THE OnboardingViewModel SHALL prevent submission and highlight the incomplete field.
5. WHEN the artist taps "Continue" and a design is missing an image, THE OnboardingViewModel SHALL prevent submission and highlight the incomplete field.

### Requirement 16: ViewModel Reactive Filtering

**User Story:** As a developer, I want the ViewModel to use combine-based reactive StateFlow for filtering, so that the UI updates automatically when the selected tag or search query changes.

#### Acceptance Criteria

1. THE ViewModel SHALL expose a `filteredDesigns` (or `filteredCards`) StateFlow that combines the full item list, selected tag, and search query.
2. WHEN the selected tag changes, THE ViewModel SHALL recompute the filtered list and emit the new result via StateFlow.
3. WHEN the search query changes, THE ViewModel SHALL recompute the filtered list and emit the new result via StateFlow.
4. THE ViewModel SHALL fetch tags and items in parallel on screen initialization.
5. THE ViewModel SHALL cache the full item list and perform filtering on the cached data without additional network requests.

### Requirement 17: Error Handling

**User Story:** As a user, I want the app to handle errors gracefully when tags or items fail to load, so that I can still use the app and retry when ready.

#### Acceptance Criteria

1. IF the `/tags` endpoint fails, THEN THE ViewModel SHALL display items without the tag sidebar and show a subtle error indicator.
2. IF the `/tags` endpoint returns an empty list, THEN THE TagSidebar SHALL display only "ALL" and show all items.
3. IF the items endpoint fails, THEN THE screen SHALL display an error state with a retry button.
4. IF the tag and search filter combination yields zero results, THEN THE screen SHALL display an empty state with a "No results found" message.
5. IF available tags cannot be fetched during onboarding, THEN THE TagMultiSelectDropdown SHALL appear in a disabled state with a "Tags unavailable" message.
6. IF an artist submits an incomplete design during onboarding, THEN THE screen SHALL highlight the incomplete fields with validation error messages.
