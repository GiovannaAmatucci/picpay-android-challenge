package com.giovanna.amatucci.desafio_android_picpay.di

import androidx.room.Room
import com.giovanna.amatucci.desafio_android_picpay.BuildConfig
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.AppDatabase
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayApiImpl
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayHttpClient
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayHttpClientImpl
import com.giovanna.amatucci.desafio_android_picpay.data.repository.ContactsRepositoryImpl
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.ContactsRepository
import com.giovanna.amatucci.desafio_android_picpay.domain.usecase.FetchContactsUseCase
import com.giovanna.amatucci.desafio_android_picpay.domain.usecase.FetchContactsUseCaseImpl
import com.giovanna.amatucci.desafio_android_picpay.presentation.feature.ContactsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {
    single {
        Room.databaseBuilder(
            androidContext(), AppDatabase::class.java, "picpay_contacts_db"
        ).build()
    }
    single { get<AppDatabase>().contactUserDao() }
    single<PicPayHttpClient> {
        PicPayHttpClientImpl(baseUrl = BuildConfig.BASE_URL)
    }
    single<PicPayApi> { PicPayApiImpl(get()) }
}

val domainModule = module {
    single<ContactsRepository> { ContactsRepositoryImpl(get(), get()) }
    factory<FetchContactsUseCase> {
        FetchContactsUseCaseImpl(get())
    }
}

val presentationModule = module {
    viewModel { ContactsViewModel(get()) }

}

val appModule = listOf(dataModule, domainModule, presentationModule)
