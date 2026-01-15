package com.giovanna.amatucci.desafio_android_picpay.di

import androidx.room.Room
import com.giovanna.amatucci.desafio_android_picpay.BuildConfig
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.AppDatabase
import com.giovanna.amatucci.desafio_android_picpay.data.remote.api.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.data.remote.api.PicPayApiImpl
import com.giovanna.amatucci.desafio_android_picpay.data.remote.network.PicPayHttpClient
import com.giovanna.amatucci.desafio_android_picpay.data.repository.ContactsRepositoryImpl
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.ContactsRepository
import com.giovanna.amatucci.desafio_android_picpay.domain.usecase.FetchContactsUseCase
import com.giovanna.amatucci.desafio_android_picpay.domain.usecase.FetchContactsUseCaseImpl
import com.giovanna.amatucci.desafio_android_picpay.presentation.feature.ContactsViewModel
import com.giovanna.amatucci.desafio_android_picpay.util.ConnectivityObserver
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.NetworkConnectivityObserver
import com.giovanna.amatucci.desafio_android_picpay.util.TimberLogWriter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            BuildConfig.DATABASE_NAME
        ).build()
    }
    single { get<AppDatabase>().contactUserDao() }
    single { PicPayHttpClient(baseUrl = BuildConfig.BASE_URL, get()) }
    single<PicPayApi> { PicPayApiImpl(get(), get()) }
}

val domainModule = module {
    single<ContactsRepository> { ContactsRepositoryImpl(get(), get(), get(), get()) }
    factory<FetchContactsUseCase> { FetchContactsUseCaseImpl(get()) }
}

val presentationModule = module {
    viewModel { ContactsViewModel(get(), get(), get()) }
}

val coreModule = module {
    single<LogWriter> { TimberLogWriter() }
    single<ConnectivityObserver> { NetworkConnectivityObserver(androidContext()) }
    single<CoroutineDispatcher> { Dispatchers.IO }
}

val appModule = listOf(dataModule, domainModule, presentationModule, coreModule)
