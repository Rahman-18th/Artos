package com.java.kalkulatorkeuangan

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.java.kalkulatorkeuangan.core.TransactionRepository
import com.java.kalkulatorkeuangan.ui.riwayat.RiwayatScreen
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme

class RiwayatActivity : AppCompatActivity() {

    private lateinit var transactionRepository: TransactionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        transactionRepository = TransactionRepository(this)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                openBottomNavActivity(HomeActivity::class.java)
            }
        })

        setContent {
            ArtosTheme {
                var searchQuery by remember { mutableStateOf("") }
                var selectedCategory by remember { mutableStateOf("Semua") }
                var transactions by remember {
                    mutableStateOf(
                        transactionRepository.filterTransactions(selectedCategory, searchQuery).toList()
                    )
                }

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner, selectedCategory, searchQuery) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            transactions = transactionRepository
                                .filterTransactions(selectedCategory, searchQuery)
                                .toList()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                RiwayatScreen(
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    transactions = transactions,
                    onSearchQueryChange = { q ->
                        searchQuery = q
                        transactions = transactionRepository
                            .filterTransactions(selectedCategory, q)
                            .toList()
                    },
                    onSelectCategory = { cat ->
                        selectedCategory = cat
                        transactions = transactionRepository
                            .filterTransactions(cat, searchQuery)
                            .toList()
                    },
                    onTransactionClick = { tx ->
                        val intent = Intent(this@RiwayatActivity, UpdateTransaksiActivity::class.java)
                        intent.putExtra(UpdateTransaksiActivity.EXTRA_TRANSACTION_ID, tx.id)
                        startActivity(intent)
                    },
                    onNavigateHome = { openBottomNavActivity(HomeActivity::class.java) },
                    onNavigatePengeluaran = { openBottomNavActivity(PengeluaranActivity::class.java) },
                    onNavigateBudget = { openBottomNavActivity(BudgetActivity::class.java) },
                    onAddTransaction = {
                        startActivity(Intent(applicationContext, TambahTransaksiActivity::class.java))
                    }
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun openBottomNavActivity(destination: Class<*>) {
        startActivity(Intent(applicationContext, destination))
        overridePendingTransition(0, 0)
        finish()
    }
}
