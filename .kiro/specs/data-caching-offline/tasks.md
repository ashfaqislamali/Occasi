# Implementation Plan: Data Caching & Offline Support

## Overview

This plan implements persistent data caching and offline support across the Spring Boot backend and KMP Compose frontend. Tasks are ordered to build foundational layers first (backend caching, SQLDelight schema), then the frontend cache manager, repository refactoring, UI components, and finally cache invalidation on mutations.

## Tasks

- [x] 1. Backend Spring Cache configuration and ETag support
  - [x] 1.1 Create `CacheConfig` class with `@EnableCaching` and `ConcurrentMapCacheManager`
    - Create `application/src/main/kotlin/com/occasi/config/CacheConfig.kt`
    - Define cache names: `hennaArtists`, `hennaDesigns`, `invitationCards`, `artistDetail`, `designDetail`, `cardDetail`, `userBookings`
    - Use `ConcurrentMapCacheManager` as the cache provider
    - _Requirements: 7.4, 7.5_

  - [x] 1.2 Create `ETagConfig` class registering `ShallowEtagHeaderFilter`
    - Create `application/src/main/kotlin/com/occasi/config/ETagConfig.kt`
    - Register `ShallowEtagHeaderFilter` for URL patterns: `/henna-artists/*`, `/henna-designs/*`, `/invitation-cards/*`
    - _Requirements: 8.1_

  - [x] 1.3 Add `@Cacheable` and `@CacheEvict` annotations to `HennaArtistService`
    - Add `@Cacheable("hennaArtists")` to `getAllHennaArtists()`
    - Add `@Cacheable("artistDetail", key = "#id")` to `getArtistById(id)`
    - Add `@CacheEvict(value = ["hennaArtists", "artistDetail"], allEntries = true)` to mutation methods
    - _Requirements: 7.1, 7.2_

  - [x] 1.4 Add `@Cacheable` and `@CacheEvict` annotations to `HennaDesignService`
    - Add `@Cacheable("hennaDesigns")` to `getAllHennaDesigns()`
    - Add `@Cacheable("designDetail", key = "#id")` to `getDesignById(id)`
    - Add `@CacheEvict(value = ["hennaDesigns", "designDetail"], allEntries = true)` to mutation methods
    - _Requirements: 7.1, 7.2_

  - [x] 1.5 Add `@Cacheable` and `@CacheEvict` annotations to `InvitationCardService`
    - Add `@Cacheable("invitationCards")` to `getAllInvitationCards()`
    - Add `@Cacheable("cardDetail", key = "#id")` to `getCardById(id)`
    - Add `@CacheEvict(value = ["invitationCards", "cardDetail"], allEntries = true)` to mutation methods
    - _Requirements: 7.1, 7.2_

  - [x] 1.6 Add `@CacheEvict` for booking-related cache on booking creation
    - Evict `userBookings` cache when a new booking is created
    - _Requirements: 7.3_

  - [x] 1.7 Add `Last-Modified` header and `If-Modified-Since` handling to list controllers
    - Update `HennaArtistController.getAllHennaArtists()` to set `Last-Modified` header from max `updatedAt`
    - Add `If-Modified-Since` check returning 304 when no records changed
    - Apply same pattern to `HennaDesignController` and `InvitationCardController`
    - _Requirements: 8.4, 8.5_

  - [x] 1.8 Write property tests for ETag and If-Modified-Since (Properties 11, 12)
    - **Property 11: ETag conditional request returns 304 for unchanged data**
    - **Property 12: If-Modified-Since returns 304 when no records changed**
    - Use MockMvc to test GET → capture ETag → GET with If-None-Match → assert 304
    - Use MockMvc to test If-Modified-Since with timestamps before/after last update
    - **Validates: Requirements 8.2, 8.5**

  - [x] 1.9 Write unit tests for backend caching
    - Test `@Cacheable` caches result (2 calls, 1 DB hit)
    - Test `@CacheEvict` clears cache on mutations
    - Test `ShallowEtagHeaderFilter` is registered for correct URL patterns
    - Test `CacheConfig` creates manager with correct cache names
    - Test ETag header is present on list endpoint responses
    - Test `Last-Modified` header is present on list endpoint responses
    - **Validates: Requirements 7.1, 7.2, 7.3, 7.4, 7.5, 8.1, 8.4**

