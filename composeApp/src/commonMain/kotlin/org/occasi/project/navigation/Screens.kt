package org.occasi.project.navigation

sealed class Screen {
    data object Splash : Screen()
    data object Auth : Screen()
    data object Home : Screen()
    data object HennaArtists : Screen()
    data object InvitationCards : Screen()
    data class HennaArtistDetailScreen(val artistId: Long) : Screen()
    data class BookingDetails(val designId: Long, val artistId: Long, val price: Int) : Screen()
    data class BookingConfirmation(val bookingId: Long) : Screen()
    data class InvitationCardDetailScreen(val cardId: Long) : Screen()
    data object Onboarding : Screen()
    data object AllDesigns : Screen()
    data class DesignDetailScreen(val designId: Long) : Screen()
    data class Otp(val phone: String) : Screen()
    data object MyServices : Screen()
    data class BookingDetailView(val bookingId: Long) : Screen()
    data object Profile : Screen()
    data object ProfileDetail : Screen()
}