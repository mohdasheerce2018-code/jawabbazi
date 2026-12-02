package com.example.ui.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerScoreEntity
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.StageCard
import com.example.ui.components.StudioActionIconButton
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular

@Composable
fun TurnSpotlightBanner(
    activePlayer: PlayerScoreEntity?,
    nextPlayer: PlayerScoreEntity?,
    roundLabel: String,
    multiplier: Int,
    strikes: Int,
    stealActive: Boolean,
    isMuted: Boolean,
    isDarkTheme: Boolean,
    onExit: () -> Unit,
    onOpenHostPeek: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val spotlightColor = if (stealActive) palette.gold else palette.stageCyan
    val spotlightContainer = if (stealActive) {
        palette.goldContainer.copy(alpha = if (palette.isDark) 0.72f else 0.9f)
    } else {
        palette.stageCyanContainer.copy(alpha = if (palette.isDark) 0.78f else 0.92f)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Top Utility Row: Back, Round Info, Strikes, Host Peek, Mute, Theme
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioActionIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Pause and return to Home",
                    onClick = onExit,
                    modifier = Modifier.testTag("stage_back_button")
                )
                BroadcastPillBadge(
                    text = roundLabel,
                    containerColor = palette.cardSurface,
                    contentColor = palette.textPrimary,
                    borderColor = palette.cardBorder
                )
                if (multiplier > 1) {
                    BroadcastPillBadge(
                        text = "${multiplier}X FINAL",
                        containerColor = palette.gold,
                        contentColor = palette.onGold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Strike indicator pills (X X X)
                if (strikes > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.crimsonContainer,
                        border = BorderStroke(1.dp, palette.crimson)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            repeat(strikes) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Strike",
                                    tint = palette.crimson,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                StudioActionIconButton(
                    icon = Icons.Rounded.Visibility,
                    contentDescription = "Host Peek Private Answers",
                    tint = palette.gold,
                    borderColor = palette.gold.copy(alpha = 0.7f),
                    containerColor = palette.goldContainer.copy(alpha = 0.6f),
                    onClick = onOpenHostPeek,
                    modifier = Modifier.testTag("host_peek_button")
                )
                StudioActionIconButton(
                    icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "Unmute Sound" else "Mute Sound",
                    tint = if (isMuted) palette.crimson else palette.textPrimary,
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("stage_mute_button")
                )
                StudioActionIconButton(
                    icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle Light or Dark Theme",
                    tint = palette.textPrimary,
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("stage_theme_button")
                )
            }
        }

        // Bold Top Turn Spotlight Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = spotlightContainer,
            border = BorderStroke(1.5.dp, spotlightColor),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("turn_spotlight_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedContent(
                    targetState = activePlayer,
                    transitionSpec = {
                        (slideInVertically { -it / 2 } + fadeIn()) togetherWith
                            (slideOutVertically { it / 2 } + fadeOut())
                    },
                    label = "active_turn_transition",
                    modifier = Modifier.weight(1f)
                ) { current ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (current != null) {
                            PlayerAvatarBadge(
                                name = current.name,
                                colorIndex = current.colorIndex,
                                size = 38.dp,
                                highlighted = true
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (stealActive) "STEAL OPPORTUNITY" else "CURRENT TURN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = spotlightColor
                                )
                                if ((current?.currentStreak ?: 0) >= 2) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = palette.gold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${current?.currentStreak}x",
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = palette.gold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = current?.name ?: "Host Stage",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("current_turn_player_name")
                            )
                        }
                    }
                }

                if (nextPlayer != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.cardSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "UP NEXT",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            Text(
                                text = nextPlayer.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("up_next_player_name")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveScoreboardStrip(
    players: List<PlayerScoreEntity>,
    activePlayerId: Long?,
    onJumpTurn: (Int) -> Unit,
    onEditPlayer: (PlayerScoreEntity) -> Unit
) {
    val palette = JawabBaaziTokens.palette
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_scoreboard_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(players, key = { it.id }) { player ->
            val isActive = player.id == activePlayerId
            Surface(
                onClick = { onJumpTurn(player.seatIndex) },
                shape = RoundedCornerShape(12.dp),
                color = if (isActive) palette.stageCyanContainer else palette.cardSurface,
                border = BorderStroke(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = if (isActive) palette.stageCyan else palette.cardBorder
                ),
                modifier = Modifier.testTag("scoreboard_chip_${player.seatIndex}")
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerAvatarBadge(
                        name = player.name,
                        colorIndex = player.colorIndex,
                        size = 28.dp,
                        highlighted = isActive
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${player.score} pts",
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            color = if (isActive) palette.stageCyan else palette.gold
                        )
                    }
                    IconButton(
                        onClick = { onEditPlayer(player) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Adjust ${player.name} score",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LandscapeLeaderboardPanel(
    players: List<PlayerScoreEntity>,
    activePlayerId: Long?,
    onJumpTurn: (Int) -> Unit,
    onEditPlayer: (PlayerScoreEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = JawabBaaziTokens.palette
    StageCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LIVE LEADERBOARD",
                style = MaterialTheme.typography.labelMedium,
                color = palette.gold
            )
            Text(
                text = "Tap to assign turn",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(players, key = { it.id }) { player ->
                val isActive = player.id == activePlayerId
                Surface(
                    onClick = { onJumpTurn(player.seatIndex) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isActive) palette.stageCyanContainer else palette.elevatedSurface,
                    border = BorderStroke(
                        width = if (isActive) 1.5.dp else 1.dp,
                        color = if (isActive) palette.stageCyan else palette.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatarBadge(
                            name = player.name,
                            colorIndex = player.colorIndex,
                            size = 32.dp,
                            highlighted = isActive
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = player.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isActive) {
                                Text(
                                    text = "ON SPOTLIGHT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.stageCyan
                                )
                            }
                        }
                        Text(
                            text = "${player.score}",
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            color = palette.gold
                        )
                        IconButton(
                            onClick = { onEditPlayer(player) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit score",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostPeekBottomSheet(
    questionWithAnswers: QuestionWithAnswers,
    revealedIds: Set<Long>,
    onDismiss: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("host_peek_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BroadcastPillBadge(
                    text = "HOST PEEK — PRIVATE ANSWERS",
                    containerColor = palette.gold,
                    contentColor = palette.onGold,
                    icon = Icons.Rounded.Visibility
                )
                TextButton(onClick = onDismiss) {
                    Text("Close", color = palette.stageCyan)
                }
            }
            Text(
                text = "Viewing here does NOT flip tiles or expose answers on the main board.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )

            if (questionWithAnswers.question.type == QuestionType.DIRECT_QA) {
                StageCard(
                    borderColor = palette.gold,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "OFFICIAL ANSWER",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.gold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = questionWithAnswers.question.directAnswer,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                }
            } else {
                questionWithAnswers.sortedAnswers.forEach { ans ->
                    val isFlipped = ans.id in revealedIds
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isFlipped) palette.emeraldContainer else palette.elevatedSurface,
                        border = BorderStroke(1.dp, if (isFlipped) palette.emerald else palette.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${ans.rank}",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = palette.gold,
                                modifier = Modifier.width(30.dp)
                            )
                            Text(
                                text = ans.answerText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (isFlipped) "SHOWN" else "${ans.points} pts",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = if (isFlipped) palette.emerald else palette.stageCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StrikeRedXOverlay(
    event: StrikeOverlayEvent?,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val palette = JawabBaaziTokens.palette

    LaunchedEffect(event?.eventId) {
        if (event != null) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val count = event?.strikeCount ?: 1
        val scale by animateFloatAsState(
            targetValue = if (event != null) 1f else 0.4f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "strike_x_scale"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC180408))
                .clickable(onClick = onDismiss)
                .testTag("strike_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(count) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = palette.crimson,
                            border = BorderStroke(3.dp, Color(0xFFF8FAFC))
                        ) {
                            Box(
                                modifier = Modifier.size(96.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Strike X",
                                    tint = Color(0xFFF8FAFC),
                                    modifier = Modifier.size(68.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (count >= 3) "3 STRIKES — STEAL ALERT!" else "STRIKE $count",
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                    color = Color(0xFFF8FAFC)
                )
            }
        }
    }
}

@Composable
fun ScoreAdjustDialog(
    player: PlayerScoreEntity,
    onAdjustScore: (Int) -> Unit,
    onMakeActive: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAvatarBadge(
                    name = player.name,
                    colorIndex = player.colorIndex,
                    size = 36.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(player.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Current Score: ${player.score} pts",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        color = palette.gold
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Manual Host Score Adjustment",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(-50, -10, 10, 50).forEach { delta ->
                        OutlinedButton(
                            onClick = { onAdjustScore(delta) },
                            contentPadding = PaddingValues(vertical = 8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (delta > 0) palette.emerald else palette.crimson
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (delta > 0) "+$delta" else "$delta",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = if (delta > 0) palette.emerald else palette.crimson
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        onMakeActive()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.stageCyan,
                        contentColor = palette.onStageCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Bolt, null, Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Spotlight Turn Now")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = palette.gold)
            }
        }
    )
}
