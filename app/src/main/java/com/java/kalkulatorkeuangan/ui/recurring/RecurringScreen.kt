package com.java.kalkulatorkeuangan.ui.recurring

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.ui.components.artosScaleClick
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.ui.theme.artosTextFieldColors
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

private val RECURRING_FREQUENCIES = listOf(
    "daily" to "Harian",
    "weekly" to "Mingguan",
    "monthly" to "Bulanan"
)

private val RECURRING_EXPENSE_CATEGORIES = listOf(
    "Tagihan", "Sewa Kos", "Makanan", "Tabungan", "Kesehatan", "Edukasi", "Hiburan", "Lainnya"
)

@Composable
fun RecurringScreen(
    items: List<ArtosModels.RecurringTransaction>,
    wallets: List<ArtosModels.Wallet>,
    onBack: () -> Unit,
    onCreate: (type: String, amount: Long, category: String, note: String, walletId: Long, frequency: String, nextDueIso: String) -> Unit,
    onToggle: (id: Long, isActive: Boolean) -> Unit,
    onDelete: (id: Long) -> Unit,
    onProcessDueNow: () -> Unit
) {
    val s = artosStrings
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtosColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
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
                    text = s.recurringTransactions,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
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
                    text = s.addScheduleBtn,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = onProcessDueNow,
                    colors = ButtonDefaults.buttonColors(containerColor = ArtosColors.SoftGreen, contentColor = ArtosColors.PrimaryGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.processDueTodayBtn,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            if (items.isEmpty()) {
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
                            text = s.emptyRecurringHint,
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = ArtosColors.TextMuted
                        )
                    }
                }
            } else {
                items(items, key = { it.id }) { item ->
                    RecurringItemCard(
                        item = item,
                        onToggle = { active -> onToggle(item.id, active) },
                        onDelete = { onDelete(item.id) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateRecurringDialog(
            wallets = wallets,
            onDismiss = { showCreateDialog = false },
            onCreate = { type, amount, category, note, walletId, freq, dueIso ->
                showCreateDialog = false
                onCreate(type, amount, category, note, walletId, freq, dueIso)
            }
        )
    }
}

@Composable
private fun RecurringItemCard(
    item: ArtosModels.RecurringTransaction,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val isIncome = CategoryUtils.TYPE_PEMASUKAN.equals(item.type, ignoreCase = true)
    val freqLabel = when (item.frequency) {
        "daily" -> "Harian"
        "weekly" -> "Mingguan"
        else -> "Bulanan"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.note.ifBlank { item.category },
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.category} · $freqLabel · Jatuh tempo ${item.nextDueDate}",
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    color = ArtosColors.TextMuted
                )
            }

            Switch(
                checked = item.isActive,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ArtosColors.OnPrimary,
                    checkedTrackColor = ArtosColors.PrimaryGreen,
                    uncheckedThumbColor = ArtosColors.TextSecondary,
                    uncheckedTrackColor = ArtosColors.Background,
                    uncheckedBorderColor = ArtosColors.Border
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = CurrencyUtils.formatSignedTransaction(item.amount, isIncome),
                fontFamily = RobotoNumbers,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isIncome) ArtosColors.PrimaryGreen else ArtosColors.DangerRed
            )
            Text(
                text = "Hapus",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.DangerRed,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onDelete)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun CreateRecurringDialog(
    wallets: List<ArtosModels.Wallet>,
    onDismiss: () -> Unit,
    onCreate: (type: String, amount: Long, category: String, note: String, walletId: Long, frequency: String, nextDueIso: String) -> Unit
) {
    val s = artosStrings
    val context = LocalContext.current
    val today = remember { Calendar.getInstance() }
    var txType by remember { mutableStateOf(CategoryUtils.TYPE_PENGELUARAN) }
    var category by remember { mutableStateOf("Tagihan") }
    var frequency by remember { mutableStateOf("monthly") }
    var walletId by remember { mutableLongStateOf(wallets.firstOrNull()?.id ?: 1L) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var dueIso by remember {
        mutableStateOf(
            DateUtils.toIsoDate(
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH) + 1,
                today.get(Calendar.DAY_OF_MONTH)
            )
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val openDatePicker = {
        val parsed = DateUtils.parseDate(dueIso)
        DatePickerDialog(
            context,
            { _, y, m0, d -> dueIso = DateUtils.toIsoDate(y, m0 + 1, d) },
            if (parsed.valid) parsed.year else today.get(Calendar.YEAR),
            if (parsed.valid) parsed.month - 1 else today.get(Calendar.MONTH),
            if (parsed.valid) parsed.day else today.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArtosColors.CardSurface,
        title = {
            Text("Jadwal Transaksi Berulang", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(CategoryUtils.TYPE_PENGELUARAN, CategoryUtils.TYPE_PEMASUKAN).forEach { t ->
                        val active = txType == t
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) ArtosColors.SoftGreen else ArtosColors.Background)
                                .clickable {
                                    txType = t
                                    category = if (t == CategoryUtils.TYPE_PEMASUKAN) {
                                        CategoryUtils.CATEGORY_PEMASUKAN
                                    } else {
                                        "Tagihan"
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = t,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (active) ArtosColors.PrimaryGreen else ArtosColors.TextPrimary
                            )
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
                    label = { Text("Nominal", fontFamily = PlusJakartaSans) },
                    prefix = { Text("Rp ", fontFamily = RobotoNumbers) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (txType == CategoryUtils.TYPE_PENGELUARAN) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RECURRING_EXPENSE_CATEGORIES) { cat ->
                            val active = category == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                    .border(1.dp, if (active) ArtosColors.PrimaryGreen else ArtosColors.Border, RoundedCornerShape(50))
                                    .clickable { category = cat }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(cat, fontFamily = PlusJakartaSans, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, fontSize = 11.sp, color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary)
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RECURRING_FREQUENCIES) { (code, label) ->
                        val active = frequency == code
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                .border(1.dp, if (active) ArtosColors.PrimaryGreen else ArtosColors.Border, RoundedCornerShape(50))
                                .clickable { frequency = code }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(label, fontFamily = PlusJakartaSans, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, fontSize = 11.sp, color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary)
                        }
                    }
                }

                if (wallets.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(wallets) { w ->
                            val active = w.id == walletId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) ArtosColors.SoftGreen else ArtosColors.Background)
                                    .border(1.dp, if (active) ArtosColors.PrimaryGreen else ArtosColors.Border, RoundedCornerShape(50))
                                    .clickable { walletId = w.id }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(w.name, fontFamily = PlusJakartaSans, fontSize = 11.sp, color = ArtosColors.TextPrimary)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ArtosColors.Border, RoundedCornerShape(12.dp))
                        .clickable(onClick = openDatePicker)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Jatuh Tempo Berikutnya", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = ArtosColors.TextMuted)
                    Text(dueIso, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ArtosColors.PrimaryGreen)
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Catatan (mis. WiFi, Sewa Kos)", fontFamily = PlusJakartaSans) },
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
                        errorMsg = "Masukkan nominal yang valid"
                        return@TextButton
                    }
                    onCreate(txType, amt, category, noteText.trim(), walletId, frequency, dueIso)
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
