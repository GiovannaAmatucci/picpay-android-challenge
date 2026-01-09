package com.giovanna.amatucci.desafio_android_picpay.domain.repository

import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper

interface ContactsRepository {
    suspend fun getUsers(forceRefresh: Boolean): ResultWrapper<List<UserInfo>>
}