package com.kinconnectai.data.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kinconnectai.data.local.KinConnectDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * AlarmManager alarms are cleared on reboot, so every medication's reminder
 * has to be rescheduled once the device comes back up, or reminders would
 * silently stop working after every restart.
 */
class MedicationBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = KinConnectDatabase.getInstance(context).medicationDao()
                val scheduler = MedicationAlarmScheduler(context)
                dao.getAllOnce().forEach { medication ->
                    scheduler.scheduleDaily(medication.id, medication.reminderHour, medication.reminderMinute)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
