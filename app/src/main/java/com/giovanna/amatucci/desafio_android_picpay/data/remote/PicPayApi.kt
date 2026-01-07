package com.giovanna.amatucci.desafio_android_picpay.data.remote

import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.domain.model.User
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import java.io.IOException

interface PicPayApi {
    suspend fun getUsers(): ResultWrapper<List<User>>
}

class PicPayApiImpl(private val client: PicPayHttpClient) : PicPayApi {
    override suspend fun getUsers(): ResultWrapper<List<User>> {
        return try {
            val response = client().get("users")

            if (response.status.isSuccess()) {
                ResultWrapper.Success(response.body<List<User>>())
            } else {
                ResultWrapper.GenericError(response.status.value, "Erro no servidor")
            }
        } catch (e: ClientRequestException) {
            ResultWrapper.GenericError(e.response.status.value, e.message)
        } catch (e: IOException) {
            ResultWrapper.NetworkError
        } catch (e: Exception) {
            ResultWrapper.GenericError(null, e.message ?: "Erro desconhecido")
        }
    }
}