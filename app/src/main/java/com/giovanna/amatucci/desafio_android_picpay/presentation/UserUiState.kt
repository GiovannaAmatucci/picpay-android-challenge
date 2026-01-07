package com.giovanna.amatucci.desafio_android_picpay.presentation

import com.giovanna.amatucci.desafio_android_picpay.domain.model.User

sealed class UserUiState {
    object Loading : UserUiState()
    data class Success(val users: List<User>) : UserUiState()
    data class Error(val message: String) : UserUiState()
}