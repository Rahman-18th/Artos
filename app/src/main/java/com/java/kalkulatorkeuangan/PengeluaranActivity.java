package com.java.kalkulatorkeuangan;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.java.kalkulatorkeuangan.core.ArtosModels;
import com.java.kalkulatorkeuangan.core.TransactionRepository;
import com.java.kalkulatorkeuangan.utils.CategoryUtils;
import com.java.kalkulatorkeuangan.utils.CurrencyUtils;
import com.java.kalkulatorkeuangan.utils.DateUtils;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class PengeluaranActivity extends AppCompatActivity {

    private TransactionRepository transactionRepository;
    private TextView tvTotalPengeluaran;
    private TextView tvPengeluaranMonth;
    private LinearLayout containerKategori;
    private ExpenseBarChartView expenseBarChart;
    private Calendar selectedMonthCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengeluaran);

        tvTotalPengeluaran = findViewById(R.id.tvTotalPengeluaran);
        tvPengeluaranMonth = findViewById(R.id.tvPengeluaranMonth);
        containerKategori = findViewById(R.id.containerKategori);
        expenseBarChart = findViewById(R.id.expenseBarChart);

        transactionRepository = new TransactionRepository(this);
        selectedMonthCalendar = Calendar.getInstance();
        selectedMonthCalendar.set(Calendar.DAY_OF_MONTH, 1);

        setupMonthSelector();
        updatePengeluaranPage();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                overridePendingTransition(0, 0);
                finish();
            }
        });

        setupCustomBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvTotalPengeluaran != null && selectedMonthCalendar != null) {
            updatePengeluaranPage();
        }
    }

    private void updatePengeluaranPage() {
        containerKategori.removeAllViews();

        int month = selectedMonthCalendar.get(Calendar.MONTH) + 1;
        int year = selectedMonthCalendar.get(Calendar.YEAR);
        ArtosModels.ExpenseAnalysis analysis =
                transactionRepository.getExpenseAnalysis(month, year);

        tvTotalPengeluaran.setText(CurrencyUtils.formatRupiah(analysis.monthlyTotal));
        tvPengeluaranMonth.setText(DateUtils.formatIndonesianMonthYear(selectedMonthCalendar));
        expenseBarChart.setData(
                analysis.chart.monthLabels,
                analysis.chart.monthlyTotals,
                5,
                analysis.chart.averageValue
        );
        renderCategoryBreakdown(analysis.categories, analysis.monthlyTotal);
    }

    private void setupMonthSelector() {
        findViewById(R.id.chipPengeluaranMonth).setOnClickListener(v -> showMonthYearPickerDialog());
    }

    private void showMonthYearPickerDialog() {
        int[] temporaryMonth = {selectedMonthCalendar.get(Calendar.MONTH)};
        int[] temporaryYear = {selectedMonthCalendar.get(Calendar.YEAR)};
        Dialog dialog = new Dialog(this);
        dialog.setCanceledOnTouchOutside(true);

        FrameLayout dialogContent = new FrameLayout(this);
        dialogContent.setMinimumWidth(dp(328));
        dialogContent.setMinimumHeight(dp(260));
        dialogContent.setBackground(createRoundedBackground("#FFFFFF", 16));
        dialogContent.setElevation(dp(8));

        TextView previousYearButton = createYearArrowButton("<");
        TextView yearText = new TextView(this);
        yearText.setText(String.valueOf(temporaryYear[0]));
        yearText.setTextColor(Color.parseColor("#306D29"));
        yearText.setTextSize(16);
        yearText.setGravity(Gravity.CENTER);
        yearText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        TextView nextYearButton = createYearArrowButton(">");

        FrameLayout.LayoutParams previousYearParams = new FrameLayout.LayoutParams(dp(32), dp(40));
        previousYearParams.gravity = Gravity.TOP | Gravity.START;
        previousYearParams.setMargins(dp(16), dp(16), 0, 0);
        dialogContent.addView(previousYearButton, previousYearParams);

        FrameLayout.LayoutParams yearTextParams = new FrameLayout.LayoutParams(dp(96), dp(40));
        yearTextParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        yearTextParams.setMargins(0, dp(16), 0, 0);
        dialogContent.addView(yearText, yearTextParams);

        FrameLayout.LayoutParams nextYearParams = new FrameLayout.LayoutParams(dp(32), dp(40));
        nextYearParams.gravity = Gravity.TOP | Gravity.END;
        nextYearParams.setMargins(0, dp(16), dp(16), 0);
        dialogContent.addView(nextYearButton, nextYearParams);

        GridLayout monthGrid = new GridLayout(this);
        monthGrid.setColumnCount(3);

        TextView[] monthButtons = new TextView[12];
        for (int i = 0; i < 12; i++) {
            int monthIndex = i;
            TextView monthButton = createMonthButton(DateUtils.getShortMonthName(i));
            monthButton.setOnClickListener(v -> {
                temporaryMonth[0] = monthIndex;
                updateMonthButtonStates(monthButtons, temporaryMonth[0]);
                selectedMonthCalendar.set(Calendar.YEAR, temporaryYear[0]);
                selectedMonthCalendar.set(Calendar.MONTH, temporaryMonth[0]);
                selectedMonthCalendar.set(Calendar.DAY_OF_MONTH, 1);
                updatePengeluaranPage();
                dialog.dismiss();
            });

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = dp(80);
            params.height = dp(40);
            params.setMargins(dp(4), dp(4), dp(4), dp(4));
            monthGrid.addView(monthButton, params);
            monthButtons[i] = monthButton;
        }
        updateMonthButtonStates(monthButtons, temporaryMonth[0]);

        FrameLayout.LayoutParams monthGridParams = new FrameLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        monthGridParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        monthGridParams.setMargins(0, dp(60), 0, 0);
        dialogContent.addView(monthGrid, monthGridParams);

        dialog.setContentView(dialogContent);

        previousYearButton.setOnClickListener(v -> {
            temporaryYear[0]--;
            yearText.setText(String.valueOf(temporaryYear[0]));
        });
        nextYearButton.setOnClickListener(v -> {
            temporaryYear[0]++;
            yearText.setText(String.valueOf(temporaryYear[0]));
        });

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(dp(328), dp(260));
        }
    }

    private TextView createYearArrowButton(String text) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(Color.parseColor("#262A24"));
        button.setTextSize(10);
        button.setGravity(Gravity.CENTER);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackground(createRoundedStrokeBackground("#FFFFFF", "#EDEDE8", 6));
        button.setClickable(true);
        button.setFocusable(true);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(40)));
        return button;
    }

    private TextView createMonthButton(String text) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextSize(12);
        button.setGravity(Gravity.CENTER);
        button.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    private void updateMonthButtonStates(TextView[] monthButtons, int selectedMonth) {
        for (int i = 0; i < monthButtons.length; i++) {
            boolean isSelected = i == selectedMonth;
            monthButtons[i].setTextColor(Color.parseColor(isSelected ? "#FFFFFF" : "#262A24"));
            monthButtons[i].setBackground(createRoundedBackground(isSelected ? "#306D29" : "#FFFFFF", 6));
        }
    }

    private GradientDrawable createRoundedBackground(String colorHex, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(colorHex));
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private GradientDrawable createRoundedStrokeBackground(String fillColorHex, String strokeColorHex, int radiusDp) {
        GradientDrawable drawable = createRoundedBackground(fillColorHex, radiusDp);
        drawable.setStroke(dp(1), Color.parseColor(strokeColorHex));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void setupCustomBottomNavigation() {
        findViewById(R.id.navHomeButton).setOnClickListener(v ->
                openBottomNavActivity(HomeActivity.class));

        findViewById(R.id.navPengeluaranButton).setOnClickListener(v -> {
            // Already on Pengeluaran.
        });

        findViewById(R.id.navBudgetButton).setOnClickListener(v ->
                openBottomNavActivity(BudgetActivity.class));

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

    private void renderCategoryBreakdown(
            List<ArtosModels.CategorySummary> summaries,
            long totalPengeluaranBulanTerpilih
    ) {
        LayoutInflater inflater = LayoutInflater.from(this);

        if (summaries.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("Belum ada pengeluaran bulan ini");
            emptyText.setTextColor(0xFF8A8F83);
            emptyText.setTextSize(13);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(4, 18, 4, 28);
            containerKategori.addView(emptyText);
            return;
        }

        for (ArtosModels.CategorySummary summary : summaries) {
            double percentage = totalPengeluaranBulanTerpilih > 0
                    ? (summary.total / (double) totalPengeluaranBulanTerpilih) * 100.0
                    : 0.0;

            View itemView = inflater.inflate(R.layout.item_analisis, containerKategori, false);

            ImageView ivKategoriIcon = itemView.findViewById(R.id.ivKategoriIcon);
            TextView tvNama = itemView.findViewById(R.id.tvNamaKategori);
            TextView tvPersen = itemView.findViewById(R.id.tvPersenKategori);
            ProgressBar pbKategori = itemView.findViewById(R.id.pbKategori);
            TextView tvTotal = itemView.findViewById(R.id.tvTotalKategori);

            ivKategoriIcon.setImageResource(
                    CategoryUtils.getTransactionIconRes(summary.category, CategoryUtils.TYPE_PENGELUARAN)
            );
            tvNama.setText(summary.category);
            tvPersen.setText(formatPercentage(percentage));
            pbKategori.setProgress((int) Math.round(percentage));
            tvTotal.setText("- " + CurrencyUtils.formatRupiah(summary.total));

            containerKategori.addView(itemView);
        }
    }

    private String formatPercentage(double percentage) {
        if (percentage <= 0) {
            return "0%";
        }

        long rounded = Math.round(percentage);
        if (percentage >= 1 && Math.abs(percentage - rounded) < 0.05) {
            return rounded + "%";
        }

        return String.format(Locale.US, "%.1f%%", percentage);
    }
}
