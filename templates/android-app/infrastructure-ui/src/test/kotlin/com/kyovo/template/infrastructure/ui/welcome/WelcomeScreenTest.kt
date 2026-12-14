package com.kyovo.template.infrastructure.ui.welcome

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class WelcomeScreenTest {
    @Test
    fun `given a welcome state when showing the screen then the name and the version are displayed`() {
        runComposeUiTest {
            // Given
            val uiState = WelcomeUiState("Pantry", "1.2.0")

            // When
            setContent { WelcomeScreen(uiState) }

            // Then
            onNodeWithText("Pantry").assertIsDisplayed()
            onNodeWithText("Version 1.2.0").assertIsDisplayed()
        }
    }
}
