package com.java.kalkulatorkeuangan.ui.transaction

import android.app.DatePickerDialog
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.R
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import com.java.kalkulatorkeuangan.utils.DateUtils

private data class CategoryTile(
    val name: String,
    @DrawableRes val activeIcon: Int,
    @DrawableRes val inactiveIcon: Int,
    val accentColor: Color
)

private val ALL_CATEGORY_TILES = listOf(
    CategoryTile(CategoryUtils.CATEGORY_PEMASUKAN, R.drawable.ic_category_income_active, R.drawable.ic_category_income_inactive, Color(0xFF306D29)),
    CategoryTile(CategoryUtils.CATEGORY_MAKANAN, R.drawable.ic_category_food_active, R.drawable.ic_category_food_inactive, Color(0xFF8A4600)),
    CategoryTile("Camilan", R.drawable.ic_category_snack_active, R.drawable.ic_category_snack_inactive, Color(0xFF0053A4)),
    CategoryTile("Belanja", R.drawable.ic_category_shopping_active, R.drawable.ic_category_shopping_inactive, Color(0xFF6E28A8)),
    CategoryTile("Tagihan", R.drawable.ic_category_bill_active, R.drawable.ic_category_bill_inactive, Color(0xFFB3261E)),
    CategoryTile("Kesehatan", R.drawable.ic_category_health_active, R.drawable.ic_category_health_inactive, Color(0xFF00796B)),
    CategoryTile("Edukasi", R.drawable.ic_category_education_active, R.drawable.ic_category_education_inactive, Color(0xFF0076A8)),
    CategoryTile("Hiburan", R.drawable.ic_category_entertainment_active, R.drawable.ic_category_entertainment_inactive, Color(0xFFC2185B)),
    CategoryTile("Tabungan", R.drawable.ic_category_savings_active, R.drawable.ic_category_savings_inactive, Color(0xFF8A6D00)),
    CategoryTile("Sewa Kos", R.drawable.ic_category_house_active, R.drawable.ic_category_house_inactive, Color(0xFF5145B5)),
    CategoryTile(CategoryUtils.CATEGORY_LAINNYA, R.drawable.ic_category_other_active, R.drawable.ic_category_other_inactive, Color(0xFF555C50)),
)

