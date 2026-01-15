package com.giovanna.amatucci.desafio_android_picpay.domain.usecase

import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.ContactsRepository
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FetchContactsUseCaseImplTest {
    private val repository: ContactsRepository = mockk()
    private val useCase = FetchContactsUseCaseImpl(repository)

    @Test
    fun `invoke - WHEN called with forceRefresh true - THEN it must pass a parameter to the repository`() {
        // GIVEN
        every { repository.getUsers(any()) } returns flowOf(ResultWrapper.Success(emptyList()))

        // WHEN
        useCase(forceRefresh = true)

        // THEN
        verify(exactly = 1) { repository.getUsers(forceRefresh = true) }
    }

    @Test
    fun `invoke - WHEN called with forceRefresh false - THEN it must pass a parameter to the repository`() {
        // GIVEN
        every { repository.getUsers(any()) } returns flowOf(ResultWrapper.Success(emptyList()))

        // WHEN
        useCase(forceRefresh = false)

        // THEN
        verify(exactly = 1) { repository.getUsers(forceRefresh = false) }
    }

    @Test
    fun `invoke - MUST return exactly the stream emitted by the repository`() = runTest {
        // GIVEN
        val expectedData = listOf(
            UserInfo(1, "Giovanna", "url", "user1"), UserInfo(2, "Amatucci", "url", "user2")
        )
        val expectedResult = ResultWrapper.Success(expectedData)

        every { repository.getUsers(any()) } returns flowOf(expectedResult)

        // WHEN
        val resultFlow = useCase(false)
        val emittedItem = resultFlow.first()

        // THEN
        assertEquals(expectedResult, emittedItem)
    }
}