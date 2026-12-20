package com.java.kalkulatorkeuangan.ui.pengeluaran

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.java.kalkulatorkeuangan.R
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.ui.components.ArtosBottomBar
import com.java.kalkulatorkeuangan.ui.components.ArtosEntrance
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
import com.java.kalkulatorkeuangan.ui.components.artosScaleClick
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round

@Composable
fun PengeluaranScreen(
    selectedMonth1Based: Int,
    selectedYear: Int,
    monthLabel: String,
    analysis: ArtosModels.ExpenseAnalysis,
    insights: ArtosModels.FinancialInsights,
    onSelectMonthYear: (month1Based: Int, year: Int) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateBudget: () -> Unit,
    onNavigateRiwayat: () -> Unit,
    onAddTransaction: () -> Unit
) {
    val s = artosStrings
    var showMonthPicker by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ArtosColors.Background,
        bottomBar = {
            ArtosBottomBar(
                activeTab = ArtosTab.PENGELUARAN,
                onSelectHome = onNavigateHome,
                onSelectPengeluaran = {},
                onSelectBudget = onNavigateBudget,
                onSelectRiwayat = onNavigateRiwayat,
                onAddClick = onAddTransaction
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ArtosEntrance(delayMillis = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.expenseTitle,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = ArtosColors.TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .artosScaleClick { showMonthPicker = true }
                                .clip(RoundedCornerShape(50))
                                .background(ArtosColors.CardSurface)
                                .border(1.dp, ArtosColors.Border, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_calendar_input),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(ArtosColors.PrimaryGreen),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$monthLabel ▾",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = ArtosColors.PrimaryGreen
                            )
                        }
                    }
                }
            }

            item {
                ArtosEntrance(delayMillis = 50) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "${s.totalExpensePrefix} $monthLabel",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = ArtosColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AnimatedContent(
                            targetState = analysis.monthlyTotal,
                            label = "monthlyTotalAnim"
                        ) { totalVal ->
                            Text(
                                text = CurrencyUtils.formatRupiah(totalVal),
                                fontFamily = RobotoNumbers,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = ArtosColors.DangerRed
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        SixMonthExpenseLineChart(chart = analysis.chart)
                    }
                }
            }

            item {
                ArtosEntrance(delayMillis = 100) {
                    FinancialInsightsCard(insights = insights)
                }
            }

            item {
                Text(
                    text = s.categoryBreakdownTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ArtosColors.TextPrimary
                )
            }

            if (analysis.categories.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                            .padding(vertical = 28.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = s.noExpenseThisMonth,
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp,
                            color = ArtosColors.TextMuted
                        )
                    }
                }
            } else {
                items(analysis.categories) { item ->
                    CategoryBreakdownRow(
                        summary = item,
                        monthlyTotal = analysis.monthlyTotal
                    )
                }
            }
        }
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initialMonth1Based = selectedMonth1Based,
            initialYear = selectedYear,
            onDismiss = { showMonthPicker = false },
            onSelect = { m, y ->
                showMonthPicker = false
                onSelectMonthYear(m, y)
            }
        )
    }
}

