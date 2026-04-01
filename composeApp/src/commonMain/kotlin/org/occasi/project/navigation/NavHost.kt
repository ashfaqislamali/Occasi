package org.occasi.project.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.domain.usecase.GetBookingUseCase
import org.occasi.project.presentation.auth.AuthScreen
import org.occasi.project.presentation.auth.OtpScreen
import org.occasi.project.presentation.auth.OtpViewModel
import org.occasi.project.presentation.bookingdetails.BookingConfirmationScreen
import org.occasi.project.presentation.bookingdetails.BookingFlowScreen
import org.occasi.project.presentation.bookingdetails.BookingViewModel
import org.occasi.project.presentation.designs.AllDesignsScreen
import org.occasi.project.presentation.designs.DesignDetailScreen
import org.occasi.project.presentation.henna.ArtistDetailScreen
import org.occasi.project.presentation.henna.HennaArtistsScreen
import org.occasi.project.presentation.home.HomeScreen
import org.occasi.project.presentation.invitation.InvitationCardDetailScreen
import org.occasi.project.presentation.invitation.InvitationCardsScreen
import org.occasi.project.presentation.onboarding.OnboardingScreen
import org.occasi.project.presentation.bookingdetail.BookingDetailScreen
import org.occasi.project.presentation.bookingdetail.BookingDetailViewModel
import org.occasi.project.presentation.myservices.MyServicesScreen
import org.occasi.project.presentation.profile.ProfileDetailScreen
import org.occasi.project.presentation.profile.ProfileScreen
import org.occasi.project.presentation.splash.SplashScreen

@Composable
fun NavHost() {
    BackHandler(enabled = AppNavigator.canGoBack) {
        AppNavigator.goBack()
    }

    AnimatedContent(
        targetState = AppNavigator.currentScreen,
        transitionSpec = {
            if (AppNavigator.isNavigatingBack) {
                // Pop: new screen slides in from left, old screen slides out to right
                (slideInHorizontally { -it } + fadeIn())
                    .togetherWith(slideOutHorizontally { it } + fadeOut())
            } else {
                // Push: new screen slides in from right, old screen slides out to left
                (slideInHorizontally { it } + fadeIn())
                    .togetherWith(slideOutHorizontally { -it } + fadeOut())
            }
        },
        label = "NavHostTransition"
    ) { screen ->
        when (screen) {
            is Screen.Splash -> SplashScreen()
            is Screen.Auth -> AuthScreen()
            is Screen.Otp -> {
                val viewModel: OtpViewModel = koinViewModel(
                    key = "otp-${screen.phone}",
                    parameters = { parametersOf(screen.phone) }
                )
                OtpScreen(
                    phone = screen.phone,
                    viewModel = viewModel
                )
            }
            is Screen.Home -> HomeScreen()
            is Screen.HennaArtists -> HennaArtistsScreen()
            is Screen.InvitationCards -> InvitationCardsScreen()
            is Screen.HennaArtistDetailScreen -> ArtistDetailScreen(
                artistId = screen.artistId
            )
            is Screen.BookingDetails -> {
                val bookingViewModel: BookingViewModel = koinViewModel(
                    key = "booking-${screen.designId}-${screen.artistId}",
                    parameters = { parametersOf(screen.designId, screen.artistId, screen.price) }
                )
                BookingFlowScreen(viewModel = bookingViewModel)
            }
            is Screen.BookingConfirmation -> {
                val getBookingUseCase: GetBookingUseCase = koinInject()
                BookingConfirmationScreen(
                    bookingId = screen.bookingId,
                    getBookingUseCase = getBookingUseCase
                )
            }
            is Screen.InvitationCardDetailScreen -> InvitationCardDetailScreen(
                cardId = screen.cardId
            )
            is Screen.Onboarding -> OnboardingScreen()
            is Screen.AllDesigns -> AllDesignsScreen()
            is Screen.DesignDetailScreen -> DesignDetailScreen(
                designId = screen.designId
            )
            is Screen.MyServices -> MyServicesScreen()
            is Screen.BookingDetailView -> {
                val viewModel: BookingDetailViewModel = koinViewModel(
                    key = "booking-detail-${screen.bookingId}",
                    parameters = { parametersOf(screen.bookingId) }
                )
                BookingDetailScreen(viewModel = viewModel)
            }
            is Screen.Profile -> ProfileScreen()
            is Screen.ProfileDetail -> ProfileDetailScreen()
        }
    }
}
