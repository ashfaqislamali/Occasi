package org.occasi.project.data.remote

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Property-based tests for ApiEndpoints.
 * Feature: centralize-constants
 * Uses manual random generation with 100 iterations per property.
 */
class ApiEndpointsPropertyTest {

    // -----------------------------------------------------------------------
    // Property 1: Parameterized endpoint functions embed their argument
    // For any valid Long ID, calling a parameterized endpoint function
    // (e.g., ApiEndpoints.Bookings.byId(id)) returns a string containing
    // the string representation of that ID.
    // **Validates: Requirements 1.4**
    // Feature: centralize-constants, Property 1: Parameterized endpoint functions embed their argument
    // -----------------------------------------------------------------------
    @Test
    fun `Property 1 - Parameterized endpoint functions embed their argument`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val id = rng.nextLong(1, Long.MAX_VALUE)
            val idStr = id.toString()

            // Test all Long-parameterized functions
            assertTrue(
                ApiEndpoints.Users.byId(id).contains(idStr),
                "Users.byId($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.Users.profile(id).contains(idStr),
                "Users.profile($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.Bookings.byId(id).contains(idStr),
                "Bookings.byId($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.Bookings.verifyPayment(id).contains(idStr),
                "Bookings.verifyPayment($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.Bookings.cancel(id).contains(idStr),
                "Bookings.cancel($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.Bookings.byUser(id).contains(idStr),
                "Bookings.byUser($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.Bookings.byArtist(id).contains(idStr),
                "Bookings.byArtist($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.HennaArtists.byId(id).contains(idStr),
                "HennaArtists.byId($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.HennaDesigns.byId(id).contains(idStr),
                "HennaDesigns.byId($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.InvitationCards.byId(id).contains(idStr),
                "InvitationCards.byId($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.InvitationCards.reviews(id).contains(idStr),
                "InvitationCards.reviews($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.CardOrders.byId(id).contains(idStr),
                "CardOrders.byId($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.CardOrders.verifyPayment(id).contains(idStr),
                "CardOrders.verifyPayment($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.CardOrders.customerOrders(id).contains(idStr),
                "CardOrders.customerOrders($id) does not contain '$idStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.CardOrders.status(id).contains(idStr),
                "CardOrders.status($id) does not contain '$idStr' at iteration $iteration"
            )