@Composable
fun TransactionFormScreen(
    screenTitle: String,
    isEditMode: Boolean,
    wallets: List<ArtosModels.Wallet>,
    initialWalletId: Long,
    initialType: String,
    initialAmount: Long?,
    initialCategory: String,
    initialNote: String,
    initialYear: Int,
    initialMonth0Based: Int,
    initialDay: Int,
    onSave: (type: String, amount: Long, category: String, note: String, isoDate: String, walletId: Long) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current

    var selectedType by remember { mutableStateOf(initialType) }
    var selectedWalletId by remember {
        mutableLongStateOf(
            if (initialWalletId > 0L) initialWalletId else (wallets.firstOrNull()?.id ?: 1L)
        )
    }
    var nominalText by remember {
        mutableStateOf(if (initialAmount != null && initialAmount > 0) CurrencyUtils.formatPlainNumber(initialAmount) else "")
    }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var noteText by remember { mutableStateOf(initialNote) }
    var year by remember { mutableIntStateOf(initialYear) }
    var month0 by remember { mutableIntStateOf(initialMonth0Based) }
    var day by remember { mutableIntStateOf(initialDay) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val openDatePicker = {
        DatePickerDialog(
            context,
            { _, pickedYear, pickedMonth, pickedDay ->
                year = pickedYear
                month0 = pickedMonth
                day = pickedDay
            },
            year,
            month0,
            day
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtosColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = screenTitle,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = ArtosColors.TextPrimary
        )

        // Type segmented toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TypeSegmentButton(
                label = "Pengeluaran",
                selected = selectedType == CategoryUtils.TYPE_PENGELUARAN,
                enabled = !isEditMode,
                onClick = {
                    selectedType = CategoryUtils.TYPE_PENGELUARAN
                    if (selectedCategory == CategoryUtils.CATEGORY_PEMASUKAN) {
                        selectedCategory = CategoryUtils.CATEGORY_MAKANAN
                    }
                },
                modifier = Modifier.weight(1f)
            )
            TypeSegmentButton(
                label = "Pemasukan",
                selected = selectedType == CategoryUtils.TYPE_PEMASUKAN,
                enabled = !isEditMode,
                onClick = {
                    selectedType = CategoryUtils.TYPE_PEMASUKAN
                    selectedCategory = CategoryUtils.CATEGORY_PEMASUKAN
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Nominal Input
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Nominal",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.TextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = nominalText,
                onValueChange = { raw ->
                    val digits = CurrencyUtils.cleanNominalInput(raw)
                    nominalText = if (digits.isEmpty()) "" else CurrencyUtils.formatNominalInput(digits)
                    errorText = null
                },
                prefix = {
                    Text(
                        text = "Rp ",
                        fontFamily = RobotoNumbers,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ArtosColors.TextPrimary
                    )
                },
                placeholder = {
                    Text(
                        text = "0",
                        fontFamily = RobotoNumbers,
                        fontSize = 18.sp,
                        color = ArtosColors.TextMuted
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
        }

        // Wallet Selector
        if (wallets.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ArtosColors.CardSurface)
                    .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Dompet",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = ArtosColors.TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(wallets, key = { it.id }) { wallet ->
                        val active = wallet.id == selectedWalletId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                .border(
                                    1.dp,
                                    if (active) ArtosColors.PrimaryGreen else ArtosColors.Border,
                                    RoundedCornerShape(50)
                                )
                                .clickable { selectedWalletId = wallet.id }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = wallet.name,
                                fontFamily = PlusJakartaSans,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (active) Color.White else ArtosColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Date Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(14.dp))
                .clickable(onClick = openDatePicker)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tanggal",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = ArtosColors.TextMuted
            )
            Text(
                text = DateUtils.formatDisplayDateShortYear(year, month0, day),
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = ArtosColors.PrimaryGreen
            )
        }

        // Category Selector Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Kategori",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = ArtosColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            val rows = ALL_CATEGORY_TILES.chunked(4)
            rows.forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { tile ->
                        val isAllowed = if (isEditMode) {
                            if (selectedType == CategoryUtils.TYPE_PEMASUKAN) {
                                tile.name == CategoryUtils.CATEGORY_PEMASUKAN
                            } else {
                                tile.name != CategoryUtils.CATEGORY_PEMASUKAN
                            }
                        } else {
                            true
                        }
                        val isSelected = selectedCategory == tile.name
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .alpha(if (isAllowed) 1f else 0.4f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ArtosColors.Background else Color.Transparent)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) tile.accentColor else ArtosColors.Border,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = isAllowed) {
                                    selectedCategory = tile.name
                                    if (!isEditMode) {
                                        selectedType = if (tile.name == CategoryUtils.CATEGORY_PEMASUKAN) {
                                            CategoryUtils.TYPE_PEMASUKAN
                                        } else {
                                            CategoryUtils.TYPE_PENGELUARAN
                                        }
                                    }
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = if (isSelected) tile.activeIcon else tile.inactiveIcon),
                                contentDescription = tile.name,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tile.name,
                                fontFamily = PlusJakartaSans,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp,
                                color = if (isSelected) tile.accentColor else Color(0xFF555C50),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                if (rowIdx < rows.lastIndex) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Note Input
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Catatan (Opsional)",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.TextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = {
                    Text(
                        text = "Contoh: Makan siang, Gaji bulanan...",
                        fontFamily = PlusJakartaSans,
                        fontSize = 13.sp,
                        color = ArtosColors.TextMuted
                    )
                },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArtosColors.PrimaryGreen,
                    unfocusedBorderColor = ArtosColors.Border,
                    focusedContainerColor = ArtosColors.Background,
                    unfocusedContainerColor = ArtosColors.Background
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText!!,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = ArtosColors.DangerRed
            )
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isEditMode && onDelete != null) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtosColors.DangerRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(
                        text = "Hapus",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(
                        text = "Batal",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = ArtosColors.TextPrimary
                    )
                }
            }

            Button(
                onClick = {
                    val amount = CurrencyUtils.parseLongAmount(nominalText)
                    if (amount == null || amount <= 0) {
                        errorText = "Masukkan nominal yang valid"
                        return@Button
                    }
                    val isoDate = DateUtils.toIsoDate(year, month0 + 1, day)
                    onSave(selectedType, amount, selectedCategory, noteText.trim(), isoDate, selectedWalletId)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ArtosColors.PrimaryGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text(
                    text = "Simpan",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }

    if (showDeleteDialog && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Hapus Transaksi?",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = ArtosColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Transaksi yang dihapus tidak dapat dikembalikan.",
                    fontFamily = PlusJakartaSans,
                    color = ArtosColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(
                        text = "Hapus",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = ArtosColors.DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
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
private fun TypeSegmentButton(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .alpha(if (enabled || selected) 1f else 0.5f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) ArtosColors.SoftGreen else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            color = if (selected) ArtosColors.PrimaryGreen else ArtosColors.TextPrimary
        )
    }
}
