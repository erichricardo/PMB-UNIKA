package com.unika.pmb.model;

import org.bson.types.ObjectId;

public class ProgramStudi implements Identifiable {

    private ObjectId id;
    private String kode;
    private String nama;
    private String fakultas;
    private String jenjang;
    private int kuota;

    public ProgramStudi() {
    }

    public ProgramStudi(String kode, String nama, String fakultas, String jenjang, int kuota) {
        this.kode = kode;
        this.nama = nama;
        this.fakultas = fakultas;
        this.jenjang = jenjang;
        this.kuota = kuota;
    }

    @Override
    public ObjectId getId() { return id; }

    @Override
    public void setId(ObjectId id) { this.id = id; }

    public String getKode() { return kode; }

    public void setKode(String kode) { this.kode = kode; }

    public String getNama() { return nama; }

    public void setNama(String nama) { this.nama = nama; }

    public String getFakultas() { return fakultas; }

    public void setFakultas(String fakultas) { this.fakultas = fakultas; }

    public String getJenjang() { return jenjang; }

    public void setJenjang(String jenjang) { this.jenjang = jenjang; }

    public int getKuota() { return kuota; }

    public void setKuota(int kuota) { this.kuota = kuota; }

    /** Teks yang tampil di ComboBox. */
    @Override
    public String toString() {
        return nama;
    }
}
