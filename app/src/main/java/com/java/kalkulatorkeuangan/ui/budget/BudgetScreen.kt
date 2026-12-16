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
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

@Composable
fun BudgetScreen(
    summary: ArtosModels.BudgetSummary,
    onSaveBudget: (Long) -> Unit,
    onConfirmResetSaldo: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigatePengeluaran: () -> Unit,
    onNavigateRiwayat: () -> Unit,
    onAddTransaction: () -> Unit
) {
    var showEditCard by remember { mutableStateOf(false) }
    var budgetInput by remember(summary.targetBudget, showEditCard) {
        mutableStateOf(CurrencyUtils.formatPlainNumber(summary.targetBudget))
    }
    var showResetDialog by remember { mutableStateOf(false) }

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
                        text = "Budget Bulanan",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = ArtosColors.TextPrimary
                    )
                    Text(
                        text = "Ubah Budget",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = ArtosColors.PrimaryGreen,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showEditCard = !showEditCard }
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
                            text = "Atur Target Budget Bulan Ini",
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
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ArtosColors.PrimaryGreen,
                                unfocusedBorderColor = ArtosColors.Border,
                                focusedContainerColor = ArtosColors.Background,
                                unfocusedContainerColor = ArtosColors.Background
                            ),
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
                                    text = "Batal",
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
                                colors = ButtonDefaults.buttonColors(containerColor = ArtosColors.PrimaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Simpan",
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sisa Budget",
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
                                text = "$percentText terpakai",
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
                            text = "Terpakai ${CurrencyUtils.formatRupiah(summary.usedAmount)}",
                            fontFamily = RobotoNumbers,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = ArtosColors.DangerRed
                        )
                        Text(
                            text = "dari ${CurrencyUtils.formatRupiah(summary.targetBudget)}",
                            fontFamily = RobotoNumbers,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = ArtosColors.TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$percentText dari total ${CurrencyUtils.formatRupiah(summary.targetBudget)} sudah terpakai",
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        color = ArtosColors.TextMuted
                    )
                }
            }

            item {
                BudgetStatusCard(status = summary.status)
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
                        text = "Reset Semua Transaksi",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Reset Saldo",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = ArtosColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Semua transaksi akan dihapus. Yakin ingin melanjutkan?",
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
                        text = "Reset",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = ArtosColors.DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(
                        text = "Batal",
                        fontFamily = PlusJakartaSans,
                        color = ArtosColors.PrimaryGreen
                    )
                }
            }
        )
    }
}

@Composable
private fun BudgetStatusCard(status: String) {
    val (iconRes, iconBg, title, desc) = when (status) {
        "safe" -> Quad(
            R.drawable.ic_check_budget,
            ArtosColors.SoftGreen,
            "Pengeluaran masih terkendali",
            "Kamu masih dalam batas budget bulan ini. Terus pertahankan pola baik ini sampai akhir bulan nanti."
        )
        "warning" -> Quad(
            R.drawable.ic_warning_budget,
            Color(0xFFFFF0B8),
            "Budget hampir mencapai batas",
            "Sisa budget kamu tinggal sedikit. Pertimbangkan untuk mengurangi pengeluaran tidak mendesak."
        )
        else -> Quad(
            R.drawable.ic_cancel_budget,
            ArtosColors.SoftRed,
            "Pengeluaran melebihi budget",
            "Kamu sudah melewati batas budget bulan ini. Tinjau pengeluaranmu."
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
    return String.format(Locale("id", "ID"), "%.1f%%", percentage)
}
