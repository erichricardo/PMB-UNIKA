package com.unika.pmb.model;

/**
 * Admin / panitia PMB, turunan dari User (INHERITANCE).
 */
public class Admin extends User {

    private String jabatan;

    public Admin() {
        super();
    }

    public Admin(String nama, String email, String password, String jabatan) {
        super(nama, email, password);
        this.jabatan = jabatan;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String getDashboardPath() {
        return "admin_dashboard";
    }

    /** Menandai dokumen valid atau tidak valid beserta catatannya. */
    public void verifikasiDokumen(Dokumen dokumen, boolean valid, String catatan) {
        if (valid) {
            dokumen.tandaiValid();
        } else {
            dokumen.tandaiTidakValid(catatan);
        }
    }

    /** Menetapkan hasil seleksi berdasarkan nilai total. */
    public void tetapkanHasil(Seleksi seleksi) {
        seleksi.setHasil(seleksi.isLulus() ? "LULUS" : "TIDAK_LULUS");
    }

    public String getJabatan() { return jabatan; }

    public void setJabatan(String jabatan) { this.jabatan = jabatan; }
}
