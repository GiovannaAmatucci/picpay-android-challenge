package com.giovanna.amatucci.desafio_android_picpay.presentation

import com.giovanna.amatucci.desafio_android_picpay.R
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.presentation.feature.ContactsUiState
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import com.giovanna.amatucci.desafio_android_picpay.util.UiText

fun ResultWrapper<List<UserInfo>>.toUiState(): ContactsUiState {
    return when (this) {
        is ResultWrapper.Success -> {
            if (value.isEmpty()) ContactsUiState.Empty
            else ContactsUiState.Success(value)
        }
        is ResultWrapper.NetworkError -> {
            ContactsUiState.Error(UiText.StringResource(R.string.error_network))
        }

        is ResultWrapper.GenericError -> {
            val errorText = message?.let { UiText.DynamicString(it) }
                ?: UiText.StringResource(R.string.error)
            ContactsUiState.Error(errorText)
        }
    }
}