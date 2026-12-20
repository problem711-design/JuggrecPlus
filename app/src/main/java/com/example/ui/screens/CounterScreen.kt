package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DomainCalculator
import com.example.domain.FlagType
import com.example.domain.InputCalculation
import com.example.domain.JugglerModel
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DatePickerModal
import com.example.ui.state.InputFormState
import com.example.ui.theme.JuggrecColors
import com.example.ui.theme.TabularNumStyle
import com.example.ui.util.HapticsHelper
import kotlinx.coroutines.delay

import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CounterScreen(
    selectedModel: JugglerModel,
    form: InputFormState,
    calc: InputCalculation,
    masterTags: List<String>,
    onDateChange: (String) -> Unit,
    onPrevGChange: (String) -> Unit,
    onTotalGChange: (String) -> Unit,
    onPrevBbChange: (String) -> Unit,
    onPrevRbChange: (String) -> Unit,
    onDiffChange: (String) -> Unit,
    onAdjustFlag: (FlagType, Int) -> Unit,
    onSetFlagCount: (FlagType, Int) -> Unit = { _, _ -> },
    onToggleDetailMode: (Boolean) -> Unit = {},
    onToggleTag: (String) -> Unit,
    onOpenTagManager: () -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit,
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var directInputFlag by remember { mutableStateOf<FlagType?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(visible = form.isEditing) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.alertContainer,
                    border = BorderStroke(1.dp, colors.alert),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = colors.alert,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.edit_banner_title, form.date),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = colors.alert,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        TextButton(
                            onClick = {
                                HapticsHelper.vibrateOnClick(context)
                                onCancelEdit()
                            },
                            modifier = Modifier.testTag("cancel_edit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.edit_banner_cancel), color = colors.textPrimary)
                        }
                    }
                }
            }

            // 1. 基本情報の入力欄（最上部）
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(14.dp),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.section_basic_input),
                            style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                        )
                        TextButton(
                            onClick = {
                                HapticsHelper.vibrateOnClick(context)
                                showClearConfirm = true
                            },
                            modifier = Modifier.testTag("clear_input_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.button_clear_input), color = colors.textSecondary)
                        }
                    }

                    val dateCd = stringResource(R.string.cd_date_picker)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                HapticsHelper.vibrateOnClick(context)
                                showDatePicker = true
                            }
                            .semantics { contentDescription = dateCd }
                            .testTag("input_date_button"),
                        color = colors.surfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.outlineStrong),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.field_date),
                                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = form.date,
                                    style = TabularNumStyle.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                    ),
                                )
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NumberInputField(
                            label = stringResource(R.string.field_prev_g),
                            value = form.prevGText,
                            onValueChange = onPrevGChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_prev_g"),
                        )
                        NumberInputField(
                            label = stringResource(R.string.field_total_g),
                            value = form.totalGText,
                            onValueChange = onTotalGChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_total_g"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NumberInputField(
                            label = stringResource(R.string.field_prev_bb),
                            value = form.prevBbText,
                            onValueChange = onPrevBbChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_prev_bb"),
                        )
                        NumberInputField(
                            label = stringResource(R.string.field_prev_rb),
                            value = form.prevRbText,
                            onValueChange = onPrevRbChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_prev_rb"),
                        )
                        NumberInputField(
                            label = stringResource(R.string.field_diff),
                            value = form.diffText,
                            onValueChange = onDiffChange,
                            modifier = Modifier
                                .weight(1.25f)
                                .testTag("input_diff"),
                        )
                    }
                }
            }

            // 2. 中央：現在の合算と各確率の表示（仮想逆算ブドウ確率は小さく表示）
            ProbabilitySummaryCard(selectedModel = selectedModel, form = form, calc = calc)

            // 3. 各フラグのカウント
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.outlineSubtle),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.section_counters),
                            style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.toggle_detail_mode),
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                            )
                            Switch(
                                checked = form.isDetailMode,
                                onCheckedChange = { enabled ->
                                    HapticsHelper.vibrateOnClick(context)
                                    onToggleDetailMode(enabled)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = colors.accent,
                                    checkedTrackColor = colors.accentMuted,
                                ),
                            )
                        }
                    }

                    CounterRow(
                        flag = FlagType.BB_SOLO,
                        label = stringResource(R.string.flag_bb_solo),
                        count = form.bbS,
                        probText = calc.flagProbTexts[FlagType.BB_SOLO] ?: "1/-",
                        accent = colors.bb,
                        containerTint = colors.bbContainer,
                        onAdjust = { delta ->
                            HapticsHelper.vibrateTick(context)
                            onAdjustFlag(FlagType.BB_SOLO, delta)
                        },
                        onDirectInput = {
                            HapticsHelper.vibrateOnClick(context)
                            directInputFlag = FlagType.BB_SOLO
                        },
                    )
                    CounterRow(
                        flag = FlagType.BB_CHERRY,
                        label = stringResource(R.string.flag_bb_cherry),
                        count = form.bbC,
                        probText = calc.flagProbTexts[FlagType.BB_CHERRY] ?: "1/-",
                        accent = colors.bb,
                        containerTint = colors.bbContainer,
                        onAdjust = { delta ->
                            HapticsHelper.vibrateTick(context)
                            onAdjustFlag(FlagType.BB_CHERRY, delta)
                        },
                        onDirectInput = {
                            HapticsHelper.vibrateOnClick(context)
                            directInputFlag = FlagType.BB_CHERRY
                        },
                    )
                    CounterRow(
                        flag = FlagType.BB_RARE,
                        label = stringResource(R.string.flag_bb_rare),
                        count = form.bbR,
                        probText = calc.flagProbTexts[FlagType.BB_RARE] ?: "1/-",
                        accent = colors.bb,
                        containerTint = colors.bbContainer,
                        onAdjust = { delta ->
                            HapticsHelper.vibrateTick(context)
                            onAdjustFlag(FlagType.BB_RARE, delta)
                        },
                        onDirectInput = {
                            HapticsHelper.vibrateOnClick(context)
                            directInputFlag = FlagType.BB_RARE
                        },
                    )
                    HorizontalDivider(color = colors.outlineSubtle)
                    CounterRow(
                        flag = FlagType.RB_SOLO,
                        label = stringResource(R.string.flag_rb_solo),
                        count = form.rbS,
                        probText = calc.flagProbTexts[FlagType.RB_SOLO] ?: "1/-",
                        accent = colors.rb,
                        containerTint = colors.rbContainer,
                        onAdjust = { delta ->
                            HapticsHelper.vibrateTick(context)
                            onAdjustFlag(FlagType.RB_SOLO, delta)
                        },
                        onDirectInput = {
                            HapticsHelper.vibrateOnClick(context)
                            directInputFlag = FlagType.RB_SOLO
                        },
                    )
                    CounterRow(
                        flag = FlagType.RB_CHERRY,
                        label = stringResource(R.string.flag_rb_cherry),
                        count = form.rbC,
                        probText = calc.flagProbTexts[FlagType.RB_CHERRY] ?: "1/-",
                        accent = colors.rb,
                        containerTint = colors.rbContainer,
                        onAdjust = { delta ->
                            HapticsHelper.vibrateTick(context)
                            onAdjustFlag(FlagType.RB_CHERRY, delta)
                        },
                        onDirectInput = {
                            HapticsHelper.vibrateOnClick(context)
                            directInputFlag = FlagType.RB_CHERRY
                        },
                    )

                    if (form.isDetailMode) {
                        HorizontalDivider(color = colors.outlineSubtle)
                        CounterRow(
                            flag = FlagType.GRAPE,
                            label = stringResource(R.string.flag_grape),
                            count = form.grape,
                            probText = calc.flagProbTexts[FlagType.GRAPE] ?: "1/-",
                            accent = colors.win,
                            containerTint = colors.winContainer,
                            onAdjust = { delta ->
                                HapticsHelper.vibrateTick(context)
                                onAdjustFlag(FlagType.GRAPE, delta)
                            },
                            onDirectInput = {
                                HapticsHelper.vibrateOnClick(context)
                                directInputFlag = FlagType.GRAPE
                            },
                        )
                        CounterRow(
                            flag = FlagType.CHERRY_SOLO,
                            label = stringResource(R.string.flag_cherry_solo),
                            count = form.cherry,
                            probText = calc.flagProbTexts[FlagType.CHERRY_SOLO] ?: "1/-",
                            accent = colors.accent,
                            containerTint = colors.accentMuted,
                            onAdjust = { delta ->
                                HapticsHelper.vibrateTick(context)
                                onAdjustFlag(FlagType.CHERRY_SOLO, delta)
                            },
                            onDirectInput = {
                                HapticsHelper.vibrateOnClick(context)
                                directInputFlag = FlagType.CHERRY_SOLO
                            },
                        )
                    }
                }
            }

            // 4. 最後：タグの登録と編集
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.outlineSubtle),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalOffer,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.section_tags),
                                style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                HapticsHelper.vibrateOnClick(context)
                                onOpenTagManager()
                            },
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("open_tag_manager_button"),
                        ) {
                            Text(stringResource(R.string.button_manage_tags), color = colors.accent)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        masterTags.forEach { tag ->
                            val selected = tag in form.selectedTags
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    HapticsHelper.vibrateOnClick(context)
                                    onToggleTag(tag)
                                },
                                label = {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = colors.surfaceElevated,
                                    labelColor = colors.textSecondary,
                                    selectedContainerColor = colors.accentMuted,
                                    selectedLabelColor = colors.accent,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.outlineSubtle,
                                    selectedBorderColor = colors.accent,
                                ),
                                modifier = Modifier.testTag("form_tag_chip_$tag"),
                            )
                        }
                    }
                }
            }

            // Primary Save Button
            Button(
                onClick = {
                    HapticsHelper.vibrateTick(context, 35L)
                    onSave()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (form.isEditing) colors.alert else colors.accent,
                    contentColor = if (form.isEditing) Color.White else colors.onAccent,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_record_button"),
            ) {
                Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (form.isEditing) {
                        stringResource(R.string.button_update_record)
                    } else {
                        stringResource(R.string.button_save_record)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        DatePickerModal(
            initialDate = form.date,
            onDateSelected = {
                onDateChange(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }

    if (showClearConfirm) {
        ConfirmActionDialog(
            title = stringResource(R.string.clear_dialog_title),
            message = stringResource(R.string.clear_dialog_message),
            confirmText = stringResource(R.string.action_reset),
            isDestructive = true,
            onConfirm = {
                showClearConfirm = false
                onClear()
            },
            onDismiss = { showClearConfirm = false },
        )
    }

    directInputFlag?.let { flag ->
        val title = when (flag) {
            FlagType.BB_SOLO -> stringResource(R.string.flag_bb_solo)
            FlagType.BB_CHERRY -> stringResource(R.string.flag_bb_cherry)
            FlagType.BB_RARE -> stringResource(R.string.flag_bb_rare)
            FlagType.RB_SOLO -> stringResource(R.string.flag_rb_solo)
            FlagType.RB_CHERRY -> stringResource(R.string.flag_rb_cherry)
            FlagType.GRAPE -> stringResource(R.string.flag_grape)
            FlagType.CHERRY_SOLO -> stringResource(R.string.flag_cherry_solo)
        }
        DirectInputDialog(
            title = title,
            initialCount = form.flagCount(flag),
            onConfirm = { newCount ->
                onSetFlagCount(flag, newCount)
                directInputFlag = null
            },
            onDismiss = { directInputFlag = null },
        )
    }
}

@Composable
private fun DirectInputDialog(
    title: String,
    initialCount: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JuggrecColors.current
    var textValue by remember { mutableStateOf(initialCount.toString()) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = stringResource(R.string.direct_input_title, title),
                style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary, fontWeight = FontWeight.Bold),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.direct_input_desc),
                    style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                )
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { raw -> textValue = raw.filter { it.isDigit() }.take(5) },
                    singleLine = true,
                    textStyle = TabularNumStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.outlineStrong,
                        cursorColor = colors.accent,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = textValue.toIntOrNull() ?: 0
                    onConfirm(count)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = colors.textSecondary)
            }
        },
    )
}

