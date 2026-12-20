package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.domain.PlayRecord
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

class StringListConverter {
    private val adapter = Moshi.Builder().build().adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java),
    )

    @TypeConverter
    fun fromList(list: List<String>?): String =
        adapter.toJson(list ?: emptyList())

    @TypeConverter
    fun toList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching { adapter.fromJson(json) }.getOrNull() ?: emptyList()
    }
}

@Entity(
    tableName = "play_records",
    indices = [
        Index(value = ["date", "ts"]),
        Index(value = ["model"]),
    ],
)
data class PlayRecordEntity(
    @PrimaryKey val ts: Long,
    val model: String,
    val date: String,
    @ColumnInfo(name = "prev_g") val prevG: Int,
    @ColumnInfo(name = "total_g") val totalG: Int,
    @ColumnInfo(name = "prev_bb") val prevBB: Int,
    @ColumnInfo(name = "prev_rb") val prevRB: Int,
    val diff: Int,
    @ColumnInfo(name = "bb_s") val bbS: Int,
    @ColumnInfo(name = "bb_c") val bbC: Int,
    @ColumnInfo(name = "bb_r") val bbR: Int,
    @ColumnInfo(name = "rb_s") val rbS: Int,
    @ColumnInfo(name = "rb_c") val rbC: Int,
    @ColumnInfo(name = "grape", defaultValue = "0") val grape: Int = 0,
    @ColumnInfo(name = "cherry", defaultValue = "0") val cherry: Int = 0,
    @ColumnInfo(name = "sel_tags") val selTags: List<String>,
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
        fun fromDomain(record: PlayRecord): PlayRecordEntity = PlayRecordEntity(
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

@Entity(tableName = "master_tags")
data class MasterTagEntity(
    @PrimaryKey val name: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
)

@Entity(tableName = "draft_session")
data class DraftSessionEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "editing_ts") val editingTs: Long? = null,
    @ColumnInfo(name = "model_key") val modelKey: String = "my5",
    val date: String = "",
    @ColumnInfo(name = "prev_g") val prevG: String = "",
    @ColumnInfo(name = "total_g") val totalG: String = "",
    @ColumnInfo(name = "prev_bb") val prevBB: String = "",
    @ColumnInfo(name = "prev_rb") val prevRB: String = "",
    val diff: String = "",
    @ColumnInfo(name = "bb_s") val bbS: Int = 0,
    @ColumnInfo(name = "bb_c") val bbC: Int = 0,
    @ColumnInfo(name = "bb_r") val bbR: Int = 0,
    @ColumnInfo(name = "rb_s") val rbS: Int = 0,
    @ColumnInfo(name = "rb_c") val rbC: Int = 0,
    @ColumnInfo(name = "grape", defaultValue = "0") val grape: Int = 0,
    @ColumnInfo(name = "cherry", defaultValue = "0") val cherry: Int = 0,
    @ColumnInfo(name = "is_detail_mode", defaultValue = "0") val isDetailMode: Boolean = false,
    @ColumnInfo(name = "sel_tags") val selTags: List<String> = emptyList(),
)
