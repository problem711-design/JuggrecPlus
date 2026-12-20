package app.juggrecplus.domain

/**
 * Exact machine constants extracted from the original JuggrecPlus (Juggler Logic Pro v18.5) APK.
 */
enum class JugglerModel(
    val key: String,
    val displayName: String,
    val bbPayout: Double,
    val cherryProb: Double,
    val cherryPayout: Double,
) {
    ALL(
        key = "ALL",
        displayName = "【全機種合計】",
        bbPayout = 0.0,
        cherryProb = 0.0,
        cherryPayout = 0.0,
    ),
    MY5(
        key = "my5",
        displayName = "マイジャグラーV",
        bbPayout = 240.0,
        cherryProb = 36.82,
        cherryPayout = 2.0,
    ),
    IM_EX(
        key = "imEX",
        displayName = "アイムジャグラーEX",
        bbPayout = 252.0,
        cherryProb = 33.27,
        cherryPayout = 2.0,
    ),
    FUN2(
        key = "fun2",
        displayName = "ファンキー2",
        bbPayout = 240.0,
        cherryProb = 35.62,
        cherryPayout = 2.0,
    ),
    GO3(
        key = "go3",
        displayName = "ゴージャグ3",
        bbPayout = 240.0,
        cherryProb = 33.32,
        cherryPayout = 2.0,
    ),
    HAPPY3(
        key = "happy3",
        displayName = "ハッピーV III",
        bbPayout = 240.0,
        cherryProb = 63.55,
        cherryPayout = 4.0,
    ),
    MR(
        key = "mr",
        displayName = "ミスタージャグラー",
        bbPayout = 240.0,
        cherryProb = 37.24,
        cherryPayout = 4.0,
    ),
    GIRLS2(
        key = "girls2",
        displayName = "ジャグラーガールズSS",
        bbPayout = 240.0,
        cherryProb = 33.27,
        cherryPayout = 2.0,
    );

    val isSelectableForPlay: Boolean
        get() = this != ALL

    companion object {
        val selectableModels: List<JugglerModel> = entries.filter { it.isSelectableForPlay }

        fun fromKey(key: String?): JugglerModel? =
            entries.firstOrNull { it.key == key }

        fun displayNameForKey(key: String): String =
            fromKey(key)?.displayName ?: key
    }
}

val DEFAULT_MASTER_TAGS: List<String> = listOf(
    "設定狙い",
    "上げ狙い",
    "据え置き",
    "履歴打ち",
    "イベント",
    "ガックン有り",
)
