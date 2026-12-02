package com.marcadorbaralho.app.ui.screens.audit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.model.AuditIntegrityReport
import com.marcadorbaralho.app.domain.model.AuditLogEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class AuditFilter(val label: String) {
    ALL("Todos"),
    SUSPICIOUS_ONLY("Suspeitos / Manuais")
}

data class AuditLogUiState(
    val matchTitle: String = "Auditoria da Partida",
    val selectedFilter: AuditFilter = AuditFilter.ALL,
    val selectedParticipant: String? = null,
    val participants: List<String> = emptyList(),
    val logs: List<AuditLogEntry> = emptyList(),
    val integrityReport: AuditIntegrityReport = AuditIntegrityReport(
        isValid = true,
        totalEntries = 0,
        suspiciousEntries = 0
    )
)

class AuditLogViewModel(
    matchId: Long,
    repository: CardGameRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(AuditFilter.ALL)
    private val selectedParticipant = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AuditLogUiState> = combine(
        repository.observeMatchDetails(matchId),
        repository.observeAuditLogs(matchId),
        selectedFilter,
        selectedParticipant
    ) { details, logs, filter, participantFilter ->
        val report = repository.verifyIntegrity(logs)
        val participantNames = logs.map { it.participantNameSnapshot }.distinct().sorted()
        val filtered = logs.filter { entry ->
            val passSuspicious = filter == AuditFilter.ALL || entry.isSuspicious
            val passParticipant = participantFilter == null || entry.participantNameSnapshot == participantFilter
            passSuspicious && passParticipant
        }
        AuditLogUiState(
            matchTitle = details?.gameTemplate?.name?.let { "Auditoria • $it" } ?: "Auditoria Antifraude",
            selectedFilter = filter,
            selectedParticipant = participantFilter,
            participants = participantNames,
            logs = filtered,
            integrityReport = report
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuditLogUiState()
    )

    fun setFilter(filter: AuditFilter) {
        selectedFilter.value = filter
    }

    fun selectParticipant(name: String?) {
        selectedParticipant.value = if (selectedParticipant.value == name) null else name
    }

    class Factory(
        private val matchId: Long,
        private val repository: CardGameRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AuditLogViewModel(matchId, repository) as T
    }
}
