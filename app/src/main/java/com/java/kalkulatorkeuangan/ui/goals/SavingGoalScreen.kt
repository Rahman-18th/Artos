package com.java.kalkulatorkeuangan.ui.goals

import android.app.DatePickerDialog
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.ui.components.ArtosEntrance
import com.java.kalkulatorkeuangan.ui.components.artosScaleClick
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.ui.theme.artosTextFieldColors
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

@Composable
fun SavingGoalScreen(
    goals: List<ArtosModels.SavingGoal>,
    onBack: () -> Unit,
    onCreateGoal: (name: String, targetAmount: Long, targetDate: String) -> Unit,
    onDepositToGoal: (goalId: Long, amount: Long, note: String) -> Unit,
    onLoadDeposits: (goalId: Long) -> List<ArtosModels.GoalDeposit>,
    onDeleteGoal: (goalId: Long) -> Unit
) {
    val s = artosStrings
    var showCreateDialog by remember { mutableStateOf(false) }
    var depositingGoal by remember { mutableStateOf<ArtosModels.SavingGoal?>(null) }
    var historyGoal by remember { mutableStateOf<ArtosModels.SavingGoal?>(null) }

    val totalSaved = goals.sumOf { it.currentAmount }
    val totalTarget = goals.sumOf { it.targetAmount }
    val completedCount = goals.count { it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtosColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .artosScaleClick(onClick = onBack)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArtosColors.CardSurface)
                        .border(1.dp, ArtosColors.Border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "←",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ArtosColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = s.savingGoals,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = ArtosColors.TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .artosScaleClick { showCreateDialog = true }
                    .clip(RoundedCornerShape(12.dp))
                    .background(ArtosColors.PrimaryGreen)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = s.addGoalBtn,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ArtosColors.OnPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Summary Card
            item {
                ArtosEntrance(delayMillis = 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(ArtosColors.HeroStart, ArtosColors.HeroEnd)
                                )
                            )
                            .padding(20.dp)
                    ) {
                    Text(
                        text = "Total Terkumpul ($completedCount/${goals.size} Tercapai)",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyUtils.formatRupiah(totalSaved),
                        fontFamily = RobotoNumbers,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "dari total target ${CurrencyUtils.formatRupiah(totalTarget)}",
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    }
                }
            }

            if (goals.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada target tabungan. Tap \"+ Target\" untuk mulai menabung (mis. Dana Darurat, Laptop, Liburan).",
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = ArtosColors.TextMuted
                        )
                    }
                }
            } else {
                items(goals, key = { it.id }) { goal ->
                    SavingGoalCard(
                        goal = goal,
                        onDepositClick = { depositingGoal = goal },
                        onHistoryClick = { historyGoal = goal }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateGoalDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, target, date ->
                showCreateDialog = false
                onCreateGoal(name, target, date)
            }
        )
    }

    depositingGoal?.let { goal ->
        DepositGoalDialog(
            goal = goal,
            onDismiss = { depositingGoal = null },
            onDeposit = { amount, note ->
                depositingGoal = null
                onDepositToGoal(goal.id, amount, note)
            }
        )
    }

    historyGoal?.let { goal ->
        val deposits = remember(goal.id, goal.currentAmount) { onLoadDeposits(goal.id) }
        GoalHistoryDialog(
            goal = goal,
            deposits = deposits,
            onDismiss = { historyGoal = null },
            onDeleteGoal = {
                historyGoal = null
                onDeleteGoal(goal.id)
            }
        )
    }
}

@Composable
private fun SavingGoalCard(
    goal: ArtosModels.SavingGoal,
    onDepositClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(
                width = 1.dp,
                color = if (goal.isCompleted) ArtosColors.PrimaryGreen.copy(alpha = 0.5f) else ArtosColors.Border,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.name,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
                if (goal.targetDate.isNotBlank()) {
                    Text(
                        text = "Target: ${goal.targetDate}",
                        fontFamily = PlusJakartaSans,
                        fontSize = 11.sp,
                        color = ArtosColors.TextMuted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (goal.isCompleted) ArtosColors.SoftGreen else ArtosColors.Background)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (goal.isCompleted) "✓ Tercapai" else "${goal.progressPercent}%",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = ArtosColors.PrimaryGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { (goal.progressPercent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(50)),
            color = ArtosColors.PrimaryGreen,
            trackColor = ArtosColors.ProgressTrack,
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = CurrencyUtils.formatRupiah(goal.currentAmount),
                fontFamily = RobotoNumbers,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = ArtosColors.PrimaryGreen
            )
            Text(
                text = "Target ${CurrencyUtils.formatRupiah(goal.targetAmount)}",
                fontFamily = RobotoNumbers,
                fontSize = 12.sp,
                color = ArtosColors.TextMuted
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onHistoryClick,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Riwayat",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = ArtosColors.TextPrimary
                )
            }
            Button(
                onClick = onDepositClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArtosColors.PrimaryGreen,
                    contentColor = ArtosColors.OnPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "+ Setor",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ArtosColors.OnPrimary
                )
            }
        }
    }
}

