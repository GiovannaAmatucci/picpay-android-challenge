package com.giovanna.amatucci.desafio_android_picpay.domain.repository

import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.domain.model.User

interface UserRepository {
    suspend fun getUsers(): ResultWrapper<List<User>>
}