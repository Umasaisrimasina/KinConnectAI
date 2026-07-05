package com.kinconnectai.ai

/**
 * Wraps on-device Gemma 3 1B IT inference (via MediaPipe/LiteRT). Companion
 * chat, wellness scoring, and mood encouragement all go through this
 * interface so only the real implementation needs to change once the model
 * is wired in — callers never talk to MediaPipe directly.
 */
interface GemmaEngine {
    suspend fun generateResponse(prompt: String): String
}
