package com.marcadorbaralho.app.data.repository

import androidx.room.withTransaction
import com.marcadorbaralho.app.data.local.AppDatabase
import com.marcadorbaralho.app.data.local.converter.TemplateCodec
import com.marcadorbaralho.app.data.local.entity.GamePresetEntity
import com.marcadorbaralho.app.data.local.entity.GameTemplateEntity
import com.marcadorbaralho.app.data.local.entity.MatchEntity
import com.marcadorbaralho.app.data.local.entity.ParticipantEntity
import com.marcadorbaralho.app.data.local.entity.PlayerProfileEntity
import com.marcadorbaralho.app.data.local.entity.ScoreAuditLogEntity
import com.marcadorbaralho.app.data.local.seed.DefaultGamesCatalog
import com.marcadorbaralho.app.domain.AuditHashCalculator
import com.marcadorbaralho.app.domain.ScoringEngine
import com.marcadorbaralho.app.domain.model.AuditActionType
import com.marcadorbaralho.app.domain.model.AuditIntegrityReport
import com.marcadorbaralho.app.domain.model.AuditLogEntry
import com.marcadorbaralho.app.domain.model.GamePlayStat
import com.marcadorbaralho.app.domain.model.GamePreset
import com.marcadorbaralho.app.domain.model.GameTemplate
import com.marcadorbaralho.app.domain.model.MatchDetails
import com.marcadorbaralho.app.domain.model.MatchStatus
import com.marcadorbaralho.app.domain.model.MatchSummary
import com.marcadorbaralho.app.domain.model.OverallStats
import com.marcadorbaralho.app.domain.model.PlayerGameWinStat
import com.marcadorbaralho.app.domain.model.PlayerProfile
import com.marcadorbaralho.app.domain.model.PlayerProfileStats
import com.marcadorbaralho.app.domain.model.PlayerWinStat
import com.marcadorbaralho.app.domain.model.PresetSlot
import com.marcadorbaralho.app.domain.model.QuickAction
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.domain.model.WinCondition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class CardGameRepository(private val db: AppDatabase) {
    private val gameTemplateDao = db.gameTemplateDao()
    private val matchDao = db.matchDao()
    private val auditLogDao = db.auditLogDao()
    private val playerProfileDao = db.playerProfileDao()
    private val gamePresetDao = db.gamePresetDao()

    suspend fun ensureDefaultCatalogSeeded() {
        gameTemplateDao.insertAll(DefaultGamesCatalog.getAll())
        if (playerProfileDao.getSelfProfile() == null) {
            playerProfileDao.insert(PlayerProfileEntity(name = "EU", isSelf = true))
        }
    }

    fun observePlayerProfiles(): Flow<List<PlayerProfile>> =
        playerProfileDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observePlayerProfilesWithStats(): Flow<List<PlayerProfileStats>> {
        return combine(
            playerProfileDao.observeAll(),
            playerProfileDao.observeProfileParticipationStats(),
            playerProfileDao.observeProfileWinsByGame()
        ) { profiles, participationStats, winsByGame ->
            val statsMap = participationStats.associateBy { it.profileId }
            val winsGrouped = winsByGame.groupBy { it.winnerProfileId }

            profiles.map { entity ->
                val pStats = statsMap[entity.id]
                val gameWins = winsGrouped[entity.id].orEmpty().map {
                    PlayerGameWinStat(gameName = it.gameNameSnapshot, wins = it.wins)
                }
                PlayerProfileStats(
                    profile = entity.toDomain(),
                    matchesPlayed = pStats?.matchesPlayed ?: 0,
                    totalWins = gameWins.sumOf { it.wins },
                    totalRoundsWon = pStats?.totalRoundsWon ?: 0,
                    winsByGame = gameWins
                )
            }
        }
    }

    suspend fun createPlayerProfile(name: String): Long? {
        val clean = name.trim()
        if (clean.isEmpty()) return null
        val existing = playerProfileDao.findByNameIgnoreCase(clean)
        if (existing != null) return existing.id
        return playerProfileDao.insert(PlayerProfileEntity(name = clean, isSelf = false))
    }

    suspend fun deletePlayerProfile(profileId: Long) {
        playerProfileDao.deleteNonSelf(profileId)
    }

    fun observeGameTemplates(): Flow<List<GameTemplate>> =
        gameTemplateDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getGameTemplate(templateId: Long): GameTemplate? =
        gameTemplateDao.getById(templateId)?.toDomain()

    suspend fun updateGameTemplateDefaults(
        templateId: Long,
        initialScore: Int,
        targetScore: Int?,
        eliminationScore: Int?,
        defaultPlayers: Int
    ) {
        gameTemplateDao.updateDefaults(
            templateId = templateId,
            initialScore = initialScore,
            targetScore = targetScore,
            eliminationScore = eliminationScore,
            defaultPlayers = defaultPlayers.coerceIn(2, 16)
        )
    }

    fun observePresetsForGame(templateId: Long): Flow<List<GamePreset>> =
        gamePresetDao.observeForTemplate(templateId).map { list -> list.map { it.toDomain() } }

    suspend fun saveGamePreset(
        templateId: Long,
        name: String,
        isDuos: Boolean,
        initialScore: Int,
        targetScore: Int?,
        eliminationScore: Int?,
        slots: List<PresetSlot>
    ): Long {
        return gamePresetDao.insert(
            GamePresetEntity(
                gameTemplateId = templateId,
                name = name.trim(),
                isDuos = isDuos,
                initialScore = initialScore,
                targetScore = targetScore,
                eliminationScore = eliminationScore,
                slotsEncoded = TemplateCodec.encodePresetSlots(slots)
            )
        )
    }

    suspend fun deleteGamePreset(presetId: Long) {
        gamePresetDao.deleteById(presetId)
    }

    suspend fun saveCustomGameTemplate(
        name: String,
        category: String,
        uiMode: UiMode,
        winCondition: WinCondition,
        defaultPlayers: Int,
        initialScore: Int,
        targetScore: Int?,
        eliminationScore: Int?,
        stepAmount: Int,
        allowNegative: Boolean,
        trackQuedas: Boolean,
        quickActions: List<QuickAction>,
        rulesSummary: String
    ): Long {
        val cleanName = name.trim()
        val slug = "custom-" + cleanName.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-') + "-" + System.currentTimeMillis()
        val defaultNames = if (defaultPlayers == 2 && uiMode == UiMode.TRUCO_DUEL) {
            listOf("NÓS", "ELES")
        } else {
            (1..defaultPlayers).map { "Jogador $it" }
        }
        val entity = GameTemplateEntity.fromDomain(
            GameTemplate(
                slug = slug,
                name = cleanName,
                category = category.ifBlank { "Personalizado" },
                uiMode = uiMode,
                winCondition = winCondition,
                minPlayers = 2,
                maxPlayers = 16,
                defaultPlayers = defaultPlayers.coerceIn(2, 16),
                defaultNames = defaultNames,
                initialScore = initialScore,
                targetScore = targetScore,
                eliminationScore = eliminationScore,
                stepAmount = stepAmount.coerceAtLeast(1),
                allowNegative = allowNegative,
                trackQuedas = trackQuedas,
                quickActions = quickActions,
                rulesSummary = rulesSummary.ifBlank { "Jogo personalizado cadastrado pelo usuário." },
                isCustom = true
            )
        )
        return gameTemplateDao.insert(entity)
    }

    suspend fun createMatch(
        templateId: Long,
        playerNames: List<String>,
        playerProfileIds: List<Long?> = List(playerNames.size) { null },
        secondaryProfileIds: List<Long?> = List(playerNames.size) { null },
        partnerNames: List<String?> = List(playerNames.size) { null },
        gameNameOverride: String? = null,
        initialScore: Int,
        targetScore: Int?,
        eliminationScore: Int?
    ): Long {
        val template = gameTemplateDao.getById(templateId)?.toDomain()
            ?: error("Modelo de jogo não encontrado: $templateId")

        val resolvedGameName = gameNameOverride?.trim()?.ifEmpty { null } ?: template.name

        return db.withTransaction {
            val matchId = matchDao.insertMatch(
                MatchEntity(
                    gameTemplateId = template.id,
                    gameNameSnapshot = resolvedGameName,
                    uiModeSnapshot = template.uiMode.name,
                    status = MatchStatus.IN_PROGRESS.name,
                    currentRound = 1,
                    initialScoreOverride = initialScore,
                    targetScoreOverride = targetScore,
                    eliminationScoreOverride = eliminationScore,
                    startedAtMillis = System.currentTimeMillis(),
                    finishedAtMillis = null,
                    winnerName = null,
                    winnerProfileId = null,
                    secondaryWinnerProfileId = null
                )
            )

            val participants = playerNames.mapIndexed { index, rawName ->
                val cleanName = rawName.trim().ifEmpty { "Jogador ${index + 1}" }
                ParticipantEntity(
                    matchId = matchId,
                    playerProfileId = playerProfileIds.getOrNull(index),
                    secondaryProfileId = secondaryProfileIds.getOrNull(index),
                    partnerName = partnerNames.getOrNull(index)?.trim()?.ifEmpty { null },
                    positionOrder = index,
                    name = cleanName,
                    currentScore = initialScore,
                    quedasWon = 0,
                    roundsWon = 0,
                    isEliminated = false,
                    reentriesCount = 0
                )
            }
            matchDao.insertParticipants(participants)
            matchId
        }
    }

    fun observeMatchDetails(matchId: Long): Flow<MatchDetails?> {
        return combine(
            matchDao.observeMatch(matchId),
            matchDao.observeParticipants(matchId),
            auditLogDao.observeLogsForMatch(matchId)
        ) { match, participants, logs ->
            if (match == null) return@combine null
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@combine null
            MatchDetails(
                matchId = match.id,
                gameTemplate = template,
                status = MatchStatus.entries.firstOrNull { it.name == match.status } ?: MatchStatus.IN_PROGRESS,
                currentRound = match.currentRound,
                initialScore = match.initialScoreOverride,
                targetScore = match.targetScoreOverride,
                eliminationScore = match.eliminationScoreOverride,
                startedAtMillis = match.startedAtMillis,
                finishedAtMillis = match.finishedAtMillis,
                winnerName = match.winnerName,
                participants = participants.map { it.toDomain() },
                auditLogs = logs.map { it.toDomain() }
            )
        }
    }

    fun observeMatchSummaries(): Flow<List<MatchSummary>> {
        return matchDao.observeMatchList().map { rows ->
            rows.map { row ->
                MatchSummary(
                    id = row.id,
                    gameTemplateId = row.gameTemplateId,
                    gameName = row.gameNameSnapshot,
                    uiMode = UiMode.entries.firstOrNull { it.name == row.uiModeSnapshot } ?: UiMode.ROUND_TABLE,
                    status = MatchStatus.entries.firstOrNull { it.name == row.status } ?: MatchStatus.IN_PROGRESS,
                    currentRound = row.currentRound,
                    initialScore = row.initialScoreOverride,
                    targetScore = row.targetScoreOverride,
                    eliminationScore = row.eliminationScoreOverride,
                    startedAtMillis = row.startedAtMillis,
                    finishedAtMillis = row.finishedAtMillis,
                    winnerName = row.winnerName,
                    participantCount = row.participantCount,
                    suspiciousCount = row.suspiciousCount
                )
            }
        }
    }

    fun observeAuditLogs(matchId: Long): Flow<List<AuditLogEntry>> =
        auditLogDao.observeLogsForMatch(matchId).map { list -> list.map { it.toDomain() } }

    fun verifyIntegrity(logsDescOrAsc: List<AuditLogEntry>): AuditIntegrityReport {
        val asc = logsDescOrAsc.sortedBy { it.sequenceNumber }
        return AuditHashCalculator.verifyChain(asc)
    }

    fun observeOverallStats(): Flow<OverallStats> {
        return combine(
            matchDao.observeMatchList(),
            auditLogDao.observeTotalAuditCount(),
            auditLogDao.observeSuspiciousAuditCount(),
            matchDao.observeTopWinners(),
            matchDao.observeTopGames()
        ) { matches, totalAudit, suspiciousAudit, winners, games ->
            val finished = matches.count { it.status == MatchStatus.FINISHED.name }
            OverallStats(
                totalMatches = matches.size,
                finishedMatches = finished,
                inProgressMatches = matches.size - finished,
                totalAuditEvents = totalAudit,
                totalSuspiciousEvents = suspiciousAudit,
                topWinners = winners.map { PlayerWinStat(it.winnerName, it.wins) },
                topGames = games.map { GamePlayStat(it.gameNameSnapshot, it.matchesCount) }
            )
        }
    }

    suspend fun applyScoreDelta(
        matchId: Long,
        participantId: Long,
        delta: Int,
        actionType: AuditActionType,
        actionLabel: String,
        note: String = ""
    ) {
        db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction
            val participant = matchDao.getParticipantById(participantId) ?: return@withTransaction

            val newScore = ScoringEngine.applyDelta(
                currentScore = participant.currentScore,
                delta = delta,
                allowNegative = template.allowNegative
            )
            val actualDelta = newScore - participant.currentScore
            val eliminated = ScoringEngine.shouldEliminate(
                newScore = newScore,
                uiMode = template.uiMode,
                eliminationScore = match.eliminationScoreOverride
            )

            matchDao.updateParticipant(
                participant.copy(
                    currentScore = newScore,
                    isEliminated = eliminated
                )
            )

            appendAuditLogLocked(
                match = match,
                template = template,
                participantId = participant.id,
                participantName = participant.name,
                previousScore = participant.currentScore,
                newScore = newScore,
                delta = actualDelta,
                actionType = actionType,
                actionLabel = actionLabel,
                note = note
            )
        }
    }

    suspend fun setManualScore(
        matchId: Long,
        participantId: Long,
        targetNewScore: Int,
        note: String
    ) {
        db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction
            val participant = matchDao.getParticipantById(participantId) ?: return@withTransaction

            val clampedScore = ScoringEngine.clampScore(targetNewScore, template.allowNegative)
            val delta = clampedScore - participant.currentScore
            if (delta == 0) return@withTransaction

            val eliminated = ScoringEngine.shouldEliminate(
                newScore = clampedScore,
                uiMode = template.uiMode,
                eliminationScore = match.eliminationScoreOverride
            )

            matchDao.updateParticipant(
                participant.copy(
                    currentScore = clampedScore,
                    isEliminated = eliminated
                )
            )

            appendAuditLogLocked(
                match = match,
                template = template,
                participantId = participant.id,
                participantName = participant.name,
                previousScore = participant.currentScore,
                newScore = clampedScore,
                delta = delta,
                actionType = AuditActionType.MANUAL_EDIT,
                actionLabel = "Edição manual ($clampedScore)",
                note = note.trim()
            )
        }
    }

    suspend fun recordBatchRound(
        matchId: Long,
        deltasByParticipant: Map<Long, Int>,
        winnerParticipantId: Long? = null,
        note: String = ""
    ) {
        db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction
            val participants = matchDao.getParticipants(matchId)

            val roundNum = match.currentRound
            for (participant in participants) {
                val isRoundWinner = participant.id == winnerParticipantId
                // Quem bateu faz automaticamente 0 pontos na rodada
                val delta = if (isRoundWinner) 0 else (deltasByParticipant[participant.id] ?: 0)
                val nextRoundsWon = if (isRoundWinner) participant.roundsWon + 1 else participant.roundsWon

                if (delta == 0 && !isRoundWinner) continue

                val newScore = ScoringEngine.applyDelta(
                    currentScore = participant.currentScore,
                    delta = delta,
                    allowNegative = template.allowNegative
                )
                val actualDelta = newScore - participant.currentScore
                val eliminated = ScoringEngine.shouldEliminate(
                    newScore = newScore,
                    uiMode = template.uiMode,
                    eliminationScore = match.eliminationScoreOverride
                )

                matchDao.updateParticipant(
                    participant.copy(
                        currentScore = newScore,
                        roundsWon = nextRoundsWon,
                        isEliminated = eliminated
                    )
                )

                if (isRoundWinner) {
                    appendAuditLogLocked(
                        match = match,
                        template = template,
                        participantId = participant.id,
                        participantName = participant.name,
                        previousScore = participant.currentScore,
                        newScore = participant.currentScore,
                        delta = 0,
                        actionType = AuditActionType.ROUND_WIN,
                        actionLabel = "Bateu a rodada #$roundNum (0 pts • Total: $nextRoundsWon)",
                        note = note.trim()
                    )
                } else {
                    val actionType = if (actualDelta < 0) AuditActionType.DECREMENT else AuditActionType.ROUND_ENTRY
                    appendAuditLogLocked(
                        match = match,
                        template = template,
                        participantId = participant.id,
                        participantName = participant.name,
                        previousScore = participant.currentScore,
                        newScore = newScore,
                        delta = actualDelta,
                        actionType = actionType,
                        actionLabel = "Rodada $roundNum (${if (actualDelta >= 0) "+$actualDelta" else "$actualDelta"})",
                        note = note.trim()
                    )
                }
            }

            matchDao.updateMatch(match.copy(currentRound = roundNum + 1))
        }
    }

    suspend fun recordRoundWinner(
        matchId: Long,
        winnerParticipantId: Long,
        advanceRound: Boolean = true
    ) {
        db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction
            val participant = matchDao.getParticipantById(winnerParticipantId) ?: return@withTransaction

            val nextRoundsWon = participant.roundsWon + 1
            matchDao.updateParticipant(participant.copy(roundsWon = nextRoundsWon))

            appendAuditLogLocked(
                match = match,
                template = template,
                participantId = participant.id,
                participantName = participant.name,
                previousScore = participant.currentScore,
                newScore = participant.currentScore,
                delta = 0,
                actionType = AuditActionType.ROUND_WIN,
                actionLabel = "Bateu a rodada #${match.currentRound} (Total: $nextRoundsWon)",
                note = "Vencedor da rodada"
            )

            if (advanceRound) {
                matchDao.updateMatch(match.copy(currentRound = match.currentRound + 1))
            }
        }
    }

    suspend fun advanceRound(matchId: Long) {
        val match = matchDao.getMatchById(matchId) ?: return
        matchDao.updateMatch(match.copy(currentRound = match.currentRound + 1))
    }

    suspend fun renameParticipant(
        matchId: Long,
        participantId: Long,
        newName: String
    ) {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return

        db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction
            val participant = matchDao.getParticipantById(participantId) ?: return@withTransaction
            if (participant.name == cleanName) return@withTransaction

            val oldName = participant.name
            matchDao.updateParticipant(participant.copy(name = cleanName))

            appendAuditLogLocked(
                match = match,
                template = template,
                participantId = participant.id,
                participantName = cleanName,
                previousScore = participant.currentScore,
                newScore = participant.currentScore,
                delta = 0,
                actionType = AuditActionType.NAME_CHANGE,
                actionLabel = "Nome: $oldName → $cleanName",
                note = "Alteração de nome"
            )
        }
    }

    suspend fun recordTrucoQuedaWinAndReset(
        matchId: Long,
        winnerParticipantId: Long
    ) {
        db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction
            val participants = matchDao.getParticipants(matchId)

            for (p in participants) {
                val isWinner = p.id == winnerParticipantId
                val updated = p.copy(
                    currentScore = match.initialScoreOverride,
                    quedasWon = if (isWinner) p.quedasWon + 1 else p.quedasWon,
                    isEliminated = false
                )
                matchDao.updateParticipant(updated)

                if (isWinner) {
                    appendAuditLogLocked(
                        match = match,
                        template = template,
                        participantId = p.id,
                        participantName = p.name,
                        previousScore = p.currentScore,
                        newScore = match.initialScoreOverride,
                        delta = 0,
                        actionType = AuditActionType.QUEDA_WIN,
                        actionLabel = "Queda #${updated.quedasWon} vencida (placar zerado)",
                        note = "Nova queda iniciada"
                    )
                }
            }
            matchDao.updateMatch(match.copy(currentRound = match.currentRound + 1))
        }
    }

    suspend fun reentryEliminatedParticipant(matchId: Long, participantId: Long) {
        db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction
            val participants = matchDao.getParticipants(matchId)
            val target = participants.firstOrNull { it.id == participantId } ?: return@withTransaction

            val reentryScore = ScoringEngine.calculateReentryScore(
                participants = participants.map { it.toDomain() },
                fallbackInitialScore = match.initialScoreOverride
            )

            matchDao.updateParticipant(
                target.copy(
                    currentScore = reentryScore,
                    isEliminated = false,
                    reentriesCount = target.reentriesCount + 1
                )
            )

            appendAuditLogLocked(
                match = match,
                template = template,
                participantId = target.id,
                participantName = target.name,
                previousScore = target.currentScore,
                newScore = reentryScore,
                delta = reentryScore - target.currentScore,
                actionType = AuditActionType.REENTRY,
                actionLabel = "Reentrada (colou com $reentryScore pts)",
                note = "Reentrada #${target.reentriesCount + 1}"
            )
        }
    }

    suspend fun undoLastAction(matchId: Long): Boolean {
        return db.withTransaction {
            val match = matchDao.getMatchById(matchId) ?: return@withTransaction false
            val template = gameTemplateDao.getById(match.gameTemplateId)?.toDomain() ?: return@withTransaction false
            val logsAsc = auditLogDao.getLogsOrderedAsc(matchId)
            val lastScoreChange = logsAsc.lastOrNull {
                it.delta != 0 && it.actionType != AuditActionType.QUEDA_WIN.name
            } ?: return@withTransaction false

            val participant = matchDao.getParticipantById(lastScoreChange.participantId)
                ?: return@withTransaction false

            val revertedDelta = -lastScoreChange.delta
            val newScore = ScoringEngine.clampScore(
                participant.currentScore + revertedDelta,
                template.allowNegative
            )
            val eliminated = ScoringEngine.shouldEliminate(
                newScore = newScore,
                uiMode = template.uiMode,
                eliminationScore = match.eliminationScoreOverride
            )

            matchDao.updateParticipant(
                participant.copy(
                    currentScore = newScore,
                    isEliminated = eliminated
                )
            )

            appendAuditLogLocked(
                match = match,
                template = template,
                participantId = participant.id,
                participantName = participant.name,
                previousScore = participant.currentScore,
                newScore = newScore,
                delta = newScore - participant.currentScore,
                actionType = AuditActionType.UNDO,
                actionLabel = "Desfez: ${lastScoreChange.actionLabel}",
                note = "Reversão do evento #${lastScoreChange.sequenceNumber}"
            )
            true
        }
    }

    suspend fun finishMatch(
        matchId: Long,
        winnerName: String?,
        winnerProfileId: Long? = null,
        secondaryWinnerProfileId: Long? = null
    ) {
        val match = matchDao.getMatchById(matchId) ?: return
        if (match.status == MatchStatus.FINISHED.name) return
        matchDao.updateMatch(
            match.copy(
                status = MatchStatus.FINISHED.name,
                finishedAtMillis = System.currentTimeMillis(),
                winnerName = winnerName?.trim()?.ifEmpty { null },
                winnerProfileId = winnerProfileId,
                secondaryWinnerProfileId = secondaryWinnerProfileId
            )
        )
    }

    suspend fun finishAndRematch(
        matchId: Long,
        winnerName: String?,
        winnerProfileId: Long? = null,
        secondaryWinnerProfileId: Long? = null
    ): Long? {
        return db.withTransaction {
            val oldMatch = matchDao.getMatchById(matchId) ?: return@withTransaction null
            val oldParticipants = matchDao.getParticipants(matchId)

            if (oldMatch.status != MatchStatus.FINISHED.name) {
                matchDao.updateMatch(
                    oldMatch.copy(
                        status = MatchStatus.FINISHED.name,
                        finishedAtMillis = System.currentTimeMillis(),
                        winnerName = winnerName?.trim()?.ifEmpty { null },
                        winnerProfileId = winnerProfileId,
                        secondaryWinnerProfileId = secondaryWinnerProfileId
                    )
                )
            }

            val newMatchId = matchDao.insertMatch(
                MatchEntity(
                    gameTemplateId = oldMatch.gameTemplateId,
                    gameNameSnapshot = oldMatch.gameNameSnapshot,
                    uiModeSnapshot = oldMatch.uiModeSnapshot,
                    status = MatchStatus.IN_PROGRESS.name,
                    currentRound = 1,
                    initialScoreOverride = oldMatch.initialScoreOverride,
                    targetScoreOverride = oldMatch.targetScoreOverride,
                    eliminationScoreOverride = oldMatch.eliminationScoreOverride,
                    startedAtMillis = System.currentTimeMillis(),
                    finishedAtMillis = null,
                    winnerName = null,
                    winnerProfileId = null,
                    secondaryWinnerProfileId = null
                )
            )

            val newParticipants = oldParticipants.mapIndexed { index, old ->
                ParticipantEntity(
                    matchId = newMatchId,
                    playerProfileId = old.playerProfileId,
                    secondaryProfileId = old.secondaryProfileId,
                    partnerName = old.partnerName,
                    positionOrder = index,
                    name = old.name,
                    currentScore = oldMatch.initialScoreOverride,
                    quedasWon = 0,
                    roundsWon = 0,
                    isEliminated = false,
                    reentriesCount = 0
                )
            }
            matchDao.insertParticipants(newParticipants)
            newMatchId
        }
    }

    suspend fun deleteMatch(matchId: Long) {
        matchDao.deleteMatch(matchId)
    }

    private suspend fun appendAuditLogLocked(
        match: MatchEntity,
        template: GameTemplate,
        participantId: Long,
        participantName: String,
        previousScore: Int,
        newScore: Int,
        delta: Int,
        actionType: AuditActionType,
        actionLabel: String,
        note: String
    ) {
        val existingLogs = auditLogDao.getLogsOrderedAsc(match.id)
        val latest = existingLogs.lastOrNull()
        val nextSeq = (latest?.sequenceNumber ?: 0) + 1
        val prevHash = latest?.entryHash ?: AuditHashCalculator.GENESIS_HASH
        val now = System.currentTimeMillis()
        val lastParticipantTimestamp = existingLogs.lastOrNull { it.participantId == participantId }?.timestampMillis

        val usesNegativeQuickActions = template.quickActions.any { it.delta < 0 }
        val (isSuspicious, reason) = AuditHashCalculator.evaluateSuspicion(
            actionType = actionType,
            delta = delta,
            gameUsesNegativeQuickActions = usesNegativeQuickActions,
            nowMillis = now,
            previousParticipantLogTimestamp = lastParticipantTimestamp
        )

        val entryHash = AuditHashCalculator.computeHash(
            previousHash = prevHash,
            matchId = match.id,
            sequenceNumber = nextSeq,
            timestampMillis = now,
            participantId = participantId,
            previousScore = previousScore,
            newScore = newScore,
            delta = delta,
            actionType = actionType,
            participantNameSnapshot = participantName
        )

        auditLogDao.insertLog(
            ScoreAuditLogEntity(
                matchId = match.id,
                participantId = participantId,
                sequenceNumber = nextSeq,
                roundNumber = match.currentRound,
                timestampMillis = now,
                participantNameSnapshot = participantName,
                previousScore = previousScore,
                newScore = newScore,
                delta = delta,
                actionType = actionType.name,
                actionLabel = actionLabel,
                note = note,
                isSuspicious = isSuspicious,
                suspiciousReason = reason,
                previousHash = prevHash,
                entryHash = entryHash
            )
        )
    }
}
