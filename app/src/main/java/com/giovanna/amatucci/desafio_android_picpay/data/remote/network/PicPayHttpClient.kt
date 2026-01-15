package com.giovanna.amatucci.desafio_android_picpay.data.remote.network

import com.giovanna.amatucci.desafio_android_picpay.BuildConfig
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.TAG
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class PicPayHttpClient(
    private val baseUrl: String, private val logWriter: LogWriter
) {
    private val client by lazy {
        HttpClient(Android) {
            install(HttpTimeout) {
                requestTimeoutMillis = BuildConfig.REQUEST_TIMEOUT
                connectTimeoutMillis = BuildConfig.CONNECT_TIMEOUT
            }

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
                logger = object : Logger {
                    override fun log(message: String) {
                        logWriter.d(TAG.NET_TAG, message)
                    }
                }
                level = if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.INFO
            }
        }
    }

    operator fun invoke(): HttpClient = client
}