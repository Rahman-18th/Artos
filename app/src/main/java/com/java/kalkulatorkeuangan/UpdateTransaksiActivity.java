package com.java.kalkulatorkeuangan;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.java.kalkulatorkeuangan.core.TransactionRepository;
import com.java.kalkulatorkeuangan.utils.CategoryUtils;
import com.java.kalkulatorkeuangan.utils.CurrencyUtils;
import com.java.kalkulatorkeuangan.utils.DateUtils;

import java.util.Calendar;

public class UpdateTransaksiActivity extends AppCompatActivity {
    public static final String EXTRA_TRANSACTION_ID = "transaction_id";
    private static final int CATEGORY_INACTIVE_COLOR = 0xFF555C50;

    private TransactionRepository transactionRepository;
    private int transactionId = -1;
    private String originalType = "";
    private String selectedDbDate = "";
    private String selectedCategory = CategoryUtils.CATEGORY_MAKANAN;
    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;
    private boolean isFormattingNominal;
    private CategoryOption[] categoryOptions;
    private EditText etNominal;
    private EditText etCatatan;
    private TextView tvTanggal;
    private RadioGroup radioGroup;
    private RadioButton radioPengeluaran;
    private RadioButton radioPemasukan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_transaksi);

        transactionRepository = new TransactionRepository(this);

        transactionId = getIntent().getIntExtra(EXTRA_TRANSACTION_ID, -1);
        if (transactionId <= 0) {
            Toast.makeText(this, "Transaksi tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etNominal = findViewById(R.id.etNominal);
        etCatatan = findViewById(R.id.etCatatan);
        tvTanggal = findViewById(R.id.tvTanggal);
        radioGroup = findViewById(R.id.radioGroupTipe);
        radioPengeluaran = findViewById(R.id.radioPengeluaran);
        radioPemasukan = findViewById(R.id.radioPemasukan);
        ScrollView inputScrollView = findViewById(R.id.inputScrollView);
        View btnHapus = findViewById(R.id.btnHapus);
        View btnSimpan = findViewById(R.id.btnSimpan);

        setupCategorySelector();
        setupCatatanAutoScroll(inputScrollView);

        etNominal.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (isFormattingNominal) {
                    return;
                }

                String cleanedValue = CurrencyUtils.cleanNominalInput(editable.toString());
                String formattedValue = CurrencyUtils.formatNominalInput(cleanedValue);

                isFormattingNominal = true;
                etNominal.setText(formattedValue);
                etNominal.setSelection(formattedValue.length());
                isFormattingNominal = false;
            }
        });

        loadTransactionData();

        View.OnClickListener dateClickListener = v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    UpdateTransaksiActivity.this,
                    (view, year, month, day) -> setSelectedDate(tvTanggal, year, month, day),
                    selectedYear,
                    selectedMonth,
                    selectedDay
            );
            datePickerDialog.show();
        };
        tvTanggal.setOnClickListener(dateClickListener);
        ((View) tvTanggal.getParent()).setOnClickListener(dateClickListener);

        btnHapus.setOnClickListener(v -> showDeleteConfirmationDialog());
        btnSimpan.setOnClickListener(v -> saveTransactionChanges());
    }

    private void setupCatatanAutoScroll(ScrollView inputScrollView) {
        etCatatan.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                scrollToCatatan(inputScrollView, etCatatan);
            }
        });
        etCatatan.setOnClickListener(view -> scrollToCatatan(inputScrollView, etCatatan));
        etCatatan.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (etCatatan.hasFocus()) {
                    scrollToCatatan(inputScrollView, etCatatan);
                }
            }
        });
    }

    private void scrollToCatatan(ScrollView inputScrollView, View catatanView) {
        View noteContainer = (View) catatanView.getParent();
        int scrollTarget = noteContainer.getBottom();

        inputScrollView.postDelayed(
                () -> inputScrollView.smoothScrollTo(0, scrollTarget),
                250
        );
        inputScrollView.postDelayed(
                () -> inputScrollView.smoothScrollTo(0, scrollTarget),
                450
        );
    }

    private void setupCategorySelector() {
        categoryOptions = new CategoryOption[] {
                new CategoryOption(CategoryUtils.CATEGORY_PEMASUKAN, R.id.catPemasukan, R.id.ivCatPemasukan,
                        R.id.tvCatPemasukan, R.drawable.ic_category_income_active,
                        R.drawable.ic_category_income_inactive, 0xFF306D29),
                new CategoryOption(CategoryUtils.CATEGORY_MAKANAN, R.id.catMakanan, R.id.ivCatMakanan,
                        R.id.tvCatMakanan, R.drawable.ic_category_food_active,
                        R.drawable.ic_category_food_inactive, 0xFF8A4600),
                new CategoryOption("Camilan", R.id.catCamilan, R.id.ivCatCamilan,
                        R.id.tvCatCamilan, R.drawable.ic_category_snack_active,
                        R.drawable.ic_category_snack_inactive, 0xFF0053A4),
                new CategoryOption("Belanja", R.id.catBelanja, R.id.ivCatBelanja,
                        R.id.tvCatBelanja, R.drawable.ic_category_shopping_active,
                        R.drawable.ic_category_shopping_inactive, 0xFF6E28A8),
                new CategoryOption("Tagihan", R.id.catTagihan, R.id.ivCatTagihan,
                        R.id.tvCatTagihan, R.drawable.ic_category_bill_active,
                        R.drawable.ic_category_bill_inactive, 0xFFB3261E),
                new CategoryOption("Kesehatan", R.id.catKesehatan, R.id.ivCatKesehatan,
                        R.id.tvCatKesehatan, R.drawable.ic_category_health_active,
                        R.drawable.ic_category_health_inactive, 0xFF00796B),
                new CategoryOption("Edukasi", R.id.catEdukasi, R.id.ivCatEdukasi,
                        R.id.tvCatEdukasi, R.drawable.ic_category_education_active,
                        R.drawable.ic_category_education_inactive, 0xFF0076A8),
                new CategoryOption("Hiburan", R.id.catHiburan, R.id.ivCatHiburan,
                        R.id.tvCatHiburan, R.drawable.ic_category_entertainment_active,
                        R.drawable.ic_category_entertainment_inactive, 0xFFC2185B),
                new CategoryOption("Tabungan", R.id.catTabungan, R.id.ivCatTabungan,
                        R.id.tvCatTabungan, R.drawable.ic_category_savings_active,
                        R.drawable.ic_category_savings_inactive, 0xFF8A6D00),
                new CategoryOption("Sewa Kos", R.id.catSewaKos, R.id.ivCatSewaKos,
                        R.id.tvCatSewaKos, R.drawable.ic_category_house_active,
                        R.drawable.ic_category_house_inactive, 0xFF5145B5),
                new CategoryOption("Lainnya", R.id.catLainnya, R.id.ivCatLainnya,
                        R.id.tvCatLainnya, R.drawable.ic_category_other_active,
                        R.drawable.ic_category_other_inactive, 0xFF555C50)
        };

        for (CategoryOption option : categoryOptions) {
            View categoryView = findViewById(option.rootId);
            categoryView.setOnClickListener(v -> {
                if (canSelectCategory(option.name)) {
                    updateCategorySelection(option.name);
                }
            });
        }
    }

    private void updateCategorySelection(String category) {
        selectedCategory = category;

        for (CategoryOption option : categoryOptions) {
            boolean isSelected = option.name.equals(selectedCategory);
            ImageView icon = findViewById(option.iconId);
            TextView label = findViewById(option.labelId);

            icon.setImageResource(isSelected ? option.activeIconRes : option.inactiveIconRes);
            label.setTextColor(isSelected ? option.selectedColor : CATEGORY_INACTIVE_COLOR);
        }
    }

    private void loadTransactionData() {
        Transaction tx = transactionRepository.getTransactionById(transactionId);
        if (tx == null) {
            Toast.makeText(this, "Transaksi tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        originalType = safeText(tx.getType());
        selectedDbDate = safeText(tx.getDate());

        applyOriginalType();
        configureCategoryAvailability();
        etNominal.setText(CurrencyUtils.formatPlainNumber(tx.getAmount()));
        prefillDate(selectedDbDate);
        etCatatan.setText(safeText(tx.getNote()));
        updateCategorySelection(resolveCategory(tx.getCategory()));
    }

    private void applyOriginalType() {
        if (CategoryUtils.TYPE_PEMASUKAN.equals(originalType)) {
            radioGroup.check(R.id.radioPemasukan);
        } else {
            originalType = CategoryUtils.TYPE_PENGELUARAN;
            radioGroup.check(R.id.radioPengeluaran);
        }

        radioPengeluaran.setEnabled(false);
        radioPemasukan.setEnabled(false);
        radioPengeluaran.setAlpha(CategoryUtils.TYPE_PENGELUARAN.equals(originalType) ? 1f : 0.55f);
        radioPemasukan.setAlpha(CategoryUtils.TYPE_PEMASUKAN.equals(originalType) ? 1f : 0.55f);
        radioPengeluaran.setTextColor(
                CategoryUtils.TYPE_PENGELUARAN.equals(originalType) ? 0xFF306D29 : 0xFF262A24);
        radioPemasukan.setTextColor(
                CategoryUtils.TYPE_PEMASUKAN.equals(originalType) ? 0xFF306D29 : 0xFF262A24);
    }

    private void configureCategoryAvailability() {
        for (CategoryOption option : categoryOptions) {
            View categoryView = findViewById(option.rootId);
            boolean isAvailable = canSelectCategory(option.name)
                    || (CategoryUtils.TYPE_PEMASUKAN.equals(originalType)
                    && CategoryUtils.CATEGORY_PEMASUKAN.equals(option.name));
            categoryView.setEnabled(isAvailable);
            categoryView.setAlpha(isAvailable ? 1f : 0.55f);
        }
    }

    private boolean canSelectCategory(String category) {
        if (CategoryUtils.TYPE_PEMASUKAN.equals(originalType)) {
            return CategoryUtils.CATEGORY_PEMASUKAN.equals(category);
        }
        return !CategoryUtils.CATEGORY_PEMASUKAN.equals(category);
    }

    private void prefillDate(String dbDate) {
        DateUtils.ParsedDate parsed = DateUtils.parseDate(dbDate);
        if (!parsed.valid) {
            Calendar today = Calendar.getInstance();
            setSelectedDate(
                    tvTanggal,
                    today.get(Calendar.YEAR),
                    today.get(Calendar.MONTH),
                    today.get(Calendar.DAY_OF_MONTH)
            );
            return;
        }
        setSelectedDate(tvTanggal, parsed.year, parsed.month - 1, parsed.day);
    }

    private String resolveCategory(String category) {
        String safeCategory = safeText(category);
        if (CategoryUtils.TYPE_PEMASUKAN.equals(originalType)) {
            return CategoryUtils.CATEGORY_PEMASUKAN;
        }

        for (CategoryOption option : categoryOptions) {
            if (option.name.equals(safeCategory) && !CategoryUtils.CATEGORY_PEMASUKAN.equals(option.name)) {
                return safeCategory;
            }
        }

        return CategoryUtils.CATEGORY_LAINNYA;
    }

    private void saveTransactionChanges() {
        if (transactionId <= 0) {
            Toast.makeText(this, "Transaksi tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        Long amount = CurrencyUtils.parseLongAmount(etNominal.getText().toString());
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "Masukkan nominal yang valid", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDbDate == null || !DateUtils.parseDate(selectedDbDate).valid) {
            Toast.makeText(this, "Tanggal tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidSelectedCategory()) {
            Toast.makeText(this, "Pilih kategori terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String note = etCatatan.getText().toString().trim();
        boolean success = transactionRepository.updateTransaction(
                transactionId,
                originalType,
                amount,
                selectedCategory,
                note,
                selectedDbDate
        );

        if (success) {
            Toast.makeText(this, "Transaksi berhasil diperbarui", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Gagal memperbarui transaksi", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmationDialog() {
        if (transactionId <= 0) {
            Toast.makeText(this, "Transaksi tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Hapus Transaksi?")
                .setMessage("Transaksi yang dihapus tidak dapat dikembalikan.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialogInterface, which) -> deleteCurrentTransaction())
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(Color.parseColor("#306D29"));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(Color.parseColor("#B3261E"));
        });

        dialog.show();
    }

    private void deleteCurrentTransaction() {
        if (transactionId <= 0) {
            Toast.makeText(this, "Transaksi tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = transactionRepository.deleteTransaction(transactionId);
        if (success) {
            Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Gagal menghapus transaksi", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidSelectedCategory() {
        if (selectedCategory == null || selectedCategory.trim().isEmpty()) {
            return false;
        }

        if (CategoryUtils.TYPE_PEMASUKAN.equals(originalType)) {
            return CategoryUtils.CATEGORY_PEMASUKAN.equals(selectedCategory);
        }

        if (CategoryUtils.CATEGORY_PEMASUKAN.equals(selectedCategory)) {
            return false;
        }

        for (CategoryOption option : categoryOptions) {
            if (option.name.equals(selectedCategory)) {
                return true;
            }
        }

        return false;
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private void setSelectedDate(TextView tvTanggal, int year, int month, int day) {
        selectedYear = year;
        selectedMonth = month;
        selectedDay = day;
        selectedDbDate = DateUtils.toIsoDate(year, month + 1, day);
        tvTanggal.setText(DateUtils.formatDisplayDateShortYear(year, month, day));
    }

    private static class CategoryOption {
        String name;
        int rootId;
        int iconId;
        int labelId;
        int activeIconRes;
        int inactiveIconRes;
        int selectedColor;

        CategoryOption(
                String name,
                int rootId,
                int iconId,
                int labelId,
                int activeIconRes,
                int inactiveIconRes,
                int selectedColor) {
            this.name = name;
            this.rootId = rootId;
            this.iconId = iconId;
            this.labelId = labelId;
            this.activeIconRes = activeIconRes;
            this.inactiveIconRes = inactiveIconRes;
            this.selectedColor = selectedColor;
        }
    }
}
