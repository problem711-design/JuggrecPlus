package app.juggrecplus.data.backup

import app.juggrecplus.domain.JugglerModel
import app.juggrecplus.domain.PlayRecord
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import okio.Buffer

enum class BackupFormat(val label: String) {
    LEGACY("旧互換形式 (jug_v170_db)"),
    FULL("完全形式 (履歴＋タグマスタ)"),
}

@JsonClass(generateAdapter = true)
data class RecordJsonDto(
    val ts: Long,
    val model: String,
    val date: String,
    val prevG: Int = 0,
    val totalG: Int = 0,
    val prevBB: Int = 0,
    val prevRB: Int = 0,
    val diff: Int = 0,
    val bbS: Int = 0,
    val bbC: Int = 0,
    val bbR: Int = 0,
    val rbS: Int = 0,
    val rbC: Int = 0,
    val grape: Int = 0,
    val cherry: Int = 0,
    val selTags: List<String> = emptyList(),
) {
    fun toDomain(): PlayRecord = PlayRecord(
        ts = ts,
        model = model,
        date = date,
        prevG = prevG,
        totalG = totalG,
        prevBB = prevBB,
        prevRB = prevRB,
        diff = diff,
        bbS = bbS,
        bbC = bbC,
        bbR = bbR,
        rbS = rbS,
        rbC = rbC,
        grape = grape,
        cherry = cherry,
        selTags = selTags,
    )

    companion object {
        fun fromDomain(record: PlayRecord): RecordJsonDto = RecordJsonDto(
            ts = record.ts,
            model = record.model,
            date = record.date,
            prevG = record.prevG,
            totalG = record.totalG,
            prevBB = record.prevBB,
            prevRB = record.prevRB,
            diff = record.diff,
            bbS = record.bbS,
            bbC = record.bbC,
            bbR = record.bbR,
            rbS = record.rbS,
            rbC = record.rbC,
            grape = record.grape,
            cherry = record.cherry,
            selTags = record.selTags,
        )
    }
}

@JsonClass(generateAdapter = true)
data class FullBackupDto(
    val format: String = FORMAT_FULL_ID,
    val version: Int = 1,
    val masterTags: List<String> = emptyList(),
    val records: List<RecordJsonDto> = emptyList(),
) {
    companion object {
        const val FORMAT_FULL_ID = "juggrec_full"
    }
}

data class BackupPreview(
    val format: BackupFormat,
    val records: List<PlayRecord>,
    val skippedCount: Int,
    val duplicateCount: Int,
    val allDeclaredMasterTags: List<String>,
    val newDeclaredMasterTags: List<String>,
    val restoredTagsFromRecords: List<String>,
) {
    fun tagsToAdd(existingTags: Set<String>, restoreFromRecords: Boolean): List<String> {
        val candidates = LinkedHashSet<String>()
        allDeclaredMasterTags.forEach { if (it !in existingTags) candidates.add(it) }
        if (restoreFromRecords) {
            restoredTagsFromRecords.forEach { if (it !in existingTags) candidates.add(it) }
        }
        return candidates.toList()
    }
}

sealed class BackupParseResult {
    data class Success(val preview: BackupPreview) : BackupParseResult()
    data class Error(val message: String) : BackupParseResult()
}

object BackupCodec {
    private val DATE_REGEX = Regex("""^\d{4}-\d{2}-\d{2}$""")

    private val moshi: Moshi = Moshi.Builder().build()

    private val legacyListAdapter = moshi.adapter<List<RecordJsonDto>>(
        Types.newParameterizedType(List::class.java, RecordJsonDto::class.java),
    )
    private val fullBackupAdapter = moshi.adapter(FullBackupDto::class.java)
    private val anyAdapter = moshi.adapter(Any::class.java)

    fun exportLegacyJson(records: List<PlayRecord>): String {
        val dtos = records.map(RecordJsonDto::fromDomain)
        return legacyListAdapter.indent("  ").toJson(dtos)
    }

    fun exportFullJson(records: List<PlayRecord>, masterTags: List<String>): String {
        val dto = FullBackupDto(
            masterTags = masterTags,
            records = records.map(RecordJsonDto::fromDomain),
        )
        return fullBackupAdapter.indent("  ").toJson(dto)
    }

