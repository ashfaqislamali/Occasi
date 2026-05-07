package org.occasi.project.data.cache

/**
 * Centralized cache key definitions for consistent and predictable cache lookups and invalidations.
 */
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
