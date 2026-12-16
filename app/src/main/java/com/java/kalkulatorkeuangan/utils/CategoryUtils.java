package com.java.kalkulatorkeuangan.utils;

import com.java.kalkulatorkeuangan.R;

import java.util.Locale;

public final class CategoryUtils {
    public static final String TYPE_PEMASUKAN = "Pemasukan";
    public static final String TYPE_PENGELUARAN = "Pengeluaran";
    public static final String TYPE_TRANSFER = "Transfer";
    public static final String CATEGORY_PEMASUKAN = "Pemasukan";
    public static final String CATEGORY_MAKANAN = "Makanan";
    public static final String CATEGORY_LAINNYA = "Lainnya";

    private CategoryUtils() {
    }

    public static String normalizeCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return CATEGORY_LAINNYA;
        }
        return category.trim();
    }

    public static int getTransactionIconRes(String category, String type) {
        if (TYPE_PEMASUKAN.equalsIgnoreCase(type)) {
            return R.drawable.ic_category_income_active;
        }

        String normalized = category == null ? "" : category.toLowerCase(Locale.ROOT);

        if (normalized.contains("makan") || normalized.contains("food")) {
            return R.drawable.ic_category_food_active;
        } else if (normalized.contains("camilan") || normalized.contains("snack")) {
            return R.drawable.ic_category_snack_active;
        } else if (normalized.contains("belanja")) {
            return R.drawable.ic_category_shopping_active;
        } else if (normalized.contains("tagihan") || normalized.contains("bill")) {
            return R.drawable.ic_category_bill_active;
        } else if (normalized.contains("kesehatan")) {
            return R.drawable.ic_category_health_active;
        } else if (normalized.contains("edukasi") || normalized.contains("pendidikan")) {
            return R.drawable.ic_category_education_active;
        } else if (normalized.contains("hiburan")) {
            return R.drawable.ic_category_entertainment_active;
        } else if (normalized.contains("tabungan")) {
            return R.drawable.ic_category_savings_active;
        } else if (normalized.contains("sewa kos") || normalized.contains("rumah")) {
            return R.drawable.ic_category_house_active;
        } else if (normalized.contains("lain")) {
            return R.drawable.ic_category_other_active;
        }

        return R.drawable.ic_category_other_active;
    }
}
