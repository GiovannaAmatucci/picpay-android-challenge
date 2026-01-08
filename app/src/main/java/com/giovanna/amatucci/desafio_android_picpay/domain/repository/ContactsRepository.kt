package com.giovanna.amatucci.desafio_android_picpay.domain.repository

import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo

interface ContactsRepository {
    suspend fun getUsers(forceRefresh: Boolean): ResultWrapper<List<UserInfo>>
}