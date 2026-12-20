package app.juggrecplus.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.juggrecplus.R
import app.juggrecplus.ui.components.BackupDialog
import app.juggrecplus.ui.components.ConfirmActionDialog
import app.juggrecplus.ui.components.ModelHeaderBar
import app.juggrecplus.ui.components.TagManagerDialog
import app.juggrecplus.ui.screens.AnalysisScreen
import app.juggrecplus.ui.screens.ChartScreen
import app.juggrecplus.ui.screens.CounterScreen
import app.juggrecplus.ui.state.JuggrecViewModel
import app.juggrecplus.ui.state.MainTab
import app.juggrecplus.ui.theme.JuggrecColors
import app.juggrecplus.ui.util.HapticsHelper

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val Destinations = listOf(
    NavDestination(
        tab = MainTab.COUNTER,
        labelRes = R.string.nav_counter,
        selectedIcon = Icons.Filled.TouchApp,
        unselectedIcon = Icons.Outlined.TouchApp,
        testTag = "nav_tab_counter",
    ),
    NavDestination(
        tab = MainTab.ANALYSIS,
        labelRes = R.string.nav_analysis,
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_tab_analysis",
    ),
    NavDestination(
        tab = MainTab.CHART,
        labelRes = R.string.nav_chart,
        selectedIcon = Icons.AutoMirrored.Filled.ShowChart,
        unselectedIcon = Icons.AutoMirrored.Outlined.ShowChart,
        testTag = "nav_tab_chart",
    ),
)

@Composable
fun JuggrecApp(
    viewModel: JuggrecViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = JuggrecColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler {
        if (state.currentTab != MainTab.COUNTER) {
            viewModel.selectTab(MainTab.COUNTER)
        } else {
            showExitConfirm = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.bg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = colors.surface,
                        tonalElevation = 0.dp,
                    ) {
                        Destinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    HapticsHelper.vibrateOnClick(context)
                                    viewModel.selectTab(dest.tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.accent,
                                    selectedTextColor = colors.accent,
                                    indicatorColor = colors.accentMuted,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = colors.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Destinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    HapticsHelper.vibrateOnClick(context)
                                    viewModel.selectTab(dest.tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.accent,
                                    selectedTextColor = colors.accent,
                                    indicatorColor = colors.accentMuted,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    ModelHeaderBar(
                        selectedModel = state.selectedModel,
                        onModelSelected = viewModel::selectModel,
                    )

                    AnimatedContent(
                        targetState = state.currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content",
                        modifier = Modifier.weight(1f),
                    ) { tab ->
                        when (tab) {
                            MainTab.COUNTER -> CounterScreen(
                                selectedModel = state.selectedModel,
                                form = state.form,
                                calc = state.inputCalc,
                                masterTags = state.masterTags,
                                onDateChange = viewModel::updateDate,
                                onPrevGChange = viewModel::updatePrevG,
                                onTotalGChange = viewModel::updateTotalG,
                                onPrevBbChange = viewModel::updatePrevBb,
                                onPrevRbChange = viewModel::updatePrevRb,
                                onDiffChange = viewModel::updateDiff,
                                onAdjustFlag = viewModel::adjustFlag,
                                onSetFlagCount = viewModel::setFlagCount,
                                onToggleDetailMode = viewModel::toggleDetailMode,
                                onToggleTag = viewModel::toggleFormTag,
                                onOpenTagManager = viewModel::openTagDialog,
                                onSave = viewModel::saveRecord,
                                onClear = viewModel::clearForm,
                                onCancelEdit = viewModel::cancelEditing,
                            )

                            MainTab.ANALYSIS -> AnalysisScreen(
                                selectedModel = state.selectedModel,
                                filter = state.filter,
                                masterTags = state.masterTags,
                                summary = state.periodSummary,
                                manualOnlySummary = state.manualOnlySummary,
                                filteredRecords = state.filteredRecords,
                                displayLimit = state.displayLimit,
                                onPeriodSelected = viewModel::setPeriodFilter,
                                onStartDateChange = viewModel::setStartDate,
                                onEndDateChange = viewModel::setEndDate,
                                onToggleFilterTag = viewModel::toggleFilterTag,
                                onResetFilters = viewModel::resetFilters,
                                onLoadMore = viewModel::loadMoreHistory,
                                onEditRecord = viewModel::startEditing,
                                onDeleteRecord = viewModel::deleteRecord,
                            )

                            MainTab.CHART -> ChartScreen(
                                filter = state.filter,
                                masterTags = state.masterTags,
                                summary = state.periodSummary,
                                chartPoints = state.chartPoints,
                                themeMode = state.themeMode,
                                onThemeModeChange = viewModel::setThemeMode,
                                onOpenBackup = viewModel::openBackupModal,
                                onPeriodSelected = viewModel::setPeriodFilter,
                                onStartDateChange = viewModel::setStartDate,
                                onEndDateChange = viewModel::setEndDate,
                                onToggleFilterTag = viewModel::toggleFilterTag,
                                onResetFilters = viewModel::resetFilters,
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isTagDialogOpen) {
        TagManagerDialog(
            masterTags = state.masterTags,
            onAddTag = viewModel::addMasterTag,
            onDeleteTag = viewModel::deleteMasterTag,
            onDismiss = viewModel::closeTagDialog,
        )
    }

    if (state.backupModal.isOpen) {
        BackupDialog(
            state = state.backupModal,
            existingMasterTags = state.masterTags.toSet(),
            onSelectExportFormat = viewModel::selectExportFormat,
            onImportJsonChange = viewModel::updateImportJson,
            onAnalyzeImport = viewModel::analyzeImportJson,
            onToggleRestoreTags = viewModel::toggleRestoreTagsFromRecords,
            onConfirmMerge = viewModel::executeImportMerge,
            onConfirmOverwrite = viewModel::executeImportOverwrite,
            onShowMessage = viewModel::emitEvent,
            onDismiss = viewModel::closeBackupModal,
        )
    }

    if (showExitConfirm) {
        ConfirmActionDialog(
            title = stringResource(R.string.exit_dialog_title),
            message = stringResource(R.string.exit_dialog_message),
            confirmText = stringResource(R.string.action_exit),
            onConfirm = {
                showExitConfirm = false
                (context as? Activity)?.finish()
            },
            onDismiss = { showExitConfirm = false },
        )
    }
}
