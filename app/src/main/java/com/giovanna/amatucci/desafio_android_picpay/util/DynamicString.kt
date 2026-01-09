package com.giovanna.amatucci.desafio_android_picpay.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed class UiText {
    data class DynamicString(val value: String) : UiText()
    class StringResource(
        @param:StringRes val resId: Int, vararg val args: Int?
    ) : UiText()
}

@Composable
fun UiText.asString(): String {
    return when (this) {
        is UiText.DynamicString -> value
        is UiText.StringResource -> {
            stringResource(resId, *args.map { it ?: 0 }.toTypedArray())
        }
    }
}