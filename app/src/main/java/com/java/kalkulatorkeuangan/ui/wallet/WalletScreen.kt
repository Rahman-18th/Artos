package com.java.kalkulatorkeuangan.ui.wallet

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

private val WALLET_TYPES = listOf("Cash", "Bank", "E-Wallet", "Lainnya")

@Composable
fun WalletScreen(
    overview: ArtosModels.WalletOverview,
    onBack: () -> Unit,
    onCreateWallet: (name: String, walletType: String, initialBalance: Long) -> Unit,
    onUpdateWallet: (id: Long, name: String, walletType: String, initialBalance: Long) -> Unit,
    onDeleteWallet: (id: Long) -> Unit,
    onTransfer: (sourceId: Long, destId: Long, amount: Long, note: String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<ArtosModels.Wallet?>(null) }
    var showTransferDialog by remember { mutableStateOf(false) }
    val s = artosStrings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtosColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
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
                    text = s.myWallets,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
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
                    text = s.addWalletBtn,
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
            // Total Assets Card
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
                        text = "${s.totalAssetsPrefix} (${overview.wallets.size})",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyUtils.formatRupiah(overview.totalAssets),
                        fontFamily = RobotoNumbers,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showTransferDialog = true },
                        enabled = overview.wallets.size >= 2,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF306D29)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (overview.wallets.size >= 2) {
                                s.transferBetweenWalletsBtn
                            } else {
                                s.needTwoWalletsHint
                            },
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    }
                }
            }

            item {
                Text(
                    text = s.walletListTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
            }

            items(overview.wallets, key = { it.id }) { wallet ->
                WalletItemCard(
                    wallet = wallet,
                    onClick = { editingWallet = wallet }
                )
            }
        }
    }

    if (showCreateDialog) {
        WalletEditorDialog(
            title = "Tambah Dompet Baru",
            initialName = "",
            initialType = "Bank",
            initialBalance = 0L,
            showDelete = false,
            onDismiss = { showCreateDialog = false },
            onSave = { name, type, initBal ->
                showCreateDialog = false
                onCreateWallet(name, type, initBal)
            }
        )
    }

    editingWallet?.let { wallet ->
        WalletEditorDialog(
            title = "Edit Dompet",
            initialName = wallet.name,
            initialType = wallet.walletType,
            initialBalance = wallet.initialBalance,
            showDelete = overview.wallets.size > 1,
            onDismiss = { editingWallet = null },
            onSave = { name, type, initBal ->
                editingWallet = null
                onUpdateWallet(wallet.id, name, type, initBal)
            },
            onDelete = {
                editingWallet = null
                onDeleteWallet(wallet.id)
            }
        )
    }

    if (showTransferDialog && overview.wallets.size >= 2) {
        TransferWalletDialog(
            wallets = overview.wallets,
            onDismiss = { showTransferDialog = false },
            onConfirmTransfer = { srcId, dstId, amount, note ->
                showTransferDialog = false
                onTransfer(srcId, dstId, amount, note)
            }
        )
    }
}

@Composable
private fun WalletItemCard(
    wallet: ArtosModels.Wallet,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .artosScaleClick(pressedScale = 0.98f, onClick = onClick)
            .clip(RoundedCornerShape(16.dp))
            .background(ArtosColors.CardSurface)
            .border(1.dp, ArtosColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = wallet.name,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ArtosColors.TextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ArtosColors.SoftGreen)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = wallet.walletType,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = ArtosColors.PrimaryGreen
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Saldo awal: ${CurrencyUtils.formatRupiah(wallet.initialBalance)}",
                fontFamily = PlusJakartaSans,
                fontSize = 11.sp,
                color = ArtosColors.TextMuted
            )
        }

        Text(
            text = CurrencyUtils.formatRupiah(wallet.currentBalance),
            fontFamily = RobotoNumbers,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = if (wallet.currentBalance < 0) ArtosColors.DangerRed else ArtosColors.PrimaryGreen
        )
    }
}

@Composable
private fun WalletEditorDialog(
    title: String,
    initialName: String,
    initialType: String,
    initialBalance: Long,
    showDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, initialBalance: Long) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val s = artosStrings
    var name by remember { mutableStateOf(initialName) }
    var selectedType by remember { mutableStateOf(if (initialType in WALLET_TYPES) initialType else "Cash") }
    var balanceText by remember {
        mutableStateOf(if (initialBalance == 0L) "" else CurrencyUtils.formatPlainNumber(initialBalance))
    }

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
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Dompet (mis. BCA, GoPay)", fontFamily = PlusJakartaSans) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(WALLET_TYPES) { wt ->
                        val active = wt == selectedType
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                .border(1.dp, if (active) ArtosColors.PrimaryGreen else ArtosColors.Border, RoundedCornerShape(50))
                                .clickable { selectedType = wt }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = wt,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { raw ->
                        val digits = CurrencyUtils.cleanNominalInput(raw)
                        balanceText = if (digits.isEmpty()) "" else CurrencyUtils.formatNominalInput(digits)
                    },
                    label = { Text("Saldo Awal (Opsional)", fontFamily = PlusJakartaSans) },
                    prefix = { Text("Rp ", fontFamily = RobotoNumbers) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = artosTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (showDelete && onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtosColors.DangerRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Hapus Dompet", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) {
                        val bal = CurrencyUtils.parseLongAmount(balanceText) ?: 0L
                        onSave(trimmed, selectedType, bal)
                    }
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
private fun TransferWalletDialog(
    wallets: List<ArtosModels.Wallet>,
    onDismiss: () -> Unit,
    onConfirmTransfer: (sourceId: Long, destId: Long, amount: Long, note: String) -> Unit
) {
    val s = artosStrings
    var sourceId by remember { mutableLongStateOf(wallets[0].id) }
    var destId by remember { mutableLongStateOf(wallets[1].id) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArtosColors.CardSurface,
        title = {
            Text(
                text = "Transfer Antar Dompet",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                color = ArtosColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Dari Dompet:", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ArtosColors.TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(wallets) { w ->
                        val active = w.id == sourceId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                .border(1.dp, if (active) ArtosColors.PrimaryGreen else ArtosColors.Border, RoundedCornerShape(50))
                                .clickable { sourceId = w.id; errorMsg = null }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(w.name, fontFamily = PlusJakartaSans, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, fontSize = 12.sp, color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary)
                        }
                    }
                }

                Text("Ke Dompet:", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ArtosColors.TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(wallets) { w ->
                        val active = w.id == destId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ArtosColors.PrimaryGreen else ArtosColors.Background)
                                .border(1.dp, if (active) ArtosColors.PrimaryGreen else ArtosColors.Border, RoundedCornerShape(50))
                                .clickable { destId = w.id; errorMsg = null }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(w.name, fontFamily = PlusJakartaSans, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, fontSize = 12.sp, color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary)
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
                    label = { Text("Nominal Transfer", fontFamily = PlusJakartaSans) },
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
                    if (sourceId == destId) {
                        errorMsg = "Dompet asal dan tujuan tidak boleh sama"
                        return@TextButton
                    }
                    val amount = CurrencyUtils.parseLongAmount(amountText)
                    if (amount == null || amount <= 0) {
                        errorMsg = "Masukkan nominal transfer yang valid"
                        return@TextButton
                    }
                    onConfirmTransfer(sourceId, destId, amount, noteText.trim())
                }
            ) {
                Text(s.transfer, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, color = ArtosColors.PrimaryGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, fontFamily = PlusJakartaSans, color = ArtosColors.TextMuted)
            }
        }
    )
}
