package com.java.kalkulatorkeuangan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.java.kalkulatorkeuangan.core.SavingGoalRepository
import com.java.kalkulatorkeuangan.ui.components.finishDetailScreen
import com.java.kalkulatorkeuangan.ui.components.installBackAnimation
import com.java.kalkulatorkeuangan.ui.goals.SavingGoalScreen
import com.java.kalkulatorkeuangan.ui.theme.ArtosTheme
import com.java.kalkulatorkeuangan.utils.DateUtils
import java.util.Calendar

class SavingGoalActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val goalRepository = SavingGoalRepository(this)
        installBackAnimation(isModal = false)

        setContent {
            ArtosTheme {
                var goals by remember { mutableStateOf(goalRepository.getSavingGoals()) }

                SavingGoalScreen(
                    goals = goals,
                    onBack = { finishDetailScreen() },
                    onCreateGoal = { name, targetAmount, targetDate ->
                        val res = goalRepository.createSavingGoal(name, targetAmount, targetDate)
                        if (res.success) {
                            goals = goalRepository.getSavingGoals()
                            Toast.makeText(this@SavingGoalActivity, "Target tabungan dibuat", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@SavingGoalActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDepositToGoal = { goalId, amount, note ->
                        val today = Calendar.getInstance()
                        val isoDate = DateUtils.toIsoDate(
                            today.get(Calendar.YEAR),
                            today.get(Calendar.MONTH) + 1,
                            today.get(Calendar.DAY_OF_MONTH)
                        )
                        val res = goalRepository.depositToGoal(goalId, amount, note, isoDate)
                        if (res.success) {
                            goals = goalRepository.getSavingGoals()
                            Toast.makeText(this@SavingGoalActivity, "Setoran berhasil dicatat", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@SavingGoalActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onLoadDeposits = { goalId -> goalRepository.getGoalDeposits(goalId) },
                    onDeleteGoal = { goalId ->
                        val res = goalRepository.deleteSavingGoal(goalId)
                        if (res.success) {
                            goals = goalRepository.getSavingGoals()
                            Toast.makeText(this@SavingGoalActivity, "Target tabungan dihapus", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@SavingGoalActivity, res.errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}
