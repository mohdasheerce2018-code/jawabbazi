package com.example.ui.podium

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PlayerScoreEntity
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.StageCard
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular

@Composable
fun PodiumScreen(
    viewModel: PodiumViewModel,
    onRematchStarted: (Long) -> Unit,
    onGoHome: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = JawabBaaziTokens.palette
    var animatePodium by remember { mutableStateOf(false) }

    LaunchedEffect(state.match?.session?.id) {
        if (state.match != null) {
            animatePodium = true
        }
    }

    Scaffold(
        containerColor = palette.stageBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Surface(
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onGoHome,
                            border = BorderStroke(1.dp, palette.cardBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("podium_home_button")
                        ) {
                            Icon(Icons.Rounded.Home, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Game", color = palette.textPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { viewModel.createRematch(onRematchStarted) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.gold,
                                contentColor = palette.onGold
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(52.dp)
                                .testTag("podium_rematch_button")
                        ) {
                            Icon(Icons.Rounded.Replay, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rematch", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val match = state.match
        if (match == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = palette.gold)
            }
            return@Scaffold
        }

        val ranked = match.rankedPlayers

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BroadcastPillBadge(
                            text = "MATCH FINALE • ${match.session.mode.label.uppercase()}",
                            containerColor = palette.goldContainer,
                            contentColor = palette.gold,
                            icon = Icons.Rounded.EmojiEvents
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (ranked.size == 1) "Solo Stage Complete" else "Championship Podium",
                            style = MaterialTheme.typography.headlineLarge,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = viewModel::announceWinnerAgain,
                            border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("podium_announce_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = "Announce Winner Aloud",
                                tint = palette.gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Announce Winner",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.gold
                            )
                        }
                    }
                }

                item {
                    BroadcastPodiumStage(
                        ranked = ranked,
                        revealed = animatePodium
                    )
                }

                if (state.awards.isNotEmpty()) {
                    item {
                        Text(
                            text = "SHOW HONORS",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            state.awards.forEach { award ->
                                AwardHonorCard(
                                    award = award,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "FULL STANDINGS",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                }

                itemsIndexed(ranked, key = { _, p -> p.id }) { idx, player ->
                    StageCard(
                        borderColor = if (idx == 0) palette.gold else palette.cardBorder,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                color = if (idx == 0) palette.gold else palette.textSecondary,
                                modifier = Modifier.width(34.dp)
                            )
                            PlayerAvatarBadge(
                                name = player.name,
                                colorIndex = player.colorIndex,
                                size = 34.dp,
                                highlighted = idx == 0
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = player.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${player.correctCount} correct • Best streak ${player.bestStreak}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = palette.textSecondary
                                )
                            }
                            Text(
                                text = "${player.score} pts",
                                style = MaterialTheme.typography.titleLarge.tabular(),
                                color = if (idx == 0) palette.gold else palette.stageCyan
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun BroadcastPodiumStage(
    ranked: List<PlayerScoreEntity>,
    revealed: Boolean
) {
    val palette = JawabBaaziTokens.palette
    val first = ranked.getOrNull(0)
    val second = ranked.getOrNull(1)
    val third = ranked.getOrNull(2)

    StageCard(
        borderColor = palette.gold.copy(alpha = 0.7f),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("podium_stage_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom
        ) {
            if (second != null) {
                PodiumPillar(
                    player = second,
                    rank = 2,
                    targetHeight = 92.dp,
                    revealed = revealed,
                    accentColor = Color(0xFF94A3B8),
                    modifier = Modifier.weight(1f)
                )
            }
            if (first != null) {
                PodiumPillar(
                    player = first,
                    rank = 1,
                    targetHeight = 128.dp,
                    revealed = revealed,
                    accentColor = palette.gold,
                    modifier = Modifier.weight(1.12f)
                )
            }
            if (third != null) {
                PodiumPillar(
                    player = third,
                    rank = 3,
                    targetHeight = 72.dp,
                    revealed = revealed,
                    accentColor = Color(0xFFD97706),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PodiumPillar(
    player: PlayerScoreEntity,
    rank: Int,
    targetHeight: Dp,
    revealed: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = JawabBaaziTokens.palette
    val animatedHeight by animateDpAsState(
        targetValue = if (revealed) targetHeight else 16.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "podium_height_$rank"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerAvatarBadge(
            name = player.name,
            colorIndex = player.colorIndex,
            size = if (rank == 1) 52.dp else 42.dp,
            highlighted = rank == 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = player.name,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${player.score} pts",
            style = MaterialTheme.typography.labelLarge.tabular(),
            color = accentColor
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(animatedHeight)
                .background(
                    color = accentColor.copy(alpha = if (palette.isDark) 0.24f else 0.18f),
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.headlineMedium.tabular(),
                color = accentColor,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun AwardHonorCard(
    award: PodiumAward,
    modifier: Modifier = Modifier
) {
    val palette = JawabBaaziTokens.palette
    val (icon, tint) = when (award.iconKey) {
        "trophy" -> Icons.Rounded.EmojiEvents to palette.gold
        "bolt" -> Icons.Rounded.Bolt to palette.stageCyan
        else -> Icons.Rounded.LocalFireDepartment to palette.emerald
    }

    StageCard(
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = award.title,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = award.player.name,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = award.subtitle,
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
