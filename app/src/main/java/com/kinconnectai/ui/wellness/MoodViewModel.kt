package com.kinconnectai.ui.wellness

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kinconnectai.ai.GemmaEngine
import com.kinconnectai.ai.StubGemmaEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MoodViewModel(application: Application) : AndroidViewModel(application) {

    // Ideally injected
    private val gemmaEngine: GemmaEngine = StubGemmaEngine()

    private val _uiState = MutableStateFlow(MoodUiState())
    val uiState: StateFlow<MoodUiState> = _uiState.asStateFlow()

    fun selectMood(emoji: String, label: String) {
        _uiState.value = _uiState.value.copy(
            selectedMoodEmoji = emoji,
            selectedMoodLabel = label,
            isProcessing = true,
            encouragementMessage = null
        )

        // Generate encouragement
        viewModelScope.launch {
            val prompt = "The user is feeling $label today. Give a short, comforting one-sentence response."
            val response = gemmaEngine.generateResponse(prompt)
            _uiState.value = _uiState.value.copy(
                isProcessing = false,
                encouragementMessage = response
            )
        }
    }

    fun startTrivia() {
        _uiState.value = _uiState.value.copy(
            isTriviaActive = true,
            triviaQuestion = "What year did the Apollo 11 moon landing happen?",
            triviaAnswer = "1969",
            userTriviaInput = "",
            triviaFeedback = null
        )
    }

    fun updateTriviaInput(input: String) {
        _uiState.value = _uiState.value.copy(userTriviaInput = input)
    }

    fun submitTrivia() {
        val state = _uiState.value
        val isCorrect = state.userTriviaInput.contains(state.triviaAnswer ?: "", ignoreCase = true)
        val feedback = if (isCorrect) {
            "Correct! Great memory."
        } else {
            "Not quite, it was 1969."
        }
        _uiState.value = state.copy(triviaFeedback = feedback)
    }
}

data class MoodUiState(
    val selectedMoodEmoji: String? = null,
    val selectedMoodLabel: String? = null,
    val isProcessing: Boolean = false,
    val encouragementMessage: String? = null,
    
    // Trivia state
    val isTriviaActive: Boolean = false,
    val triviaQuestion: String? = null,
    val triviaAnswer: String? = null,
    val userTriviaInput: String = "",
    val triviaFeedback: String? = null
)
