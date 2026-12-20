package com.java.kalkulatorkeuangan

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.core.BudgetRepository
import com.java.kalkulatorkeuangan.core.TransactionRepository
import com.java.kalkulatorkeuangan.ui.budget.BudgetScreen
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
import com.java.kalkulatorkeuangan.ui.components.navigateToBottomTab
import com.java.kalkulatorkeuangan.ui.components.openModalScreen
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import java.util.Calendar

class BudgetActivity : AppCompatActivity() {

    private lateinit var transactionRepository: TransactionRepository
    private lateinit var budgetRepository: BudgetRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        transactionRepository = TransactionRepository(this)
        budgetRepository = BudgetRepository(this)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToBottomTab(ArtosTab.BUDGET, ArtosTab.HOME, HomeActivity::class.java)
            }
        })

        setContent {
            ArtosTheme {
                var summary by remember { mutableStateOf(loadBudgetSummary()) }
                var categoryBudgets by remember { mutableStateOf(loadCategoryBudgets()) }
                val lifecycleOwner = LocalLifecycleOwner.current

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            summary = loadBudgetSummary()
                            categoryBudgets = loadCategoryBudgets()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                BudgetScreen(
                    summary = summary,
                    categoryBudgets = categoryBudgets,
                    onSaveBudget = { newAmount ->
                        val now = Calendar.getInstance()
                        val saved = budgetRepository.setBudget(
                            now.get(Calendar.MONTH) + 1,
                            now.get(Calendar.YEAR),
                            newAmount
                        )
                        if (saved) {
                            summary = loadBudgetSummary()
                            Toast.makeText(this@BudgetActivity, "Budget berhasil diperbarui", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@BudgetActivity, "Gagal memperbarui budget", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSaveCategoryBudget = { category, amount ->
                        val now = Calendar.getInstance()
                        val saved = budgetRepository.setCategoryBudget(
                            now.get(Calendar.MONTH) + 1,
                            now.get(Calendar.YEAR),
                            category,
                            amount
                        )
                        if (saved) {
                            categoryBudgets = loadCategoryBudgets()
                            Toast.makeText(this@BudgetActivity, "Budget $category disimpan", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@BudgetActivity, "Gagal menyimpan budget kategori", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDeleteCategoryBudget = { id ->
                        val deleted = budgetRepository.deleteCategoryBudget(id)
                        if (deleted) {
                            categoryBudgets = loadCategoryBudgets()
                            Toast.makeText(this@BudgetActivity, "Budget kategori dihapus", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@BudgetActivity, "Gagal menghapus budget kategori", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onConfirmResetSaldo = {
                        transactionRepository.resetTransactions()
                        summary = loadBudgetSummary()
                        categoryBudgets = loadCategoryBudgets()
                        Toast.makeText(this@BudgetActivity, "Saldo berhasil direset", Toast.LENGTH_SHORT).show()
                    },
                    onNavigateHome = {
                        navigateToBottomTab(ArtosTab.BUDGET, ArtosTab.HOME, HomeActivity::class.java)
                    },
                    onNavigatePengeluaran = {
                        navigateToBottomTab(ArtosTab.BUDGET, ArtosTab.PENGELUARAN, PengeluaranActivity::class.java)
                    },
                    onNavigateRiwayat = {
                        navigateToBottomTab(ArtosTab.BUDGET, ArtosTab.RIWAYAT, RiwayatActivity::class.java)
                    },
                    onAddTransaction = {
                        openModalScreen(Intent(this@BudgetActivity, TambahTransaksiActivity::class.java))
                    }
                )
            }
        }
    }

    private fun loadBudgetSummary(): ArtosModels.BudgetSummary {
        val now = Calendar.getInstance()
        return budgetRepository.getBudgetSummary(now.get(Calendar.MONTH) + 1, now.get(Calendar.YEAR))
    }

    private fun loadCategoryBudgets(): List<ArtosModels.CategoryBudgetItem> {
        val now = Calendar.getInstance()
        return budgetRepository.getCategoryBudgets(now.get(Calendar.MONTH) + 1, now.get(Calendar.YEAR))
    }
}
