package com.giovanna.amatucci.desafio_android_picpay.domain.usecase

import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.ContactsRepository
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper

interface FetchContactsUseCase {
    suspend operator fun invoke(forceRefresh: Boolean): ResultWrapper<List<UserInfo>>
}

class FetchContactsUseCaseImpl(private val repository: ContactsRepository) : FetchContactsUseCase {
    override suspend fun invoke(forceRefresh: Boolean): ResultWrapper<List<UserInfo>> =
        repository.getUsers(forceRefresh = forceRefresh)
}


