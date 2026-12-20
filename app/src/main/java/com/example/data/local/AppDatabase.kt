package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.domain.DEFAULT_MASTER_TAGS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import androidx.room.migration.Migration

@Database(
    entities = [
        PlayRecordEntity::class,
        MasterTagEntity::class,
        DraftSessionEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playRecordDao(): PlayRecordDao
    abstract fun masterTagDao(): MasterTagDao
    abstract fun draftSessionDao(): DraftSessionDao

    companion object {
        private const val DB_NAME = "juggrec.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE play_records ADD COLUMN grape INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE play_records ADD COLUMN cherry INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE draft_session ADD COLUMN grape INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE draft_session ADD COLUMN cherry INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE draft_session ADD COLUMN is_detail_mode INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            lateinit var db: AppDatabase
            db = Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                        super.onCreate(sqliteDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedDefaultTags(db.masterTagDao())
                        }
                    }
                })
                .build()
            return db
        }

        suspend fun seedDefaultTags(tagDao: MasterTagDao) {
            val defaults = DEFAULT_MASTER_TAGS.mapIndexed { index, name ->
                MasterTagEntity(name = name, sortOrder = index)
            }
            tagDao.insertIgnoreAll(defaults)
        }
    }
}
