package com.kinconnectai.ui.medication

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kinconnectai.data.repository.Medication
import com.kinconnectai.data.repository.MedicationRepository
import com.kinconnectai.data.repository.MedicationRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MedicationViewModel(
    private val repository: MedicationRepository
) : ViewModel() {

    val medications: StateFlow<List<Medication>> = repository.observeMedications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _destination = MutableStateFlow<MedicationDestination>(MedicationDestination.List)
    val destination: StateFlow<MedicationDestination> = _destination.asStateFlow()

    private val _formState = MutableStateFlow(MedicationFormState())
    val formState: StateFlow<MedicationFormState> = _formState.asStateFlow()

    private val _pillConfirmState = MutableStateFlow(PillConfirmState())
    val pillConfirmState: StateFlow<PillConfirmState> = _pillConfirmState.asStateFlow()

    fun openList() {
        _destination.value = MedicationDestination.List
    }

    fun openAddMedication() {
        _formState.value = MedicationFormState()
        _destination.value = MedicationDestination.AddEdit()
    }

    fun openEditMedication(id: Long) {
        viewModelScope.launch {
            val medication = repository.getMedication(id) ?: return@launch
            _formState.value = MedicationFormState(
                editing = medication,
                name = medication.name,
                dosage = medication.dosage,
                hour = medication.reminderHour,
                minute = medication.reminderMinute
            )
            _destination.value = MedicationDestination.AddEdit(id)
        }
    }

    fun openPillConfirm(id: Long) {
        val medication = medications.value.find { it.id == id } ?: return
        _pillConfirmState.value = PillConfirmState(medicationId = id, medicationName = medication.name)
        _destination.value = MedicationDestination.PillConfirm(id)
    }

    fun onNameChange(value: String) {
        _formState.update { it.copy(name = value) }
    }

    fun onDosageChange(value: String) {
        _formState.update { it.copy(dosage = value) }
    }

    fun onTimeChange(hour: Int, minute: Int) {
        _formState.update { it.copy(hour = hour, minute = minute) }
    }

    fun saveMedication() {
        val form = _formState.value
        if (form.name.isBlank()) return

        viewModelScope.launch {
            val existing = form.editing
            if (existing == null) {
                repository.addMedication(form.name.trim(), form.dosage.trim(), form.hour, form.minute)
            } else {
                repository.updateMedication(
                    existing.copy(
                        name = form.name.trim(),
                        dosage = form.dosage.trim(),
                        reminderHour = form.hour,
                        reminderMinute = form.minute
                    )
                )
            }
            openList()
        }
    }

    fun deleteMedication(id: Long) {
        viewModelScope.launch {
            medications.value.find { it.id == id }?.let { repository.deleteMedication(it) }
            openList()
        }
    }

    fun markAsTaken(id: Long) {
        viewModelScope.launch { repository.markAsTaken(id) }
    }

    fun onPillDetected() {
        _pillConfirmState.update { it.copy(pillDetected = true) }
    }

    fun confirmPillTaken() {
        val state = _pillConfirmState.value
        if (state.medicationId == -1L) return
        markAsTaken(state.medicationId)
        openList()
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MedicationViewModel(MedicationRepositoryImpl(application)) as T
                }
            }
    }
}
