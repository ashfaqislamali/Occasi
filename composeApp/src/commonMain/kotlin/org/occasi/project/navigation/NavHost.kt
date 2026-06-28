package org.occasi.project.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.domain.usecase.GetBookingUseCase
import org.occasi.project.presentation.auth.AuthScreen
import org.occasi.project.presentation.auth.OtpScreen
import org.occasi.project.presentation.auth.OtpViewModel
import org.occasi.project.presentation.bookingcreation.BookingCreationScreen
import org.occasi.project.presentation.bookingcreation.BookingCreationViewModel
import org.occasi.project.presentation.bookingdetails.BookingConfirmationScreen
import org.occasi.project.presentation.bookingdetails.BookingFlowScreen
import org.occasi.project.presentation.bookingdetails.BookingViewModel
import org.occasi.project.presentation.designs.AllDesignsScreen
import org.occasi.project.presentation.designs.DesignDetailScreen
import org.occasi.project.presentation.customizebooking.CustomizeBookingScreen
import org.occasi.project.presentation.henna.ArtistDetailScreen
import org.occasi.project.presentation.henna.HennaArtistsScreen
import org.occasi.project.presentation.home.HomeScreen
import org.occasi.project.presentation.invitation.InvitationCardDetailScreen
import org.occasi.project.presentation.invitation.InvitationCardsScreen
import org.occasi.project.presentation.onboarding.OnboardingStep1Screen
import org.occasi.project.presentation.onboarding.OnboardingStep2Screen
import org.occasi.project.presentation.onboarding.OnboardingStep3Screen
import org.occasi.project.presentation.onboarding.OnboardingViewModel
import org.occasi.project.presentation.artist.ArtistDashboardScreen
import org.occasi.project.presentation.artist.ArtistDashboardViewModel
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.presentation.artist.ArtistLoginScreen
import org.occasi.project.presentation.artist.ArtistLoginViewModel
import org.occasi.project.presentation.artist.ArtistProfileScreen
import org.occasi.project.presentation.artist.ArtistProfileViewModel
import org.occasi.project.presentation.artist.ForgotPasswordScreen
import org.occasi.project.presentation.artist.ForgotPasswordViewModel
import org.occasi.project.presentation.bookingdetail.BookingDetailScreen
import org.occasi.project.presentation.bookingdetail.BookingDetailViewModel
import org.occasi.project.presentation.cardorder.CardOrderScreen
import org.occasi.project.presentation.cardorder.CardOrderViewModel
import org.occasi.project.presentation.writereview.WriteReviewScreen
import org.occasi.project.presentation.writereview.WriteReviewViewModel
import org.occasi.project.presentation.orderhistory.CardOrderHistoryScreen
import org.occasi.project.presentation.orderhistory.CardOrderHistoryViewModel
import org.occasi.project.presentation.orderdetail.CardOrderDetailScreen
import org.occasi.project.presentation.orderdetail.CardOrderDetailViewModel
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.favourites.SavedScreen
import org.occasi.project.presentation.imageviewer.ImageViewerScreen
import org.occasi.project.presentation.myservices.MyServicesScreen
import org.occasi.project.presentation.profile.ProfileDetailScreen
import org.occasi.project.presentation.profile.ProfileScreen
import org.occasi.project.presentation.splash.SplashScreen
import org.occasi.project.presentation.search.SearchScreen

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
                artistId = screen.artistId,
                selectionMode = screen.selectionMode,
                handDesignId = screen.handDesignId,
                feetDesignId = screen.feetDesignId,
                handCoverage = screen.handCoverage,
                handComplexity = screen.handComplexity,
                feetComplexity = screen.feetComplexity,
                designName = screen.designName,
                designImageUrl = screen.designImageUrl
            )
            is Screen.BookingDetails -> {
                val bookingViewModel: BookingViewModel = koinViewModel(
                    key = "booking-${screen.designId}-${screen.artistId}",
                    parameters = { parametersOf(screen.designId, screen.artistId, screen.price) }
                )
                BookingFlowScreen(viewModel = bookingViewModel)
            }
            is Screen.BookingCreation -> {
                val viewModel: BookingCreationViewModel = koinViewModel(
                    key = "booking-creation-${screen.handDesignId ?: 0}-${screen.feetDesignId ?: 0}-${screen.artistId}",
                    parameters = {
                        parametersOf(
                            screen.handDesignId,
                            screen.feetDesignId,
                            screen.handCoverage,
                            screen.artistId,
                            screen.price,
                            screen.designName,
                            screen.artistName,
                            screen.complexity,
                            screen.designImageUrl
                        )
                    }
                )
                BookingCreationScreen(viewModel = viewModel)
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
            is Screen.Onboarding -> {
                val viewModel: OnboardingViewModel = koinViewModel(key = "onboarding-${screen.sessionId}")
                val state by viewModel.state.collectAsState()
                when (state.currentStep) {
                    1 -> OnboardingStep1Screen(viewModel = viewModel)
                    2 -> OnboardingStep2Screen(viewModel = viewModel)
                    3 -> OnboardingStep3Screen(viewModel = viewModel)
                    else -> OnboardingStep1Screen(viewModel = viewModel)
                }
            }
            is Screen.AllDesigns -> AllDesignsScreen(designType = screen.designType)
            is Screen.ChooseComplementaryDesign -> AllDesignsScreen(
                selectionMode = false,
                isComplementarySelection = true,
                designType = screen.designType
            )
            is Screen.ChooseDesign -> AllDesignsScreen(
                selectionMode = true,
                artistId = screen.artistId,
                artistName = screen.artistName,
                artistStartingPrice = screen.startingPrice
            )
            is Screen.ChooseArtist -> HennaArtistsScreen(
                selectionMode = true,
                handDesignId = screen.handDesignId,
                feetDesignId = screen.feetDesignId,
                handCoverage = screen.handCoverage,
                handComplexity = screen.handComplexity,
                feetComplexity = screen.feetComplexity,
                designName = screen.designName,
                designImageUrl = screen.designImageUrl
            )
            is Screen.DesignDetailScreen -> DesignDetailScreen(
                designId = screen.designId,
                artistId = screen.artistId,
                isComplementarySelection = screen.isComplementarySelection
            )
            is Screen.CustomizeBooking -> CustomizeBookingScreen(
                primaryDesignId = screen.primaryDesignId,
                artistId = screen.artistId
            )
            is Screen.MyBookings -> MyServicesScreen()
            is Screen.BookingDetailView -> {
                val viewModel: BookingDetailViewModel = koinViewModel(
                    key = "booking-detail-${screen.bookingId}",
                    parameters = { parametersOf(screen.bookingId) }
                )
                BookingDetailScreen(viewModel = viewModel)
            }
            is Screen.Profile -> ProfileScreen()
            is Screen.ProfileDetail -> ProfileDetailScreen()
            is Screen.ArtistLogin -> {
                val viewModel: ArtistLoginViewModel = koinViewModel(
                    key = "login-${System.nanoTime()}"
                )
                ArtistLoginScreen(
                    viewModel = viewModel,
                    onNavigateToArtistDashboard = {
                        AppNavigator.navigateTo(Screen.ArtistDashboard)
                    },
                    onNavigateToOnboarding = {
                        AppNavigator.navigateTo(Screen.Onboarding())
                    },
                    onNavigateToForgotPassword = {
                        AppNavigator.navigateTo(Screen.ForgotPassword)
                    }
                )
            }
            is Screen.ArtistDashboard -> {
                val artistTokenStore: ArtistTokenStore = org.koin.compose.koinInject()
                val artistKey = "dashboard-${artistTokenStore.getArtistId()}"
                val viewModel: ArtistDashboardViewModel = koinViewModel(key = artistKey)
                ArtistDashboardScreen(
                    viewModel = viewModel,
                    onNavigateToProfile = {
                        AppNavigator.navigateTo(Screen.ArtistProfile)
                    },
                    onNavigateToBookingDetail = { bookingId ->
                        AppNavigator.navigateTo(Screen.BookingDetailView(bookingId))
                    },
                    onSwitchToUserAccount = {
                        // ViewModel already calls AppNavigator.reset() + navigateTo(Auth)
                    },
                    onNavigateToImageViewer = { imageUrl ->
                        AppNavigator.navigateTo(Screen.ImageViewer(imageUrl))
                    }
                )
            }
            is Screen.ArtistProfile -> {
                val artistTokenStore: ArtistTokenStore = org.koin.compose.koinInject()
                val artistKey = "profile-${artistTokenStore.getArtistId()}"
                val viewModel: ArtistProfileViewModel = koinViewModel(key = artistKey)
                val dashboardViewModel: ArtistDashboardViewModel = koinViewModel(
                    key = "dashboard-${artistTokenStore.getArtistId()}"
                )
                ArtistProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        AppNavigator.goBack()
                    },
                    onLogout = {
                        dashboardViewModel.switchToUserAccount()
                    }
                )
            }
            is Screen.CardOrder -> {
                val viewModel: CardOrderViewModel = koinViewModel(
                    key = "card-order-${screen.cardId}-${screen.isSample}-${System.nanoTime()}",
                    parameters = { parametersOf(screen.cardId, screen.cardName, screen.price, screen.minQty, screen.isSample, screen.availableSizes) }
                )
                CardOrderScreen(viewModel = viewModel)
            }
            is Screen.WriteReview -> {
                val viewModel: WriteReviewViewModel = koinViewModel(
                    key = "write-review-${screen.cardId}-${screen.orderId}",
                    parameters = { parametersOf(screen.cardId, screen.orderId) }
                )
                WriteReviewScreen(viewModel = viewModel)
            }
            is Screen.CardOrderHistory -> {
                val viewModel: CardOrderHistoryViewModel = koinViewModel(
                    key = "card-order-history"
                )
                CardOrderHistoryScreen(viewModel = viewModel)
            }
            is Screen.CardOrderDetail -> {
                val viewModel: CardOrderDetailViewModel = koinViewModel(
                    key = "card-order-detail-${screen.orderId}",
                    parameters = { parametersOf(screen.orderId) }
                )
                CardOrderDetailScreen(viewModel = viewModel)
            }
            is Screen.Saved -> {
                val viewModel: FavouritesViewModel = koinInject()
                SavedScreen(viewModel = viewModel)
            }
            is Screen.ImageViewer -> {
                ImageViewerScreen(imageUrl = screen.imageUrl)
            }
            is Screen.ForgotPassword -> {
                val viewModel: ForgotPasswordViewModel = koinViewModel(
                    key = "forgot-password-${System.nanoTime()}"
                )
                ForgotPasswordScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = {
                        AppNavigator.goBack()
                    }
                )
            }
            is Screen.Search -> {
                SearchScreen()
            }
        }
    }
}
