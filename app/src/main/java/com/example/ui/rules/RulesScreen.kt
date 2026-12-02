package com.example.ui.rules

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.StageCard
import com.example.ui.theme.JawabBaaziTokens

private data class RuleSection(
    val badge: String,
    val title: String,
    val icon: ImageVector,
    val accentType: RuleAccent,
    val bullets: List<String>
)

private enum class RuleAccent { GOLD, CYAN, EMERALD, CRIMSON }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
    onNavigateBack: () -> Unit
) {
    val palette = JawabBaaziTokens.palette

    val sections = listOf(
        RuleSection(
            badge = "MODE 1 • 2-12 PLAYERS",
            title = "Individual Showdown",
            icon = Icons.Rounded.Groups,
            accentType = RuleAccent.GOLD,
            bullets = listOf(
                "One person acts as the Host reading questions aloud while 2 to 12 players compete for their own individual scores.",
                "The Stage Cyan Turn Spotlight Banner always announces CURRENT TURN and UP NEXT.",
                "Every flipped Survey tile or correct Direct Q&A awards points directly to the active player and rotates the spotlight."
            )
        ),
        RuleSection(
            badge = "MODE 2 • 2-4 TEAMS",
            title = "Team Clash & Round Pot",
            icon = Icons.Rounded.Shield,
            accentType = RuleAccent.EMERALD,
            bullets = listOf(
                "Revealed Survey answers accumulate inside the shared Round Pot instead of going straight to scores.",
                "After 3 Strikes (X X X), the next team gets a 1-shot Steal Opportunity for the entire Round Pot plus the stolen tile.",
                "If the stealing team misses and receives a Strike, the Round Pot automatically returns to the original controlling team."
            )
        ),
        RuleSection(
            badge = "MODE 3 • 1 PLAYER",
            title = "Solo Top-3 Rank Challenge",
            icon = Icons.Rounded.Person,
            accentType = RuleAccent.CYAN,
            bullets = listOf(
                "Pick your #1, #2, and #3 answers in exact order from 6 shuffled options.",
                "Each exact rank match earns +150 pts (+50 clean-sweep bonus = 500 pts max). A Top-3 option placed in the wrong slot earns +65 pts.",
                "Consecutive strong rounds build your live Streak counter."
            )
        ),
        RuleSection(
            badge = "TURN ENGINE",
            title = "Rotation, Pass-to-Steal & Random Spin",
            icon = Icons.Rounded.Casino,
            accentType = RuleAccent.CYAN,
            bullets = listOf(
                "Sequential: Cleanly cycles Player 1 through Player N in order.",
                "Pass & Steal: Tap Steal on a miss or pass to hand the spotlight to the next player with configurable Full or +50% Steal Bonus.",
                "Random Spin: Fair party twist that spins the spotlight to an unplayed player each turn. Tap any player chip in the scoreboard for a 1-tap manual jump."
            )
        ),
        RuleSection(
            badge = "TV EPISODE FORMAT",
            title = "Multipliers & 60s Rapid-Fire Finale",
            icon = Icons.Rounded.Bolt,
            accentType = RuleAccent.GOLD,
            bullets = listOf(
                "Full TV Episode Mix sequences Round 1 (Survey 1x) -> Round 2 (Direct Q&A 1.5x) -> Round 3 (Double Survey / Top-3 2x) -> 60s Rapid-Fire Finale (3x).",
                "Per-Turn Countdown Timer (Off / 15s / 30s / 45s) ticks urgently in the final 5 seconds.",
                "In the 60-second Rapid-Fire Finale, race through 5 rapid questions before the clock hits zero to clinch the Championship Podium."
            )
        ),
        RuleSection(
            badge = "STRIKES & UNDO",
            title = "Strike Alerts & Accident Protection",
            icon = Icons.Rounded.Close,
            accentType = RuleAccent.CRIMSON,
            bullets = listOf(
                "Triggering a Strike flashes the full-screen Crimson X overlay with haptic feedback and buzzer audio.",
                "Tapped the wrong tile or scored the wrong player? Use Undo on the Host dock to cleanly revert the last action."
            )
        ),
        RuleSection(
            badge = "HOST PRIVACY & CASTING",
            title = "Host Sheet, TV-Safe Lock & Round Navigator",
            icon = Icons.Rounded.Lock,
            accentType = RuleAccent.GOLD,
            bullets = listOf(
                "Host Sheet (Eye icon): Privately inspect all answers, point values, and accepted synonym hints — tap any answer right inside the sheet to flip it on the main board.",
                "TV-Safe Mode (Lock icon): Locks away all private hints and answer peeks when mirroring to a Smart TV or handing the phone to players.",
                "Maximize Stage expands the board for big-screen viewing, while Round Navigator lets you step back to review any completed round without losing active progress."
            )
        ),
        RuleSection(
            badge = "AUDIO & FRESH DECK",
            title = "Offline Voice Announcer & Non-Repeating Engine",
            icon = Icons.Rounded.RecordVoiceOver,
            accentType = RuleAccent.EMERALD,
            bullets = listOf(
                "Built-in offline Text-to-Speech announces turns, reads questions aloud on tap, and delivers dramatic Podium winner callouts.",
                "Every new match strictly prioritizes UNPLAYED questions first so groups never see repeats until a category finishes a full cycle."
            )
        )
    )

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
                        modifier = Modifier.testTag("rules_back_button")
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
                            text = "How to Play & Game Rules",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "JawabBaazi Broadcast Host Manual",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.gold
                        )
                    }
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sections) { sec ->
                    val accentColor: Color = when (sec.accentType) {
                        RuleAccent.GOLD -> palette.gold
                        RuleAccent.CYAN -> palette.stageCyan
                        RuleAccent.EMERALD -> palette.emerald
                        RuleAccent.CRIMSON -> palette.crimson
                    }
                    StageCard(
                        borderColor = accentColor.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = sec.icon,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                BroadcastPillBadge(
                                    text = sec.badge,
                                    containerColor = accentColor.copy(alpha = 0.16f),
                                    contentColor = accentColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = sec.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sec.bullets.forEach { bullet ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = accentColor,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
