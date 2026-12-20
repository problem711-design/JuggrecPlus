package app.juggrecplus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.juggrecplus.R
import app.juggrecplus.domain.DomainCalculator
import app.juggrecplus.domain.JugglerModel
import app.juggrecplus.domain.PeriodFilter
import app.juggrecplus.domain.PeriodSummary
import app.juggrecplus.domain.PlayRecord
import app.juggrecplus.ui.components.ConfirmActionDialog
import app.juggrecplus.ui.components.FilterPanel
import app.juggrecplus.ui.state.FilterState
import app.juggrecplus.ui.state.JuggrecViewModel
import app.juggrecplus.ui.theme.JuggrecColors
import app.juggrecplus.ui.theme.TabularNumStyle
import app.juggrecplus.ui.util.HapticsHelper

private enum class AnalysisDisplayMode {
    COMBINED,
    MANUAL_ONLY,
}

@Composable
fun AnalysisScreen(
    selectedModel: JugglerModel = JugglerModel.ALL,
    filter: FilterState,
    masterTags: List<String>,
    summary: PeriodSummary,
    manualOnlySummary: PeriodSummary = summary,
    filteredRecords: List<PlayRecord>,
    displayLimit: Int,
    onPeriodSelected: (PeriodFilter) -> Unit,
    onStartDateChange: (String?) -> Unit,
    onEndDateChange: (String?) -> Unit,
    onToggleFilterTag: (String) -> Unit,
    onResetFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onEditRecord: (PlayRecord) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<PlayRecord?>(null) }
    var displayMode by remember(selectedModel) { mutableStateOf(AnalysisDisplayMode.COMBINED) }
    val visibleRecords = remember(filteredRecords, displayLimit) {
        filteredRecords.take(displayLimit)
    }

    val isSpecificModel = selectedModel != JugglerModel.ALL
    val activeSummary = if (isSpecificModel && displayMode == AnalysisDisplayMode.MANUAL_ONLY) {
        manualOnlySummary
    } else {
        summary
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "filter_panel") {
            FilterPanel(
                filter = filter,
                masterTags = masterTags,
                onPeriodSelected = onPeriodSelected,
                onStartDateChange = onStartDateChange,
                onEndDateChange = onEndDateChange,
                onToggleTag = onToggleFilterTag,
                onReset = onResetFilters,
            )
        }

        item(key = "summary_card") {
            PeriodSummaryCard(
                isSpecificModel = isSpecificModel,
                displayMode = displayMode,
                onDisplayModeChange = {
                    HapticsHelper.vibrateOnClick(context)
                    displayMode = it
                },
                summary = activeSummary,
            )
        }

        item(key = "history_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 2.dp, end = 2.dp, top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.section_history),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Text(
                    text = stringResource(
                        R.string.history_count,
                        filteredRecords.size,
                        visibleRecords.size,
                    ),
                    style = TabularNumStyle.copy(fontSize = 11.5.sp, color = colors.textSecondary),
                )
            }
        }

        if (filteredRecords.isEmpty()) {
            item(key = "empty_history") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outlineSubtle),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = stringResource(R.string.history_empty_title),
                            style = MaterialTheme.typography.titleSmall.copy(color = colors.textPrimary),
                        )
                        Text(
                            text = stringResource(R.string.history_empty_body),
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                        )
                    }
                }
            }
        } else {
            items(visibleRecords, key = { it.ts }) { record ->
                HistoryRecordCard(
                    record = record,
                    onEdit = {
                        HapticsHelper.vibrateOnClick(context)
                        onEditRecord(record)
                    },
                    onDelete = {
                        HapticsHelper.vibrateOnClick(context)
                        pendingDelete = record
                    },
                )
            }

            if (filteredRecords.size > visibleRecords.size) {
                item(key = "load_more") {
                    OutlinedButton(
                        onClick = {
                            HapticsHelper.vibrateOnClick(context)
                            onLoadMore()
                        },
                        border = BorderStroke(1.dp, colors.accent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 42.dp)
                            .testTag("history_load_more_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.history_load_more, JuggrecViewModel.PAGE_SIZE),
                            color = colors.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        item(key = "bottom_spacer") { Spacer(Modifier.height(6.dp)) }
    }

    pendingDelete?.let { target ->
        ConfirmActionDialog(
            title = stringResource(R.string.delete_dialog_title),
            message = stringResource(
                R.string.delete_dialog_message,
                target.date,
                JugglerModel.displayNameForKey(target.model),
            ),
            confirmText = stringResource(R.string.action_delete),
            isDestructive = true,
            onConfirm = {
                pendingDelete = null
                onDeleteRecord(target.ts)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun PeriodSummaryCard(
    isSpecificModel: Boolean,
    displayMode: AnalysisDisplayMode,
    onDisplayModeChange: (AnalysisDisplayMode) -> Unit,
    summary: PeriodSummary,
) {
    val colors = JuggrecColors.current
    val diffColor = when {
        summary.sumDiff > 0 -> colors.win
        summary.sumDiff < 0 -> colors.loss
        else -> colors.textPrimary
    }
    val payoutColor = when {
        summary.payoutPercent == null -> colors.textPrimary
        summary.payoutPercent >= 100.0 -> colors.win
        else -> colors.loss
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_period_summary),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                )

                // 個別機種選択時のみ「総合算 / 手動のみ」切替を表示（ALL時は従来表示を維持）
                if (isSpecificModel) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ModeChip(
                            label = stringResource(R.string.analysis_mode_combined),
                            selected = displayMode == AnalysisDisplayMode.COMBINED,
                            onClick = { onDisplayModeChange(AnalysisDisplayMode.COMBINED) },
                            modifier = Modifier.testTag("analysis_mode_combined"),
                        )
                        ModeChip(
                            label = stringResource(R.string.analysis_mode_manual_only),
                            selected = displayMode == AnalysisDisplayMode.MANUAL_ONLY,
                            onClick = { onDisplayModeChange(AnalysisDisplayMode.MANUAL_ONLY) },
                            modifier = Modifier.testTag("analysis_mode_manual_only"),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricTile(
                    label = stringResource(R.string.metric_total_diff),
                    value = DomainCalculator.formatSignedDiff(summary.sumDiff),
                    valueColor = diffColor,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = stringResource(R.string.metric_total_payout),
                    value = summary.payoutText,
                    valueColor = payoutColor,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricTile(
                    label = stringResource(R.string.metric_sessions),
                    value = "${summary.count}戦 (${summary.winCount}勝)",
                    valueColor = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = stringResource(R.string.metric_win_rate),
                    value = summary.winRateText,
                    valueColor = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricTile(
                    label = stringResource(R.string.metric_total_g),
                    value = "%,dG".format(summary.sumG),
                    valueColor = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                val grapeLabel = if (!isSpecificModel) {
                    stringResource(R.string.metric_virtual_grape)
                } else if (displayMode == AnalysisDisplayMode.MANUAL_ONLY) {
                    stringResource(R.string.metric_manual_grape)
                } else {
                    stringResource(R.string.metric_combined_grape)
                }
                val grapeValue = if (!isSpecificModel) {
                    summary.virtualGrapeText
                } else if (displayMode == AnalysisDisplayMode.MANUAL_ONLY) {
                    summary.manualGrapeText
                } else {
                    summary.combinedGrapeText
                }
                MetricTile(
                    label = grapeLabel,
                    value = grapeValue,
                    valueColor = colors.accent,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = colors.outlineSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BonusPill(
                    label = stringResource(R.string.metric_combined),
                    count = summary.sumTotalBonus,
                    prob = summary.combinedProbText,
                    color = colors.win,
                    modifier = Modifier.weight(1f),
                )
                BonusPill(
                    label = stringResource(R.string.metric_bb_total),
                    count = summary.sumBb,
                    prob = summary.bbProbText,
                    color = colors.bb,
                    modifier = Modifier.weight(1f),
                )
                BonusPill(
                    label = stringResource(R.string.metric_rb_total),
                    count = summary.sumRb,
                    prob = summary.rbProbText,
                    color = colors.rb,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = stringResource(R.string.section_flag_breakdown),
                style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FlagRow(stringResource(R.string.flag_bb_solo), summary.sumBbS, summary.bbSoloProbText, colors.bb)
                FlagRow(stringResource(R.string.flag_bb_cherry), summary.sumBbC, summary.bbCherryProbText, colors.bb)
                FlagRow(stringResource(R.string.flag_bb_rare), summary.sumBbR, summary.bbRareProbText, colors.bb)
                FlagRow(stringResource(R.string.flag_rb_solo), summary.sumRbS, summary.rbSoloProbText, colors.rb)
                FlagRow(stringResource(R.string.flag_rb_cherry), summary.sumRbC, summary.rbCherryProbText, colors.rb)
            }

            if (isSpecificModel) {
                HorizontalDivider(color = colors.outlineSubtle)
                Text(
                    text = stringResource(R.string.section_manual_breakdown),
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (displayMode == AnalysisDisplayMode.COMBINED) {
                        SimpleStatRow(
                            label = stringResource(R.string.summary_reverse_grape),
                            value = summary.virtualGrapeText,
                            accent = colors.accent,
                        )
                        SimpleStatRow(
                            label = stringResource(R.string.metric_manual_grape),
                            value = if (summary.manualGrapeGames > 0) {
                                "${summary.sumGrape}回  (${summary.manualGrapeText})"
                            } else {
                                "1/-"
                            },
                            accent = colors.win,
                        )
                    }
                    SimpleStatRow(
                        label = stringResource(R.string.metric_cherry_prob),
                        value = if (summary.manualCherryGames > 0) {
                            "総${summary.sumCherryTotal}回  (${summary.cherryProbText})"
                        } else {
                            "1/-"
                        },
                        accent = colors.accent,
                    )
                    SimpleStatRow(
                        label = stringResource(R.string.metric_cherry_overlap),
                        value = if (summary.sumCherryTotal > 0) {
                            "${summary.sumCherryOverlap}/${summary.sumCherryTotal}  (${summary.cherryCoincideText})"
                        } else {
                            "-.-%"
                        },
                        accent = colors.bb,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) colors.accent else colors.surfaceElevated,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.outlineSubtle),
        modifier = modifier.height(32.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) colors.onAccent else colors.textSecondary,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        modifier = modifier,
        color = colors.surfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    color = colors.textSecondary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = TabularNumStyle.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BonusPill(
    label: String,
    count: Int,
    prob: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        modifier = modifier,
        color = colors.surfaceElevated,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, color = color),
                maxLines = 1,
            )
            Text(
                text = prob,
                style = TabularNumStyle.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                ),
                maxLines = 1,
            )
            Text(
                text = "${count}回",
                style = TabularNumStyle.copy(fontSize = 10.5.sp, color = colors.textSecondary),
            )
        }
    }
}

@Composable
private fun FlagRow(
    label: String,
    count: Int,
    prob: String,
    accent: Color,
) {
    val colors = JuggrecColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = accent, fontWeight = FontWeight.Medium),
        )
        Text(
            text = "${count}回  ($prob)",
            style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.textPrimary),
        )
    }
}

@Composable
private fun SimpleStatRow(
    label: String,
    value: String,
    accent: Color,
) {
    val colors = JuggrecColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = accent, fontWeight = FontWeight.Medium),
        )
        Text(
            text = value,
            style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.textPrimary),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryRecordCard(
    record: PlayRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = JuggrecColors.current
    val diffColor = if (record.diff > 0) colors.win else if (record.diff < 0) colors.loss else colors.textPrimary
    val diffBg = if (record.diff > 0) colors.winContainer else if (record.diff < 0) colors.lossContainer else colors.surfaceElevated
    val grapeText = remember(record) {
        if (record.grape > 0 && record.myG > 0) {
            DomainCalculator.formatGrapeDenom(record.myG.toDouble() / record.grape.toDouble())
        } else {
            DomainCalculator.formatGrapeDenom(DomainCalculator.calculateRecordGrapeDenom(record))
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
        modifier = Modifier.testTag("history_card_${record.ts}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = record.date,
                        style = TabularNumStyle.copy(fontSize = 11.sp, color = colors.textSecondary),
                    )
                    Text(
                        text = JugglerModel.displayNameForKey(record.model),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    color = diffBg,
                    shape = RoundedCornerShape(7.dp),
                    border = BorderStroke(1.dp, diffColor.copy(alpha = 0.5f)),
                    modifier = Modifier.padding(end = 4.dp),
                ) {
                    Text(
                        text = DomainCalculator.formatSignedDiff(record.diff),
                        style = TabularNumStyle.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = diffColor,
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "%,dG".format(record.myG),
                        style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.textPrimary, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "B${record.myBB} R${record.myRB}",
                        style = TabularNumStyle.copy(fontSize = 11.5.sp, color = colors.textSecondary),
                    )
                    Text(
                        text = if (record.grape > 0) "🍇 $grapeText(手)" else "🍇 $grapeText",
                        style = TabularNumStyle.copy(
                            fontSize = 11.5.sp,
                            color = if (record.grape > 0) colors.win else colors.accent,
                        ),
                        maxLines = 1,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        onClick = onEdit,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("history_edit_${record.ts}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_edit_record),
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Surface(
                        onClick = onDelete,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("history_delete_${record.ts}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_record),
                                tint = colors.loss,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            if (record.selTags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    record.selTags.forEach { tag ->
                        Surface(
                            color = colors.surfaceElevated,
                            shape = RoundedCornerShape(5.dp),
                            border = BorderStroke(1.dp, colors.outlineSubtle),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = colors.textSecondary,
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
