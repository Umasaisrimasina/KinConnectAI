package com.kinconnectai.ui.companion

data class ChatMessage(
    val id: Long,
    val text: String,
    val sender: MessageSender
)

enum class MessageSender { User, Assistant }

data class CompanionUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isWaitingForReply: Boolean = false
)
