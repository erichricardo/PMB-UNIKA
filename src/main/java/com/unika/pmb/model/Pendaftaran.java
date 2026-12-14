package com.unika.pmb.model;

import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pendaftaran implements Identifiable {

    private ObjectId id;
    private String noPendaftaran;
    private ObjectId calonMahasiswaId;
    private String jalur;
    private int gelombang;
    private ProgramStudi pilihan1;
    private ProgramStudi pilihan2;
    private StatusPendaftaran status;
    private LocalDate tanggalDaftar;
    private String catatanPanitia;
    private final List<Dokumen> dokumenList = new ArrayList<>();

    public Pendaftaran() {
        this.status = StatusPendaftaran.DRAFT;
        this.tanggalDaftar = LocalDate.now();
        this.catatanPanitia = "";
    }

    /** Menambah atau mengganti dokumen dengan jenis yang sama (relasi komposisi). */
    public void tambahDokumen(Dokumen dokumen) {
        dokumenList.removeIf(d -> d.getJenis().equals(dokumen.getJenis()));
        dokumenList.add(dokumen);
    }

    public void ubahStatus(StatusPendaftaran statusBaru) {
        this.status = statusBaru;
    }

    /** Lengkap jika kelima jenis dokumen wajib sudah diunggah. */
    public boolean isDokumenLengkap() {
        for (String jenis : Dokumen.JENIS_WAJIB) {
            boolean ada = dokumenList.stream().anyMatch(d -> d.getJenis().equals(jenis));
            if (!ada) {
                return false;
            }
        }
        return true;
    }

    public Dokumen getDokumen(String jenis) {
        return dokumenList.stream().filter(d -> d.getJenis().equals(jenis)).findFirst().orElse(null);
    }

    @Override
    public ObjectId getId() { return id; }

    @Override
    public void setId(ObjectId id) { this.id = id; }

    public String getNoPendaftaran() { return noPendaftaran; }

    public void setNoPendaftaran(String noPendaftaran) { this.noPendaftaran = noPendaftaran; }

    public ObjectId getCalonMahasiswaId() { return calonMahasiswaId; }

    public void setCalonMahasiswaId(ObjectId calonMahasiswaId) { this.calonMahasiswaId = calonMahasiswaId; }

    public String getJalur() { return jalur; }

    public void setJalur(String jalur) { this.jalur = jalur; }

    public int getGelombang() { return gelombang; }

    public void setGelombang(int gelombang) { this.gelombang = gelombang; }

    public ProgramStudi getPilihan1() { return pilihan1; }

    public void setPilihan1(ProgramStudi pilihan1) { this.pilihan1 = pilihan1; }

    public ProgramStudi getPilihan2() { return pilihan2; }

    public void setPilihan2(ProgramStudi pilihan2) { this.pilihan2 = pilihan2; }

    public StatusPendaftaran getStatus() { return status; }

    public void setStatus(StatusPendaftaran status) { this.status = status; }

    public LocalDate getTanggalDaftar() { return tanggalDaftar; }

    public void setTanggalDaftar(LocalDate tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }

    public String getCatatanPanitia() { return catatanPanitia; }

    public void setCatatanPanitia(String catatanPanitia) { this.catatanPanitia = catatanPanitia; }

    public List<Dokumen> getDokumenList() { return dokumenList; }
}
