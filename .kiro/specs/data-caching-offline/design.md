# Design Document: Data Caching & Offline Support

## Overview

This design adds persistent data caching and offline support across both the Spring Boot backend and the KMP Compose frontend. The system operates in two layers:

1. **Backend**: Spring Cache (`@Cacheable`/`@CacheEvict`) on service methods reduces database load for repeated reads. A `ShallowEtagHeaderFilter` generates ETag headers on GET responses, enabling conditional requests (304 Not Modified) to save bandwidth.

2. **Frontend**: A SQLDelight-based local database replaces the volatile in-memory caches. Repositories adopt a cache-first-then-network strategy using Kotlin `Flow` — cached data is emitted immediately, then a background network fetch updates the cache and emits fresh data. When offline, stale cached data is served regardless of TTL, with a visible banner informing the user.

### Key Design Decisions

1. **SQLDelight over Room**: SQLDelight is the established KMP-native database library. It generates type-safe Kotlin APIs from `.sq` files in `commonMain`, with platform-specific drivers for Android (AndroidSqliteDriver) and iOS (NativeSqliteDriver). Room KMP support is still experimental.

2. **Single `CacheEntry` table with JSON payloads**: Rather than creating entity-specific tables (which would require schema migrations for every new entity), we store serialized JSON in a generic `CacheEntry` table keyed by a predictable string. This keeps the schema simple and the cache layer decoupled from domain models.

3. **Flow-based stale-while-revalidate**: Repositories return `Flow<Result<T>>` instead of `suspend fun Result<T>`. The first emission is cached data (if available), and a subsequent emission delivers fresh network data. This enables seamless UI updates without loading spinners.

4. **`ShallowEtagHeaderFilter` for ETag generation**: Spring's built-in filter computes an MD5 hash of the response body and sets the `ETag` header automatically. When the client sends `If-None-Match`, the filter short-circuits with 304 if the hash matches. This requires zero changes to controllers.

5. **Separate `CacheManager` (local) from Spring Cache**: The frontend `LocalCacheManager` wraps SQLDelight operations. The backend Spring Cache uses `ConcurrentMapCacheManager` (already in use). These are independent — the backend cache reduces DB hits, while the frontend cache provides offline support and instant UI.

6. **TTL configuration as constants**: TTL values are defined in a `CacheTtl` object in `commonMain`. Different entity types get different TTLs (1h for lists, 24h for details). This is simpler than a remote config approach and matches the requirements.

7. **Reuse existing `ConnectivityMonitor`**: The `expect class ConnectivityMonitor` from the error-handling spec already provides `StateFlow<Boolean>`. The caching layer observes this to decide whether to attempt network requests and whether to show the offline banner.

## Architecture

### Frontend Data Flow (Cache-First-Then-Network)

```mermaid
sequenceDiagram
    participant VM as ViewModel
    participant Repo as CachingRepository
    participant DB as SQLDelight (CacheEntry)
    participant Net as ApiClient
    participant CM as ConnectivityMonitor

    VM->>Repo: getData()
    Repo->>DB: query(cacheKey)
    
    alt Cache hit
        DB-->>Repo: CacheEntry (json, cachedAt, ttl)
        Repo-->>VM: emit Result.success(cachedData)
        Repo->>CM: isOnline?
        alt Online
            Repo->>Net: GET /endpoint (If-None-Match: etag)
            alt 200 OK
                Net-->>Repo: fresh data + new ETag
                Repo->>DB: insertOrReplace(cacheKey, freshJson, now, ttl)
                Repo-->>VM: emit Result.success(freshData)
            else 304 Not Modified
                Net-->>Repo: empty body
                Repo->>DB: resetTtl(cacheKey, now)
                Note over Repo,VM: No second emission (data unchanged)
            else Network error
                Note over Repo,VM: Silently swallowed (cached data already served)
            end
        else Offline
            Note over Repo,VM: No network attempt, show offline banner
        end
    else Cache miss
        Repo->>CM: isOnline?
        alt Online
            Repo->>Net: GET /endpoint
            Net-->>Repo: data + ETag
            Repo->>DB: insertOrReplace(cacheKey, json, now, ttl)
            Repo-->>VM: emit Result.success(data)
        else Offline
            Repo-->>VM: emit Result.failure("No internet connection...")
        end
    end
```

