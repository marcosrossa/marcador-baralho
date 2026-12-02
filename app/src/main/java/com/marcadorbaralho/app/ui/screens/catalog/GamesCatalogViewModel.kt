package com.marcadorbaralho.app.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.model.GameTemplate
import com.marcadorbaralho.app.domain.model.MatchStatus
import com.marcadorbaralho.app.domain.model.MatchSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class GamesCatalogUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Todos",
    val categories: List<String> = listOf("Todos"),
    val games: List<GameTemplate> = emptyList(),
    val activeMatches: List<MatchSummary> = emptyList()
)

class GamesCatalogViewModel(repository: CardGameRepository) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow("Todos")

    val uiState: StateFlow<GamesCatalogUiState> = combine(
        repository.observeGameTemplates(),
        repository.observeMatchSummaries(),
        searchQuery,
        selectedCategory
    ) { templates, matches, query, category ->
        val allCategories = listOf("Todos") + templates.map { it.category }.distinct().sorted()
        val filtered = templates.filter { game ->
            val matchesQuery = query.isBlank() ||
                game.name.contains(query, ignoreCase = true) ||
                game.category.contains(query, ignoreCase = true)
            val matchesCategory = category == "Todos" || game.category == category
            matchesQuery && matchesCategory
        }
        GamesCatalogUiState(
            searchQuery = query,
            selectedCategory = category,
            categories = allCategories,
            games = filtered,
            activeMatches = matches.filter { it.status == MatchStatus.IN_PROGRESS }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GamesCatalogUiState()
    )

    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }

    class Factory(private val repository: CardGameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GamesCatalogViewModel(repository) as T
    }
}
