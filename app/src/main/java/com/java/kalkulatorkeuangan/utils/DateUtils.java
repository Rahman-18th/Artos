package com.java.kalkulatorkeuangan.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public final class DateUtils {
    private static final String[] MONTH_NAMES = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private static final String[] SHORT_MONTH_NAMES = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private static final String[] DAY_NAMES = {
            "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    };

    private DateUtils() {
    }

    public static String toIsoDate(int year, int month1Based, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, day);
    }

    public static ParsedDate parseDate(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            return ParsedDate.invalid();
        }
        String trimmed = rawDate.trim();

        // Standard ISO YYYY-MM-DD
        if (trimmed.contains("-")) {
            String[] parts = trimmed.split("-");
            if (parts.length == 3) {
                return buildValidated(parts[0], parts[1], parts[2]);
            }
        }

        // Legacy d/M/yyyy
        if (trimmed.contains("/")) {
            String[] parts = trimmed.split("/");
            if (parts.length == 3) {
                return buildValidated(parts[2], parts[1], parts[0]);
            }
        }

        return ParsedDate.invalid();
    }

    private static ParsedDate buildValidated(String yearStr, String monthStr, String dayStr) {
        try {
            int year = Integer.parseInt(yearStr.trim());
            int month = Integer.parseInt(monthStr.trim());
            int day = Integer.parseInt(dayStr.trim());

            if (month < 1 || month > 12 || day < 1 || day > 31 || year < 1) {
                return ParsedDate.invalid();
            }

            Calendar cal = Calendar.getInstance();
            cal.setLenient(false);
            cal.clear();
            cal.set(year, month - 1, day);
            cal.getTime();
            return new ParsedDate(true, year, month, day);
        } catch (IllegalArgumentException e) {
            return ParsedDate.invalid();
        }
    }

    public static String formatIndonesianMonthYear(Calendar date) {
        return MONTH_NAMES[date.get(Calendar.MONTH)] + " " + date.get(Calendar.YEAR);
    }

    public static String formatFullDate(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d MMMM yyyy", new Locale("id", "ID"));
        return sdf.format(calendar.getTime()).toUpperCase(new Locale("id", "ID"));
    }

    public static String getShortMonthName(int monthIndex0Based) {
        if (monthIndex0Based < 0 || monthIndex0Based >= SHORT_MONTH_NAMES.length) {
            return "Des";
        }
        return SHORT_MONTH_NAMES[monthIndex0Based];
    }

    public static String formatDisplayDateShortYear(int year, int month0Based, int day) {
        Calendar selectedDate = Calendar.getInstance();
        selectedDate.clear();
        selectedDate.set(year, month0Based, day);

        String dateText = day + " " + MONTH_NAMES[month0Based] + " "
                + String.format(Locale.US, "%02d", year % 100);
        return prefixRelativeDay(selectedDate, dateText);
    }

    public static String formatGroupHeader(ParsedDate parsed) {
        if (!parsed.valid) {
            return "Tanggal tidak valid";
        }
        Calendar selectedDate = Calendar.getInstance();
        selectedDate.clear();
        selectedDate.set(parsed.year, parsed.month - 1, parsed.day);

        String dateText = parsed.day + " " + MONTH_NAMES[parsed.month - 1] + " " + parsed.year;
        return prefixRelativeDay(selectedDate, dateText);
    }

    private static String prefixRelativeDay(Calendar selectedDate, String dateText) {
        Calendar today = Calendar.getInstance();
        clearTime(today);

        Calendar yesterday = (Calendar) today.clone();
        yesterday.add(Calendar.DAY_OF_MONTH, -1);

        if (isSameDate(selectedDate, today)) {
            return "Hari ini, " + dateText;
        }
        if (isSameDate(selectedDate, yesterday)) {
            return "Kemarin, " + dateText;
        }
        return DAY_NAMES[selectedDate.get(Calendar.DAY_OF_WEEK) - 1] + ", " + dateText;
    }

    private static void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    private static boolean isSameDate(Calendar first, Calendar second) {
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR)
                && first.get(Calendar.MONTH) == second.get(Calendar.MONTH)
                && first.get(Calendar.DAY_OF_MONTH) == second.get(Calendar.DAY_OF_MONTH);
    }

    public static final class ParsedDate {
        public final boolean valid;
        public final int year;
        public final int month; // 1-based
        public final int day;

        public ParsedDate(boolean valid, int year, int month, int day) {
            this.valid = valid;
            this.year = year;
            this.month = month;
            this.day = day;
        }

        public static ParsedDate invalid() {
            return new ParsedDate(false, 0, 0, 0);
        }

        public String toIso() {
            return valid ? DateUtils.toIsoDate(year, month, day) : "";
        }
    }
}
