package com.giovanna.amatucci.desafio_android_picpay.di

import com.giovanna.amatucci.desafio_android_picpay.BuildConfig
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayApiImpl
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayHttpClient
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayHttpClientImpl
import com.giovanna.amatucci.desafio_android_picpay.data.repository.UserRepositoryImpl
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.UserRepository
import com.giovanna.amatucci.desafio_android_picpay.presentation.UserViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<PicPayHttpClient> {
        PicPayHttpClientImpl(baseUrl = BuildConfig.BASE_URL)
    }
    single<PicPayApi> { PicPayApiImpl(get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
    viewModel { UserViewModel(get()) }
}
