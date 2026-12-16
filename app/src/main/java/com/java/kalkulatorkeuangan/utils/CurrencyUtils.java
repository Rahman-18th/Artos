package com.java.kalkulatorkeuangan.utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyUtils {
    private static final Locale ID_LOCALE = new Locale("id", "ID");

    private CurrencyUtils() {
    }

    public static String formatRupiah(long amount) {
        String formatted = formatPlainNumber(amount);
        return amount < 0 ? "- Rp " + formatted : "Rp " + formatted;
    }

    public static String formatSignedRupiah(long amount) {
        String formatted = formatPlainNumber(amount);
        return amount < 0 ? "- Rp " + formatted : "+ Rp " + formatted;
    }

    public static String formatSignedTransaction(long amount, boolean isIncome) {
        String formatted = formatPlainNumber(amount);
        return (isIncome ? "+ Rp " : "- Rp ") + formatted;
    }

    public static String formatBudgetSignedRupiah(long amount) {
        if (amount < 0) {
            return "- Rp " + formatPlainNumber(amount);
        }
        return "Rp " + formatPlainNumber(amount);
    }

    public static String formatPlainNumber(long amount) {
        NumberFormat numberFormat = NumberFormat.getNumberInstance(ID_LOCALE);
        numberFormat.setMaximumFractionDigits(0);
        numberFormat.setMinimumFractionDigits(0);
        return numberFormat.format(Math.abs(amount));
    }

    public static String cleanNominalInput(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("Rp", "")
                .replace(".", "")
                .replace(" ", "")
                .replaceAll("[^0-9]", "");
    }

    public static String formatNominalInput(String digitsOnly) {
        if (digitsOnly == null || digitsOnly.isEmpty()) {
            return "";
        }
        try {
            long parsed = Long.parseLong(digitsOnly);
            return formatPlainNumber(parsed);
        } catch (NumberFormatException e) {
            return digitsOnly;
        }
    }

    public static Long parseLongAmount(String rawInput) {
        String digits = cleanNominalInput(rawInput);
        if (digits.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
