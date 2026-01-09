package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.util.UiText

sealed class ContactsUiState {
    object Loading : ContactsUiState()
    object Empty : ContactsUiState()
    data class Success(val userInfos: List<UserInfo>) : ContactsUiState()
    data class Error(val message: UiText) : ContactsUiState()
}