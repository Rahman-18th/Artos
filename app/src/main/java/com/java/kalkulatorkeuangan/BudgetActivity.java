package com.java.kalkulatorkeuangan;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.java.kalkulatorkeuangan.core.ArtosModels;
import com.java.kalkulatorkeuangan.core.BudgetRepository;
import com.java.kalkulatorkeuangan.core.TransactionRepository;
import com.java.kalkulatorkeuangan.utils.CurrencyUtils;

import java.util.Calendar;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private TransactionRepository transactionRepository;
    private BudgetRepository budgetRepository;
    private TextView tvSisaBudget;
    private TextView tvInfoBudget;
    private TextView tvBudgetUsed;
    private TextView tvBudgetTotal;
    private TextView tvBudgetPercentBadge;
    private TextView tvBudgetStatusTitle;
    private TextView tvBudgetStatusDescription;
    private ImageView ivBudgetStatusIcon;
    private FrameLayout budgetStatusIconContainer;
    private ProgressBar progressBudget;
    private View cardEditBudget;
    private EditText etTargetBudget;
    private boolean isFormattingBudgetInput = false;
    private long latestTargetBudget = 5_000_000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                overridePendingTransition(0, 0);
                finish();
            }
        });

        setContentView(R.layout.activity_budget);
        etTargetBudget = findViewById(R.id.etTargetBudget);
        Button btnUpdateBudget = findViewById(R.id.btnUpdateBudget);
        Button btnCancelEditBudget = findViewById(R.id.btnCancelEditBudget);
        Button btnResetSaldo = findViewById(R.id.btnResetSaldo);

        tvSisaBudget = findViewById(R.id.tvSisaBudget);
        tvInfoBudget = findViewById(R.id.tvInfoBudget);
        TextView tvBudgetEdit = findViewById(R.id.tvBudgetEdit);
        tvBudgetUsed = findViewById(R.id.tvBudgetUsed);
        tvBudgetTotal = findViewById(R.id.tvBudgetTotal);
        tvBudgetPercentBadge = findViewById(R.id.tvBudgetPercentBadge);
        tvBudgetStatusTitle = findViewById(R.id.tvBudgetStatusTitle);
        tvBudgetStatusDescription = findViewById(R.id.tvBudgetStatusDescription);
        ivBudgetStatusIcon = findViewById(R.id.ivBudgetStatusIcon);
        budgetStatusIconContainer = findViewById(R.id.budgetStatusIconContainer);
        progressBudget = findViewById(R.id.progressBudget);
        cardEditBudget = findViewById(R.id.cardEditBudget);

        transactionRepository = new TransactionRepository(this);
        budgetRepository = new BudgetRepository(this);

        setupEditBudgetCard(tvBudgetEdit, btnUpdateBudget, btnCancelEditBudget);
        btnResetSaldo.setOnClickListener(v -> showResetDialog());
        updateBudgetData();

        setupCustomBottomNavigation();
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Saldo")
                .setMessage("Semua transaksi akan dihapus. Yakin ingin melanjutkan?")
                .setPositiveButton("Reset", (dialog, which) -> {
                    transactionRepository.resetTransactions();
                    updateBudgetData();
                    Toast.makeText(this, "Saldo berhasil direset", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvSisaBudget != null) {
            updateBudgetData();
        }
    }

    private void setupEditBudgetCard(TextView tvBudgetEdit, Button btnUpdateBudget, Button btnCancelEditBudget) {
        cardEditBudget.setVisibility(View.GONE);
        setupBudgetInputFormatter();
        tvBudgetEdit.setPaintFlags(tvBudgetEdit.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvBudgetEdit.setOnClickListener(v -> showEditBudgetCard());
        btnCancelEditBudget.setOnClickListener(v -> hideEditBudgetCard(false));
        btnUpdateBudget.setOnClickListener(v -> saveBudgetFromInput());
    }

    private void setupCustomBottomNavigation() {
        findViewById(R.id.navHomeButton).setOnClickListener(v ->
                openBottomNavActivity(HomeActivity.class));

        findViewById(R.id.navPengeluaranButton).setOnClickListener(v ->
                openBottomNavActivity(PengeluaranActivity.class));

        findViewById(R.id.navBudgetButton).setOnClickListener(v -> {
            // Already on Budget.
        });

        findViewById(R.id.navRiwayatButton).setOnClickListener(v ->
                openBottomNavActivity(RiwayatActivity.class));

        findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), TambahTransaksiActivity.class)));
    }

    private void openBottomNavActivity(Class<?> destinationActivity) {
        startActivity(new Intent(getApplicationContext(), destinationActivity));
        overridePendingTransition(0, 0);
        finish();
    }

    private void showEditBudgetCard() {
        etTargetBudget.setText(CurrencyUtils.formatPlainNumber(latestTargetBudget));
        etTargetBudget.setSelection(etTargetBudget.getText().length());
        cardEditBudget.setVisibility(View.VISIBLE);
    }

    private void hideEditBudgetCard(boolean resetInput) {
        if (resetInput) {
            etTargetBudget.setText("");
        } else {
            etTargetBudget.setText(CurrencyUtils.formatPlainNumber(latestTargetBudget));
        }
        etTargetBudget.clearFocus();
        hideKeyboard();
        cardEditBudget.setVisibility(View.GONE);
    }

    private void saveBudgetFromInput() {
        Long parsedBudget = CurrencyUtils.parseLongAmount(etTargetBudget.getText().toString());
        if (parsedBudget == null || parsedBudget <= 0) {
            Toast.makeText(this, "Masukkan budget yang valid", Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar now = Calendar.getInstance();
        boolean saved = budgetRepository.setBudget(
                now.get(Calendar.MONTH) + 1,
                now.get(Calendar.YEAR),
                parsedBudget
        );
        if (!saved) {
            Toast.makeText(this, "Gagal memperbarui budget", Toast.LENGTH_SHORT).show();
            return;
        }

        updateBudgetData();
        hideEditBudgetCard(true);
        Toast.makeText(this, "Budget berhasil diperbarui", Toast.LENGTH_SHORT).show();
    }

    private void setupBudgetInputFormatter() {
        etTargetBudget.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (isFormattingBudgetInput) {
                    return;
                }

                String digitsOnly = CurrencyUtils.cleanNominalInput(editable.toString());
                if (digitsOnly.isEmpty()) {
                    return;
                }

                String formatted = CurrencyUtils.formatNominalInput(digitsOnly);
                if (!formatted.equals(editable.toString())) {
                    isFormattingBudgetInput = true;
                    etTargetBudget.setText(formatted);
                    etTargetBudget.setSelection(formatted.length());
                    isFormattingBudgetInput = false;
                }
            }
        });
    }

    private void hideKeyboard() {
        InputMethodManager inputMethodManager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(etTargetBudget.getWindowToken(), 0);
        }
    }

    private void updateBudgetData() {
        Calendar now = Calendar.getInstance();
        ArtosModels.BudgetSummary summary = budgetRepository.getBudgetSummary(
                now.get(Calendar.MONTH) + 1,
                now.get(Calendar.YEAR)
        );
        latestTargetBudget = summary.targetBudget;

        tvSisaBudget.setText(CurrencyUtils.formatBudgetSignedRupiah(summary.remainingBudget));
        tvBudgetUsed.setText("Terpakai " + CurrencyUtils.formatRupiah(summary.usedAmount));
        tvBudgetTotal.setText("dari " + CurrencyUtils.formatRupiah(summary.targetBudget));
        tvBudgetPercentBadge.setText(formatPercentage(summary.usedPercentage) + " terpakai");
        tvInfoBudget.setText(formatPercentage(summary.usedPercentage)
                + " dari total " + CurrencyUtils.formatRupiah(summary.targetBudget) + " sudah terpakai");
        progressBudget.setProgress(summary.progressPercent);
        updateBudgetStatus(summary.status);
    }

    private String formatPercentage(double percentage) {
        if (Math.abs(percentage - Math.round(percentage)) < 0.05) {
            return String.format(Locale.getDefault(), "%.0f%%", percentage);
        }
        return String.format(new Locale("id", "ID"), "%.1f%%", percentage);
    }

    private void updateBudgetStatus(String status) {
        if ("safe".equals(status)) {
            ivBudgetStatusIcon.setImageResource(R.drawable.ic_check_budget);
            budgetStatusIconContainer.setBackground(createRoundedBackground("#D8EFD4", 14));
            tvBudgetStatusTitle.setText("Pengeluaran masih terkendali");
            tvBudgetStatusDescription.setText("Kamu masih dalam batas budget bulan ini. Terus pertahankan pola baik ini sampai akhir bulan nanti.");
        } else if ("warning".equals(status)) {
            ivBudgetStatusIcon.setImageResource(R.drawable.ic_warning_budget);
            budgetStatusIconContainer.setBackground(createRoundedBackground("#FFF0B8", 14));
            tvBudgetStatusTitle.setText("Budget hampir mencapai batas");
            tvBudgetStatusDescription.setText("Sisa budget kamu tinggal sedikit. Pertimbangkan untuk mengurangi pengeluaran tidak mendesak.");
        } else {
            ivBudgetStatusIcon.setImageResource(R.drawable.ic_cancel_budget);
            budgetStatusIconContainer.setBackground(createRoundedBackground("#FFDAD6", 14));
            tvBudgetStatusTitle.setText("Pengeluaran melebihi budget");
            tvBudgetStatusDescription.setText("Kamu sudah melewati batas budget bulan ini. Tinjau pengeluaranmu.");
        }
    }

    private GradientDrawable createRoundedBackground(String colorHex, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(colorHex));
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
