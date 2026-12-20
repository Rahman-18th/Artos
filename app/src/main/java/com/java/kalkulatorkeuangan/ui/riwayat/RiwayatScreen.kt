package com.java.kalkulatorkeuangan.ui.riwayat

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.Transaction
import com.java.kalkulatorkeuangan.ui.components.ArtosBottomBar
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
import com.java.kalkulatorkeuangan.ui.components.artosScaleClick
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.RobotoNumbers
import com.java.kalkulatorkeuangan.ui.theme.artosTextFieldColors
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.CurrencyUtils
import com.java.kalkulatorkeuangan.utils.DateUtils

private val RIWAYAT_FILTER_CHIPS = listOf(
    "Semua",
    "Pemasukan",
    "Transfer",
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

private sealed interface RiwayatRow {
    data class Header(val title: String) : RiwayatRow
    data class Item(val transaction: Transaction) : RiwayatRow
}

@Composable
fun RiwayatScreen(
    searchQuery: String,
    selectedCategory: String,
    transactions: List<Transaction>,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigatePengeluaran: () -> Unit,
    onNavigateBudget: () -> Unit,
    onAddTransaction: () -> Unit
) {
    val s = artosStrings
    val groupedRows = remember(transactions) {
        val list = mutableListOf<RiwayatRow>()
        var currentKey = ""
        for (tx in transactions) {
            val parsed = DateUtils.parseDate(tx.date)
            val key = if (parsed.valid) parsed.toIso() else "invalid"
            if (key != currentKey) {
                currentKey = key
                list.add(RiwayatRow.Header(DateUtils.formatGroupHeader(parsed)))
            }
            list.add(RiwayatRow.Item(tx))
        }
        list
    }

    Scaffold(
        containerColor = ArtosColors.Background,
        bottomBar = {
            ArtosBottomBar(
                activeTab = ArtosTab.RIWAYAT,
                onSelectHome = onNavigateHome,
                onSelectPengeluaran = onNavigatePengeluaran,
                onSelectBudget = onNavigateBudget,
                onSelectRiwayat = {},
                onAddClick = onAddTransaction
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp)
            ) {
                Text(
                    text = s.historyTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = ArtosColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = s.searchPlaceholder,
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp,
                            color = ArtosColors.TextMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = artosTextFieldColors(containerColor = ArtosColors.CardSurface),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                items(RIWAYAT_FILTER_CHIPS) { chip ->
                    val active = chip == selectedCategory
                    val chipBg by animateColorAsState(
                        targetValue = if (active) ArtosColors.PrimaryGreen else ArtosColors.CardSurface,
                        animationSpec = tween(180),
                        label = "filterChipBg"
                    )
                    Box(
                        modifier = Modifier
                            .artosScaleClick { onSelectCategory(chip) }
                            .clip(RoundedCornerShape(50))
                            .background(chipBg)
                            .border(
                                1.dp,
                                if (active) ArtosColors.PrimaryGreen else ArtosColors.Border,
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = s.translateCategory(chip),
                            fontFamily = PlusJakartaSans,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (active) ArtosColors.OnPrimary else ArtosColors.TextSecondary
                        )
                    }
                }
            }

            if (groupedRows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.emptyFilteredHistory,
                        fontFamily = PlusJakartaSans,
                        fontSize = 14.sp,
                        color = ArtosColors.TextMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(groupedRows) { row ->
                        when (row) {
                            is RiwayatRow.Header -> {
                                Text(
                                    text = row.title,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = ArtosColors.TextMuted,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                                )
                            }
                            is RiwayatRow.Item -> {
                                RiwayatTransactionCard(
                                    transaction = row.transaction,
                                    onClick = { onTransactionClick(row.transaction) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RiwayatTransactionCard(
    transaction: Transaction,
    onClick: () -> Unit
) {
    val s = artosStrings
    val isIncome = CategoryUtils.TYPE_PEMASUKAN.equals(transaction.type, ignoreCase = true)
    val isTransfer = CategoryUtils.TYPE_TRANSFER.equals(transaction.type, ignoreCase = true)
    val rawCat = transaction.category.trim().ifEmpty { CategoryUtils.CATEGORY_LAINNYA }
    val displayCategory = s.translateCategory(rawCat)
    val note = transaction.note.trim().ifEmpty { displayCategory }
    val iconRes = CategoryUtils.getTransactionIconRes(rawCat, transaction.type)
    val amountText = if (isTransfer) {
        "⇄ ${CurrencyUtils.formatRupiah(transaction.amount)}"
    } else {
        CurrencyUtils.formatSignedTransaction(transaction.amount, isIncome)
    }
    val amountColor = when {
        isTransfer -> if (ArtosColors.IsDark) Color(0xFF6BB5FF) else Color(0xFF0053A4)
        isIncome -> ArtosColors.PrimaryGreen
        else -> ArtosColors.DangerRed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .artosScaleClick(pressedScale = 0.98f, onClick = onClick)
            .clip(RoundedCornerShape(14.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(14.dp))
            .padding(14.dp),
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
                contentDescription = displayCategory,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = note,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = ArtosColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = displayCategory,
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
