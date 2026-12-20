package com.java.kalkulatorkeuangan.ui.budget

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.java.kalkulatorkeuangan.ui.theme.artosTextFieldColors
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

private val EXPENSE_BUDGET_CATEGORIES = listOf(
    "Makanan",
    "Camilan",
    "Belanja",
    "Tagihan",
    "Kesehatan",
    "Edukasi",
    "Hiburan",
    "Tabungan",
    "Sewa Kos",
    "Lainnya"
)

@Composable
fun BudgetScreen(
    summary: ArtosModels.BudgetSummary,
    categoryBudgets: List<ArtosModels.CategoryBudgetItem>,
    onSaveBudget: (Long) -> Unit,
    onSaveCategoryBudget: (category: String, amount: Long) -> Unit,
    onDeleteCategoryBudget: (id: Long) -> Unit,
    onConfirmResetSaldo: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigatePengeluaran: () -> Unit,
    onNavigateRiwayat: () -> Unit,
    onAddTransaction: () -> Unit
) {
    val s = artosStrings
    var showEditCard by remember { mutableStateOf(false) }
    var budgetInput by remember(summary.targetBudget, showEditCard) {
        mutableStateOf(CurrencyUtils.formatPlainNumber(summary.targetBudget))
    }
    var showResetDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategoryItem by remember { mutableStateOf<ArtosModels.CategoryBudgetItem?>(null) }

    val animatedProgress by animateFloatAsState(
        targetValue = (summary.progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "budgetScreenProgress"
    )
    val percentText = formatPercentage(summary.usedPercentage)

    Scaffold(
        containerColor = ArtosColors.Background,
        bottomBar = {
            ArtosBottomBar(
                activeTab = ArtosTab.BUDGET,
                onSelectHome = onNavigateHome,
                onSelectPengeluaran = onNavigatePengeluaran,
                onSelectBudget = {},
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
                        text = s.monthlyBudgetTitle,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = ArtosColors.TextPrimary
                    )
                    Text(
                        text = s.changeBudget,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = ArtosColors.PrimaryGreen,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .artosScaleClick { showEditCard = !showEditCard }
                            .clip(RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            item {
                AnimatedVisibility(visible = showEditCard) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = s.setMonthlyBudgetTitle,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = ArtosColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = budgetInput,
                            onValueChange = { raw ->
                                val digits = CurrencyUtils.cleanNominalInput(raw)
                                budgetInput = if (digits.isEmpty()) "" else CurrencyUtils.formatNominalInput(digits)
                            },
                            prefix = {
                                Text(
                                    text = "Rp ",
                                    fontFamily = RobotoNumbers,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ArtosColors.TextPrimary
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = artosTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEditCard = false },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = s.cancel,
                                    fontFamily = PlusJakartaSans,
                                    color = ArtosColors.TextPrimary
                                )
                            }
                            Button(
                                onClick = {
                                    val parsed = CurrencyUtils.parseLongAmount(budgetInput)
                                    if (parsed != null && parsed > 0) {
                                        onSaveBudget(parsed)
                                        showEditCard = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArtosColors.PrimaryGreen,
                                    contentColor = ArtosColors.OnPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = s.save,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    color = ArtosColors.OnPrimary
                                )
                            }
                        }
                    }
                }
            }

            item {
                ArtosEntrance(delayMillis = 40) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.remainingBudget,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = ArtosColors.TextMuted
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (summary.status == "exceeded") ArtosColors.SoftRed
                                    else ArtosColors.SoftGreen
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$percentText ${s.usedSuffix}",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = if (summary.status == "exceeded") ArtosColors.DangerRed
                                else ArtosColors.PrimaryGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = CurrencyUtils.formatBudgetSignedRupiah(summary.remainingBudget),
                        fontFamily = RobotoNumbers,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = if (summary.remainingBudget < 0) ArtosColors.DangerRed else ArtosColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50)),
                        color = when (summary.status) {
                            "exceeded" -> ArtosColors.DangerRed
                            "warning" -> ArtosColors.ProgressOrange
                            else -> ArtosColors.PrimaryGreen
                        },
                        trackColor = ArtosColors.ProgressTrack,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${s.usedPrefix} ${CurrencyUtils.formatRupiah(summary.usedAmount)}",
                            fontFamily = RobotoNumbers,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = ArtosColors.DangerRed
                        )
                        Text(
                            text = "${s.fromPrefix} ${CurrencyUtils.formatRupiah(summary.targetBudget)}",
                            fontFamily = RobotoNumbers,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = ArtosColors.TextSecondary
                        )
                    }
                }
                }
            }

            item {
                ArtosEntrance(delayMillis = 80) {
                    BudgetStatusCard(status = summary.status)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.categoryBudgetsTitle,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ArtosColors.TextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .artosScaleClick { showAddCategoryDialog = true }
                            .clip(RoundedCornerShape(10.dp))
                            .background(ArtosColors.PrimaryGreen)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = s.setCategoryBtn,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = ArtosColors.OnPrimary
                        )
                    }
                }
            }

            if (categoryBudgets.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = s.emptyCategoryBudgetHint,
                            fontFamily = PlusJakartaSans,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = ArtosColors.TextMuted
                        )
                    }
                }
            } else {
                items(categoryBudgets, key = { it.id }) { item ->
                    CategoryBudgetCard(
                        item = item,
                        onClick = { editingCategoryItem = item }
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtosColors.DangerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = s.resetAllTransactions,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    if (showAddCategoryDialog) {
        CategoryBudgetEditorDialog(
            title = s.categoryBudgetsTitle,
            initialCategory = EXPENSE_BUDGET_CATEGORIES.first(),
            initialAmount = 0L,
            lockCategory = false,
            onDismiss = { showAddCategoryDialog = false },
            onSave = { cat, amt ->
                showAddCategoryDialog = false
                onSaveCategoryBudget(cat, amt)
            }
        )
    }

    editingCategoryItem?.let { item ->
        CategoryBudgetEditorDialog(
            title = "${s.edit} ${s.translateCategory(item.category)}",
            initialCategory = item.category,
            initialAmount = item.targetBudget,
            lockCategory = true,
            onDismiss = { editingCategoryItem = null },
            onSave = { cat, amt ->
                editingCategoryItem = null
                onSaveCategoryBudget(cat, amt)
            },
            onDelete = {
                editingCategoryItem = null
                onDeleteCategoryBudget(item.id)
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ArtosColors.CardSurface,
            title = {
                Text(
                    text = s.resetConfirmTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = ArtosColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = s.resetConfirmMsg,
                    fontFamily = PlusJakartaSans,
                    color = ArtosColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onConfirmResetSaldo()
                    }
                ) {
                    Text(
                        text = s.delete,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = ArtosColors.DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(
                        text = s.cancel,
                        fontFamily = PlusJakartaSans,
                        color = ArtosColors.PrimaryGreen
                    )
                }
            }
        )
    }
}

@Composable
private fun CategoryBudgetCard(
    item: ArtosModels.CategoryBudgetItem,
    onClick: () -> Unit
) {
    val s = artosStrings
    val isDark = ArtosColors.IsDark
    val iconRes = CategoryUtils.getTransactionIconRes(item.category, CategoryUtils.TYPE_PENGELUARAN)
    val warnBg = if (isDark) Color(0xFF473712) else Color(0xFFFFF0B8)
    val warnFg = if (isDark) Color(0xFFFFCC66) else Color(0xFF8A4600)

    val (badgeBg, badgeColor, badgeLabel, barColor) = when (item.status) {
        "exceeded" -> Quad(ArtosColors.SoftRed, ArtosColors.DangerRed, s.statusOverBadge, ArtosColors.DangerRed)
        "warning" -> Quad(warnBg, warnFg, s.statusWarningBadge, ArtosColors.ProgressOrange)
        else -> Quad(ArtosColors.SoftGreen, ArtosColors.PrimaryGreen, s.statusSafeBadge, ArtosColors.PrimaryGreen)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .artosScaleClick(pressedScale = 0.98f, onClick = onClick)
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(
                width = 1.dp,
                color = if (item.status == "exceeded") ArtosColors.DangerRed.copy(alpha = 0.45f) else ArtosColors.Border,
                shape = RoundedCornerShape(16.dp)
            )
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
                    contentDescription = item.category,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.translateCategory(item.category),
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = ArtosColors.TextPrimary
                )
                Text(
                    text = "${s.remainingPrefix} ${CurrencyUtils.formatBudgetSignedRupiah(item.remainingBudget)}",
                    fontFamily = RobotoNumbers,
                    fontSize = 11.sp,
                    color = if (item.remainingBudget < 0) ArtosColors.DangerRed else ArtosColors.TextMuted
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(badgeBg)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "$badgeLabel · ${formatPercentage(item.usedPercentage)}",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = badgeColor
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = ArtosColors.ProgressTrack,
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = CurrencyUtils.formatRupiah(item.usedAmount),
                fontFamily = RobotoNumbers,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (item.status == "exceeded") ArtosColors.DangerRed else ArtosColors.TextPrimary
            )
            Text(
                text = "Target ${CurrencyUtils.formatRupiah(item.targetBudget)}",
                fontFamily = RobotoNumbers,
                fontSize = 11.sp,
                color = ArtosColors.TextMuted
            )
        }
    }
}

@Composable
private fun CategoryBudgetEditorDialog(
    title: String,
    initialCategory: String,
    initialAmount: Long,
    lockCategory: Boolean,
    onDismiss: () -> Unit,
    onSave: (category: String, amount: Long) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val s = artosStrings
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var amountText by remember {
        mutableStateOf(if (initialAmount > 0) CurrencyUtils.formatPlainNumber(initialAmount) else "")
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArtosColors.CardSurface,
        title = {
            Text(
                text = title,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                color = ArtosColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!lockCategory) {
                    Text(
                        text = s.categoryLabel,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = ArtosColors.TextMuted
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EXPENSE_BUDGET_CATEGORIES) { cat ->
                            val active = cat == selectedCategory
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                    .border(1.dp, if (active) ArtosColors.PrimaryGreen else ArtosColors.Border, RoundedCornerShape(50))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = s.translateCategory(cat),
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        val digits = CurrencyUtils.cleanNominalInput(raw)
                        amountText = if (digits.isEmpty()) "" else CurrencyUtils.formatNominalInput(digits)
                        errorMsg = null
                    },
                    label = { Text(s.nominalLabel, fontFamily = PlusJakartaSans) },
                    prefix = { Text("Rp ", fontFamily = RobotoNumbers) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, fontFamily = PlusJakartaSans, fontSize = 12.sp, color = ArtosColors.DangerRed)
                }

                if (onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtosColors.DangerRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.delete, fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amt = CurrencyUtils.parseLongAmount(amountText)
                    if (amt == null || amt <= 0) {
                        errorMsg = "Masukkan nominal budget yang valid"
                        return@TextButton
                    }
                    onSave(selectedCategory, amt)
                }
            ) {
                Text(s.save, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.PrimaryGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, fontFamily = PlusJakartaSans, color = ArtosColors.TextMuted)
            }
        }
    )
}

@Composable
private fun BudgetStatusCard(status: String) {
    val s = artosStrings
    val warnBg = if (ArtosColors.IsDark) Color(0xFF473712) else Color(0xFFFFF0B8)
    val (iconRes, iconBg, title, desc) = when (status) {
        "safe" -> Quad(
            R.drawable.ic_check_budget,
            ArtosColors.SoftGreen,
            s.budgetSafeTitle,
            s.budgetSafeDesc
        )
        "warning" -> Quad(
            R.drawable.ic_warning_budget,
            warnBg,
            s.budgetWarnTitle,
            s.budgetWarnDesc
        )
        else -> Quad(
            R.drawable.ic_cancel_budget,
            ArtosColors.SoftRed,
            s.budgetOverTitle,
            s.budgetOverDesc
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ArtosColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                fontFamily = PlusJakartaSans,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = ArtosColors.TextSecondary
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun formatPercentage(percentage: Double): String {
    if (abs(percentage - round(percentage)) < 0.05) {
        return String.format(Locale.getDefault(), "%.0f%%", percentage)
    }
    return String.format(Locale.forLanguageTag("id-ID"), "%.1f%%", percentage)
}
