package com.kinconnectai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row per day of cognitive feature data — mirrors the fields the
 * backend's Cognitive Baseline Engine is planned to produce (vocabulary
 * score, sentence complexity, response latency, emotion, speech clarity,
 * story recall, medicine adherence, routine completion, social engagement),
 * plus a composite wellness score. Until that engine exists, this table is
 * filled with mock data (see WellnessRepository); the real engine can later
 * write into this same table without any UI/ViewModel changes.
 */
@Entity(tableName = "cognitive_daily")
data class CognitiveDailyEntity(
    @PrimaryKey val dateEpochDay: Long,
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
