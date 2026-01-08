package com.giovanna.amatucci.desafio_android_picpay.data.repository

import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.ContactUserDao
import com.giovanna.amatucci.desafio_android_picpay.data.remote.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.data.remote.mapper.toDomainList
import com.giovanna.amatucci.desafio_android_picpay.data.remote.mapper.toEntityList
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.ContactsRepository
import kotlinx.coroutines.flow.first
import timber.log.Timber

class ContactsRepositoryImpl(private val api: PicPayApi, private val userDao: ContactUserDao) :
    ContactsRepository {
    override suspend fun getUsers(forceRefresh: Boolean): ResultWrapper<List<UserInfo>> {
        userDao.getAllUsers().first().let { localData ->
            if (!forceRefresh && localData.isNotEmpty()) Timber.d("getUsers: success")
            ResultWrapper.Success(localData.toDomainList())
        }
        return try {
            refreshCacheFromNetwork()
            fetchFromCache()
        } catch (e: Exception) {
            Timber.e(e, "getUsers:Exception")
            handleFallback(e)
        }
    }

    private suspend fun refreshCacheFromNetwork() {
        api.getUsers().let { remoteResult ->
            Timber.d("refreshCacheFromNetwork: success")
            if (remoteResult is ResultWrapper.Success) {
                userDao.clearAll()
                userDao.saveUsers(remoteResult.value.toEntityList())
            }
        }
    }

    private suspend fun fetchFromCache(): ResultWrapper<List<UserInfo>> {
        userDao.getAllUsers().first().let { localUsers ->
            return if (localUsers.isNotEmpty()) {
                Timber.d("fetchFromCache: success")
                ResultWrapper.Success(localUsers.toDomainList())
            } else {
                Timber.e("fetchFromCache: error")
                ResultWrapper.NetworkError
            }
        }
    }

    private suspend fun handleFallback(e: Exception): ResultWrapper<List<UserInfo>> {
        userDao.getAllUsers().first().let { cachedData ->
            return if (cachedData.isNotEmpty()) {
                Timber.d("handleFallback: success")
                ResultWrapper.Success(cachedData.toDomainList())
            } else {
                Timber.e("handleFallback: error")
                ResultWrapper.GenericError(e.message?.toInt())
            }
        }
    }
}