package com.java.kalkulatorkeuangan

import android.content.Intent
import android.os.Bundle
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
import com.java.kalkulatorkeuangan.core.BudgetRepository
import com.java.kalkulatorkeuangan.core.ProfileRepository
import com.java.kalkulatorkeuangan.core.RecurringRepository
import com.java.kalkulatorkeuangan.core.SavingGoalRepository
import com.java.kalkulatorkeuangan.core.TransactionRepository
import com.java.kalkulatorkeuangan.core.WalletRepository
import com.java.kalkulatorkeuangan.ui.home.HomeScreen
import com.java.kalkulatorkeuangan.ui.home.HomeUiState
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

class HomeActivity : AppCompatActivity() {

    private lateinit var session: SessionManager
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var budgetRepository: BudgetRepository
    private lateinit var walletRepository: WalletRepository
    private lateinit var savingGoalRepository: SavingGoalRepository
    private lateinit var recurringRepository: RecurringRepository
    private lateinit var profileRepository: ProfileRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        if (!session.isLoggedIn) {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
            return
        }

        transactionRepository = TransactionRepository(this)
        budgetRepository = BudgetRepository(this)
        walletRepository = WalletRepository(this)
        savingGoalRepository = SavingGoalRepository(this)
        recurringRepository = RecurringRepository(this)
        profileRepository = ProfileRepository(this)

        setContent {
            ArtosTheme {
                var uiState by remember { mutableStateOf(loadDashboardState()) }
                val lifecycleOwner = LocalLifecycleOwner.current

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            uiState = loadDashboardState()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                HomeScreen(
                    uiState = uiState,
                    onNavigatePengeluaran = { openBottomNavActivity(PengeluaranActivity::class.java) },
                    onNavigateBudget = { openBottomNavActivity(BudgetActivity::class.java) },
                    onNavigateRiwayat = { openBottomNavActivity(RiwayatActivity::class.java) },
                    onOpenWallets = {
                        startActivity(Intent(applicationContext, WalletActivity::class.java))
                    },
                    onOpenGoals = {
                        startActivity(Intent(applicationContext, SavingGoalActivity::class.java))
                    },
                    onOpenRecurring = {
                        startActivity(Intent(applicationContext, RecurringActivity::class.java))
                    },
                    onOpenSettings = {
                        startActivity(Intent(applicationContext, SettingsActivity::class.java))
                    },
                    onAddTransaction = {
                        startActivity(Intent(applicationContext, TambahTransaksiActivity::class.java))
                    },
                    onConfirmLogout = {
                        session.logout()
                        val intent = Intent(this@HomeActivity, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }

    private fun loadDashboardState(): HomeUiState {
        val currentDate = Calendar.getInstance()
        val currentMonth = currentDate.get(Calendar.MONTH) + 1
        val currentYear = currentDate.get(Calendar.YEAR)
        val todayIso = DateUtils.toIsoDate(
            currentYear,
            currentMonth,
            currentDate.get(Calendar.DAY_OF_MONTH)
        )

        recurringRepository.processDueRecurring(todayIso)
        budgetRepository.getBudgetSummary(currentMonth, currentYear)
        val summary = transactionRepository.getDashboardSummary(currentMonth, currentYear)
        val wallets = walletRepository.getWalletOverview().wallets
        val goals = savingGoalRepository.getSavingGoals()
        val activeRecurringCount = recurringRepository.getRecurringTransactions().count { it.isActive }
        val profile = profileRepository.getProfile()

        return HomeUiState(
            username = session.username,
            profile = profile,
            monthYearLabel = DateUtils.formatIndonesianMonthYear(currentDate),
            fullDateLabel = DateUtils.formatFullDate(currentDate),
            summary = summary,
            wallets = wallets,
            goals = goals,
            activeRecurringCount = activeRecurringCount
        )
    }

    @Suppress("DEPRECATION")
    private fun openBottomNavActivity(destination: Class<*>) {
        startActivity(Intent(applicationContext, destination))
        overridePendingTransition(0, 0)
        finish()
    }
}
