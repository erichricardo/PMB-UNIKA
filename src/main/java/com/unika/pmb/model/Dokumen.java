package com.unika.pmb.model;

import org.bson.types.ObjectId;

import java.time.LocalDate;

public class Dokumen implements Identifiable {

    /** Lima jenis dokumen wajib. */
    public static final String[] JENIS_WAJIB = {"PAS_FOTO", "KTP_KK", "IJAZAH_SKL", "RAPOR", "BUKTI_BAYAR"};

    public static final String MENUNGGU = "MENUNGGU";
    public static final String VALID = "VALID";
    public static final String TIDAK_VALID = "TIDAK_VALID";

    private ObjectId id;
    private ObjectId pendaftaranId;
    private String jenis;
    private String namaFile;
    private String path;
    private String statusVerifikasi;
    private String catatan;
    private LocalDate tanggalUnggah;

    public Dokumen() {
    }

    public Dokumen(ObjectId pendaftaranId, String jenis, String namaFile, String path) {
        this.pendaftaranId = pendaftaranId;
        this.jenis = jenis;
        this.namaFile = namaFile;
        this.path = path;
        this.statusVerifikasi = MENUNGGU;
        this.catatan = "";
        this.tanggalUnggah = LocalDate.now();
    }

    public void tandaiValid() {
        this.statusVerifikasi = VALID;
        this.catatan = "";
    }

    public void tandaiTidakValid(String catatan) {
        this.statusVerifikasi = TIDAK_VALID;
        this.catatan = catatan;
    }

    /** Nama jenis dokumen yang mudah dibaca. */
    public static String labelJenis(String jenis) {
        switch (jenis) {
            case "PAS_FOTO": return "Pas Foto 3x4";
            case "KTP_KK": return "Scan KTP / Kartu Keluarga";
            case "IJAZAH_SKL": return "Ijazah / SKL";
            case "RAPOR": return "Rapor Semester 1-5";
            case "BUKTI_BAYAR": return "Bukti Pembayaran";
            default: return jenis;
        }
    }

    @Override
    public ObjectId getId() { return id; }

    @Override
    public void setId(ObjectId id) { this.id = id; }

    public ObjectId getPendaftaranId() { return pendaftaranId; }

    public void setPendaftaranId(ObjectId pendaftaranId) { this.pendaftaranId = pendaftaranId; }

    public String getJenis() { return jenis; }

    public void setJenis(String jenis) { this.jenis = jenis; }

    public String getNamaFile() { return namaFile; }

    public void setNamaFile(String namaFile) { this.namaFile = namaFile; }

    public String getPath() { return path; }

    public void setPath(String path) { this.path = path; }

    public String getStatusVerifikasi() { return statusVerifikasi; }

    public void setStatusVerifikasi(String statusVerifikasi) { this.statusVerifikasi = statusVerifikasi; }

    public String getCatatan() { return catatan; }

    public void setCatatan(String catatan) { this.catatan = catatan; }

    public LocalDate getTanggalUnggah() { return tanggalUnggah; }

    public void setTanggalUnggah(LocalDate tanggalUnggah) { this.tanggalUnggah = tanggalUnggah; }
}
