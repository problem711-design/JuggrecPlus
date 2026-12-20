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

@Database(
    entities = [
        PlayRecordEntity::class,
        MasterTagEntity::class,
        DraftSessionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playRecordDao(): PlayRecordDao
    abstract fun masterTagDao(): MasterTagDao
    abstract fun draftSessionDao(): DraftSessionDao

    companion object {
        private const val DB_NAME = "juggrec.db"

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
