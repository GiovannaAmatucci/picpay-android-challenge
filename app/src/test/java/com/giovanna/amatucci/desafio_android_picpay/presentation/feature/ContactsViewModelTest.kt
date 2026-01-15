package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import com.giovanna.amatucci.desafio_android_picpay.R
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.domain.usecase.FetchContactsUseCase
import com.giovanna.amatucci.desafio_android_picpay.util.ConnectivityObserver
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.MainDispatcherRule
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.util.UiText
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    private val fetchContactsUseCase: FetchContactsUseCase = mockk()
    private val connectivityObserver: ConnectivityObserver = mockk()
    private val logWriter: LogWriter = mockk(relaxed = true)
    private lateinit var viewModel: ContactsViewModel
    private val mockUser = UserInfo(id = 1, name = "Test", img = "url", username = "test")
    private fun createViewModel() {
        viewModel = ContactsViewModel(fetchContactsUseCase, connectivityObserver, logWriter)
    }

    @Test
    fun `init - SHOULD load contacts successfully - WHEN usecase returns success`() = runTest {
        // GIVEN
        val users = listOf(mockUser)
        every { fetchContactsUseCase(false) } returns flowOf(ResultWrapper.Success(users))
        every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Unavailable)

        // WHEN
        createViewModel()

        // THEN
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(users, state.users)

        verify {
            logWriter.d(any(), match {
                it.contains("loaded", ignoreCase = true) || it.contains(
                    "success",
                    ignoreCase = true
                )
            })
        }
    }

    @Test
    fun `init - SHOULD show network error - WHEN usecase returns NetworkError`() = runTest {
        // GIVEN
        every { fetchContactsUseCase(false) } returns flowOf(ResultWrapper.NetworkError)
        every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Unavailable)

        // WHEN
        createViewModel()

        // THEN
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.error is UiText.StringResource)
        assertEquals(R.string.error_network_message, (state.error as UiText.StringResource).resId)

        verify { logWriter.w(any(), any()) }
    }

    @Test
    fun `init - SHOULD show generic error - WHEN usecase returns GenericError`() = runTest {
        // GIVEN
        val errorCode = 500
        val errorMessage = "Server Error"
        val genericError = ResultWrapper.GenericError(errorCode, errorMessage)

        every { fetchContactsUseCase(false) } returns flowOf(genericError)
        every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Unavailable)

        // WHEN
        createViewModel()

        // THEN
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.error)
    }

    @Test
    fun `fetchContacts - SHOULD catch exception AND show default error - WHEN usecase throws`() =
        runTest {
            // GIVEN
            every { fetchContactsUseCase(false) } returns flow { throw RuntimeException("Crash!") }
            every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Unavailable)

            // WHEN
            createViewModel()

            // THEN
            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertFalse(state.isRefreshing)
            assertEquals(
                R.string.error_default_message, (state.error as UiText.StringResource).resId
            )
            verify { logWriter.e(any(), any(), any()) }
        }

    @Test
    fun `onEvent OnRefresh - SHOULD force refresh AND set isRefreshing true`() = runTest {
        // GIVEN
        coEvery { fetchContactsUseCase(false) } returns flowOf(ResultWrapper.Success(listOf(mockUser)))
        every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Unavailable)
        createViewModel()

        val newUsers = listOf(mockUser, mockUser)

        coEvery { fetchContactsUseCase(true) } returns flow {
            emit(ResultWrapper.Success(newUsers))
        }

        // WHEN
        viewModel.onEvent(ContactsUiEvent.OnRefresh)

        // THEN
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(newUsers, state.users)
        coVerify { fetchContactsUseCase(true) }
    }

    @Test
    fun `onEvent OnErrorConsumed - SHOULD clear error`() = runTest {
        // GIVEN
        every { fetchContactsUseCase(false) } returns flowOf(ResultWrapper.NetworkError)
        every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Unavailable)
        createViewModel()

        assertNotNull(viewModel.uiState.value.error)

        // WHEN
        viewModel.onEvent(ContactsUiEvent.OnErrorConsumed)

        // THEN
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `connectivity - SHOULD trigger refresh - WHEN internet returns AND has error`() = runTest {
        // GIVEN
        val connectivityFlow = MutableStateFlow(ConnectivityObserver.Status.Unavailable)

        every { fetchContactsUseCase(false) } returns flowOf(ResultWrapper.NetworkError)
        every { connectivityObserver.observe() } returns connectivityFlow

        createViewModel()

        val recoveredUsers = listOf(mockUser)
        coEvery { fetchContactsUseCase(true) } returns flowOf(ResultWrapper.Success(recoveredUsers))

        // WHEN
        connectivityFlow.value = ConnectivityObserver.Status.Available

        // THEN
        coVerify(exactly = 1) { fetchContactsUseCase(true) }

        val state = viewModel.uiState.value
        assertEquals(recoveredUsers, state.users)
        assertNull(state.error)
    }

    @Test
    fun `connectivity - SHOULD trigger refresh - WHEN internet returns AND list is empty (and not loading)`() =
        runTest {
            // GIVEN
            val connectivityFlow = MutableStateFlow(ConnectivityObserver.Status.Unavailable)
            every { fetchContactsUseCase(false) } returns flowOf(ResultWrapper.Success(emptyList()))
            every { connectivityObserver.observe() } returns connectivityFlow

            createViewModel()
            coEvery { fetchContactsUseCase(true) } returns flowOf(
                ResultWrapper.Success(
                    listOf(
                        mockUser
                    )
                )
            )

            // WHEN
            connectivityFlow.value = ConnectivityObserver.Status.Available

            // THEN
            coVerify(exactly = 1) { fetchContactsUseCase(true) }
        }

    @Test
    fun `connectivity - SHOULD NOT trigger refresh - WHEN internet returns BUT data is valid`() =
        runTest {
            // GIVEN
            val connectivityFlow = MutableStateFlow(ConnectivityObserver.Status.Unavailable)
            every { fetchContactsUseCase(false) } returns flowOf(
                ResultWrapper.Success(
                    listOf(
                        mockUser
                    )
                )
            )
            every { connectivityObserver.observe() } returns connectivityFlow

            createViewModel()

            // WHEN
            connectivityFlow.value = ConnectivityObserver.Status.Available

            // THEN
            coVerify(exactly = 0) { fetchContactsUseCase(true) }
        }

    @Test
    fun `uiState Logic - isLoading SHOULD be false during refresh IF users already exist`() =
        runTest {
            // GIVEN
            every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Unavailable)

            val initialUsers = listOf(mockUser)
            every { fetchContactsUseCase(false) } returns flowOf(ResultWrapper.Success(initialUsers))

            createViewModel()

            val initialState = viewModel.uiState.value
            assertFalse("Após init, loading deve ser false", initialState.isLoading)
            assertTrue("Após init, lista não deve ser vazia", initialState.users.isNotEmpty())
            val newUsers = listOf(mockUser, mockUser)
            coEvery { fetchContactsUseCase(true) } returns flow {
                emit(ResultWrapper.Success(newUsers))
            }

            // WHEN
            viewModel.onEvent(ContactsUiEvent.OnRefresh)

            // THEN
            val finalState = viewModel.uiState.value

            assertFalse(
                "Não deve mostrar tela de loading se for um refresh com lista cheia",
                finalState.isLoading
            )

            assertEquals(newUsers, finalState.users)
            assertFalse(finalState.isRefreshing)
        }
}