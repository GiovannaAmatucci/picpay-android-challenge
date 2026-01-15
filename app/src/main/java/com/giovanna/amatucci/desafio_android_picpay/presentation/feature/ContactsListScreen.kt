package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.giovanna.amatucci.desafio_android_picpay.R
import com.giovanna.amatucci.desafio_android_picpay.presentation.component.ActionButton
import com.giovanna.amatucci.desafio_android_picpay.presentation.component.ErrorComponent
import com.giovanna.amatucci.desafio_android_picpay.presentation.component.PullToRefreshContactList
import com.giovanna.amatucci.desafio_android_picpay.ui.theme.AppTheme
import com.giovanna.amatucci.desafio_android_picpay.util.UiText
import com.giovanna.amatucci.desafio_android_picpay.util.asString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ContactsListScreen(
    viewModel: ContactsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ContactsListContent(
        state = state, onEvent = { viewModel.onEvent(it) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ContactsListContent(
    state: ContactsUiState, onEvent: (ContactsUiEvent) -> Unit, modifier: Modifier = Modifier
) {
    state.apply {
        val snackbarHostState = remember { SnackbarHostState() }
        val errorMessage = error?.asString()
        LaunchedEffect(key1 = errorMessage) {
            if (errorMessage != null) {
                snackbarHostState.showSnackbar(errorMessage)
                onEvent(ContactsUiEvent.OnErrorConsumed)
            }
        }
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }, modifier = modifier
        ) { contentPadding ->
            Surface(
                modifier = Modifier.padding(contentPadding),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    when {
                        isLoading -> {
                            Box(modifier = Modifier.testTag(TestTags.LOADING)) {
                                LoadingState()
                            }
                        }

                        users.isNotEmpty() -> {
                            Box(modifier = Modifier.testTag(TestTags.CONTENT_LIST)) {
                                PullToRefreshContactList(
                                    users = users,
                                    isRefreshing = isRefreshing,
                                    onRefresh = { onEvent(ContactsUiEvent.OnRefresh) })
                            }
                        }

                        error == null -> {
                            Box(modifier = Modifier.testTag(TestTags.EMPTY_STATE)) {
                                EmptyState(onRetry = { onEvent(ContactsUiEvent.OnRetry) })
                            }
                        }

                        else -> {
                            Box(modifier = Modifier.testTag(TestTags.ERROR_SCREEN)) {
                                ErrorState(message = error)
                            }
                        }
                    }
                }
            }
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
private fun EmptyState(onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.empty_state_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ActionButton(
                onRetry = onRetry, modifier = Modifier.padding(top = AppTheme.dimens.paddingLarge)
            )
        }
    }
}

@Composable
private fun ErrorState(message: UiText) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ErrorComponent(message = message)
    }
}

object TestTags {
    const val LOADING = "LoadingState"
    const val ERROR_SCREEN = "ErrorScreen"
    const val CONTENT_LIST = "ContentList"
    const val EMPTY_STATE = "EmptyState"
}



