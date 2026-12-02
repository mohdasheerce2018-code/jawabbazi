package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class QuestionType(val label: String) {
    SURVEY("Survey Board"),
    DIRECT_QA("Direct Q&A"),
    TOP3("Top-3 Rank")
}

enum class AppLanguage(val label: String) {
    HINGLISH("Hinglish"),
    ENGLISH("English")
}

enum class GameMode(val label: String) {
    INDIVIDUAL_SHOWDOWN("Individual Showdown"),
    SOLO_CHALLENGE("Solo Challenge"),
    TEAM_CLASH("Team Clash")
}

enum class TurnMode(val label: String) {
    SEQUENTIAL("Sequential"),
    PASS_STEAL("Pass & Steal"),
    RANDOM_SPIN("Random Spin")
}

enum class RoundFormat(val label: String) {
    TV_EPISODE_MIX("Full TV Episode Mix"),
    MIXED("Mixed Rounds"),
    SURVEY("Survey Flip-Board"),
    DIRECT_QA("Direct Q&A"),
    TOP3("Top-3 Rank")
}

enum class StealBonusRule(val label: String) {
    FULL_POINTS("Full Points"),
    PLUS_FIFTY_PERCENT("+50% Bonus")
}

@Entity(tableName = "category_groups")
data class CategoryGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val iconKey: String,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("groupId"), Index("type"), Index("language"), Index("timesPlayed")]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val type: QuestionType,
    val language: AppLanguage,
    val promptText: String,
    val directAnswer: String = "",
    val basePoints: Int = 100,
    val timesPlayed: Int = 0,
    val lastPlayedAt: Long = 0L
)

@Entity(
    tableName = "survey_answers",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId")]
)
data class SurveyAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: Long,
    val rank: Int,
    val answerText: String,
    val points: Int,
    val synonymHints: String = ""
)

@Entity(tableName = "match_sessions")
data class MatchSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: GameMode,
    val turnMode: TurnMode,
    val stealBonusRule: StealBonusRule = StealBonusRule.FULL_POINTS,
    val roundFormat: RoundFormat,
    val language: AppLanguage,
    val totalRounds: Int,
    val currentRoundIndex: Int = 0,
    val turnTimerSeconds: Int = 0, // 0 = Off, else 15 / 30 / 45
    val enableDoubleFinalRound: Boolean = true,
    val enableRapidFireFinale: Boolean = false,
    val isRapidFireActive: Boolean = false,
    val rapidFireQuestionIndex: Int = 0,
    val rapidFireSecondsLeft: Int = 60,
    val activePlayerIndex: Int = 0,
    val originalControllingPlayerIndex: Int = 0,
    val strikes: Int = 0,
    val roundPot: Int = 0,
    val stealActive: Boolean = false,
    val roundReadyToReveal: Boolean = false,
    val directAnswerRevealed: Boolean = false,
    val tvSafeMode: Boolean = false,
    val poolCycleReset: Boolean = false,
    val isCompleted: Boolean = false,
    val questionIdsCsv: String = "",
    val roundMultipliersCsv: String = "",
    val rapidFireQuestionIdsCsv: String = "",
    val revealedAnswerIdsCsv: String = "",
    val playedTurnIndicesCsv: String = "",
    val selectedGroupIdsCsv: String = "",
    val top3LockedCsv: String = "",
    val top3Submitted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "player_scores",
    foreignKeys = [
        ForeignKey(
            entity = MatchSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class PlayerScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val seatIndex: Int,
    val name: String,
    val colorIndex: Int,
    val score: Int = 0,
    val stealsCount: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val correctCount: Int = 0
)

/**
 * Tracks per-round state & point earners so the Host can step backward/forward
 * via the Round Navigator to inspect revealed vs missed answers and round point earners.
 */
@Entity(
    tableName = "round_records",
    foreignKeys = [
        ForeignKey(
            entity = MatchSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index(value = ["sessionId", "roundIndex"], unique = true)]
)
data class RoundRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val roundIndex: Int,
    val questionId: Long,
    val revealedAnswerIdsCsv: String = "",
    val awardLogCsv: String = "", // Format: "PlayerName:+35|Other:+20"
    val strikes: Int = 0,
    val isFinished: Boolean = false
)

data class QuestionWithAnswers(
    @Embedded val question: QuestionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "questionId"
    )
    val answers: List<SurveyAnswerEntity>
) {
    val sortedAnswers: List<SurveyAnswerEntity>
        get() = answers.sortedBy { it.rank }
}

data class GroupWithCount(
    @Embedded val group: CategoryGroupEntity,
    val questionCount: Int,
    val unplayedCount: Int,
    val hinglishCount: Int,
    val englishCount: Int
)

data class MatchWithPlayers(
    @Embedded val session: MatchSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val players: List<PlayerScoreEntity>
) {
    val orderedPlayers: List<PlayerScoreEntity>
        get() = players.sortedBy { it.seatIndex }

    val rankedPlayers: List<PlayerScoreEntity>
        get() = players.sortedWith(
            compareByDescending<PlayerScoreEntity> { it.score }
                .thenByDescending { it.correctCount }
                .thenBy { it.seatIndex }
        )
}
