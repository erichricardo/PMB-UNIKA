package com.unika.pmb.model;

/** Daftar status pendaftaran yang tetap (enumeration). */
public enum StatusPendaftaran {
    DRAFT("Draft"),
    MENUNGGU_VERIFIKASI("Menunggu Verifikasi"),
    PERLU_REVISI("Perlu Revisi"),
    TERVERIFIKASI("Terverifikasi"),
    LULUS("Lulus"),
    TIDAK_LULUS("Tidak Lulus");

    private final String label;

    StatusPendaftaran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Status yang menandakan dokumen sudah lolos verifikasi. */
    public boolean sudahDiverifikasi() {
        return this == TERVERIFIKASI || this == LULUS || this == TIDAK_LULUS;
    }
}
