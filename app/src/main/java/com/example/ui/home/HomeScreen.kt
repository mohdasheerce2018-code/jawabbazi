package com.example.ui.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppLanguage
import com.example.data.local.GameMode
import com.example.data.local.MatchWithPlayers
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.StageCard
import com.example.ui.components.StudioActionIconButton
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSelectMode: (GameMode) -> Unit,
    onResumeMatch: (Long) -> Unit,
    onOpenPackStudio: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenRules: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = JawabBaaziTokens.palette

    Scaffold(
        containerColor = palette.stageBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.stageCyan.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.08f),
                            radius = size.width * 0.85f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.gold.copy(alpha = if (palette.isDark) 0.10f else 0.06f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.22f),
                            radius = size.width * 0.7f
                        )
                    )
                }
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    HomeBroadcastHeader(
                        isDarkTheme = state.settings.isDarkTheme,
                        isMuted = state.settings.isMuted,
                        isVoiceEnabled = state.settings.isVoiceAnnouncerEnabled,
                        language = state.settings.preferredLanguage,
                        unplayedCount = state.totalUnplayedQuestions,
                        totalCount = state.totalQuestions,
                        onToggleTheme = viewModel::toggleTheme,
                        onToggleMute = viewModel::toggleMute,
                        onToggleVoice = viewModel::toggleVoiceAnnouncer,
                        onToggleLanguage = {
                            val next = if (state.settings.preferredLanguage == AppLanguage.HINGLISH) {
                                AppLanguage.ENGLISH
                            } else {
                                AppLanguage.HINGLISH
                            }
                            viewModel.setLanguage(next)
                        }
                    )
                }

                state.activeMatch?.let { active ->
                    item {
                        ResumeMatchCard(
                            match = active,
                            onResume = { onResumeMatch(active.session.id) },
                            onDiscard = { viewModel.discardMatch(active.session.id) }
                        )
                    }
                }

                item {
                    Text(
                        text = "CHOOSE STAGE MODE",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }

                item {
                    GameModeCard(
                        title = "Individual Showdown",
                        subtitle = "2-12 players with Turn Spotlight, Full TV Episode Mix, Pass-to-Steal, and Random Spin.",
                        badgeText = "2-12 PLAYERS",
                        icon = Icons.Rounded.Groups,
                        accentColor = palette.gold,
                        featured = true,
                        testTag = "mode_individual_card",
                        onClick = { onSelectMode(GameMode.INDIVIDUAL_SHOWDOWN) }
                    )
                }

                item {
                    GameModeCard(
                        title = "Solo Challenge",
                        subtitle = "Play-along Top-3 Rank Challenge (up to 500 pts) and Timed Solo Survey Quiz with streaks.",
                        badgeText = "1 PLAYER",
                        icon = Icons.Rounded.Person,
                        accentColor = palette.stageCyan,
                        featured = false,
                        testTag = "mode_solo_card",
                        onClick = { onSelectMode(GameMode.SOLO_CHALLENGE) }
                    )
                }

                item {
                    GameModeCard(
                        title = "Team Clash",
                        subtitle = "Classic broadcast survey board for 2-4 teams with 3 Strikes, Round Pot, Steal Chance, and 60s Finale.",
                        badgeText = "2-4 TEAMS",
                        icon = Icons.Rounded.Shield,
                        accentColor = palette.emerald,
                        featured = false,
                        testTag = "mode_team_card",
                        onClick = { onSelectMode(GameMode.TEAM_CLASH) }
                    )
                }

                item {
                    Text(
                        text = "STUDIO TOOLS & HOST GUIDE",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StudioToolCard(
                            title = "Question Groups",
                            stat = "Unplayed: ${state.totalUnplayedQuestions}/${state.totalQuestions}",
                            subtitle = "${state.totalGroups} packs • Custom & JSON",
                            icon = Icons.Rounded.LibraryBooks,
                            accentColor = palette.gold,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_pack_studio_card"),
                            onClick = onOpenPackStudio
                        )
                        StudioToolCard(
                            title = "Match History",
                            stat = "${state.completedMatchesCount} Completed",
                            subtitle = "Podiums & saved matches",
                            icon = Icons.Rounded.History,
                            accentColor = palette.stageCyan,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_history_card"),
                            onClick = onOpenHistory
                        )
                    }
                }

                item {
                    StageCard(
                        onClick = onOpenRules,
                        borderColor = palette.cardBorder,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_rules_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(palette.emerald.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = palette.emerald,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "How to Play & Game Rules",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "TV Episode Mix, Steal rules, Host Sheet, TV-Safe Lock & Multipliers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open rules",
                                tint = palette.emerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeBroadcastHeader(
    isDarkTheme: Boolean,
    isMuted: Boolean,
    isVoiceEnabled: Boolean,
    language: AppLanguage,
    unplayedCount: Int,
    totalCount: Int,
    onToggleTheme: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.goldContainer,
                    border = BorderStroke(1.5.dp, palette.gold.copy(alpha = 0.8f))
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "JawabBaazi Trophy",
                            tint = palette.gold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "JawabBaazi",
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "HAR BAARI, ASLI MAZA",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.gold
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StudioActionIconButton(
                    icon = if (isVoiceEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                    contentDescription = if (isVoiceEnabled) "Disable Voice Announcer" else "Enable Voice Announcer",
                    tint = if (isVoiceEnabled) palette.stageCyan else palette.textSecondary,
                    onClick = onToggleVoice,
                    modifier = Modifier.testTag("home_voice_toggle_button")
                )
                StudioActionIconButton(
                    icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "Unmute Sound Effects" else "Mute Sound Effects",
                    tint = if (isMuted) palette.crimson else palette.textPrimary,
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("home_mute_button")
                )
                StudioActionIconButton(
                    icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (isDarkTheme) "Switch to Studio Light Theme" else "Switch to Broadcast Stage Dark Theme",
                    tint = palette.gold,
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("home_theme_toggle_button")
                )
            }
        }

        Surface(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(12.dp),
            color = palette.cardSurface,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_language_toggle")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = palette.stageCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Offline Broadcast Deck",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Fresh unplayed pool: $unplayedCount / $totalCount",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = palette.textSecondary
                        )
                    }
                }
                BroadcastPillBadge(
                    text = "LANG: ${language.label.uppercase()}",
                    containerColor = palette.stageCyanContainer,
                    contentColor = palette.stageCyan,
                    borderColor = palette.stageCyan.copy(alpha = 0.45f)
                )
            }
        }
    }
}

