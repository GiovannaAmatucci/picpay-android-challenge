package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo

sealed class ContactsUiState {
    object Loading : ContactsUiState()

    object Empty : ContactsUiState()
    data class Success(val userInfos: List<UserInfo>) : ContactsUiState()
    data class Error(val message: String) : ContactsUiState()
}