package com.kinconnectai.ui.wellness

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kinconnectai.data.repository.CognitiveDailySnapshot
import com.kinconnectai.data.repository.WellnessRepository
import com.kinconnectai.data.repository.WellnessRepositoryImpl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WellnessViewModel(
    private val repository: WellnessRepository
) : ViewModel() {

    val uiState: StateFlow<WellnessUiState> = repository.observeRecent(DAYS_OF_HISTORY)
        .map { snapshots -> snapshots.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WellnessUiState())

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    private fun List<CognitiveDailySnapshot>.toUiState(): WellnessUiState {
        if (isEmpty()) return WellnessUiState(isLoading = true)

        // Already ordered newest-first by the DAO query.
        val thisWeek = take(7)
        val previousWeek = drop(7).take(7)

        return WellnessUiState(
            isLoading = false,
            today = first(),
            weeklyTrend = thisWeek.reversed(), // oldest-to-newest for a left-to-right graph
            timeline = this,
            weeklyInsight = computeWeeklyInsight(thisWeek, previousWeek)
        )
    }

    companion object {
        private const val DAYS_OF_HISTORY = 14

        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WellnessViewModel(WellnessRepositoryImpl(application)) as T
                }
            }
    }
}
