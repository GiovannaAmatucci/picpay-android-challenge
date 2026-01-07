package com.giovanna.amatucci.desafio_android_picpay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.giovanna.amatucci.desafio_android_picpay.presentation.UserListScreen
import com.giovanna.amatucci.desafio_android_picpay.presentation.UserViewModel
import com.giovanna.amatucci.desafio_android_picpay.ui.theme.PicpayTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val viewModel: UserViewModel by viewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PicpayTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    UserListScreen(viewModel)
                }
            }
        }
    }
}