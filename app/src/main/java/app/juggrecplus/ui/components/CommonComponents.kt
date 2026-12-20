package app.juggrecplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.juggrecplus.R
import app.juggrecplus.domain.JugglerModel
import app.juggrecplus.domain.PeriodFilter
import app.juggrecplus.ui.state.FilterState
import app.juggrecplus.ui.theme.JuggrecColors
import app.juggrecplus.ui.theme.TabularNumStyle
import androidx.compose.ui.platform.LocalContext
import app.juggrecplus.ui.util.DateUtils
import app.juggrecplus.ui.util.HapticsHelper

@Composable
fun ModelHeaderBar(
    selectedModel: JugglerModel,
    onModelSelected: (JugglerModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val dropdownCd = stringResource(R.string.cd_model_dropdown)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surface,
        tonalElevation = 0.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(0.85f),
                )

                Box(modifier = Modifier.weight(1.35f)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                HapticsHelper.vibrateOnClick(context)
                                expanded = true
                            }
                            .semantics { contentDescription = dropdownCd }
                            .testTag("model_selector_button"),
                        color = colors.surfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.outlineStrong),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = selectedModel.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 13.sp,
                                    color = if (selectedModel == JugglerModel.ALL) colors.accent else colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(colors.surfaceElevated),
                    ) {
                        JugglerModel.entries.forEach { model ->
                            val isSelected = model == selectedModel
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = model.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (isSelected) colors.accent else colors.textPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                    )
                                },
                                trailingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else null,
                                onClick = {
                                    HapticsHelper.vibrateOnClick(context)
                                    expanded = false
                                    onModelSelected(model)
                                },
                                modifier = Modifier.testTag("model_option_${model.key}"),
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.outlineSubtle, thickness = 1.dp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterPanel(
    filter: FilterState,
    masterTags: List<String>,
    onPeriodSelected: (PeriodFilter) -> Unit,
    onStartDateChange: (String?) -> Unit,
    onEndDateChange: (String?) -> Unit,
    onToggleTag: (String) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    val context = LocalContext.current
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    val hasActiveFilters = filter.period != PeriodFilter.ALL ||
        !filter.startDate.isNullOrBlank() ||
        !filter.endDate.isNullOrBlank() ||
        filter.requiredTags.isNotEmpty()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            // Order: 今月・今週・今日・全期間
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PeriodButton(
                    label = stringResource(R.string.filter_month),
                    selected = filter.period == PeriodFilter.MONTH,
                    onClick = {
                        HapticsHelper.vibrateOnClick(context)
                        onPeriodSelected(PeriodFilter.MONTH)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_period_month"),
                )
                PeriodButton(
                    label = stringResource(R.string.filter_week),
                    selected = filter.period == PeriodFilter.WEEK,
                    onClick = {
                        HapticsHelper.vibrateOnClick(context)
                        onPeriodSelected(PeriodFilter.WEEK)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_period_week"),
                )
                PeriodButton(
                    label = stringResource(R.string.filter_today),
                    selected = filter.period == PeriodFilter.TODAY,
                    onClick = {
                        HapticsHelper.vibrateOnClick(context)
                        onPeriodSelected(PeriodFilter.TODAY)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_period_today"),
                )
                PeriodButton(
                    label = stringResource(R.string.filter_all),
                    selected = filter.period == PeriodFilter.ALL && filter.startDate == null && filter.endDate == null,
                    onClick = {
                        HapticsHelper.vibrateOnClick(context)
                        onPeriodSelected(PeriodFilter.ALL)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_period_all"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DateFilterButton(
                    label = stringResource(R.string.filter_start_date),
                    value = filter.startDate,
                    onClick = {
                        HapticsHelper.vibrateOnClick(context)
                        pickingStart = true
                    },
                    onClear = if (filter.startDate != null) ({
                        HapticsHelper.vibrateOnClick(context)
                        onStartDateChange(null)
                    }) else null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_start_date_button"),
                )
                Text(text = "〜", color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                DateFilterButton(
                    label = stringResource(R.string.filter_end_date),
                    value = filter.endDate,
                    onClick = {
                        HapticsHelper.vibrateOnClick(context)
                        pickingEnd = true
                    },
                    onClear = if (filter.endDate != null) ({
                        HapticsHelper.vibrateOnClick(context)
                        onEndDateChange(null)
                    }) else null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_end_date_button"),
                )
            }

            if (masterTags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.filter_tags_label),
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                    )
                    if (hasActiveFilters) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    HapticsHelper.vibrateOnClick(context)
                                    onReset()
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("filter_reset_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FilterAltOff,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.filter_reset),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = colors.accent,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    masterTags.forEach { tag ->
                        val selected = tag in filter.requiredTags
                        Surface(
                            onClick = {
                                HapticsHelper.vibrateOnClick(context)
                                onToggleTag(tag)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) colors.accentMuted else colors.surfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.accent else colors.outlineSubtle,
                            ),
                            modifier = Modifier
                                .heightIn(min = 32.dp)
                                .testTag("filter_tag_chip_$tag"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        color = if (selected) colors.accent else colors.textSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            } else if (hasActiveFilters) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                HapticsHelper.vibrateOnClick(context)
                                onReset()
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("filter_reset_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterAltOff,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.filter_reset),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colors.accent,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }

    if (pickingStart) {
        DatePickerModal(
            initialDate = filter.startDate,
            onDateSelected = {
                onStartDateChange(it)
                pickingStart = false
            },
            onDismiss = { pickingStart = false },
        )
    }
    if (pickingEnd) {
        DatePickerModal(
            initialDate = filter.endDate,
            onDateSelected = {
                onEndDateChange(it)
                pickingEnd = false
            },
            onDismiss = { pickingEnd = false },
        )
    }
}

@Composable
private fun PeriodButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) colors.accent else colors.surfaceElevated,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.outlineSubtle),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) colors.onAccent else colors.textPrimary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DateFilterButton(
    label: String,
    value: String?,
    onClick: () -> Unit,
    onClear: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, if (value != null) colors.accent.copy(alpha = 0.6f) else colors.outlineSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = if (onClear != null) 4.dp else 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = if (value != null) colors.accent else colors.textMuted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = value ?: label,
                    style = TabularNumStyle.copy(
                        fontSize = 11.5.sp,
                        color = if (value != null) colors.textPrimary else colors.textMuted,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onClear != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onClear),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_clear_date),
                        tint = colors.textSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    initialDate: String?,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JuggrecColors.current
    val initialMillis = remember(initialDate) {
        initialDate?.let(DateUtils::parseDateToMillis) ?: System.currentTimeMillis()
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(containerColor = colors.surfaceElevated),
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        onDateSelected(DateUtils.formatMillisToDate(millis))
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("date_picker_confirm_button"),
            ) {
                Text(stringResource(R.string.action_confirm), color = colors.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = colors.textSecondary)
            }
        },
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = colors.surfaceElevated,
                selectedDayContainerColor = colors.accent,
                selectedDayContentColor = colors.onAccent,
                todayDateBorderColor = colors.accent,
                todayContentColor = colors.accent,
            ),
        )
    }
}

