# Requirements Document

## Introduction

This feature adds persistent data caching and offline support to the Occasi KMP app and Spring Boot backend. Currently, the app uses volatile in-memory caches that are lost on restart, has no HTTP response caching, and shows error states when the device is offline. This spec introduces a SQLDelight-based local database on the frontend for persistent caching with configurable TTL, a stale-while-revalidate data loading strategy, offline mode with user-visible indicators, and Spring Cache with conditional request support (ETag/Last-Modified) on the backend.

## Glossary

- **Local_Cache**: The SQLDelight-based persistent database on the mobile client that stores serialized API response data with metadata (timestamps, TTL)
- **Cache_Repository**: The repository layer component that coordinates between the Local_Cache and the network ApiClient, implementing the cache-first-then-network strategy
- **TTL**: Time-To-Live — the duration after which cached data is considered stale and should be refreshed from the network
- **Stale_Data**: Cached data whose age exceeds its configured TTL but is still displayable to the user while fresh data is being fetched
- **ConnectivityMonitor**: The existing expect/actual class (from error-handling spec) that exposes a `StateFlow<Boolean>` indicating online/offline state
- **Offline_Banner**: A UI component displayed at the top of screens when the device is offline, informing the user that cached data is being shown
- **Spring_Cache**: The Spring Framework caching abstraction using `@Cacheable`, `@CacheEvict`, and `@CachePut` annotations on backend service methods
- **ETag**: An HTTP response header containing a hash of the response content, used by the client to make conditional requests via `If-None-Match`
- **Conditional_Request**: An HTTP request that includes `If-None-Match` (ETag) or `If-Modified-Since` headers, allowing the server to respond with 304 Not Modified when data has not changed
- **Cache_Entry**: A single record in the Local_Cache consisting of a cache key, serialized response data, insertion timestamp, and TTL value
- **CacheManager**: The backend Spring component that manages in-memory cache stores and provides eviction capabilities

## Requirements

### Requirement 1: Persistent Local Database

**User Story:** As a user, I want the app to remember data between sessions, so that I see content immediately when I reopen the app without waiting for network requests.

#### Acceptance Criteria

1. THE Local_Cache SHALL store API response data in a SQLDelight database that persists across app restarts
2. WHEN the app starts, THE Cache_Repository SHALL read previously cached data from the Local_Cache without requiring a network request
3. THE Local_Cache SHALL store each Cache_Entry with a cache key, serialized JSON payload, insertion timestamp in milliseconds, and TTL value in milliseconds
4. THE Local_Cache SHALL support storing data for the following entity types: henna artists list, henna designs list, invitation cards list, artist detail, design detail, invitation card detail, and user booking history

### Requirement 2: Cache-First-Then-Network Strategy

**User Story:** As a user, I want to see content instantly from cache and then get updated data from the server, so that the app feels fast while staying current.

#### Acceptance Criteria

1. WHEN a data request is made and valid cached data exists, THE Cache_Repository SHALL return the cached data immediately to the caller
2. WHEN a data request is made and valid cached data exists, THE Cache_Repository SHALL initiate a background network request to fetch fresh data
3. WHEN fresh data arrives from the network, THE Cache_Repository SHALL update the Local_Cache with the new data and notify the caller of the update
4. WHEN a data request is made and no cached data exists, THE Cache_Repository SHALL fetch data from the network and store it in the Local_Cache before returning it to the caller
5. IF a background network request fails while cached data was already returned, THEN THE Cache_Repository SHALL retain the existing cached data without propagating the error to the user

### Requirement 3: Configurable TTL

**User Story:** As a developer, I want to configure different cache expiration times for different data types, so that frequently changing data refreshes sooner than static data.

#### Acceptance Criteria

1. THE Cache_Repository SHALL use a TTL of 1 hour (3,600,000 milliseconds) for list data (henna artists list, henna designs list, invitation cards list)
2. THE Cache_Repository SHALL use a TTL of 24 hours (86,400,000 milliseconds) for detail data (artist detail, design detail, invitation card detail)
3. THE Cache_Repository SHALL use a TTL of 1 hour (3,600,000 milliseconds) for user booking history
4. WHEN cached data age exceeds its configured TTL, THE Cache_Repository SHALL treat the data as stale
5. WHEN stale data is present and the device is online, THE Cache_Repository SHALL return the stale data immediately and fetch fresh data in the background (stale-while-revalidate)

### Requirement 4: Offline Mode

**User Story:** As a user, I want to browse previously loaded content when I have no internet connection, so that the app remains useful without connectivity.

#### Acceptance Criteria

1. WHILE the device is offline and cached data exists for the requested resource, THE Cache_Repository SHALL return the cached data regardless of TTL expiration
2. WHILE the device is offline and cached data exists, THE Offline_Banner SHALL display the message "You're offline. Showing cached data." at the top of the screen
3. WHILE the device is offline and no cached data exists for the requested resource, THE Cache_Repository SHALL return a failure result with the message "No internet connection. Please check your network settings."
4. WHEN the device transitions from offline to online, THE Offline_Banner SHALL be dismissed
5. WHEN the device transitions from offline to online, THE Cache_Repository SHALL trigger a background refresh for any stale cached data that was served during the offline period

