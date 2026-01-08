package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giovanna.amatucci.desafio_android_picpay.domain.usecase.FetchContactsUseCase
import com.giovanna.amatucci.desafio_android_picpay.presentation.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactsViewModel(
    private val fetchContactsUseCase: FetchContactsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContactsUiState>(ContactsUiState.Loading)
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!isRefresh) _uiState.value = ContactsUiState.Loading
            val result = fetchContactsUseCase(forceRefresh = isRefresh)
            _uiState.value = result.toUiState()
        }
    }
}