@Composable
private fun ProbabilitySummaryCard(
    selectedModel: JugglerModel,
    form: InputFormState,
    calc: InputCalculation,
) {
    val colors = JuggrecColors.current
    val payoutColor = when {
        calc.payoutPercent == null -> colors.textPrimary
        calc.payoutPercent >= 100.0 -> colors.win
        else -> colors.loss
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!selectedModel.isSelectableForPlay) {
                Text(
                    text = stringResource(R.string.msg_no_model_calc_hint),
                    style = MaterialTheme.typography.labelMedium.copy(color = colors.alert),
                )
            }

            // Primary emphasis: current combined & bonus probabilities (自戦データ / 台総合)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatsStrip(
                    title = stringResource(R.string.summary_my_stats),
                    gamesText = stringResource(R.string.summary_games_unit, "%,d".format(calc.myG)),
                    combined = calc.myCombinedText,
                    bb = calc.myBbText,
                    rb = calc.myRbText,
                    countBb = calc.myBB,
                    countRb = calc.myRB,
                    highlightColor = colors.win,
                    modifier = Modifier.weight(1f),
                )
                StatsStrip(
                    title = stringResource(R.string.summary_all_stats),
                    gamesText = stringResource(R.string.summary_games_unit, "%,d".format(form.totalG)),
                    combined = calc.allCombinedText,
                    bb = calc.allBbText,
                    rb = calc.allRbText,
                    countBb = form.prevBB + calc.myBB,
                    countRb = form.prevRB + calc.myRB,
                    highlightColor = colors.alert,
                    modifier = Modifier.weight(1f),
                )
            }

            // Compact secondary footer: small reverse grape prob, payout, and diff
            HorizontalDivider(color = colors.outlineSubtle)
            if (form.isDetailMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.label_grape_prob),
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                        )
                        Text(
                            text = if (form.grape > 0) calc.manualGrapeText else calc.grapeText,
                            style = TabularNumStyle.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                            ),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.label_cherry_prob),
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                        )
                        Text(
                            text = calc.cherryProbText,
                            style = TabularNumStyle.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                            ),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.label_cherry_coincide),
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                        )
                        Text(
                            text = calc.cherryCoincideText,
                            style = TabularNumStyle.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                            ),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.summary_reverse_grape),
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                        )
                        Text(
                            text = calc.grapeText,
                            style = TabularNumStyle.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                            ),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.summary_payout),
                                style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                            )
                            Text(
                                text = calc.payoutText,
                                style = TabularNumStyle.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = payoutColor,
                                ),
                            )
                        }
                        if (form.diff != 0) {
                            val diffColor = if (form.diff > 0) colors.win else colors.loss
                            Text(
                                text = DomainCalculator.formatSignedDiff(form.diff),
                                style = TabularNumStyle.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = diffColor,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsStrip(
    title: String,
    gamesText: String,
    combined: String,
    bb: String,
    rb: String,
    countBb: Int,
    countRb: Int,
    highlightColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    val totalCount = countBb + countRb
    Surface(
        modifier = modifier,
        color = colors.surfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                )
                Text(
                    text = gamesText,
                    style = TabularNumStyle.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    ),
                )
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = combined,
                    style = TabularNumStyle.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = highlightColor,
                    ),
                )
                Text(
                    text = "(${totalCount}回)",
                    style = TabularNumStyle.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = highlightColor.copy(alpha = 0.85f),
                    ),
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "B $bb ($countBb)",
                    style = TabularNumStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = colors.bb),
                )
                Text(
                    text = "R $rb ($countRb)",
                    style = TabularNumStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = colors.rb),
                )
            }
        }
    }
}

