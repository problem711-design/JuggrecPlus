package app.juggrecplus.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.juggrecplus.R
import app.juggrecplus.data.backup.BackupFormat
import app.juggrecplus.ui.state.BackupModalState
import app.juggrecplus.ui.theme.JuggrecColors
import app.juggrecplus.ui.theme.TabularNumStyle
import app.juggrecplus.ui.util.DateUtils

@Suppress("DEPRECATION")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackupDialog(
    state: BackupModalState,
    existingMasterTags: Set<String>,
    onSelectExportFormat: (BackupFormat) -> Unit,
    onImportJsonChange: (String) -> Unit,
    onAnalyzeImport: (String?) -> Unit,
    onToggleRestoreTags: (Boolean) -> Unit,
    onConfirmMerge: () -> Unit,
    onConfirmOverwrite: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JuggrecColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var activeTab by remember { mutableIntStateOf(0) }
    var showOverwriteConfirm by remember { mutableStateOf(false) }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val result = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(state.exportedJson.toByteArray(Charsets.UTF_8))
                } ?: error("OutputStream is null")
            }
            if (result.isSuccess) {
                onShowMessage(context.getString(R.string.msg_backup_saved))
            } else {
                onShowMessage(context.getString(R.string.msg_backup_save_failed))
            }
        }
    }

    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val result = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("InputStream is null")
            }
            result.onSuccess { text ->
                onImportJsonChange(text)
                onAnalyzeImport(text)
            }.onFailure {
                onShowMessage(context.getString(R.string.msg_backup_load_failed))
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.outlineSubtle),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.backup_dialog_title),
                        style = MaterialTheme.typography.headlineSmall.copy(color = colors.textPrimary),
                    )
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("backup_close_button"),
                    ) {
                        Text(stringResource(R.string.action_close), color = colors.textSecondary)
                    }
                }

                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = colors.surface,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                            color = colors.accent,
                        )
                    },
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = {
                            Text(
                                text = stringResource(R.string.backup_tab_export),
                                color = if (activeTab == 0) colors.accent else colors.textSecondary,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        modifier = Modifier.testTag("backup_tab_export"),
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Text(
                                text = stringResource(R.string.backup_tab_import),
                                color = if (activeTab == 1) colors.accent else colors.textSecondary,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        modifier = Modifier.testTag("backup_tab_import"),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (activeTab == 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FormatChoiceChip(
                                title = stringResource(R.string.backup_format_legacy),
                                selected = state.exportFormat == BackupFormat.LEGACY,
                                onClick = { onSelectExportFormat(BackupFormat.LEGACY) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("backup_format_legacy"),
                            )
                            FormatChoiceChip(
                                title = stringResource(R.string.backup_format_full),
                                selected = state.exportFormat == BackupFormat.FULL,
                                onClick = { onSelectExportFormat(BackupFormat.FULL) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("backup_format_full"),
                            )
                        }

                        Text(
                            text = if (state.exportFormat == BackupFormat.LEGACY) {
                                stringResource(R.string.backup_format_legacy_note)
                            } else {
                                stringResource(R.string.backup_format_full_note)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                        )

                        OutlinedTextField(
                            value = state.exportedJson,
                            onValueChange = {},
                            readOnly = true,
                            textStyle = TabularNumStyle.copy(fontSize = 11.sp, color = colors.textPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .testTag("backup_export_json_field"),
                        )

                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(state.exportedJson))
                                onShowMessage(context.getString(R.string.msg_backup_copied))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("backup_copy_button"),
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.backup_copy))
                        }

                        OutlinedButton(
                            onClick = {
                                val prefix = if (state.exportFormat == BackupFormat.LEGACY) "juggrec_legacy" else "juggrec_full"
                                saveFileLauncher.launch("${prefix}_${DateUtils.todayString()}.json")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("backup_save_file_button"),
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.accent)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.backup_save_file), color = colors.accent)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    openFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("backup_load_file_button"),
                            ) {
                                Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.accent)
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.backup_load_file), color = colors.accent)
                            }
                            OutlinedButton(
                                onClick = {
                                    val text = clipboard.getText()?.text.orEmpty()
                                    onImportJsonChange(text)
                                    if (text.isNotBlank()) onAnalyzeImport(text)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("backup_paste_button"),
                            ) {
                                Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.textPrimary)
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.backup_paste), color = colors.textPrimary)
                            }
                        }

                        OutlinedTextField(
                            value = state.importInputJson,
                            onValueChange = onImportJsonChange,
                            placeholder = { Text(stringResource(R.string.backup_json_hint)) },
                            textStyle = TabularNumStyle.copy(fontSize = 11.sp, color = colors.textPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .testTag("backup_import_json_field"),
                        )

                        Button(
                            onClick = { onAnalyzeImport(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.surface,
                                contentColor = colors.accent,
                            ),
                            border = BorderStroke(1.dp, colors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("backup_analyze_button"),
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.backup_analyze))
                        }

                        state.parseError?.let { error ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = colors.lossContainer),
                                border = BorderStroke(1.dp, colors.loss),
                            ) {
                                Text(
                                    text = stringResource(R.string.msg_backup_invalid, error),
                                    style = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        state.preview?.let { preview ->
                            val newTags = preview.tagsToAdd(existingMasterTags, state.restoreTagsFromRecords)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = colors.surface),
                                border = BorderStroke(1.dp, colors.win.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.backup_preview_title),
                                        style = MaterialTheme.typography.titleMedium.copy(color = colors.win),
                                    )
                                    Text(
                                        text = stringResource(R.string.backup_preview_format, preview.format.label),
                                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                                    )
                                    Text(
                                        text = stringResource(R.string.backup_preview_records, preview.records.size),
                                        style = TabularNumStyle.copy(fontSize = 13.sp, color = colors.textPrimary),
                                    )
                                    Text(
                                        text = stringResource(R.string.backup_preview_skipped, preview.skippedCount),
                                        style = TabularNumStyle.copy(
                                            fontSize = 13.sp,
                                            color = if (preview.skippedCount > 0) colors.loss else colors.textSecondary,
                                        ),
                                    )
                                    Text(
                                        text = stringResource(R.string.backup_preview_dups, preview.duplicateCount),
                                        style = TabularNumStyle.copy(fontSize = 13.sp, color = colors.textSecondary),
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.backup_restore_tags_toggle),
                                            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                                            modifier = Modifier.weight(1f),
                                        )
                                        Switch(
                                            checked = state.restoreTagsFromRecords,
                                            onCheckedChange = onToggleRestoreTags,
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = colors.onAccent,
                                                checkedTrackColor = colors.accent,
                                            ),
                                            modifier = Modifier.testTag("backup_restore_tags_switch"),
                                        )
                                    }

                                    Text(
                                        text = stringResource(R.string.backup_preview_new_tags, newTags.size),
                                        style = MaterialTheme.typography.labelLarge.copy(color = colors.accent),
                                    )
                                    if (newTags.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            newTags.forEach { tag ->
                                                Surface(
                                                    color = colors.accentMuted,
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.6f)),
                                                ) {
                                                    Text(
                                                        text = tag,
                                                        style = MaterialTheme.typography.labelMedium.copy(color = colors.accent),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = onConfirmMerge,
                                        enabled = preview.records.isNotEmpty(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.accent,
                                            contentColor = colors.onAccent,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("backup_import_merge_button"),
                                    ) {
                                        Text(stringResource(R.string.backup_import_merge))
                                    }
                                    OutlinedButton(
                                        onClick = { showOverwriteConfirm = true },
                                        enabled = preview.records.isNotEmpty(),
                                        border = BorderStroke(1.dp, colors.loss),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("backup_import_overwrite_button"),
                                    ) {
                                        Text(stringResource(R.string.backup_import_overwrite), color = colors.loss)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOverwriteConfirm && state.preview != null) {
        ConfirmActionDialog(
            title = stringResource(R.string.backup_overwrite_confirm_title),
            message = stringResource(R.string.backup_overwrite_confirm_message, state.preview.records.size),
            confirmText = stringResource(R.string.backup_import_overwrite),
            isDestructive = true,
            onConfirm = {
                showOverwriteConfirm = false
                onConfirmOverwrite()
            },
            onDismiss = { showOverwriteConfirm = false },
        )
    }
}

@Composable
private fun FormatChoiceChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.accentMuted else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.outlineSubtle),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) colors.accent else colors.textSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
            )
        }
    }
}
