package com.kinconnectai.data.repository

import android.content.Context
import com.kinconnectai.data.local.KinConnectDatabase
import com.kinconnectai.data.local.MedicationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single source of truth for the Smart Medication Management feature.
 * Owns both the Room-backed medication list and the AlarmManager reminder
 * scheduling that goes with it, so the ViewModel never talks to Room or
 * AlarmManager directly.
 */
interface MedicationRepository {
    fun observeMedications(): Flow<List<Medication>>
    suspend fun getMedication(id: Long): Medication?
    suspend fun addMedication(name: String, dosage: String, reminderHour: Int, reminderMinute: Int): Long
    suspend fun updateMedication(medication: Medication)
    suspend fun deleteMedication(medication: Medication)
    suspend fun markAsTaken(id: Long)
}

class MedicationRepositoryImpl(context: Context) : MedicationRepository {

    private val dao = KinConnectDatabase.getInstance(context).medicationDao()
    private val scheduler = MedicationAlarmScheduler(context)

    override fun observeMedications(): Flow<List<Medication>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getMedication(id: Long): Medication? =
        dao.getById(id)?.toDomain()

    override suspend fun addMedication(name: String, dosage: String, reminderHour: Int, reminderMinute: Int): Long {
        val id = dao.insert(
            MedicationEntity(
                name = name,
                dosage = dosage,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
        )
        scheduler.scheduleDaily(id, reminderHour, reminderMinute)
        return id
    }

    override suspend fun updateMedication(medication: Medication) {
        dao.update(medication.toEntity())
        scheduler.scheduleDaily(medication.id, medication.reminderHour, medication.reminderMinute)
    }

    override suspend fun deleteMedication(medication: Medication) {
        scheduler.cancel(medication.id)
        dao.delete(medication.toEntity())
    }

    override suspend fun markAsTaken(id: Long) {
        dao.getById(id)?.let { entity ->
            dao.update(entity.copy(lastTakenAtEpochMillis = System.currentTimeMillis()))
        }
    }
}
