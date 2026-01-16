package com.giovanna.amatucci.desafio_android_picpay

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.giovanna.amatucci.desafio_android_picpay.presentation.feature.TestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun appShouldLaunch_AndShowContactList() {
        composeRule.waitUntilAtLeastOneExists(
            matcher = hasTestTag(TestTags.CONTENT_LIST),
            timeoutMillis = 5000
        )
        composeRule.onNodeWithTag(TestTags.CONTENT_LIST).assertIsDisplayed()
    }
}