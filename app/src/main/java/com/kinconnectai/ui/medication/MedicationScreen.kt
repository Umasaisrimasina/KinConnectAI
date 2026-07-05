package com.kinconnectai.ui.medication

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MedicationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: MedicationViewModel = viewModel(factory = MedicationViewModel.factory(application))

    val medications by viewModel.medications.collectAsState()
    val destination by viewModel.destination.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val pillConfirmState by viewModel.pillConfirmState.collectAsState()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no-op: reminders still schedule even if notifications are muted */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    when (destination) {
        is MedicationDestination.List -> {
            MedicationListScreen(
                medications = medications,
                onAddMedication = viewModel::openAddMedication,
                onEditMedication = viewModel::openEditMedication,
                onConfirmTaken = viewModel::openPillConfirm,
                modifier = modifier
            )
        }
        is MedicationDestination.AddEdit -> {
            MedicationFormScreen(
                formState = formState,
                onNameChange = viewModel::onNameChange,
                onDosageChange = viewModel::onDosageChange,
                onTimeChange = viewModel::onTimeChange,
                onSave = viewModel::saveMedication,
                onDelete = { formState.editing?.let { viewModel.deleteMedication(it.id) } },
                onCancel = viewModel::openList,
                modifier = modifier
            )
        }
        is MedicationDestination.PillConfirm -> {
            MedicationPillConfirmScreen(
                medicationName = pillConfirmState.medicationName,
                pillDetected = pillConfirmState.pillDetected,
                onPillDetected = viewModel::onPillDetected,
                onConfirm = viewModel::confirmPillTaken,
                onCancel = viewModel::openList,
                modifier = modifier
            )
        }
    }
}
