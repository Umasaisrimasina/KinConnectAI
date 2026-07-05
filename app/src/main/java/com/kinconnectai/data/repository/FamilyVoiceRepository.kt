package com.kinconnectai.data.repository

import com.kinconnectai.R
import com.kinconnectai.ui.familyvoice.VoiceReminder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FamilyVoiceRepository {

    // Hardcoded reminders for MVP
    private val _reminders = MutableStateFlow(
        listOf(
            VoiceReminder(
                id = "1",
                senderName = "Sarah (Daughter)",
                timeString = "08:00 AM",
                description = "Morning BP Medicine",
                audioResId = R.raw.reminder_morning
            ),
            VoiceReminder(
                id = "2",
                senderName = "Tom (Son)",
                timeString = "12:30 PM",
                description = "Lunch & Hydration",
                audioResId = R.raw.reminder_lunch
            ),
            VoiceReminder(
                id = "3",
                senderName = "Sarah (Daughter)",
                timeString = "09:00 PM",
                description = "Goodnight & Lock Door",
                audioResId = R.raw.reminder_evening
            )
        )
    )

    fun getReminders(): Flow<List<VoiceReminder>> = _reminders.asStateFlow()

    fun markAsPlayed(id: String) {
        _reminders.update { currentList ->
            currentList.map {
                if (it.id == id) it.copy(isPlayed = true) else it
            }
        }
    }
}
