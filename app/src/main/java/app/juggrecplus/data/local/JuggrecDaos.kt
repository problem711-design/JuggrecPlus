package app.juggrecplus.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayRecordDao {
    @Query("SELECT * FROM play_records ORDER BY date DESC, ts DESC")
    fun observeAll(): Flow<List<PlayRecordEntity>>

    @Query("SELECT * FROM play_records ORDER BY date DESC, ts DESC")
    suspend fun getAll(): List<PlayRecordEntity>

    @Query("SELECT ts FROM play_records")
    suspend fun getAllTimestamps(): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: PlayRecordEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoreAll(records: List<PlayRecordEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReplaceAll(records: List<PlayRecordEntity>)

    @Update
    suspend fun update(record: PlayRecordEntity)

    @Query("DELETE FROM play_records WHERE ts = :ts")
    suspend fun deleteByTs(ts: Long)

    @Query("DELETE FROM play_records")
    suspend fun deleteAll()
}

@Dao
interface MasterTagDao {
    @Query("SELECT * FROM master_tags ORDER BY sort_order ASC, name ASC")
    fun observeAll(): Flow<List<MasterTagEntity>>

    @Query("SELECT * FROM master_tags ORDER BY sort_order ASC, name ASC")
    suspend fun getAll(): List<MasterTagEntity>

    @Query("SELECT COALESCE(MAX(sort_order), -1) FROM master_tags")
    suspend fun getMaxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(tag: MasterTagEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoreAll(tags: List<MasterTagEntity>)

    @Query("DELETE FROM master_tags WHERE name = :name")
    suspend fun deleteByName(name: String)

    @Query("DELETE FROM master_tags")
    suspend fun deleteAll()
}

@Dao
interface DraftSessionDao {
    @Query("SELECT * FROM draft_session WHERE id = 1 LIMIT 1")
    suspend fun get(): DraftSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(draft: DraftSessionEntity)

    @Query("DELETE FROM draft_session")
    suspend fun clear()
}
