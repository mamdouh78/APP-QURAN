package com.rafiq.quran.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import javax.inject.Singleton

@Entity(tableName = "reading_sessions")
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateString: String, // YYYY-MM-DD
    val pagesReadCount: Int,
    val durationSeconds: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mushaf_bookmarks",
    indices = [
        Index(name = "index_mushaf_bookmarks_pageNumber", value = ["pageNumber"]),
        Index(name = "index_mushaf_bookmarks_surahNumber_ayahNumber", value = ["surahNumber", "ayahNumber"])
    ]
)
data class MushafBookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val pageNumber: Int,
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int? = null,
    val juzNumber: Int = 1,
    val previewText: String = "",
    val note: String = "",
    val isPageBookmark: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface ReadingSessionDao {
    @Query("SELECT * FROM reading_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<ReadingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ReadingSessionEntity)

    @Query("SELECT SUM(pagesReadCount) FROM reading_sessions")
    fun getTotalPagesRead(): Flow<Int?>

    @Query("SELECT SUM(durationSeconds) FROM reading_sessions")
    fun getTotalDurationSeconds(): Flow<Long?>
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM mushaf_bookmarks ORDER BY updatedAtMillis DESC")
    fun observeAllBookmarks(): Flow<List<MushafBookmarkEntity>>

    @Query("SELECT * FROM mushaf_bookmarks ORDER BY updatedAtMillis DESC LIMIT 1")
    fun observeLatestBookmark(): Flow<MushafBookmarkEntity?>

    @Query("SELECT * FROM mushaf_bookmarks WHERE pageNumber = :pageNumber AND ayahNumber IS NULL LIMIT 1")
    suspend fun getPageBookmark(pageNumber: Int): MushafBookmarkEntity?

    @Query("SELECT * FROM mushaf_bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getAyahBookmark(surahNumber: Int, ayahNumber: Int): MushafBookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: MushafBookmarkEntity): Long

    @Query("UPDATE mushaf_bookmarks SET note = :note, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateBookmarkNote(
        id: Long,
        note: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM mushaf_bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("DELETE FROM mushaf_bookmarks WHERE pageNumber = :pageNumber AND ayahNumber IS NULL")
    suspend fun deletePageBookmark(pageNumber: Int)

    @Query("DELETE FROM mushaf_bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteAyahBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM mushaf_bookmarks")
    suspend fun clearAllBookmarks()
}

@Database(
    entities = [ReadingSessionEntity::class, MushafBookmarkEntity::class],
    version = 2,
    exportSchema = false
)
abstract class RafiqDatabase : RoomDatabase() {
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        private const val DATABASE_NAME = "rafiq_quran_db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mushaf_bookmarks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `pageNumber` INTEGER NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `surahNameAr` TEXT NOT NULL,
                        `ayahNumber` INTEGER,
                        `juzNumber` INTEGER NOT NULL,
                        `previewText` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `isPageBookmark` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_mushaf_bookmarks_pageNumber` ON `mushaf_bookmarks` (`pageNumber`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_mushaf_bookmarks_surahNumber_ayahNumber` ON `mushaf_bookmarks` (`surahNumber`, `ayahNumber`)"
                )
            }
        }

        fun buildDatabase(context: Context): RafiqDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                RafiqDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RafiqDatabase {
        return RafiqDatabase.buildDatabase(context)
    }

    @Provides
    fun provideReadingSessionDao(db: RafiqDatabase): ReadingSessionDao {
        return db.readingSessionDao()
    }

    @Provides
    fun provideBookmarkDao(db: RafiqDatabase): BookmarkDao {
        return db.bookmarkDao()
    }
}