- [x] 2. Checkpoint - Backend caching complete
  - Ensure all tests pass, ask the user if questions arise.

- [x] 3. Frontend SQLDelight database setup
  - [x] 3.1 Add SQLDelight dependencies to `gradle/libs.versions.toml` and `composeApp/build.gradle.kts`
    - Add SQLDelight runtime, coroutines-extensions, android-driver, and native-driver libraries
    - Add SQLDelight Gradle plugin
    - Configure SQLDelight database in `composeApp/build.gradle.kts` with database name `OccasiCache` and package `org.occasi.project.cache`
    - _Requirements: 9.1_

  - [x] 3.2 Create SQLDelight schema file `OccasiCache.sq`
    - Create `composeApp/src/commonMain/sqldelight/org/occasi/project/cache/OccasiCache.sq`
    - Define `CacheEntry` table with columns: `cache_key` (TEXT PK), `json_data` (TEXT NOT NULL), `cached_at` (INTEGER NOT NULL), `ttl_millis` (INTEGER NOT NULL), `etag` (TEXT nullable)
    - Define queries: `insertOrReplace`, `selectByKey`, `deleteByKey`, `deleteByPrefix`, `deleteAll`, `updateTimestamp`
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6_

  - [x] 3.3 Create `DatabaseDriverFactory` expect/actual classes
    - Create `composeApp/src/commonMain/kotlin/org/occasi/project/data/cache/DatabaseDriverFactory.kt` with `expect class`
    - Create Android actual in `androidMain` using `AndroidSqliteDriver`
    - Create iOS actual in `iosMain` using `NativeSqliteDriver`
    - _Requirements: 1.1_

  - [x] 3.4 Create `LocalCacheManager` class
    - Create `composeApp/src/commonMain/kotlin/org/occasi/project/data/cache/LocalCacheManager.kt`
    - Implement `get(key)`, `put(key, jsonData, ttlMillis, etag)`, `resetTtl(key)`, `remove(key)`, `removeByPrefix(prefix)`, `clearAll()`, `isExpired(entry)` methods
    - Use `Clock.System.now().toEpochMilliseconds()` for timestamps
    - _Requirements: 1.1, 1.2, 1.3, 9.2, 9.3, 9.4, 9.5, 9.6_

  - [x] 3.5 Create `CacheTtl` constants object
    - Create `composeApp/src/commonMain/kotlin/org/occasi/project/data/cache/CacheTtl.kt`
    - Define `LIST_TTL_MS = 3_600_000L` (1 hour), `DETAIL_TTL_MS = 86_400_000L` (24 hours), `USER_DATA_TTL_MS = 3_600_000L` (1 hour)
    - _Requirements: 3.1, 3.2, 3.3_

  - [x] 3.6 Create `CacheKeys` utility object
    - Create `composeApp/src/commonMain/kotlin/org/occasi/project/data/cache/CacheKeys.kt`
    - Define list key constants: `HENNA_ARTISTS_LIST`, `HENNA_DESIGNS_LIST`, `INVITATION_CARDS_LIST`
    - Define detail key functions: `hennaArtistDetail(id)`, `hennaDesignDetail(id)`, `invitationCardDetail(id)`
    - Define user-specific key function: `userBookings(userId)`
    - Define prefix constants for bulk invalidation
    - _Requirements: 10.1, 10.2, 10.3, 10.4_

  - [x] 3.7 Write property tests for LocalCacheManager (Properties 1, 2, 3, 6, 7, 8)
    - **Property 1: Cache entry storage round-trip**
    - **Property 2: Insert-or-replace overwrites previous entry**
    - **Property 3: TTL expiration correctness**
    - **Property 6: Cache invalidation removes entry**
    - **Property 7: Clear all removes all entries**
    - **Property 8: Prefix deletion removes only matching entries**
    - **Validates: Requirements 1.3, 3.4, 6.3, 6.4, 9.2, 9.3, 9.4, 9.5, 9.6, 10.4**

  - [x] 3.8 Write property test for CacheKeys format (Property 9)
    - **Property 9: Cache key format generation**
    - Generate random positive Long IDs and assert each `CacheKeys` function produces correct pattern
    - **Validates: Requirements 10.2, 10.3**

