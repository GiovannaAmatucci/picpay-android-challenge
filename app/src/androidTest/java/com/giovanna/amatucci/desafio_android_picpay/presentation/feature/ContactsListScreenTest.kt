package com.giovanna.amatucci.desafio_android_picpay.presentation.feature

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.util.UiText
import org.junit.Rule
import org.junit.Test

class ContactsListScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun shouldShowLoadingIndicator_WhenStateIsLoading() {
        val state = ContactsUiState(isLoading = true)

        composeRule.setContent {
            ContactsListContent(state = state, onEvent = {})
        }
        composeRule.onNodeWithTag(TestTags.LOADING).assertIsDisplayed()
    }

    @Test
    fun shouldShowContactList_WhenStateHasUsers() {
        val users = listOf(
            UserInfo(id = 1, name = "Giovanna A.", img = "url", username = "gio")
        )
        val state = ContactsUiState(isLoading = false, users = users)

        composeRule.setContent {
            ContactsListContent(state = state, onEvent = {})
        }

        composeRule.onNodeWithTag(TestTags.CONTENT_LIST).assertIsDisplayed()
        composeRule.onNodeWithText("Giovanna A.").assertExists()
    }

    @Test
    fun shouldShowErrorState_WhenListIsEmpty_AndHasError() {
        val errorMessage = "Erro fatal de conexão"
        val state = ContactsUiState(
            isLoading = false, users = emptyList(), error = UiText.DynamicString(errorMessage)
        )

        composeRule.setContent {
            ContactsListContent(state = state, onEvent = {})
        }
        composeRule.onNodeWithTag(TestTags.ERROR_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.ERROR_SCREEN).onChildren()
            .filterToOne(hasText(errorMessage)).assertIsDisplayed()
    }

    @Test
    fun shouldShowEmptyState_WhenListIsEmpty_AndNoError() {
        val state = ContactsUiState(isLoading = false, users = emptyList(), error = null)

        composeRule.setContent {
            ContactsListContent(state = state, onEvent = {})
        }

        composeRule.onNodeWithTag(TestTags.EMPTY_STATE).assertIsDisplayed()
    }
}