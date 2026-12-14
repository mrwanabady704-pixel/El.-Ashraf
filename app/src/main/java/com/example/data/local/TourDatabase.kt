package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.QuizQuestion
import com.example.data.model.StopMediaItem
import com.example.data.model.TourStop
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tour_stops")
data class TourStopEntity(
    @PrimaryKey val id: String,
    val orderIndex: Long,
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val eraEn: String,
    val eraAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val narrationEn: String,
    val narrationAr: String,
    val mapX: Double,
    val mapY: Double,
    val heroDrawableKey: String,
    val heroCustomUri: String,
    val heroHidden: Boolean,
    val updatedAt: Long
) {
    fun toDomain(): TourStop = TourStop(
        id = id,
        orderIndex = orderIndex,
        titleEn = titleEn,
        titleAr = titleAr,
        subtitleEn = subtitleEn,
        subtitleAr = subtitleAr,
        eraEn = eraEn,
        eraAr = eraAr,
        descriptionEn = descriptionEn,
        descriptionAr = descriptionAr,
        narrationEn = narrationEn,
        narrationAr = narrationAr,
        mapX = mapX,
        mapY = mapY,
        heroDrawableKey = heroDrawableKey,
        heroCustomUri = heroCustomUri,
        heroHidden = heroHidden,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(stop: TourStop): TourStopEntity = TourStopEntity(
            id = stop.id,
            orderIndex = stop.orderIndex,
            titleEn = stop.titleEn,
            titleAr = stop.titleAr,
            subtitleEn = stop.subtitleEn,
            subtitleAr = stop.subtitleAr,
            eraEn = stop.eraEn,
            eraAr = stop.eraAr,
            descriptionEn = stop.descriptionEn,
            descriptionAr = stop.descriptionAr,
            narrationEn = stop.narrationEn,
            narrationAr = stop.narrationAr,
            mapX = stop.mapX,
            mapY = stop.mapY,
            heroDrawableKey = stop.heroDrawableKey,
            heroCustomUri = stop.heroCustomUri,
            heroHidden = stop.heroHidden,
            updatedAt = stop.updatedAt
        )
    }
}

