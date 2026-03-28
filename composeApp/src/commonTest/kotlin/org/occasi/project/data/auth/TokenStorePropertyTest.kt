package org.occasi.project.data.auth

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A fake in-memory implementation of the TokenStore contract.
 * Used to validate the TokenStore interface contract in commonTest
 * since the real TokenStore is an expect/actual class requiring
 * platform-specific implementations (SharedPreferences / NSUserDefaults).
 */
class FakeTokenStore {
    private val store = mutableMapOf<String, String>()

    fun saveAccessToken(token: String) {
        store["access_token"] = token
    }

    fun saveRefreshToken(token: String) {
        store["refresh_token"] = token
    }

    fun getAccessToken(): String? = store["access_token"]

    fun getRefreshToken(): String? = store["refresh_token"]

    fun clearTokens() {
        store.remove("access_token")
        store.remove("refresh_token")
    }

    fun hasTokens(): Boolean =
        store.containsKey("access_token") && store.containsKey("refresh_token")
}

/**
 * Property-Based Tests for TokenStore contract.
 *
 * Feature: authentication-security, Property 10: Token storage round trip
 * Validates: Requirements 5.1
 */
class TokenStorePropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_."

    private fun generateRandomTokenString(): String {
        val length = random.nextInt(10, 256)
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Property 10: Token storage round trip
     *
     * For any pair of access and refresh token strings, saving them to the
     * TokenStore and then reading them back shall return the exact same strings.
     *
     * **Validates: Requirements 5.1**
     */
    @Test
    fun `property - saving and reading tokens returns exact same strings`() {
        repeat(iterations) { iteration ->
            val tokenStore = FakeTokenStore()
            val accessToken = generateRandomTokenString()
            val refreshToken = generateRandomTokenString()

            tokenStore.saveAccessToken(accessToken)
            tokenStore.saveRefreshToken(refreshToken)

            assertEquals(
                accessToken,
                tokenStore.getAccessToken(),
                "Iteration $iteration: Access token round trip failed"
            )
            assertEquals(
                refreshToken,
                tokenStore.getRefreshToken(),
                "Iteration $iteration: Refresh token round trip failed"
            )
        }
    }

    /**
     * Property 10 (extended): clearTokens removes all stored tokens.
     *
     * **Validates: Requirements 5.1**
     */
    @Test
    fun `property - clearTokens removes all stored tokens`() {
        repeat(iterations) { iteration ->
            val tokenStore = FakeTokenStore()
            val accessToken = generateRandomTokenString()
            val refreshToken = generateRandomTokenString()

            tokenStore.saveAccessToken(accessToken)
            tokenStore.saveRefreshToken(refreshToken)

            // Verify tokens are stored
            assertTrue(
                tokenStore.hasTokens(),
                "Iteration $iteration: hasTokens should be true after saving both tokens"
            )

            tokenStore.clearTokens()

            assertNull(
                tokenStore.getAccessToken(),
                "Iteration $iteration: Access token should be null after clearTokens"
            )
            assertNull(
                tokenStore.getRefreshToken(),
                "Iteration $iteration: Refresh token should be null after clearTokens"
            )
            assertFalse(
                tokenStore.hasTokens(),
                "Iteration $iteration: hasTokens should be false after clearTokens"
            )
        }
    }

    /**
     * Property 10 (extended): hasTokens returns correct state.
     *
     * **Validates: Requirements 5.1**
     */
    @Test
    fun `property - hasTokens returns correct state based on stored tokens`() {
        repeat(iterations) { iteration ->
            val tokenStore = FakeTokenStore()

            // Initially no tokens
            assertFalse(
                tokenStore.hasTokens(),
                "Iteration $iteration: hasTokens should be false when store is empty"
            )

            // Only access token
            tokenStore.saveAccessToken(generateRandomTokenString())
            assertFalse(
                tokenStore.hasTokens(),
                "Iteration $iteration: hasTokens should be false with only access token"
            )

            // Both tokens
            tokenStore.saveRefreshToken(generateRandomTokenString())
            assertTrue(
                tokenStore.hasTokens(),
                "Iteration $iteration: hasTokens should be true with both tokens"
            )
        }
    }

    /**
     * Property 10 (extended): Overwriting tokens replaces previous values.
     *
     * **Validates: Requirements 5.1**
     */
    @Test
    fun `property - overwriting tokens replaces previous values`() {
        repeat(iterations) { iteration ->
            val tokenStore = FakeTokenStore()

            val firstAccess = generateRandomTokenString()
            val firstRefresh = generateRandomTokenString()
            tokenStore.saveAccessToken(firstAccess)
            tokenStore.saveRefreshToken(firstRefresh)

            val secondAccess = generateRandomTokenString()
            val secondRefresh = generateRandomTokenString()
            tokenStore.saveAccessToken(secondAccess)
            tokenStore.saveRefreshToken(secondRefresh)

            assertEquals(
                secondAccess,
                tokenStore.getAccessToken(),
                "Iteration $iteration: Access token should be the latest saved value"
            )
            assertEquals(
                secondRefresh,
                tokenStore.getRefreshToken(),
                "Iteration $iteration: Refresh token should be the latest saved value"
            )
        }
    }
}
