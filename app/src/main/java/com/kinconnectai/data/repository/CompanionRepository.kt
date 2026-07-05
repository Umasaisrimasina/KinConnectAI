package com.kinconnectai.data.repository

import com.kinconnectai.ai.GemmaEngine
import com.kinconnectai.ai.StubGemmaEngine

/**
 * Single source of truth for the AI Daily Companion feature. The UI/ViewModel
 * only ever talks to this interface, never to [GemmaEngine] directly, so
 * Phase 2 changes stay confined to the implementation below.
 */
interface CompanionRepository {
    fun greetingFor(userName: String): String
    suspend fun sendMessage(message: String): String
}

class CompanionRepositoryImpl(
    private val ai: GemmaEngine = StubGemmaEngine()
) : CompanionRepository {

    // Hardcoded greeting templates per the MVP plan — name substitution only,
    // no real personalization logic yet.
    private val greetingTemplates = listOf(
        "Good morning, %s! How are you feeling today?",
        "Hello %s, it's good to see you again.",
        "Hi %s! I hope you're having a nice day so far.",
        "Welcome back, %s. I'm here whenever you'd like to chat."
    )

    override fun greetingFor(userName: String): String {
        return greetingTemplates.random().format(userName)
    }

    override suspend fun sendMessage(message: String): String {
        return ai.generateResponse(message)
    }
}
