# Requirements Document

## Introduction

This feature adds a persistent favourites/saved items system to the Occasi app. Currently, like buttons on entity cards (HennaArtist, HennaDesign, InvitationCard) use local `remember` state that is lost on navigation or app restart. This spec introduces a backend `UserFavourite` entity with authenticated REST endpoints, a shared `FavouritesViewModel` on the frontend that provides consistent like state across all screens, optimistic UI toggling with background sync, a dedicated Saved screen showing all liked items, offline persistence via SQLDelight, and proper cleanup on logout.

## Glossary

- **UserFavourite**: The backend JPA entity representing a user's saved item, consisting of user_id, item_id, item_type, and created_at timestamp
- **FavouritesController**: The Spring Boot REST controller exposing endpoints to add, remove, and list favourites for the authenticated user
- **FavouritesViewModel**: The shared KMP ViewModel that manages favourite state across all screens, providing `isLiked(type, id)` lookups and `toggle(type, id)` actions
- **ItemType**: An enum with values ARTIST, DESIGN, and CARD representing the three entity types that can be favourited
- **Saved_Screen**: The dedicated screen displaying all items the user has liked, sorted by most recently liked first
- **Optimistic_Toggle**: The UI pattern where the like state changes immediately on tap before the backend confirms the operation
- **Local_Favourites_Cache**: The SQLDelight table storing favourites locally for offline access and optimistic state
- **Sync_Queue**: The local queue of pending favourite add/remove operations that have not yet been confirmed by the backend

## Requirements

### Requirement 1: Backend UserFavourite Entity

**User Story:** As a developer, I want a persistent backend entity for favourites, so that user likes are stored reliably and survive app reinstalls.

#### Acceptance Criteria

1. THE UserFavourite entity SHALL store the following fields: id (Long, auto-generated primary key), user_id (Long, NOT NULL), item_id (Long, NOT NULL), item_type (enum: ARTIST, DESIGN, CARD, NOT NULL), and created_at (timestamp, NOT NULL, defaults to current time)
2. THE UserFavourite entity SHALL enforce a unique constraint on the combination of user_id, item_id, and item_type to prevent duplicate favourites
3. WHEN a duplicate favourite is inserted, THE backend SHALL return the existing favourite without creating a new record

### Requirement 2: Favourites REST API

**User Story:** As a user, I want to save and unsave items through the app, so that my favourites are stored on the server and accessible from any device.

#### Acceptance Criteria

1. THE FavouritesController SHALL expose a POST /api/favourites endpoint that accepts a JSON body with item_id (Long) and item_type (String: ARTIST, DESIGN, or CARD) and creates a UserFavourite for the authenticated user
2. THE FavouritesController SHALL expose a DELETE /api/favourites endpoint that accepts a JSON body with item_id (Long) and item_type (String) and removes the matching UserFavourite for the authenticated user
3. THE FavouritesController SHALL expose a GET /api/favourites endpoint that returns all UserFavourite records for the authenticated user sorted by created_at descending
4. THE FavouritesController SHALL expose a GET /api/favourites endpoint that accepts an optional query parameter item_type to filter results by entity type
5. WHEN an unauthenticated request is made to any favourites endpoint, THE FavouritesController SHALL respond with HTTP 401 Unauthorized
6. WHEN a POST request specifies an invalid item_type value, THE FavouritesController SHALL respond with HTTP 400 Bad Request and a descriptive error message
7. WHEN a DELETE request targets a favourite that does not exist, THE FavouritesController SHALL respond with HTTP 204 No Content without error

### Requirement 3: Shared FavouritesViewModel

**User Story:** As a user, I want my likes to be consistent across all screens, so that when I like an artist on the home screen it also appears liked on the artist detail screen.

#### Acceptance Criteria

1. THE FavouritesViewModel SHALL provide an `isLiked(itemType: ItemType, itemId: Long)` function that returns a Boolean indicating whether the item is currently liked
2. THE FavouritesViewModel SHALL provide a `toggle(itemType: ItemType, itemId: Long)` function that adds or removes the item from favourites
3. THE FavouritesViewModel SHALL be a single shared instance injected via Koin so that all screens observe the same favourite state
4. WHEN the user logs in, THE FavouritesViewModel SHALL fetch the full favourites list from the backend and populate the local state
5. THE FavouritesViewModel SHALL expose a StateFlow of the current set of favourited item identifiers so that UI components recompose when favourite state changes

### Requirement 4: Optimistic UI Toggle

**User Story:** As a user, I want the heart icon to respond instantly when I tap it, so that the app feels responsive regardless of network speed.

#### Acceptance Criteria

