package com.kinconnectai.data.repository

import android.content.Context
import com.kinconnectai.data.local.CognitiveDailyEntity
import com.kinconnectai.data.local.KinConnectDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Single source of truth for the Cognitive Wellness Dashboard. Reads from the
 * same `cognitive_daily` Room table the real backend's Cognitive Baseline
 * Engine is planned to write into — for now, [ensureSeeded] fills that table
 * with mock data so the dashboard has something real to render. Swapping in
 * the real engine later means changing what writes into this table, not the
 * ViewModel or UI that read from it.
 */
interface WellnessRepository {
    fun observeRecent(days: Int): Flow<List<CognitiveDailySnapshot>>
    suspend fun ensureSeeded()
}

class WellnessRepositoryImpl(context: Context) : WellnessRepository {

    private val dao = KinConnectDatabase.getInstance(context).cognitiveDailyDao()

    override fun observeRecent(days: Int): Flow<List<CognitiveDailySnapshot>> =
        dao.observeRecent(days).map { entities -> entities.map { it.toDomain() } }

    override suspend fun ensureSeeded() {
        if (dao.count() > 0) return
        val today = LocalDate.now()
        dao.insertAll(
            MOCK_DAILY_VALUES.mapIndexed { offset, values ->
                values.toEntity(today.minusDays(offset.toLong()))
            }
        )
    }

    private data class MockDay(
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
    ) {
        fun toEntity(date: LocalDate) = CognitiveDailyEntity(
            dateEpochDay = date.toEpochDay(),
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
    }

    companion object {
        // Hardcoded 14-day mock feed standing in for the real Cognitive
        // Baseline Engine output. Index 0 = today, index 13 = 13 days ago.
        private val MOCK_DAILY_VALUES = listOf(
            MockDay(82, 78, 74, 1800, "Content", 88, 80, 100, 90, 70),
            MockDay(79, 76, 72, 2000, "Calm", 85, 78, 100, 85, 65),
            MockDay(85, 82, 79, 1600, "Happy", 90, 84, 100, 95, 80),
            MockDay(74, 70, 68, 2400, "Tired", 80, 72, 67, 70, 55),
            MockDay(88, 85, 81, 1500, "Cheerful", 92, 86, 100, 100, 85),
            MockDay(77, 74, 70, 2100, "Calm", 83, 75, 100, 80, 60),
            MockDay(80, 77, 73, 1900, "Content", 86, 79, 100, 85, 68),
            MockDay(76, 73, 69, 2200, "Calm", 82, 74, 100, 75, 58),
            MockDay(83, 80, 76, 1700, "Happy", 89, 82, 100, 90, 75),
            MockDay(71, 68, 65, 2500, "Tired", 78, 70, 67, 65, 50),
            MockDay(86, 83, 80, 1550, "Cheerful", 91, 85, 100, 95, 82),
            MockDay(78, 75, 71, 2000, "Content", 84, 76, 100, 80, 63),
            MockDay(81, 78, 74, 1850, "Calm", 87, 79, 100, 88, 70),
            MockDay(75, 72, 68, 2150, "Tired", 81, 73, 83, 72, 56)
        )
    }
}
