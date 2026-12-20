package com.java.kalkulatorkeuangan

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.java.kalkulatorkeuangan.core.TransactionRepository
import com.java.kalkulatorkeuangan.ui.components.ArtosTab
import com.java.kalkulatorkeuangan.ui.components.navigateToBottomTab
import com.java.kalkulatorkeuangan.ui.components.openModalScreen
import com.java.kalkulatorkeuangan.ui.pengeluaran.PengeluaranScreen
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

class PengeluaranActivity : AppCompatActivity() {

    private lateinit var transactionRepository: TransactionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        transactionRepository = TransactionRepository(this)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToBottomTab(ArtosTab.PENGELUARAN, ArtosTab.HOME, HomeActivity::class.java)
            }
        })

        setContent {
            ArtosTheme {
                val initialCal = remember { Calendar.getInstance() }
                var selectedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH) + 1) }
                var selectedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
                var analysis by remember {
                    mutableStateOf(transactionRepository.getExpenseAnalysis(selectedMonth, selectedYear))
                }
                var insights by remember {
                    mutableStateOf(transactionRepository.getFinancialInsights(selectedMonth, selectedYear))
                }

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner, selectedMonth, selectedYear) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            analysis = transactionRepository.getExpenseAnalysis(selectedMonth, selectedYear)
                            insights = transactionRepository.getFinancialInsights(selectedMonth, selectedYear)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                val displayCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, selectedYear)
                    set(Calendar.MONTH, selectedMonth - 1)
                    set(Calendar.DAY_OF_MONTH, 1)
                }

                PengeluaranScreen(
                    selectedMonth1Based = selectedMonth,
                    selectedYear = selectedYear,
                    monthLabel = DateUtils.formatIndonesianMonthYear(displayCal),
                    analysis = analysis,
                    insights = insights,
                    onSelectMonthYear = { m, y ->
                        selectedMonth = m
                        selectedYear = y
                        analysis = transactionRepository.getExpenseAnalysis(m, y)
                        insights = transactionRepository.getFinancialInsights(m, y)
                    },
                    onNavigateHome = {
                        navigateToBottomTab(ArtosTab.PENGELUARAN, ArtosTab.HOME, HomeActivity::class.java)
                    },
                    onNavigateBudget = {
                        navigateToBottomTab(ArtosTab.PENGELUARAN, ArtosTab.BUDGET, BudgetActivity::class.java)
                    },
                    onNavigateRiwayat = {
                        navigateToBottomTab(ArtosTab.PENGELUARAN, ArtosTab.RIWAYAT, RiwayatActivity::class.java)
                    },
                    onAddTransaction = {
                        openModalScreen(Intent(this@PengeluaranActivity, TambahTransaksiActivity::class.java))
                    }
                )
            }
        }
    }
}