    fun parsePreview(
        rawJson: String,
        existingTimestamps: Set<Long>,
        existingMasterTags: Set<String>,
    ): BackupParseResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return BackupParseResult.Error("JSONが空です")
        }

        val parsed = runCatching {
            val buffer = Buffer().writeUtf8(trimmed)
            val reader = JsonReader.of(buffer)
            val value = anyAdapter.fromJson(reader)
            if (reader.peek() != JsonReader.Token.END_DOCUMENT) {
                throw IllegalArgumentException("末尾に不正な文字があります")
            }
            value
        }.getOrElse { e ->
            return BackupParseResult.Error(e.message ?: "JSON構文エラー")
        }

        val format: BackupFormat
        val rawRecords: List<*>
        val declaredTags = LinkedHashSet<String>()

        when (parsed) {
            is List<*> -> {
                format = BackupFormat.LEGACY
                rawRecords = parsed
            }
            is Map<*, *> -> {
                val recordsEntry = parsed["records"]
                if (recordsEntry !is List<*>) {
                    return BackupParseResult.Error("records配列が見つかりません")
                }
                format = BackupFormat.FULL
                rawRecords = recordsEntry
                val rawMasterTags = parsed["masterTags"] as? List<*>
                rawMasterTags?.forEach { item ->
                    val tag = (item as? String)?.trim().orEmpty()
                    if (tag.isNotEmpty()) declaredTags.add(tag)
                }
            }
            else -> {
                return BackupParseResult.Error("配列またはバックアップオブジェクトではありません")
            }
        }

        val validRecords = ArrayList<PlayRecord>(rawRecords.size)
        val seenTs = HashSet<Long>()
        var skipped = 0
        var duplicateCount = 0
        val tagsFromRecords = LinkedHashSet<String>()

        for (item in rawRecords) {
            val record = parseRecordMap(item as? Map<*, *>)
            if (record == null) {
                skipped++
                continue
            }
            if (!seenTs.add(record.ts)) {
                skipped++
                continue
            }
            if (record.ts in existingTimestamps) {
                duplicateCount++
            }
            record.selTags.forEach { tag ->
                if (tag !in existingMasterTags) {
                    tagsFromRecords.add(tag)
                }
            }
            validRecords.add(record)
        }

        val newDeclared = declaredTags.filter { it !in existingMasterTags }
        return BackupParseResult.Success(
            BackupPreview(
                format = format,
                records = validRecords,
                skippedCount = skipped,
                duplicateCount = duplicateCount,
                allDeclaredMasterTags = declaredTags.toList(),
                newDeclaredMasterTags = newDeclared,
                restoredTagsFromRecords = tagsFromRecords.toList(),
            ),
        )
    }

    private fun parseRecordMap(map: Map<*, *>?): PlayRecord? {
        if (map == null) return null
        val ts = parseLong(map["ts"])?.takeIf { it > 0L } ?: return null
        val modelKey = (map["model"] as? String)?.trim().orEmpty()
        val model = JugglerModel.fromKey(modelKey)?.takeIf { it.isSelectableForPlay } ?: return null
        val date = (map["date"] as? String)?.trim().orEmpty()
        if (!DATE_REGEX.matches(date)) return null

        val rawTags = map["selTags"] as? List<*>
        val selTags = LinkedHashSet<String>()
        rawTags?.forEach { entry ->
            val tag = (entry as? String)?.trim().orEmpty()
            if (tag.isNotEmpty()) selTags.add(tag)
        }

        return PlayRecord(
            ts = ts,
            model = model.key,
            date = date,
            prevG = parseInt(map["prevG"]).coerceAtLeast(0),
            totalG = parseInt(map["totalG"]).coerceAtLeast(0),
            prevBB = parseInt(map["prevBB"]).coerceAtLeast(0),
            prevRB = parseInt(map["prevRB"]).coerceAtLeast(0),
            diff = parseInt(map["diff"]),
            bbS = parseInt(map["bbS"]).coerceAtLeast(0),
            bbC = parseInt(map["bbC"]).coerceAtLeast(0),
            bbR = parseInt(map["bbR"]).coerceAtLeast(0),
            rbS = parseInt(map["rbS"]).coerceAtLeast(0),
            rbC = parseInt(map["rbC"]).coerceAtLeast(0),
            grape = parseInt(map["grape"]).coerceAtLeast(0),
            cherry = parseInt(map["cherry"]).coerceAtLeast(0),
            selTags = selTags.toList(),
        )
    }

    private fun parseLong(value: Any?): Long? = when (value) {
        is Number -> value.toDouble().takeIf { it.isFinite() }?.toLong()
        is String -> value.trim().toDoubleOrNull()?.takeIf { it.isFinite() }?.toLong()
        else -> null
    }

    private fun parseInt(value: Any?): Int = when (value) {
        is Number -> value.toDouble().takeIf { it.isFinite() }?.toInt() ?: 0
        is String -> value.trim().toDoubleOrNull()?.takeIf { it.isFinite() }?.toInt() ?: 0
        else -> 0
    }
}