            // Test sampleCheck with two IDs
            val id2 = rng.nextLong(1, Long.MAX_VALUE)
            val id2Str = id2.toString()
            val sampleCheck = ApiEndpoints.CardOrders.sampleCheck(id, id2)
            assertTrue(
                sampleCheck.contains(idStr),
                "CardOrders.sampleCheck($id, $id2) does not contain first ID '$idStr' at iteration $iteration"
            )
            assertTrue(
                sampleCheck.contains(id2Str),
                "CardOrders.sampleCheck($id, $id2) does not contain second ID '$id2Str' at iteration $iteration"
            )
        }

        // Also test String-parameterized functions
        val rng2 = Random(seed = 99)
        repeat(100) { iteration ->
            val randomStr = buildString {
                val length = rng2.nextInt(1, 20)
                repeat(length) { append(('a'..'z').random(rng2)) }
            }

            assertTrue(
                ApiEndpoints.HennaArtists.byComplexity(randomStr).contains(randomStr),
                "HennaArtists.byComplexity('$randomStr') does not contain '$randomStr' at iteration $iteration"
            )
            assertTrue(
                ApiEndpoints.Tags.byType(randomStr).contains(randomStr),
                "Tags.byType('$randomStr') does not contain '$randomStr' at iteration $iteration"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 2: All endpoint constants are relative paths (no "://")
    // For any string constant or function return value in ApiEndpoints,
    // the value does not contain "://".
    // **Validates: Requirements 1.6**
    // Feature: centralize-constants, Property 2: All endpoint constants are relative paths (no "://")
    // -----------------------------------------------------------------------
    @Test
    fun `Property 2 - All endpoint constants are relative paths (no protocol scheme)`() {
        // Collect all static constant values
        val staticEndpoints = listOf(
            ApiEndpoints.Auth.SEND_OTP,
            ApiEndpoints.Auth.VERIFY_OTP,
            ApiEndpoints.Auth.VERIFY_PHONE,
            ApiEndpoints.Auth.SEND_EMAIL_OTP,
            ApiEndpoints.Auth.VERIFY_EMAIL,
            ApiEndpoints.Auth.GOOGLE,
            ApiEndpoints.Auth.REFRESH,
            ApiEndpoints.Auth.LOGOUT,
            ApiEndpoints.ArtistAuth.LOGIN,
            ApiEndpoints.ArtistAuth.REGISTER,
            ApiEndpoints.ArtistAuth.SEND_EMAIL_OTP,
            ApiEndpoints.ArtistAuth.VERIFY_EMAIL_OTP,
            ApiEndpoints.ArtistAuth.SEND_PHONE_OTP,
            ApiEndpoints.ArtistAuth.VERIFY_PHONE_OTP,
            ApiEndpoints.ArtistAuth.PORTFOLIO,
            ApiEndpoints.ArtistAuth.PRICING,
            ApiEndpoints.ArtistAuth.COVER_IMAGE,
            ApiEndpoints.ArtistAuth.FORGOT_PASSWORD,
            ApiEndpoints.ArtistAuth.RESET_PASSWORD,
            ApiEndpoints.ArtistAuth.REFRESH,
            ApiEndpoints.ArtistAuth.LOGOUT,
            ApiEndpoints.Users.BASE,
            ApiEndpoints.Users.ME,
            ApiEndpoints.Bookings.BASE,
            ApiEndpoints.HennaArtists.BASE,
            ApiEndpoints.HennaDesigns.BASE,
            ApiEndpoints.Images.UPLOAD,
            ApiEndpoints.Favourites.BASE,
            ApiEndpoints.InvitationCards.BASE,
            ApiEndpoints.Tags.BASE,
            ApiEndpoints.CardOrders.BASE,
        )

        // Verify all static constants do not contain "://"
        for (endpoint in staticEndpoints) {
            assertTrue(
                !endpoint.contains("://"),
                "Static endpoint '$endpoint' contains '://' — must be a relative path"
            )
        }

        // Verify parameterized function return values with random inputs
        val rng = Random(seed = 77)
        repeat(100) { iteration ->
            val id = rng.nextLong(1, Long.MAX_VALUE)
            val randomStr = buildString {
                val length = rng.nextInt(1, 20)
                repeat(length) { append(('a'..'z').random(rng)) }
            }

            val dynamicEndpoints = listOf(
                ApiEndpoints.Users.byId(id),
                ApiEndpoints.Users.profile(id),
                ApiEndpoints.Bookings.byId(id),
                ApiEndpoints.Bookings.verifyPayment(id),
                ApiEndpoints.Bookings.cancel(id),
                ApiEndpoints.Bookings.byUser(id),
                ApiEndpoints.Bookings.byArtist(id),
                ApiEndpoints.HennaArtists.byId(id),
                ApiEndpoints.HennaArtists.byComplexity(randomStr),
                ApiEndpoints.HennaDesigns.byId(id),
                ApiEndpoints.InvitationCards.byId(id),
                ApiEndpoints.InvitationCards.reviews(id),
                ApiEndpoints.Tags.byType(randomStr),
                ApiEndpoints.CardOrders.byId(id),
                ApiEndpoints.CardOrders.verifyPayment(id),
                ApiEndpoints.CardOrders.customerOrders(id),
                ApiEndpoints.CardOrders.status(id),
                ApiEndpoints.CardOrders.sampleCheck(id, rng.nextLong(1, Long.MAX_VALUE)),
            )

            for (endpoint in dynamicEndpoints) {
                assertTrue(
                    !endpoint.contains("://"),
                    "Dynamic endpoint '$endpoint' contains '://' at iteration $iteration — must be a relative path"
                )
            }
        }
    }
}
