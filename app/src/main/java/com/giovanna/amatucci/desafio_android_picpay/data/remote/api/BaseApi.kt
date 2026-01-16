package com.giovanna.amatucci.desafio_android_picpay.data.remote.api

import com.giovanna.amatucci.desafio_android_picpay.util.LogMessages
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.util.TAG
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException

abstract class BaseApi(
    private val logWriter: LogWriter,
    private val tag: String = TAG.PICPAY_API_TAG
) {
    protected suspend fun <T> safeApiCall(
        call: suspend () -> HttpResponse,
        mapping: suspend (HttpResponse) -> T,
        errorLogMessage: String = LogMessages.API_GET_USERS_ERROR
    ): ResultWrapper<T> {
        return try {
            val response = call()
            if (response.status.isSuccess()) {
                val data = mapping(response)
                logWriter.d(tag, LogMessages.API_DATA_MAPPED)
                ResultWrapper.Success(data)
            } else {
                val statusCode = response.status.value
                logWriter.e(tag, errorLogMessage.format(statusCode))
                ResultWrapper.GenericError(statusCode, errorLogMessage.format(statusCode))
            }
        } catch (e: ClientRequestException) {
            logWriter.e(tag, LogMessages.API_GET_USERS_CLIENT_EXCEPTION.format(e.message))
            ResultWrapper.GenericError(e.response.status.value, e.message)
        } catch (e: UnknownHostException) {
            logWriter.w(tag, LogMessages.API_GET_USERS_NETWORK_ERROR)
            ResultWrapper.NetworkError
        } catch (e: ConnectException) {
            logWriter.w(tag, LogMessages.API_GET_USERS_CONNECT_EXCEPTION)
            ResultWrapper.NetworkError
        } catch (e: IOException) {
            logWriter.w(tag, LogMessages.API_GET_USERS_IO_EXCEPTION.format(e.message))
            ResultWrapper.GenericError(null, e.message)
        } catch (e: Exception) {
            logWriter.e(tag, LogMessages.API_GET_USERS_EXCEPTION.format(e.message))
            ResultWrapper.GenericError(null, e.message ?: LogMessages.API_GET_USERS_EXCEPTION)
        }
    }
}
