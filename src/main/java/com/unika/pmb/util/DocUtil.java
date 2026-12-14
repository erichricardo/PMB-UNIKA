package com.unika.pmb.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/** Konversi tipe data antara Java dan MongoDB. */
public final class DocUtil {

    private static final ZoneId ZONA = ZoneId.systemDefault();

    private DocUtil() {
    }

    public static Date toDate(LocalDate tanggal) {
        return tanggal == null ? null : Date.from(tanggal.atStartOfDay(ZONA).toInstant());
    }

    public static Date toDate(LocalDateTime waktu) {
        return waktu == null ? null : Date.from(waktu.atZone(ZONA).toInstant());
    }

    public static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toInstant().atZone(ZONA).toLocalDate();
    }

    public static LocalDateTime toLocalDateTime(Date date) {
        return date == null ? null : date.toInstant().atZone(ZONA).toLocalDateTime();
    }

    /** Angka dari MongoDB bisa Integer atau Double, jadi dibaca sebagai Number. */
    public static int toInt(Object nilai) {
        return nilai instanceof Number ? ((Number) nilai).intValue() : 0;
    }

    public static double toDouble(Object nilai) {
        return nilai instanceof Number ? ((Number) nilai).doubleValue() : 0.0;
    }
}
