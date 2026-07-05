package com.kinconnectai.ui.medication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kinconnectai.data.repository.Medication
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun MedicationListScreen(
    medications: List<Medication>,
    onAddMedication: () -> Unit,
    onEditMedication: (Long) -> Unit,
    onConfirmTaken: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Your Medications",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (medications.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "You don't have any medications yet.\nTap \"Add Medication\" to get started.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(medications, key = { it.id }) { medication ->
                    MedicationCard(
                        medication = medication,
                        onEdit = { onEditMedication(medication.id) },
                        onConfirmTaken = { onConfirmTaken(medication.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onAddMedication,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(text = "+ Add Medication", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun MedicationCard(
    medication: Medication,
    onEdit: () -> Unit,
    onConfirmTaken: () -> Unit
) {
    val takenToday = medication.isTakenToday()

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = medication.name, style = MaterialTheme.typography.titleLarge)

            if (medication.dosage.isNotBlank()) {
                Text(text = medication.dosage, style = MaterialTheme.typography.bodyMedium)
            }

            Text(
                text = "Reminder at ${formatTime(medication.reminderHour, medication.reminderMinute)}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (takenToday) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(text = "✓ Taken today", style = MaterialTheme.typography.titleMedium)
                    }
                }
            } else {
                Button(
                    onClick = onConfirmTaken,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(text = "Mark as Taken", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onEdit) {
                Text(text = "Edit", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    return LocalTime.of(hour, minute).format(DateTimeFormatter.ofPattern("h:mm a"))
}
