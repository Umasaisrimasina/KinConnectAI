package com.kinconnectai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val reminderHour: Int,
    val reminderMinute: Int,
    val lastTakenAtEpochMillis: Long? = null
)
