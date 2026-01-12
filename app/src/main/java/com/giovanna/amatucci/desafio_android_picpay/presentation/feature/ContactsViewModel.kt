package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giovanna.amatucci.desafio_android_picpay.domain.usecase.FetchContactsUseCase
import com.giovanna.amatucci.desafio_android_picpay.presentation.toUiState
import com.giovanna.amatucci.desafio_android_picpay.util.LogMessages
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.TAG
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactsViewModel(
    private val fetchContactsUseCase: FetchContactsUseCase,
    private val logWriter: LogWriter
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContactsUiState>(ContactsUiState.Loading)
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()
    private val tag = TAG.CONTACTS_VM_TAG

    init {
        logWriter.d(tag, LogMessages.VM_INIT)
    }

    fun loadUsers(isRefresh: Boolean = false) {
        viewModelScope.launch {
            logWriter.d(tag, LogMessages.VM_PROCESS_START.format(isRefresh))

            if (!isRefresh && _uiState.value !is ContactsUiState.Success) {
                _uiState.value = ContactsUiState.Loading
                logWriter.d(tag, LogMessages.VM_STATE_LOADING)
            }

            try {
                val result = fetchContactsUseCase(forceRefresh = isRefresh)
                val newState = result.toUiState()

                logUiStateChange(newState)
                _uiState.value = newState

            } catch (e: Exception) {
                logWriter.e(tag, "Erro crítico na ViewModel", e)
                _uiState.value = ContactsUiState.Error(
                    com.giovanna.amatucci.desafio_android_picpay.util.UiText.DynamicString(
                        e.message ?: "Erro desconhecido"
                    )
                )
            }
        }
    }

    private fun logUiStateChange(state: ContactsUiState) {
        when (state) {
            is ContactsUiState.Success -> {
                logWriter.d(tag, LogMessages.VM_STATE_SUCCESS.format(state.userInfos.size))
            }

            is ContactsUiState.Error -> {
                logWriter.e(tag, LogMessages.VM_STATE_ERROR.format(state.message.toString()))
            }

            is ContactsUiState.Empty -> {
                logWriter.w(tag, LogMessages.VM_STATE_EMPTY)
            }

            else -> Unit
        }
    }
}