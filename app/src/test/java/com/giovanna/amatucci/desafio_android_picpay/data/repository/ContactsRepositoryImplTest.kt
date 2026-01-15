package com.giovanna.amatucci.desafio_android_picpay.data.repository

import com.giovanna.amatucci.desafio_android_picpay.data.local.db.dao.ContactUserDao
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.model.ContactUserEntity
import com.giovanna.amatucci.desafio_android_picpay.data.remote.api.PicPayApi
import com.giovanna.amatucci.desafio_android_picpay.data.remote.model.UserResponse
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactsRepositoryImplTest {
    private lateinit var repository: ContactsRepositoryImpl
    private val api: PicPayApi = mockk()
    private val dao: ContactUserDao = mockk(relaxed = true)
    private val logWriter: LogWriter = mockk(relaxed = true)
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        repository = ContactsRepositoryImpl(api, dao, testDispatcher, logWriter)
    }

    @Test
    fun `getUsers - WHEN cache is empty and API fails - THEN should throw NetworkError and terminate flow`() =
        runTest {
            // GIVEN
            coEvery { dao.getAllUsers() } returns flowOf(emptyList())
            coEvery { api.getUsers() } returns ResultWrapper.NetworkError
            // WHEN
            val results = repository.getUsers(forceRefresh = false).toList()

            // THEN
            assertEquals(1, results.size)
            assertTrue(results[0] is ResultWrapper.NetworkError)
        }

    @Test
    fun `getUsers - WHEN cache has data - THEN it should emit cache immediately`() = runTest {
        // GIVEN
        val localData = listOf(ContactUserEntity(1, "Gio", "img", "gio"))
        coEvery { dao.getAllUsers() } returns flowOf(localData)
        coEvery { api.getUsers() } returns ResultWrapper.NetworkError

        // WHEN
        val results = repository.getUsers(forceRefresh = false).toList()

        // THEN
        assertTrue(results.isNotEmpty())
        assertTrue(results[0] is ResultWrapper.Success)
        assertEquals("Gio", (results[0] as ResultWrapper.Success).value[0].name)
    }

    @Test
    fun `getUsers - WHEN API returns success - THEN it should save to the database and not output data directly from the API`() =
        runTest {
            // GIVEN
            val apiResponse = listOf(mockk<UserResponse>(relaxed = true))

            coEvery { dao.getAllUsers() } returns flowOf(emptyList())
            coEvery { api.getUsers() } returns ResultWrapper.Success(apiResponse)

            // WHEN
            repository.getUsers(forceRefresh = true).toList()

            // THEN
            coVerify(exactly = 1) { dao.updateContacts(any()) }
        }
}