package com.java.kalkulatorkeuangan;

import com.java.kalkulatorkeuangan.utils.CurrencyUtils;
import com.java.kalkulatorkeuangan.utils.DateUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UtilsUnitTest {

    @Test
    public void currencyFormatter_formatsRupiahDeterministically() {
        assertEquals("Rp 0", CurrencyUtils.formatRupiah(0));
        assertEquals("Rp 5.000.000", CurrencyUtils.formatRupiah(5_000_000L));
        assertEquals("- Rp 125.000", CurrencyUtils.formatRupiah(-125_000L));
        assertEquals("+ Rp 250.000", CurrencyUtils.formatSignedRupiah(250_000L));
        assertEquals(Long.valueOf(75000L), CurrencyUtils.parseLongAmount("Rp 75.000"));
    }

    @Test
    public void dateUtils_parsesIsoAndLegacyFormats() {
        DateUtils.ParsedDate iso = DateUtils.parseDate("2026-04-05");
        assertTrue(iso.valid);
        assertEquals(2026, iso.year);
        assertEquals(4, iso.month);
        assertEquals(5, iso.day);
        assertEquals("2026-04-05", iso.toIso());

        DateUtils.ParsedDate legacy = DateUtils.parseDate("5/4/2026");
        assertTrue(legacy.valid);
        assertEquals("2026-04-05", legacy.toIso());

        assertFalse(DateUtils.parseDate("31/2/2026").valid);
        assertFalse(DateUtils.parseDate("").valid);
    }
}
