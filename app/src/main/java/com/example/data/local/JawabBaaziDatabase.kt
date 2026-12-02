package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class JawabBaaziConverters {
    @TypeConverter
    fun fromQuestionType(value: QuestionType): String = value.name

    @TypeConverter
    fun toQuestionType(value: String): QuestionType =
        runCatching { QuestionType.valueOf(value) }.getOrDefault(QuestionType.SURVEY)

    @TypeConverter
    fun fromAppLanguage(value: AppLanguage): String = value.name

    @TypeConverter
    fun toAppLanguage(value: String): AppLanguage =
        runCatching { AppLanguage.valueOf(value) }.getOrDefault(AppLanguage.HINGLISH)

    @TypeConverter
    fun fromGameMode(value: GameMode): String = value.name

    @TypeConverter
    fun toGameMode(value: String): GameMode =
        runCatching { GameMode.valueOf(value) }.getOrDefault(GameMode.INDIVIDUAL_SHOWDOWN)

    @TypeConverter
    fun fromTurnMode(value: TurnMode): String = value.name

    @TypeConverter
    fun toTurnMode(value: String): TurnMode =
        runCatching { TurnMode.valueOf(value) }.getOrDefault(TurnMode.SEQUENTIAL)

    @TypeConverter
    fun fromRoundFormat(value: RoundFormat): String = value.name

    @TypeConverter
    fun toRoundFormat(value: String): RoundFormat =
        runCatching { RoundFormat.valueOf(value) }.getOrDefault(RoundFormat.TV_EPISODE_MIX)

    @TypeConverter
    fun fromStealBonusRule(value: StealBonusRule): String = value.name

    @TypeConverter
    fun toStealBonusRule(value: String): StealBonusRule =
        runCatching { StealBonusRule.valueOf(value) }.getOrDefault(StealBonusRule.FULL_POINTS)
}

@Database(
    entities = [
        CategoryGroupEntity::class,
        QuestionEntity::class,
        SurveyAnswerEntity::class,
        MatchSessionEntity::class,
        PlayerScoreEntity::class,
        RoundRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(JawabBaaziConverters::class)
abstract class JawabBaaziDatabase : RoomDatabase() {
    abstract fun dao(): JawabBaaziDao

    companion object {
        @Volatile
        private var INSTANCE: JawabBaaziDatabase? = null

        fun getInstance(context: Context): JawabBaaziDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JawabBaaziDatabase::class.java,
                    "jawabbaazi_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