@Composable
private fun CounterRow(
    flag: FlagType,
    label: String,
    count: Int,
    probText: String,
    accent: Color,
    containerTint: Color,
    onAdjust: (Int) -> Unit,
    onDirectInput: () -> Unit,
) {
    val colors = JuggrecColors.current
    var pulse by remember { mutableStateOf(false) }
    LaunchedEffect(count) {
        if (count > 0) {
            pulse = true
            delay(110)
            pulse = false
        }
    }
    val scale by animateFloatAsState(
        targetValue = if (pulse) 1.16f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "counter_pop",
    )

    val decCd = stringResource(R.string.cd_decrement, label)
    val incCd = stringResource(R.string.cd_increment, label)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = accent,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    IconButton(
                        onClick = onDirectInput,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("counter_direct_input_${flag.name.lowercase()}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.direct_input_title, label),
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = probText,
                    style = TabularNumStyle.copy(
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                    ),
                )
            }

            Surface(
                onClick = { onAdjust(-1) },
                enabled = count > 0,
                shape = RoundedCornerShape(10.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, if (count > 0) colors.outlineStrong else colors.outlineSubtle),
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = decCd }
                    .testTag("counter_minus_${flag.name.lowercase()}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = null,
                        tint = if (count > 0) colors.textPrimary else colors.textMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Text(
                text = count.toString(),
                style = TabularNumStyle.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(44.dp)
                    .scale(scale),
            )

            Surface(
                onClick = { onAdjust(1) },
                shape = RoundedCornerShape(10.dp),
                color = containerTint,
                border = BorderStroke(1.dp, accent),
                modifier = Modifier
                    .size(54.dp, 48.dp)
                    .semantics { contentDescription = incCd }
                    .testTag("counter_plus_${flag.name.lowercase()}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        singleLine = true,
        textStyle = TabularNumStyle.copy(
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.outlineStrong,
            focusedLabelColor = colors.accent,
            unfocusedLabelColor = colors.textSecondary,
            focusedContainerColor = colors.surfaceElevated,
            unfocusedContainerColor = colors.surfaceElevated,
            cursorColor = colors.accent,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    )
}