@Composable
private fun ResumeMatchCard(
    match: MatchWithPlayers,
    onResume: () -> Unit,
    onDiscard: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val session = match.session
    val leader = match.rankedPlayers.firstOrNull()
    val roundLabel = if (session.isRapidFireActive) {
        "RAPID-FIRE FINALE"
    } else {
        "ROUND ${session.currentRoundIndex + 1} / ${session.totalRounds}"
    }

    StageCard(
        borderColor = palette.stageCyan,
        borderWidth = 1.5.dp,
        containerColor = palette.stageCyanContainer.copy(alpha = if (palette.isDark) 0.55f else 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resume_match_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BroadcastPillBadge(
                text = "PAUSED STAGE • $roundLabel",
                containerColor = palette.stageCyan,
                contentColor = palette.onStageCyan
            )
            IconButton(
                onClick = onDiscard,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("discard_paused_match_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Discard paused match",
                    tint = palette.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${session.mode.label} (${match.players.size} ${if (session.mode == GameMode.TEAM_CLASH) "Teams" else "Players"})",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary
        )
        if (leader != null) {
            Text(
                text = "Current Leader: ${leader.name} (${leader.score} pts)",
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onResume,
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.stageCyan,
                contentColor = palette.onStageCyan
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("resume_match_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Resume Live Match",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun GameModeCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    featured: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    StageCard(
        onClick = onClick,
        borderColor = if (featured) accentColor.copy(alpha = 0.85f) else palette.cardBorder,
        borderWidth = if (featured) 1.5.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BroadcastPillBadge(
                        text = badgeText,
                        containerColor = accentColor.copy(alpha = 0.16f),
                        contentColor = accentColor
                    )
                    if (featured) {
                        BroadcastPillBadge(
                            text = "HOST FAVORITE",
                            containerColor = palette.gold,
                            contentColor = palette.onGold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open $title setup",
                tint = accentColor,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(22.dp)
            )
        }
    }
}

@Composable
private fun StudioToolCard(
    title: String,
    stat: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    StageCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stat,
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