### Backend Caching Architecture

```mermaid
graph TD
    subgraph "Spring Boot Backend"
        A[Client Request] --> B[ShallowEtagHeaderFilter]
        B --> C{If-None-Match matches?}
        C -->|Yes| D[304 Not Modified]
        C -->|No| E[Controller]
        E --> F[Service Layer]
        F --> G{@Cacheable hit?}
        G -->|Yes| H[Return from ConcurrentMap]
        G -->|No| I[JPA Repository / H2 DB]
        I --> J[Store in Spring Cache]
        J --> K[Return Response]
        H --> K
        K --> B
        B --> L[Set ETag header on response]
        L --> M[Client Response]
    end

    subgraph "Cache Eviction"
        N[POST/PUT/DELETE] --> O[Controller]
        O --> P[Service with @CacheEvict]
        P --> Q[Evict relevant cache names]
    end
```

### Frontend Offline Mode Flow

```mermaid
stateDiagram-v2
    [*] --> Online
    Online --> Offline: ConnectivityMonitor emits false
    Offline --> Online: ConnectivityMonitor emits true

    state Online {
        [*] --> CacheCheck
        CacheCheck --> CacheHit: data exists
        CacheCheck --> CacheMiss: no data
        CacheHit --> EmitCached
        EmitCached --> BackgroundFetch
        BackgroundFetch --> EmitFresh: success
        BackgroundFetch --> Silent: failure (cached already shown)
        CacheMiss --> NetworkFetch
        NetworkFetch --> StoreAndEmit
    }

    state Offline {
        [*] --> OfflineCacheCheck
        OfflineCacheCheck --> ServeCached: data exists (ignore TTL)
        OfflineCacheCheck --> ShowError: no data
        ServeCached --> ShowBanner
    }
```

## Components and Interfaces

### Backend Components

#### 1. Spring Cache Configuration (New)

```kotlin
// config/CacheConfig.kt
@Configuration
@EnableCaching
class CacheConfig {

    @Bean
    fun cacheManager(): CacheManager = ConcurrentMapCacheManager(
        "hennaArtists",
        "hennaDesigns",
        "invitationCards",
        "artistDetail",
        "designDetail",
        "cardDetail",
        "userBookings"
    )
}
```

#### 2. ShallowEtagHeaderFilter Registration (New)

```kotlin
// config/ETagConfig.kt
@Configuration
class ETagConfig {

    @Bean
    fun shallowEtagHeaderFilter(): FilterRegistrationBean<ShallowEtagHeaderFilter> {
        val filter = FilterRegistrationBean(ShallowEtagHeaderFilter())
        filter.addUrlPatterns("/henna-artists/*", "/henna-designs/*", "/invitation-cards/*")
        filter.setName("etagFilter")
        return filter
    }
}
```

Spring's `ShallowEtagHeaderFilter` computes an MD5 hash of the response body, sets the `ETag` header, and handles `If-None-Match` conditional requests automatically (returning 304 when the hash matches).

#### 3. Service Layer Cache Annotations (Updated)

```kotlin
// service/HennaArtistService.kt (updated)
@Service
class HennaArtistService(
    private val repository: HennaArtistRepository,
    private val artistPricingRepository: ArtistPricingRepository
) {

    @Cacheable("hennaArtists")
    fun getAllHennaArtists(): List<HennaArtist> = repository.findAll()

    @Cacheable("artistDetail", key = "#id")
    fun getArtistById(id: Long): HennaArtist? = repository.findById(id).orElse(null)

    @CacheEvict(value = ["hennaArtists", "artistDetail"], allEntries = true)
    fun registerArtist(request: ArtistRegistrationRequest): HennaArtist { ... }
}
```