### Requirement 5: Stale-While-Revalidate Pattern

**User Story:** As a user, I want to see data immediately even if it might be slightly outdated, and have it update seamlessly when fresh data arrives, so that I never stare at a loading spinner.

#### Acceptance Criteria

1. WHEN stale cached data exists and the device is online, THE Cache_Repository SHALL emit the stale data as the first value to the caller
2. WHEN stale cached data exists and the device is online, THE Cache_Repository SHALL concurrently fetch fresh data from the network
3. WHEN fresh data is fetched successfully, THE Cache_Repository SHALL emit the fresh data as a subsequent value to the caller and update the Local_Cache
4. THE UI layer SHALL update displayed content when fresh data is emitted without requiring user interaction
5. IF the network fetch fails during revalidation, THEN THE Cache_Repository SHALL retain the stale data without showing an error to the user

### Requirement 6: Cache Invalidation on Mutation

**User Story:** As a user, I want to see up-to-date data after I perform an action (like creating a booking), so that my changes are reflected immediately.

#### Acceptance Criteria

1. WHEN a booking is successfully created, THE Cache_Repository SHALL invalidate the cached user booking history
2. WHEN a booking is successfully cancelled, THE Cache_Repository SHALL invalidate the cached user booking history
3. WHEN a cache entry is invalidated, THE Cache_Repository SHALL remove the entry from the Local_Cache so the next request fetches fresh data from the network
4. THE Cache_Repository SHALL provide a method to clear all cached data (for use during logout)

### Requirement 7: Backend Spring Cache

**User Story:** As a developer, I want frequently accessed backend data to be cached in memory on the server, so that repeated requests are served faster and reduce database load.

#### Acceptance Criteria

1. THE Spring_Cache SHALL cache the results of the following service methods: get all henna artists, get all henna designs, get all invitation cards, get artist by ID, get design by ID, get invitation card by ID
2. WHEN data is modified (artist created/updated, design created/updated, card created/updated), THE CacheManager SHALL evict the relevant cache entries
3. WHEN a new booking is created, THE CacheManager SHALL evict the booking list cache for the affected user
4. THE Spring_Cache SHALL use an in-memory ConcurrentMapCacheManager as the cache provider
5. THE Spring_Cache SHALL be enabled via the `@EnableCaching` annotation on the application configuration

### Requirement 8: Conditional HTTP Requests (ETag)

**User Story:** As a developer, I want the client to avoid downloading unchanged data, so that bandwidth is conserved and responses are faster when data has not changed.

#### Acceptance Criteria

1. THE backend list endpoints (henna artists, henna designs, invitation cards) SHALL include an `ETag` header in the response computed from a hash of the response content
2. WHEN the client sends a request with an `If-None-Match` header matching the current ETag, THE backend SHALL respond with HTTP 304 Not Modified and an empty body
3. WHEN the client receives a 304 response, THE Cache_Repository SHALL treat the existing cached data as fresh and reset its TTL
4. THE backend list endpoints SHALL include a `Last-Modified` header with the timestamp of the most recently updated record in the result set
5. WHEN the client sends a request with an `If-Modified-Since` header and no records have been modified since that timestamp, THE backend SHALL respond with HTTP 304 Not Modified

### Requirement 9: SQLDelight Database Schema

**User Story:** As a developer, I want a well-defined database schema for the local cache, so that cached data is stored efficiently and can be queried by key.

#### Acceptance Criteria

1. THE Local_Cache database SHALL define a `CacheEntry` table with columns: `cache_key` (TEXT, PRIMARY KEY), `json_data` (TEXT, NOT NULL), `cached_at` (INTEGER, NOT NULL), `ttl_millis` (INTEGER, NOT NULL)
2. THE Local_Cache SHALL support insert-or-replace semantics so that refreshing data overwrites the previous cache entry for the same key
3. THE Local_Cache SHALL support querying a single Cache_Entry by its cache_key
4. THE Local_Cache SHALL support deleting a single Cache_Entry by its cache_key
5. THE Local_Cache SHALL support deleting all Cache_Entry records (for logout/clear-all)
6. THE Local_Cache SHALL support deleting Cache_Entry records matching a key prefix (for invalidating all entries of a given entity type)

### Requirement 10: Cache Key Strategy

**User Story:** As a developer, I want a consistent and predictable cache key format, so that cache lookups and invalidations are reliable.

#### Acceptance Criteria

1. THE Cache_Repository SHALL use the following cache key format for list data: `{entity_type}_list` (e.g., `henna_artists_list`, `henna_designs_list`, `invitation_cards_list`)
2. THE Cache_Repository SHALL use the following cache key format for detail data: `{entity_type}_detail_{id}` (e.g., `henna_artist_detail_42`, `henna_design_detail_7`)
3. THE Cache_Repository SHALL use the following cache key format for user-specific data: `user_{userId}_{data_type}` (e.g., `user_5_bookings`)
4. WHEN invalidating all entries of an entity type, THE Cache_Repository SHALL use the entity type prefix to match and delete relevant entries

