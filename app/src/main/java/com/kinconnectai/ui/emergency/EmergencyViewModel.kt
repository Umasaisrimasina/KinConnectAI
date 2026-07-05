package com.kinconnectai.ui.emergency

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kinconnectai.data.repository.EmergencyRepository
import com.kinconnectai.data.repository.EmergencyRepositoryImpl
import com.kinconnectai.data.repository.EmergencyTriggerSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EmergencyViewModel(
    private val repository: EmergencyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmergencyUiState(contacts = repository.getEmergencyContacts()))
    val uiState: StateFlow<EmergencyUiState> = _uiState.asStateFlow()

    fun onSosButtonTapped() {
        _uiState.update {
            it.copy(
                pendingTriggerSource = EmergencyTriggerSource.ManualButton,
                pendingVoicePhrase = null,
                voiceFeedbackMessage = null
            )
        }
    }

    fun onSimulateFallTapped() {
        _uiState.update {
            it.copy(
                pendingTriggerSource = EmergencyTriggerSource.SimulatedFall,
                pendingVoicePhrase = null,
                voiceFeedbackMessage = null
            )
        }
    }

    fun onVoiceKeywordDetected(phrase: String) {
        _uiState.update {
            it.copy(
                pendingTriggerSource = EmergencyTriggerSource.VoiceCommand,
                pendingVoicePhrase = phrase,
                voiceFeedbackMessage = null
            )
        }
    }

    fun onVoiceNoMatch() {
        _uiState.update {
            it.copy(voiceFeedbackMessage = "We didn't hear an emergency phrase. Try again or use the SOS button below.")
        }
    }

    fun onVoiceUnavailable() {
        _uiState.update {
            it.copy(voiceFeedbackMessage = "Voice commands aren't available on this device right now. You can still use the SOS button below.")
        }
    }

    fun dismissConfirmation() {
        _uiState.update { it.copy(pendingTriggerSource = null, pendingVoicePhrase = null) }
    }

    fun confirmAlert() {
        val source = _uiState.value.pendingTriggerSource ?: return
        _uiState.update { it.copy(isSendingAlert = true) }
        viewModelScope.launch {
            val result = repository.triggerAlert(source)
            _uiState.update {
                it.copy(
                    isSendingAlert = false,
                    pendingTriggerSource = null,
                    pendingVoicePhrase = null,
                    alertResult = result
                )
            }
        }
    }

    fun dismissAlertResult() {
        _uiState.update { it.copy(alertResult = null) }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EmergencyViewModel(EmergencyRepositoryImpl()) as T
                }
            }
    }
}