Similar annotations applied to `HennaDesignService` and `InvitationCardService`.

#### 4. Last-Modified Header Support (New)

For list endpoints, the controller sets a `Last-Modified` header based on the most recently updated record:

```kotlin
// controller/HennaArtistController.kt (updated)
@GetMapping
fun getAllHennaArtists(
    @RequestParam complexity: String?,
    request: HttpServletRequest
): ResponseEntity<Any> {
    if (complexity != null) { ... }
    
    val artists = service.getAllHennaArtists()
    val lastModified = artists.maxOfOrNull { it.updatedAt }
    
    // Check If-Modified-Since
    val ifModifiedSince = request.getDateHeader("If-Modified-Since")
    if (lastModified != null && ifModifiedSince > 0 && lastModified.toEpochMilli() <= ifModifiedSince) {
        return ResponseEntity.status(HttpStatus.NOT_MODIFIED).build()
    }
    
    return ResponseEntity.ok()
        .lastModified(lastModified?.toEpochMilli() ?: System.currentTimeMillis())
        .body(artists)
}
```

### Frontend Components

#### 5. SQLDelight Database Schema (New)

```sql
-- commonMain/sqldelight/org/occasi/project/cache/OccasiCache.sq

CREATE TABLE CacheEntry (
    cache_key TEXT NOT NULL PRIMARY KEY,
    json_data TEXT NOT NULL,
    cached_at INTEGER NOT NULL,
    ttl_millis INTEGER NOT NULL,
    etag TEXT
);

insertOrReplace:
INSERT OR REPLACE INTO CacheEntry (cache_key, json_data, cached_at, ttl_millis, etag)
VALUES (?, ?, ?, ?, ?);

selectByKey:
SELECT * FROM CacheEntry WHERE cache_key = ?;

deleteByKey:
DELETE FROM CacheEntry WHERE cache_key = ?;

deleteByPrefix:
DELETE FROM CacheEntry WHERE cache_key LIKE ? || '%';

deleteAll:
DELETE FROM CacheEntry;

updateTimestamp:
UPDATE CacheEntry SET cached_at = ? WHERE cache_key = ?;
```

#### 6. SQLDelight Database Driver (expect/actual)

```kotlin
// commonMain - data/cache/DatabaseDriverFactory.kt
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}

// androidMain
actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(OccasiCache.Schema, context, "occasi_cache.db")
}

// iosMain
actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(OccasiCache.Schema, "occasi_cache.db")
}
```

#### 7. LocalCacheManager (New)

```kotlin
// commonMain - data/cache/LocalCacheManager.kt
class LocalCacheManager(driverFactory: DatabaseDriverFactory) {

    private val database = OccasiCache(driverFactory.createDriver())
    private val queries = database.occasiCacheQueries

    fun get(key: String): CacheEntry? =
        queries.selectByKey(key).executeAsOneOrNull()

    fun put(key: String, jsonData: String, ttlMillis: Long, etag: String? = null) {
        queries.insertOrReplace(
            cache_key = key,
            json_data = jsonData,
            cached_at = Clock.System.now().toEpochMilliseconds(),
            ttl_millis = ttlMillis,
            etag = etag
        )
    }

    fun resetTtl(key: String) {
        queries.updateTimestamp(
            cached_at = Clock.System.now().toEpochMilliseconds(),
            cache_key = key
        )
    }

    fun remove(key: String) = queries.deleteByKey(key)

    fun removeByPrefix(prefix: String) = queries.deleteByPrefix(prefix)

    fun clearAll() = queries.deleteAll()

    fun isExpired(entry: CacheEntry): Boolean {
        val age = Clock.System.now().toEpochMilliseconds() - entry.cached_at
        return age > entry.ttl_millis
    }
}
```

