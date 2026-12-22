package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val text: String,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "subject_stats")
data class SubjectStatEntity(
    @PrimaryKey val subjectId: String,
    val attempted: Int,
    val correct: Int,
    val lastPlayed: Long = System.currentTimeMillis()
)

@Dao
interface KidSparkDao {
    @Query("SELECT * FROM chat_messages WHERE mode = :mode ORDER BY timestamp ASC, id ASC")
    fun observeMessages(mode: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE mode = :mode")
    suspend fun clearMessages(mode: String)

    @Query("SELECT * FROM subject_stats")
    fun observeSubjectStats(): Flow<List<SubjectStatEntity>>

    @Query("SELECT * FROM subject_stats WHERE subjectId = :subjectId LIMIT 1")
    suspend fun getSubjectStat(subjectId: String): SubjectStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjectStat(stat: SubjectStatEntity)
}

@Database(
    entities = [ChatMessageEntity::class, SubjectStatEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KidSparkDatabase : RoomDatabase() {
    abstract fun kidSparkDao(): KidSparkDao

    companion object {
        @Volatile
        private var INSTANCE: KidSparkDatabase? = null

        fun getInstance(context: Context): KidSparkDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KidSparkDatabase::class.java,
                    "kidspark_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
