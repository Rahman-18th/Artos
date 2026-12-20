package com.java.kalkulatorkeuangan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.java.kalkulatorkeuangan.core.TransactionRepository
import com.java.kalkulatorkeuangan.core.WalletRepository
import com.java.kalkulatorkeuangan.ui.components.finishModalScreen
import com.java.kalkulatorkeuangan.ui.components.installBackAnimation
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import com.java.kalkulatorkeuangan.ui.transaction.TransactionFormScreen
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import java.util.Calendar

class TambahTransaksiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val transactionRepository = TransactionRepository(this)
        val walletRepository = WalletRepository(this)
        val wallets = walletRepository.getWalletOverview().wallets
        val defaultWalletId = wallets.firstOrNull()?.id ?: 1L
        val today = Calendar.getInstance()
        installBackAnimation(isModal = true)

        setContent {
            ArtosTheme {
                TransactionFormScreen(
                    screenTitle = "Tambah Transaksi",
                    isEditMode = false,
                    wallets = wallets,
                    initialWalletId = defaultWalletId,
                    initialType = CategoryUtils.TYPE_PENGELUARAN,
                    initialAmount = null,
                    initialCategory = CategoryUtils.CATEGORY_MAKANAN,
                    initialNote = "",
                    initialYear = today.get(Calendar.YEAR),
                    initialMonth0Based = today.get(Calendar.MONTH),
                    initialDay = today.get(Calendar.DAY_OF_MONTH),
                    onSave = { type, amount, category, note, isoDate, walletId ->
                        val ok = transactionRepository.insertTransaction(
                            type, amount, category, note, isoDate, walletId
                        )
                        if (ok) {
                            Toast.makeText(this@TambahTransaksiActivity, "Berhasil disimpan", Toast.LENGTH_SHORT).show()
                            finishModalScreen()
                        } else {
                            Toast.makeText(this@TambahTransaksiActivity, "Gagal menyimpan", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCancel = { finishModalScreen() }
                )
            }
        }
    }
}
