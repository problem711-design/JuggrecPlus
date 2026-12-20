package app.juggrecplus.ui.screens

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import app.juggrecplus.R
import app.juggrecplus.domain.DomainCalculator
import app.juggrecplus.domain.FlagType
import app.juggrecplus.domain.InputCalculation
import app.juggrecplus.domain.JugglerModel
import app.juggrecplus.ui.components.ConfirmActionDialog
import app.juggrecplus.ui.components.DatePickerModal
import app.juggrecplus.ui.state.InputFormState
import app.juggrecplus.ui.theme.JuggrecColors
import app.juggrecplus.ui.theme.TabularNumStyle
import app.juggrecplus.ui.util.HapticsHelper
import kotlinx.coroutines.delay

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
    var directInputTarget by remember { mutableStateOf<Pair<FlagType, String>?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedVisibility(visible = form.isEditing) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.alertContainer,
                border = BorderStroke(1.dp, colors.alert),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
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
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.edit_banner_title, form.date),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = colors.alert,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                HapticsHelper.vibrateOnClick(context)
                                onCancelEdit()
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("cancel_edit_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.edit_banner_cancel),
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.textPrimary),
                        )
                    }
                }
            }
        }

        // 1. 基本情報の入力欄（最上部）
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.outlineSubtle),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.section_basic_input),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                HapticsHelper.vibrateOnClick(context)
                                showClearConfirm = true
                            }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("clear_input_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.button_clear_input),
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                        )
                    }
                }

                val dateCd = stringResource(R.string.cd_date_picker)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable {
                            HapticsHelper.vibrateOnClick(context)
                            showDatePicker = true
                        }
                        .semantics { contentDescription = dateCd }
                        .testTag("input_date_button"),
                    color = colors.surfaceElevated,
                    shape = RoundedCornerShape(9.dp),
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
                            text = stringResource(R.string.field_date),
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = form.date,
                                style = TabularNumStyle.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                ),
                            )
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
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

        // 2. 中央：現在の合算と各確率の表示
        ProbabilitySummaryCard(selectedModel = selectedModel, form = form, calc = calc)

        // 3. 各フラグのカウント（詳細モードスイッチ付き）
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.outlineSubtle),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.section_counters),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "BB ${calc.myBB} / RB ${calc.myRB}",
                            style = TabularNumStyle.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary,
                            ),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.switch_detail_mode),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (form.isDetailMode) colors.accent else colors.textSecondary,
                                fontWeight = if (form.isDetailMode) FontWeight.Bold else FontWeight.Medium,
                            ),
                        )
                        Switch(
                            checked = form.isDetailMode,
                            onCheckedChange = {
                                HapticsHelper.vibrateOnClick(context)
                                onToggleDetailMode(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onAccent,
                                checkedTrackColor = colors.accent,
                            ),
                            modifier = Modifier
                                .scale(0.75f)
                                .height(28.dp)
                                .testTag("detail_mode_switch"),
                        )
                    }
                }

                val bbSoloLabel = stringResource(R.string.flag_bb_solo)
                val bbCherryLabel = stringResource(R.string.flag_bb_cherry)
                val bbRareLabel = stringResource(R.string.flag_bb_rare)
                val rbSoloLabel = stringResource(R.string.flag_rb_solo)
                val rbCherryLabel = stringResource(R.string.flag_rb_cherry)
                val grapeLabel = stringResource(R.string.flag_grape)
                val cherrySoloLabel = stringResource(R.string.flag_cherry_solo)

                CounterRow(
                    flag = FlagType.BB_SOLO,
                    label = bbSoloLabel,
                    count = form.bbS,
                    probText = calc.flagProbTexts[FlagType.BB_SOLO] ?: "1/-",
                    accent = colors.bb,
                    containerTint = colors.bbContainer,
                    onAdjust = { delta ->
                        HapticsHelper.vibrateTick(context)
                        onAdjustFlag(FlagType.BB_SOLO, delta)
                    },
                    onDirectEdit = {
                        HapticsHelper.vibrateOnClick(context)
                        directInputTarget = FlagType.BB_SOLO to bbSoloLabel
                    },
                )
                CounterRow(
                    flag = FlagType.BB_CHERRY,
                    label = bbCherryLabel,
                    count = form.bbC,
                    probText = calc.flagProbTexts[FlagType.BB_CHERRY] ?: "1/-",
                    accent = colors.bb,
                    containerTint = colors.bbContainer,
                    onAdjust = { delta ->
                        HapticsHelper.vibrateTick(context)
                        onAdjustFlag(FlagType.BB_CHERRY, delta)
                    },
                    onDirectEdit = {
                        HapticsHelper.vibrateOnClick(context)
                        directInputTarget = FlagType.BB_CHERRY to bbCherryLabel
                    },
                )
                CounterRow(
                    flag = FlagType.BB_RARE,
                    label = bbRareLabel,
                    count = form.bbR,
                    probText = calc.flagProbTexts[FlagType.BB_RARE] ?: "1/-",
                    accent = colors.bb,
                    containerTint = colors.bbContainer,
                    onAdjust = { delta ->
                        HapticsHelper.vibrateTick(context)
                        onAdjustFlag(FlagType.BB_RARE, delta)
                    },
                    onDirectEdit = {
                        HapticsHelper.vibrateOnClick(context)
                        directInputTarget = FlagType.BB_RARE to bbRareLabel
                    },
                )
                HorizontalDivider(color = colors.outlineSubtle)
                CounterRow(
                    flag = FlagType.RB_SOLO,
                    label = rbSoloLabel,
                    count = form.rbS,
                    probText = calc.flagProbTexts[FlagType.RB_SOLO] ?: "1/-",
                    accent = colors.rb,
                    containerTint = colors.rbContainer,
                    onAdjust = { delta ->
                        HapticsHelper.vibrateTick(context)
                        onAdjustFlag(FlagType.RB_SOLO, delta)
                    },
                    onDirectEdit = {
                        HapticsHelper.vibrateOnClick(context)
                        directInputTarget = FlagType.RB_SOLO to rbSoloLabel
                    },
                )
                CounterRow(
                    flag = FlagType.RB_CHERRY,
                    label = rbCherryLabel,
                    count = form.rbC,
                    probText = calc.flagProbTexts[FlagType.RB_CHERRY] ?: "1/-",
                    accent = colors.rb,
                    containerTint = colors.rbContainer,
                    onAdjust = { delta ->
                        HapticsHelper.vibrateTick(context)
                        onAdjustFlag(FlagType.RB_CHERRY, delta)
                    },
                    onDirectEdit = {
                        HapticsHelper.vibrateOnClick(context)
                        directInputTarget = FlagType.RB_CHERRY to rbCherryLabel
                    },
                )

                AnimatedVisibility(visible = form.isDetailMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        HorizontalDivider(color = colors.outlineSubtle)
                        CounterRow(
                            flag = FlagType.GRAPE,
                            label = grapeLabel,
                            count = form.grape,
                            probText = calc.flagProbTexts[FlagType.GRAPE] ?: "1/-",
                            accent = colors.win,
                            containerTint = colors.winContainer,
                            onAdjust = { delta ->
                                HapticsHelper.vibrateTick(context)
                                onAdjustFlag(FlagType.GRAPE, delta)
                            },
                            onDirectEdit = {
                                HapticsHelper.vibrateOnClick(context)
                                directInputTarget = FlagType.GRAPE to grapeLabel
                            },
                        )
                        CounterRow(
                            flag = FlagType.CHERRY_SOLO,
                            label = cherrySoloLabel,
                            count = form.cherry,
                            probText = "合算 ${calc.cherryProbText} / 重複 ${calc.cherryCoincideText}",
                            accent = colors.accent,
                            containerTint = colors.accentMuted,
                            onAdjust = { delta ->
                                HapticsHelper.vibrateTick(context)
                                onAdjustFlag(FlagType.CHERRY_SOLO, delta)
                            },
                            onDirectEdit = {
                                HapticsHelper.vibrateOnClick(context)
                                directInputTarget = FlagType.CHERRY_SOLO to cherrySoloLabel
                            },
                        )
                    }
                }
            }
        }

        // 4. タグの登録と編集
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.outlineSubtle),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalOffer,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.section_tags),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    Surface(
                        onClick = {
                            HapticsHelper.vibrateOnClick(context)
                            onOpenTagManager()
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .testTag("open_tag_manager_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.button_manage_tags),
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
                        val selected = tag in form.selectedTags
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
                                .testTag("form_tag_chip_$tag"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        color = if (selected) colors.accent else colors.textSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary Save Button
        Button(
            onClick = {
                HapticsHelper.vibrateTick(context, 30L)
                onSave()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (form.isEditing) colors.alert else colors.accent,
                contentColor = if (form.isEditing) Color.White else colors.onAccent,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("save_record_button"),
        ) {
            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (form.isEditing) {
                    stringResource(R.string.button_update_record)
                } else {
                    stringResource(R.string.button_save_record)
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
        }

        Spacer(Modifier.height(6.dp))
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

    directInputTarget?.let { (flag, label) ->
        DirectInputDialog(
            label = label,
            initialCount = form.flagCount(flag),
            onConfirm = { count ->
                directInputTarget = null
                onSetFlagCount(flag, count)
            },
            onDismiss = { directInputTarget = null },
        )
    }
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
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (!selectedModel.isSelectableForPlay) {
                Text(
                    text = stringResource(R.string.msg_no_model_calc_hint),
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.alert),
                )
            }

            // Primary emphasis: 自戦データ / 台総合（回数併記）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatsStrip(
                    title = stringResource(R.string.summary_my_stats),
                    gamesText = stringResource(R.string.summary_games_unit, "%,d".format(calc.myG)),
                    combined = calc.myCombinedText,
                    totalCount = calc.myTotalBonus,
                    bb = calc.myBbText,
                    bbCount = calc.myBB,
                    rb = calc.myRbText,
                    rbCount = calc.myRB,
                    highlightColor = colors.win,
                    modifier = Modifier.weight(1f),
                )
                StatsStrip(
                    title = stringResource(R.string.summary_all_stats),
                    gamesText = stringResource(R.string.summary_games_unit, "%,d".format(form.totalG)),
                    combined = calc.allCombinedText,
                    totalCount = calc.allTotalBonus,
                    bb = calc.allBbText,
                    bbCount = calc.allBB,
                    rb = calc.allRbText,
                    rbCount = calc.allRB,
                    highlightColor = colors.alert,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = colors.outlineSubtle)

            if (form.isDetailMode) {
                // 詳細モード：逆算ブドウの代わりにブドウ確率・チェリー確率・チェリー重複率を横並び表示
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CompactMetricItem(
                        label = stringResource(R.string.summary_manual_grape),
                        value = calc.manualGrapeText,
                        valueColor = colors.win,
                        modifier = Modifier.weight(1f),
                    )
                    CompactMetricItem(
                        label = stringResource(R.string.summary_cherry_prob),
                        value = calc.cherryProbText,
                        valueColor = colors.accent,
                        modifier = Modifier.weight(1f),
                    )
                    CompactMetricItem(
                        label = stringResource(R.string.summary_cherry_overlap),
                        value = calc.cherryCoincideText,
                        valueColor = colors.bb,
                        modifier = Modifier.weight(1f),
                    )
                }

                // 機械割・差枚もコンパクトに併記して視認性を維持
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${stringResource(R.string.summary_payout)} ",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                    )
                    Text(
                        text = calc.payoutText,
                        style = TabularNumStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = payoutColor,
                        ),
                    )
                    if (form.diff != 0) {
                        Spacer(Modifier.width(10.dp))
                        val diffColor = if (form.diff > 0) colors.win else colors.loss
                        Text(
                            text = DomainCalculator.formatSignedDiff(form.diff),
                            style = TabularNumStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = diffColor,
                            ),
                        )
                    }
                }
            } else {
                // 通常モード：逆算ブドウ・機械割・差枚を表示
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.summary_reverse_grape),
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                        )
                        Text(
                            text = calc.grapeText,
                            style = TabularNumStyle.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                            ),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.summary_payout),
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                            )
                            Text(
                                text = calc.payoutText,
                                style = TabularNumStyle.copy(
                                    fontSize = 13.sp,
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
                                    fontSize = 12.5.sp,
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
private fun CompactMetricItem(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        modifier = modifier,
        color = colors.surfaceElevated,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = colors.textSecondary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = TabularNumStyle.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StatsStrip(
    title: String,
    gamesText: String,
    combined: String,
    totalCount: Int,
    bb: String,
    bbCount: Int,
    rb: String,
    rbCount: Int,
    highlightColor: Color,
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                )
                Text(
                    text = gamesText,
                    style = TabularNumStyle.copy(
                        fontSize = 10.5.sp,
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
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = highlightColor,
                    ),
                )
                Text(
                    text = "(${totalCount})",
                    style = TabularNumStyle.copy(
                        fontSize = 11.sp,
                        color = colors.textSecondary,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "B $bb ($bbCount)",
                    style = TabularNumStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = colors.bb),
                    maxLines = 1,
                )
                Text(
                    text = "R $rb ($rbCount)",
                    style = TabularNumStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = colors.rb),
                    maxLines = 1,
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
    onDirectEdit: () -> Unit,
) {
    val colors = JuggrecColors.current
    var pulse by remember { mutableStateOf(false) }
    LaunchedEffect(count) {
        if (count > 0) {
            pulse = true
            delay(100)
            pulse = false
        }
    }
    val scale by animateFloatAsState(
        targetValue = if (pulse) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "counter_pop",
    )

    val decCd = stringResource(R.string.cd_decrement, label)
    val incCd = stringResource(R.string.cd_increment, label)
    val editCd = stringResource(R.string.cd_direct_input, label)

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.outlineSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = probText,
                    style = TabularNumStyle.copy(
                        fontSize = 10.5.sp,
                        color = colors.textSecondary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Compact edit icon button (28.dp intentional compact density per user preference)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .clickable(onClick = onDirectEdit)
                    .semantics { contentDescription = editCd }
                    .testTag("counter_edit_${flag.name.lowercase()}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }

            Surface(
                onClick = { onAdjust(-1) },
                enabled = count > 0,
                shape = RoundedCornerShape(8.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, if (count > 0) colors.outlineStrong else colors.outlineSubtle),
                modifier = Modifier
                    .size(40.dp, 38.dp)
                    .semantics { contentDescription = decCd }
                    .testTag("counter_minus_${flag.name.lowercase()}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = null,
                        tint = if (count > 0) colors.textPrimary else colors.textMuted,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Text(
                text = count.toString(),
                style = TabularNumStyle.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(40.dp)
                    .scale(scale),
            )

            Surface(
                onClick = { onAdjust(1) },
                shape = RoundedCornerShape(8.dp),
                color = containerTint,
                border = BorderStroke(1.dp, accent),
                modifier = Modifier
                    .size(46.dp, 38.dp)
                    .semantics { contentDescription = incCd }
                    .testTag("counter_plus_${flag.name.lowercase()}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectInputDialog(
    label: String,
    initialCount: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JuggrecColors.current
    val context = LocalContext.current
    var text by remember(initialCount) {
        mutableStateOf(if (initialCount > 0) initialCount.toString() else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = stringResource(R.string.dialog_direct_input_title, label),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { raw -> text = raw.filter { it.isDigit() }.take(5) },
                placeholder = {
                    Text(
                        text = stringResource(R.string.dialog_direct_input_hint),
                        color = colors.textMuted,
                    )
                },
                singleLine = true,
                textStyle = TabularNumStyle.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.End,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.outlineStrong,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    cursorColor = colors.accent,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("direct_input_field"),
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    HapticsHelper.vibrateOnClick(context)
                    onConfirm(text.toIntOrNull()?.coerceAtLeast(0) ?: 0)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent,
                ),
                modifier = Modifier.testTag("direct_input_confirm_button"),
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    HapticsHelper.vibrateOnClick(context)
                    onDismiss()
                },
                modifier = Modifier.testTag("direct_input_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel), color = colors.textSecondary)
            }
        },
    )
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
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        singleLine = true,
        textStyle = TabularNumStyle.copy(
            fontSize = 14.sp,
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
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    )
}
