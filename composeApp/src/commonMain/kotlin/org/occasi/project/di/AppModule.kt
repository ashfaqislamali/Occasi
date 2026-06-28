package org.occasi.project.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlinx.serialization.json.Json
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.CardOrderApiService
import org.occasi.project.data.remote.CardOrderApiServiceImpl
import org.occasi.project.data.remote.CardReviewApiService
import org.occasi.project.data.remote.CardReviewApiServiceImpl
import org.occasi.project.data.remote.InvitationCardsApiService
import org.occasi.project.data.remote.InvitationCardsApiServiceImpl
import org.occasi.project.data.local.FavouritesLocalDataSource
import org.occasi.project.data.repository.ArtistAuthRepositoryImpl
import org.occasi.project.data.repository.AuthRepositoryImpl
import org.occasi.project.data.repository.BookingRepositoryImpl
import org.occasi.project.data.repository.FavouritesRepositoryImpl
import org.occasi.project.data.repository.HennaArtistRepositoryImpl
import org.occasi.project.data.repository.ImageUploadRepositoryImpl
import org.occasi.project.data.repository.HennaDesignRepositoryImpl
import org.occasi.project.data.repository.InvitationCardsRepositoryImpl
import org.occasi.project.data.repository.TagRepositoryImpl
import org.occasi.project.data.repository.UserRepositoryImpl
import org.occasi.project.domain.repository.ArtistAuthRepository
import org.occasi.project.domain.repository.AuthRepository
import org.occasi.project.domain.repository.BookingRepository
import org.occasi.project.domain.repository.FavouritesRepository
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.domain.repository.HennaDesignRepository
import org.occasi.project.domain.repository.ImageUploadRepository
import org.occasi.project.domain.repository.InvitationCardsRepository
import org.occasi.project.domain.repository.TagRepository
import org.occasi.project.domain.repository.UserRepository
import org.occasi.project.domain.usecase.CancelBookingUseCase
import org.occasi.project.domain.usecase.CheckSessionUseCase
import org.occasi.project.domain.usecase.CreateBookingUseCase
import org.occasi.project.domain.usecase.CreateUserUseCase
import org.occasi.project.domain.usecase.GetBookingUseCase
import org.occasi.project.domain.usecase.GetHennaArtistByIdUseCase
import org.occasi.project.domain.usecase.GetHennaArtistsUseCase
import org.occasi.project.domain.usecase.GetHennaDesignByIdUseCase
import org.occasi.project.domain.usecase.GetHennaDesignsUseCase
import org.occasi.project.domain.usecase.GetInvitationCardByIdUseCase
import org.occasi.project.domain.usecase.GetUserBookingsUseCase
import org.occasi.project.domain.usecase.GoogleSignInUseCase
import org.occasi.project.domain.usecase.LogoutUseCase
import org.occasi.project.domain.usecase.RegisterUserUseCase
import org.occasi.project.domain.usecase.SendOtpUseCase
import org.occasi.project.domain.usecase.VerifyOtpUseCase
import org.occasi.project.domain.usecase.VerifyPaymentUseCase
import org.occasi.project.presentation.auth.AuthViewModel
import org.occasi.project.presentation.auth.OtpViewModel
import org.occasi.project.presentation.artist.ArtistDashboardViewModel
import org.occasi.project.presentation.artist.ArtistLoginViewModel
import org.occasi.project.presentation.artist.ArtistProfileViewModel
import org.occasi.project.presentation.artist.ForgotPasswordViewModel
import org.occasi.project.presentation.bookingcreation.BookingCreationViewModel
import org.occasi.project.presentation.customizebooking.CustomizeBookingViewModel
import org.occasi.project.presentation.bookingdetail.BookingDetailViewModel
import org.occasi.project.presentation.bookingdetails.BookingViewModel
import org.occasi.project.presentation.cardorder.CardOrderViewModel
import org.occasi.project.presentation.writereview.WriteReviewViewModel
import org.occasi.project.presentation.orderhistory.CardOrderHistoryViewModel
import org.occasi.project.presentation.orderdetail.CardOrderDetailViewModel
import org.occasi.project.presentation.designs.DesignDetailViewModel
import org.occasi.project.presentation.designs.HennaDesignsViewModel
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.henna.ArtistDetailViewModel
import org.occasi.project.presentation.henna.HennaArtistsViewModel
import org.occasi.project.presentation.invitation.InvitationCardDetailViewModel
import org.occasi.project.presentation.invitation.InvitationCardsViewModel
import org.occasi.project.presentation.myservices.MyServicesViewModel
import org.occasi.project.platform.ImageCompressor
import org.occasi.project.presentation.onboarding.OnboardingViewModel
import org.occasi.project.presentation.profile.ProfileViewModel
import org.occasi.project.presentation.splash.SplashViewModel
import org.occasi.project.presentation.search.SearchViewModel

