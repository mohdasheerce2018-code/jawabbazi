package com.example.ui.history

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.MatchWithPlayers
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.StageCard
import com.example.ui.home.HomeViewModel
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchHistoryScreen(
    viewModel: HomeViewModel,
    onNavigateBack: () -> Unit,
    onOpenPodium: (Long) -> Unit,
    onResumeMatch: (Long) -> Unit
) {
    val matches by viewModel.allMatches.collectAsStateWithLifecycle()
    val palette = JawabBaaziTokens.palette
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Scaffold(
        containerColor = palette.stageBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.stageBg,
                    titleContentColor = palette.textPrimary
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("history_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = "Match History",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (matches.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Matches Saved Yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Launch a game from the Home Hub. Scores and podium results auto-save locally.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(matches, key = { it.session.id }) { match ->
                        HistoryMatchCard(
                            match = match,
                            dateText = formatter.format(Date(match.session.updatedAt)),
                            onClick = {
                                if (match.session.isCompleted) {
                                    onOpenPodium(match.session.id)
                                } else {
                                    onResumeMatch(match.session.id)
                                }
                            },
                            onDelete = { viewModel.discardMatch(match.session.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryMatchCard(
    match: MatchWithPlayers,
    dateText: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val session = match.session
    val winner = match.rankedPlayers.firstOrNull()

    StageCard(
        onClick = onClick,
        borderColor = if (session.isCompleted) palette.cardBorder else palette.stageCyan,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_match_card_${session.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BroadcastPillBadge(
                text = if (session.isCompleted) "COMPLETED • ${session.language.label.uppercase()}" else "IN PROGRESS • RD ${session.currentRoundIndex + 1}/${session.totalRounds}",
                containerColor = if (session.isCompleted) palette.emeraldContainer else palette.stageCyanContainer,
                contentColor = if (session.isCompleted) palette.emerald else palette.stageCyan,
                icon = if (session.isCompleted) Icons.Rounded.EmojiEvents else Icons.Rounded.PlayArrow
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete match record",
                    tint = palette.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${session.mode.label} • ${match.players.size} Competitors",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary
        )
        Text(
            text = dateText,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
        if (winner != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAvatarBadge(
                    name = winner.name,
                    colorIndex = winner.colorIndex,
                    size = 30.dp,
                    highlighted = session.isCompleted
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${if (session.isCompleted) "Winner" else "Leading"}: ${winner.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${winner.score} pts",
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    color = palette.gold
                )
            }
        }
    }
}
