package com.unika.pmb.model;

import org.bson.types.ObjectId;

import java.time.LocalDate;

/**
 * Calon mahasiswa, turunan dari User (INHERITANCE).
 * Biodata disimpan di collection calonMahasiswa, akunnya di collection users.
 */
public class CalonMahasiswa extends User {

    private ObjectId biodataId;
    private String noHp;
    private String nik;
    private String tempatLahir;
    private LocalDate tanggalLahir;
    private String jenisKelamin;
    private String agama;
    private String alamat;
    private String asalSekolah;
    private String jurusan;
    private int tahunLulus;
    private double nilaiRapor;

    public CalonMahasiswa() {
        super();
    }

    public CalonMahasiswa(String nama, String email, String password, String noHp) {
        super(nama, email, password);
        this.noHp = noHp;
    }

    @Override
    public String getRole() {
        return "CALON_MAHASISWA";
    }

    @Override
    public String getDashboardPath() {
        return "mhs_dashboard";
    }

    /** Biodata dianggap lengkap jika data utama sudah diisi. */
    public boolean isBiodataLengkap() {
        return isi(nik) && isi(tempatLahir) && tanggalLahir != null && isi(jenisKelamin)
                && isi(alamat) && isi(asalSekolah) && tahunLulus > 0 && nilaiRapor > 0;
    }

    private boolean isi(String s) {
        return s != null && !s.isBlank();
    }

    public ObjectId getBiodataId() { return biodataId; }

    public void setBiodataId(ObjectId biodataId) { this.biodataId = biodataId; }

    public String getNoHp() { return noHp; }

    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getNik() { return nik; }

    public void setNik(String nik) { this.nik = nik; }

    public String getTempatLahir() { return tempatLahir; }

    public void setTempatLahir(String tempatLahir) { this.tempatLahir = tempatLahir; }

    public LocalDate getTanggalLahir() { return tanggalLahir; }

    public void setTanggalLahir(LocalDate tanggalLahir) { this.tanggalLahir = tanggalLahir; }

    public String getJenisKelamin() { return jenisKelamin; }

    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    public String getAgama() { return agama; }

    public void setAgama(String agama) { this.agama = agama; }

    public String getAlamat() { return alamat; }

    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getAsalSekolah() { return asalSekolah; }

    public void setAsalSekolah(String asalSekolah) { this.asalSekolah = asalSekolah; }

    public String getJurusan() { return jurusan; }

    public void setJurusan(String jurusan) { this.jurusan = jurusan; }

    public int getTahunLulus() { return tahunLulus; }

    public void setTahunLulus(int tahunLulus) { this.tahunLulus = tahunLulus; }

    public double getNilaiRapor() { return nilaiRapor; }

    public void setNilaiRapor(double nilaiRapor) { this.nilaiRapor = nilaiRapor; }
}
