package org.occasi.project.navigation

sealed class Screen {
    data object Splash : Screen()
    data object Auth : Screen()
    data object Home : Screen()
    data object HennaArtists : Screen()
    data object InvitationCards : Screen()
    data object HennaArtistDetailScreen : Screen()
    data object BookingDetails : Screen()
    data object InvitationCardDetailScreen : Screen()
    data object Onboarding : Screen()
    data object AllDesigns : Screen()
    data object DesignDetailScreen : Screen()
}