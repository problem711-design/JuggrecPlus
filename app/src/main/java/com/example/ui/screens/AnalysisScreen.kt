package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DomainCalculator
import com.example.domain.JugglerModel
import com.example.domain.PeriodFilter
import com.example.domain.PeriodSummary
import com.example.domain.PlayRecord
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.FilterPanel
import com.example.ui.state.FilterState
import com.example.ui.state.JuggrecViewModel
import com.example.ui.theme.JuggrecColors
import com.example.ui.theme.TabularNumStyle

@Composable
fun AnalysisScreen(
    filter: FilterState,
    masterTags: List<String>,
    summary: PeriodSummary,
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
    var pendingDelete by remember { mutableStateOf<PlayRecord?>(null) }
    val visibleRecords = remember(filteredRecords, displayLimit) {
        filteredRecords.take(displayLimit)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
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
                PeriodSummaryCard(summary = summary)
            }

            item(key = "history_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.section_history),
                            style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.history_count,
                            filteredRecords.size,
                            visibleRecords.size,
                        ),
                        style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.textSecondary),
                    )
                }
            }

            if (filteredRecords.isEmpty()) {
                item(key = "empty_history") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.outlineSubtle),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = stringResource(R.string.history_empty_title),
                                style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                            )
                            Text(
                                text = stringResource(R.string.history_empty_body),
                                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                            )
                        }
                    }
                }
            } else {
                items(visibleRecords, key = { it.ts }) { record ->
                    HistoryRecordCard(
                        record = record,
                        onEdit = { onEditRecord(record) },
                        onDelete = { pendingDelete = record },
                    )
                }

                if (filteredRecords.size > visibleRecords.size) {
                    item(key = "load_more") {
                        OutlinedButton(
                            onClick = onLoadMore,
                            border = BorderStroke(1.dp, colors.accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("history_load_more_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.history_load_more, JuggrecViewModel.PAGE_SIZE),
                                color = colors.accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") { Spacer(Modifier.height(12.dp)) }
        }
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
private fun PeriodSummaryCard(summary: PeriodSummary) {
    val colors = JuggrecColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var showManualOnly by remember { mutableStateOf(false) }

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
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_period_summary),
                    style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.FilterChip(
                        selected = !showManualOnly,
                        onClick = {
                            com.example.ui.util.HapticsHelper.vibrateOnClick(context)
                            showManualOnly = false
                        },
                        label = { Text("総合算", fontSize = 11.sp) },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentMuted,
                            selectedLabelColor = colors.accent,
                        ),
                        modifier = Modifier.height(32.dp),
                    )
                    androidx.compose.material3.FilterChip(
                        selected = showManualOnly,
                        onClick = {
                            com.example.ui.util.HapticsHelper.vibrateOnClick(context)
                            showManualOnly = true
                        },
                        label = { Text("手動のみ", fontSize = 11.sp) },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentMuted,
                            selectedLabelColor = colors.accent,
                        ),
                        modifier = Modifier.height(32.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricTile(
                    label = stringResource(R.string.metric_total_g),
                    value = "%,dG".format(summary.sumG),
                    valueColor = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = if (showManualOnly) "手動ブドウ" else stringResource(R.string.metric_virtual_grape),
                    value = if (showManualOnly) summary.manualGrapeText else summary.virtualGrapeText,
                    valueColor = colors.accent,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = colors.outlineSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FlagRow(stringResource(R.string.flag_bb_solo), summary.sumBbS, summary.bbSoloProbText, colors.bb)
                FlagRow(stringResource(R.string.flag_bb_cherry), summary.sumBbC, summary.bbCherryProbText, colors.bb)
                FlagRow(stringResource(R.string.flag_bb_rare), summary.sumBbR, summary.bbRareProbText, colors.bb)
                FlagRow(stringResource(R.string.flag_rb_solo), summary.sumRbS, summary.rbSoloProbText, colors.rb)
                FlagRow(stringResource(R.string.flag_rb_cherry), summary.sumRbC, summary.rbCherryProbText, colors.rb)
                HorizontalDivider(color = colors.outlineSubtle, modifier = Modifier.padding(vertical = 2.dp))
                FlagRow("逆算ブドウ", null, summary.virtualGrapeText, colors.accent)
                FlagRow("手動ブドウ", summary.sumGrape, summary.manualGrapeText, colors.accent)
                FlagRow("チェリー確率", summary.sumCherryTotal, summary.cherryProbText, colors.textPrimary)
                FlagRow("チェリー重複率", null, summary.cherryCoincideText, colors.textPrimary)
            }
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
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = TabularNumStyle.copy(
                    fontSize = 17.sp,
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
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = color),
                maxLines = 1,
            )
            Text(
                text = prob,
                style = TabularNumStyle.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                ),
                maxLines = 1,
            )
            Text(
                text = "${count}回",
                style = TabularNumStyle.copy(fontSize = 11.sp, color = colors.textSecondary),
            )
        }
    }
}

@Composable
private fun FlagRow(
    label: String,
    count: Int?,
    prob: String,
    accent: Color,
) {
    val colors = JuggrecColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = accent, fontWeight = FontWeight.Medium),
        )
        Text(
            text = if (count != null) "${count}回  ($prob)" else prob,
            style = TabularNumStyle.copy(fontSize = 13.sp, color = colors.textPrimary),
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
        DomainCalculator.formatGrapeDenom(DomainCalculator.calculateRecordGrapeDenom(record))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
        modifier = Modifier.testTag("history_card_${record.ts}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = record.date,
                            style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.textSecondary),
                        )
                        Text(
                            text = JugglerModel.displayNameForKey(record.model),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    color = diffBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, diffColor.copy(alpha = 0.5f)),
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Text(
                        text = DomainCalculator.formatSignedDiff(record.diff),
                        style = TabularNumStyle.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = diffColor,
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "%,dG".format(record.myG),
                        style = TabularNumStyle.copy(fontSize = 13.sp, color = colors.textPrimary, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "B${record.myBB} R${record.myRB}",
                        style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.textSecondary),
                    )
                    Text(
                        text = "🍇 $grapeText",
                        style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.accent),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("history_edit_${record.ts}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit_record),
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("history_delete_${record.ts}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_record),
                            tint = colors.loss,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            if (record.selTags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    record.selTags.forEach { tag ->
                        Surface(
                            color = colors.surfaceElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, colors.outlineSubtle),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
