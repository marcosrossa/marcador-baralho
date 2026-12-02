package com.marcadorbaralho.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.model.MatchSummary
import com.marcadorbaralho.app.domain.model.OverallStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryStatsViewModel(
    private val repository: CardGameRepository
) : ViewModel() {

    val matches: StateFlow<List<MatchSummary>> = repository.observeMatchSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats: StateFlow<OverallStats> = repository.observeOverallStats()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            OverallStats(0, 0, 0, 0, 0, emptyList(), emptyList())
        )

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(matchId)
        }
    }

    class Factory(private val repository: CardGameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HistoryStatsViewModel(repository) as T
    }
}