1. WHEN the user taps the like button, THE FavouritesViewModel SHALL update the local favourite state immediately before the network request completes
2. WHEN the backend confirms the toggle operation, THE FavouritesViewModel SHALL retain the optimistic state without visible change
3. IF the backend rejects the toggle operation, THEN THE FavouritesViewModel SHALL revert the local state to the previous value
4. IF the backend rejects the toggle operation, THEN THE FavouritesViewModel SHALL emit an error event that the UI can display as a brief snackbar message
5. WHILE a toggle operation is in-flight for a specific item, THE FavouritesViewModel SHALL ignore additional toggle requests for that same item to prevent race conditions

### Requirement 5: Replace Local Remember State

**User Story:** As a developer, I want all like buttons to use the shared ViewModel instead of local state, so that favourite state is consistent and persistent.

#### Acceptance Criteria

1. THE like button on HennaArtist cards SHALL read its liked state from FavouritesViewModel using isLiked(ARTIST, artistId)
2. THE like button on HennaDesign cards SHALL read its liked state from FavouritesViewModel using isLiked(DESIGN, designId)
3. THE like button on InvitationCard cards SHALL read its liked state from FavouritesViewModel using isLiked(CARD, cardId)
4. WHEN the like button is tapped on any card, THE card composable SHALL call FavouritesViewModel.toggle with the appropriate ItemType and item ID
5. THE like button composables SHALL remove all local `remember { mutableStateOf }` like state and rely solely on the FavouritesViewModel

### Requirement 6: Saved Screen

**User Story:** As a user, I want a dedicated screen showing all my liked items, so that I can easily find and revisit items I saved.

#### Acceptance Criteria

1. THE Saved_Screen SHALL display all favourited items grouped by ItemType with section headers: "Henna Artists", "Henna Designs", and "Invitation Cards"
2. THE Saved_Screen SHALL sort items within each section by most recently liked first (created_at descending)
3. WHEN a favourited item is tapped on the Saved_Screen, THE app SHALL navigate to the corresponding detail screen (HennaArtistDetailScreen, DesignDetailScreen, or InvitationCardDetailScreen)
4. WHEN the user has no favourited items, THE Saved_Screen SHALL display an empty state with the message "No saved items yet" and a prompt to browse the catalog
5. WHEN the user unlikes an item from the Saved_Screen, THE Saved_Screen SHALL remove the item from the list with an animation
6. THE Saved_Screen SHALL be accessible via the Screen.Saved navigation route

### Requirement 7: Navigation Integration

**User Story:** As a user, I want to access my saved items from the profile menu, so that I can find the Saved screen easily.

#### Acceptance Criteria

1. THE profile menu SHALL replace the "Coming Soon" placeholder with a "Saved" menu item that navigates to Screen.Saved
2. WHEN the "Saved" menu item is tapped, THE app SHALL navigate to the Saved_Screen
3. THE Screen.Saved route SHALL be added to the sealed class Screen in the navigation package

### Requirement 8: Offline Favourites Persistence

**User Story:** As a user, I want my likes to be saved locally, so that I can see my favourites even when I have no internet connection.

#### Acceptance Criteria

1. THE Local_Favourites_Cache SHALL store each favourite as a record with item_id (Long), item_type (TEXT), created_at (Long), and synced (Boolean) columns in the SQLDelight database
2. WHEN a favourite is toggled while the device is online and the backend confirms, THE Local_Favourites_Cache SHALL store the favourite with synced = true
3. WHEN a favourite is toggled while the device is offline, THE Local_Favourites_Cache SHALL store the operation with synced = false
4. WHEN the device transitions from offline to online, THE FavouritesViewModel SHALL sync all unsynced operations (synced = false) to the backend
5. WHEN an unsynced operation is successfully synced, THE Local_Favourites_Cache SHALL update the record to synced = true
6. IF a sync operation fails for a specific item (e.g., item no longer exists), THEN THE FavouritesViewModel SHALL remove the local favourite and emit a notification

### Requirement 9: Logout Cleanup

**User Story:** As a user, I want my favourites to be cleared when I log out, so that the next user on the device does not see my saved items.

#### Acceptance Criteria

1. WHEN the user logs out, THE FavouritesViewModel SHALL clear all in-memory favourite state
2. WHEN the user logs out, THE Local_Favourites_Cache SHALL delete all favourite records from the SQLDelight database
3. WHEN the user logs out, THE FavouritesViewModel SHALL cancel any pending sync operations in the Sync_Queue

### Requirement 10: Favourites Count

**User Story:** As a user, I want to see how many items I have saved, so that I have a sense of my collection size.

#### Acceptance Criteria

1. THE FavouritesViewModel SHALL expose a StateFlow<Int> representing the total count of favourited items
2. THE profile menu "Saved" item SHALL display the current favourites count as a badge when the count is greater than zero
3. WHEN the favourites count changes, THE badge SHALL update without requiring a screen refresh
