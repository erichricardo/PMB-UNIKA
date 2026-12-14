package com.unika.pmb.model;

import org.bson.types.ObjectId;

import java.time.LocalDate;

public class Seleksi implements Identifiable {

    /** Batas nilai total untuk dinyatakan lulus. */
    public static final double NILAI_MINIMUM = 75.0;

    private ObjectId id;
    private ObjectId pendaftaranId;
    private double nilaiTes;
    private double nilaiRapor;
    private String hasil;
    private LocalDate tanggalDinilai;

    public Seleksi() {
        this.hasil = "BELUM_DINILAI";
    }

    public Seleksi(ObjectId pendaftaranId, double nilaiTes, double nilaiRapor) {
        this.pendaftaranId = pendaftaranId;
        this.nilaiTes = nilaiTes;
        this.nilaiRapor = nilaiRapor;
        this.hasil = "BELUM_DINILAI";
        this.tanggalDinilai = LocalDate.now();
    }

    /** Nilai total = 50% nilai tes + 50% nilai rapor. */
    public double hitungNilaiTotal() {
        return Math.round((0.5 * nilaiTes + 0.5 * nilaiRapor) * 100.0) / 100.0;
    }

    public boolean isLulus() {
        return hitungNilaiTotal() >= NILAI_MINIMUM;
    }

    @Override
    public ObjectId getId() { return id; }

    @Override
    public void setId(ObjectId id) { this.id = id; }

    public ObjectId getPendaftaranId() { return pendaftaranId; }

    public void setPendaftaranId(ObjectId pendaftaranId) { this.pendaftaranId = pendaftaranId; }

    public double getNilaiTes() { return nilaiTes; }

    public void setNilaiTes(double nilaiTes) { this.nilaiTes = nilaiTes; }

    public double getNilaiRapor() { return nilaiRapor; }

    public void setNilaiRapor(double nilaiRapor) { this.nilaiRapor = nilaiRapor; }

    public String getHasil() { return hasil; }

    public void setHasil(String hasil) { this.hasil = hasil; }

    public LocalDate getTanggalDinilai() { return tanggalDinilai; }

    public void setTanggalDinilai(LocalDate tanggalDinilai) { this.tanggalDinilai = tanggalDinilai; }
}
