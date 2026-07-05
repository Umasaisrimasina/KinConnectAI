package com.kinconnectai.ai

import kotlinx.coroutines.delay

/**
 * Placeholder standing in for the real Gemma 3 1B IT integration, which is
 * being added separately once the backend/model conversion is ready. Cycles
 * through canned, supportive replies so the companion chat UI has real
 * (if fake) responses to render and test against.
 */
class StubGemmaEngine : GemmaEngine {

    private val cannedReplies = listOf(
        "That's good to hear! I'm here if you want to talk more.",
        "Thank you for sharing that with me.",
        "I'm listening — tell me more whenever you're ready.",
        "That sounds important. How are you feeling about it?"
    )

    private var nextReplyIndex = 0

    override suspend fun generateResponse(prompt: String): String {
        delay(500) // simulate on-device inference latency
        val reply = cannedReplies[nextReplyIndex % cannedReplies.size]
        nextReplyIndex++
        return reply
    }
}
