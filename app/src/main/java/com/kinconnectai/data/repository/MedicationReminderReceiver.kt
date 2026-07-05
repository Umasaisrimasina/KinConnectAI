package com.kinconnectai.data.repository

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.kinconnectai.MainActivity
import com.kinconnectai.data.local.KinConnectDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires when a medication's daily reminder alarm goes off: shows the
 * notification for that dose, then reschedules tomorrow's alarm (AlarmManager
 * alarms are one-shot, so each firing has to queue up the next one itself).
 */
class MedicationReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicationId = intent.getLongExtra(EXTRA_MEDICATION_ID, -1L)
        if (medicationId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = KinConnectDatabase.getInstance(context).medicationDao()
                val medication = dao.getById(medicationId)
                if (medication != null) {
                    showNotification(context, medication.id, medication.name, medication.dosage)
                    MedicationAlarmScheduler(context)
                        .scheduleDaily(medication.id, medication.reminderHour, medication.reminderMinute)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_MEDICATION_ID = "extra_medication_id"
        const val EXTRA_OPEN_MEDICATION_TAB = "extra_open_medication_tab"
        private const val CHANNEL_ID = "medication_reminders"

        fun showNotification(context: Context, medicationId: Long, name: String, dosage: String) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Medication reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Reminders to take your medication"
                }
                notificationManager.createNotificationChannel(channel)
            }

            val contentIntent = PendingIntent.getActivity(
                context,
                medicationId.toInt(),
                Intent(context, MainActivity::class.java).apply {
                    putExtra(EXTRA_OPEN_MEDICATION_TAB, true)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Time to take $name")
                .setContentText(if (dosage.isNotBlank()) "Dosage: $dosage" else "Please take your medication.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .build()

            notificationManager.notify(medicationId.toInt(), notification)
        }
    }
}
