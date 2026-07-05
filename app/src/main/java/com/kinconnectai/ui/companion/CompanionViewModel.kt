package com.kinconnectai.ui.companion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kinconnectai.data.repository.CompanionRepository
import com.kinconnectai.data.repository.CompanionRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CompanionViewModel(
    private val repository: CompanionRepository = CompanionRepositoryImpl()
) : ViewModel() {

    private var nextMessageId = 0L

    private val _uiState = MutableStateFlow(CompanionUiState())
    val uiState: StateFlow<CompanionUiState> = _uiState.asStateFlow()

    init {
        val greeting = repository.greetingFor(userName = "Dad")
        _uiState.update { it.copy(messages = it.messages + newMessage(greeting, MessageSender.Assistant)) }
    }

    fun onInputChange(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty() || _uiState.value.isWaitingForReply) return

        _uiState.update {
            it.copy(
                messages = it.messages + newMessage(text, MessageSender.User),
                inputText = "",
                isWaitingForReply = true
            )
        }

        viewModelScope.launch {
            val reply = repository.sendMessage(text)
            _uiState.update {
                it.copy(
                    messages = it.messages + newMessage(reply, MessageSender.Assistant),
                    isWaitingForReply = false
                )
            }
        }
    }

    private fun newMessage(text: String, sender: MessageSender): ChatMessage {
        return ChatMessage(id = nextMessageId++, text = text, sender = sender)
    }
}
