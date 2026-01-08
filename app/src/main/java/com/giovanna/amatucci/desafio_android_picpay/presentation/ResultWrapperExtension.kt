package com.giovanna.amatucci.desafio_android_picpay.presentation

import com.giovanna.amatucci.desafio_android_picpay.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.presentation.feature.ContactsUiState

fun ResultWrapper<List<UserInfo>>.toUiState(): ContactsUiState {
    return when (this) {
        is ResultWrapper.Success -> {
            if (value.isEmpty()) ContactsUiState.Empty
            else ContactsUiState.Success(value)
        }

        is ResultWrapper.NetworkError -> ContactsUiState.Error("Sem conexão com a internet")
        is ResultWrapper.GenericError -> ContactsUiState.Error(message ?: "Erro inesperado.")
    }
}