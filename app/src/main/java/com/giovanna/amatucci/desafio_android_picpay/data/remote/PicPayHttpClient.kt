package com.giovanna.amatucci.desafio_android_picpay.data.remote

import com.giovanna.amatucci.desafio_android_picpay.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import timber.log.Timber

interface PicPayHttpClient {
    operator fun invoke(): HttpClient
}

class PicPayHttpClientImpl(private val baseUrl: String) : PicPayHttpClient {
    override operator fun invoke(): HttpClient = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
            url(baseUrl)
        }
        install(Logging) {
            level = if (BuildConfig.DEBUG_MODE) LogLevel.ALL else LogLevel.NONE
            logger = object : Logger {
                override fun log(message: String) {
                    if (BuildConfig.DEBUG_MODE) {
                        Timber.d(message)
                    }
                }
            }
        }
    }
}