@Composable
private fun CreateGoalDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, targetAmount: Long, targetDate: String) -> Unit
) {
    val s = artosStrings
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var targetDateIso by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val openDatePicker = {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, y, m0, d -> targetDateIso = DateUtils.toIsoDate(y, m0 + 1, d) },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArtosColors.CardSurface,
        title = {
            Text("Buat Target Tabungan", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Nama Target (mis. Dana Darurat)", fontFamily = PlusJakartaSans) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw ->
                        val digits = CurrencyUtils.cleanNominalInput(raw)
                        targetText = if (digits.isEmpty()) "" else CurrencyUtils.formatNominalInput(digits)
                        errorMsg = null
                    },
                    label = { Text("Target Nominal", fontFamily = PlusJakartaSans) },
                    prefix = { Text("Rp ", fontFamily = RobotoNumbers) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ArtosColors.Border, RoundedCornerShape(12.dp))
                        .clickable(onClick = openDatePicker)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tanggal Target (Opsional)", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = ArtosColors.TextMuted)
                    Text(
                        text = targetDateIso.ifBlank { "Pilih" },
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = ArtosColors.PrimaryGreen
                    )
                }
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, fontFamily = PlusJakartaSans, fontSize = 12.sp, color = ArtosColors.DangerRed)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    val amt = CurrencyUtils.parseLongAmount(targetText)
                    if (trimmed.isEmpty()) {
                        errorMsg = "Nama target wajib diisi"
                        return@TextButton
                    }
                    if (amt == null || amt <= 0) {
                        errorMsg = "Masukkan target nominal yang valid"
                        return@TextButton
                    }
                    onCreate(trimmed, amt, targetDateIso)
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
private fun DepositGoalDialog(
    goal: ArtosModels.SavingGoal,
    onDismiss: () -> Unit,
    onDeposit: (amount: Long, note: String) -> Unit
) {
    val s = artosStrings
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArtosColors.CardSurface,
        title = {
            Text("Setor ke ${goal.name}", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Kurang ${CurrencyUtils.formatRupiah(goal.remainingAmount)} lagi untuk mencapai target.",
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp,
                    color = ArtosColors.TextMuted
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        val digits = CurrencyUtils.cleanNominalInput(raw)
                        amountText = if (digits.isEmpty()) "" else CurrencyUtils.formatNominalInput(digits)
                        errorMsg = null
                    },
                    label = { Text("Nominal Setoran", fontFamily = PlusJakartaSans) },
                    prefix = { Text("Rp ", fontFamily = RobotoNumbers) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Catatan (Opsional)", fontFamily = PlusJakartaSans) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, fontFamily = PlusJakartaSans, fontSize = 12.sp, color = ArtosColors.DangerRed)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amt = CurrencyUtils.parseLongAmount(amountText)
                    if (amt == null || amt <= 0) {
                        errorMsg = "Masukkan nominal setoran yang valid"
                        return@TextButton
                    }
                    onDeposit(amt, noteText.trim())
                }
            ) {
                Text(s.depositBtn, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.PrimaryGreen)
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
private fun GoalHistoryDialog(
    goal: ArtosModels.SavingGoal,
    deposits: List<ArtosModels.GoalDeposit>,
    onDismiss: () -> Unit,
    onDeleteGoal: () -> Unit
) {
    val s = artosStrings
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArtosColors.CardSurface,
        title = {
            Text("${s.navHistory} ${goal.name}", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (deposits.isEmpty()) {
                    Text("Belum ada riwayat setoran.", fontFamily = PlusJakartaSans, fontSize = 13.sp, color = ArtosColors.TextMuted)
                } else {
                    deposits.take(6).forEachIndexed { idx, d ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = d.note.ifBlank { "Setoran" },
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = ArtosColors.TextPrimary
                                )
                                Text(
                                    text = d.date,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 11.sp,
                                    color = ArtosColors.TextMuted
                                )
                            }
                            Text(
                                text = "+ ${CurrencyUtils.formatRupiah(d.amount)}",
                                fontFamily = RobotoNumbers,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ArtosColors.PrimaryGreen
                            )
                        }
                        if (idx < minOf(deposits.size, 6) - 1) {
                            HorizontalDivider(color = ArtosColors.Border)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onDeleteGoal,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtosColors.DangerRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hapus Target Ini", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.PrimaryGreen)
            }
        }
    )
}
