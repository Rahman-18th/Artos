package com.java.kalkulatorkeuangan.ui.pengeluaran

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.ui.components.ArtosBottomBar
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pengeluaran",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = ArtosColors.TextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(50))
                            .clickable { showMonthPicker = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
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

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ArtosColors.CardSurface)
                        .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Total Pengeluaran $monthLabel",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = ArtosColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyUtils.formatRupiah(analysis.monthlyTotal),
                        fontFamily = RobotoNumbers,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = ArtosColors.DangerRed
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    SixMonthExpenseBarChart(chart = analysis.chart)
                }
            }

            item {
                FinancialInsightsCard(insights = insights)
            }

            item {
                Text(
                    text = "Rincian per Kategori",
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
                            text = "Belum ada pengeluaran bulan ini",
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
private fun FinancialInsightsCard(insights: ArtosModels.FinancialInsights) {
    val trendBadge = when (insights.spendingTrend) {
        "up" -> Triple("↑ Naik ${formatExpensePercentage(abs(insights.spendingChangePercent))}", ArtosColors.SoftRed, ArtosColors.DangerRed)
        "down" -> Triple("↓ Turun ${formatExpensePercentage(abs(insights.spendingChangePercent))}", ArtosColors.SoftGreen, ArtosColors.PrimaryGreen)
        else -> Triple("→ Stabil", ArtosColors.Background, ArtosColors.TextMuted)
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
                text = "Financial Insights",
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
                label = "Rata-rata / Hari",
                value = CurrencyUtils.formatRupiah(insights.dailySpendingAverage),
                modifier = Modifier.weight(1f)
            )
            InsightMetricTile(
                label = "Saving Rate",
                value = String.format(Locale.US, "%.1f%%", insights.savingRatePercent),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightMetricTile(
                label = "Kategori Terbesar",
                value = if (insights.largestExpenseAmount > 0) insights.largestExpenseCategory else "-",
                modifier = Modifier.weight(1f)
            )
            InsightMetricTile(
                label = "Hari Tertinggi",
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
            fontSize = 10.sp,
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
private fun SixMonthExpenseBarChart(chart: ArtosModels.SixMonthChart) {
    val totals = chart.monthlyTotals
    val labels = chart.monthLabels
    if (totals.isEmpty()) return

    val maxVal = max(totals.maxOrNull() ?: 0.0, chart.averageValue).coerceAtLeast(1.0)

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = totals.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.48f).coerceAtMost(32.dp.toPx())
            val chartHeight = size.height - 8.dp.toPx()

            // Average dashed line
            if (chart.averageValue > 0) {
                val avgY = chartHeight - ((chart.averageValue / maxVal).toFloat() * chartHeight)
                drawLine(
                    color = ArtosColors.ProgressOrange,
                    start = Offset(0f, avgY),
                    end = Offset(size.width, avgY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            totals.forEachIndexed { idx, value ->
                val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                val barHeight = (ratio * chartHeight).coerceAtLeast(if (value > 0) 6.dp.toPx() else 3.dp.toPx())
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = chartHeight - barHeight
                val isSelected = idx == count - 1
                drawRoundRect(
                    color = if (isSelected) ArtosColors.PrimaryGreen else ArtosColors.SoftGreen,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEachIndexed { idx, label ->
                Text(
                    text = label,
                    fontFamily = PlusJakartaSans,
                    fontWeight = if (idx == labels.lastIndex) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 10.sp,
                    color = if (idx == labels.lastIndex) ArtosColors.PrimaryGreen else ArtosColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    summary: ArtosModels.CategorySummary,
    monthlyTotal: Long
) {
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
                    .background(ArtosColors.Background),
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
                    text = summary.category,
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
            color = Color.White,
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
                                    .background(if (isSelected) ArtosColors.PrimaryGreen else Color.White)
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
                                    color = if (isSelected) Color.White else ArtosColors.TextPrimary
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
