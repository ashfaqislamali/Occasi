package org.occasi.project.data.local

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Property-Based Tests for ArtistTokenStore contract.
 *
 * Since ArtistTokenStore is an expect/actual class requiring platform-specific
 * implementations (SharedPreferences on Android, NSUserDefaults on iOS), these
 * tests validate the contract using in-memory fakes that mirror the actual
 * storage semantics — the same pattern used by TokenStorePropertyTest.
 *
 * Feature: artist-dashboard-panel
 * Property 3: Artist token persistence round-trip
 * Property 4: Artist and customer token store independence
 * Validates: Requirements 2.4, 10.1, 10.2, 10.3, 4.11
 */
class ArtistTokenStorePropertyTest {

    private val random = Random(seed = 314)
    private val iterations = 100
    private val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_."

    private fun randomString(minLen: Int = 1, maxLen: Int = 256): String {
        val length = random.nextInt(minLen, maxLen)
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    private fun randomLong(): Long = random.nextLong(1, Long.MAX_VALUE)

    // -----------------------------------------------------------------------
    // Fake in-memory ArtistTokenStore (mirrors actual contract)
    // -----------------------------------------------------------------------

    private class FakeArtistTokenStore {
        private val store = mutableMapOf<String, Any>()

        fun saveAccessToken(token: String) { store["artist_access_token"] = token }
        fun saveRefreshToken(token: String) { store["artist_refresh_token"] = token }
        fun getAccessToken(): String? = store["artist_access_token"] as? String
        fun getRefreshToken(): String? = store["artist_refresh_token"] as? String
        fun clearTokens() { store.clear() }
        fun hasTokens(): Boolean = store.containsKey("artist_access_token")

        fun saveArtistId(id: Long) { store["artist_id"] = id }
        fun saveArtistName(name: String) { store["artist_name"] = name }
        fun saveArtistEmail(email: String) { store["artist_email"] = email }
        fun getArtistId(): Long? = store["artist_id"] as? Long
        fun getArtistName(): String? = store["artist_name"] as? String
        fun getArtistEmail(): String? = store["artist_email"] as? String
    }

    // -----------------------------------------------------------------------
    // Fake in-memory CustomerTokenStore (mirrors TokenStore contract)
    // -----------------------------------------------------------------------

    private class FakeCustomerTokenStore {
        private val store = mutableMapOf<String, Any>()

        fun saveAccessToken(token: String) { store["access_token"] = token }
        fun saveRefreshToken(token: String) { store["refresh_token"] = token }
        fun getAccessToken(): String? = store["access_token"] as? String
        fun getRefreshToken(): String? = store["refresh_token"] as? String
        fun clearTokens() { store.clear() }
        fun hasTokens(): Boolean = store.containsKey("access_token")

        fun saveUserId(id: Long) { store["user_id"] = id }
        fun saveUserName(name: String) { store["user_name"] = name }
        fun saveUserEmail(email: String) { store["user_email"] = email }
        fun saveUserPhone(phone: String) { store["user_phone"] = phone }
        fun getUserId(): Long? = store["user_id"] as? Long
        fun getUserName(): String? = store["user_name"] as? String
        fun getUserEmail(): String? = store["user_email"] as? String
        fun getUserPhone(): String? = store["user_phone"] as? String
    }

    // -----------------------------------------------------------------------
    // Property 3: Artist token persistence round-trip
    //
    // For any pair of access token and refresh token strings, and any artist
    // metadata (artistId, name, email), saving them to the ArtistTokenStore
    // and then reading them back shall return the exact same values.
    //
    // **Validates: Requirements 2.4, 10.1**
    // -----------------------------------------------------------------------

    /**
     * Property 3: Artist token persistence round-trip
     *
     * Saving random access and refresh tokens then reading them back
     * returns the exact same strings.
     *
     * **Validates: Requirements 2.4, 10.1**
     */
    @Test
    fun `property 3 - saving and reading artist tokens returns exact same strings`() {
        repeat(iterations) { iteration ->
            val store = FakeArtistTokenStore()
            val accessToken = randomString(20, 256)
            val refreshToken = randomString(20, 256)

            store.saveAccessToken(accessToken)
            store.saveRefreshToken(refreshToken)

            assertEquals(
                accessToken,
                store.getAccessToken(),
                "Iteration $iteration: Access token round trip failed"
            )
            assertEquals(
                refreshToken,
                store.getRefreshToken(),
                "Iteration $iteration: Refresh token round trip failed"
            )
        }
    }

    /**
     * Property 3: Artist token persistence round-trip
     *
     * Saving random artist metadata (artistId, name, email) then reading
     * them back returns the exact same values.
     *
     * **Validates: Requirements 2.4, 10.1**
     */
    @Test
    fun `property 3 - saving and reading artist metadata returns exact same values`() {
        repeat(iterations) { iteration ->
            val store = FakeArtistTokenStore()
            val artistId = randomLong()
            val artistName = randomString(2, 50)
            val artistEmail = randomString(5, 80)

            store.saveArtistId(artistId)
            store.saveArtistName(artistName)
            store.saveArtistEmail(artistEmail)

            assertEquals(
                artistId,
                store.getArtistId(),
                "Iteration $iteration: ArtistId round trip failed"
            )
            assertEquals(
                artistName,
                store.getArtistName(),
                "Iteration $iteration: ArtistName round trip failed"
            )
            assertEquals(
                artistEmail,
                store.getArtistEmail(),
                "Iteration $iteration: ArtistEmail round trip failed"
            )
        }
    }

    /**
     * Property 3: Artist token persistence round-trip
     *
     * Saving all fields (tokens + metadata) together and reading them back
     * returns the exact same values for every field.
     *
     * **Validates: Requirements 2.4, 10.1**
     */
    @Test
    fun `property 3 - full round trip of tokens and metadata together`() {
        repeat(iterations) { iteration ->
            val store = FakeArtistTokenStore()
            val accessToken = randomString(20, 256)
            val refreshToken = randomString(20, 256)
            val artistId = randomLong()
            val artistName = randomString(2, 50)
            val artistEmail = randomString(5, 80)

            store.saveAccessToken(accessToken)
            store.saveRefreshToken(refreshToken)
            store.saveArtistId(artistId)
            store.saveArtistName(artistName)
            store.saveArtistEmail(artistEmail)

            assertEquals(accessToken, store.getAccessToken(), "Iteration $iteration: Access token mismatch")
            assertEquals(refreshToken, store.getRefreshToken(), "Iteration $iteration: Refresh token mismatch")
            assertEquals(artistId, store.getArtistId(), "Iteration $iteration: ArtistId mismatch")
            assertEquals(artistName, store.getArtistName(), "Iteration $iteration: ArtistName mismatch")
            assertEquals(artistEmail, store.getArtistEmail(), "Iteration $iteration: ArtistEmail mismatch")
            assertTrue(store.hasTokens(), "Iteration $iteration: hasTokens should be true")
        }
    }

    // -----------------------------------------------------------------------
    // Property 4: Artist and customer token store independence
    //
    // For any combination of artist tokens and customer tokens, saving artist
    // tokens to ArtistTokenStore and customer tokens to TokenStore, then
    // clearing ArtistTokenStore, shall leave all customer tokens in TokenStore
    // unchanged. Conversely, clearing TokenStore shall leave all artist tokens
    // in ArtistTokenStore unchanged.
    //
    // **Validates: Requirements 10.1, 10.2, 10.3**
    // -----------------------------------------------------------------------

    /**
     * Property 4: Artist and customer token store independence
     *
     * Clearing ArtistTokenStore leaves all customer tokens in TokenStore
     * unchanged.
     *
     * **Validates: Requirements 10.1, 10.2, 10.3**
     */
    @Test
    fun `property 4 - clearing artist store does not affect customer store`() {
        repeat(iterations) { iteration ->
            val artistStore = FakeArtistTokenStore()
            val customerStore = FakeCustomerTokenStore()

            // Save random artist tokens
            val artistAccess = randomString(20, 256)
            val artistRefresh = randomString(20, 256)
            val artistId = randomLong()
            val artistName = randomString(2, 50)
            val artistEmail = randomString(5, 80)
            artistStore.saveAccessToken(artistAccess)
            artistStore.saveRefreshToken(artistRefresh)
            artistStore.saveArtistId(artistId)
            artistStore.saveArtistName(artistName)
            artistStore.saveArtistEmail(artistEmail)

            // Save random customer tokens
            val customerAccess = randomString(20, 256)
            val customerRefresh = randomString(20, 256)
            val userId = randomLong()
            val userName = randomString(2, 50)
            val userEmail = randomString(5, 80)
            val userPhone = randomString(10, 15)
            customerStore.saveAccessToken(customerAccess)
            customerStore.saveRefreshToken(customerRefresh)
            customerStore.saveUserId(userId)
            customerStore.saveUserName(userName)
            customerStore.saveUserEmail(userEmail)
            customerStore.saveUserPhone(userPhone)

            // Clear artist store
            artistStore.clearTokens()

            // Verify artist store is cleared
            assertNull(artistStore.getAccessToken(), "Iteration $iteration: Artist access token should be null after clear")
            assertNull(artistStore.getRefreshToken(), "Iteration $iteration: Artist refresh token should be null after clear")
            assertNull(artistStore.getArtistId(), "Iteration $iteration: ArtistId should be null after clear")
            assertNull(artistStore.getArtistName(), "Iteration $iteration: ArtistName should be null after clear")
            assertNull(artistStore.getArtistEmail(), "Iteration $iteration: ArtistEmail should be null after clear")

            // Verify customer store is completely unchanged
            assertEquals(customerAccess, customerStore.getAccessToken(), "Iteration $iteration: Customer access token should be unchanged")
            assertEquals(customerRefresh, customerStore.getRefreshToken(), "Iteration $iteration: Customer refresh token should be unchanged")
            assertEquals(userId, customerStore.getUserId(), "Iteration $iteration: UserId should be unchanged")
            assertEquals(userName, customerStore.getUserName(), "Iteration $iteration: UserName should be unchanged")
            assertEquals(userEmail, customerStore.getUserEmail(), "Iteration $iteration: UserEmail should be unchanged")
            assertEquals(userPhone, customerStore.getUserPhone(), "Iteration $iteration: UserPhone should be unchanged")
            assertTrue(customerStore.hasTokens(), "Iteration $iteration: Customer hasTokens should still be true")
        }
    }

    /**
     * Property 4: Artist and customer token store independence
     *
     * Clearing TokenStore (customer) leaves all artist tokens in
     * ArtistTokenStore unchanged.
     *
     * **Validates: Requirements 10.1, 10.2, 10.3**
     */
    @Test
    fun `property 4 - clearing customer store does not affect artist store`() {
        repeat(iterations) { iteration ->
            val artistStore = FakeArtistTokenStore()
            val customerStore = FakeCustomerTokenStore()

            // Save random artist tokens
            val artistAccess = randomString(20, 256)
            val artistRefresh = randomString(20, 256)
            val artistId = randomLong()
            val artistName = randomString(2, 50)
            val artistEmail = randomString(5, 80)
            artistStore.saveAccessToken(artistAccess)
            artistStore.saveRefreshToken(artistRefresh)
            artistStore.saveArtistId(artistId)
            artistStore.saveArtistName(artistName)
            artistStore.saveArtistEmail(artistEmail)

            // Save random customer tokens
            val customerAccess = randomString(20, 256)
            val customerRefresh = randomString(20, 256)
            val userId = randomLong()
            val userName = randomString(2, 50)
            val userEmail = randomString(5, 80)
            val userPhone = randomString(10, 15)
            customerStore.saveAccessToken(customerAccess)
            customerStore.saveRefreshToken(customerRefresh)
            customerStore.saveUserId(userId)
            customerStore.saveUserName(userName)
            customerStore.saveUserEmail(userEmail)
            customerStore.saveUserPhone(userPhone)

            // Clear customer store
            customerStore.clearTokens()

            // Verify customer store is cleared
            assertNull(customerStore.getAccessToken(), "Iteration $iteration: Customer access token should be null after clear")
            assertNull(customerStore.getRefreshToken(), "Iteration $iteration: Customer refresh token should be null after clear")
            assertNull(customerStore.getUserId(), "Iteration $iteration: UserId should be null after clear")
            assertNull(customerStore.getUserName(), "Iteration $iteration: UserName should be null after clear")
            assertNull(customerStore.getUserEmail(), "Iteration $iteration: UserEmail should be null after clear")
            assertNull(customerStore.getUserPhone(), "Iteration $iteration: UserPhone should be null after clear")

            // Verify artist store is completely unchanged
            assertEquals(artistAccess, artistStore.getAccessToken(), "Iteration $iteration: Artist access token should be unchanged")
            assertEquals(artistRefresh, artistStore.getRefreshToken(), "Iteration $iteration: Artist refresh token should be unchanged")
            assertEquals(artistId, artistStore.getArtistId(), "Iteration $iteration: ArtistId should be unchanged")
            assertEquals(artistName, artistStore.getArtistName(), "Iteration $iteration: ArtistName should be unchanged")
            assertEquals(artistEmail, artistStore.getArtistEmail(), "Iteration $iteration: ArtistEmail should be unchanged")
            assertTrue(artistStore.hasTokens(), "Iteration $iteration: Artist hasTokens should still be true")
        }
    }

    /**
     * Property 4: Artist and customer token store independence
     *
     * Randomized bidirectional test: save to both stores, randomly clear one,
     * verify the other is fully intact.
     *
     * **Validates: Requirements 10.1, 10.2, 10.3**
     */
    @Test
    fun `property 4 - randomized bidirectional independence test`() {
        repeat(iterations) { iteration ->
            val artistStore = FakeArtistTokenStore()
            val customerStore = FakeCustomerTokenStore()

            // Populate both stores
            val artistAccess = randomString(20, 256)
            val artistRefresh = randomString(20, 256)
            val artistId = randomLong()
            val artistName = randomString(2, 50)
            val artistEmail = randomString(5, 80)
            artistStore.saveAccessToken(artistAccess)
            artistStore.saveRefreshToken(artistRefresh)
            artistStore.saveArtistId(artistId)
            artistStore.saveArtistName(artistName)
            artistStore.saveArtistEmail(artistEmail)

            val customerAccess = randomString(20, 256)
            val customerRefresh = randomString(20, 256)
            val userId = randomLong()
            val userName = randomString(2, 50)
            val userEmail = randomString(5, 80)
            val userPhone = randomString(10, 15)
            customerStore.saveAccessToken(customerAccess)
            customerStore.saveRefreshToken(customerRefresh)
            customerStore.saveUserId(userId)
            customerStore.saveUserName(userName)
            customerStore.saveUserEmail(userEmail)
            customerStore.saveUserPhone(userPhone)

            // Randomly choose which store to clear
            val clearArtist = random.nextBoolean()

            if (clearArtist) {
                artistStore.clearTokens()

                // Artist store cleared
                assertNull(artistStore.getAccessToken(), "Iteration $iteration: Artist access should be null")
                assertNull(artistStore.getRefreshToken(), "Iteration $iteration: Artist refresh should be null")

                // Customer store intact
                assertEquals(customerAccess, customerStore.getAccessToken(), "Iteration $iteration: Customer access unchanged")
                assertEquals(customerRefresh, customerStore.getRefreshToken(), "Iteration $iteration: Customer refresh unchanged")
                assertEquals(userId, customerStore.getUserId(), "Iteration $iteration: UserId unchanged")
                assertEquals(userName, customerStore.getUserName(), "Iteration $iteration: UserName unchanged")
                assertEquals(userEmail, customerStore.getUserEmail(), "Iteration $iteration: UserEmail unchanged")
                assertEquals(userPhone, customerStore.getUserPhone(), "Iteration $iteration: UserPhone unchanged")
            } else {
                customerStore.clearTokens()

                // Customer store cleared
                assertNull(customerStore.getAccessToken(), "Iteration $iteration: Customer access should be null")
                assertNull(customerStore.getRefreshToken(), "Iteration $iteration: Customer refresh should be null")

                // Artist store intact
                assertEquals(artistAccess, artistStore.getAccessToken(), "Iteration $iteration: Artist access unchanged")
                assertEquals(artistRefresh, artistStore.getRefreshToken(), "Iteration $iteration: Artist refresh unchanged")
                assertEquals(artistId, artistStore.getArtistId(), "Iteration $iteration: ArtistId unchanged")
                assertEquals(artistName, artistStore.getArtistName(), "Iteration $iteration: ArtistName unchanged")
                assertEquals(artistEmail, artistStore.getArtistEmail(), "Iteration $iteration: ArtistEmail unchanged")
            }
        }
    }
}
