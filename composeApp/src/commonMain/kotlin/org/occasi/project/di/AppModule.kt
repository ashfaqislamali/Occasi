package org.occasi.project.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.repository.HennaArtistRepositoryImpl
import org.occasi.project.data.repository.HennaDesignRepositoryImpl
import org.occasi.project.data.repository.UserRepositoryImpl
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.domain.repository.HennaDesignRepository
import org.occasi.project.domain.repository.UserRepository
import org.occasi.project.domain.usecase.CreateUserUseCase
import org.occasi.project.domain.usecase.GetHennaArtistsUseCase
import org.occasi.project.domain.usecase.GetHennaDesignsUseCase
import org.occasi.project.domain.usecase.RegisterUserUseCase
import org.occasi.project.presentation.auth.AuthViewModel
import org.occasi.project.presentation.designs.HennaDesignsViewModel
import org.occasi.project.presentation.henna.HennaArtistsViewModel

val appModule = module {
    // Network
    singleOf(::ApiClient)

    // Repositories
    singleOf(::UserRepositoryImpl) bind UserRepository::class
    singleOf(::HennaArtistRepositoryImpl) bind HennaArtistRepository::class
    singleOf(::HennaDesignRepositoryImpl) bind HennaDesignRepository::class

    // UseCases
    singleOf(::CreateUserUseCase)
    singleOf(::RegisterUserUseCase)
    singleOf(::GetHennaArtistsUseCase)
    singleOf(::GetHennaDesignsUseCase)

    // ViewModels
    viewModelOf(::AuthViewModel)
    viewModelOf(::HennaArtistsViewModel)
    viewModelOf(::HennaDesignsViewModel)
}
