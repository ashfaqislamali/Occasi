package org.occasi.project.navigation

sealed class Screen {
    data object Splash : Screen()
    data object Auth : Screen()
    data object Home : Screen()
    data object HennaArtists : Screen()
    data object InvitationCards : Screen()
    data class HennaArtistDetailScreen(
        val artistId: Long,
        val selectionMode: Boolean = false,
        val handDesignId: Long? = null,
        val feetDesignId: Long? = null,
        val handCoverage: String? = null,
        val handComplexity: String? = null,
        val feetComplexity: String? = null,
        val designName: String? = null,
        val designImageUrl: String? = null
    ) : Screen()
    data class BookingDetails(val designId: Long, val artistId: Long, val price: Int) : Screen()
    data class BookingConfirmation(val bookingId: Long) : Screen()
    data class InvitationCardDetailScreen(val cardId: Long) : Screen()
    data class Onboarding(val sessionId: Long = System.nanoTime()) : Screen()
    data class AllDesigns(val designType: org.occasi.project.domain.model.DesignType? = null) : Screen()
    data class ChooseComplementaryDesign(
        val designType: org.occasi.project.domain.model.DesignType,
        val primaryDesignId: Long,
        val artistId: Long?
    ) : Screen()
    data class CustomizeBooking(val primaryDesignId: Long, val artistId: Long? = null) : Screen()
    data class DesignDetailScreen(
        val designId: Long,
        val artistId: Long? = null,
        val isComplementarySelection: Boolean = false
    ) : Screen()
    val dummy: Int = 0 // just keeping format clean
    data class Otp(val phone: String) : Screen()
    data object MyBookings : Screen()
    data class BookingDetailView(val bookingId: Long) : Screen()
    data object Profile : Screen()
    data object ProfileDetail : Screen()
    data object ArtistLogin : Screen()
    data object ArtistDashboard : Screen()
    data object ArtistProfile : Screen()
    data class BookingCreation(
        val handDesignId: Long?,
        val feetDesignId: Long?,
        val handCoverage: String?,
        val artistId: Long,
        val price: Int,
        val designName: String?,
        val artistName: String,
        val complexity: String,
        val designImageUrl: String = ""
    ) : Screen()
    data class ChooseDesign(
        val artistId: Long,
        val artistName: String,
        val startingPrice: Int
    ) : Screen()
    data class ChooseArtist(
        val handDesignId: Long?,
        val feetDesignId: Long?,
        val handCoverage: String?,
        val handComplexity: String?,
        val feetComplexity: String?,
        val designName: String,
        val designImageUrl: String
    ) : Screen()
    data class CardOrder(
        val cardId: Long,
        val cardName: String,
        val price: Int,
        val minQty: Int,
        val isSample: Boolean = false,
        val availableSizes: List<String> = listOf("5×7 inches", "6×9 inches", "4×6 inches")
    ) : Screen()
    data class WriteReview(val cardId: Long, val orderId: Long) : Screen()
    data object CardOrderHistory : Screen()
    data class CardOrderDetail(val orderId: Long) : Screen()
    data object Saved : Screen()
    data class ImageViewer(val imageUrl: String) : Screen()
    data object ForgotPassword : Screen()
    data object Search : Screen()
}