@Entity(
    tableName = "stop_media",
    foreignKeys = [
        ForeignKey(
            entity = TourStopEntity::class,
            parentColumns = ["id"],
            childColumns = ["stopId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["stopId"])]
)
data class StopMediaEntity(
    @PrimaryKey val id: String,
    val stopId: String,
    val mediaType: String,
    val titleEn: String,
    val titleAr: String,
    val captionEn: String,
    val captionAr: String,
    val uri: String,
    val mimeType: String,
    val languageCode: String,
    val textContent: String,
    val orderIndex: Long,
    val updatedAt: Long
) {
    fun toDomain(): StopMediaItem = StopMediaItem(
        id = id,
        stopId = stopId,
        mediaType = mediaType,
        titleEn = titleEn,
        titleAr = titleAr,
        captionEn = captionEn,
        captionAr = captionAr,
        uri = uri,
        mimeType = mimeType,
        languageCode = languageCode,
        textContent = textContent,
        orderIndex = orderIndex,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(item: StopMediaItem): StopMediaEntity = StopMediaEntity(
            id = item.id,
            stopId = item.stopId,
            mediaType = item.mediaType,
            titleEn = item.titleEn,
            titleAr = item.titleAr,
            captionEn = item.captionEn,
            captionAr = item.captionAr,
            uri = item.uri,
            mimeType = item.mimeType,
            languageCode = item.languageCode,
            textContent = item.textContent,
            orderIndex = item.orderIndex,
            updatedAt = item.updatedAt
        )
    }
}

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val stopId: String,
    val orderIndex: Long,
    val questionEn: String,
    val questionAr: String,
    val optionsEnJoined: String,
    val optionsArJoined: String,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationAr: String
) {
    fun toDomain(): QuizQuestion = QuizQuestion(
        id = id,
        stopId = stopId,
        orderIndex = orderIndex,
        questionEn = questionEn,
        questionAr = questionAr,
        optionsEn = optionsEnJoined.split(SEP).filter { it.isNotBlank() },
        optionsAr = optionsArJoined.split(SEP).filter { it.isNotBlank() },
        correctIndex = correctIndex,
        explanationEn = explanationEn,
        explanationAr = explanationAr
    )

    companion object {
        private const val SEP = "\u001F"

        fun fromDomain(q: QuizQuestion): QuizQuestionEntity = QuizQuestionEntity(
            id = q.id,
            stopId = q.stopId,
            orderIndex = q.orderIndex,
            questionEn = q.questionEn,
            questionAr = q.questionAr,
            optionsEnJoined = q.optionsEn.joinToString(SEP),
            optionsArJoined = q.optionsAr.joinToString(SEP),
            correctIndex = q.correctIndex,
            explanationEn = q.explanationEn,
            explanationAr = q.explanationAr
        )
    }
}

@Dao
interface TourDao {
    @Query("SELECT * FROM tour_stops ORDER BY orderIndex ASC, updatedAt ASC")
    fun observeStops(): Flow<List<TourStopEntity>>

    @Query("SELECT * FROM tour_stops ORDER BY orderIndex ASC, updatedAt ASC")
    suspend fun getAllStopsOnce(): List<TourStopEntity>

    @Query("SELECT COUNT(*) FROM tour_stops")
    suspend fun getStopCount(): Int

    @Query("SELECT * FROM stop_media WHERE stopId = :stopId ORDER BY orderIndex ASC, updatedAt ASC")
    fun observeStopMedia(stopId: String): Flow<List<StopMediaEntity>>

    @Query("SELECT * FROM stop_media WHERE stopId = :stopId")
    suspend fun getStopMediaOnce(stopId: String): List<StopMediaEntity>

    @Query("SELECT * FROM stop_media ORDER BY stopId ASC, orderIndex ASC")
    fun observeAllMedia(): Flow<List<StopMediaEntity>>

    @Upsert
    suspend fun upsertStop(stop: TourStopEntity)

    @Upsert
    suspend fun upsertStops(stops: List<TourStopEntity>)

    @Query("DELETE FROM tour_stops WHERE id = :stopId")
    suspend fun deleteStopById(stopId: String)

    @Query("DELETE FROM tour_stops")
    suspend fun deleteAllStops()

    @Upsert
    suspend fun upsertMedia(media: StopMediaEntity)

    @Query("DELETE FROM stop_media WHERE id = :mediaId")
    suspend fun deleteMediaById(mediaId: String)

    @Query("SELECT * FROM quiz_questions ORDER BY orderIndex ASC")
    fun observeQuizQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun getQuizCount(): Int

    @Upsert
    suspend fun upsertQuizQuestion(question: QuizQuestionEntity)

    @Upsert
    suspend fun upsertQuizQuestions(questions: List<QuizQuestionEntity>)

    @Query("DELETE FROM quiz_questions WHERE id = :questionId")
    suspend fun deleteQuizQuestionById(questionId: String)

    @Query("DELETE FROM quiz_questions")
    suspend fun deleteAllQuizQuestions()

    @Transaction
    suspend fun replaceWithDefaults(stops: List<TourStopEntity>) {
        deleteAllStops()
        upsertStops(stops)
    }

    @Transaction
    suspend fun replaceQuizWithDefaults(questions: List<QuizQuestionEntity>) {
        deleteAllQuizQuestions()
        upsertQuizQuestions(questions)
    }
}

@Database(
    entities = [TourStopEntity::class, StopMediaEntity::class, QuizQuestionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class TourDatabase : RoomDatabase() {
    abstract fun tourDao(): TourDao

    companion object {
        @Volatile
        private var INSTANCE: TourDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quiz_questions` (
                        `id` TEXT NOT NULL,
                        `stopId` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `questionEn` TEXT NOT NULL,
                        `questionAr` TEXT NOT NULL,
                        `optionsEnJoined` TEXT NOT NULL,
                        `optionsArJoined` TEXT NOT NULL,
                        `correctIndex` INTEGER NOT NULL,
                        `explanationEn` TEXT NOT NULL,
                        `explanationAr` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TourDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TourDatabase::class.java,
                    "el_ashraf_tour.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
