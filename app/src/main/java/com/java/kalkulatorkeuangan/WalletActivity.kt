package com.java.kalkulatorkeuangan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.java.kalkulatorkeuangan.core.WalletRepository
import com.java.kalkulatorkeuangan.ui.components.finishDetailScreen
import com.java.kalkulatorkeuangan.ui.components.installBackAnimation
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import com.java.kalkulatorkeuangan.ui.wallet.WalletScreen
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

class WalletActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val walletRepository = WalletRepository(this)
        installBackAnimation(isModal = false)

        setContent {
            ArtosTheme {
                var overview by remember { mutableStateOf(walletRepository.getWalletOverview()) }

                WalletScreen(
                    overview = overview,
                    onBack = { finishDetailScreen() },
                    onCreateWallet = { name, type, initBal ->
                        val res = walletRepository.createWallet(name, type, initBal)
                        if (res.success) {
                            overview = walletRepository.getWalletOverview()
                            Toast.makeText(this@WalletActivity, "Dompet berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@WalletActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onUpdateWallet = { id, name, type, initBal ->
                        val res = walletRepository.updateWallet(id, name, type, initBal)
                        if (res.success) {
                            overview = walletRepository.getWalletOverview()
                            Toast.makeText(this@WalletActivity, "Dompet diperbarui", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@WalletActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDeleteWallet = { id ->
                        val res = walletRepository.deleteWallet(id)
                        if (res.success) {
                            overview = walletRepository.getWalletOverview()
                            Toast.makeText(this@WalletActivity, "Dompet dihapus", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@WalletActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onTransfer = { srcId, dstId, amount, note ->
                        val today = Calendar.getInstance()
                        val isoDate = DateUtils.toIsoDate(
                            today.get(Calendar.YEAR),
                            today.get(Calendar.MONTH) + 1,
                            today.get(Calendar.DAY_OF_MONTH)
                        )
                        val res = walletRepository.transferBetweenWallets(srcId, dstId, amount, note, isoDate)
                        if (res.success) {
                            overview = walletRepository.getWalletOverview()
                            Toast.makeText(this@WalletActivity, "Transfer berhasil", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@WalletActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}
