package com.kinconnectai.ui.familyvoice

import androidx.annotation.RawRes

data class VoiceReminder(
    val id: String,
    val senderName: String,
    val timeString: String,
    val description: String,
    @RawRes val audioResId: Int,
    val isPlayed: Boolean = false
)