#### 8. CacheTtl Constants (New)

```kotlin
// commonMain - data/cache/CacheTtl.kt
object CacheTtl {
    const val LIST_TTL_MS = 3_600_000L        // 1 hour
    const val DETAIL_TTL_MS = 86_400_000L     // 24 hours
    const val USER_DATA_TTL_MS = 3_600_000L   // 1 hour
}
```

#### 9. CacheKeys Utility (New)

```kotlin
// commonMain - data/cache/CacheKeys.kt
object CacheKeys {
    // List keys
    const val HENNA_ARTISTS_LIST = "henna_artists_list"
    const val HENNA_DESIGNS_LIST = "henna_designs_list"
    const val INVITATION_CARDS_LIST = "invitation_cards_list"

    // Detail keys
    fun hennaArtistDetail(id: Long) = "henna_artist_detail_$id"
    fun hennaDesignDetail(id: Long) = "henna_design_detail_$id"
    fun invitationCardDetail(id: Long) = "invitation_card_detail_$id"

    // User-specific keys
    fun userBookings(userId: Long) = "user_${userId}_bookings"

    // Prefixes for bulk invalidation
    const val HENNA_ARTIST_PREFIX = "henna_artist"
    const val HENNA_DESIGN_PREFIX = "henna_design"
    const val INVITATION_CARD_PREFIX = "invitation_card"
    const val USER_PREFIX = "user_"
}
```

#### 10. Updated Repository Pattern (CachingRepository)

The existing repositories are refactored to use `LocalCacheManager`. Example for `HennaArtistRepositoryImpl`:

```kotlin
// commonMain - data/repository/HennaArtistRepositoryImpl.kt (updated)
class HennaArtistRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager,
    private val json: Json
) : HennaArtistRepository {

    override fun getHennaArtists(): Flow<Result<List<HennaArtist>>> = flow {
        // 1. Check cache
        val cacheEntry = cacheManager.get(CacheKeys.HENNA_ARTISTS_LIST)
        if (cacheEntry != null) {
            val cached = json.decodeFromString<List<HennaArtistDto>>(cacheEntry.json_data)
            emit(Result.success(cached.toDomain()))

            // 2. If offline, stop here
            if (!connectivityMonitor.isOnline.value) return@flow

            // 3. Background revalidation
            try {
                val freshDtos: List<HennaArtistDto> = apiClient.getWithEtag(
                    endpoint = "henna-artists",
                    etag = cacheEntry.etag
                )
                // null means 304 Not Modified
                if (freshDtos != null) {
                    val freshJson = json.encodeToString(freshDtos)
                    cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, freshJson, CacheTtl.LIST_TTL_MS)
                    emit(Result.success(freshDtos.toDomain()))
                } else {
                    cacheManager.resetTtl(CacheKeys.HENNA_ARTISTS_LIST)
                }
            } catch (_: Exception) {
                // Silently swallow — cached data already served
            }
        } else {
            // Cache miss
            if (!connectivityMonitor.isOnline.value) {
                emit(Result.failure(Exception("No internet connection. Please check your network settings.")))
                return@flow
            }
            try {
                val dtos: List<HennaArtistDto> = apiClient.get("henna-artists")
                val jsonStr = json.encodeToString(dtos)
                cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, jsonStr, CacheTtl.LIST_TTL_MS)
                emit(Result.success(dtos.toDomain()))
            } catch (e: ApiException) {
                CrashlyticsReporter.logException(e)
                emit(Result.failure(Exception(ErrorMapper.mapCode(e.errorCode))))
            } catch (e: Exception) {
                CrashlyticsReporter.logException(e)
                emit(Result.failure(Exception(ErrorMapper.mapException(e))))
            }
        }
    }
}
```

#### 11. ApiClient ETag Support (Updated)

