package com.java.kalkulatorkeuangan.ui.transaction

import android.app.DatePickerDialog
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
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
import com.java.kalkulatorkeuangan.ui.components.ArtosEntrance
import com.java.kalkulatorkeuangan.ui.components.artosScaleClick
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.ui.theme.artosTextFieldColors
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import com.java.kalkulatorkeuangan.utils.DateUtils

private data class CategoryTile(
    val name: String,
    @param:DrawableRes val activeIcon: Int,
    @param:DrawableRes val inactiveIcon: Int,
    val accentColor: Color
)

private val ALL_CATEGORY_TILES = listOf(
    CategoryTile(CategoryUtils.CATEGORY_PEMASUKAN, R.drawable.ic_category_income_active, R.drawable.ic_category_income_inactive, Color(0xFF2E7D32)),
    CategoryTile(CategoryUtils.CATEGORY_MAKANAN, R.drawable.ic_category_food_active, R.drawable.ic_category_food_inactive, Color(0xFFE65100)),
    CategoryTile("Camilan", R.drawable.ic_category_snack_active, R.drawable.ic_category_snack_inactive, Color(0xFF0277BD)),
    CategoryTile("Belanja", R.drawable.ic_category_shopping_active, R.drawable.ic_category_shopping_inactive, Color(0xFF7B1FA2)),
    CategoryTile("Tagihan", R.drawable.ic_category_bill_active, R.drawable.ic_category_bill_inactive, Color(0xFFC62828)),
    CategoryTile("Kesehatan", R.drawable.ic_category_health_active, R.drawable.ic_category_health_inactive, Color(0xFF00897B)),
    CategoryTile("Edukasi", R.drawable.ic_category_education_active, R.drawable.ic_category_education_inactive, Color(0xFF1565C0)),
    CategoryTile("Hiburan", R.drawable.ic_category_entertainment_active, R.drawable.ic_category_entertainment_inactive, Color(0xFFD81B60)),
    CategoryTile("Tabungan", R.drawable.ic_category_savings_active, R.drawable.ic_category_savings_inactive, Color(0xFFF9A825)),
    CategoryTile("Sewa Kos", R.drawable.ic_category_house_active, R.drawable.ic_category_house_inactive, Color(0xFF5E35B1)),
    CategoryTile(CategoryUtils.CATEGORY_LAINNYA, R.drawable.ic_category_other_active, R.drawable.ic_category_other_inactive, Color(0xFF546E7A)),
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
    val s = artosStrings
    val isDark = ArtosColors.IsDark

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

    val localizedTitle = if (isEditMode) s.editTransactionTitle else s.addTransactionTitle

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
            text = if (screenTitle.isNotBlank()) localizedTitle else screenTitle,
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
                label = s.expense,
                selected = selectedType == CategoryUtils.TYPE_PENGELUARAN,
                activeBg = ArtosColors.SoftRed,
                activeText = ArtosColors.DangerRed,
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
                label = s.income,
                selected = selectedType == CategoryUtils.TYPE_PEMASUKAN,
                activeBg = ArtosColors.SoftGreen,
                activeText = ArtosColors.PrimaryGreen,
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
                text = s.nominalLabel,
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
                colors = artosTextFieldColors(),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_vec_wallet),
                        contentDescription = null,
                        tint = ArtosColors.PrimaryGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.walletLabel,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = ArtosColors.TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(wallets, key = { it.id }) { wallet ->
                        val active = wallet.id == selectedWalletId
                        Box(
                            modifier = Modifier
                                .artosScaleClick { selectedWalletId = wallet.id }
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                .border(
                                    1.dp,
                                    if (active) ArtosColors.PrimaryGreen else ArtosColors.Border,
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = wallet.name,
                                fontFamily = PlusJakartaSans,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary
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
                .artosScaleClick(pressedScale = 0.98f, onClick = openDatePicker)
                .clip(RoundedCornerShape(14.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_calendar_input),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(ArtosColors.PrimaryGreen),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.dateLabel,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = ArtosColors.TextMuted
                )
            }
            Text(
                text = DateUtils.formatDisplayDateShortYear(year, month0, day),
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = ArtosColors.PrimaryGreen
            )
        }

        // Colorful Category Selector Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = s.categoryLabel,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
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
                        val tileBg by animateColorAsState(
                            targetValue = when {
                                isSelected -> tile.accentColor.copy(alpha = if (isDark) 0.36f else 0.22f)
                                isAllowed -> tile.accentColor.copy(alpha = if (isDark) 0.16f else 0.09f)
                                else -> Color.Transparent
                            },
                            animationSpec = tween(180),
                            label = "catTileBg"
                        )
                        val tileScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.04f else 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "catTileScale"
                        )
                        val tileBorder = when {
                            isSelected -> tile.accentColor
                            isAllowed -> tile.accentColor.copy(alpha = if (isDark) 0.45f else 0.28f)
                            else -> ArtosColors.Border
                        }
                        val labelColor = when {
                            isSelected -> if (isDark) ArtosColors.TextPrimary else tile.accentColor
                            else -> ArtosColors.TextPrimary
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = tileScale
                                    scaleY = tileScale
                                }
                                .alpha(if (isAllowed) 1f else 0.35f)
                                .artosScaleClick(enabled = isAllowed) {
                                    selectedCategory = tile.name
                                    if (!isEditMode) {
                                        selectedType = if (tile.name == CategoryUtils.CATEGORY_PEMASUKAN) {
                                            CategoryUtils.TYPE_PEMASUKAN
                                        } else {
                                            CategoryUtils.TYPE_PENGELUARAN
                                        }
                                    }
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(tileBg)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = tileBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) tile.accentColor.copy(alpha = 0.28f)
                                        else Color.White.copy(alpha = if (isDark) 0.14f else 0.78f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = if (isAllowed) tile.activeIcon else tile.inactiveIcon
                                    ),
                                    contentDescription = tile.name,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = s.translateCategory(tile.name),
                                fontFamily = PlusJakartaSans,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = labelColor,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_notes_input),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(ArtosColors.TextSecondary),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = s.optionalNote,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = ArtosColors.TextMuted
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = artosTextFieldColors(),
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
                        text = s.delete,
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
                        text = s.cancel,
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArtosColors.PrimaryGreen,
                    contentColor = ArtosColors.OnPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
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

    if (showDeleteDialog && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = ArtosColors.CardSurface,
            title = {
                Text(
                    text = s.deleteTxConfirmTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = ArtosColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = s.deleteTxConfirmMsg,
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
                        text = s.delete,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = ArtosColors.DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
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
private fun TypeSegmentButton(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeText: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val segBg by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        animationSpec = tween(180),
        label = "typeSegBg"
    )
    Box(
        modifier = modifier
            .alpha(if (enabled || selected) 1f else 0.5f)
            .artosScaleClick(enabled = enabled, onClick = onClick)
            .clip(RoundedCornerShape(10.dp))
            .background(segBg)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            color = if (selected) activeText else ArtosColors.TextPrimary
        )
    }
}
