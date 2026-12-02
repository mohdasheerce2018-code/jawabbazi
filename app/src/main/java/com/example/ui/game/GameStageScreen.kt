package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PlayerScoreEntity
import com.example.data.local.QuestionType
import com.example.data.local.TurnMode
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.StageCard
import com.example.ui.components.StudioActionIconButton
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular

@Composable
fun GameStageScreen(
    viewModel: GameStageViewModel,
    isMuted: Boolean,
    isVoiceEnabled: Boolean,
    isDarkTheme: Boolean,
    onToggleMute: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenRules: () -> Unit,
    onExitToHome: () -> Unit,
    onMatchCompleted: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = JawabBaaziTokens.palette
    var editingPlayer by remember { mutableStateOf<PlayerScoreEntity?>(null) }
    var showPauseMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = palette.stageBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.gold)
                }
            } else if (state.session == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Match session not found.", color = palette.textPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onExitToHome) { Text("Return to Home") }
                    }
                }
            } else {
                val session = state.session!!
                val currentQuestion = state.currentQuestion
                val roundLabel = when {
                    session.isRapidFireActive -> "FINALE • Q${session.rapidFireQuestionIndex + 1}/${state.rapidFireQuestions.size}"
                    state.isReviewingPastRound -> "REVIEW R${state.displayedRoundIndex + 1}/${session.totalRounds}"
                    else -> "RD ${session.currentRoundIndex + 1}/${session.totalRounds}"
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = if (state.isStageMaximized) 12.dp else 16.dp,
                            vertical = if (state.isStageMaximized) 6.dp else 10.dp
                        )
                ) {
                    val isTvLandscape = maxWidth >= 680.dp

                    if (isTvLandscape && !state.isStageMaximized) {
                        // TV-Cast Optimized Landscape Studio Layout (Side-by-Side Board + Leaderboard)
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.64f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TurnSpotlightBanner(
                                    activePlayer = state.activePlayer,
                                    nextPlayer = state.nextPlayer,
                                    roundLabel = roundLabel,
                                    multiplier = state.roundMultiplier,
                                    multiplierLabel = state.multiplierLabel,
                                    strikes = session.strikes,
                                    stealActive = session.stealActive,
                                    tvSafeMode = session.tvSafeMode,
                                    isMaximized = false,
                                    isVoiceEnabled = isVoiceEnabled,
                                    isMuted = isMuted,
                                    isDarkTheme = isDarkTheme,
                                    onOpenPauseMenu = { showPauseMenu = true },
                                    onToggleTvSafe = viewModel::toggleTvSafeMode,
                                    onOpenHostPeek = { viewModel.setHostPeekOpen(true) },
                                    onToggleMaximize = viewModel::toggleStageMaximized,
                                    onToggleVoice = onToggleVoice,
                                    onToggleMute = onToggleMute,
                                    onToggleTheme = onToggleTheme
                                )

                                CycleResetBanner(
                                    visible = state.showCycleResetBanner,
                                    onDismiss = viewModel::dismissCycleResetBanner
                                )

                                StageToastBar(toast = state.lastAwardToast)

                                if (!session.isRapidFireActive) {
                                    RoundNavigatorBar(
                                        displayedRoundIndex = state.displayedRoundIndex,
                                        activeRoundIndex = session.currentRoundIndex,
                                        totalRounds = session.totalRounds,
                                        isReviewingPastRound = state.isReviewingPastRound,
                                        awardEntries = state.viewedRoundAwardEntries,
                                        onStepRound = viewModel::stepRoundNavigator,
                                        onSelectRound = viewModel::selectRoundForReview,
                                        onReturnToActive = viewModel::returnToActiveRound
                                    )

                                    if (!state.isReviewingPastRound && session.turnTimerSeconds > 0) {
                                        TurnCountdownTimerBar(
                                            configuredSeconds = session.turnTimerSeconds,
                                            secondsLeft = state.turnTimerSecondsLeft,
                                            isRunning = state.turnTimerRunning,
                                            onToggleTimer = viewModel::toggleTurnTimer,
                                            onResetTimer = viewModel::resetTurnTimer
                                        )
                                    }
                                }

                                QuestionPromptCard(
                                    groupName = state.currentGroupName,
                                    groupIconKey = state.currentGroupIconKey,
                                    questionTypeLabel = if (session.isRapidFireActive) "60s Rapid-Fire" else currentQuestion?.question?.type?.label.orEmpty(),
                                    promptText = currentQuestion?.question?.promptText ?: "Round complete!",
                                    isMaximized = false,
                                    onReadAloud = viewModel::readCurrentQuestionAloud
                                )

                                StageInteractiveContent(
                                    state = state,
                                    isWideLayout = true,
                                    viewModel = viewModel,
                                    onMatchCompleted = onMatchCompleted
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(0.36f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LandscapeLeaderboardPanel(
                                    players = state.rankedPlayers,
                                    activePlayerId = state.activePlayer?.id,
                                    onJumpTurn = viewModel::jumpTurnToPlayer,
                                    onEditPlayer = { editingPlayer = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )

                                if (!session.isRapidFireActive && !state.isReviewingPastRound) {
                                    HostControlDock(
                                        state = state,
                                        compact = false,
                                        onUndo = viewModel::undoLastAction,
                                        onStrike = viewModel::triggerStrike,
                                        onPassSteal = viewModel::passOrStealTurn,
                                        onNextTurn = viewModel::advanceTurnNext,
                                        onNextRound = { viewModel.nextRoundOrFinish(onMatchCompleted) }
                                    )
                                }
                            }
                        }
                    } else {
                        // Portrait One-Hand Host Layout OR Full-Screen Maximized Stage (Portrait & Landscape TV Cast)
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(if (state.isStageMaximized) 8.dp else 10.dp)
                        ) {
                            TurnSpotlightBanner(
                                activePlayer = state.activePlayer,
                                nextPlayer = state.nextPlayer,
                                roundLabel = roundLabel,
                                multiplier = state.roundMultiplier,
                                multiplierLabel = state.multiplierLabel,
                                strikes = session.strikes,
                                stealActive = session.stealActive,
                                tvSafeMode = session.tvSafeMode,
                                isMaximized = state.isStageMaximized,
                                isVoiceEnabled = isVoiceEnabled,
                                isMuted = isMuted,
                                isDarkTheme = isDarkTheme,
                                onOpenPauseMenu = { showPauseMenu = true },
                                onToggleTvSafe = viewModel::toggleTvSafeMode,
                                onOpenHostPeek = { viewModel.setHostPeekOpen(true) },
                                onToggleMaximize = viewModel::toggleStageMaximized,
                                onToggleVoice = onToggleVoice,
                                onToggleMute = onToggleMute,
                                onToggleTheme = onToggleTheme
                            )

                            if (!state.isStageMaximized) {
                                CycleResetBanner(
                                    visible = state.showCycleResetBanner,
                                    onDismiss = viewModel::dismissCycleResetBanner
                                )
                            }

                            StageToastBar(toast = state.lastAwardToast)

                            if (!state.isStageMaximized && !session.isRapidFireActive) {
                                RoundNavigatorBar(
                                    displayedRoundIndex = state.displayedRoundIndex,
                                    activeRoundIndex = session.currentRoundIndex,
                                    totalRounds = session.totalRounds,
                                    isReviewingPastRound = state.isReviewingPastRound,
                                    awardEntries = state.viewedRoundAwardEntries,
                                    onStepRound = viewModel::stepRoundNavigator,
                                    onSelectRound = viewModel::selectRoundForReview,
                                    onReturnToActive = viewModel::returnToActiveRound
                                )
                            }

                            if (!session.isRapidFireActive && !state.isReviewingPastRound && session.turnTimerSeconds > 0) {
                                TurnCountdownTimerBar(
                                    configuredSeconds = session.turnTimerSeconds,
                                    secondsLeft = state.turnTimerSecondsLeft,
                                    isRunning = state.turnTimerRunning,
                                    onToggleTimer = viewModel::toggleTurnTimer,
                                    onResetTimer = viewModel::resetTurnTimer
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(if (state.isStageMaximized) 10.dp else 12.dp)
                            ) {
                                QuestionPromptCard(
                                    groupName = state.currentGroupName,
                                    groupIconKey = state.currentGroupIconKey,
                                    questionTypeLabel = if (session.isRapidFireActive) "60s Rapid-Fire" else currentQuestion?.question?.type?.label.orEmpty(),
                                    promptText = currentQuestion?.question?.promptText ?: "Round complete!",
                                    isMaximized = state.isStageMaximized,
                                    onReadAloud = viewModel::readCurrentQuestionAloud
                                )

                                StageInteractiveContent(
                                    state = state,
                                    isWideLayout = isTvLandscape,
                                    viewModel = viewModel,
                                    onMatchCompleted = onMatchCompleted
                                )
                            }

                            if (!session.isRapidFireActive && !state.isReviewingPastRound) {
                                HostControlDock(
                                    state = state,
                                    compact = state.isStageMaximized,
                                    onUndo = viewModel::undoLastAction,
                                    onStrike = viewModel::triggerStrike,
                                    onPassSteal = viewModel::passOrStealTurn,
                                    onNextTurn = viewModel::advanceTurnNext,
                                    onNextRound = { viewModel.nextRoundOrFinish(onMatchCompleted) }
                                )
                            }

                            if (!state.isStageMaximized) {
                                LiveScoreboardStrip(
                                    players = state.rankedPlayers,
                                    activePlayerId = state.activePlayer?.id,
                                    onJumpTurn = viewModel::jumpTurnToPlayer,
                                    onEditPlayer = { editingPlayer = it }
                                )
                            }
                        }
                    }
                }

                // Private Host Sheet Bottom Sheet (with Synonym Hints + 1-Tap Direct Reveal)
                if (state.isHostPeekOpen && currentQuestion != null) {
                    HostPeekBottomSheet(
                        questionWithAnswers = currentQuestion,
                        revealedIds = state.revealedAnswerIds,
                        multiplier = state.roundMultiplier,
                        isReviewMode = state.isReviewingPastRound,
                        onRevealSurveyAnswer = { ans ->
                            viewModel.flipSurveyTile(ans)
                        },
                        onDismiss = { viewModel.setHostPeekOpen(false) }
                    )
                }

                // Pause / Show Controls Menu Dialog (with Rules link)
                if (showPauseMenu) {
                    StagePauseMenuDialog(
                        tvSafeMode = session.tvSafeMode,
                        isVoiceEnabled = isVoiceEnabled,
                        isMuted = isMuted,
                        isDarkTheme = isDarkTheme,
                        onOpenRules = onOpenRules,
                        onToggleTvSafe = viewModel::toggleTvSafeMode,
                        onToggleVoice = onToggleVoice,
                        onToggleMute = onToggleMute,
                        onToggleTheme = onToggleTheme,
                        onExitToHome = onExitToHome,
                        onDismiss = { showPauseMenu = false }
                    )
                }

                // Full-screen animated Crimson "X" Strike Overlay
                StrikeRedXOverlay(
                    event = state.strikeOverlay,
                    onDismiss = viewModel::dismissStrikeOverlay
                )

                // Manual Host Score Adjust Dialog
                editingPlayer?.let { target ->
                    val fresh = state.players.firstOrNull { it.id == target.id } ?: target
                    ScoreAdjustDialog(
                        player = fresh,
                        onAdjustScore = { delta -> viewModel.adjustPlayerScore(fresh, delta) },
                        onMakeActive = { viewModel.jumpTurnToPlayer(fresh.seatIndex) },
                        onDismiss = { editingPlayer = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun CycleResetBanner(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    AnimatedVisibility(visible = visible) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.goldContainer.copy(alpha = if (palette.isDark) 0.55f else 0.88f),
            border = BorderStroke(1.dp, palette.gold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cycle_reset_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "All questions played — starting fresh cycle",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss banner",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StageToastBar(toast: String?) {
    val palette = JawabBaaziTokens.palette
    AnimatedVisibility(visible = toast != null) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.emeraldContainer,
            border = BorderStroke(1.dp, palette.emerald),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = toast.orEmpty(),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = palette.textPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun QuestionPromptCard(
    groupName: String,
    groupIconKey: String,
    questionTypeLabel: String,
    promptText: String,
    isMaximized: Boolean,
    onReadAloud: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    StageCard(
        borderColor = if (isMaximized) palette.gold.copy(alpha = 0.65f) else palette.cardBorder,
        contentPadding = PaddingValues(if (isMaximized) 14.dp else 16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                BroadcastPillBadge(
                    text = groupName.uppercase(),
                    containerColor = palette.elevatedSurface,
                    contentColor = palette.stageCyan,
                    icon = categoryIconForKey(groupIconKey)
                )
                if (questionTypeLabel.isNotBlank()) {
                    BroadcastPillBadge(
                        text = questionTypeLabel.uppercase(),
                        containerColor = palette.goldContainer,
                        contentColor = palette.gold
                    )
                }
            }
            StudioActionIconButton(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Read Question Aloud",
                tint = palette.gold,
                borderColor = palette.gold.copy(alpha = 0.55f),
                containerColor = palette.goldContainer.copy(alpha = 0.45f),
                onClick = onReadAloud,
                modifier = Modifier.testTag("read_question_aloud_button")
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = promptText,
            style = if (isMaximized) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall,
            color = palette.textPrimary,
            modifier = Modifier.testTag("stage_question_prompt")
        )
    }
}

@Composable
private fun StageInteractiveContent(
    state: GameStageUiState,
    isWideLayout: Boolean,
    viewModel: GameStageViewModel,
    onMatchCompleted: (Long) -> Unit
) {
    val session = state.session ?: return
    val currentQuestion = state.currentQuestion ?: return

    if (session.isRapidFireActive) {
        RapidFireBoard(
            secondsLeft = session.rapidFireSecondsLeft,
            isRunning = state.rapidFireRunning,
            questionIndex = session.rapidFireQuestionIndex,
            totalQuestions = state.rapidFireQuestions.size.coerceAtLeast(1),
            roundScore = state.rapidFireRoundScore,
            multiplier = state.roundMultiplier,
            multiplierLabel = state.multiplierLabel,
            tvSafeMode = session.tvSafeMode,
            currentQuestion = currentQuestion,
            onStartPause = { viewModel.startOrPauseRapidFire(onMatchCompleted) },
            onCorrect = { viewModel.rapidFireVerdict(true, onMatchCompleted) },
            onPass = { viewModel.rapidFireVerdict(false, onMatchCompleted) }
        )
        return
    }

    when (currentQuestion.question.type) {
        QuestionType.SURVEY -> SurveyFlipBoard(
            questionWithAnswers = currentQuestion,
            revealedIds = state.revealedAnswerIds,
            multiplier = state.roundMultiplier,
            mode = session.mode,
            roundPot = session.roundPot,
            roundReadyToReveal = session.roundReadyToReveal,
            isReviewMode = state.isReviewingPastRound,
            isWideLayout = isWideLayout,
            isMaximized = state.isStageMaximized,
            onFlipTile = viewModel::flipSurveyTile,
            onBankPot = viewModel::awardRoundPotToActive,
            onRevealAllRemaining = viewModel::revealAllRemainingNoPoints
        )

        QuestionType.DIRECT_QA -> DirectQaBoard(
            questionWithAnswers = currentQuestion,
            answerRevealed = session.directAnswerRevealed,
            tvSafeMode = session.tvSafeMode,
            isReviewMode = state.isReviewingPastRound,
            multiplier = state.roundMultiplier,
            canPassSteal = state.orderedPlayers.size > 1,
            onToggleRevealAnswer = viewModel::toggleDirectAnswerRevealed,
            onAwardFull = { viewModel.awardDirectQa(fullCredit = true) },
            onAwardHalf = { viewModel.awardDirectQa(fullCredit = false) },
            onStrike = viewModel::triggerStrike,
            onPassSteal = viewModel::passOrStealTurn
        )

        QuestionType.TOP3 -> Top3RankBoard(
            options = state.shuffledTop3Options,
            officialSorted = currentQuestion.sortedAnswers,
            lockedIds = state.lockedTop3AnswerIds,
            submitted = session.top3Submitted,
            isReviewMode = state.isReviewingPastRound,
            evaluation = state.top3Evaluation,
            multiplier = state.roundMultiplier,
            multiplierLabel = state.multiplierLabel,
            onTogglePick = viewModel::toggleTop3Pick,
            onClearPicks = viewModel::clearTop3Picks,
            onLockTop3 = viewModel::submitTop3Picks
        )
    }
}

@Composable
private fun HostControlDock(
    state: GameStageUiState,
    compact: Boolean,
    onUndo: () -> Unit,
    onStrike: () -> Unit,
    onPassSteal: () -> Unit,
    onNextTurn: () -> Unit,
    onNextRound: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val session = state.session ?: return
    val isMultiPlayer = state.orderedPlayers.size > 1
    val isRandomTurn = session.turnMode == TurnMode.RANDOM_SPIN

    val nextRoundLabel = when {
        !state.isLastStandardRound -> "Next Round"
        session.enableRapidFireFinale && state.rapidFireQuestions.isNotEmpty() -> "60s Rapid-Fire"
        else -> "Finish & Podium"
    }

    if (compact) {
        // Single compact broadcast strip when Stage is Maximized
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onUndo,
                enabled = state.canUndo,
                border = BorderStroke(1.dp, if (state.canUndo) palette.cardBorder else palette.cardBorder.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("dock_undo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Undo Last Action",
                    tint = if (state.canUndo) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Button(
                onClick = onStrike,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.crimson,
                    contentColor = palette.onCrimson
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("dock_strike_button")
            ) {
                Icon(Icons.Rounded.Close, null, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Strike", style = MaterialTheme.typography.labelLarge)
            }
            if (isMultiPlayer) {
                OutlinedButton(
                    onClick = onNextTurn,
                    enabled = !state.isSpinningTurn,
                    border = BorderStroke(1.5.dp, palette.stageCyan),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("dock_next_turn_button")
                ) {
                    Icon(
                        imageVector = if (isRandomTurn) Icons.Rounded.Casino else Icons.Rounded.SkipNext,
                        contentDescription = null,
                        tint = palette.stageCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isRandomTurn) "Spin" else "Next", color = palette.stageCyan, style = MaterialTheme.typography.labelLarge)
                }
            }
            Button(
                onClick = onNextRound,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.gold,
                    contentColor = palette.onGold
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
                    .testTag("dock_next_round_button")
            ) {
                Text(nextRoundLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onUndo,
                enabled = state.canUndo,
                border = BorderStroke(1.dp, if (state.canUndo) palette.cardBorder else palette.cardBorder.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("dock_undo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Undo Last Action",
                    tint = if (state.canUndo) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Button(
                onClick = onStrike,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.crimson,
                    contentColor = palette.onCrimson
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("dock_strike_button")
            ) {
                Icon(Icons.Rounded.Close, null, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Strike", style = MaterialTheme.typography.labelLarge)
            }

            if (isMultiPlayer) {
                OutlinedButton(
                    onClick = onPassSteal,
                    border = BorderStroke(1.5.dp, palette.gold),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.05f)
                        .height(48.dp)
                        .testTag("dock_pass_steal_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, null, tint = palette.gold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Steal", color = palette.gold, style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onNextTurn,
                    enabled = !state.isSpinningTurn,
                    border = BorderStroke(1.5.dp, palette.stageCyan),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.05f)
                        .height(48.dp)
                        .testTag("dock_next_turn_button")
                ) {
                    Icon(
                        imageVector = if (isRandomTurn) Icons.Rounded.Casino else Icons.Rounded.SkipNext,
                        contentDescription = null,
                        tint = palette.stageCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isRandomTurn) "Spin" else "Next",
                        color = palette.stageCyan,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Button(
            onClick = onNextRound,
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.gold,
                contentColor = palette.onGold
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("dock_next_round_button")
        ) {
            Icon(
                imageVector = when {
                    !state.isLastStandardRound -> Icons.AutoMirrored.Rounded.ArrowForward
                    session.enableRapidFireFinale && state.rapidFireQuestions.isNotEmpty() -> Icons.Rounded.Bolt
                    else -> Icons.Rounded.EmojiEvents
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = nextRoundLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}
