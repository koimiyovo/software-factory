package com.kyovo.template.main

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class WiringTest {
    @Test
    fun `when launching the app then the welcome screen shows its name and version from the real adapters`() {
        // When
        runAndroidComposeUiTest<MainActivity> {
            // Then
            onNodeWithText("Template").assertIsDisplayed()
            onNodeWithText("Version 0.1.0").assertIsDisplayed()
        }
    }
}
