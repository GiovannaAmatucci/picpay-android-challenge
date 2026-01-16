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
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

class ContactsRepositoryImpl(
    private val api: PicPayApi,
    private val userDao: ContactUserDao,
    private val ioDispatcher: CoroutineDispatcher,
    private val logWriter: LogWriter
) : ContactsRepository {
    private val tag = TAG.REPO_TAG

    override fun getUsers(forceRefresh: Boolean): Flow<ResultWrapper<List<UserInfo>>> =
        channelFlow {
            launch {
                userDao.getAllUsers().collect { entities ->
                    send(ResultWrapper.Success(entities.toDomainList()))
                }
            }
            try {
                val localData = userDao.getAllUsers().first()
                val shouldFetch = forceRefresh || localData.isEmpty()

                if (shouldFetch) {
                    logWriter.d(tag, LogMessages.REPO_NETWORK_START)
                    when (val apiResult = api.getUsers()) {
                        is ResultWrapper.Success -> {
                            logWriter.d(tag, LogMessages.REPO_NETWORK_SUCCESS)
                            userDao.updateContacts(apiResult.value.toEntityList())
                        }

                        is ResultWrapper.GenericError -> {
                            logWriter.e(tag, LogMessages.REPO_API_ERROR)
                            send(ResultWrapper.GenericError(apiResult.code, apiResult.message))
                        }

                        is ResultWrapper.NetworkError -> {
                            logWriter.e(tag, LogMessages.REPO_NETWORK_FAILURE)
                            send(ResultWrapper.NetworkError)
                        }
                    }
                }
            } catch (e: Exception) {
                logWriter.e(tag, LogMessages.REPO_CRITICAL_ERROR, e)
                send(ResultWrapper.GenericError(null, LogMessages.REPO_ERROR_DATA))
            }
        }.flowOn(ioDispatcher)
}