val appModule = module {
    // Serialization
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }

    // Network
    singleOf(::ApiClient)

    // Platform Services
    singleOf(::ImageCompressor)

    // API Services
    single<InvitationCardsApiService> { InvitationCardsApiServiceImpl(get()) }
    single<CardOrderApiService> { CardOrderApiServiceImpl(get()) }
    single<CardReviewApiService> { CardReviewApiServiceImpl(get()) }

    // Local Data Sources
    single { FavouritesLocalDataSource(get()) }

    // Repositories
    singleOf(::UserRepositoryImpl) bind UserRepository::class
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    singleOf(::ArtistAuthRepositoryImpl) bind ArtistAuthRepository::class
    singleOf(::HennaArtistRepositoryImpl) bind HennaArtistRepository::class
    singleOf(::HennaDesignRepositoryImpl) bind HennaDesignRepository::class
    singleOf(::InvitationCardsRepositoryImpl) bind InvitationCardsRepository::class
    singleOf(::TagRepositoryImpl) bind TagRepository::class
    singleOf(::BookingRepositoryImpl) bind BookingRepository::class
    singleOf(::ImageUploadRepositoryImpl) bind ImageUploadRepository::class
    singleOf(::FavouritesRepositoryImpl) bind FavouritesRepository::class

    // UseCases
    singleOf(::CreateBookingUseCase)
    singleOf(::VerifyPaymentUseCase)
    singleOf(::CancelBookingUseCase)
    singleOf(::GetBookingUseCase)
    singleOf(::GetUserBookingsUseCase)
    singleOf(::CreateUserUseCase)
    singleOf(::RegisterUserUseCase)
    singleOf(::SendOtpUseCase)
    singleOf(::VerifyOtpUseCase)
    singleOf(::GoogleSignInUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::CheckSessionUseCase)
    singleOf(::GetHennaArtistsUseCase)
    singleOf(::GetHennaDesignsUseCase)
    singleOf(::GetHennaDesignByIdUseCase)
    singleOf(::GetHennaArtistByIdUseCase)
    singleOf(::GetInvitationCardByIdUseCase)

    // ViewModels
    viewModelOf(::AuthViewModel)
    viewModelOf(::HennaArtistsViewModel)
    viewModelOf(::HennaDesignsViewModel)
    viewModelOf(::InvitationCardsViewModel)
    viewModelOf(::SplashViewModel)
    viewModelOf(::MyServicesViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::SearchViewModel)

    // Shared ViewModel — single instance so all screens observe the same favourite state
    single { FavouritesViewModel(get(), get(), get()) }

    // Artist ViewModels — factory scope so fresh instance per navigation
    viewModel { OnboardingViewModel(get(), get(), get()) }
    viewModel { ArtistLoginViewModel(get(), get()) }
    viewModel { ArtistDashboardViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { ArtistProfileViewModel(get(), get(), get(), get(), get()) }
    viewModel { ForgotPasswordViewModel(get()) }

    // Parameterized ViewModels
    viewModel { (bookingId: Long) -> BookingDetailViewModel(bookingId, get(), get()) }
    viewModel { (phone: String) -> OtpViewModel(get(), get(), get(), get()) }
    viewModel { (designId: Long) -> DesignDetailViewModel(designId, get(), get(), get()) }
    viewModel { (artistId: Long) -> ArtistDetailViewModel(artistId, get(), get(), get()) }
    viewModel { (primaryDesignId: Long, artistId: Long?) ->
        CustomizeBookingViewModel(primaryDesignId, artistId, get(), get(), get(), get())
    }
    viewModel { (cardId: Long) -> InvitationCardDetailViewModel(cardId, get(), get(), get(), get(), get()) }
    viewModel { (designId: Long, artistId: Long, price: Int) ->
        BookingViewModel(designId, artistId, price, get(), get())
    }
    viewModel { params ->
        BookingCreationViewModel(
            handDesignId = params.values.getOrNull(0) as? Long,
            feetDesignId = params.values.getOrNull(1) as? Long,
            handCoverage = params.values.getOrNull(2) as? String,
            artistId = params[3],
            price = params[4],
            designName = params.values.getOrNull(5) as? String,
            artistName = params[6],
            complexity = params[7],
            designImageUrl = (params.values.getOrNull(8) as? String) ?: "",
            createBookingUseCase = get(),
            getDesignByIdUseCase = get()
        )
    }
    viewModel { params ->
        CardOrderViewModel(
            cardId = params[0],
            cardName = params[1],
            price = params[2],
            minQty = params[3],
            isSample = params[4],
            availableSizes = params[5],
            cardOrderApiService = get(),
            tokenStore = get(),
            userRepository = get(),
            authRepository = get()
        )
    }
    viewModel { params ->
        WriteReviewViewModel(
            cardId = params[0],
            orderId = params[1],
            cardReviewApiService = get()
        )
    }
    viewModel { CardOrderHistoryViewModel(get(), get()) }
    viewModel { params ->
        CardOrderDetailViewModel(
            orderId = params[0],
            cardOrderApiService = get()
        )
    }
}