@Composable
private fun SixMonthExpenseLineChart(chart: ArtosModels.SixMonthChart) {
    val s = artosStrings
    val totals = chart.monthlyTotals
    val labels = chart.monthLabels
    if (totals.isEmpty()) return

    // Hoist Composable theme colors BEFORE entering non-composable Canvas DrawScope
    val lineColor = ArtosColors.PrimaryGreen
    val avgColor = ArtosColors.ProgressOrange
    val gridColor = ArtosColors.Border
    val dotCenterColor = ArtosColors.CardSurface

    val drawProgress = remember { Animatable(0f) }
    LaunchedEffect(totals, labels) {
        drawProgress.snapTo(0f)
        drawProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    val maxVal = max(totals.maxOrNull() ?: 0.0, chart.averageValue).coerceAtLeast(1.0)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Legend row so the chart is crystal-clear
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(lineColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = s.expense,
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    color = ArtosColors.TextMuted
                )
            }
            if (chart.averageValue > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(2.dp)
                            .background(avgColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${s.avgLineLabel}: ${CurrencyUtils.formatRupiah(chart.averageValue.toLong())}",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = avgColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val count = totals.size
            val slotWidth = size.width / count
            val topPad = 14.dp.toPx()
            val bottomPad = 10.dp.toPx()
            val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // 3 subtle horizontal grid lines
            for (step in 0..2) {
                val gy = topPad + (usableHeight * step / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, gy),
                    end = Offset(size.width, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Average dashed horizontal line
            if (chart.averageValue > 0) {
                val avgRatio = (chart.averageValue / maxVal).toFloat().coerceIn(0f, 1f)
                val avgY = topPad + usableHeight * (1f - avgRatio)
                drawLine(
                    color = avgColor,
                    start = Offset(0f, avgY),
                    end = Offset(size.width, avgY),
                    strokeWidth = 1.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            val points = totals.mapIndexed { idx, value ->
                val x = idx * slotWidth + slotWidth / 2f
                val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                val y = topPad + usableHeight * (1f - ratio)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val strokePath = Path().apply {
                    moveTo(points[0].x, points[0].y)
                    for (i in 0 until points.lastIndex) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(points.last().x, topPad + usableHeight)
                    lineTo(points.first().x, topPad + usableHeight)
                    close()
                }

                clipRect(right = size.width * drawProgress.value) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.30f),
                                lineColor.copy(alpha = 0.03f)
                            ),
                            startY = topPad,
                            endY = topPad + usableHeight
                        )
                    )

                    drawPath(
                        path = strokePath,
                        color = lineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // Data point circles appear progressively as the line reaches them
            points.forEachIndexed { idx, pt ->
                val pointThreshold = if (points.size > 1) idx.toFloat() / points.lastIndex else 0f
                if (drawProgress.value >= pointThreshold * 0.85f) {
                    val isSelected = idx == points.lastIndex
                    if (isSelected) {
                        drawCircle(
                            color = lineColor.copy(alpha = 0.24f),
                            radius = 10.dp.toPx(),
                            center = pt
                        )
                    }
                    drawCircle(
                        color = lineColor,
                        radius = if (isSelected) 5.5.dp.toPx() else 4.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = dotCenterColor,
                        radius = if (isSelected) 2.5.dp.toPx() else 1.8.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Month labels + compact amount right below each point
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEachIndexed { idx, label ->
                val isSelected = idx == labels.lastIndex
                val amountVal = totals.getOrNull(idx)?.toLong() ?: 0L
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        fontFamily = PlusJakartaSans,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = if (isSelected) ArtosColors.PrimaryGreen else ArtosColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = formatCompactRupiah(amountVal),
                        fontFamily = RobotoNumbers,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp,
                        color = if (isSelected) ArtosColors.TextPrimary else ArtosColors.TextMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun formatCompactRupiah(amount: Long): String {
    val absVal = abs(amount)
    return when {
        absVal >= 1_000_000_000L -> String.format(Locale.US, "%.1fM", absVal / 1_000_000_000.0)
        absVal >= 1_000_000L -> String.format(Locale.US, "%.1fjt", absVal / 1_000_000.0)
        absVal >= 1_000L -> "${absVal / 1_000L}rb"
        else -> absVal.toString()
    }
}

@Composable
private fun FinancialInsightsCard(insights: ArtosModels.FinancialInsights) {
    val s = artosStrings
    val trendBadge = when (insights.spendingTrend) {
        "up" -> Triple("↑ ${s.trendUp} ${formatExpensePercentage(abs(insights.spendingChangePercent))}", ArtosColors.SoftRed, ArtosColors.DangerRed)
        "down" -> Triple("↓ ${s.trendDown} ${formatExpensePercentage(abs(insights.spendingChangePercent))}", ArtosColors.SoftGreen, ArtosColors.PrimaryGreen)
        else -> Triple("→ ${s.trendStable}", ArtosColors.Background, ArtosColors.TextMuted)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = s.financialInsightsTitle,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ArtosColors.TextPrimary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(trendBadge.second)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = trendBadge.first,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = trendBadge.third
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightMetricTile(
                label = s.dailyAverage,
                value = CurrencyUtils.formatRupiah(insights.dailySpendingAverage),
                modifier = Modifier.weight(1f)
            )
            InsightMetricTile(
                label = s.savingRate,
                value = String.format(Locale.US, "%.1f%%", insights.savingRatePercent),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightMetricTile(
                label = s.topCategory,
                value = if (insights.largestExpenseAmount > 0) s.translateCategory(insights.largestExpenseCategory) else "-",
                modifier = Modifier.weight(1f)
            )
            InsightMetricTile(
                label = s.peakSpendingDay,
                value = if (insights.highestSpendingAmount > 0) insights.highestSpendingDate else "-",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun InsightMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ArtosColors.Background)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = ArtosColors.TextMuted
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = RobotoNumbers,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = ArtosColors.TextPrimary
        )
    }
}

@Composable
private fun CategoryBreakdownRow(
    summary: ArtosModels.CategorySummary,
    monthlyTotal: Long
) {
    val s = artosStrings
    val percentage = if (monthlyTotal > 0) (summary.total.toDouble() / monthlyTotal) * 100.0 else 0.0
    val iconRes = CategoryUtils.getTransactionIconRes(summary.category, CategoryUtils.TYPE_PENGELUARAN)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ArtosColors.IconBoxSurface)
                    .border(1.dp, ArtosColors.Border, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = summary.category,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.translateCategory(summary.category),
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = ArtosColors.TextPrimary
                )
                Text(
                    text = formatExpensePercentage(percentage),
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    color = ArtosColors.TextMuted
                )
            }
            Text(
                text = "- ${CurrencyUtils.formatRupiah(summary.total)}",
                fontFamily = RobotoNumbers,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = ArtosColors.DangerRed
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { (percentage / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = ArtosColors.PrimaryGreen,
            trackColor = ArtosColors.ProgressTrack,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun MonthYearPickerDialog(
    initialMonth1Based: Int,
    initialYear: Int,
    onDismiss: () -> Unit,
    onSelect: (Int, Int) -> Unit
) {
    var tempYear by remember { mutableIntStateOf(initialYear) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArtosColors.CardSurface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(8.dp))
                            .clickable { tempYear-- },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("<", fontWeight = FontWeight.Bold, color = ArtosColors.TextPrimary)
                    }
                    Text(
                        text = tempYear.toString(),
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ArtosColors.PrimaryGreen
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(8.dp))
                            .clickable { tempYear++ },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(">", fontWeight = FontWeight.Bold, color = ArtosColors.TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until 3) {
                            val monthIdx0 = row * 3 + col
                            val month1 = monthIdx0 + 1
                            val isSelected = month1 == initialMonth1Based && tempYear == initialYear
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                    .border(
                                        1.dp,
                                        if (isSelected) ArtosColors.PrimaryGreen else ArtosColors.Border,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onSelect(month1, tempYear) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = DateUtils.getShortMonthName(monthIdx0),
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (isSelected) ArtosColors.OnPrimary else ArtosColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatExpensePercentage(percentage: Double): String {
    if (percentage <= 0.0) return "0%"
    val rounded = round(percentage).toLong()
    if (percentage >= 1.0 && abs(percentage - rounded) < 0.05) {
        return "$rounded%"
    }
    return String.format(Locale.US, "%.1f%%", percentage)
}
