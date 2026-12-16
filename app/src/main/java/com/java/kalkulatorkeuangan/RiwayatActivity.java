package com.java.kalkulatorkeuangan;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.java.kalkulatorkeuangan.core.TransactionRepository;

import java.util.ArrayList;

public class RiwayatActivity extends AppCompatActivity {
    private static final String FILTER_SEMUA = "Semua";
    private static final int CHIP_ACTIVE_TEXT_COLOR = 0xFFFFFFFF;
    private static final int CHIP_INACTIVE_TEXT_COLOR = 0xFF8A8F83;

    private TransactionRepository transactionRepository;
    private RecyclerView rvRiwayat;
    private TextView tvRiwayatEmpty;
    private String currentSearchQuery = "";
    private String currentCategoryFilter = FILTER_SEMUA;
    private ChipFilterOption[] chipFilterOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat);

        transactionRepository = new TransactionRepository(this);
        rvRiwayat = findViewById(R.id.rvRiwayat);
        tvRiwayatEmpty = findViewById(R.id.tvRiwayatEmpty);
        EditText etSearchRiwayat = findViewById(R.id.etSearchRiwayat);

        rvRiwayat.setLayoutManager(new LinearLayoutManager(this));

        setupFilterChips();
        applyFiltersAndRender();

        etSearchRiwayat.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s == null ? "" : s.toString();
                applyFiltersAndRender();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        etSearchRiwayat.setOnEditorActionListener((view, actionId, event) -> {
            boolean isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE;
            boolean isEnterKey = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_UP;

            if (isSearchAction || isEnterKey) {
                hideKeyboardAndClearFocus(etSearchRiwayat);
                return true;
            }

            return false;
        });

        setupCustomBottomNavigation();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                overridePendingTransition(0, 0);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (rvRiwayat != null) {
            applyFiltersAndRender();
        }
    }

    private void setupCustomBottomNavigation() {
        findViewById(R.id.navHomeButton).setOnClickListener(v ->
                openBottomNavActivity(HomeActivity.class));

        findViewById(R.id.navPengeluaranButton).setOnClickListener(v ->
                openBottomNavActivity(PengeluaranActivity.class));

        findViewById(R.id.navBudgetButton).setOnClickListener(v ->
                openBottomNavActivity(BudgetActivity.class));

        findViewById(R.id.navRiwayatButton).setOnClickListener(v -> {
            // Already on Riwayat.
        });

        findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), TambahTransaksiActivity.class)));
    }

    private void openBottomNavActivity(Class<?> destinationActivity) {
        startActivity(new Intent(getApplicationContext(), destinationActivity));
        overridePendingTransition(0, 0);
        finish();
    }

    private void applyFiltersAndRender() {
        ArrayList<Transaction> filteredTransactions =
                transactionRepository.filterTransactions(currentCategoryFilter, currentSearchQuery);

        TransactionAdapter adapter = new TransactionAdapter(filteredTransactions);
        adapter.setOnTransactionClickListener(this::openUpdateTransactionPage);
        rvRiwayat.setAdapter(adapter);

        if (filteredTransactions.isEmpty()) {
            rvRiwayat.setVisibility(View.GONE);
            tvRiwayatEmpty.setVisibility(View.VISIBLE);
        } else {
            tvRiwayatEmpty.setVisibility(View.GONE);
            rvRiwayat.setVisibility(View.VISIBLE);
        }
    }

    private void openUpdateTransactionPage(Transaction transaction) {
        Intent intent = new Intent(RiwayatActivity.this, UpdateTransaksiActivity.class);
        intent.putExtra(UpdateTransaksiActivity.EXTRA_TRANSACTION_ID, transaction.getId());
        startActivity(intent);
    }

    private void setupFilterChips() {
        chipFilterOptions = new ChipFilterOption[] {
                new ChipFilterOption(FILTER_SEMUA, R.id.chipSemua),
                new ChipFilterOption("Pemasukan", R.id.chipPemasukan),
                new ChipFilterOption("Makanan", R.id.chipMakanan),
                new ChipFilterOption("Camilan", R.id.chipCamilan),
                new ChipFilterOption("Belanja", R.id.chipBelanja),
                new ChipFilterOption("Tagihan", R.id.chipTagihan),
                new ChipFilterOption("Kesehatan", R.id.chipKesehatan),
                new ChipFilterOption("Edukasi", R.id.chipEdukasi),
                new ChipFilterOption("Hiburan", R.id.chipHiburan),
                new ChipFilterOption("Tabungan", R.id.chipTabungan),
                new ChipFilterOption("Sewa Kos", R.id.chipSewaKos),
                new ChipFilterOption("Lainnya", R.id.chipLainnya)
        };

        for (ChipFilterOption option : chipFilterOptions) {
            TextView chip = findViewById(option.viewId);
            chip.setOnClickListener(v -> {
                currentCategoryFilter = option.filterValue;
                updateChipSelection();
                applyFiltersAndRender();
            });
        }

        updateChipSelection();
    }

    private void updateChipSelection() {
        for (ChipFilterOption option : chipFilterOptions) {
            TextView chip = findViewById(option.viewId);
            boolean isActive = option.filterValue.equals(currentCategoryFilter);
            chip.setBackgroundResource(
                    isActive
                            ? R.drawable.riwayat_chip_active_bg
                            : R.drawable.riwayat_chip_inactive_bg
            );
            chip.setTextColor(
                    isActive
                            ? CHIP_ACTIVE_TEXT_COLOR
                            : CHIP_INACTIVE_TEXT_COLOR
            );
        }
    }

    private void hideKeyboardAndClearFocus(View focusedView) {
        InputMethodManager inputMethodManager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
        }

        focusedView.clearFocus();
    }

    private static class ChipFilterOption {
        String filterValue;
        int viewId;

        ChipFilterOption(String filterValue, int viewId) {
            this.filterValue = filterValue;
            this.viewId = viewId;
        }
    }
}
