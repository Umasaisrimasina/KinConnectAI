package com.kinconnectai.ui.medication

import com.kinconnectai.data.repository.Medication

sealed class MedicationDestination {
    data object List : MedicationDestination()
    data class AddEdit(val medicationId: Long? = null) : MedicationDestination()
    data class PillConfirm(val medicationId: Long) : MedicationDestination()
}

data class MedicationFormState(
    val editing: Medication? = null,
    val name: String = "",
    val dosage: String = "",
    val hour: Int = 8,
    val minute: Int = 0
)

data class PillConfirmState(
    val medicationId: Long = -1L,
    val medicationName: String = "",
    val pillDetected: Boolean = false
)
