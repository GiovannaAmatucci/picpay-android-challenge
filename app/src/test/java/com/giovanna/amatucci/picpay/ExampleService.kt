package com.giovanna.amatucci.picpay

import com.giovanna.amatucci.desafio_android_picpay.android.picpay.PicPayService
import com.giovanna.amatucci.desafio_android_picpay.domain.model.User

class ExampleService(
    private val service: PicPayService
) {

    fun example(): List<User> {
        val users = service.getUsers().execute()

        return users.body() ?: emptyList()
    }
}