```kotlin
// commonMain - data/remote/ApiClient.kt (new method)
suspend inline fun <reified T> getWithEtag(endpoint: String, etag: String?): T? {
    val response = client.get("$BASE_URL/$endpoint") {
        etag?.let { header("If-None-Match", it) }
    }
    if (response.status == HttpStatusCode.NotModified) return null
    checkResponse(response)
    return response.body()
}

// Also extract ETag from response headers for storage
suspend inline fun <reified T> getWithEtagResponse(endpoint: String, etag: String?): Pair<T?, String?> {
    val response = client.get("$BASE_URL/$endpoint") {
        etag?.let { header("If-None-Match", it) }
    }
    if (response.status == HttpStatusCode.NotModified) return null to etag
    checkResponse(response)
    val newEtag = response.headers["ETag"]
    return response.body<T>() to newEtag
}
```

#### 12. OfflineBanner Composable (New)

```kotlin
// commonMain - presentation/components/OfflineBanner.kt
@Composable
fun OfflineBanner(isOffline: Boolean) {
    AnimatedVisibility(
        visible = isOffline,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.errorContainer,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.CloudOff,
                    contentDescription = "Offline",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "You're offline. Showing cached data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
```

#### 13. Cache Invalidation on Mutations

```kotlin
// In BookingRepositoryImpl
override suspend fun createBooking(...): Result<Booking> {
    val result = // ... existing booking creation logic
    if (result.isSuccess) {
        // Invalidate user bookings cache
        cacheManager.removeByPrefix("user_${userId}_bookings")
    }
    return result
}

override suspend fun cancelBooking(...): Result<Unit> {
    val result = // ... existing cancellation logic
    if (result.isSuccess) {
        cacheManager.removeByPrefix("user_${userId}_bookings")
    }
    return result
}
```

#### 14. Koin DI Updates

```kotlin
// AppModule.kt additions
val cacheModule = module {
    // Database driver (platform-specific)
    singleOf(::DatabaseDriverFactory)
    
    // Cache manager
    single { LocalCacheManager(get()) }
}
```

## Data Models

### Backend

No new database entities. The backend changes are purely at the caching/HTTP layer:

- **Spring Cache names**: `hennaArtists`, `hennaDesigns`, `invitationCards`, `artistDetail`, `designDetail`, `cardDetail`, `userBookings`
- **ETag**: Generated automatically by `ShallowEtagHeaderFilter` (MD5 of response body)
- **Last-Modified**: Derived from `updatedAt` field on existing JPA entities

### Frontend

#### CacheEntry Table (SQLDelight)

| Column | Type | Description |
|--------|------|-------------|
| `cache_key` | TEXT (PK) | Unique identifier following the key strategy (e.g., `henna_artists_list`, `henna_artist_detail_42`) |
| `json_data` | TEXT | Serialized JSON payload of the API response |
| `cached_at` | INTEGER | Unix timestamp in milliseconds when the entry was stored/refreshed |
| `ttl_millis` | INTEGER | Time-to-live in milliseconds for this entry |
| `etag` | TEXT (nullable) | ETag value from the server response for conditional requests |

#### Cache Key Format

| Data Type | Key Pattern | Example | TTL |
|-----------|-------------|---------|-----|
| Artist list | `henna_artists_list` | `henna_artists_list` | 1 hour |
| Design list | `henna_designs_list` | `henna_designs_list` | 1 hour |
| Card list | `invitation_cards_list` | `invitation_cards_list` | 1 hour |
| Artist detail | `henna_artist_detail_{id}` | `henna_artist_detail_42` | 24 hours |
| Design detail | `henna_design_detail_{id}` | `henna_design_detail_7` | 24 hours |
| Card detail | `invitation_card_detail_{id}` | `invitation_card_detail_15` | 24 hours |
| User bookings | `user_{userId}_bookings` | `user_5_bookings` | 1 hour |

#### Dependency Additions

