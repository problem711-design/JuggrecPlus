package app.juggrecplus.domain

/**
 * Domain model mirroring the 14 fields of legacy `jug_v170_db` plus optional manual counts.
 */
data class PlayRecord(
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
    val myG: Int
        get() = (totalG - prevG).coerceAtLeast(0)

    val myBB: Int
        get() = bbS + bbC + bbR

    val myRB: Int
        get() = rbS + rbC

    val myTotalBonus: Int
        get() = myBB + myRB

    val allBB: Int
        get() = myBB + prevBB

    val allRB: Int
        get() = myRB + prevRB

    val allTotalBonus: Int
        get() = allBB + allRB

    val hasManualCount: Boolean
        get() = grape > 0 || cherry > 0

    val modelEnum: JugglerModel?
        get() = JugglerModel.fromKey(model)?.takeIf { it.isSelectableForPlay }
}

enum class FlagType(
    val isBb: Boolean,
) {
    BB_SOLO(true),
    BB_CHERRY(true),
    BB_RARE(true),
    RB_SOLO(false),
    RB_CHERRY(false),
    GRAPE(false),
    CHERRY_SOLO(false),
}

enum class PeriodFilter {
    MONTH,
    WEEK,
    TODAY,
    ALL,
}
