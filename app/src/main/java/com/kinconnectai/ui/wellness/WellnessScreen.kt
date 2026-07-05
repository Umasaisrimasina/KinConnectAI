package com.kinconnectai.ui.wellness

import android.app.Application
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kinconnectai.data.repository.CognitiveDailySnapshot
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WellnessScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: WellnessViewModel = viewModel(factory = WellnessViewModel.factory(application))
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text(text = "Your Wellness", style = MaterialTheme.typography.headlineMedium) }
        item { WellnessScoreCard(uiState.today) }
        item { TodayStatusCard(uiState.today) }
        item { MoodSummaryCard(uiState.today, uiState.weeklyTrend) }
        item { WeeklyTrendCard(uiState.weeklyTrend) }
        item { DailyCognitiveSummaryCard(uiState.today) }
        item { CognitiveIndicatorsCard(uiState.today) }
        item { ResponseHistoryCard(uiState.timeline) }
        item { WeeklyInsightCard(uiState.weeklyInsight) }
        item { WellnessTimelineCard(uiState.timeline) }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun WellnessScoreCard(today: CognitiveDailySnapshot?) {
    val score = today?.wellnessScore ?: 0
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val ringColor = MaterialTheme.colorScheme.primary

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Wellness Score", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 18.dp.toPx()
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        size = arcSize,
                        topLeft = topLeft
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * (score / 100f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        size = arcSize,
                        topLeft = topLeft
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = score.toString(), style = MaterialTheme.typography.headlineLarge)
                    Text(text = "/ 100", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(text = wellnessBandLabel(score), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun TodayStatusCard(today: CognitiveDailySnapshot?) {
    SectionCard(title = "Today's Status") {
        if (today == null) {
            Text(text = "Gathering today's data…", style = MaterialTheme.typography.bodyLarge)
            return@SectionCard
        }
        Text(
            text = today.date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(16.dp))
        StatusRow(label = "Medication", value = "${today.medicineAdherencePercent}% taken")
        StatusRow(label = "Daily Routine", value = "${today.routineCompletionPercent}% completed")
        StatusRow(label = "Social Engagement", value = ratingLabelFor(today.socialEngagementScore))
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MoodSummaryCard(today: CognitiveDailySnapshot?, weekOldestFirst: List<CognitiveDailySnapshot>) {
    SectionCard(title = "Mood") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = moodEmojiFor(today?.emotion), style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = today?.emotion ?: "—", style = MaterialTheme.typography.titleLarge)
                Text(text = "How you've been feeling today", style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (weekOldestFirst.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                weekOldestFirst.forEach { day ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = moodEmojiFor(day.emotion), style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = day.date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private fun moodEmojiFor(emotion: String?): String = when (emotion) {
    "Happy", "Cheerful" -> "😄"
    "Content", "Calm" -> "🙂"
    "Tired" -> "😴"
    else -> "🙂"
}

@Composable
private fun WeeklyTrendCard(days: List<CognitiveDailySnapshot>) {
    SectionCard(title = "Weekly Trend") {
        if (days.isEmpty()) {
            Text(text = "Gathering this week's data…", style = MaterialTheme.typography.bodyLarge)
            return@SectionCard
        }

        val maxScore = days.maxOf { it.wellnessScore }
        val minScore = days.minOf { it.wellnessScore }
        val range = (maxScore - minScore).coerceAtLeast(1)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEach { day ->
                val barHeight = 60 + ((day.wellnessScore - minScore) * 80 / range)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = day.wellnessScore.toString(), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(barHeight.dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = day.date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyCognitiveSummaryCard(today: CognitiveDailySnapshot?) {
    SectionCard(title = "Daily Cognitive Summary") {
        Text(
            text = today?.let { dailyCognitiveSummary(it) } ?: "Gathering today's cognitive data…",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun CognitiveIndicatorsCard(today: CognitiveDailySnapshot?) {
    SectionCard(title = "Cognitive Indicators") {
        if (today == null) {
            Text(text = "Gathering today's indicators…", style = MaterialTheme.typography.bodyLarge)
            return@SectionCard
        }
        cognitiveIndicatorsFor(today).forEachIndexed { index, indicator ->
            IndicatorRow(indicator)
            if (index != 4) Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun IndicatorRow(indicator: CognitiveIndicator) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = indicator.label, style = MaterialTheme.typography.bodyLarge)
            Text(text = indicator.ratingLabel, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val filledDots = (indicator.score / 20).coerceIn(0, 5)
            repeat(5) { index ->
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (index < filledDots) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
private fun ResponseHistoryCard(timeline: List<CognitiveDailySnapshot>) {
    SectionCard(title = "Response History") {
        timeline.take(5).forEach { day ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = day.date.format(DateTimeFormatter.ofPattern("MMM d")),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = responseSpeedDescription(day.responseLatencyMillis),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(text = moodEmojiFor(day.emotion), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

private fun responseSpeedDescription(latencyMillis: Long): String {
    val seconds = latencyMillis / 1000.0
    return if (latencyMillis <= 2000) {
        "Responded in %.1fs — right on pace".format(seconds)
    } else {
        "Responded in %.1fs — a little slower".format(seconds)
    }
}

@Composable
private fun WeeklyInsightCard(insight: String) {
    SectionCard(title = "Weekly Insight") {
        Text(
            text = insight.ifBlank { "Gathering this week's insight…" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun WellnessTimelineCard(timeline: List<CognitiveDailySnapshot>) {
    SectionCard(title = "Wellness Timeline") {
        timeline.forEach { day ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = day.date.format(DateTimeFormatter.ofPattern("EEE, MMM d")),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${day.wellnessScore} · ${wellnessBandLabel(day.wellnessScore)}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
