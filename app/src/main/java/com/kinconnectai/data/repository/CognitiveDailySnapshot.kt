package com.kinconnectai.data.repository

import com.kinconnectai.data.local.CognitiveDailyEntity
import java.time.LocalDate

data class CognitiveDailySnapshot(
    val date: LocalDate,
    val wellnessScore: Int,
    val vocabularyScore: Int,
    val sentenceComplexity: Int,
    val responseLatencyMillis: Long,
    val emotion: String,
    val speechClarity: Int,
    val storyRepeatScore: Int,
    val medicineAdherencePercent: Int,
    val routineCompletionPercent: Int,
    val socialEngagementScore: Int
)

fun CognitiveDailyEntity.toDomain() = CognitiveDailySnapshot(
    date = LocalDate.ofEpochDay(dateEpochDay),
    wellnessScore = wellnessScore,
    vocabularyScore = vocabularyScore,
    sentenceComplexity = sentenceComplexity,
    responseLatencyMillis = responseLatencyMillis,
    emotion = emotion,
    speechClarity = speechClarity,
    storyRepeatScore = storyRepeatScore,
    medicineAdherencePercent = medicineAdherencePercent,
    routineCompletionPercent = routineCompletionPercent,
    socialEngagementScore = socialEngagementScore
)
