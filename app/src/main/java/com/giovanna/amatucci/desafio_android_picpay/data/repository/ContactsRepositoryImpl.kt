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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class ContactsRepositoryImpl(
    private val api: PicPayApi,
    private val userDao: ContactUserDao, private val ioDispatcher: CoroutineDispatcher,
    private val logWriter: LogWriter
) : ContactsRepository {
    private val tag = TAG.REPO_TAG

    override fun getUsers(forceRefresh: Boolean): Flow<ResultWrapper<List<UserInfo>>> = flow {
        val localUsers = userDao.getAllUsers().first()
        if (localUsers.isNotEmpty()) {
            emit(ResultWrapper.Success(localUsers.toDomainList()))
        }
        val shouldFetch = forceRefresh || localUsers.isEmpty()

        if (shouldFetch) {
            logWriter.d(tag, LogMessages.REPO_NETWORK_START)
            api.getUsers().let { apiResult ->
                when (apiResult) {
                    is ResultWrapper.Success -> {
                        logWriter.d(tag, LogMessages.REPO_NETWORK_SUCCESS)
                        userDao.updateContacts(apiResult.value.toEntityList())
                    }

                    is ResultWrapper.GenericError -> {
                        logWriter.e(tag, LogMessages.REPO_API_ERROR)
                        emit(ResultWrapper.GenericError(apiResult.code, apiResult.message))
                        if (localUsers.isEmpty()) {
                            return@flow
                        }
                    }

                    is ResultWrapper.NetworkError -> {
                        logWriter.e(
                            tag,
                            LogMessages.REPO_NETWORK_FAILURE.format(apiResult.hashCode())
                        )
                        emit(ResultWrapper.NetworkError)
                        if (localUsers.isEmpty()) {
                            return@flow
                        }
                    }
                }
            }
            emitAll(
                userDao.getAllUsers().map {
                    logWriter.d(tag, LogMessages.REPO_CACHE_SUCCESS)
                    ResultWrapper.Success(it.toDomainList())
                }
            )
        }
    }.flowOn(ioDispatcher)
}