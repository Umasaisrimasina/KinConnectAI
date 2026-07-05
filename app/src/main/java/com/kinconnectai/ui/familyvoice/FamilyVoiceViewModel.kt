package com.kinconnectai.ui.familyvoice

import android.app.Application
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kinconnectai.data.repository.FamilyVoiceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FamilyVoiceViewModel(application: Application) : AndroidViewModel(application) {

    // Ideally, Repository would be injected via Hilt/Dagger, but we instantiate it directly for MVP
    private val repository = FamilyVoiceRepository()

    val reminders: StateFlow<List<VoiceReminder>> = repository.getReminders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var mediaPlayer: MediaPlayer? = null
    
    fun playAudio(reminder: VoiceReminder) {
        // Release previous player if playing
        mediaPlayer?.release()
        
        mediaPlayer = MediaPlayer.create(getApplication(), reminder.audioResId)
        mediaPlayer?.setOnCompletionListener {
            it.release()
            mediaPlayer = null
            repository.markAsPlayed(reminder.id)
        }
        mediaPlayer?.start()
    }

    override fun onCleared() {
        super.onCleared()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
