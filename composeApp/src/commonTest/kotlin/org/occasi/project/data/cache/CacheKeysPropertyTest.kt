package org.occasi.project.data.cache

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

// Feature: data-caching-offline, Property 9: Cache key format generation

/**
 * Property-based test for CacheKeys format generation.
 *
 * For any positive Long ID, CacheKeys.hennaArtistDetail(id) SHALL produce a string
 * matching the pattern "henna_artist_detail_{id}", CacheKeys.hennaDesignDetail(id)
 * SHALL match "henna_design_detail_{id}", CacheKeys.invitationCardDetail(id) SHALL
 * match "invitation_card_detail_{id}", and CacheKeys.userBookings(id) SHALL match
 * "user_{id}_bookings".
 *
 * **Validates: Requirements 10.2, 10.3**
 */
class CacheKeysPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    @Test
    fun `Property 9 - hennaArtistDetail produces correct format`() {
        repeat(iterations) { iteration ->
            val id = random.nextLong(1L, Long.MAX_VALUE)
            val result = CacheKeys.hennaArtistDetail(id)
            assertEquals(
                "henna_artist_detail_$id",
                result,
                "Property 9 failed at iteration $iteration: " +
                    "hennaArtistDetail($id) should be 'henna_artist_detail_$id' but was '$result'"
            )
        }
    }

    @Test
    fun `Property 9 - hennaDesignDetail produces correct format`() {
        repeat(iterations) { iteration ->
            val id = random.nextLong(1L, Long.MAX_VALUE)
            val result = CacheKeys.hennaDesignDetail(id)
            assertEquals(
                "henna_design_detail_$id",
                result,
                "Property 9 failed at iteration $iteration: " +
                    "hennaDesignDetail($id) should be 'henna_design_detail_$id' but was '$result'"
            )
        }
    }

    @Test
    fun `Property 9 - invitationCardDetail produces correct format`() {
        repeat(iterations) { iteration ->
            val id = random.nextLong(1L, Long.MAX_VALUE)
            val result = CacheKeys.invitationCardDetail(id)
            assertEquals(
                "invitation_card_detail_$id",
                result,
                "Property 9 failed at iteration $iteration: " +
                    "invitationCardDetail($id) should be 'invitation_card_detail_$id' but was '$result'"
            )
        }
    }

    @Test
    fun `Property 9 - userBookings produces correct format`() {
        repeat(iterations) { iteration ->
            val id = random.nextLong(1L, Long.MAX_VALUE)
            val result = CacheKeys.userBookings(id)
            assertEquals(
                "user_${id}_bookings",
                result,
                "Property 9 failed at iteration $iteration: " +
                    "userBookings($id) should be 'user_${id}_bookings' but was '$result'"
            )
        }
    }
}
