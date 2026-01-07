package com.giovanna.amatucci.desafio_android_picpay.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.domain.model.User
import com.giovanna.amatucci.desafio_android_picpay.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(private val repository: UserRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading)
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UserUiState.Loading
            _uiState.value = repository.getUsers().toUiState()
        }
    }

    private fun ResultWrapper<List<User>>.toUiState(): UserUiState {
        return when (this) {
            is ResultWrapper.Success -> UserUiState.Success(value)
            is ResultWrapper.NetworkError -> UserUiState.Error("Sem conexão com a internet.")
            is ResultWrapper.GenericError -> UserUiState.Error(message ?: "Erro inesperado.")
        }
    }
}
