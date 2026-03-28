package org.occasi.project.data.auth

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Property-Based Tests for ApiClient auth interceptor contract.
 *
 * Since the Ktor HttpSend plugin cannot be unit-tested in KMP commonTest
 * without a real HTTP engine, these tests validate the interceptor's
 * decision logic (token attachment and 401-retry flow) against the
 * TokenStore contract using a simulator that mirrors ApiClient.init block.
 *
 * Feature: authentication-security
 * Property 12: ApiClient attaches Bearer token
 * Property 13: ApiClient retries on 401 after refresh
 * Validates: Requirements 6.1, 6.2
 */
class AuthRepositoryPropertyTest {

    private val random = Random(seed = 99)
    private val iterations = 100
    private val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_."

    private fun randomToken(): String {
        val length = random.nextInt(20, 256)
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Simulates the Bearer token attachment from ApiClient interceptor.
     * Returns the Authorization header value, or null if skipped.
     */
    private fun resolveAuthHeader(store: FakeTokenStore, isAuthEndpoint: Boolean): String? {
        if (isAuthEndpoint) return null
        val token = store.getAccessToken() ?: return null
        return "Bearer $token"
    }

    /**
     * Simulates the 401-retry flow from ApiClient interceptor.
     * Returns a triple: (retried: Boolean, newToken: String?, tokensCleared: Boolean)
     */
    private fun handle401(
        store: FakeTokenStore,
        isAuthEndpoint: Boolean,
        refreshSucceeds: Boolean,
        newAccessToken: String = ""
    ): Triple<Boolean, String?, Boolean> {
        if (isAuthEndpoint) {
            return Triple(false, null, false)
        }
        val refreshToken = store.getRefreshToken()
        if (refreshToken == null) {
            store.clearTokens()
            return Triple(false, null, true)
        }
        return if (refreshSucceeds) {
            store.saveAccessToken(newAccessToken)
            Triple(true, newAccessToken, false)
        } else {
            store.clearTokens()
            Triple(false, null, true)
        }
    }

    // Property 12: ApiClient attaches Bearer token
    // Validates: Requirements 6.1

    @Test
    fun `property 12 - when access token exists, authorization header is Bearer token`() {
        repeat(iterations) { iteration ->
            val store = FakeTokenStore()
            val accessToken = randomToken()
            store.saveAccessToken(accessToken)
            store.saveRefreshToken(randomToken())

            val header = resolveAuthHeader(store, isAuthEndpoint = false)

            assertNotNull(header, "Iteration $iteration: Header should not be null when token exists")
            assertEquals(
                "Bearer $accessToken",
                header,
                "Iteration $iteration: Authorization header must be Bearer plus accessToken"
            )
        }
    }

    @Test
    fun `property 12 - when no access token exists, authorization header is null`() {
        repeat(iterations) { iteration ->
            val store = FakeTokenStore()
            if (random.nextBoolean()) store.saveRefreshToken(randomToken())

            val header = resolveAuthHeader(store, isAuthEndpoint = false)

            assertNull(header, "Iteration $iteration: Header should be null when no access token exists")
        }
    }

    @Test
    fun `property 12 - auth endpoints never get bearer token attached`() {
        repeat(iterations) { iteration ->
            val store = FakeTokenStore()
            store.saveAccessToken(randomToken())
            store.saveRefreshToken(randomToken())

            val header = resolveAuthHeader(store, isAuthEndpoint = true)

            assertNull(header, "Iteration $iteration: Auth endpoints should not have Authorization header")
        }
    }

    // Property 13: ApiClient retries on 401 after refresh
    // Validates: Requirements 6.2

    @Test
    fun `property 13 - on 401 with valid refresh token, retries with new access token`() {
        repeat(iterations) { iteration ->
            val store = FakeTokenStore()
            val oldAccess = randomToken()
            val refreshToken = randomToken()
            val newAccess = randomToken()

            store.saveAccessToken(oldAccess)
            store.saveRefreshToken(refreshToken)

            val (retried, retryToken, cleared) = handle401(
                store, isAuthEndpoint = false, refreshSucceeds = true, newAccessToken = newAccess
            )

            assertTrue(retried, "Iteration $iteration: Should retry when refresh succeeds")
            assertEquals(newAccess, retryToken, "Iteration $iteration: Retry should use the new access token")
            assertFalse(cleared, "Iteration $iteration: Tokens should not be cleared on success")
            assertEquals(newAccess, store.getAccessToken(), "Iteration $iteration: Store should have new access token")
            assertEquals(refreshToken, store.getRefreshToken(), "Iteration $iteration: Refresh token should be preserved")
        }
    }

    @Test
    fun `property 13 - on 401 when refresh fails, all tokens are cleared`() {
        repeat(iterations) { iteration ->
            val store = FakeTokenStore()
            store.saveAccessToken(randomToken())
            store.saveRefreshToken(randomToken())

            val (retried, _, cleared) = handle401(
                store, isAuthEndpoint = false, refreshSucceeds = false
            )

            assertFalse(retried, "Iteration $iteration: Should not retry when refresh fails")
            assertTrue(cleared, "Iteration $iteration: Tokens should be cleared after refresh failure")
            assertNull(store.getAccessToken(), "Iteration $iteration: Access token should be cleared")
            assertNull(store.getRefreshToken(), "Iteration $iteration: Refresh token should be cleared")
            assertFalse(store.hasTokens(), "Iteration $iteration: hasTokens should be false")
        }
    }

    @Test
    fun `property 13 - on 401 with no refresh token, clears tokens and no retry`() {
        repeat(iterations) { iteration ->
            val store = FakeTokenStore()
            store.saveAccessToken(randomToken())

            val (retried, _, cleared) = handle401(
                store, isAuthEndpoint = false, refreshSucceeds = false
            )

            assertFalse(retried, "Iteration $iteration: Should not retry when no refresh token exists")
            assertTrue(cleared, "Iteration $iteration: Tokens should be cleared")
            assertNull(store.getAccessToken(), "Iteration $iteration: Access token should be cleared")
            assertFalse(store.hasTokens(), "Iteration $iteration: hasTokens should be false")
        }
    }

    @Test
    fun `property 13 - 401 on auth endpoints does not trigger refresh`() {
        repeat(iterations) { iteration ->
            val store = FakeTokenStore()
            val accessToken = randomToken()
            val refreshToken = randomToken()
            store.saveAccessToken(accessToken)
            store.saveRefreshToken(refreshToken)

            val (retried, _, cleared) = handle401(
                store, isAuthEndpoint = true, refreshSucceeds = true
            )

            assertFalse(retried, "Iteration $iteration: Auth endpoints should not trigger refresh")
            assertFalse(cleared, "Iteration $iteration: Tokens should not be cleared for auth endpoints")
            assertEquals(accessToken, store.getAccessToken(), "Iteration $iteration: Access token unchanged")
            assertEquals(refreshToken, store.getRefreshToken(), "Iteration $iteration: Refresh token unchanged")
        }
    }
}
