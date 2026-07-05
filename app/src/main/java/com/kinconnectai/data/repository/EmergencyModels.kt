package com.kinconnectai.data.repository

data class EmergencyContact(
    val name: String,
    val relationship: String,
    val phoneNumber: String
)

enum class EmergencyTriggerSource {
    ManualButton,
    VoiceCommand,
    SimulatedFall
}

data class EmergencyAlertResult(
    val triggerSource: EmergencyTriggerSource,
    val notifiedContacts: List<EmergencyContact>,
    val triggeredAtEpochMillis: Long
)
