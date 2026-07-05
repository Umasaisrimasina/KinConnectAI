package com.kinconnectai.data.repository

import com.kinconnectai.data.local.MedicationEntity
import java.util.Calendar

data class Medication(
    val id: Long,
    val name: String,
    val dosage: String,
    val reminderHour: Int,
    val reminderMinute: Int,
    val lastTakenAtEpochMillis: Long? = null
) {
    fun isTakenToday(nowEpochMillis: Long = System.currentTimeMillis()): Boolean {
        val takenAt = lastTakenAtEpochMillis ?: return false
        val takenDay = Calendar.getInstance().apply { timeInMillis = takenAt }
        val today = Calendar.getInstance().apply { timeInMillis = nowEpochMillis }
        return takenDay.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            takenDay.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }
}

fun MedicationEntity.toDomain() = Medication(
    id = id,
    name = name,
    dosage = dosage,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
    lastTakenAtEpochMillis = lastTakenAtEpochMillis
)

fun Medication.toEntity() = MedicationEntity(
    id = id,
    name = name,
    dosage = dosage,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
    lastTakenAtEpochMillis = lastTakenAtEpochMillis
)
