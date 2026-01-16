package com.giovanna.amatucci.desafio_android_picpay.di

import android.app.Application
import android.content.Context
import com.giovanna.amatucci.desafio_android_picpay.PicPayApplication
import org.junit.Test
import org.koin.dsl.module
import org.koin.test.verify.verify

class KoinModuleTest {

    @Test
    fun checkAllModules() {
        val koinModule = module {
            includes(appModule)
        }
        koinModule.verify(
            extraTypes = listOf(
                Context::class, Application::class, PicPayApplication::class
            )
        )
    }
}