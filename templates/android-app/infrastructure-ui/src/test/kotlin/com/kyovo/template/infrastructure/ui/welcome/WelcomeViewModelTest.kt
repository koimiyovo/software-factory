package com.kyovo.template.infrastructure.ui.welcome

import com.kyovo.template.domain.model.app.AppIdentity
import com.kyovo.template.domain.model.app.AppName
import com.kyovo.template.domain.model.app.AppVersion
import com.kyovo.template.domain.port.primary.ReadAppIdentityUseCase
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class WelcomeViewModelTest {
    @Test
    fun `given the app identity when opening the welcome screen then its state shows the name and the version`() {
        // Given
        val readAppIdentity = ReadAppIdentityUseCase { AppIdentity(AppName("Pantry"), AppVersion("1.2.0")) }

        // When
        val viewModel = WelcomeViewModel(readAppIdentity)

        // Then
        assertThat(viewModel.uiState.value).isEqualTo(WelcomeUiState("Pantry", "1.2.0"))
    }
}
