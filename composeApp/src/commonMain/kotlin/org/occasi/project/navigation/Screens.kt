package org.occasi.project.navigation

sealed class Screen {
    data object Splash : Screen()
    data object Auth : Screen()
    data object Home : Screen()
    data object HennaArtists : Screen()
    data object InvitationCards : Screen()
    data class HennaArtistDetailScreen(val artistId: Long) : Screen()
    data object BookingDetails : Screen()
    data class InvitationCardDetailScreen(val cardId: Long) : Screen()
    data object Onboarding : Screen()
    data object AllDesigns : Screen()
    data class DesignDetailScreen(val designId: Long) : Screen()
    data class Otp(val phone: String) : Screen()
}