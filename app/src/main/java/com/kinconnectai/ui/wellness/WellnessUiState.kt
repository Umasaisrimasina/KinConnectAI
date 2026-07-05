package com.kinconnectai.ui.wellness

import com.kinconnectai.data.repository.CognitiveDailySnapshot

data class WellnessUiState(
    val isLoading: Boolean = true,
    val today: CognitiveDailySnapshot? = null,
    val weeklyTrend: List<CognitiveDailySnapshot> = emptyList(), // oldest-to-newest, up to 7
    val timeline: List<CognitiveDailySnapshot> = emptyList(), // newest-to-oldest, up to 14
    val weeklyInsight: String = ""
)

data class CognitiveIndicator(val label: String, val score: Int, val ratingLabel: String)

fun ratingLabelFor(score: Int): String = when {
    score >= 85 -> "Excellent"
    score >= 70 -> "Good"
    score >= 50 -> "Fair"
    else -> "Needs Attention"
}

fun wellnessBandLabel(score: Int): String = when {
    score >= 85 -> "Excellent"
    score >= 70 -> "Doing Well"
    score >= 50 -> "Steady"
    else -> "Needs Attention"
}

fun cognitiveIndicatorsFor(snapshot: CognitiveDailySnapshot): List<CognitiveIndicator> {
    val speedScore = responseSpeedScore(snapshot.responseLatencyMillis)
    return listOf(
        CognitiveIndicator("Vocabulary", snapshot.vocabularyScore, ratingLabelFor(snapshot.vocabularyScore)),
        CognitiveIndicator("Sentence Complexity", snapshot.sentenceComplexity, ratingLabelFor(snapshot.sentenceComplexity)),
        CognitiveIndicator("Speech Clarity", snapshot.speechClarity, ratingLabelFor(snapshot.speechClarity)),
        CognitiveIndicator("Story Recall", snapshot.storyRepeatScore, ratingLabelFor(snapshot.storyRepeatScore)),
        CognitiveIndicator("Response Speed", speedScore, ratingLabelFor(speedScore))
    )
}

/** Maps raw latency to a 0-100 "speed" score so it displays alongside the other indicators. */
private fun responseSpeedScore(latencyMillis: Long): Int {
    val clamped = latencyMillis.coerceIn(1000, 3000)
    return (100 - ((clamped - 1000) * 100 / 2000)).toInt()
}

fun dailyCognitiveSummary(snapshot: CognitiveDailySnapshot): String {
    val vocabPhrase = if (snapshot.vocabularyScore >= 75) "strong vocabulary" else "steady vocabulary"
    val clarityPhrase = if (snapshot.speechClarity >= 80) "clear speech" else "generally clear speech"
    val responsePhrase = when {
        snapshot.responseLatencyMillis <= 1800 -> "quick responses"
        snapshot.responseLatencyMillis <= 2200 -> "steady response times"
        else -> "a bit slower responses than average"
    }
    return "Today showed $vocabPhrase and $clarityPhrase, with $responsePhrase."
}

/**
 * Simple rule-based (not predictive) comparison over the mock weekly data —
 * compares this week's average to last week's and flags the weakest
 * indicator. Stands in for the real backend's weekly summary later.
 */
fun computeWeeklyInsight(
    thisWeek: List<CognitiveDailySnapshot>,
    previousWeek: List<CognitiveDailySnapshot>
): String {
    if (thisWeek.isEmpty()) return "We're still gathering your wellness data — check back soon."

    val thisWeekAvg = thisWeek.map { it.wellnessScore }.average()
    val previousWeekAvg = if (previousWeek.isNotEmpty()) previousWeek.map { it.wellnessScore }.average() else null

    val trendSentence = when {
        previousWeekAvg == null -> "Your wellness score is averaging ${thisWeekAvg.toInt()} this week."
        thisWeekAvg > previousWeekAvg + 2 -> "Great news — your wellness score is up this week compared to last week."
        thisWeekAvg < previousWeekAvg - 2 -> "Your wellness dipped slightly this week. A bit more rest and routine consistency could help."
        else -> "Your wellness has been steady this week, keeping a consistent rhythm."
    }

    return "$trendSentence ${weakestIndicatorSentence(thisWeek)}"
}

private fun weakestIndicatorSentence(week: List<CognitiveDailySnapshot>): String {
    val averages = mapOf(
        "vocabulary" to week.map { it.vocabularyScore }.average(),
        "speech clarity" to week.map { it.speechClarity }.average(),
        "story recall" to week.map { it.storyRepeatScore }.average(),
        "social engagement" to week.map { it.socialEngagementScore }.average()
    )
    val weakest = averages.minByOrNull { it.value } ?: return ""
    return if (weakest.value < 70) {
        "This week, ${weakest.key} was a little lower than the rest — worth keeping an eye on."
    } else {
        "All your cognitive indicators looked healthy this week."
    }
}
