package com.java.kalkulatorkeuangan.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.R
import com.java.kalkulatorkeuangan.Transaction
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.ui.components.ArtosBottomBar
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils

data class HomeUiState(
    val username: String,
    val monthYearLabel: String,
    val fullDateLabel: String,
    val summary: ArtosModels.DashboardSummary,
    val wallets: List<ArtosModels.Wallet>,
    val goals: List<ArtosModels.SavingGoal>,
    val activeRecurringCount: Int
)

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigatePengeluaran: () -> Unit,
    onNavigateBudget: () -> Unit,
    onNavigateRiwayat: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenRecurring: () -> Unit,
    onAddTransaction: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ArtosColors.Background,
        bottomBar = {
            ArtosBottomBar(
                activeTab = ArtosTab.HOME,
                onSelectHome = {},
                onSelectPengeluaran = onNavigatePengeluaran,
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
                HomeHeader(
                    username = uiState.username,
                    onLogoutClick = { showLogoutDialog = true }
                )
            }

            item {
                BalanceHeroCard(
                    summary = uiState.summary,
                    monthYearLabel = uiState.monthYearLabel
                )
            }

            item {
                WalletQuickStrip(
                    wallets = uiState.wallets,
                    onManageClick = onOpenWallets
                )
            }

            item {
                SavingGoalsQuickCard(
                    goals = uiState.goals,
                    onOpenGoals = onOpenGoals
                )
            }

            item {
                RecurringQuickCard(
                    activeCount = uiState.activeRecurringCount,
                    onOpenRecurring = onOpenRecurring
                )
            }

            item {
                BudgetCard(
                    summary = uiState.summary,
                    onClick = onNavigateBudget
                )
            }

            item {
                RecentTransactionsCard(
                    fullDateLabel = uiState.fullDateLabel,
                    transactions = uiState.summary.recentTransactions,
                    onSeeAllClick = onNavigateRiwayat
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Logout",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = ArtosColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin logout?",
                    fontFamily = PlusJakartaSans,
                    color = ArtosColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    }
                ) {
                    Text(
                        text = "Logout",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = ArtosColors.DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = "Batal",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        color = ArtosColors.PrimaryGreen
                    )
                }
            }
        )
    }
}

@Composable
private fun HomeHeader(
    username: String,
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "👋 Hai, ${username.ifBlank { "User" }}!",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = ArtosColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, CircleShape)
                .clickable(onClick = onLogoutClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = android.R.drawable.ic_lock_power_off),
                contentDescription = "Logout",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun BalanceHeroCard(
    summary: ArtosModels.DashboardSummary,
    monthYearLabel: String
) {
    val isNegativeMonth = summary.monthlyBalance < 0
    val cardGradient = Brush.linearGradient(
        colors = listOf(ArtosColors.PrimaryGreen, ArtosColors.PrimaryGreenDark)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardGradient)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Total Saldo",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.88f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = CurrencyUtils.formatRupiah(summary.totalBalance),
            fontFamily = RobotoNumbers,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Monthly Balance Sub-card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = monthYearLabel,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isNegativeMonth) ArtosColors.SoftRed else ArtosColors.SoftGreen)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isNegativeMonth) "Negatif" else "Positif",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = if (isNegativeMonth) ArtosColors.DangerRed else ArtosColors.PrimaryGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Saldo Bulan Ini",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = CurrencyUtils.formatSignedRupiah(summary.monthlyBalance),
                    fontFamily = RobotoNumbers,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Monthly Income & Expense Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStatCard(
                label = "Pemasukan",
                value = CurrencyUtils.formatRupiah(summary.monthlyIncome),
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "Pengeluaran",
                value = CurrencyUtils.formatRupiah(summary.monthlyExpense),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.82f)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = RobotoNumbers,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BudgetCard(
    summary: ArtosModels.DashboardSummary,
    onClick: () -> Unit
) {
    val targetFraction = (summary.budgetPercentCapped / 100f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "budgetProgress"
    )
    val isOverBudget = summary.budgetRemaining < 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Budget",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ArtosColors.TextPrimary
            )
            Text(
                text = "${summary.budgetPercentCapped}% terpakai",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (isOverBudget) ArtosColors.DangerRed else ArtosColors.PrimaryGreen
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = if (isOverBudget) Color.Red else ArtosColors.ProgressOrange,
            trackColor = ArtosColors.ProgressTrack,
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "- ${CurrencyUtils.formatRupiah(summary.monthlyExpense)}",
                fontFamily = RobotoNumbers,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.DangerRed
            )
            Text(
                text = "Sisa ${CurrencyUtils.formatRupiah(summary.budgetRemaining)}",
                fontFamily = RobotoNumbers,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = if (isOverBudget) ArtosColors.DangerRed else ArtosColors.TextSecondary
            )
        }
    }
}

