package app.juggrecplus.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.juggrecplus.data.JuggrecRepository
import app.juggrecplus.data.backup.BackupCodec
import app.juggrecplus.data.backup.BackupFormat
import app.juggrecplus.data.backup.BackupParseResult
import app.juggrecplus.data.backup.BackupPreview
import app.juggrecplus.data.local.AppThemeMode
import app.juggrecplus.data.local.DraftSessionEntity
import app.juggrecplus.data.local.ThemePreferences
import app.juggrecplus.domain.ChartPoint
import app.juggrecplus.domain.DomainCalculator
import app.juggrecplus.domain.FlagType
import app.juggrecplus.domain.InputCalculation
import app.juggrecplus.domain.JugglerModel
import app.juggrecplus.domain.PeriodFilter
import app.juggrecplus.domain.PeriodSummary
import app.juggrecplus.domain.PlayRecord
import app.juggrecplus.ui.util.DateUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    COUNTER,
    ANALYSIS,
    CHART,
}

data class InputFormState(
    val editingTs: Long? = null,
    val date: String = DateUtils.todayString(),
    val prevGText: String = "",
    val totalGText: String = "",
    val prevBbText: String = "",
    val prevRbText: String = "",
    val diffText: String = "",
    val bbS: Int = 0,
    val bbC: Int = 0,
    val bbR: Int = 0,
    val rbS: Int = 0,
    val rbC: Int = 0,
    val grape: Int = 0,
    val cherry: Int = 0,
    val isDetailMode: Boolean = false,
    val selectedTags: List<String> = emptyList(),
) {
    val prevG: Int get() = prevGText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val totalG: Int get() = totalGText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val prevBB: Int get() = prevBbText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val prevRB: Int get() = prevRbText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val diff: Int get() = diffText.toIntOrNull() ?: 0
    val isEditing: Boolean get() = editingTs != null

    fun flagCount(flag: FlagType): Int = when (flag) {
        FlagType.BB_SOLO -> bbS
        FlagType.BB_CHERRY -> bbC
        FlagType.BB_RARE -> bbR
        FlagType.RB_SOLO -> rbS
        FlagType.RB_CHERRY -> rbC
        FlagType.GRAPE -> grape
        FlagType.CHERRY_SOLO -> cherry
    }
}

data class FilterState(
    val period: PeriodFilter = PeriodFilter.ALL,
    val startDate: String? = null,
    val endDate: String? = null,
    val requiredTags: Set<String> = emptySet(),
)

data class BackupModalState(
    val isOpen: Boolean = false,
    val exportFormat: BackupFormat = BackupFormat.LEGACY,
    val exportedJson: String = "",
    val importInputJson: String = "",
    val preview: BackupPreview? = null,
    val parseError: String? = null,
    val restoreTagsFromRecords: Boolean = true,
)

data class JuggrecUiState(
    val currentTab: MainTab = MainTab.COUNTER,
    val selectedModel: JugglerModel = JugglerModel.MY5,
    val form: InputFormState = InputFormState(),
    val inputCalc: InputCalculation = DomainCalculator.calculateForInput(
        JugglerModel.MY5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
    ),
    val masterTags: List<String> = emptyList(),
    val filter: FilterState = FilterState(),
    val filteredRecords: List<PlayRecord> = emptyList(),
    val displayLimit: Int = 20,
    val periodSummary: PeriodSummary = DomainCalculator.summarize(emptyList()),
    val manualOnlySummary: PeriodSummary = DomainCalculator.summarize(emptyList()),
    val chartPoints: List<ChartPoint> = emptyList(),
    val isTagDialogOpen: Boolean = false,
    val backupModal: BackupModalState = BackupModalState(),
    val themeMode: AppThemeMode = AppThemeMode.DARK,
)