**Frontend (`Occasi/gradle/libs.versions.toml`)**:
```toml
[versions]
sqldelight = "2.0.2"

[libraries]
sqldelight-runtime = { module = "app.cash.sqldelight:runtime", version.ref = "sqldelight" }
sqldelight-coroutines = { module = "app.cash.sqldelight:coroutines-extensions", version.ref = "sqldelight" }
sqldelight-android-driver = { module = "app.cash.sqldelight:android-driver", version.ref = "sqldelight" }
sqldelight-native-driver = { module = "app.cash.sqldelight:native-driver", version.ref = "sqldelight" }

[plugins]
sqldelight = { id = "app.cash.sqldelight", version.ref = "sqldelight" }
```

**Backend (`application/build.gradle.kts`)**: No new dependencies — Spring Cache is part of `spring-boot-starter`.



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Cache entry storage round-trip

*For any* valid cache key (non-empty string), JSON payload (non-empty string), timestamp (positive Long), TTL (positive Long), and optional ETag string, storing a cache entry via `LocalCacheManager.put()` and then retrieving it via `LocalCacheManager.get()` SHALL return a `CacheEntry` with all fields equal to the original values.

**Validates: Requirements 1.3, 9.3**

### Property 2: Insert-or-replace overwrites previous entry

*For any* cache key and two distinct JSON payloads, storing the first payload and then storing the second payload with the same key SHALL result in `LocalCacheManager.get()` returning only the second payload. The cache SHALL contain exactly one entry for that key.

**Validates: Requirements 9.2**

### Property 3: TTL expiration correctness

*For any* cache entry with a given `cached_at` timestamp and `ttl_millis` value, `LocalCacheManager.isExpired()` SHALL return `true` if and only if the current time minus `cached_at` exceeds `ttl_millis`.

**Validates: Requirements 3.4**

### Property 4: Offline serves cached data regardless of TTL

*For any* cached data (with any age and TTL combination, including expired entries), when the device is offline, the Cache_Repository SHALL emit the cached data as a successful result without attempting a network request.

**Validates: Requirements 4.1**

### Property 5: Network failure after cache served does not propagate error

*For any* network error type (timeout, connection refused, server error) that occurs during background revalidation after cached data has already been emitted, the Cache_Repository SHALL NOT emit a failure result. The Flow SHALL complete with only the initial cached data emission.

**Validates: Requirements 2.5, 5.5**

### Property 6: Cache invalidation removes entry

*For any* cache key with a stored entry, calling `LocalCacheManager.remove(key)` SHALL result in `LocalCacheManager.get(key)` returning `null`.

**Validates: Requirements 6.1, 6.2, 6.3, 9.4**

### Property 7: Clear all removes all entries

*For any* set of 1 to N stored cache entries (with distinct keys), calling `LocalCacheManager.clearAll()` SHALL result in `LocalCacheManager.get(key)` returning `null` for every previously stored key.

**Validates: Requirements 6.4, 9.5**

### Property 8: Prefix deletion removes only matching entries

*For any* set of cache entries where some keys start with a given prefix and others do not, calling `LocalCacheManager.removeByPrefix(prefix)` SHALL remove all entries whose key starts with the prefix AND SHALL retain all entries whose key does not start with the prefix.

**Validates: Requirements 9.6, 10.4**

### Property 9: Cache key format generation

*For any* positive Long ID, `CacheKeys.hennaArtistDetail(id)` SHALL produce a string matching the pattern `henna_artist_detail_{id}`, `CacheKeys.hennaDesignDetail(id)` SHALL match `henna_design_detail_{id}`, `CacheKeys.invitationCardDetail(id)` SHALL match `invitation_card_detail_{id}`, and `CacheKeys.userBookings(id)` SHALL match `user_{id}_bookings`.

**Validates: Requirements 10.2, 10.3**

### Property 10: 304 response resets TTL timestamp

