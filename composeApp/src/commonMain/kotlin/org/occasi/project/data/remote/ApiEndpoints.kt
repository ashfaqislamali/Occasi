package org.occasi.project.data.remote

/**
 * Single source of truth for all API endpoint paths used across the KMP frontend.
 *
 * All paths are relative (no BASE_URL prefix) and organized by domain.
 * Static paths use `const val`; parameterized paths use functions.
 */
object ApiEndpoints {

    object Auth {
        const val SEND_OTP = "auth/send-otp"
        const val VERIFY_OTP = "auth/verify-otp"
        const val VERIFY_PHONE = "auth/verify-phone"
        const val SEND_EMAIL_OTP = "auth/send-email-otp"
        const val VERIFY_EMAIL = "auth/verify-email"
        const val GOOGLE = "auth/google"
        const val REFRESH = "auth/refresh"
        const val LOGOUT = "auth/logout"
    }

    object ArtistAuth {
        const val LOGIN = "artist-auth/login"
        const val REGISTER = "artist-auth/register"
        const val SEND_EMAIL_OTP = "artist-auth/send-email-otp"
        const val VERIFY_EMAIL_OTP = "artist-auth/verify-email-otp"
        const val SEND_PHONE_OTP = "artist-auth/send-phone-otp"
        const val VERIFY_PHONE_OTP = "artist-auth/verify-phone-otp"
        const val PORTFOLIO = "artist-auth/portfolio"
        const val PRICING = "artist-auth/pricing"
        const val COVER_IMAGE = "artist-auth/cover-image"
        const val FORGOT_PASSWORD = "artist-auth/forgot-password"
        const val RESET_PASSWORD = "artist-auth/reset-password"
        const val REFRESH = "artist-auth/refresh"
        const val LOGOUT = "artist-auth/logout"
    }

    object Users {
        const val BASE = "users"
        const val ME = "users/me"
        fun byId(id: Long) = "users/$id"
        fun profile(userId: Long) = "users/$userId/profile"
    }

    object Bookings {
        const val BASE = "bookings"
        fun byId(id: Long) = "bookings/$id"
        fun verifyPayment(id: Long) = "bookings/$id/verify-payment"
        fun cancel(id: Long) = "bookings/$id/cancel"
        fun byUser(userId: Long) = "bookings/user/$userId"
        fun byArtist(artistId: Long) = "bookings/artist/$artistId"
        fun updateDesign(id: Long, designId: Long) = "bookings/$id/design?designId=$designId"
        fun verifyDiffPayment(id: Long) = "bookings/$id/verify-diff-payment"
        fun complete(id: Long) = "bookings/$id/complete"
    }

    object HennaArtists {
        const val BASE = "henna-artists"
        fun byId(id: Long) = "henna-artists/$id"
        fun byCity(city: String) = "henna-artists?city=$city"
        fun byComplexity(complexity: String) = "henna-artists?complexity=$complexity"
    }

    object Cities {
        const val AVAILABLE = "cities/available"
    }

    object HennaDesigns {
        const val BASE = "designs"
        fun byId(id: Long) = "designs/$id"
    }

    object Images {
        const val UPLOAD = "api/images/upload"
    }

    object Favourites {
        const val BASE = "api/favourites"
    }

    object InvitationCards {
        const val BASE = "invitation-cards"
        fun byId(id: Long) = "invitation-cards/$id"
        fun reviews(cardId: Long) = "invitation-cards/$cardId/reviews"
    }

    object Tags {
        const val BASE = "tags"
        fun byType(type: String) = "tags?type=$type"
    }

    object CardOrders {
        const val BASE = "card-orders"
        fun byId(orderId: Long) = "card-orders/$orderId"
        fun verifyPayment(orderId: Long) = "card-orders/$orderId/verify-payment"
        fun customerOrders(customerId: Long) = "card-orders/customer/$customerId"
        fun status(orderId: Long) = "card-orders/$orderId/status"
        fun sampleCheck(cardId: Long, customerId: Long) = "card-orders/sample-check?cardId=$cardId&customerId=$customerId"
    }

    val PUBLIC_AUTH_ENDPOINTS = setOf(
        Auth.SEND_OTP,
        Auth.VERIFY_OTP,
        Auth.VERIFY_PHONE,
        Auth.SEND_EMAIL_OTP,
        Auth.VERIFY_EMAIL,
        Auth.GOOGLE,
        Auth.REFRESH,
        ArtistAuth.LOGIN,
        ArtistAuth.REGISTER,
        ArtistAuth.SEND_EMAIL_OTP,
        ArtistAuth.VERIFY_EMAIL_OTP,
        ArtistAuth.SEND_PHONE_OTP,
        ArtistAuth.VERIFY_PHONE_OTP,
        ArtistAuth.FORGOT_PASSWORD,
        ArtistAuth.RESET_PASSWORD,
        ArtistAuth.REFRESH
    )
}
