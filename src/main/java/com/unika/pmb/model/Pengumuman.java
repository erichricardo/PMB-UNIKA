package com.unika.pmb.model;

import org.bson.types.ObjectId;

import java.time.LocalDate;

public class Pengumuman implements Identifiable {

    public static final String DRAFT = "DRAFT";
    public static final String TERBIT = "TERBIT";

    private ObjectId id;
    private String judul;
    private String kategori;
    private String isi;
    private LocalDate tanggalTerbit;
    private String status;
    private ObjectId adminId;

    public Pengumuman() {
        this.status = DRAFT;
    }

    public Pengumuman(String judul, String kategori, String isi, ObjectId adminId) {
        this.judul = judul;
        this.kategori = kategori;
        this.isi = isi;
        this.adminId = adminId;
        this.status = DRAFT;
        this.tanggalTerbit = LocalDate.now();
    }

    public void publikasikan() {
        this.status = TERBIT;
        this.tanggalTerbit = LocalDate.now();
    }

    @Override
    public ObjectId getId() { return id; }

    @Override
    public void setId(ObjectId id) { this.id = id; }

    public String getJudul() { return judul; }

    public void setJudul(String judul) { this.judul = judul; }

    public String getKategori() { return kategori; }

    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getIsi() { return isi; }

    public void setIsi(String isi) { this.isi = isi; }

    public LocalDate getTanggalTerbit() { return tanggalTerbit; }

    public void setTanggalTerbit(LocalDate tanggalTerbit) { this.tanggalTerbit = tanggalTerbit; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public ObjectId getAdminId() { return adminId; }

    public void setAdminId(ObjectId adminId) { this.adminId = adminId; }
}
