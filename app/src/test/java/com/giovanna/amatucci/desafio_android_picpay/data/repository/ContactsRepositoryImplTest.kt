package com.giovanna.amatucci.desafio_android_picpay.data.repository

import com.giovanna.amatucci.desafio_android_picpay.data.local.db.dao.ContactUserDao
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.model.ContactUserEntity
import com.giovanna.amatucci.desafio_android_picpay.data.remote.api.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.data.remote.model.UserResponse
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactsRepositoryImplTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: ContactsRepositoryImpl
    private val api: PicPayApi = mockk()
    private val dao: ContactUserDao = mockk(relaxed = true)
    private val logWriter: LogWriter = mockk(relaxed = true)

    @Before
    fun setup() {
        repository = ContactsRepositoryImpl(api, dao, testDispatcher, logWriter)
    }

    @Test
    fun `getUsers - WHEN cache is empty and API fails - THEN should emit empty cache FIRST and NetworkError SECOND`() =
        runTest(testDispatcher) {
            // GIVEN
            coEvery { dao.getAllUsers() } returns flowOf(emptyList())
            coEvery { api.getUsers() } coAnswers {
                delay(10)
                ResultWrapper.NetworkError
            }

            // WHEN
            val results = mutableListOf<ResultWrapper<List<UserInfo>>>()

            backgroundScope.launch(testDispatcher) {
                repository.getUsers(forceRefresh = false).toList(results)
            }
            testScheduler.advanceTimeBy(100)

            // THEN
            println("Resultados Teste 1: $results")

            assertTrue("Deveria ter 2 emissões", results.size >= 2)
            assertTrue("1o deve ser Cache", results[0] is ResultWrapper.Success)
            assertTrue("2o deve ser Erro API", results[1] is ResultWrapper.NetworkError)
        }

    @Test
    fun `getUsers - WHEN cache has data and refresh is forced - THEN it should emit cache AND error`() =
        runTest(testDispatcher) {
            // GIVEN
            val localData = listOf(ContactUserEntity(1, "Gio", "img", "gio"))
            coEvery { dao.getAllUsers() } returns flowOf(localData)

            coEvery { api.getUsers() } coAnswers {
                delay(10)
                ResultWrapper.NetworkError
            }

            // WHEN
            val results = mutableListOf<ResultWrapper<List<UserInfo>>>()
            backgroundScope.launch(testDispatcher) {
                repository.getUsers(forceRefresh = true).toList(results)
            }

            testScheduler.advanceTimeBy(100)

            // THEN
            println("Resultados Teste 2: $results")
            assertTrue(results.size >= 2)

            val firstEmission = results[0]
            assertTrue(firstEmission is ResultWrapper.Success)
            assertEquals("Gio", (firstEmission as ResultWrapper.Success).value[0].name)

            assertTrue(results[1] is ResultWrapper.NetworkError)
        }

    @Test
    fun `getUsers - WHEN API returns success - THEN it should save to the database`() =
        runTest(testDispatcher) {
            // GIVEN
            val apiResponse = listOf(
                UserResponse(
                    id = 1, name = "Teste", username = "test", img = "url"
                )
            )

            coEvery { dao.getAllUsers() } returns flowOf(emptyList())

            coEvery { api.getUsers() } coAnswers {
                delay(10)
                ResultWrapper.Success(apiResponse)
            }

            // WHEN
            backgroundScope.launch(testDispatcher) {
                repository.getUsers(forceRefresh = true).collect {}
            }

            testScheduler.advanceTimeBy(100)

            // THEN
            coVerify(exactly = 1) { dao.updateContacts(any()) }
        }
}