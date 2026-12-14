package com.unika.pmb.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {

    private static final DateTimeFormatter TANGGAL =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"));

    private FormatUtil() {
    }

    public static String tanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(TANGGAL);
    }

    public static String teks(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    public static String angka(double nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "%.2f", nilai);
    }
}
