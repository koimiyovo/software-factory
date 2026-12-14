package com.kyovo.template.infrastructure.ui.welcome

import androidx.lifecycle.ViewModel
import com.kyovo.template.domain.port.primary.ReadAppIdentityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(readAppIdentity: ReadAppIdentityUseCase) : ViewModel() {
    val uiState: StateFlow<WelcomeUiState> = MutableStateFlow(welcomeUiState(readAppIdentity)).asStateFlow()

    private fun welcomeUiState(readAppIdentity: ReadAppIdentityUseCase): WelcomeUiState {
        val identity = readAppIdentity.execute()
        return WelcomeUiState(identity.name.value, identity.version.value)
    }
}
