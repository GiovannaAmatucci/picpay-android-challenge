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

        userDao.getAllUsers().first().let { localData ->
            if (!forceRefresh && localData.isNotEmpty())
                logWriter.d(tag, LogMessages.REPO_CACHE_SUCCESS)
            ResultWrapper.Success(localData.toDomainList())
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
                userDao.clearAll()
                userDao.saveUsers(remoteResult.value.toEntityList())
            } else {
                logWriter.w(tag, LogMessages.REPO_NETWORK_FAILURE)
            }
        }
    }
    private suspend fun fetchFromCache(): ResultWrapper<List<UserInfo>> {
        userDao.getAllUsers().first().let { localUsers ->
            return if (localUsers.isNotEmpty()) {
                logWriter.d(tag, LogMessages.REPO_FETCH_CACHE_SUCCESS)
                ResultWrapper.Success(localUsers.toDomainList())
            } else {
                logWriter.e(tag, LogMessages.REPO_FETCH_CACHE_ERROR)
                ResultWrapper.NetworkError
            }
        }
    }
    private suspend fun handleFallback(e: Exception): ResultWrapper<List<UserInfo>> {
        userDao.getAllUsers().first().let { cachedData ->
            return if (cachedData.isNotEmpty()) {
                logWriter.w(tag, LogMessages.REPO_FALLBACK_SUCCESS)
                ResultWrapper.Success(cachedData.toDomainList())
            } else {
                logWriter.e(tag, LogMessages.REPO_CRITICAL_ERROR)
                ResultWrapper.GenericError(e.message?.toInt())
            }
        }
    }
}