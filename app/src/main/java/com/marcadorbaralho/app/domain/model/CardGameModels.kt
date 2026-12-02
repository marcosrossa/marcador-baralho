package com.marcadorbaralho.app.domain.model

enum class UiMode(val label: String) {
    TRUCO_DUEL("Duelo (Truco)"),
    MULTIPLAYER_ELIMINATION("Eliminação / Vidas"),
    ROUND_TABLE("Mesa por Rodadas"),
    DICE_ROLLER("Dado 6 Lados")
}

enum class WinCondition(val label: String) {
    HIGHEST_REACHES_TARGET("Quem atingir a meta primeiro vence"),
    LAST_STANDING("Último jogador restante vence"),
    LOWEST_SCORE("Menor pontuação vence")
}

enum class MatchStatus {
    IN_PROGRESS,
    FINISHED
}

enum class AuditActionType(val displayLabel: String) {
    QUICK_BUTTON("Botão rápido"),
    INCREMENT("Botão +"),
    DECREMENT("Botão -"),
    MANUAL_EDIT("Edição manual"),
    ROUND_ENTRY("Lançamento de rodada"),
    UNDO("Desfazer"),
    QUEDA_WIN("Vitória de queda"),
    ROUND_WIN("Bateu / Venceu a rodada"),
    NAME_CHANGE("Alteração de nome"),
    REENTRY("Reentrada (Colar)")
}

data class QuickAction(
    val label: String,
    val delta: Int,
    val description: String = ""
)

data class GameTemplate(
    val id: Long = 0L,
    val slug: String,
    val name: String,
    val category: String,
    val uiMode: UiMode,
    val winCondition: WinCondition,
    val minPlayers: Int,
    val maxPlayers: Int,
    val defaultPlayers: Int,
    val defaultNames: List<String>,
    val initialScore: Int,
    val targetScore: Int?,
    val eliminationScore: Int?,
    val stepAmount: Int,
    val allowNegative: Boolean,
    val trackQuedas: Boolean,
    val quickActions: List<QuickAction>,
    val rulesSummary: String,
    val isCustom: Boolean = false
)

data class MatchSummary(
    val id: Long,
    val gameTemplateId: Long,
    val gameName: String,
    val uiMode: UiMode,
    val status: MatchStatus,
    val currentRound: Int,
    val initialScore: Int,
    val targetScore: Int?,
    val eliminationScore: Int?,
    val startedAtMillis: Long,
    val finishedAtMillis: Long?,
    val winnerName: String?,
    val participantCount: Int,
    val suspiciousCount: Int
)

data class Participant(
    val id: Long,
    val matchId: Long,
    val playerProfileId: Long? = null,
    val secondaryProfileId: Long? = null,
    val partnerName: String? = null,
    val positionOrder: Int,
    val name: String,
    val currentScore: Int,
    val quedasWon: Int,
    val roundsWon: Int = 0,
    val isEliminated: Boolean,
    val reentriesCount: Int
)

data class PlayerProfile(
    val id: Long,
    val name: String,
    val isSelf: Boolean,
    val createdAtMillis: Long
)

data class PlayerGameWinStat(
    val gameName: String,
    val wins: Int
)

data class PlayerProfileStats(
    val profile: PlayerProfile,
    val matchesPlayed: Int,
    val totalWins: Int,
    val totalRoundsWon: Int,
    val winsByGame: List<PlayerGameWinStat>
)

data class PresetSlot(
    val name: String,
    val profileId: Long? = null,
    val primaryMemberName: String = "",
    val partnerName: String = "",
    val secondaryProfileId: Long? = null
)

data class GamePreset(
    val id: Long,
    val gameTemplateId: Long,
    val name: String,
    val isDuos: Boolean,
    val initialScore: Int,
    val targetScore: Int?,
    val eliminationScore: Int?,
    val slots: List<PresetSlot>,
    val createdAtMillis: Long
)

data class AuditLogEntry(
    val id: Long,
    val matchId: Long,
    val participantId: Long,
    val sequenceNumber: Int,
    val roundNumber: Int,
    val timestampMillis: Long,
    val participantNameSnapshot: String,
    val previousScore: Int,
    val newScore: Int,
    val delta: Int,
    val actionType: AuditActionType,
    val actionLabel: String,
    val note: String,
    val isSuspicious: Boolean,
    val suspiciousReason: String?,
    val previousHash: String,
    val entryHash: String
)

data class MatchDetails(
    val matchId: Long,
    val gameTemplate: GameTemplate,
    val status: MatchStatus,
    val currentRound: Int,
    val initialScore: Int,
    val targetScore: Int?,
    val eliminationScore: Int?,
    val startedAtMillis: Long,
    val finishedAtMillis: Long?,
    val winnerName: String?,
    val participants: List<Participant>,
    val auditLogs: List<AuditLogEntry>
)

data class AuditIntegrityReport(
    val isValid: Boolean,
    val totalEntries: Int,
    val suspiciousEntries: Int,
    val brokenSequenceNumber: Int? = null
)

data class PlayerWinStat(
    val playerName: String,
    val wins: Int
)

data class GamePlayStat(
    val gameName: String,
    val matchesCount: Int
)

data class OverallStats(
    val totalMatches: Int,
    val finishedMatches: Int,
    val inProgressMatches: Int,
    val totalAuditEvents: Int,
    val totalSuspiciousEvents: Int,
    val topWinners: List<PlayerWinStat>,
    val topGames: List<GamePlayStat>
)