- [x] 4. Checkpoint - SQLDelight schema and cache infrastructure complete
  - Ensure all tests pass, ask the user if questions arise.

- [x] 5. Frontend ApiClient ETag support
  - [x] 5.1 Add `getWithEtag` method to `ApiClient`
    - Add `suspend inline fun <reified T> getWithEtag(endpoint: String, etag: String?): T?` method
    - Send `If-None-Match` header when etag is provided
    - Return `null` on 304 Not Modified response
    - _Requirements: 8.2, 8.3_

  - [x] 5.2 Add `getWithEtagResponse` method to `ApiClient`
    - Add method that returns `Pair<T?, String?>` (body and new ETag from response headers)
    - Extract `ETag` header from response for storage in cache
    - _Requirements: 8.1, 8.2_

- [x] 6. Frontend repository refactoring to cache-first-then-network
  - [x] 6.1 Refactor `HennaArtistRepositoryImpl` to use `LocalCacheManager`
    - Add `LocalCacheManager`, `ConnectivityMonitor`, and `Json` as constructor dependencies
    - Change `getHennaArtists()` return type to `Flow<Result<List<HennaArtist>>>`
    - Implement cache-first-then-network: emit cached data first, then background fetch
    - On cache hit + online: revalidate with ETag, emit fresh data if changed
    - On cache hit + offline: emit cached data only (regardless of TTL)
    - On cache miss + online: fetch from network, store in cache, emit
    - On cache miss + offline: emit `Result.failure` with offline message
    - Silently swallow network errors when cached data was already served
    - _Requirements: 1.2, 1.4, 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.4, 3.5, 4.1, 4.3, 5.1, 5.2, 5.3, 5.5_

  - [x] 6.2 Refactor `HennaArtistRepositoryImpl.getArtistById()` with caching
    - Use `CacheKeys.hennaArtistDetail(id)` as cache key with `DETAIL_TTL_MS`
    - Apply same cache-first-then-network pattern as list endpoint
    - _Requirements: 1.4, 2.1, 2.2, 2.3, 3.2, 10.2_

  - [x] 6.3 Refactor `HennaDesignRepositoryImpl` to use `LocalCacheManager`
    - Add cache dependencies and refactor `getHennaDesigns()` to `Flow<Result<List<HennaDesign>>>`
    - Use `CacheKeys.HENNA_DESIGNS_LIST` with `LIST_TTL_MS`
    - Refactor `getDesignById()` with `CacheKeys.hennaDesignDetail(id)` and `DETAIL_TTL_MS`
    - Apply same cache-first-then-network pattern
    - _Requirements: 1.4, 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 10.1, 10.2_

  - [x] 6.4 Refactor `InvitationCardsRepositoryImpl` to use `LocalCacheManager`
    - Add cache dependencies and refactor `getInvitationCards()` to `Flow<Result<List<InvitationCard>>>`
    - Use `CacheKeys.INVITATION_CARDS_LIST` with `LIST_TTL_MS`
    - Refactor `getCardById()` with `CacheKeys.invitationCardDetail(id)` and `DETAIL_TTL_MS`
    - Apply same cache-first-then-network pattern
    - _Requirements: 1.4, 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 10.1, 10.2_

  - [x] 6.5 Refactor `BookingRepositoryImpl` to use `LocalCacheManager` for user bookings
    - Cache `getUserBookings()` result with `CacheKeys.userBookings(userId)` and `USER_DATA_TTL_MS`
    - Apply cache-first-then-network pattern
    - _Requirements: 1.4, 2.1, 2.2, 2.3, 3.3, 10.3_

  - [x] 6.6 Write property tests for repository caching behavior (Properties 4, 5)
    - **Property 4: Offline serves cached data regardless of TTL**
    - **Property 5: Network failure after cache served does not propagate error**
    - Mock `ConnectivityMonitor` and `ApiClient` to test offline and error scenarios
    - **Validates: Requirements 2.5, 4.1, 5.5**

  - [x] 6.7 Write unit tests for repository caching
    - Test cache hit emits cached data then fresh data on network success
    - Test cache miss + online fetches from network and stores in cache
    - Test cache miss + offline emits failure with offline message
    - Test 304 response resets TTL without second emission
    - Test JSON deserialization failure falls through to network fetch
    - **Validates: Requirements 2.1, 2.2, 2.3, 2.4, 4.3, 8.3**

