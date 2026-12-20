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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.ColorFilter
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
import com.java.kalkulatorkeuangan.ui.components.ArtosEntrance
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
import com.java.kalkulatorkeuangan.ui.components.UserAvatar
import com.java.kalkulatorkeuangan.ui.components.artosScaleClick
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils

data class HomeUiState(
    val username: String,
    val profile: ArtosModels.UserProfile,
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
    onOpenSettings: () -> Unit,
    onAddTransaction: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    val s = artosStrings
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
                ArtosEntrance(delayMillis = 0) {
                    HomeHeader(
                        profile = uiState.profile,
                        fallbackUsername = uiState.username,
                        onOpenSettings = onOpenSettings,
                        onLogoutClick = { showLogoutDialog = true }
                    )
                }
            }

            item {
                ArtosEntrance(delayMillis = 40) {
                    BalanceHeroCard(
                        summary = uiState.summary,
                        monthYearLabel = uiState.monthYearLabel
                    )
                }
            }

            item {
                ArtosEntrance(delayMillis = 80) {
                    WalletQuickStrip(
                        wallets = uiState.wallets,
                        onManageClick = onOpenWallets
                    )
                }
            }

            item {
                ArtosEntrance(delayMillis = 120) {
                    SavingGoalsQuickCard(
                        goals = uiState.goals,
                        onOpenGoals = onOpenGoals
                    )
                }
            }

            item {
                ArtosEntrance(delayMillis = 150) {
                    RecurringQuickCard(
                        activeCount = uiState.activeRecurringCount,
                        onOpenRecurring = onOpenRecurring
                    )
                }
            }

            item {
                ArtosEntrance(delayMillis = 180) {
                    BudgetCard(
                        summary = uiState.summary,
                        onClick = onNavigateBudget
                    )
                }
            }

            item {
                ArtosEntrance(delayMillis = 210) {
                    RecentTransactionsCard(
                        fullDateLabel = uiState.fullDateLabel,
                        transactions = uiState.summary.recentTransactions,
                        onSeeAllClick = onNavigateRiwayat
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = ArtosColors.CardSurface,
            title = {
                Text(
                    text = s.logoutTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = ArtosColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = s.logoutConfirmMsg,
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
                        text = s.logoutTitle,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = ArtosColors.DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = s.cancel,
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
    profile: ArtosModels.UserProfile,
    fallbackUsername: String,
    onOpenSettings: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val s = artosStrings
    val displayName = profile.fullName.ifBlank { fallbackUsername.ifBlank { "User" } }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .artosScaleClick(pressedScale = 0.97f, onClick = onOpenSettings)
        ) {
            UserAvatar(
                avatarPath = profile.avatarPath,
                displayName = displayName,
                size = 44.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "👋 ${s.hiGreeting}, $displayName!",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = ArtosColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (profile.occupation.isNotBlank()) {
                    Text(
                        text = profile.occupation,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = ArtosColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .artosScaleClick(onClick = onOpenSettings)
                    .clip(CircleShape)
                    .background(ArtosColors.CardSurface)
                    .border(1.dp, ArtosColors.Border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_vec_settings),
                    contentDescription = s.settingsTitle,
                    tint = ArtosColors.PrimaryGreen,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .artosScaleClick(onClick = onLogoutClick)
                    .clip(CircleShape)
                    .background(ArtosColors.CardSurface)
                    .border(1.dp, ArtosColors.Border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_vec_logout),
                    contentDescription = s.logoutTitle,
                    tint = ArtosColors.DangerRed,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun BalanceHeroCard(
    summary: ArtosModels.DashboardSummary,
    monthYearLabel: String
) {
    val s = artosStrings
    val isNegativeMonth = summary.monthlyBalance < 0
    val heroStart = ArtosColors.HeroStart
    val heroEnd = ArtosColors.HeroEnd

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(heroStart, heroEnd)))
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_vec_wallet),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.totalBalance,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            Image(
                painter = painterResource(id = R.drawable.artos_logo_foreground),
                contentDescription = "Artos",
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = CurrencyUtils.formatRupiah(summary.totalBalance),
            fontFamily = RobotoNumbers,
            fontWeight = FontWeight.Bold,
            fontSize = 27.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(14.dp))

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_calendar_input),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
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
                        .background(if (isNegativeMonth) Color(0xFFFFDAD6) else Color(0xFFD8EFD4))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isNegativeMonth) s.negative else s.positive,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = if (isNegativeMonth) Color(0xFFB3261E) else Color(0xFF306D29)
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
                    text = s.monthlyBalance,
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStatCard(
                iconRes = R.drawable.ic_income,
                label = s.income,
                value = CurrencyUtils.formatRupiah(summary.monthlyIncome),
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                iconRes = R.drawable.ic_expense,
                label = s.expense,
                value = CurrencyUtils.formatRupiah(summary.monthlyExpense),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.13f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.90f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = RobotoNumbers,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BudgetCard(
    summary: ArtosModels.DashboardSummary,
    onClick: () -> Unit
) {
    val s = artosStrings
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
            .artosScaleClick(pressedScale = 0.98f, onClick = onClick)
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArtosColors.SoftGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_budget_active),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(ArtosColors.PrimaryGreen),
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = s.monthlyBudgetTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
            }
            Text(
                text = "${summary.budgetPercentCapped}% ${s.usedSuffix}",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (isOverBudget) ArtosColors.DangerRed else ArtosColors.PrimaryGreen
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = if (isOverBudget) ArtosColors.DangerRed else ArtosColors.ProgressOrange,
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
                text = "${s.remainingPrefix} ${CurrencyUtils.formatRupiah(summary.budgetRemaining)}",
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
    val s = artosStrings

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArtosColors.SoftGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_history_active),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(ArtosColors.PrimaryGreen),
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = s.recentTransactions,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = ArtosColors.TextPrimary
                    )
                    Text(
                        text = fullDateLabel,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = ArtosColors.TextMuted
                    )
                }
            }
            Text(
                text = s.seeAll,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.PrimaryGreen,
                modifier = Modifier
                    .artosScaleClick(onClick = onSeeAllClick)
                    .clip(RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (transactions.isEmpty()) {
            Text(
                text = s.emptyTransactionsHint,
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
    val s = artosStrings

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArtosColors.SoftGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_vec_wallet),
                        contentDescription = null,
                        tint = ArtosColors.PrimaryGreen,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = s.myWallets,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
            }
            Text(
                text = "${s.manage} →",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.PrimaryGreen,
                modifier = Modifier
                    .artosScaleClick(onClick = onManageClick)
                    .clip(RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(wallets, key = { it.id }) { wallet ->
                val wIcon = when (wallet.walletType) {
                    "Bank" -> R.drawable.ic_vec_bank
                    "E-Wallet" -> R.drawable.ic_vec_ewallet
                    else -> R.drawable.ic_vec_wallet
                }
                Row(
                    modifier = Modifier
                        .artosScaleClick(onClick = onManageClick)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ArtosColors.Background)
                        .border(1.dp, ArtosColors.Border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArtosColors.SoftGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = wIcon),
                            contentDescription = wallet.walletType,
                            tint = ArtosColors.PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${wallet.name} · ${wallet.walletType}",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = ArtosColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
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
}

@Composable
private fun SavingGoalsQuickCard(
    goals: List<ArtosModels.SavingGoal>,
    onOpenGoals: () -> Unit
) {
    val s = artosStrings
    val totalSaved = goals.sumOf { it.currentAmount }
    val completed = goals.count { it.isCompleted }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .artosScaleClick(pressedScale = 0.98f, onClick = onOpenGoals)
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF8A6D00).copy(alpha = if (ArtosColors.IsDark) 0.28f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_category_savings_active),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = s.savingGoals,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (goals.isEmpty()) {
                        s.createFirstGoalHint
                    } else {
                        "${goals.size} ($completed ✓) · ${CurrencyUtils.formatRupiah(totalSaved)}"
                    },
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp,
                    color = ArtosColors.TextMuted
                )
            }
        }
        Text(
            text = "${s.manage} →",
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
    val s = artosStrings
    val accentBlue = Color(0xFF0076A8)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .artosScaleClick(pressedScale = 0.98f, onClick = onOpenRecurring)
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentBlue.copy(alpha = if (ArtosColors.IsDark) 0.28f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_vec_recurring),
                    contentDescription = null,
                    tint = if (ArtosColors.IsDark) Color(0xFF5CC8FF) else accentBlue,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = s.recurringTransactions,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (activeCount == 0) {
                        s.recurringIdleHint
                    } else {
                        "$activeCount ${s.recurringActiveFmt}"
                    },
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp,
                    color = ArtosColors.TextMuted
                )
            }
        }
        Text(
            text = "${s.manage} →",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = ArtosColors.PrimaryGreen
        )
    }
}

@Composable
private fun RecentTransactionRow(tx: Transaction) {
    val s = artosStrings
    val isIncome = CategoryUtils.TYPE_PEMASUKAN.equals(tx.type, ignoreCase = true)
    val isTransfer = CategoryUtils.TYPE_TRANSFER.equals(tx.type, ignoreCase = true)
    val translatedCat = s.translateCategory(tx.category.trim().ifEmpty { tx.type.trim() })
    val title = tx.note.trim().ifEmpty { translatedCat.ifEmpty { "Transaksi" } }
    val subtitle = translatedCat.ifEmpty { "Transaksi" }
    val iconRes = CategoryUtils.getTransactionIconRes(tx.category, tx.type)
    val amountText = if (isTransfer) {
        "⇄ ${CurrencyUtils.formatRupiah(tx.amount)}"
    } else {
        CurrencyUtils.formatSignedTransaction(tx.amount, isIncome)
    }
    val amountColor = when {
        isTransfer -> if (ArtosColors.IsDark) Color(0xFF6BB5FF) else Color(0xFF0053A4)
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
                .background(ArtosColors.IconBoxSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(12.dp)),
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
                fontWeight = FontWeight.Medium,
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
