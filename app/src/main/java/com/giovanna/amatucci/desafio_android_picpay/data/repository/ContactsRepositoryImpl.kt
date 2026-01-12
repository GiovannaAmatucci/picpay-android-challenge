package com.giovanna.amatucci.desafio_android_picpay.data.repository

import com.giovanna.amatucci.desafio_android_picpay.data.local.db.dao.ContactUserDao
import com.giovanna.amatucci.desafio_android_picpay.data.remote.api.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.data.remote.mapper.toDomainList
import com.giovanna.amatucci.desafio_android_picpay.data.remote.mapper.toEntityList
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.ContactsRepository
import com.giovanna.amatucci.desafio_android_picpay.util.LogMessages
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.util.TAG
import kotlinx.coroutines.flow.first

class ContactsRepositoryImpl(
    private val api: PicPayApi,
    private val userDao: ContactUserDao,
    private val logWriter: LogWriter
) : ContactsRepository {
    private val tag = TAG.REPO_TAG

    override suspend fun getUsers(forceRefresh: Boolean): ResultWrapper<List<UserInfo>> {
        logWriter.d(tag, LogMessages.REPO_GET_USERS_START.format(forceRefresh))

        val cachedData = userDao.getAllUsers().first()
        if (!forceRefresh && cachedData.isNotEmpty()) {
            logWriter.d(tag, LogMessages.REPO_CACHE_SUCCESS)
            return ResultWrapper.Success(cachedData.toDomainList())
        }

        return try {
            logWriter.d(tag, LogMessages.REPO_NETWORK_START)
            refreshCacheFromNetwork()
            fetchFromCache()
        } catch (e: Exception) {
            handleFallback(e)
        }
    }

    private suspend fun refreshCacheFromNetwork() {
        api.getUsers().let { remoteResult ->
            if (remoteResult is ResultWrapper.Success) {
                logWriter.d(tag, LogMessages.REPO_NETWORK_SUCCESS)
                userDao.updateContacts(remoteResult.value.toEntityList())
            } else {
                logWriter.w(tag, LogMessages.REPO_NETWORK_FAILURE)
            }
        }
    }

    private suspend fun handleFallback(e: Exception): ResultWrapper<List<UserInfo>> {
        val cachedData = userDao.getAllUsers().first()
        return if (cachedData.isNotEmpty()) {
            logWriter.w(tag, LogMessages.REPO_FALLBACK_SUCCESS)
            ResultWrapper.Success(cachedData.toDomainList())
        } else {
            logWriter.e(tag, LogMessages.REPO_CRITICAL_ERROR)
            ResultWrapper.GenericError(null, e.message)
        }
    }
    private suspend fun fetchFromCache(): ResultWrapper<List<UserInfo>> {
        val localUsers = userDao.getAllUsers().first()
        return if (localUsers.isNotEmpty()) {
            ResultWrapper.Success(localUsers.toDomainList())
        } else {
            ResultWrapper.NetworkError
        }
    }
}