package com.kinconnectai.data.repository

import kotlinx.coroutines.delay

/**
 * Single source of truth for the Emergency SOS feature. Contacts are a
 * hardcoded mock list (no contact-management UI in this step), and
 * [triggerAlert] only simulates sending — no real SMS, calls, or backend
 * requests are made, per the MVP plan's scope for this feature.
 */
interface EmergencyRepository {
    fun getEmergencyContacts(): List<EmergencyContact>
    suspend fun triggerAlert(source: EmergencyTriggerSource): EmergencyAlertResult
}

class EmergencyRepositoryImpl : EmergencyRepository {

    private val contacts = listOf(
        EmergencyContact("Sarah", "Daughter", "(555) 123-4567"),
        EmergencyContact("Dr. Emily Chen", "Physician", "(555) 987-6543"),
        EmergencyContact("Mark", "Neighbor", "(555) 246-8100")
    )

    override fun getEmergencyContacts(): List<EmergencyContact> = contacts

    override suspend fun triggerAlert(source: EmergencyTriggerSource): EmergencyAlertResult {
        delay(1200) // simulated send latency — no real communication happens
        return EmergencyAlertResult(
            triggerSource = source,
            notifiedContacts = contacts,
            triggeredAtEpochMillis = System.currentTimeMillis()
        )
    }
}
