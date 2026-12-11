package com.clockxtreme.alarm.missions.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.clockxtreme.alarm.data.MissionConfig
import com.clockxtreme.alarm.missions.MissionGenerators
import kotlinx.coroutines.delay

@Composable
fun MemoryMissionView(
    config: MissionConfig,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalRounds = config.count.coerceAtLeast(1)
    var currentRound by remember(config) { mutableIntStateOf(0) }
    var attemptSeed by remember(config, currentRound) { mutableIntStateOf(0) }
    val puzzle = remember(config, currentRound, attemptSeed) {
        MissionGenerators.generateMemoryPuzzle(config.difficulty)
    }

    var isPreviewPhase by remember(puzzle) { mutableStateOf(true) }
    var selectedIndices by remember(puzzle) { mutableStateOf(setOf<Int>()) }
    var wrongIndex by remember(puzzle) { mutableStateOf<Int?>(null) }

    LaunchedEffect(puzzle) {
        isPreviewPhase = true
        selectedIndices = emptySet()
        wrongIndex = null
        delay(2200L)
        isPreviewPhase = false
    }

    LaunchedEffect(wrongIndex) {
        if (wrongIndex != null) {
            delay(650L)
            attemptSeed += 1
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Rodada ${currentRound + 1} de $totalRounds",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = when {
                wrongIndex != null -> "Ops! Bloco errado. Reiniciando rodada..."
                isPreviewPhase -> "Memorize os blocos iluminados!"
                else -> "Toque nos ${puzzle.targetIndices.size} blocos corretos (${selectedIndices.size}/${puzzle.targetIndices.size})"
            },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = if (wrongIndex != null) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (row in 0 until puzzle.gridSize) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0 until puzzle.gridSize) {
                        val idx = row * puzzle.gridSize + col
                        val isTarget = idx in puzzle.targetIndices
                        val isSelected = idx in selectedIndices
                        val isWrong = wrongIndex == idx

                        val tileColor by animateColorAsState(
                            targetValue = when {
                                isWrong -> MaterialTheme.colorScheme.error
                                isPreviewPhase && isTarget -> MaterialTheme.colorScheme.primary
                                isSelected -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            label = "memoryTileColor"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tileColor)
                                .clickable(enabled = !isPreviewPhase && wrongIndex == null && !isSelected) {
                                    if (isTarget) {
                                        val updated = selectedIndices + idx
                                        selectedIndices = updated
                                        if (updated.size == puzzle.targetIndices.size) {
                                            val nextRound = currentRound + 1
                                            if (nextRound >= totalRounds) {
                                                onCompleted()
                                            } else {
                                                currentRound = nextRound
                                            }
                                        }
                                    } else {
                                        wrongIndex = idx
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}
