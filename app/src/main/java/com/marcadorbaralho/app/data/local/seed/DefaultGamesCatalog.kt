package com.marcadorbaralho.app.data.local.seed

import com.marcadorbaralho.app.data.local.entity.GameTemplateEntity
import com.marcadorbaralho.app.domain.model.GameTemplate
import com.marcadorbaralho.app.domain.model.QuickAction
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.domain.model.WinCondition

object DefaultGamesCatalog {
    fun getAll(): List<GameTemplateEntity> = defaultTemplates().map { GameTemplateEntity.fromDomain(it) }

    fun defaultTemplates(): List<GameTemplate> = listOf(
        GameTemplate(
            slug = "truco-paulista",
            name = "Truco Paulista",
            category = "Truco",
            uiMode = UiMode.TRUCO_DUEL,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 2,
            maxPlayers = 6,
            defaultPlayers = 2,
            defaultNames = listOf("NÓS", "ELES"),
            initialScore = 0,
            targetScore = 12,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = true,
            quickActions = listOf(
                QuickAction("+1", 1, "Tento normal"),
                QuickAction("Truco", 3, "Truco pedido e aceito"),
                QuickAction("Seis", 6, "Retruco / Seis"),
                QuickAction("Nove", 9, "Vale nove"),
                QuickAction("Doze", 12, "Vale doze")
            ),
            rulesSummary = "Duelo NÓS x ELES de 0 até 12 pontos (Mão de 11 e Mão de Ferro). Vitórias contam quedas."
        ),
        GameTemplate(
            slug = "truco-mineiro",
            name = "Truco Mineiro",
            category = "Truco",
            uiMode = UiMode.TRUCO_DUEL,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 2,
            maxPlayers = 6,
            defaultPlayers = 2,
            defaultNames = listOf("NÓS", "ELES"),
            initialScore = 0,
            targetScore = 12,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = true,
            quickActions = listOf(
                QuickAction("+2", 2, "Queda normal"),
                QuickAction("Truco", 4, "Truco mineiro (4 pts)"),
                QuickAction("Seis", 6, "Seis (6 pts)"),
                QuickAction("Nove", 9, "Nove (9 pts)"),
                QuickAction("Doze", 12, "Doze (12 pts)")
            ),
            rulesSummary = "Mão normal vale 2 pontos e Truco vale 4. Disputa de 0 até 12 pontos com Mão de 10."
        ),
        GameTemplate(
            slug = "pontinho",
            name = "Pontinho",
            category = "Eliminação",
            uiMode = UiMode.MULTIPLAYER_ELIMINATION,
            winCondition = WinCondition.LAST_STANDING,
            minPlayers = 2,
            maxPlayers = 12,
            defaultPlayers = 4,
            defaultNames = listOf("Jogador 1", "Jogador 2", "Jogador 3", "Jogador 4"),
            initialScore = 0,
            targetScore = 99,
            eliminationScore = 99,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = (1..10).map { value ->
                QuickAction("+$value", value, "Somar $value ponto(s)")
            },
            rulesSummary = "Todos começam com 0. A cada rodada somam pontos (1 a 10 ou manual); quem atingir o limite (padrão 99) é eliminado."
        ),
        GameTemplate(
            slug = "pife-cacheta",
            name = "Pife / Cacheta",
            category = "Eliminação",
            uiMode = UiMode.MULTIPLAYER_ELIMINATION,
            winCondition = WinCondition.LAST_STANDING,
            minPlayers = 2,
            maxPlayers = 12,
            defaultPlayers = 4,
            defaultNames = listOf("Jogador 1", "Jogador 2", "Jogador 3", "Jogador 4"),
            initialScore = 0,
            targetScore = 9,
            eliminationScore = 9,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = listOf(
                QuickAction("+1 Perdeu", 1, "Perdeu a rodada"),
                QuickAction("+2 De 1ª", 2, "Adversário bateu de primeira"),
                QuickAction("+1 Correu", 1, "Correu da rodada")
            ),
            rulesSummary = "Começa em 0 e soma pontos de derrota até o limite (padrão 9). Último jogador restante vence."
        ),
        GameTemplate(
            slug = "buraco-canastra",
            name = "Buraco / Canastra",
            category = "Mesa & Duplas",
            uiMode = UiMode.ROUND_TABLE,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 2,
            maxPlayers = 8,
            defaultPlayers = 2,
            defaultNames = listOf("NÓS", "ELES"),
            initialScore = 0,
            targetScore = 3000,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = listOf(
                QuickAction("Limpa +200", 200, "Canastra limpa"),
                QuickAction("Suja +100", 100, "Canastra suja"),
                QuickAction("Batida +100", 100, "Bateu a rodada"),
                QuickAction("+50", 50, "Bônus 50 pts")
            ),
            rulesSummary = "Pontuação acumulada de 0 até 3.000 pontos (ajustável) por rodadas e canastras."
        ),
        GameTemplate(
            slug = "tranca",
            name = "Tranca",
            category = "Mesa & Duplas",
            uiMode = UiMode.ROUND_TABLE,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 2,
            maxPlayers = 8,
            defaultPlayers = 2,
            defaultNames = listOf("NÓS", "ELES"),
            initialScore = 0,
            targetScore = 3000,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = listOf(
                QuickAction("Limpa +200", 200, "Canastra limpa"),
                QuickAction("Suja +100", 100, "Canastra suja"),
                QuickAction("3 Verm. +100", 100, "Três vermelho"),
                QuickAction("Batida +100", 100, "Bateu a rodada")
            ),
            rulesSummary = "Variação de canastra em duplas de 0 até 3.000 pontos com bônus de 3 vermelhos."
        ),
        GameTemplate(
            slug = "fodinha",
            name = "Fodinha",
            category = "Eliminação",
            uiMode = UiMode.MULTIPLAYER_ELIMINATION,
            winCondition = WinCondition.LAST_STANDING,
            minPlayers = 2,
            maxPlayers = 12,
            defaultPlayers = 5,
            defaultNames = listOf("Jogador 1", "Jogador 2", "Jogador 3", "Jogador 4", "Jogador 5"),
            initialScore = 0,
            targetScore = 5,
            eliminationScore = 5,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = listOf(
                QuickAction("+1 Erro", 1, "Errou 1 vaza"),
                QuickAction("+2 Erros", 2, "Errou 2 vazas"),
                QuickAction("+3 Erros", 3, "Errou 3 vazas")
            ),
            rulesSummary = "Começa em 0 e soma erros por rodada. Quem atingir o limite (padrão 5) é eliminado; último sobrevivente vence."
        ),
        GameTemplate(
            slug = "uno",
            name = "Uno",
            category = "Mesa & Família",
            uiMode = UiMode.ROUND_TABLE,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 2,
            maxPlayers = 12,
            defaultPlayers = 4,
            defaultNames = listOf("Jogador 1", "Jogador 2", "Jogador 3", "Jogador 4"),
            initialScore = 0,
            targetScore = 500,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = listOf(
                QuickAction("+5", 5, "Cartas numéricas"),
                QuickAction("+10", 10, "Cartas numéricas"),
                QuickAction("+20 Ação", 20, "Pular, Inverter ou +2"),
                QuickAction("+50 Curinga", 50, "Curinga ou +4")
            ),
            rulesSummary = "O vencedor da rodada soma de 0 até 500 pontos com as cartas restantes dos adversários."
        ),
        GameTemplate(
            slug = "sueca",
            name = "Sueca",
            category = "Mesa & Duplas",
            uiMode = UiMode.ROUND_TABLE,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 2,
            maxPlayers = 6,
            defaultPlayers = 2,
            defaultNames = listOf("NÓS", "ELES"),
            initialScore = 0,
            targetScore = 4,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = true,
            quickActions = listOf(
                QuickAction("+1 Jogo", 1, "Vitória simples (+60 pts)"),
                QuickAction("+2 Capote", 2, "Capote (+90 pts)"),
                QuickAction("+4 Bandeira", 4, "Bandeira (todas as vazas)")
            ),
            rulesSummary = "Partida em duplas de 0 até 4 jogos (vitória = 1, capote = 2, bandeira = 4)."
        ),
        GameTemplate(
            slug = "placar-livre",
            name = "Placar Livre",
            category = "Genérico",
            uiMode = UiMode.ROUND_TABLE,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 2,
            maxPlayers = 16,
            defaultPlayers = 2,
            defaultNames = listOf("Jogador 1", "Jogador 2"),
            initialScore = 0,
            targetScore = 100,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = listOf(
                QuickAction("+1", 1, "Adicionar 1"),
                QuickAction("+5", 5, "Adicionar 5"),
                QuickAction("+10", 10, "Adicionar 10"),
                QuickAction("+50", 50, "Adicionar 50")
            ),
            rulesSummary = "Marcador flexível de 0 até a meta escolhida para qualquer jogo de baralho."
        ),
        GameTemplate(
            slug = "dado-d6",
            name = "Dado (6 lados)",
            category = "Dados",
            uiMode = UiMode.DICE_ROLLER,
            winCondition = WinCondition.HIGHEST_REACHES_TARGET,
            minPlayers = 1,
            maxPlayers = 1,
            defaultPlayers = 1,
            defaultNames = listOf("Dado"),
            initialScore = 0,
            targetScore = null,
            eliminationScore = null,
            stepAmount = 1,
            allowNegative = false,
            trackQuedas = false,
            quickActions = emptyList(),
            rulesSummary = "Toque no dado para girar com animação e sortear um número aleatório de 1 a 6."
        )
    )
}