- [x] 7. Checkpoint - Repository caching complete
  - Ensure all tests pass, ask the user if questions arise.

- [x] 8. Frontend cache invalidation on mutations
  - [x] 8.1 Add cache invalidation to `BookingRepositoryImpl` on booking creation
    - After successful `createBooking()`, call `cacheManager.removeByPrefix("user_${userId}_bookings")`
    - _Requirements: 6.1_

  - [x] 8.2 Add cache invalidation to `BookingRepositoryImpl` on booking cancellation
    - After successful `cancelBooking()`, call `cacheManager.removeByPrefix("user_${userId}_bookings")`
    - _Requirements: 6.2_

  - [x] 8.3 Add `clearAll()` call to logout flow
    - In the logout use case or auth repository, call `cacheManager.clearAll()` when user logs out
    - _Requirements: 6.4_

  - [x] 8.4 Write unit tests for cache invalidation
    - Test cache is invalidated after successful booking creation
    - Test cache is invalidated after successful booking cancellation
    - Test `clearAll()` is called during logout
    - **Validates: Requirements 6.1, 6.2, 6.4**

- [x] 9. Frontend offline banner and UI integration
  - [x] 9.1 Create `OfflineBanner` composable
    - Create `composeApp/src/commonMain/kotlin/org/occasi/project/presentation/components/OfflineBanner.kt`
    - Display "You're offline. Showing cached data." with cloud-off icon
    - Use `AnimatedVisibility` with slide-in/slide-out animation
    - Use `MaterialTheme.colorScheme.errorContainer` for background
    - _Requirements: 4.2_

  - [x] 9.2 Integrate `OfflineBanner` into main screens
    - Add `OfflineBanner` to `HennaArtistsScreen`, `HennaDesignsScreen`, `InvitationCardsScreen`, and booking history screen
    - Observe `ConnectivityMonitor.isOnline` state in ViewModels or screens
    - Banner dismisses when device transitions back to online
    - _Requirements: 4.2, 4.4_

  - [x] 9.3 Update ViewModels to collect `Flow<Result<T>>` from repositories
    - Update `HennaArtistsViewModel` to collect the Flow and handle multiple emissions (cached then fresh)
    - Update `HennaDesignsViewModel`, `InvitationCardsViewModel`, and booking ViewModels similarly
    - UI updates seamlessly when fresh data arrives without user interaction
    - _Requirements: 5.4_

  - [x] 9.4 Write unit tests for OfflineBanner and UI integration
    - Test banner is visible when `isOffline = true`
    - Test banner is hidden when `isOffline = false`
    - Test banner displays correct message text
    - **Validates: Requirements 4.2, 4.4**

- [x] 10. Frontend Koin DI wiring
  - [x] 10.1 Create cache Koin module and update `AppModule`
    - Add `DatabaseDriverFactory` as a platform-specific singleton
    - Add `LocalCacheManager` as a singleton depending on `DatabaseDriverFactory`
    - Update repository bindings to include `LocalCacheManager`, `ConnectivityMonitor`, and `Json` dependencies
    - _Requirements: 1.1, 1.2_

- [x] 11. Frontend background refresh on reconnection
  - [x] 11.1 Implement stale data refresh when device transitions from offline to online
    - Observe `ConnectivityMonitor.isOnline` transitions (false → true)
    - When transitioning to online, trigger background refresh for stale cached data that was served during offline period
    - _Requirements: 4.5_

  - [x] 11.2 Write property test for 304 TTL reset (Property 10)
    - **Property 10: 304 response resets TTL timestamp**
    - Generate stale cache entries, call `resetTtl()`, assert `isExpired()` returns false
    - **Validates: Requirements 8.3**

- [x] 12. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document
- Unit tests validate specific examples and edge cases
- Backend tasks (1.x) are independent of frontend tasks (3.x+) and can be developed in parallel
- The existing `ConnectivityMonitor` from the error-handling spec is reused — no new connectivity detection needed
