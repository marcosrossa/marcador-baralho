package com.marcadorbaralho.app.ui.screens.scoreboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marcadorbaralho.app.domain.model.MatchDetails
import com.marcadorbaralho.app.domain.model.MatchStatus
import com.marcadorbaralho.app.domain.model.Participant
import com.marcadorbaralho.app.ui.screens.scoreboard.RoundEntry

@Composable
fun EliminationScoreboardView(
    details: MatchDetails,
    roundEntries: Map<Long, RoundEntry>,
    onClickParticipant: (Participant) -> Unit,
    onRename: (Participant) -> Unit,
    onReentry: (Participant) -> Unit
) {
    val isFinished = details.status == MatchStatus.FINISHED
    val limitScore = (details.eliminationScore ?: details.targetScore ?: 99).coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!isFinished) {
            Text(
                text = "Toque em cada jogador para lançar os pontos ou marcar quem bateu",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        details.participants.forEach { participant ->
            val entry = roundEntries[participant.id]
            val borderStroke = when {
                participant.isEliminated -> BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                entry is RoundEntry.Bateu -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                entry is RoundEntry.Points && entry.delta < 0 -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
                entry is RoundEntry.Points -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            }

            val cardContainer = if (participant.isEliminated) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isFinished && !participant.isEliminated) {
                        onClickParticipant(participant)
                    },
                shape = RoundedCornerShape(20.dp),
                border = borderStroke,
                colors = CardDefaults.cardColors(containerColor = cardContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = participant.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (!isFinished) {
                                    IconButton(
                                        onClick = { onRename(participant) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Renomear",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "🏆 ${participant.roundsWon} batida(s) • Limite $limitScore",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (participant.isEliminated) {
                                Surface(
                                    color = MaterialTheme.colorScheme.error,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "ELIMINADO",
                                        color = MaterialTheme.colorScheme.onError,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (participant.reentriesCount > 0) {
                                Text(
                                    text = "Reentradas: ${participant.reentriesCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isFinished && !participant.isEliminated) {
                                RoundEntryBadge(entry = entry)
                            }
                            Text(
                                text = participant.currentScore.toString(),
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Black,
                                color = if (participant.isEliminated) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    val progress = (participant.currentScore.toFloat() / limitScore.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (participant.isEliminated && !isFinished) {
                        FilledTonalButton(
                            onClick = { onReentry(participant) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reentrada (Colar na maior pontuação)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoundEntryBadge(entry: RoundEntry?) {
    when (entry) {
        null -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "Lançar",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
        is RoundEntry.Bateu -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "🏆 Bateu (0)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
        is RoundEntry.Points -> {
            val isNeg = entry.delta < 0
            val label = when {
                entry.delta > 0 -> "+${entry.delta} na rodada"
                entry.delta < 0 -> "${entry.delta} na rodada"
                else -> "0 na rodada"
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isNeg) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isNeg) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
