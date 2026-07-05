package com.kinconnectai.ui.privacy

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Holds consent toggle states for the Privacy & Consent screen.
 * In-memory only for Phase 1 — Phase 2 can persist these to Room/DataStore
 * without changing the ViewModel interface.
 */
class PrivacyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PrivacyUiState())
    val uiState: StateFlow<PrivacyUiState> = _uiState.asStateFlow()

    fun toggleDataCollection(enabled: Boolean) {
        _uiState.update { it.copy(dataCollectionEnabled = enabled) }
    }

    fun toggleAiCompanion(enabled: Boolean) {
        _uiState.update { it.copy(aiCompanionEnabled = enabled) }
    }

    fun toggleShareWithCaregiver(enabled: Boolean) {
        _uiState.update { it.copy(shareWithCaregiverEnabled = enabled) }
    }
}

data class PrivacyUiState(
    val dataCollectionEnabled: Boolean = true,
    val aiCompanionEnabled: Boolean = true,
    val shareWithCaregiverEnabled: Boolean = true
)