class JuggrecViewModel(
    private val repository: JuggrecRepository,
    private val themePreferences: ThemePreferences? = null,
) : ViewModel() {

    private val currentTab = MutableStateFlow(MainTab.COUNTER)
    private val selectedModel = MutableStateFlow(JugglerModel.MY5)
    private val formState = MutableStateFlow(InputFormState())
    private val filterState = MutableStateFlow(FilterState())
    private val displayLimit = MutableStateFlow(20)
    private val isTagDialogOpen = MutableStateFlow(false)
    private val backupModal = MutableStateFlow(BackupModalState())
    private val _themeMode = MutableStateFlow(themePreferences?.loadThemeMode() ?: AppThemeMode.DARK)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<JuggrecUiState> = combine(
        combine(currentTab, selectedModel, formState, filterState, displayLimit) { tab, model, form, filter, limit ->
            CoreUiBundle(tab, model, form, filter, limit)
        },
        combine(
            repository.recordsFlow,
            repository.masterTagsFlow,
            isTagDialogOpen,
            backupModal,
            _themeMode,
        ) { records, tags, tagOpen, backup, theme ->
            DataUiBundle(records, tags, tagOpen, backup, theme)
        },
    ) { core, data ->
        val calc = DomainCalculator.calculateForInput(
            model = core.model,
            prevG = core.form.prevG,
            totalG = core.form.totalG,
            prevBB = core.form.prevBB,
            prevRB = core.form.prevRB,
            diff = core.form.diff,
            bbS = core.form.bbS,
            bbC = core.form.bbC,
            bbR = core.form.bbR,
            rbS = core.form.rbS,
            rbC = core.form.rbC,
            grape = core.form.grape,
            cherry = core.form.cherry,
        )
        val filtered = DomainCalculator.filterRecords(
            records = data.records,
            model = core.model,
            startDate = core.filter.startDate,
            endDate = core.filter.endDate,
            requiredTags = core.filter.requiredTags,
        )
        val manualOnlyFiltered = filtered.filter { it.hasManualCount }
        JuggrecUiState(
            currentTab = core.tab,
            selectedModel = core.model,
            form = core.form,
            inputCalc = calc,
            masterTags = data.tags,
            filter = core.filter,
            filteredRecords = filtered,
            displayLimit = core.limit,
            periodSummary = DomainCalculator.summarize(filtered),
            manualOnlySummary = DomainCalculator.summarize(manualOnlyFiltered),
            chartPoints = DomainCalculator.buildChartPoints(filtered),
            isTagDialogOpen = data.tagOpen,
            backupModal = data.backup,
            themeMode = data.themeMode,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JuggrecUiState(themeMode = _themeMode.value),
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultTagsSeeded()
            restoreDraftIfPresent()
        }
    }

    private suspend fun restoreDraftIfPresent() {
        val draft = repository.loadDraft() ?: return
        val restoredModel = JugglerModel.fromKey(draft.modelKey) ?: JugglerModel.MY5
        selectedModel.value = restoredModel
        formState.value = InputFormState(
            editingTs = draft.editingTs,
            date = draft.date.ifBlank { DateUtils.todayString() },
            prevGText = draft.prevG,
            totalGText = draft.totalG,
            prevBbText = draft.prevBB,
            prevRbText = draft.prevRB,
            diffText = draft.diff,
            bbS = draft.bbS,
            bbC = draft.bbC,
            bbR = draft.bbR,
            rbS = draft.rbS,
            rbC = draft.rbC,
            grape = draft.grape,
            cherry = draft.cherry,
            isDetailMode = draft.isDetailMode,
            selectedTags = draft.selTags,
        )
    }

    private fun persistDraft() {
        val form = formState.value
        val modelKey = selectedModel.value.key
        viewModelScope.launch {
            repository.saveDraft(
                DraftSessionEntity(
                    editingTs = form.editingTs,
                    modelKey = modelKey,
                    date = form.date,
                    prevG = form.prevGText,
                    totalG = form.totalGText,
                    prevBB = form.prevBbText,
                    prevRB = form.prevRbText,
                    diff = form.diffText,
                    bbS = form.bbS,
                    bbC = form.bbC,
                    bbR = form.bbR,
                    rbS = form.rbS,
                    rbC = form.rbC,
                    grape = form.grape,
                    cherry = form.cherry,
                    isDetailMode = form.isDetailMode,
                    selTags = form.selectedTags,
                ),
            )
        }
    }

    fun selectTab(tab: MainTab) {
        currentTab.value = tab
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        themePreferences?.saveThemeMode(mode)
    }

    fun selectModel(model: JugglerModel) {
        selectedModel.value = model
        displayLimit.value = PAGE_SIZE
        persistDraft()
    }

    fun updateDate(date: String) {
        formState.update { it.copy(date = date) }
        persistDraft()
    }

    fun updatePrevG(raw: String) {
        formState.update { it.copy(prevGText = sanitizeUnsignedDigits(raw)) }
        persistDraft()
    }

    fun updateTotalG(raw: String) {
        formState.update { it.copy(totalGText = sanitizeUnsignedDigits(raw)) }
        persistDraft()
    }

    fun updatePrevBb(raw: String) {
        formState.update { it.copy(prevBbText = sanitizeUnsignedDigits(raw)) }
        persistDraft()
    }

    fun updatePrevRb(raw: String) {
        formState.update { it.copy(prevRbText = sanitizeUnsignedDigits(raw)) }
        persistDraft()
    }

    fun updateDiff(raw: String) {
        formState.update { it.copy(diffText = sanitizeSignedDigits(raw)) }
        persistDraft()
    }

    fun adjustFlag(flag: FlagType, delta: Int) {
        formState.update { state ->
            when (flag) {
                FlagType.BB_SOLO -> state.copy(bbS = (state.bbS + delta).coerceAtLeast(0))
                FlagType.BB_CHERRY -> state.copy(bbC = (state.bbC + delta).coerceAtLeast(0))
                FlagType.BB_RARE -> state.copy(bbR = (state.bbR + delta).coerceAtLeast(0))
                FlagType.RB_SOLO -> state.copy(rbS = (state.rbS + delta).coerceAtLeast(0))
                FlagType.RB_CHERRY -> state.copy(rbC = (state.rbC + delta).coerceAtLeast(0))
                FlagType.GRAPE -> state.copy(grape = (state.grape + delta).coerceAtLeast(0))
                FlagType.CHERRY_SOLO -> state.copy(cherry = (state.cherry + delta).coerceAtLeast(0))
            }
        }
        persistDraft()
    }

    fun setFlagCount(flag: FlagType, count: Int) {
        val safe = count.coerceAtLeast(0)
        formState.update { state ->
            when (flag) {
                FlagType.BB_SOLO -> state.copy(bbS = safe)
                FlagType.BB_CHERRY -> state.copy(bbC = safe)
                FlagType.BB_RARE -> state.copy(bbR = safe)
                FlagType.RB_SOLO -> state.copy(rbS = safe)
                FlagType.RB_CHERRY -> state.copy(rbC = safe)
                FlagType.GRAPE -> state.copy(grape = safe)
                FlagType.CHERRY_SOLO -> state.copy(cherry = safe)
            }
        }
        persistDraft()
    }

    fun toggleDetailMode(enabled: Boolean) {
        formState.update { it.copy(isDetailMode = enabled) }
        persistDraft()
    }

    fun toggleFormTag(tag: String) {
        formState.update { state ->
            val updated = if (tag in state.selectedTags) {
                state.selectedTags - tag
            } else {
                state.selectedTags + tag
            }
            state.copy(selectedTags = updated)
        }
        persistDraft()
    }

    fun clearForm() {
        formState.value = InputFormState(date = DateUtils.todayString())
        viewModelScope.launch { repository.clearDraft() }
        emitEvent("入力内容をクリアしました")
    }

    fun cancelEditing() {
        formState.value = InputFormState(date = DateUtils.todayString())
        viewModelScope.launch { repository.clearDraft() }
        emitEvent("編集をキャンセルしました")
    }

    fun startEditing(record: PlayRecord) {
        val model = JugglerModel.fromKey(record.model) ?: JugglerModel.MY5
        selectedModel.value = model
        formState.value = InputFormState(
            editingTs = record.ts,
            date = record.date,
            prevGText = if (record.prevG > 0) record.prevG.toString() else "",
            totalGText = if (record.totalG > 0) record.totalG.toString() else "",
            prevBbText = if (record.prevBB > 0) record.prevBB.toString() else "",
            prevRbText = if (record.prevRB > 0) record.prevRB.toString() else "",
            diffText = if (record.diff != 0) record.diff.toString() else "",
            bbS = record.bbS,
            bbC = record.bbC,
            bbR = record.bbR,
            rbS = record.rbS,
            rbC = record.rbC,
            grape = record.grape,
            cherry = record.cherry,
            isDetailMode = record.hasManualCount,
            selectedTags = record.selTags,
        )
        currentTab.value = MainTab.COUNTER
        persistDraft()
    }

    fun saveRecord() {
        val model = selectedModel.value
        if (!model.isSelectableForPlay) {
            emitEvent("保存するには【全機種合計】以外の機種を選択してください")
            return
        }
        val form = formState.value
        if (form.totalG <= 0) {
            emitEvent("総G数を入力してください")
            return
        }
        val isUpdate = form.editingTs != null
        val record = PlayRecord(
            ts = form.editingTs ?: System.currentTimeMillis(),
            model = model.key,
            date = form.date.ifBlank { DateUtils.todayString() },
            prevG = form.prevG,
            totalG = form.totalG,
            prevBB = form.prevBB,
            prevRB = form.prevRB,
            diff = form.diff,
            bbS = form.bbS,
            bbC = form.bbC,
            bbR = form.bbR,
            rbS = form.rbS,
            rbC = form.rbC,
            grape = form.grape,
            cherry = form.cherry,
            selTags = form.selectedTags,
        )
        viewModelScope.launch {
            repository.saveRecord(record)
            repository.clearDraft()
            formState.value = InputFormState(date = DateUtils.todayString())
            emitEvent(if (isUpdate) "実戦データを更新しました" else "実戦データを保存しました")
        }
    }

    fun deleteRecord(ts: Long) {
        viewModelScope.launch {
            repository.deleteRecord(ts)
            if (formState.value.editingTs == ts) {
                formState.value = InputFormState(date = DateUtils.todayString())
                repository.clearDraft()
            }
            emitEvent("履歴を削除しました")
        }
    }

    // Filters
    fun setPeriodFilter(period: PeriodFilter) {
        val today = DateUtils.todayString()
        val newFilter = when (period) {
            PeriodFilter.MONTH -> filterState.value.copy(
                period = period,
                startDate = DateUtils.startOfCurrentMonthString(),
                endDate = today,
            )
            PeriodFilter.WEEK -> filterState.value.copy(
                period = period,
                startDate = DateUtils.startOfCurrentWeekString(),
                endDate = today,
            )
            PeriodFilter.TODAY -> filterState.value.copy(
                period = period,
                startDate = today,
                endDate = today,
            )
            PeriodFilter.ALL -> filterState.value.copy(
                period = period,
                startDate = null,
                endDate = null,
            )
        }
        filterState.value = newFilter
        displayLimit.value = PAGE_SIZE
    }

    fun setStartDate(date: String?) {
        filterState.update { it.copy(startDate = date) }
        displayLimit.value = PAGE_SIZE
    }

    fun setEndDate(date: String?) {
        filterState.update { it.copy(endDate = date) }
        displayLimit.value = PAGE_SIZE
    }

    fun toggleFilterTag(tag: String) {
        filterState.update { state ->
            val next = if (tag in state.requiredTags) state.requiredTags - tag else state.requiredTags + tag
            state.copy(requiredTags = next)
        }
        displayLimit.value = PAGE_SIZE
    }

    fun resetFilters() {
        filterState.value = FilterState()
        displayLimit.value = PAGE_SIZE
    }

    fun loadMoreHistory() {
        displayLimit.update { it + PAGE_SIZE }
    }

    // Tag manager
    fun openTagDialog() {
        isTagDialogOpen.value = true
    }

    fun closeTagDialog() {
        isTagDialogOpen.value = false
    }

    fun addMasterTag(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val added = repository.addMasterTag(trimmed)
            if (!added) {
                emitEvent("同じ名前のタグが既に存在します")
            }
        }
    }

    fun deleteMasterTag(name: String) {
        viewModelScope.launch {
            repository.deleteMasterTag(name)
            formState.update { it.copy(selectedTags = it.selectedTags - name) }
            filterState.update { it.copy(requiredTags = it.requiredTags - name) }
            persistDraft()
        }
    }

    // Backup modal
    fun openBackupModal() {
        viewModelScope.launch {
            val json = buildExportJson(BackupFormat.LEGACY)
            backupModal.value = BackupModalState(
                isOpen = true,
                exportFormat = BackupFormat.LEGACY,
                exportedJson = json,
            )
        }
    }

    fun closeBackupModal() {
        backupModal.value = BackupModalState(isOpen = false)
    }

    fun selectExportFormat(format: BackupFormat) {
        viewModelScope.launch {
            val json = buildExportJson(format)
            backupModal.update { it.copy(exportFormat = format, exportedJson = json) }
        }
    }

    private suspend fun buildExportJson(format: BackupFormat): String {
        val sortedAsc = repository.getAllRecords().sortedBy { it.ts }
        return when (format) {
            BackupFormat.LEGACY -> BackupCodec.exportLegacyJson(sortedAsc)
            BackupFormat.FULL -> BackupCodec.exportFullJson(sortedAsc, repository.getAllMasterTags())
        }
    }

    fun updateImportJson(raw: String) {
        backupModal.update { it.copy(importInputJson = raw, preview = null, parseError = null) }
    }

    fun toggleRestoreTagsFromRecords(enabled: Boolean) {
        backupModal.update { it.copy(restoreTagsFromRecords = enabled) }
    }

    fun analyzeImportJson(rawOverride: String? = null) {
        val raw = rawOverride ?: backupModal.value.importInputJson
        if (rawOverride != null) {
            backupModal.update { it.copy(importInputJson = rawOverride) }
        }
        if (raw.isBlank()) {
            backupModal.update { it.copy(preview = null, parseError = "JSONテキストを入力してください") }
            return
        }
        viewModelScope.launch {
            val existingTs = repository.getAllTimestamps()
            val existingTags = repository.getAllMasterTags().toSet()
            when (val result = BackupCodec.parsePreview(raw, existingTs, existingTags)) {
                is BackupParseResult.Success -> {
                    backupModal.update {
                        it.copy(preview = result.preview, parseError = null)
                    }
                }
                is BackupParseResult.Error -> {
                    backupModal.update {
                        it.copy(preview = null, parseError = result.message)
                    }
                }
            }
        }
    }

    fun executeImportMerge() {
        val modal = backupModal.value
        val preview = modal.preview ?: return
        viewModelScope.launch {
            val res = repository.importMerge(preview, modal.restoreTagsFromRecords)
            backupModal.value = BackupModalState(isOpen = false)
            emitEvent(
                "${res.importedCount}件を統合インポートしました（重複スキップ：${res.skippedDuplicateCount}件 / タグ追加：${res.addedTagsCount}件）",
            )
        }
    }

    fun executeImportOverwrite() {
        val modal = backupModal.value
        val preview = modal.preview ?: return
        viewModelScope.launch {
            val res = repository.importOverwrite(preview, modal.restoreTagsFromRecords)
            backupModal.value = BackupModalState(isOpen = false)
            emitEvent(
                "${res.importedCount}件を上書き復元しました（タグ追加：${res.addedTagsCount}件）",
            )
        }
    }

    fun emitEvent(message: String) {
        _events.tryEmit(message)
    }

    private fun sanitizeUnsignedDigits(raw: String): String =
        raw.filter { it.isDigit() }.take(7)

    private fun sanitizeSignedDigits(raw: String): String {
        val trimmed = raw.trim()
        val negative = trimmed.startsWith("-")
        val digits = trimmed.filter { it.isDigit() }.take(7)
        return if (negative) "-$digits" else digits
    }

    private data class CoreUiBundle(
        val tab: MainTab,
        val model: JugglerModel,
        val form: InputFormState,
        val filter: FilterState,
        val limit: Int,
    )

    private data class DataUiBundle(
        val records: List<PlayRecord>,
        val tags: List<String>,
        val tagOpen: Boolean,
        val backup: BackupModalState,
        val themeMode: AppThemeMode,
    )

    companion object {
        const val PAGE_SIZE = 20

        fun factory(
            repository: JuggrecRepository,
            themePreferences: ThemePreferences,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return JuggrecViewModel(repository, themePreferences) as T
                }
            }
    }
}