@Composable
fun TagManagerDialog(
    masterTags: List<String>,
    onAddTag: (String) -> Unit,
    onDeleteTag: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JuggrecColors.current
    var newTagName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = stringResource(R.string.tag_dialog_title),
                style = MaterialTheme.typography.headlineSmall.copy(color = colors.textPrimary),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newTagName,
                        onValueChange = { newTagName = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.tag_dialog_hint),
                                color = colors.textMuted,
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tag_new_name_input"),
                    )
                    Button(
                        onClick = {
                            val trimmed = newTagName.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddTag(trimmed)
                                newTagName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tag_add_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_add))
                    }
                }

                if (masterTags.isEmpty()) {
                    Text(
                        text = stringResource(R.string.tag_dialog_empty),
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(masterTags, key = { it }) { tag ->
                            Surface(
                                color = colors.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.outlineSubtle),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = { onDeleteTag(tag) },
                                        modifier = Modifier.testTag("tag_delete_button_$tag"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.action_delete),
                                            tint = colors.loss,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tag_dialog_close_button"),
            ) {
                Text(stringResource(R.string.action_close), color = colors.accent)
            }
        },
    )
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JuggrecColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(color = colors.textPrimary),
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge.copy(color = colors.textSecondary),
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) colors.loss else colors.accent,
                    contentColor = if (isDestructive) androidx.compose.ui.graphics.Color.White else colors.onAccent,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_dialog_ok_button"),
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_dialog_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel), color = colors.textSecondary)
            }
        },
    )
}
