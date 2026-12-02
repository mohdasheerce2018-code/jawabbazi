package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JawabBaaziDao {

    // Category Groups with total & unplayed counts
    @Query(
        """
        SELECT cg.*,
            COUNT(q.id) AS questionCount,
            SUM(CASE WHEN q.timesPlayed = 0 THEN 1 ELSE 0 END) AS unplayedCount,
            SUM(CASE WHEN q.language = 'HINGLISH' THEN 1 ELSE 0 END) AS hinglishCount,
            SUM(CASE WHEN q.language = 'ENGLISH' THEN 1 ELSE 0 END) AS englishCount
        FROM category_groups cg
        LEFT JOIN questions q ON q.groupId = cg.id
        GROUP BY cg.id
        ORDER BY cg.isCustom ASC, cg.id ASC
        """
    )
    fun observeGroupsWithCounts(): Flow<List<GroupWithCount>>

    @Query("SELECT * FROM category_groups ORDER BY isCustom ASC, id ASC")
    suspend fun getAllGroupsOnce(): List<CategoryGroupEntity>

    @Query("SELECT COUNT(*) FROM category_groups")
    suspend fun getGroupCount(): Int

    @Query("SELECT * FROM category_groups WHERE id = :groupId LIMIT 1")
    suspend fun getGroupById(groupId: Long): CategoryGroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: CategoryGroupEntity): Long

    @Update
    suspend fun updateGroup(group: CategoryGroupEntity)

    @Delete
    suspend fun deleteGroup(group: CategoryGroupEntity)

    // Questions & Survey Answers
    @Transaction
    @Query("SELECT * FROM questions WHERE groupId = :groupId ORDER BY id DESC")
    fun observeQuestionsByGroup(groupId: Long): Flow<List<QuestionWithAnswers>>

    @Transaction
    @Query("SELECT * FROM questions ORDER BY id DESC")
    fun observeAllQuestionsWithAnswers(): Flow<List<QuestionWithAnswers>>

    @Transaction
    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getQuestionsByIds(ids: List<Long>): List<QuestionWithAnswers>

    @Transaction
    @Query("SELECT * FROM questions WHERE groupId IN (:groupIds) AND language = :language")
    suspend fun getQuestionsForGroupsAndLanguage(
        groupIds: List<Long>,
        language: AppLanguage
    ): List<QuestionWithAnswers>

    @Transaction
    @Query("SELECT * FROM questions WHERE groupId = :groupId ORDER BY id ASC")
    suspend fun getQuestionsByGroupOnce(groupId: Long): List<QuestionWithAnswers>

    @Query("SELECT COUNT(*) FROM questions")
    fun observeTotalQuestionCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM questions WHERE timesPlayed = 0")
    fun observeTotalUnplayedCount(): Flow<Int>

    @Query("UPDATE questions SET timesPlayed = timesPlayed + 1, lastPlayedAt = :playedAt WHERE id IN (:questionIds)")
    suspend fun markQuestionsPlayed(questionIds: List<Long>, playedAt: Long)

    @Query("UPDATE questions SET timesPlayed = 0, lastPlayedAt = 0")
    suspend fun resetAllQuestionHistory()

    @Query("UPDATE questions SET timesPlayed = 0, lastPlayedAt = 0 WHERE groupId = :groupId")
    suspend fun resetGroupQuestionHistory(groupId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("DELETE FROM questions WHERE id = :questionId")
    suspend fun deleteQuestionById(questionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurveyAnswers(answers: List<SurveyAnswerEntity>)

    @Query("DELETE FROM survey_answers WHERE questionId = :questionId")
    suspend fun deleteAnswersForQuestion(questionId: Long)

    @Transaction
    suspend fun upsertQuestionWithAnswers(
        question: QuestionEntity,
        answers: List<SurveyAnswerEntity>
    ): Long {
        val qId = if (question.id == 0L) {
            insertQuestion(question)
        } else {
            updateQuestion(question)
            deleteAnswersForQuestion(question.id)
            question.id
        }
        if (answers.isNotEmpty()) {
            insertSurveyAnswers(answers.map { it.copy(id = 0, questionId = qId) })
        }
        return qId
    }

    // Match Sessions & Player Scores
    @Transaction
    @Query("SELECT * FROM match_sessions WHERE isCompleted = 0 ORDER BY updatedAt DESC LIMIT 1")
    fun observeActiveMatch(): Flow<MatchWithPlayers?>

    @Transaction
    @Query("SELECT * FROM match_sessions WHERE id = :sessionId LIMIT 1")
    fun observeMatchById(sessionId: Long): Flow<MatchWithPlayers?>

    @Transaction
    @Query("SELECT * FROM match_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getMatchByIdOnce(sessionId: Long): MatchWithPlayers?

    @Transaction
    @Query("SELECT * FROM match_sessions ORDER BY updatedAt DESC")
    fun observeAllMatches(): Flow<List<MatchWithPlayers>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchSession(session: MatchSessionEntity): Long

    @Update
    suspend fun updateMatchSession(session: MatchSessionEntity)

    @Query("DELETE FROM match_sessions WHERE id = :sessionId")
    suspend fun deleteMatchById(sessionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<PlayerScoreEntity>)

    @Update
    suspend fun updatePlayer(player: PlayerScoreEntity)

    @Update
    suspend fun updatePlayers(players: List<PlayerScoreEntity>)

    // Per-round records for Round Navigator & Answer Review
    @Query("SELECT * FROM round_records WHERE sessionId = :sessionId ORDER BY roundIndex ASC")
    fun observeRoundRecords(sessionId: Long): Flow<List<RoundRecordEntity>>

    @Query("SELECT * FROM round_records WHERE sessionId = :sessionId AND roundIndex = :roundIndex LIMIT 1")
    suspend fun getRoundRecordOnce(sessionId: Long, roundIndex: Int): RoundRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoundRecord(record: RoundRecordEntity): Long

    @Transaction
    suspend fun createMatchWithPlayers(
        session: MatchSessionEntity,
        players: List<PlayerScoreEntity>
    ): Long {
        val sessionId = insertMatchSession(session)
        insertPlayers(players.map { it.copy(id = 0, sessionId = sessionId) })
        return sessionId
    }
}
