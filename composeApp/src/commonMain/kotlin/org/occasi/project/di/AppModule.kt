package org.occasi.project.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.repository.UserRepositoryImpl
import org.occasi.project.domain.repository.UserRepository
import org.occasi.project.domain.usecase.CreateUserUseCase

val appModule = module {
    // Network
    singleOf(::ApiClient)

    // Repositories
    singleOf(::UserRepositoryImpl) bind UserRepository::class

    // UseCases
    singleOf(::CreateUserUseCase)

    // ViewModels
    // viewModelOf(::HomeViewModel) 
}
