package com.unika.pmb.service;

import org.bson.types.ObjectId;

/** Satu baris data pendaftar untuk ditampilkan di TableView. */
public class PendaftarRow {

    private final ObjectId pendaftaranId;
    private final String noPendaftaran;
    private final String nama;
    private final String prodi;
    private final String jalur;
    private final String tanggal;
    private final String status;
    private final String nilaiTes;
    private final String nilaiRapor;
    private final String nilaiTotal;
    private final String hasil;

    public PendaftarRow(ObjectId pendaftaranId, String noPendaftaran, String nama, String prodi, String jalur,
                        String tanggal, String status, String nilaiTes, String nilaiRapor,
                        String nilaiTotal, String hasil) {
        this.pendaftaranId = pendaftaranId;
        this.noPendaftaran = noPendaftaran;
        this.nama = nama;
        this.prodi = prodi;
        this.jalur = jalur;
        this.tanggal = tanggal;
        this.status = status;
        this.nilaiTes = nilaiTes;
        this.nilaiRapor = nilaiRapor;
        this.nilaiTotal = nilaiTotal;
        this.hasil = hasil;
    }

    public ObjectId getPendaftaranId() { return pendaftaranId; }

    public String getNoPendaftaran() { return noPendaftaran; }

    public String getNama() { return nama; }

    public String getProdi() { return prodi; }

    public String getJalur() { return jalur; }

    public String getTanggal() { return tanggal; }

    public String getStatus() { return status; }

    public String getNilaiTes() { return nilaiTes; }

    public String getNilaiRapor() { return nilaiRapor; }

    public String getNilaiTotal() { return nilaiTotal; }

    public String getHasil() { return hasil; }

    @Override
    public String toString() {
        return noPendaftaran + " - " + nama;
    }
}
