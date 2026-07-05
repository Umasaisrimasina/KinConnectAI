package com.kinconnectai.ui.emergency

import com.kinconnectai.data.repository.EmergencyAlertResult
import com.kinconnectai.data.repository.EmergencyContact
import com.kinconnectai.data.repository.EmergencyTriggerSource

data class EmergencyUiState(
    val contacts: List<EmergencyContact> = emptyList(),
    val pendingTriggerSource: EmergencyTriggerSource? = null,
    val pendingVoicePhrase: String? = null,
    val isSendingAlert: Boolean = false,
    val alertResult: EmergencyAlertResult? = null,
    val voiceFeedbackMessage: String? = null
)

fun confirmationMessageFor(source: EmergencyTriggerSource, heardPhrase: String?): String = when (source) {
    EmergencyTriggerSource.ManualButton -> "Send an emergency alert to your contacts now?"
    EmergencyTriggerSource.SimulatedFall -> "We noticed what might be a fall. Send an emergency alert to your contacts?"
    EmergencyTriggerSource.VoiceCommand -> "We heard \"${heardPhrase ?: "an emergency phrase"}\". Send an emergency alert to your contacts?"
}
