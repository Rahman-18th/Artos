package com.java.kalkulatorkeuangan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.java.kalkulatorkeuangan.core.TransactionRepository
import com.java.kalkulatorkeuangan.core.WalletRepository
import com.java.kalkulatorkeuangan.ui.components.finishDetailScreen
import com.java.kalkulatorkeuangan.ui.components.installBackAnimation
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import com.java.kalkulatorkeuangan.ui.transaction.TransactionFormScreen
import com.java.kalkulatorkeuangan.utils.CategoryUtils
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

class UpdateTransaksiActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TRANSACTION_ID = "transaction_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val transactionId = intent.getIntExtra(EXTRA_TRANSACTION_ID, -1)
        if (transactionId <= 0) {
            Toast.makeText(this, "Transaksi tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val transactionRepository = TransactionRepository(this)
        val walletRepository = WalletRepository(this)
        val wallets = walletRepository.getWalletOverview().wallets
        val tx = transactionRepository.getTransactionById(transactionId)
        if (tx == null) {
            Toast.makeText(this, "Transaksi tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val parsedDate = DateUtils.parseDate(tx.date)
        val fallback = Calendar.getInstance()
        val initYear = if (parsedDate.valid) parsedDate.year else fallback.get(Calendar.YEAR)
        val initMonth0 = if (parsedDate.valid) parsedDate.month - 1 else fallback.get(Calendar.MONTH)
        val initDay = if (parsedDate.valid) parsedDate.day else fallback.get(Calendar.DAY_OF_MONTH)
        val initType = if (CategoryUtils.TYPE_PEMASUKAN == tx.type) {
            CategoryUtils.TYPE_PEMASUKAN
        } else {
            CategoryUtils.TYPE_PENGELUARAN
        }
        val initCategory = if (initType == CategoryUtils.TYPE_PEMASUKAN) {
            CategoryUtils.CATEGORY_PEMASUKAN
        } else {
            tx.category.ifBlank { CategoryUtils.CATEGORY_LAINNYA }
        }
        installBackAnimation(isModal = false)

        setContent {
            ArtosTheme {
                TransactionFormScreen(
                    screenTitle = "Edit Transaksi",
                    isEditMode = true,
                    wallets = wallets,
                    initialWalletId = tx.walletId,
                    initialType = initType,
                    initialAmount = tx.amount,
                    initialCategory = initCategory,
                    initialNote = tx.note,
                    initialYear = initYear,
                    initialMonth0Based = initMonth0,
                    initialDay = initDay,
                    onSave = { type, amount, category, note, isoDate, walletId ->
                        val ok = transactionRepository.updateTransaction(
                            transactionId, type, amount, category, note, isoDate, walletId
                        )
                        if (ok) {
                            Toast.makeText(this@UpdateTransaksiActivity, "Transaksi berhasil diperbarui", Toast.LENGTH_SHORT).show()
                            setResult(RESULT_OK)
                            finishDetailScreen()
                        } else {
                            Toast.makeText(this@UpdateTransaksiActivity, "Gagal memperbarui transaksi", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCancel = { finishDetailScreen() },
                    onDelete = {
                        val ok = transactionRepository.deleteTransaction(transactionId)
                        if (ok) {
                            Toast.makeText(this@UpdateTransaksiActivity, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show()
                            setResult(RESULT_OK)
                            finishDetailScreen()
                        } else {
                            Toast.makeText(this@UpdateTransaksiActivity, "Gagal menghapus transaksi", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}
