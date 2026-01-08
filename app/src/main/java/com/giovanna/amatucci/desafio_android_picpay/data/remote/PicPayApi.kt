package com.giovanna.amatucci.desafio_android_picpay.data.remote

import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import timber.log.Timber
import java.io.IOException

interface PicPayApi {
    suspend fun getUsers(): ResultWrapper<List<UserResponse>>
}

class PicPayApiImpl(private val client: PicPayHttpClient) : PicPayApi {
    override suspend fun getUsers(): ResultWrapper<List<UserResponse>> {
        return try {
            val response = client().get("users")
            if (response.status.isSuccess()) {
                Timber.d("getUsers: success")
                ResultWrapper.Success(response.body<List<UserResponse>>())
            } else {
                Timber.e("getUsers: error")
                ResultWrapper.GenericError(response.status.value, "Erro no servidor")
            }
        } catch (e: ClientRequestException) {
            Timber.e(e,"getUsers: Client Request Exception")
            ResultWrapper.GenericError(e.response.status.value, e.message)
        } catch (e: IOException) {
            Timber.e("getUsers: IOException")
            ResultWrapper.GenericError(null, e.message ?: "Erro de rede")
        } catch (e: Exception) {
            Timber.e(e,"getUsers: Exception")
            ResultWrapper.GenericError(null, e.message ?: "Erro desconhecido")
        }
    }
}