*For any* stale cache entry (where age > TTL), when a conditional request returns HTTP 304 Not Modified, calling `LocalCacheManager.resetTtl(key)` SHALL update the `cached_at` field to the current time, making `isExpired()` return `false` for that entry.

**Validates: Requirements 8.3**

### Property 11: ETag conditional request returns 304 for unchanged data

*For any* GET request to a list endpoint, if the response body has not changed since the last request, sending the previously received ETag in the `If-None-Match` header SHALL result in an HTTP 304 Not Modified response with an empty body.

**Validates: Requirements 8.2**

### Property 12: If-Modified-Since returns 304 when no records changed

*For any* list endpoint where the most recently updated record has an `updatedAt` timestamp T, sending a request with `If-Modified-Since` header set to a value >= T SHALL result in an HTTP 304 Not Modified response.

**Validates: Requirements 8.5**

## Error Handling

### Frontend Cache Error Handling

The caching layer adds error handling at multiple points:

1. **SQLDelight database errors**: If the local database is corrupted or inaccessible, the `LocalCacheManager` catches exceptions and falls through to network-only mode. A `CrashlyticsReporter.logException()` call records the issue.

2. **JSON deserialization errors**: If cached JSON cannot be deserialized (e.g., schema changed between app versions), the cache entry is treated as a miss. The invalid entry is deleted, and a fresh network fetch is attempted.

3. **Cache-first-then-network error flow**:
   - Cache hit + network success → emit cached, then emit fresh (no error)
   - Cache hit + network failure → emit cached only (error swallowed)
   - Cache miss + online + network success → emit fresh (no error)
   - Cache miss + online + network failure → emit `Result.failure` with mapped error message
   - Cache miss + offline → emit `Result.failure("No internet connection...")` 
   - Cache hit + offline → emit cached data (regardless of TTL)

4. **Stale data handling**: Stale data is never treated as an error. It's served immediately with a background refresh. Only if the user has never loaded the data AND is offline does an error surface.

### Backend Cache Error Handling

1. **Spring Cache failures**: If `ConcurrentMapCacheManager` throws (unlikely for in-memory), the `@Cacheable` annotation's default behavior is to proceed without caching (fail-open). The request still hits the database.

2. **ETag filter errors**: `ShallowEtagHeaderFilter` is a servlet filter. If it fails to compute the MD5 hash, the response is served without an ETag header (degraded but functional).

3. **Last-Modified header**: If no records exist (empty list), the `Last-Modified` header is set to the current time. If `updatedAt` is null on entities, it falls back to creation time.

### Error State Transitions

