package com.marcadorbaralho.app.ui.screens.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.model.PlayerProfileStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlayersViewModel(
    private val repository: CardGameRepository
) : ViewModel() {

    val players: StateFlow<List<PlayerProfileStats>> = repository.observePlayerProfilesWithStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun createPlayer(name: String) {
        viewModelScope.launch {
            repository.createPlayerProfile(name)
        }
    }

    fun deletePlayer(profileId: Long) {
        viewModelScope.launch {
            repository.deletePlayerProfile(profileId)
        }
    }

    class Factory(private val repository: CardGameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PlayersViewModel(repository) as T
    }
}
