package com.example.ui.setup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppLanguage
import com.example.data.local.GameMode
import com.example.data.local.GroupWithCount
import com.example.data.local.RoundFormat
import com.example.data.local.StealBonusRule
import com.example.data.local.TurnMode
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.StageCard
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    viewModel: SetupViewModel,
    onNavigateBack: () -> Unit,
    onOpenRules: () -> Unit,
    onMatchLaunched: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val groups by viewModel.groupsWithCounts.collectAsStateWithLifecycle()
    val palette = JawabBaaziTokens.palette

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
                        onClick = {
                            if (state.step == 2) viewModel.setStep(1) else onNavigateBack()
                        },
                        modifier = Modifier.testTag("setup_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = state.mode.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (state.step == 1) "Step 1 of 2 — Roster & Turn Engine" else "Step 2 of 2 — Show Format, Groups & Timer",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenRules,
                        modifier = Modifier.testTag("setup_rules_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Game Rules",
                            tint = palette.gold
                        )
                    }
                }
            )
        },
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.step == 1) {
                            Button(
                                onClick = { viewModel.setStep(2) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.gold,
                                    contentColor = palette.onGold
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("setup_next_step_button")
                            ) {
                                Text(
                                    text = "Next: Show Format & Groups",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.setStep(1) },
                                border = BorderStroke(1.dp, palette.cardBorder),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("setup_prev_step_button")
                            ) {
                                Text("Roster", color = palette.textPrimary)
                            }
                            Button(
                                onClick = { viewModel.launchMatch(onMatchLaunched) },
                                enabled = !state.isLaunching,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.gold,
                                    contentColor = palette.onGold
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("launch_stage_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Launch Stage (${state.totalRounds} Rds)",
                                    style = MaterialTheme.typography.labelLarge.tabular()
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    StepIndicatorRow(currentStep = state.step, onSelectStep = viewModel::setStep)
                }

                if (state.step == 1) {
                    item {
                        val maxCount = when (state.mode) {
                            GameMode.SOLO_CHALLENGE -> 1
                            GameMode.TEAM_CLASH -> 4
                            GameMode.INDIVIDUAL_SHOWDOWN -> 12
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (state.mode == GameMode.TEAM_CLASH) "TEAMS (${state.players.size}/$maxCount)" else "PLAYERS (${state.players.size}/$maxCount)",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = "Tap any avatar badge to cycle color",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                            if (state.players.size < maxCount) {
                                OutlinedButton(
                                    onClick = viewModel::addPlayer,
                                    border = BorderStroke(1.dp, palette.gold),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("add_player_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = palette.gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (state.mode == GameMode.TEAM_CLASH) "Add Team" else "Add Player",
                                        color = palette.gold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(state.players, key = { _, p -> p.localId }) { index, player ->
                        val minCount = if (state.mode == GameMode.SOLO_CHALLENGE) 1 else 2
                        PlayerRosterRow(
                            index = index,
                            total = state.players.size,
                            player = player,
                            canRemove = state.players.size > minCount,
                            onNameChange = { viewModel.updatePlayerName(player.localId, it) },
                            onCycleColor = { viewModel.cyclePlayerColor(player.localId) },
                            onMoveUp = { viewModel.movePlayer(player.localId, -1) },
                            onMoveDown = { viewModel.movePlayer(player.localId, 1) },
                            onRemove = { viewModel.removePlayer(player.localId) }
                        )
                    }

                    if (state.mode != GameMode.SOLO_CHALLENGE) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "TURN ENGINE",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }

                        item {
                            TurnEngineSelector(
                                selected = state.turnMode,
                                stealBonusRule = state.stealBonusRule,
                                onSelectTurnMode = viewModel::setTurnMode,
                                onSelectStealBonus = viewModel::setStealBonusRule
                            )
                        }
                    }
                } else {
                    // STEP 2: Show Format, Language, Per-Turn Timer, Groups & Rules
                    state.errorMessage?.let { error ->
                        item {
                            StageCard(
                                borderColor = palette.crimson,
                                containerColor = palette.crimsonContainer,
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }

                    item {
                        StageCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "SHOW FORMAT",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Flagship Featured TV Episode Mix Option
                            val isTvMix = state.roundFormat == RoundFormat.TV_EPISODE_MIX
                            Surface(
                                onClick = { viewModel.setRoundFormat(RoundFormat.TV_EPISODE_MIX) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isTvMix) palette.goldContainer.copy(alpha = 0.65f) else palette.elevatedSurface,
                                border = BorderStroke(
                                    width = if (isTvMix) 1.5.dp else 1.dp,
                                    color = if (isTvMix) palette.gold else palette.cardBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("format_chip_tv_episode_mix")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LiveTv,
                                        contentDescription = null,
                                        tint = if (isTvMix) palette.gold else palette.textSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Full TV Episode Mix",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = palette.textPrimary
                                            )
                                            BroadcastPillBadge(
                                                text = "BROADCAST",
                                                containerColor = palette.gold,
                                                contentColor = palette.onGold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "R1: Survey (1x) -> R2: Direct Q&A (1.5x) -> R3: Double/Top-3 (2x) -> 60s Finale (3x)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    if (isTvMix) {
                                        Icon(Icons.Rounded.Check, null, tint = palette.gold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    RoundFormat.MIXED,
                                    RoundFormat.SURVEY,
                                    RoundFormat.DIRECT_QA,
                                    RoundFormat.TOP3
                                ).forEach { format ->
                                    val selected = state.roundFormat == format
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.setRoundFormat(format) },
                                        label = { Text(format.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.goldContainer,
                                            selectedLabelColor = palette.gold
                                        ),
                                        modifier = Modifier.testTag("format_chip_${format.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    item {
                        StageCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "LANGUAGE & PER-TURN TIMER",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    val selected = state.language == lang
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.setLanguage(lang) },
                                        label = { Text(lang.label) },
                                        leadingIcon = if (selected) {
                                            { Icon(Icons.Rounded.Check, null, Modifier.size(16.dp)) }
                                        } else null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.stageCyanContainer,
                                            selectedLabelColor = palette.stageCyan,
                                            selectedLeadingIconColor = palette.stageCyan
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("lang_chip_${lang.name.lowercase()}")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = palette.gold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Per-Turn Countdown Timer",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0 to "Off", 15 to "15s", 30 to "30s", 45 to "45s").forEach { (sec, label) ->
                                    val selected = state.turnTimerSeconds == sec
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.setTurnTimerSeconds(sec) },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge.tabular()
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.goldContainer,
                                            selectedLabelColor = palette.gold
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("timer_chip_$sec")
                                    )
                                }
                            }
                        }
                    }

                    item {
                        StageCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "CATEGORY GROUPS",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = "Unplayed: ${state.unplayedQuestionCount} / ${state.availableQuestionCount} matching",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = if (state.unplayedQuestionCount > 0) palette.emerald else palette.gold
                                    )
                                }
                                Row {
                                    TextButton(onClick = viewModel::selectAllGroups) {
                                        Text("All", color = palette.stageCyan)
                                    }
                                    TextButton(onClick = viewModel::clearGroupSelection) {
                                        Text("Clear", color = palette.textSecondary)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                groups.forEach { gwc ->
                                    GroupSelectionItem(
                                        groupWithCount = gwc,
                                        selectedLanguage = state.language,
                                        isSelected = gwc.group.id in state.selectedGroupIds,
                                        onToggle = { viewModel.toggleGroupSelection(gwc.group.id) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        StageCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "ROUNDS & FINALE RULES",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(3, 5, 7, 10).forEach { count ->
                                    val selected = state.totalRounds == count
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.setTotalRounds(count) },
                                        label = {
                                            Text(
                                                text = "$count Rds",
                                                style = MaterialTheme.typography.labelLarge.tabular()
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.goldContainer,
                                            selectedLabelColor = palette.gold
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("rounds_chip_$count")
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            RuleToggleRow(
                                title = "2x Final Round Multiplier",
                                subtitle = "Double all points on the final standard round.",
                                checked = state.enableDoubleFinalRound,
                                onCheckedChange = viewModel::setDoubleFinalRound,
                                testTag = "toggle_double_final"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            RuleToggleRow(
                                title = "60-Second Rapid-Fire Finale",
                                subtitle = if (state.roundFormat == RoundFormat.TV_EPISODE_MIX) {
                                    "Included automatically at 3x points in Full TV Episode Mix."
                                } else {
                                    "Finish the match with a 5-question 60s countdown blitz."
                                },
                                checked = state.enableRapidFireFinale,
                                onCheckedChange = viewModel::setRapidFireFinale,
                                testTag = "toggle_rapid_fire"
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
private fun StepIndicatorRow(
    currentStep: Int,
    onSelectStep: (Int) -> Unit
) {
    val palette = JawabBaaziTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(1 to "1. Players & Turns", 2 to "2. Format & Groups").forEach { (step, title) ->
            val active = currentStep == step
            Surface(
                onClick = { onSelectStep(step) },
                shape = RoundedCornerShape(10.dp),
                color = if (active) palette.stageCyanContainer else palette.cardSurface,
                border = BorderStroke(1.dp, if (active) palette.stageCyan else palette.cardBorder),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) palette.stageCyan else palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerRosterRow(
    index: Int,
    total: Int,
    player: EditablePlayer,
    canRemove: Boolean,
    onNameChange: (String) -> Unit,
    onCycleColor: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    StageCard(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clickable(onClick = onCycleColor)
                    .padding(4.dp)
                    .testTag("player_color_badge_$index")
            ) {
                PlayerAvatarBadge(
                    name = player.name.ifBlank { "${index + 1}" },
                    colorIndex = player.colorIndex,
                    size = 40.dp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = player.name,
                onValueChange = onNameChange,
                singleLine = true,
                placeholder = { Text("Enter name") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.stageCyan,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("player_name_input_$index")
            )
            if (total > 1) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = index > 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Move up",
                        tint = if (index > 0) palette.textSecondary else palette.cardBorder,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = index < total - 1,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = "Move down",
                        tint = if (index < total - 1) palette.textSecondary else palette.cardBorder,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (canRemove) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove player",
                        tint = palette.crimson,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TurnEngineSelector(
    selected: TurnMode,
    stealBonusRule: StealBonusRule,
    onSelectTurnMode: (TurnMode) -> Unit,
    onSelectStealBonus: (StealBonusRule) -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val options = listOf(
        Triple(TurnMode.SEQUENTIAL, "Sequential", "Clean rotation from Player 1 through Player N.") to Icons.Rounded.Repeat,
        Triple(TurnMode.PASS_STEAL, "Pass & Steal", "Wrong answer or pass hands the spotlight to the next player for a steal.") to Icons.Rounded.SwapHoriz,
        Triple(TurnMode.RANDOM_SPIN, "Random Spin", "Party twist: spin spotlight to a random unplayed player each turn.") to Icons.Rounded.Casino
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (meta, icon) ->
            val (mode, title, desc) = meta
            val isSelected = selected == mode
            StageCard(
                onClick = { onSelectTurnMode(mode) },
                borderColor = if (isSelected) palette.stageCyan else palette.cardBorder,
                borderWidth = if (isSelected) 1.5.dp else 1.dp,
                containerColor = if (isSelected) palette.stageCyanContainer.copy(alpha = 0.5f) else palette.cardSurface,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("turn_mode_${mode.name.lowercase()}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) palette.stageCyan else palette.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = palette.stageCyan
                        )
                    }
                }
            }
        }

        if (selected == TurnMode.PASS_STEAL) {
            StageCard(
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Steal Scoring",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StealBonusRule.entries.forEach { rule ->
                            FilterChip(
                                selected = stealBonusRule == rule,
                                onClick = { onSelectStealBonus(rule) },
                                label = { Text(rule.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldContainer,
                                    selectedLabelColor = palette.gold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupSelectionItem(
    groupWithCount: GroupWithCount,
    selectedLanguage: AppLanguage,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val countForLang = if (selectedLanguage == AppLanguage.HINGLISH) {
        groupWithCount.hinglishCount
    } else {
        groupWithCount.englishCount
    }

    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) palette.stageCyanContainer.copy(alpha = 0.45f) else palette.elevatedSurface,
        border = BorderStroke(1.dp, if (isSelected) palette.stageCyan else palette.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("setup_group_${groupWithCount.group.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = categoryIconForKey(groupWithCount.group.iconKey),
                contentDescription = null,
                tint = if (isSelected) palette.stageCyan else palette.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = groupWithCount.group.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary
                    )
                    if (groupWithCount.group.isCustom) {
                        BroadcastPillBadge(
                            text = "CUSTOM",
                            containerColor = palette.goldContainer,
                            contentColor = palette.gold
                        )
                    }
                }
                Text(
                    text = "Remaining Unplayed: ${groupWithCount.unplayedCount} / ${groupWithCount.questionCount} • $countForLang ${selectedLanguage.label}",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = palette.textSecondary
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = palette.stageCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun RuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = JawabBaaziTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onGold,
                checkedTrackColor = palette.gold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
