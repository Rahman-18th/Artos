package com.java.kalkulatorkeuangan;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.java.kalkulatorkeuangan.core.ArtosModels;
import com.java.kalkulatorkeuangan.core.BudgetRepository;
import com.java.kalkulatorkeuangan.core.TransactionRepository;
import com.java.kalkulatorkeuangan.utils.CategoryUtils;
import com.java.kalkulatorkeuangan.utils.CurrencyUtils;
import com.java.kalkulatorkeuangan.utils.DateUtils;

import java.util.Calendar;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private SessionManager session;
    private TransactionRepository transactionRepository;
    private BudgetRepository budgetRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        transactionRepository = new TransactionRepository(this);
        budgetRepository = new BudgetRepository(this);

        setContentView(R.layout.activity_home);

        updateDashboardData();
        setupCustomBottomNavigation();

        View fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), TambahTransaksiActivity.class)));

        setupLogout();
    }

    private void setupLogout() {
        ImageView btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v ->
                new AlertDialog.Builder(HomeActivity.this)
                        .setTitle("Logout")
                        .setMessage("Apakah Anda yakin ingin logout?")
                        .setPositiveButton("Logout", (dialog, which) -> {
                            session.logout();

                            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("Batal", null)
                        .show()
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (transactionRepository != null) {
            updateDashboardData();
        }
    }

    private void setupCustomBottomNavigation() {
        findViewById(R.id.navHomeButton).setOnClickListener(v -> {
            // Already on Home.
        });

        findViewById(R.id.navPengeluaranButton).setOnClickListener(v ->
                openBottomNavActivity(PengeluaranActivity.class));

        findViewById(R.id.navBudgetButton).setOnClickListener(v ->
                openBottomNavActivity(BudgetActivity.class));

        findViewById(R.id.navRiwayatButton).setOnClickListener(v ->
                openBottomNavActivity(RiwayatActivity.class));

        findViewById(R.id.btnRecentToRiwayat).setOnClickListener(v ->
                openBottomNavActivity(RiwayatActivity.class));
    }

    private void openBottomNavActivity(Class<?> destinationActivity) {
        startActivity(new Intent(getApplicationContext(), destinationActivity));
        overridePendingTransition(0, 0);
        finish();
    }

    private void updateDashboardData() {
        TextView tvNamaUser = findViewById(R.id.tvNamaUser);
        if (tvNamaUser != null) {
            tvNamaUser.setText("👋 Hai, " + session.getUsername() + "!");
        }

        Calendar currentDate = Calendar.getInstance();
        int currentMonth = currentDate.get(Calendar.MONTH) + 1;
        int currentYear = currentDate.get(Calendar.YEAR);

        // Ensure legacy budget preferences are migrated before dashboard summary reads budgets
        budgetRepository.getBudgetSummary(currentMonth, currentYear);
        ArtosModels.DashboardSummary summary =
                transactionRepository.getDashboardSummary(currentMonth, currentYear);

        TextView tvSaldo = findViewById(R.id.tvSaldo);
        TextView tvPemasukan = findViewById(R.id.tvPemasukan);
        TextView tvPengeluaran = findViewById(R.id.tvPengeluaran);
        TextView tvBulanSaldoBulanIni = findViewById(R.id.tvBulanSaldoBulanIni);
        TextView tvStatusSaldoBulanIni = findViewById(R.id.tvStatusSaldoBulanIni);
        TextView tvSaldoBulanIni = findViewById(R.id.tvSaldoBulanIni);

        tvSaldo.setText(CurrencyUtils.formatRupiah(summary.totalBalance));
        tvPemasukan.setText(CurrencyUtils.formatRupiah(summary.monthlyIncome));
        tvPengeluaran.setText(CurrencyUtils.formatRupiah(summary.monthlyExpense));
        tvBulanSaldoBulanIni.setText(DateUtils.formatIndonesianMonthYear(currentDate));
        tvSaldoBulanIni.setText(CurrencyUtils.formatSignedRupiah(summary.monthlyBalance));
        bindMonthlyStatus(tvStatusSaldoBulanIni, summary.monthlyBalance);

        TextView tvTanggalTerakhir = findViewById(R.id.tvTanggalTerakhir);
        if (tvTanggalTerakhir != null) {
            tvTanggalTerakhir.setText(DateUtils.formatFullDate(currentDate));
        }

        updateRecentTransactions(summary.recentTransactions);

        TextView tvBudgetBulanan = findViewById(R.id.tvBudgetBulanan);
        ProgressBar pbBudget = findViewById(R.id.pbBudget);
        TextView tvPersenBudget = findViewById(R.id.tvPersenBudget);
        TextView tvTerpakai = findViewById(R.id.tvTerpakai);
        TextView tvSisaBudget = findViewById(R.id.tvSisaBudget);

        tvBudgetBulanan.setText("Budget");
        tvTerpakai.setText("- " + CurrencyUtils.formatRupiah(summary.monthlyExpense));
        tvTerpakai.setTextColor(Color.parseColor("#B3261E"));
        tvPersenBudget.setText(summary.budgetPercentCapped + "% digunakan");
        tvPersenBudget.setVisibility(View.GONE);

        ObjectAnimator animation =
                ObjectAnimator.ofInt(pbBudget, "progress", 0, summary.budgetPercentCapped);
        animation.setDuration(1200);
        animation.setInterpolator(new DecelerateInterpolator());
        animation.start();

        if (summary.budgetRemaining < 0) {
            tvSisaBudget.setText("Sisa " + CurrencyUtils.formatRupiah(summary.budgetRemaining));
            tvSisaBudget.setTextColor(Color.parseColor("#B3261E"));
            pbBudget.setProgressTintList(ColorStateList.valueOf(Color.RED));
        } else {
            tvSisaBudget.setText("Sisa " + CurrencyUtils.formatRupiah(summary.budgetRemaining));
            tvSisaBudget.setTextColor(Color.parseColor("#666666"));
            pbBudget.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FFA43C")));
        }
        pbBudget.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D9D9D9")));
    }

    private void bindMonthlyStatus(TextView statusView, long monthlySaldo) {
        if (monthlySaldo < 0) {
            statusView.setText("Negatif");
            statusView.setTextColor(Color.parseColor("#B3261E"));
            statusView.setBackgroundResource(R.drawable.home_status_negative_bg);
        } else {
            statusView.setText("Positif");
            statusView.setTextColor(Color.parseColor("#306D29"));
            statusView.setBackgroundResource(R.drawable.home_status_positive_bg);
        }
    }

    private void updateRecentTransactions(List<Transaction> recentItems) {
        View[] rows = {
                findViewById(R.id.rowTransaksi1),
                findViewById(R.id.rowTransaksi2),
                findViewById(R.id.rowTransaksi3)
        };

        ImageView[] icons = {
                findViewById(R.id.ivTransaksiIcon1),
                findViewById(R.id.ivTransaksiIcon2),
                findViewById(R.id.ivTransaksiIcon3)
        };

        TextView[] titles = {
                findViewById(R.id.tvTransaksi1),
                findViewById(R.id.tvTransaksi2),
                findViewById(R.id.tvTransaksi3)
        };

        TextView[] categories = {
                findViewById(R.id.tvTransaksiKategori1),
                findViewById(R.id.tvTransaksiKategori2),
                findViewById(R.id.tvTransaksiKategori3)
        };

        TextView[] amounts = {
                findViewById(R.id.tvTransaksiAmount1),
                findViewById(R.id.tvTransaksiAmount2),
                findViewById(R.id.tvTransaksiAmount3)
        };

        View[] dividers = {
                findViewById(R.id.dividerTransaksi1),
                findViewById(R.id.dividerTransaksi2)
        };

        TextView emptyText = findViewById(R.id.tvTransaksiEmpty);

        for (View row : rows) {
            row.setVisibility(View.GONE);
        }
        for (View divider : dividers) {
            divider.setVisibility(View.GONE);
        }
        emptyText.setVisibility(View.VISIBLE);

        int index = 0;
        for (Transaction item : recentItems) {
            if (index >= rows.length) {
                break;
            }

            boolean isIncome = CategoryUtils.TYPE_PEMASUKAN.equalsIgnoreCase(item.getType());
            rows[index].setVisibility(View.VISIBLE);
            icons[index].setImageResource(
                    CategoryUtils.getTransactionIconRes(item.getCategory(), item.getType())
            );
            titles[index].setText(getTransactionTitle(item.getNote(), item.getCategory()));
            categories[index].setText(getTransactionSubtitle(item.getCategory(), item.getType()));
            amounts[index].setText(
                    CurrencyUtils.formatSignedTransaction(item.getAmount(), isIncome)
            );
            amounts[index].setTextColor(isIncome ? Color.parseColor("#306D29") : Color.parseColor("#B3261E"));

            index++;
        }

        emptyText.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        if (index > 1) {
            dividers[0].setVisibility(View.VISIBLE);
        }
        if (index > 2) {
            dividers[1].setVisibility(View.VISIBLE);
        }
    }

    private String getTransactionTitle(String note, String category) {
        if (note != null && !note.trim().isEmpty()) {
            return note.trim();
        }
        if (category != null && !category.trim().isEmpty()) {
            return category.trim();
        }
        return "Transaksi";
    }

    private String getTransactionSubtitle(String category, String type) {
        if (category != null && !category.trim().isEmpty()) {
            return category.trim();
        }
        if (type != null && !type.trim().isEmpty()) {
            return type.trim();
        }
        return "Transaksi";
    }
}
