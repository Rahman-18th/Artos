package com.java.kalkulatorkeuangan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.java.kalkulatorkeuangan.core.RecurringRepository
import com.java.kalkulatorkeuangan.core.WalletRepository
import com.java.kalkulatorkeuangan.ui.components.finishDetailScreen
import com.java.kalkulatorkeuangan.ui.components.installBackAnimation
import com.java.kalkulatorkeuangan.ui.recurring.RecurringScreen
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

class RecurringActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val recurringRepository = RecurringRepository(this)
        val walletRepository = WalletRepository(this)
        val wallets = walletRepository.getWalletOverview().wallets
        installBackAnimation(isModal = false)

        setContent {
            ArtosTheme {
                var items by remember { mutableStateOf(recurringRepository.getRecurringTransactions()) }

                RecurringScreen(
                    items = items,
                    wallets = wallets,
                    onBack = { finishDetailScreen() },
                    onCreate = { type, amount, category, note, walletId, frequency, nextDueIso ->
                        val res = recurringRepository.createRecurring(
                            type, amount, category, note, walletId, frequency, nextDueIso
                        )
                        if (res.success) {
                            items = recurringRepository.getRecurringTransactions()
                            Toast.makeText(this@RecurringActivity, "Jadwal berulang disimpan", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@RecurringActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onToggle = { id, active ->
                        recurringRepository.toggleRecurring(id, active)
                        items = recurringRepository.getRecurringTransactions()
                    },
                    onDelete = { id ->
                        val res = recurringRepository.deleteRecurring(id)
                        if (res.success) {
                            items = recurringRepository.getRecurringTransactions()
                            Toast.makeText(this@RecurringActivity, "Jadwal berulang dihapus", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onProcessDueNow = {
                        val today = Calendar.getInstance()
                        val todayIso = DateUtils.toIsoDate(
                            today.get(Calendar.YEAR),
                            today.get(Calendar.MONTH) + 1,
                            today.get(Calendar.DAY_OF_MONTH)
                        )
                        val count = recurringRepository.processDueRecurring(todayIso)
                        items = recurringRepository.getRecurringTransactions()
                        val msg = if (count > 0) {
                            "$count transaksi jatuh tempo berhasil dicatat"
                        } else {
                            "Tidak ada jadwal jatuh tempo hari ini"
                        }
                        Toast.makeText(this@RecurringActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}
