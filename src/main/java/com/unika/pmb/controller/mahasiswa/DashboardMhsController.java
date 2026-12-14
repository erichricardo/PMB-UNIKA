package com.unika.pmb.controller.mahasiswa;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.DokumenDao;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.dao.PengumumanDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Dokumen;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.Pengumuman;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

import java.util.List;

/** Dashboard calon mahasiswa: ringkasan, progres, dan pengumuman terbaru. */
public class DashboardMhsController extends BasePageController {

    @FXML private Label lblSapaan;
    @FXML private Label lblBanner;
    @FXML private Label lblNo;
    @FXML private Label lblProdi;
    @FXML private Label lblJalur;
    @FXML private Label lblStatus;
    @FXML private Label lblProgres;
    @FXML private ProgressBar progress;
    @FXML private VBox boxTahap;
    @FXML private VBox boxPengumuman;

    private String halamanLanjut = "mhs_formulir";

    @Override
    protected void muatData() {
        CalonMahasiswa cm = Session.getCalonMahasiswa();
        lblSapaan.setText("Halo, " + cm.getNama() + "!");

        Pendaftaran p = new PendaftaranDao().findByCalonMahasiswaId(cm.getBiodataId());
        if (p != null) {
            for (Dokumen d : new DokumenDao().findByPendaftaranId(p.getId())) {
                p.tambahDokumen(d);
            }
        }

        String[] judul = {"Registrasi Akun", "Mengisi Formulir Biodata", "Memilih Program Studi",
                "Unggah Dokumen", "Verifikasi Panitia"};
        boolean[] selesai = {true, cm.isBiodataLengkap(), p != null,
                p != null && p.isDokumenLengkap(), p != null && p.getStatus().sudahDiverifikasi()};
        String[] tujuan = {"mhs_formulir", "mhs_formulir", "mhs_prodi", "mhs_dokumen", "mhs_status"};

        boxTahap.getChildren().clear();
        int jumlahSelesai = 0;
        halamanLanjut = "mhs_status";
        boolean sudahKetemu = false;
        for (int i = 0; i < judul.length; i++) {
            String state;
            if (selesai[i]) {
                state = "done";
                jumlahSelesai++;
            } else if (i == 4 && p != null && p.getStatus() == StatusPendaftaran.PERLU_REVISI) {
                state = "danger";
            } else if (i == 4 && p != null && p.getStatus() == StatusPendaftaran.MENUNGGU_VERIFIKASI) {
                state = "current";
            } else {
                state = "todo";
            }
            if (!selesai[i] && !sudahKetemu) {
                halamanLanjut = (i == 4 && p != null && p.getStatus() == StatusPendaftaran.PERLU_REVISI)
                        ? "mhs_dokumen" : tujuan[i];
                sudahKetemu = true;
            }
            boxTahap.getChildren().add(Ui.tahap(judul[i], keterangan(i, selesai[i], p), state));
        }
        progress.setProgress(jumlahSelesai / 5.0);
        lblProgres.setText(jumlahSelesai + " dari 5 tahap selesai");
        lblBanner.setText(teksBanner(p, jumlahSelesai));

        lblNo.setText(p == null ? "-" : p.getNoPendaftaran());
        lblProdi.setText(p == null || p.getPilihan1() == null ? "-" : p.getPilihan1().getNama());
        lblJalur.setText(p == null ? "-" : p.getJalur() + " - Gelombang " + p.getGelombang());
        Ui.setBadge(lblStatus, p == null ? null : p.getStatus());

        boxPengumuman.getChildren().clear();
        List<Pengumuman> daftar = new PengumumanDao().findTerbit();
        if (daftar.isEmpty()) {
            boxPengumuman.getChildren().add(Ui.label("Belum ada pengumuman.", "muted"));
        }
        for (int i = 0; i < Math.min(3, daftar.size()); i++) {
            boxPengumuman.getChildren().add(Ui.itemPengumuman(daftar.get(i), false));
        }
    }

    private String keterangan(int tahap, boolean selesai, Pendaftaran p) {
        switch (tahap) {
            case 0: return "Akun sudah dibuat";
            case 1: return selesai ? "Biodata lengkap" : "Lengkapi biodata dan data pendidikan";
            case 2: return selesai ? p.getNoPendaftaran() : "Pilih jalur dan program studi";
            case 3: return selesai ? "5 dari 5 dokumen" : (p == null ? "Belum dapat diunggah"
                    : p.getDokumenList().size() + " dari 5 dokumen");
            default: return p == null ? "Menunggu pendaftaran" : p.getStatus().getLabel();
        }
    }

    private String teksBanner(Pendaftaran p, int jumlahSelesai) {
        if (p == null) {
            return "Lengkapi biodata dan pilih program studi untuk mendapatkan nomor pendaftaran.";
        }
        switch (p.getStatus()) {
            case MENUNGGU_VERIFIKASI: return "Dokumenmu sedang diperiksa panitia. Pantau statusnya secara berkala.";
            case PERLU_REVISI: return "Ada dokumen yang perlu diperbaiki. Lihat catatan panitia di halaman Upload Dokumen.";
            case TERVERIFIKASI: return "Dokumen sudah terverifikasi. Tunggu jadwal dan hasil seleksi.";
            case LULUS:
            case TIDAK_LULUS: return "Hasil seleksi sudah diumumkan. Buka menu Pengumuman.";
            default: return "Pendaftaranmu sudah " + (jumlahSelesai * 20)
                    + "% lengkap. Lanjutkan tahap berikutnya.";
        }
    }

    @FXML
    private void lanjutkan() {
        Navigator.go(halamanLanjut);
    }
}
