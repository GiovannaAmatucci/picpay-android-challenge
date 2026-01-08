package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.giovanna.amatucci.desafio_android_picpay.presentation.component.ContactItem
import com.giovanna.amatucci.desafio_android_picpay.presentation.component.ErrorComponent
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ContactsListScreen(viewModel: ContactsViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        state.let { currentState ->
            when (currentState) {
                is ContactsUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                is ContactsUiState.Success -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            Text(
                                text = "Contatos",
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    start = 24.dp, top = 48.dp, bottom = 24.dp
                                )
                            )
                        }
                        items(currentState.userInfos) { user ->
                            ContactItem(user)
                        }
                    }
                }

                is ContactsUiState.Error -> {
                    ErrorComponent(
                        message = currentState.message,
                        onRetry = { viewModel.loadUsers(isRefresh = true) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is ContactsUiState.Empty -> {
                    Text(
                        text = "Nenhum contato encontrado",
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}



