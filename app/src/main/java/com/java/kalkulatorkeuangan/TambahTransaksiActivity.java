package com.java.kalkulatorkeuangan;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.java.kalkulatorkeuangan.core.TransactionRepository;
import com.java.kalkulatorkeuangan.utils.CategoryUtils;
import com.java.kalkulatorkeuangan.utils.CurrencyUtils;
import com.java.kalkulatorkeuangan.utils.DateUtils;

import java.util.Calendar;

public class TambahTransaksiActivity extends AppCompatActivity {
    private static final int CATEGORY_INACTIVE_COLOR = 0xFF555C50;

    private String selectedDateForDb;
    private String selectedCategory = CategoryUtils.CATEGORY_MAKANAN;
    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;
    private boolean isFormattingNominal;
    private boolean isSyncingTypeAndCategory;
    private CategoryOption[] categoryOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_transaksi);

        View btnBatal = findViewById(R.id.btnBatal);
        EditText etNominal = findViewById(R.id.etNominal);
        EditText etCatatan = findViewById(R.id.etCatatan);
        TextView tvTanggal = findViewById(R.id.tvTanggal);
        RadioGroup radioGroup = findViewById(R.id.radioGroupTipe);
        RadioButton radioPengeluaran = findViewById(R.id.radioPengeluaran);
        RadioButton radioPemasukan = findViewById(R.id.radioPemasukan);
        Spinner spKategori = findViewById(R.id.spKategori);
        ScrollView inputScrollView = findViewById(R.id.inputScrollView);
        View btnSimpan = findViewById(R.id.btnSimpan);

        TransactionRepository transactionRepository = new TransactionRepository(this);

        String[] kategoriList = {"Makanan", "Transport", "Belanja", "Tagihan", "Lainnya"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                kategoriList
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spKategori.setAdapter(adapter);

        setupCategorySelector(radioGroup);

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            updateTypeSegmentColors(checkedId, radioPengeluaran, radioPemasukan);

            if (isSyncingTypeAndCategory) {
                return;
            }

            if (checkedId == R.id.radioPemasukan) {
                updateCategorySelection(CategoryUtils.CATEGORY_PEMASUKAN, radioGroup);
            } else if (CategoryUtils.CATEGORY_PEMASUKAN.equals(selectedCategory)) {
                updateCategorySelection(CategoryUtils.CATEGORY_MAKANAN, radioGroup);
            }
        });
        updateCategorySelection(CategoryUtils.CATEGORY_MAKANAN, radioGroup);

        Calendar today = Calendar.getInstance();
        setSelectedDate(
                tvTanggal,
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        );

        etNominal.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (isFormattingNominal) {
                    return;
                }

                String cleanedValue = CurrencyUtils.cleanNominalInput(s.toString());
                String formattedValue = CurrencyUtils.formatNominalInput(cleanedValue);

                isFormattingNominal = true;
                etNominal.setText(formattedValue);
                etNominal.setSelection(formattedValue.length());
                isFormattingNominal = false;
            }
        });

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
            public void afterTextChanged(Editable s) {
                if (etCatatan.hasFocus()) {
                    scrollToCatatan(inputScrollView, etCatatan);
                }
            }
        });

        View.OnClickListener dateClickListener = v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    TambahTransaksiActivity.this,
                    (view, year, month, day) -> setSelectedDate(tvTanggal, year, month, day),
                    selectedYear,
                    selectedMonth,
                    selectedDay
            );
            datePickerDialog.show();
        };
        tvTanggal.setOnClickListener(dateClickListener);
        ((View) tvTanggal.getParent()).setOnClickListener(dateClickListener);

        btnSimpan.setOnClickListener(v -> {
            Long nominal = CurrencyUtils.parseLongAmount(etNominal.getText().toString());
            String catatan = etCatatan.getText().toString();
            String tanggal = selectedDateForDb;

            if (nominal == null || nominal <= 0) {
                Toast.makeText(this, "Nominal wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Pilih Pemasukan / Pengeluaran", Toast.LENGTH_SHORT).show();
                return;
            }

            String tipe = selectedId == R.id.radioPemasukan
                    ? CategoryUtils.TYPE_PEMASUKAN
                    : CategoryUtils.TYPE_PENGELUARAN;

            boolean berhasil = transactionRepository.insertTransaction(
                    tipe,
                    nominal,
                    selectedCategory,
                    catatan,
                    tanggal
            );

            if (berhasil) {
                Toast.makeText(this, "Berhasil disimpan", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal menyimpan", Toast.LENGTH_SHORT).show();
            }
        });

        btnBatal.setOnClickListener(v -> finish());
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

    private void setupCategorySelector(RadioGroup radioGroup) {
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
            findViewById(option.rootId).setOnClickListener(v ->
                    updateCategorySelection(option.name, radioGroup));
        }
    }

    private void updateCategorySelection(String category, RadioGroup radioGroup) {
        selectedCategory = category;

        for (CategoryOption option : categoryOptions) {
            boolean isSelected = option.name.equals(category);
            ImageView icon = findViewById(option.iconId);
            TextView label = findViewById(option.labelId);

            icon.setImageResource(isSelected ? option.activeIconRes : option.inactiveIconRes);
            label.setTextColor(isSelected ? option.selectedColor : CATEGORY_INACTIVE_COLOR);
        }

        isSyncingTypeAndCategory = true;
        if (CategoryUtils.CATEGORY_PEMASUKAN.equals(category)) {
            radioGroup.check(R.id.radioPemasukan);
        } else {
            radioGroup.check(R.id.radioPengeluaran);
        }
        isSyncingTypeAndCategory = false;
    }

    private void updateTypeSegmentColors(
            int checkedId,
            RadioButton radioPengeluaran,
            RadioButton radioPemasukan) {
        radioPengeluaran.setTextColor(
                checkedId == R.id.radioPengeluaran
                        ? android.graphics.Color.parseColor("#306D29")
                        : android.graphics.Color.parseColor("#262A24"));
        radioPemasukan.setTextColor(
                checkedId == R.id.radioPemasukan
                        ? android.graphics.Color.parseColor("#306D29")
                        : android.graphics.Color.parseColor("#262A24"));
    }

    private void setSelectedDate(TextView tvTanggal, int year, int month, int day) {
        selectedYear = year;
        selectedMonth = month;
        selectedDay = day;
        selectedDateForDb = DateUtils.toIsoDate(year, month + 1, day);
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
