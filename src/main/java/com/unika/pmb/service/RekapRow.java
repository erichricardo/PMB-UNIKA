package com.unika.pmb.service;

/** Satu baris rekap per program studi untuk halaman laporan. */
public class RekapRow {

    private final String prodi;
    private int pendaftar;
    private int terverifikasi;
    private int lulus;
    private int tidakLulus;

    public RekapRow(String prodi) {
        this.prodi = prodi;
    }

    public void tambah(boolean terverifikasi, boolean lulus, boolean tidakLulus) {
        this.pendaftar++;
        if (terverifikasi) this.terverifikasi++;
        if (lulus) this.lulus++;
        if (tidakLulus) this.tidakLulus++;
    }

    public String getProdi() { return prodi; }

    public int getPendaftar() { return pendaftar; }

    public int getTerverifikasi() { return terverifikasi; }

    public int getLulus() { return lulus; }

    public int getTidakLulus() { return tidakLulus; }
}
