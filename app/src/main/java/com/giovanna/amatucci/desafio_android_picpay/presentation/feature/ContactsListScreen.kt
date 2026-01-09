package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.giovanna.amatucci.desafio_android_picpay.R
import com.giovanna.amatucci.desafio_android_picpay.presentation.component.ContactList
import com.giovanna.amatucci.desafio_android_picpay.presentation.component.ErrorComponent
import com.giovanna.amatucci.desafio_android_picpay.util.asString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ContactsListScreen(
    viewModel: ContactsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.loadUsers() }
    ContactsListContent(state = state, onRetry = { viewModel.loadUsers(isRefresh = true) })
}

@Composable
private fun ContactsListContent(
    state: ContactsUiState, onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background
    ) {
        when (state) {
            is ContactsUiState.Loading -> LoadingState()
            is ContactsUiState.Success -> ContactList(state.userInfos)
            is ContactsUiState.Error -> ErrorState(state.message.asString(), onRetry)
            is ContactsUiState.Empty -> EmptyState()
        }
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = stringResource(R.string.empty), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ErrorComponent(message = message, onRetry = onRetry)
    }
}



