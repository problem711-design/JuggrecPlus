package app.juggrecplus.data

import androidx.room.withTransaction
import app.juggrecplus.data.backup.BackupFormat
import app.juggrecplus.data.backup.BackupPreview
import app.juggrecplus.data.local.AppDatabase
import app.juggrecplus.data.local.DraftSessionEntity
import app.juggrecplus.data.local.MasterTagEntity
import app.juggrecplus.data.local.PlayRecordEntity
import app.juggrecplus.domain.DEFAULT_MASTER_TAGS
import app.juggrecplus.domain.PlayRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class ImportExecutionResult(
    val importedCount: Int,
    val skippedDuplicateCount: Int,
    val addedTagsCount: Int,
)

class JuggrecRepository(
    private val database: AppDatabase,
) {
    private val recordDao = database.playRecordDao()
    private val tagDao = database.masterTagDao()
    private val draftDao = database.draftSessionDao()

    val recordsFlow: Flow<List<PlayRecord>> =
        recordDao.observeAll().map { entities -> entities.map(PlayRecordEntity::toDomain) }

    val masterTagsFlow: Flow<List<String>> =
        tagDao.observeAll().map { entities -> entities.map(MasterTagEntity::name) }

    suspend fun ensureDefaultTagsSeeded() {
        if (tagDao.getAll().isEmpty()) {
            AppDatabase.seedDefaultTags(tagDao)
        }
    }

    suspend fun getAllRecords(): List<PlayRecord> =
        recordDao.getAll().map(PlayRecordEntity::toDomain)

    suspend fun getAllTimestamps(): Set<Long> =
        recordDao.getAllTimestamps().toHashSet()

    suspend fun getAllMasterTags(): List<String> =
        tagDao.getAll().map(MasterTagEntity::name)

    suspend fun saveRecord(record: PlayRecord) {
        recordDao.upsert(PlayRecordEntity.fromDomain(record))
    }

    suspend fun deleteRecord(ts: Long) {
        recordDao.deleteByTs(ts)
    }

    suspend fun addMasterTag(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        val nextOrder = tagDao.getMaxSortOrder() + 1
        val insertedId = tagDao.insertIgnore(MasterTagEntity(name = trimmed, sortOrder = nextOrder))
        return insertedId != -1L
    }

    suspend fun deleteMasterTag(name: String) {
        tagDao.deleteByName(name)
    }

    suspend fun loadDraft(): DraftSessionEntity? = draftDao.get()

    suspend fun saveDraft(draft: DraftSessionEntity) {
        draftDao.save(draft)
    }

    suspend fun clearDraft() {
        draftDao.clear()
    }

    suspend fun importMerge(
        preview: BackupPreview,
        restoreTagsFromRecords: Boolean,
    ): ImportExecutionResult {
        return database.withTransaction {
            val existingTags = tagDao.getAll().map(MasterTagEntity::name).toSet()
            val tagsToAdd = preview.tagsToAdd(existingTags, restoreTagsFromRecords)
            var nextOrder = tagDao.getMaxSortOrder() + 1
            if (tagsToAdd.isNotEmpty()) {
                val tagEntities = tagsToAdd.map { tag ->
                    MasterTagEntity(name = tag, sortOrder = nextOrder++)
                }
                tagDao.insertIgnoreAll(tagEntities)
            }

            val entities = preview.records.map(PlayRecordEntity::fromDomain)
            val rowIds = recordDao.insertIgnoreAll(entities)
            val inserted = rowIds.count { it != -1L }
            val skippedDuplicates = rowIds.size - inserted
            ImportExecutionResult(
                importedCount = inserted,
                skippedDuplicateCount = skippedDuplicates,
                addedTagsCount = tagsToAdd.size,
            )
        }
    }

    suspend fun importOverwrite(
        preview: BackupPreview,
        restoreTagsFromRecords: Boolean,
    ): ImportExecutionResult {
        return database.withTransaction {
            recordDao.deleteAll()
            recordDao.insertReplaceAll(preview.records.map(PlayRecordEntity::fromDomain))

            val addedTagsCount: Int
            if (preview.format == BackupFormat.FULL && preview.allDeclaredMasterTags.isNotEmpty()) {
                val existingNames = tagDao.getAll().map(MasterTagEntity::name).toSet()
                val restored = LinkedHashSet<String>()
                restored.addAll(preview.allDeclaredMasterTags)
                if (restoreTagsFromRecords) {
                    restored.addAll(preview.restoredTagsFromRecords)
                }
                val newOnes = restored.filter { it !in existingNames }
                tagDao.deleteAll()
                tagDao.insertIgnoreAll(restored.mapIndexed { idx, name -> MasterTagEntity(name, idx) })
                addedTagsCount = newOnes.size
            } else {
                val existingNames = tagDao.getAll().map(MasterTagEntity::name).toSet()
                val tagsToAdd = preview.tagsToAdd(existingNames, restoreTagsFromRecords)
                var nextOrder = tagDao.getMaxSortOrder() + 1
                if (tagsToAdd.isNotEmpty()) {
                    tagDao.insertIgnoreAll(tagsToAdd.map { MasterTagEntity(it, nextOrder++) })
                }
                addedTagsCount = tagsToAdd.size
            }

            ImportExecutionResult(
                importedCount = preview.records.size,
                skippedDuplicateCount = 0,
                addedTagsCount = addedTagsCount,
            )
        }
    }
}