@Composable
private fun RecentTransactionsCard(
    fullDateLabel: String,
    transactions: List<Transaction>,
    onSeeAllClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Transaksi Terakhir",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = fullDateLabel,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = ArtosColors.TextMuted
                )
            }
            Text(
                text = "Lihat Semua",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.PrimaryGreen,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSeeAllClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (transactions.isEmpty()) {
            Text(
                text = "Belum ada transaksi. Tekan tombol + untuk mulai mencatat.",
                fontFamily = PlusJakartaSans,
                fontSize = 13.sp,
                color = ArtosColors.TextMuted,
                modifier = Modifier.padding(vertical = 14.dp)
            )
        } else {
            transactions.take(3).forEachIndexed { index, tx ->
                RecentTransactionRow(tx = tx)
                if (index < minOf(transactions.size, 3) - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = ArtosColors.Border
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletQuickStrip(
    wallets: List<ArtosModels.Wallet>,
    onManageClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Dompet Saya",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ArtosColors.TextPrimary
            )
            Text(
                text = "Kelola →",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.PrimaryGreen,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onManageClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(wallets, key = { it.id }) { wallet ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ArtosColors.Background)
                        .border(1.dp, ArtosColors.Border, RoundedCornerShape(12.dp))
                        .clickable(onClick = onManageClick)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${wallet.name} · ${wallet.walletType}",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = ArtosColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = CurrencyUtils.formatRupiah(wallet.currentBalance),
                        fontFamily = RobotoNumbers,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (wallet.currentBalance < 0) ArtosColors.DangerRed else ArtosColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingGoalsQuickCard(
    goals: List<ArtosModels.SavingGoal>,
    onOpenGoals: () -> Unit
) {
    val totalSaved = goals.sumOf { it.currentAmount }
    val completed = goals.count { it.isCompleted }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenGoals)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Target Tabungan",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ArtosColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (goals.isEmpty()) {
                    "Buat target tabungan pertamamu"
                } else {
                    "${goals.size} target ($completed tercapai) · ${CurrencyUtils.formatRupiah(totalSaved)}"
                },
                fontFamily = PlusJakartaSans,
                fontSize = 12.sp,
                color = ArtosColors.TextMuted
            )
        }
        Text(
            text = "Lihat →",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = ArtosColors.PrimaryGreen
        )
    }
}

@Composable
private fun RecurringQuickCard(
    activeCount: Int,
    onOpenRecurring: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenRecurring)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Transaksi Berulang",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ArtosColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (activeCount == 0) {
                    "Jadwalkan tagihan atau pemasukan rutin"
                } else {
                    "$activeCount jadwal aktif berjalan otomatis"
                },
                fontFamily = PlusJakartaSans,
                fontSize = 12.sp,
                color = ArtosColors.TextMuted
            )
        }
        Text(
            text = "Atur →",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = ArtosColors.PrimaryGreen
        )
    }
}

@Composable
private fun RecentTransactionRow(tx: Transaction) {
    val isIncome = CategoryUtils.TYPE_PEMASUKAN.equals(tx.type, ignoreCase = true)
    val isTransfer = CategoryUtils.TYPE_TRANSFER.equals(tx.type, ignoreCase = true)
    val title = tx.note.trim().ifEmpty { tx.category.trim().ifEmpty { "Transaksi" } }
    val subtitle = tx.category.trim().ifEmpty { tx.type.trim().ifEmpty { "Transaksi" } }
    val iconRes = CategoryUtils.getTransactionIconRes(tx.category, tx.type)
    val amountText = if (isTransfer) {
        "⇄ ${CurrencyUtils.formatRupiah(tx.amount)}"
    } else {
        CurrencyUtils.formatSignedTransaction(tx.amount, isIncome)
    }
    val amountColor = when {
        isTransfer -> Color(0xFF0053A4)
        isIncome -> ArtosColors.PrimaryGreen
        else -> ArtosColors.DangerRed
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ArtosColors.Background),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = subtitle,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = ArtosColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                color = ArtosColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = amountText,
            fontFamily = RobotoNumbers,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = amountColor
        )
    }
}
