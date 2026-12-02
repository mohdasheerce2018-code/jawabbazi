package com.example.ui.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GameMode
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
import com.example.data.local.SurveyAnswerEntity
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.StageCard
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular
import kotlin.math.roundToInt

@Composable
fun SurveyFlipBoard(
    questionWithAnswers: QuestionWithAnswers,
    revealedIds: Set<Long>,
    multiplier: Double,
    mode: GameMode,
    roundPot: Int,
    roundReadyToReveal: Boolean,
    isReviewMode: Boolean,
    isWideLayout: Boolean,
    isMaximized: Boolean,
    onFlipTile: (SurveyAnswerEntity) -> Unit,
    onBankPot: () -> Unit,
    onRevealAllRemaining: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val answers = questionWithAnswers.sortedAnswers
    val allRevealed = answers.isNotEmpty() && answers.all { it.id in revealedIds }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Team Clash Round Pot Banner (hidden in past-round review)
        if (mode == GameMode.TEAM_CLASH && !isReviewMode) {
            StageCard(
                borderColor = palette.gold,
                containerColor = palette.goldContainer.copy(alpha = if (palette.isDark) 0.55f else 0.85f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Savings,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ROUND POT",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            Text(
                                text = "$roundPot PTS",
                                style = MaterialTheme.typography.titleLarge.tabular(),
                                color = palette.gold
                            )
                        }
                    }
                    Button(
                        onClick = onBankPot,
                        enabled = roundPot > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.emerald,
                            contentColor = palette.onEmerald
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("bank_round_pot_button")
                    ) {
                        Text("Award Pot", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Round Decided Callout (after Team Clash steal/bank)
        if (roundReadyToReveal && !allRevealed && !isReviewMode) {
            StageCard(
                borderColor = palette.gold,
                containerColor = palette.goldContainer.copy(alpha = if (palette.isDark) 0.5f else 0.82f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ROUND DECIDED",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.gold
                        )
                        Text(
                            text = "Flip remaining answers for the audience (0 pts)",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onRevealAllRemaining,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.gold,
                            contentColor = palette.onGold
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("reveal_decided_board_button")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reveal Board", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 2-column grid for Landscape/wide or 5+ tiles
        val columns = if (isWideLayout || answers.size >= 5) 2 else 1
        val rows = answers.chunked(columns)
        rows.forEach { rowAnswers ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowAnswers.forEach { answer ->
                    SurveyFlipTile(
                        answer = answer,
                        isRevealed = answer.id in revealedIds,
                        isReviewMode = isReviewMode,
                        isMaximized = isMaximized || isWideLayout,
                        multiplier = multiplier,
                        onClick = { onFlipTile(answer) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowAnswers.size < columns) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        if (!allRevealed && !isReviewMode && !roundReadyToReveal) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onRevealAllRemaining,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("reveal_remaining_tiles_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Reveal Remaining (0 pts)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SurveyFlipTile(
    answer: SurveyAnswerEntity,
    isRevealed: Boolean,
    isReviewMode: Boolean,
    isMaximized: Boolean,
    multiplier: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = JawabBaaziTokens.palette
    val shouldShowFaceUp = isRevealed || isReviewMode
    val isMissedInReview = isReviewMode && !isRevealed
    val scaledPts = (answer.points * multiplier).roundToInt()

    val rotation by animateFloatAsState(
        targetValue = if (shouldShowFaceUp) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "survey_tile_flip"
    )
    val showFront = rotation >= 90f

    Box(
        modifier = modifier
            .height(if (isMaximized) 84.dp else 74.dp)
            .graphicsLayer {
                rotationX = rotation
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !isRevealed && !isReviewMode, onClick = onClick)
            .testTag("survey_tile_${answer.rank}")
    ) {
        if (!showFront) {
            // Hidden face (Back of tile)
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(14.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.5.dp, palette.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(palette.elevatedSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${answer.rank}",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = palette.gold
                        )
                    }
                    Text(
                        text = "TAP TO REVEAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            // Revealed or Review face (Counter-rotated 180 degrees so text reads right-side up)
            val surfaceColor = if (isMissedInReview) palette.elevatedSurface else palette.stageCyanContainer
            val borderColor = if (isMissedInReview) palette.crimson.copy(alpha = 0.65f) else palette.stageCyan

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationX = 180f },
                shape = RoundedCornerShape(14.dp),
                color = surfaceColor,
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${answer.rank}",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = if (isMissedInReview) palette.textSecondary else palette.stageCyan,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = answer.answerText,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isMissedInReview) {
                            Text(
                                text = "MISSED",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.crimson
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isMissedInReview) palette.cardSurface else palette.gold,
                        border = if (isMissedInReview) BorderStroke(1.dp, palette.cardBorder) else null
                    ) {
                        Text(
                            text = if (isMissedInReview) "$scaledPts" else "+$scaledPts",
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            color = if (isMissedInReview) palette.textSecondary else palette.onGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DirectQaBoard(
    questionWithAnswers: QuestionWithAnswers,
    answerRevealed: Boolean,
    tvSafeMode: Boolean,
    isReviewMode: Boolean,
    multiplier: Double,
    canPassSteal: Boolean,
    onToggleRevealAnswer: () -> Unit,
    onAwardFull: () -> Unit,
    onAwardHalf: () -> Unit,
    onStrike: () -> Unit,
    onPassSteal: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val fullPts = (questionWithAnswers.question.basePoints * multiplier).roundToInt()
    val halfPts = ((questionWithAnswers.question.basePoints / 2) * multiplier).roundToInt()
    val showAnswer = answerRevealed || isReviewMode

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StageCard(
            onClick = if (isReviewMode) null else onToggleRevealAnswer,
            borderColor = when {
                showAnswer -> palette.gold
                tvSafeMode -> palette.crimson.copy(alpha = 0.7f)
                else -> palette.cardBorder
            },
            containerColor = if (showAnswer) {
                palette.goldContainer.copy(alpha = if (palette.isDark) 0.45f else 0.75f)
            } else {
                palette.cardSurface
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("direct_qa_reveal_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BroadcastPillBadge(
                    text = when {
                        showAnswer -> "OFFICIAL ANSWER"
                        tvSafeMode -> "TV SAFE LOCKED"
                        else -> "HOST ANSWER HIDDEN"
                    },
                    containerColor = when {
                        showAnswer -> palette.gold
                        tvSafeMode -> palette.crimsonContainer
                        else -> palette.elevatedSurface
                    },
                    contentColor = when {
                        showAnswer -> palette.onGold
                        tvSafeMode -> palette.crimson
                        else -> palette.textSecondary
                    },
                    icon = when {
                        showAnswer -> Icons.Rounded.Visibility
                        tvSafeMode -> Icons.Rounded.Lock
                        else -> Icons.Rounded.VisibilityOff
                    }
                )
                if (!isReviewMode) {
                    Text(
                        text = when {
                            showAnswer -> "Tap to hide"
                            tvSafeMode -> "Unlock top bar first"
                            else -> "Tap to reveal on board"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (showAnswer) {
                Text(
                    text = questionWithAnswers.question.directAnswer.ifBlank { "No answer text set." },
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )
            } else {
                Text(
                    text = if (tvSafeMode) {
                        "Audience / TV Safe Mode is locked ON. Unlock the padlock in the top bar when ready to reveal."
                    } else {
                        "Use the Host Sheet eye icon above to check privately without exposing the answer on screen."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }

        if (!isReviewMode) {
            // Host Verdict Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAwardFull,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.emerald,
                        contentColor = palette.onEmerald
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("direct_qa_correct_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Correct (+$fullPts)",
                        style = MaterialTheme.typography.labelLarge.tabular()
                    )
                }
                Button(
                    onClick = onAwardHalf,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gold,
                        contentColor = palette.onGold
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("direct_qa_half_button")
                ) {
                    Icon(Icons.Rounded.Bolt, null, Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Half (+$halfPts)",
                        style = MaterialTheme.typography.labelLarge.tabular()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStrike,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.crimson,
                        contentColor = palette.onCrimson
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("direct_qa_strike_button")
                ) {
                    Icon(Icons.Rounded.Close, null, Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Wrong / Strike", style = MaterialTheme.typography.labelLarge)
                }
                if (canPassSteal) {
                    OutlinedButton(
                        onClick = onPassSteal,
                        border = BorderStroke(1.5.dp, palette.stageCyan),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("direct_qa_pass_steal_button")
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, null, tint = palette.stageCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pass / Steal", color = palette.stageCyan, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun Top3RankBoard(
    options: List<SurveyAnswerEntity>,
    officialSorted: List<SurveyAnswerEntity>,
    lockedIds: List<Long>,
    submitted: Boolean,
    isReviewMode: Boolean,
    evaluation: Top3Evaluation?,
    multiplier: Double,
    multiplierLabel: String,
    onTogglePick: (Long) -> Unit,
    onClearPicks: () -> Unit,
    onLockTop3: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val officialTop3Ids = officialSorted.take(3).map { it.id }
    val showResults = submitted || isReviewMode
    val maxPts = (500 * multiplier).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showResults) {
                    "OFFICIAL TOP-3 RANKING"
                } else {
                    "PICK #1, #2, #3 IN EXACT ORDER (${lockedIds.size}/3)"
                },
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = if (showResults) palette.gold else palette.stageCyan
            )
            if (!showResults && lockedIds.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearPicks,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text("Clear", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
            }
        }

        if (submitted && !isReviewMode && evaluation != null) {
            StageCard(
                borderColor = palette.gold,
                containerColor = palette.goldContainer.copy(alpha = if (palette.isDark) 0.55f else 0.85f),
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${evaluation.exactMatches} Exact • ${evaluation.partialMatches} In Top-3",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Max $maxPts pts ($multiplierLabel multiplier)",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = palette.textSecondary
                        )
                    }
                    Text(
                        text = "+${evaluation.totalPointsEarned} PTS",
                        style = MaterialTheme.typography.headlineSmall.tabular(),
                        color = palette.gold
                    )
                }
            }
        }

        val displayList = if (showResults) officialSorted else options
        displayList.forEach { option ->
            val pickRank = if (isReviewMode) null else lockedIds.indexOf(option.id).let { if (it >= 0) it + 1 else null }
            val isExactMatch = showResults && pickRank != null && officialTop3Ids.getOrNull(pickRank - 1) == option.id
            val isPartialMatch = showResults && pickRank != null && !isExactMatch && option.id in officialTop3Ids
            val isOfficialTop3 = showResults && option.rank <= 3

            val borderColor = when {
                isExactMatch -> palette.emerald
                isPartialMatch -> palette.gold
                isOfficialTop3 -> palette.stageCyan
                pickRank != null -> palette.gold
                else -> palette.cardBorder
            }
            val bgColor = when {
                isExactMatch -> palette.emeraldContainer
                isPartialMatch -> palette.goldContainer.copy(alpha = 0.5f)
                pickRank != null && !showResults -> palette.goldContainer.copy(alpha = 0.45f)
                else -> palette.cardSurface
            }

            Surface(
                onClick = { onTogglePick(option.id) },
                enabled = !showResults,
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                border = BorderStroke(if (pickRank != null || isOfficialTop3) 1.5.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("top3_option_${option.rank}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showResults) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (option.rank <= 3) palette.stageCyan else palette.elevatedSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#${option.rank}",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = if (option.rank <= 3) palette.onStageCyan else palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Text(
                        text = option.answerText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    if (pickRank != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        BroadcastPillBadge(
                            text = if (showResults) "PICK #$pickRank" else "#$pickRank",
                            containerColor = if (isExactMatch) palette.emerald else palette.gold,
                            contentColor = if (isExactMatch) palette.onEmerald else palette.onGold
                        )
                    }
                }
            }
        }

        if (!showResults) {
            Button(
                onClick = onLockTop3,
                enabled = lockedIds.size == 3,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.gold,
                    contentColor = palette.onGold
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("lock_top3_button")
            ) {
                Icon(Icons.Rounded.Lock, null, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lock Top-3 Picks (Up to $maxPts pts)",
                    style = MaterialTheme.typography.labelLarge.tabular()
                )
            }
        }
    }
}

@Composable
fun RapidFireBoard(
    secondsLeft: Int,
    isRunning: Boolean,
    questionIndex: Int,
    totalQuestions: Int,
    roundScore: Int,
    multiplier: Double,
    multiplierLabel: String,
    tvSafeMode: Boolean,
    currentQuestion: QuestionWithAnswers?,
    onStartPause: () -> Unit,
    onCorrect: () -> Unit,
    onPass: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val progress = (secondsLeft / 60f).coerceIn(0f, 1f)
    val ptsPerCorrect = (100 * multiplier).roundToInt()
    val timerColor = when {
        secondsLeft <= 10 -> palette.crimson
        secondsLeft <= 20 -> palette.gold
        else -> palette.stageCyan
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StageCard(
            borderColor = timerColor,
            borderWidth = 1.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    BroadcastPillBadge(
                        text = "60s RAPID-FIRE ($multiplierLabel) • Q${questionIndex + 1}/$totalQuestions",
                        containerColor = palette.goldContainer,
                        contentColor = palette.gold,
                        icon = Icons.Rounded.Bolt
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Blitz Earned: +$roundScore pts",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        color = palette.emerald
                    )
                }
                Text(
                    text = "${secondsLeft}s",
                    style = MaterialTheme.typography.displayMedium.tabular(),
                    color = timerColor,
                    modifier = Modifier.testTag("rapid_fire_timer_text")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = timerColor,
                trackColor = palette.elevatedSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onStartPause,
                border = BorderStroke(1.dp, timerColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("rapid_fire_start_pause_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = timerColor
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRunning) "Pause 60s Clock" else if (secondsLeft == 60) "Start 60s Countdown" else "Resume Clock",
                    color = timerColor,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        if (currentQuestion != null) {
            if (tvSafeMode) {
                StageCard(
                    borderColor = palette.crimson.copy(alpha = 0.6f),
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, null, tint = palette.crimson, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TV Safe Mode ON — Answer key hidden from screen",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                val hostHint = if (currentQuestion.question.type == QuestionType.DIRECT_QA) {
                    currentQuestion.question.directAnswer
                } else {
                    currentQuestion.sortedAnswers.take(3).joinToString(" • ") { it.answerText }
                }
                StageCard(
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "HOST QUICK ANSWER KEY",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.gold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hostHint.ifBlank { "Use Host Sheet for details" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onCorrect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.emerald,
                    contentColor = palette.onEmerald
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .height(58.dp)
                    .testTag("rapid_fire_correct_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, null, Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Correct (+$ptsPerCorrect)",
                    style = MaterialTheme.typography.titleMedium.tabular()
                )
            }
            OutlinedButton(
                onClick = onPass,
                border = BorderStroke(1.5.dp, palette.crimson),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .testTag("rapid_fire_pass_button")
            ) {
                Icon(Icons.Rounded.SkipNext, null, tint = palette.crimson, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Pass",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.crimson
                )
            }
        }
    }
}
