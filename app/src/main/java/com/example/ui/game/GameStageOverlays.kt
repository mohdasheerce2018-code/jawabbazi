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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerScoreEntity
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
import com.example.data.local.SurveyAnswerEntity
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.StageCard
import com.example.ui.components.StudioActionIconButton
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular
import kotlin.math.roundToInt

@Composable
fun TurnSpotlightBanner(
    activePlayer: PlayerScoreEntity?,
    nextPlayer: PlayerScoreEntity?,
    roundLabel: String,
    multiplier: Double,
    multiplierLabel: String,
    strikes: Int,
    stealActive: Boolean,
    tvSafeMode: Boolean,
    isMaximized: Boolean,
    isVoiceEnabled: Boolean,
    isMuted: Boolean,
    isDarkTheme: Boolean,
    onOpenPauseMenu: () -> Unit,
    onToggleTvSafe: () -> Unit,
    onOpenHostPeek: () -> Unit,
    onToggleMaximize: () -> Unit,
    onToggleVoice: () -> Unit,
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

    if (isMaximized) {
        // Ultra-compact Maximized Stage top bar so Question + Flip Board fill maximum space
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = spotlightContainer,
            border = BorderStroke(1.5.dp, spotlightColor),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("maximized_stage_header")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (activePlayer != null) {
                        PlayerAvatarBadge(
                            name = activePlayer.name,
                            colorIndex = activePlayer.colorIndex,
                            size = 30.dp,
                            highlighted = true
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${if (stealActive) "STEAL" else "TURN"} • $roundLabel${if (multiplier > 1.0) " • $multiplierLabel" else ""}",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = spotlightColor,
                            maxLines = 1
                        )
                        Text(
                            text = activePlayer?.name ?: "Host Stage",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("current_turn_player_name")
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (strikes > 0) {
                        StrikeMiniPills(strikes = strikes)
                    }
                    StudioActionIconButton(
                        icon = if (tvSafeMode) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = if (tvSafeMode) "Unlock TV Safe Mode" else "Lock TV Safe Mode",
                        tint = if (tvSafeMode) palette.crimson else palette.textPrimary,
                        borderColor = if (tvSafeMode) palette.crimson else palette.cardBorder,
                        containerColor = if (tvSafeMode) palette.crimsonContainer else palette.cardSurface,
                        onClick = onToggleTvSafe,
                        modifier = Modifier.testTag("stage_tv_safe_button")
                    )
                    StudioActionIconButton(
                        icon = Icons.Rounded.Visibility,
                        contentDescription = "Host Sheet Private Answers",
                        tint = if (tvSafeMode) palette.textSecondary else palette.gold,
                        borderColor = if (tvSafeMode) palette.cardBorder else palette.gold.copy(alpha = 0.7f),
                        containerColor = if (tvSafeMode) palette.cardSurface else palette.goldContainer.copy(alpha = 0.6f),
                        onClick = onOpenHostPeek,
                        modifier = Modifier.testTag("host_peek_button")
                    )
                    StudioActionIconButton(
                        icon = Icons.Rounded.FullscreenExit,
                        contentDescription = "Exit Maximized Stage",
                        tint = palette.stageCyan,
                        borderColor = palette.stageCyan,
                        onClick = onToggleMaximize,
                        modifier = Modifier.testTag("stage_maximize_button")
                    )
                }
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Top Utility Row: Menu, Round Info, Strikes, TV-Safe, Host Sheet, Maximize, Voice, Mute, Theme
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudioActionIconButton(
                    icon = Icons.Rounded.Menu,
                    contentDescription = "Show Menu and Rules",
                    onClick = onOpenPauseMenu,
                    modifier = Modifier.testTag("stage_menu_button")
                )
                BroadcastPillBadge(
                    text = roundLabel,
                    containerColor = palette.cardSurface,
                    contentColor = palette.textPrimary,
                    borderColor = palette.cardBorder
                )
                if (multiplier > 1.0) {
                    BroadcastPillBadge(
                        text = multiplierLabel,
                        containerColor = palette.gold,
                        contentColor = palette.onGold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (strikes > 0) {
                    StrikeMiniPills(strikes = strikes)
                }

                StudioActionIconButton(
                    icon = if (tvSafeMode) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = if (tvSafeMode) "Unlock TV Safe Mode" else "Lock Audience / TV Safe Mode",
                    tint = if (tvSafeMode) palette.crimson else palette.textPrimary,
                    borderColor = if (tvSafeMode) palette.crimson else palette.cardBorder,
                    containerColor = if (tvSafeMode) palette.crimsonContainer else palette.cardSurface,
                    onClick = onToggleTvSafe,
                    modifier = Modifier.testTag("stage_tv_safe_button")
                )
                StudioActionIconButton(
                    icon = Icons.Rounded.Visibility,
                    contentDescription = "Host Sheet Private Answers",
                    tint = if (tvSafeMode) palette.textSecondary else palette.gold,
                    borderColor = if (tvSafeMode) palette.cardBorder else palette.gold.copy(alpha = 0.7f),
                    containerColor = if (tvSafeMode) palette.cardSurface else palette.goldContainer.copy(alpha = 0.6f),
                    onClick = onOpenHostPeek,
                    modifier = Modifier.testTag("host_peek_button")
                )
                StudioActionIconButton(
                    icon = Icons.Rounded.Fullscreen,
                    contentDescription = "Maximize Stage Fullscreen",
                    tint = palette.stageCyan,
                    onClick = onToggleMaximize,
                    modifier = Modifier.testTag("stage_maximize_button")
                )
                StudioActionIconButton(
                    icon = if (isVoiceEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                    contentDescription = if (isVoiceEnabled) "Mute Voice Announcer" else "Enable Voice Announcer",
                    tint = if (isVoiceEnabled) palette.gold else palette.textSecondary,
                    onClick = onToggleVoice,
                    modifier = Modifier.testTag("stage_voice_button")
                )
                StudioActionIconButton(
                    icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "Unmute Sound Effects" else "Mute Sound Effects",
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
private fun StrikeMiniPills(strikes: Int) {
    val palette = JawabBaaziTokens.palette
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.crimsonContainer,
        border = BorderStroke(1.dp, palette.crimson)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(strikes) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Strike",
                    tint = palette.crimson,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun TurnCountdownTimerBar(
    configuredSeconds: Int,
    secondsLeft: Int,
    isRunning: Boolean,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit
) {
    if (configuredSeconds <= 0) return
    val palette = JawabBaaziTokens.palette
    val progress = (secondsLeft.toFloat() / configuredSeconds.toFloat()).coerceIn(0f, 1f)
    val isUrgent = secondsLeft in 1..5
    val accent = when {
        secondsLeft == 0 -> palette.crimson
        isUrgent -> palette.crimson
        secondsLeft <= (configuredSeconds / 3) -> palette.gold
        else -> palette.stageCyan
    }

    StageCard(
        borderColor = accent.copy(alpha = if (isRunning || isUrgent) 0.9f else 0.55f),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("turn_timer_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (secondsLeft == 0) "TIME UP" else "TURN CLOCK",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = "${secondsLeft}s / ${configuredSeconds}s",
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        color = accent,
                        modifier = Modifier.testTag("turn_timer_text")
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = accent,
                    trackColor = palette.elevatedSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
            StudioActionIconButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Reset Turn Timer",
                tint = palette.textSecondary,
                onClick = onResetTimer,
                modifier = Modifier.testTag("turn_timer_reset_button")
            )
            StudioActionIconButton(
                icon = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pause Turn Timer" else "Start Turn Timer",
                tint = if (isRunning) palette.onCrimson else palette.onStageCyan,
                containerColor = if (isRunning) palette.crimson else palette.stageCyan,
                borderColor = if (isRunning) palette.crimson else palette.stageCyan,
                onClick = onToggleTimer,
                modifier = Modifier.testTag("turn_timer_toggle_button")
            )
        }
    }
}

@Composable
fun RoundNavigatorBar(
    displayedRoundIndex: Int,
    activeRoundIndex: Int,
    totalRounds: Int,
    isReviewingPastRound: Boolean,
    awardEntries: List<String>,
    onStepRound: (Int) -> Unit,
    onSelectRound: (Int) -> Unit,
    onReturnToActive: () -> Unit
) {
    if (totalRounds <= 1 && !isReviewingPastRound) return
    val palette = JawabBaaziTokens.palette

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("round_navigator_bar")
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isReviewingPastRound) palette.goldContainer.copy(alpha = if (palette.isDark) 0.55f else 0.85f) else palette.cardSurface,
            border = BorderStroke(1.dp, if (isReviewingPastRound) palette.gold else palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onStepRound(-1) },
                    enabled = displayedRoundIndex > 0,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("round_nav_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous Round",
                        tint = if (displayedRoundIndex > 0) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f)
                    )
                }

                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items((0..activeRoundIndex).toList(), key = { it }) { idx ->
                        val isSelected = idx == displayedRoundIndex
                        val isLive = idx == activeRoundIndex
                        Surface(
                            onClick = { onSelectRound(idx) },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isSelected && isLive -> palette.stageCyan
                                isSelected -> palette.gold
                                else -> palette.elevatedSurface
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isSelected && isLive -> palette.stageCyan
                                    isSelected -> palette.gold
                                    else -> palette.cardBorder
                                }
                            ),
                            modifier = Modifier.testTag("round_pill_${idx + 1}")
                        ) {
                            Text(
                                text = if (isLive) "R${idx + 1} LIVE" else "R${idx + 1}",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = when {
                                    isSelected && isLive -> palette.onStageCyan
                                    isSelected -> palette.onGold
                                    else -> palette.textSecondary
                                },
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onStepRound(1) },
                    enabled = displayedRoundIndex < activeRoundIndex,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("round_nav_next_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next Played Round",
                        tint = if (displayedRoundIndex < activeRoundIndex) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f)
                    )
                }
            }
        }

        if (isReviewingPastRound) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.stageCyanContainer.copy(alpha = if (palette.isDark) 0.7f else 0.9f),
                border = BorderStroke(1.dp, palette.stageCyan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = palette.stageCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "REVIEWING ROUND ${displayedRoundIndex + 1} OF $totalRounds",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = palette.stageCyan
                            )
                        }
                        TextButton(
                            onClick = onReturnToActive,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("return_to_live_round_button")
                        ) {
                            Text(
                                text = "Back to Live R${activeRoundIndex + 1}",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = palette.gold
                            )
                        }
                    }
                    if (awardEntries.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(awardEntries) { entry ->
                                BroadcastPillBadge(
                                    text = entry,
                                    containerColor = palette.cardSurface,
                                    contentColor = palette.emerald,
                                    borderColor = palette.emerald.copy(alpha = 0.5f)
                                )
                            }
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
    multiplier: Double,
    isReviewMode: Boolean,
    onRevealSurveyAnswer: (SurveyAnswerEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val isSurvey = questionWithAnswers.question.type == QuestionType.SURVEY

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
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
                    text = "HOST SHEET — PRIVATE CHECKER",
                    containerColor = palette.gold,
                    contentColor = palette.onGold,
                    icon = Icons.Rounded.Visibility
                )
                TextButton(onClick = onDismiss) {
                    Text("Close", color = palette.stageCyan)
                }
            }
            Text(
                text = if (isSurvey && !isReviewMode) {
                    "Verify spoken answers with accepted synonyms below. Tap any unrevealed answer to flip it live on the main board."
                } else {
                    "Private Host reference. Viewing here does not expose answers on the main board."
                },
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
                    val canDirectReveal = isSurvey && !isFlipped && !isReviewMode
                    val scaledPts = (ans.points * multiplier).roundToInt()

                    Surface(
                        onClick = {
                            if (canDirectReveal) {
                                onRevealSurveyAnswer(ans)
                            }
                        },
                        enabled = canDirectReveal,
                        shape = RoundedCornerShape(12.dp),
                        color = if (isFlipped) palette.emeraldContainer else palette.elevatedSurface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isFlipped -> palette.emerald
                                canDirectReveal -> palette.stageCyan.copy(alpha = 0.65f)
                                else -> palette.cardBorder
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("host_sheet_answer_${ans.rank}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                Spacer(modifier = Modifier.width(8.dp))
                                if (canDirectReveal) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.stageCyan
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.TouchApp,
                                                contentDescription = null,
                                                tint = palette.onStageCyan,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "REVEAL +$scaledPts",
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                color = palette.onStageCyan
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = if (isFlipped) "SHOWN" else "$scaledPts pts",
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        color = if (isFlipped) palette.emerald else palette.stageCyan
                                    )
                                }
                            }
                            if (ans.synonymHints.isNotBlank()) {
                                Text(
                                    text = "Accept: ${ans.synonymHints}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    modifier = Modifier.padding(start = 30.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StagePauseMenuDialog(
    tvSafeMode: Boolean,
    isVoiceEnabled: Boolean,
    isMuted: Boolean,
    isDarkTheme: Boolean,
    onOpenRules: () -> Unit,
    onToggleTvSafe: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleTheme: () -> Unit,
    onExitToHome: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = {
            Text(
                text = "Show Controls & Pause",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Match progress and scores are auto-saved offline in Room.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenRules()
                    },
                    border = BorderStroke(1.dp, palette.gold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_menu_rules_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = palette.gold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("How to Play & Game Rules", color = palette.gold, style = MaterialTheme.typography.labelLarge)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleTvSafe,
                        border = BorderStroke(1.dp, if (tvSafeMode) palette.crimson else palette.cardBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (tvSafeMode) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = if (tvSafeMode) palette.crimson else palette.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (tvSafeMode) "TV Safe ON" else "TV Safe OFF",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tvSafeMode) palette.crimson else palette.textPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = onToggleVoice,
                        border = BorderStroke(1.dp, if (isVoiceEnabled) palette.gold else palette.cardBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isVoiceEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                            contentDescription = null,
                            tint = if (isVoiceEnabled) palette.gold else palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isVoiceEnabled) "Voice ON" else "Voice OFF",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isVoiceEnabled) palette.gold else palette.textSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleMute,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isMuted) palette.crimson else palette.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isMuted) "SFX Muted" else "SFX Active",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = onToggleTheme,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = palette.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isDarkTheme) "Light Theme" else "Dark Stage",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary
                        )
                    }
                }

                HorizontalDivider(color = palette.cardBorder)

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onExitToHome()
                    },
                    border = BorderStroke(1.dp, palette.crimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_menu_exit_button")
                ) {
                    Icon(Icons.Rounded.Home, null, tint = palette.crimson, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save & Return to Home", color = palette.crimson, style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.stageCyan,
                    contentColor = palette.onStageCyan
                )
            ) {
                Text("Resume Show")
            }
        }
    )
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
        val headline = event?.label?.takeIf { it.isNotBlank() }
            ?: if (count >= 3) "3 STRIKES — STEAL ALERT!" else "STRIKE $count"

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
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .graphicsLayer {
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
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                    color = Color(0xFFF8FAFC),
                    textAlign = TextAlign.Center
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