| State | Cached Data | Online | Behavior |
|-------|-------------|--------|----------|
| Normal | Fresh | Yes | Serve cache, background refresh |
| Stale | Stale | Yes | Serve stale, background refresh, emit fresh |
| Offline with cache | Any | No | Serve cache, show offline banner |
| Offline no cache | None | No | Show error: "No internet connection..." |
| Cache miss online | None | Yes | Loading state → fetch → serve |
| Cache corrupted | Invalid | Yes | Delete entry, fetch fresh |
| Cache corrupted | Invalid | No | Show error: "No internet connection..." |

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` module for the backend (JVM). For the frontend KMP common tests, Kotest property testing is also used since it supports Kotlin Multiplatform.

Each property test runs a minimum of 100 iterations with randomly generated inputs.

Each test is tagged with a comment referencing the design property:
```
// Feature: data-caching-offline, Property {N}: {property_text}
```

**Property tests to implement (one test per property):**

1. **Cache entry storage round-trip** (Property 1): Generate random cache keys (`Arb.string(1..100)`), random JSON payloads (valid JSON strings), random timestamps (`Arb.long(1..Long.MAX_VALUE/2)`), random TTL values (`Arb.long(1..86_400_000)`), and optional ETag strings. Store via `put()`, retrieve via `get()`, assert all fields match.

2. **Insert-or-replace overwrites** (Property 2): Generate a random key and two distinct JSON payloads. Store the first, then store the second with the same key. Retrieve and assert the payload equals the second value. Verify only one entry exists for that key.

3. **TTL expiration correctness** (Property 3): Generate random `cached_at` and `ttl_millis` values. Compute expected expiration based on a fixed "current time". Assert `isExpired()` returns true when age > TTL and false otherwise. Use a testable clock/time provider.

4. **Offline serves cached data regardless of TTL** (Property 4): Generate random cache entries with various ages (some fresh, some expired). Set connectivity to offline. Call the repository method and assert the first emission is the cached data (no network call made).

5. **Network failure after cache served** (Property 5): Generate random cached data and random exception types. Configure mock API to throw the generated exception. Assert the Flow emits exactly one value (the cached data) and completes without error.

6. **Cache invalidation removes entry** (Property 6): Generate random keys and payloads. Store entries, then remove by key. Assert `get()` returns null for removed keys.

7. **Clear all removes all entries** (Property 7): Generate a random list of 1-20 cache entries with distinct keys. Store all, call `clearAll()`, then assert `get()` returns null for every key.

8. **Prefix deletion** (Property 8): Generate entries with keys that share a prefix and entries that don't. Call `removeByPrefix()`. Assert matching entries are gone and non-matching entries remain.

9. **Cache key format generation** (Property 9): Generate random positive Long IDs. Assert each `CacheKeys` function produces a string matching the expected pattern using regex validation.

10. **304 resets TTL** (Property 10): Generate stale cache entries (age > TTL). Call `resetTtl()`. Assert `isExpired()` now returns false.

11. **ETag conditional request 304** (Property 11): Make a GET request to a list endpoint, capture the ETag. Make the same request with `If-None-Match`. Assert 304 status and empty body. (Backend integration test with MockMvc.)

12. **If-Modified-Since 304** (Property 12): Insert records with known `updatedAt` timestamps. Send GET with `If-Modified-Since` >= max(updatedAt). Assert 304. Send with timestamp < max(updatedAt). Assert 200.

### Unit Testing

Unit tests complement property tests for specific examples, edge cases, and integration points:

**Frontend:**
- `CacheTtl` constants have correct values (1h = 3,600,000ms, 24h = 86,400,000ms)
- `CacheKeys` list constants match expected strings (`henna_artists_list`, etc.)
- Repository emits loading state then cached data on cache hit
- Repository emits loading state then network data on cache miss (online)
- Repository emits failure with offline message on cache miss (offline)
- `OfflineBanner` is visible when `isOffline = true`
- `OfflineBanner` is hidden when `isOffline = false`
- `OfflineBanner` displays correct message text
- Cache invalidation is triggered after successful booking creation
- Cache invalidation is triggered after successful booking cancellation
- `clearAll()` is called during logout flow
- JSON deserialization failure on corrupted cache entry falls through to network
- `DatabaseDriverFactory` creates correct driver per platform

**Backend:**
- `@Cacheable` on `getAllHennaArtists()` caches result (verify with 2 calls, 1 DB hit)
- `@CacheEvict` on `registerArtist()` clears artist caches
- `ShallowEtagHeaderFilter` is registered for correct URL patterns
- ETag header is present on GET `/henna-artists` response
- ETag header is present on GET `/henna-designs` response
- ETag header is present on GET `/invitation-cards` response
- `Last-Modified` header is present on list endpoint responses
- `CacheConfig` bean creates `ConcurrentMapCacheManager` with correct cache names
- 304 response has empty body
- Non-matching ETag returns 200 with full body

### Integration Testing

- Full flow: store cache entry → restart database driver → retrieve entry (persistence test)
- Full flow: cache miss → network fetch → cache populated → second request served from cache
- Full flow: online → go offline → serve stale cache → go online → background refresh
- Backend: GET → capture ETag → modify data → GET with old ETag → 200 (data changed)
- Backend: Spring Cache eviction on POST/PUT triggers fresh data on next GET
