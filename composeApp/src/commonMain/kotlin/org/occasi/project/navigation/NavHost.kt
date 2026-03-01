package org.occasi.project.navigation

import androidx.compose.runtime.Composable
import org.occasi.project.presentation.auth.AuthScreen
import org.occasi.project.presentation.bookingdetails.BookingFlowScreen
import org.occasi.project.presentation.designs.AllDesignsScreen
import org.occasi.project.presentation.designs.DesignDetailScreen
import org.occasi.project.presentation.henna.ArtistDetailScreen
import org.occasi.project.presentation.henna.HennaArtistsScreen
import org.occasi.project.presentation.home.HomeScreen
import org.occasi.project.presentation.invitation.InvitationCardDetailScreen
import org.occasi.project.presentation.invitation.InvitationCardsScreen
import org.occasi.project.presentation.onboarding.OnboardingScreen
import org.occasi.project.presentation.splash.SplashScreen

@Composable
fun NavHost() {
    when (AppNavigator.currentScreen) {
        //is Screen.Splash -> SplashScreen()
        is Screen.Splash -> SplashScreen()
        is Screen.Auth -> AuthScreen()
        is Screen.Home -> HomeScreen()
        is Screen.HennaArtists -> HennaArtistsScreen()
        is Screen.InvitationCards -> InvitationCardsScreen()
        is Screen.HennaArtistDetailScreen -> ArtistDetailScreen()
        is Screen.BookingDetails -> BookingFlowScreen()
        is Screen.InvitationCardDetailScreen -> InvitationCardDetailScreen()
        is Screen.Onboarding -> OnboardingScreen()
        is Screen.AllDesigns -> AllDesignsScreen()
        is Screen.DesignDetailScreen -> DesignDetailScreen()
    }
}