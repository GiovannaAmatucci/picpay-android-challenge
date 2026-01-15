package com.giovanna.amatucci.desafio_android_picpay.util

import com.giovanna.amatucci.desafio_android_picpay.R
import java.net.ConnectException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException

fun Throwable?.toUserFriendlyMessage(): UiText {
    return when (this) {
        is UnknownHostException, is ConnectException -> UiText.StringResource(R.string.error_network_message)
        is TimeoutException -> UiText.StringResource(R.string.error_title)
        else -> UiText.StringResource(R.string.error_default_message)
    }
}