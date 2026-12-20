package app.juggrecplus.ui.screens

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ImportExport
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.juggrecplus.R
import app.juggrecplus.data.local.AppThemeMode
import app.juggrecplus.domain.ChartPoint
import app.juggrecplus.domain.DomainCalculator
import app.juggrecplus.domain.PeriodFilter
import app.juggrecplus.domain.PeriodSummary
import app.juggrecplus.ui.components.FilterPanel
import app.juggrecplus.ui.state.FilterState
import app.juggrecplus.ui.theme.JuggrecColors
import app.juggrecplus.ui.theme.TabularNumStyle
import app.juggrecplus.ui.util.HapticsHelper
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ChartScreen(
    filter: FilterState,
    masterTags: List<String>,
    summary: PeriodSummary = DomainCalculator.summarize(emptyList()),
    chartPoints: List<ChartPoint>,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onOpenBackup: () -> Unit,
    onPeriodSelected: (PeriodFilter) -> Unit,
    onStartDateChange: (String?) -> Unit,
    onEndDateChange: (String?) -> Unit,
    onToggleFilterTag: (String) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    val context = LocalContext.current
    var selectedIndex by remember(chartPoints) {
        mutableStateOf(if (chartPoints.isNotEmpty()) chartPoints.lastIndex else null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterPanel(
            filter = filter,
            masterTags = masterTags,
            onPeriodSelected = onPeriodSelected,
            onStartDateChange = onStartDateChange,
            onEndDateChange = onEndDateChange,
            onToggleTag = onToggleFilterTag,
            onReset = onResetFilters,
        )

        if (chartPoints.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.outlineSubtle),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ShowChart,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(34.dp),
                    )
                    Text(
                        text = stringResource(R.string.chart_empty_title),
                        style = MaterialTheme.typography.titleSmall.copy(color = colors.textPrimary),
                    )
                    Text(
                        text = stringResource(R.string.chart_empty_body),
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                    )
                }
            }
        } else {
            val peak = remember(chartPoints) { chartPoints.maxOf { it.cumulativeDiff } }
            val trough = remember(chartPoints) { chartPoints.minOf { it.cumulativeDiff } }
            val finalDiff = chartPoints.last().cumulativeDiff
            val payoutColor = when {
                summary.payoutPercent == null -> colors.textPrimary
                summary.payoutPercent >= 100.0 -> colors.win
                else -> colors.loss
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ChartStatTile(
                        label = stringResource(R.string.chart_summary_peak),
                        value = DomainCalculator.formatSignedDiff(peak),
                        color = if (peak > 0) colors.win else colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    ChartStatTile(
                        label = stringResource(R.string.chart_summary_trough),
                        value = DomainCalculator.formatSignedDiff(trough),
                        color = if (trough < 0) colors.loss else colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ChartStatTile(
                        label = stringResource(R.string.chart_summary_final),
                        value = DomainCalculator.formatSignedDiff(finalDiff),
                        color = if (finalDiff > 0) colors.win else if (finalDiff < 0) colors.loss else colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    ChartStatTile(
                        label = stringResource(R.string.summary_payout),
                        value = summary.payoutText,
                        color = payoutColor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chart_payout_tile"),
                    )
                }
            }

                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    shape = RoundedCornerShape(18.dp),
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
                                text = stringResource(R.string.section_chart_title),
                                style = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                            )
                            Text(
                                text = "${chartPoints.size - 1}戦",
                                style = TabularNumStyle.copy(fontSize = 12.sp, color = colors.textSecondary),
                            )
                        }

                        val activePoint = selectedIndex?.let { chartPoints.getOrNull(it) }
                        if (activePoint != null) {
                            Surface(
                                color = colors.surfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.outlineStrong),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (activePoint.isStart) {
                                            Text(
                                                text = stringResource(R.string.chart_tooltip_start),
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = colors.accent,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        } else {
                                            Text(
                                                text = "${activePoint.date}  ${activePoint.modelName}",
                                                style = MaterialTheme.typography.labelLarge.copy(color = colors.textPrimary),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            val sessionColor = when {
                                                activePoint.sessionDiff > 0 -> colors.win
                                                activePoint.sessionDiff < 0 -> colors.loss
                                                else -> colors.textSecondary
                                            }
                                            Text(
                                                text = "当日差枚 ${DomainCalculator.formatSignedDiff(activePoint.sessionDiff)}",
                                                style = TabularNumStyle.copy(fontSize = 12.sp, color = sessionColor),
                                            )
                                        }
                                    }
                                    val cumColor = when {
                                        activePoint.cumulativeDiff > 0 -> colors.win
                                        activePoint.cumulativeDiff < 0 -> colors.loss
                                        else -> colors.textPrimary
                                    }
                                    Text(
                                        text = DomainCalculator.formatSignedDiff(activePoint.cumulativeDiff),
                                        style = TabularNumStyle.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = cumColor,
                                        ),
                                    )
                                }
                            }
                        }

                        CumulativeDiffCanvas(
                            points = chartPoints,
                            selectedIndex = selectedIndex,
                            onSelectIndex = { selectedIndex = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .testTag("cumulative_diff_chart"),
                        )

                        Text(
                            text = stringResource(R.string.chart_hint_touch),
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.textMuted),
                        )
                    }
                }
            }

            // Settings Section: Theme selector (Dark / Light)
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.setting_theme_title),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ThemeOptionButton(
                            label = stringResource(R.string.setting_theme_dark),
                            icon = Icons.Outlined.DarkMode,
                            selected = themeMode == AppThemeMode.DARK,
                            onClick = {
                                HapticsHelper.vibrateOnClick(context)
                                onThemeModeChange(AppThemeMode.DARK)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_option_dark"),
                        )
                        ThemeOptionButton(
                            label = stringResource(R.string.setting_theme_light),
                            icon = Icons.Outlined.LightMode,
                            selected = themeMode == AppThemeMode.LIGHT,
                            onClick = {
                                HapticsHelper.vibrateOnClick(context)
                                onThemeModeChange(AppThemeMode.LIGHT)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_option_light"),
                        )
                    }
                }
            }

            // Backup Button at bottom of Settings & Chart tab
            Button(
                onClick = {
                    HapticsHelper.vibrateOnClick(context)
                    onOpenBackup()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentMuted,
                    contentColor = colors.accent,
                ),
                border = BorderStroke(1.dp, colors.accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .testTag("open_backup_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ImportExport,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.button_backup),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }

            Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun ThemeOptionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.accentMuted else colors.surfaceElevated,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.outlineSubtle),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.accent else colors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (selected) colors.accent else colors.textPrimary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChartStatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    Surface(
        modifier = modifier,
        color = colors.surface,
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
                    color = color,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CumulativeDiffCanvas(
    points: List<ChartPoint>,
    selectedIndex: Int?,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JuggrecColors.current
    val density = LocalDensity.current
    val finalDiff = points.lastOrNull()?.cumulativeDiff ?: 0
    val lineColor = when {
        finalDiff > 0 -> colors.win
        finalDiff < 0 -> colors.loss
        else -> colors.accent
    }
    val gridColor = colors.outlineSubtle
    val zeroLineColor = colors.accent.copy(alpha = 0.6f)
    val surfaceColor = colors.surface
    val accentColor = colors.accent
    val axisTextColor = colors.textSecondary.toArgb()

    val labelTextSizePx = with(density) { 10.5.sp.toPx() }
    val leftPadPx = with(density) { 52.dp.toPx() }
    val rightPadPx = with(density) { 12.dp.toPx() }
    val topPadPx = with(density) { 14.dp.toPx() }
    val bottomPadPx = with(density) { 26.dp.toPx() }

    val labelPaint = remember(labelTextSizePx, axisTextColor) {
        Paint().apply {
            isAntiAlias = true
            color = axisTextColor
            textSize = labelTextSizePx
            textAlign = Paint.Align.RIGHT
        }
    }
    val xLabelPaint = remember(labelTextSizePx, axisTextColor) {
        Paint().apply {
            isAntiAlias = true
            color = axisTextColor
            textSize = labelTextSizePx
            textAlign = Paint.Align.CENTER
        }
    }

    Canvas(
        modifier = modifier
            .pointerInput(points) {
                detectTapGestures { offset ->
                    val chartWidth = (size.width - leftPadPx - rightPadPx).coerceAtLeast(1f)
                    val fraction = ((offset.x - leftPadPx) / chartWidth).coerceIn(0f, 1f)
                    val idx = (fraction * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                    onSelectIndex(idx)
                }
            }
            .pointerInput(points) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val chartWidth = (size.width - leftPadPx - rightPadPx).coerceAtLeast(1f)
                    val fraction = ((change.position.x - leftPadPx) / chartWidth).coerceIn(0f, 1f)
                    val idx = (fraction * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                    onSelectIndex(idx)
                }
            },
    ) {
        if (points.size < 2) return@Canvas
        val plotLeft = leftPadPx
        val plotRight = size.width - rightPadPx
        val plotTop = topPadPx
        val plotBottom = size.height - bottomPadPx
        val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
        val plotHeight = (plotBottom - plotTop).coerceAtLeast(1f)

        val rawMin = min(0, points.minOf { it.cumulativeDiff })
        val rawMax = max(0, points.maxOf { it.cumulativeDiff })
        val span = max(500, rawMax - rawMin)
        val pad = (span * 0.12f).roundToInt()
        val minVal = rawMin - pad
        val maxVal = rawMax + pad
        val valueRange = (maxVal - minVal).coerceAtLeast(1).toFloat()

        fun xAt(index: Int): Float = plotLeft + (index.toFloat() / (points.size - 1).toFloat()) * plotWidth
        fun yAt(value: Int): Float = plotBottom - ((value - minVal).toFloat() / valueRange) * plotHeight

        val steps = 4
        for (i in 0..steps) {
            val value = minVal + ((maxVal - minVal) * (i.toFloat() / steps)).roundToInt()
            val y = yAt(value)
            drawLine(
                color = gridColor,
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = 1.dp.toPx(),
            )
            drawContext.canvas.nativeCanvas.drawText(
                DomainCalculator.formatSignedDiff(value),
                plotLeft - 8.dp.toPx(),
                y + labelTextSizePx * 0.35f,
                labelPaint,
            )
        }

        val zeroY = yAt(0)
        if (zeroY in plotTop..plotBottom) {
            drawLine(
                color = zeroLineColor,
                start = Offset(plotLeft, zeroY),
                end = Offset(plotRight, zeroY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
            )
        }

        val linePath = Path()
        val fillPath = Path()
        val baseY = zeroY.coerceIn(plotTop, plotBottom)

        points.forEachIndexed { idx, pt ->
            val x = xAt(idx)
            val y = yAt(pt.cumulativeDiff)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, baseY)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(xAt(points.lastIndex), baseY)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.28f),
                    lineColor.copy(alpha = 0.02f),
                ),
                startY = plotTop,
                endY = plotBottom,
            ),
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        if (points.size <= 35) {
            points.forEachIndexed { idx, pt ->
                val center = Offset(xAt(idx), yAt(pt.cumulativeDiff))
                val isSelected = idx == selectedIndex
                if (!isSelected) {
                    drawCircle(color = surfaceColor, radius = 3.6.dp.toPx(), center = center)
                    drawCircle(color = lineColor, radius = 2.2.dp.toPx(), center = center)
                }
            }
        }

        selectedIndex?.takeIf { it in points.indices }?.let { idx ->
            val pt = points[idx]
            val sx = xAt(idx)
            val sy = yAt(pt.cumulativeDiff)
            drawLine(
                color = accentColor.copy(alpha = 0.65f),
                start = Offset(sx, plotTop),
                end = Offset(sx, plotBottom),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
            )
            drawCircle(color = accentColor.copy(alpha = 0.25f), radius = 11.dp.toPx(), center = Offset(sx, sy))
            drawCircle(color = surfaceColor, radius = 6.dp.toPx(), center = Offset(sx, sy))
            drawCircle(color = accentColor, radius = 4.2.dp.toPx(), center = Offset(sx, sy))
        }

        val xIndices = buildSet {
            add(0)
            if (points.size > 2) add(points.size / 2)
            add(points.lastIndex)
        }
        xIndices.forEach { idx ->
            val x = xAt(idx)
            val clampedX = when {
                idx == 0 -> x + 12.dp.toPx()
                idx == points.lastIndex && abs(x - plotRight) < 12.dp.toPx() -> plotRight - 14.dp.toPx()
                else -> x
            }
            drawContext.canvas.nativeCanvas.drawText(
                points[idx].label,
                clampedX,
                size.height - 4.dp.toPx(),
                xLabelPaint,
            )
        }
    }
}
