package com.giovanna.amatucci.desafio_android_picpay.data.repository

import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.domain.model.User
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.UserRepository

class UserRepositoryImpl(
    private val api: PicPayApi
) : UserRepository {
    override suspend fun getUsers(): ResultWrapper<List<User>> = api.getUsers()
}