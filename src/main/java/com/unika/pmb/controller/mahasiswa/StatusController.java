package com.unika.pmb.controller.mahasiswa;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.DokumenDao;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.dao.SeleksiDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Dokumen;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.Seleksi;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.util.FormatUtil;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Riwayat dan status proses pendaftaran (READ). */
public class StatusController extends BasePageController {

    @FXML private VBox boxRiwayat;
    @FXML private VBox boxRingkasan;
    @FXML private Label lblCatatan;

    @Override
    protected void muatData() {
        CalonMahasiswa cm = Session.getCalonMahasiswa();
        Pendaftaran p = new PendaftaranDao().findByCalonMahasiswaId(cm.getBiodataId());
        Seleksi s = null;
        if (p != null) {
            for (Dokumen d : new DokumenDao().findByPendaftaranId(p.getId())) {
                p.tambahDokumen(d);
            }
            s = new SeleksiDao().findByPendaftaranId(p.getId());
        }

        boxRiwayat.getChildren().clear();
        boxRiwayat.getChildren().add(Ui.tahap("Registrasi Akun",
                FormatUtil.tanggal(cm.getCreatedAt() == null ? null : cm.getCreatedAt().toLocalDate()), "done"));
        boxRiwayat.getChildren().add(Ui.tahap("Pengisian Formulir",
                cm.isBiodataLengkap() ? "Biodata lengkap" : "Belum lengkap", cm.isBiodataLengkap() ? "done" : "todo"));
        boxRiwayat.getChildren().add(Ui.tahap("Pemilihan Program Studi",
                p == null ? "Belum memilih" : "Didaftarkan " + FormatUtil.tanggal(p.getTanggalDaftar()),
                p == null ? "todo" : "done"));
        boolean lengkap = p != null && p.isDokumenLengkap();
        boxRiwayat.getChildren().add(Ui.tahap("Unggah Dokumen",
                p == null ? "Belum dapat diunggah" : p.getDokumenList().size() + " dari 5 dokumen",
                lengkap ? "done" : "todo"));

        String stateVerifikasi = "todo";
        String ketVerifikasi = "Menunggu dokumen dikirim";
        if (p != null) {
            if (p.getStatus().sudahDiverifikasi()) {
                stateVerifikasi = "done";
                ketVerifikasi = "Semua dokumen valid";
            } else if (p.getStatus() == StatusPendaftaran.MENUNGGU_VERIFIKASI) {
                stateVerifikasi = "current";
                ketVerifikasi = "Sedang diperiksa panitia";
            } else if (p.getStatus() == StatusPendaftaran.PERLU_REVISI) {
                stateVerifikasi = "danger";
                ketVerifikasi = "Ada dokumen yang harus diperbaiki";
            }
        }
        boxRiwayat.getChildren().add(Ui.tahap("Verifikasi Dokumen", ketVerifikasi, stateVerifikasi));
        boxRiwayat.getChildren().add(Ui.tahap("Seleksi",
                s == null ? "Menunggu penilaian" : "Nilai total " + FormatUtil.angka(s.hitungNilaiTotal()),
                s == null ? "todo" : "done"));
        boolean diumumkan = p != null
                && (p.getStatus() == StatusPendaftaran.LULUS || p.getStatus() == StatusPendaftaran.TIDAK_LULUS);
        boxRiwayat.getChildren().add(Ui.tahap("Pengumuman Hasil",
                diumumkan ? p.getStatus().getLabel() : "Belum diumumkan", diumumkan ? "done" : "todo"));

        boxRingkasan.getChildren().clear();
        boxRingkasan.getChildren().add(Ui.kv("No. Pendaftaran", p == null ? "-" : p.getNoPendaftaran()));
        boxRingkasan.getChildren().add(Ui.kv("Nama", cm.getNama()));
        boxRingkasan.getChildren().add(Ui.kv("Pilihan 1",
                p == null || p.getPilihan1() == null ? "-" : p.getPilihan1().getNama()));
        boxRingkasan.getChildren().add(Ui.kv("Pilihan 2",
                p == null || p.getPilihan2() == null ? "-" : p.getPilihan2().getNama()));
        boxRingkasan.getChildren().add(Ui.kv("Jalur", p == null ? "-" : p.getJalur()));
        boxRingkasan.getChildren().add(Ui.kv("Gelombang", p == null ? "-" : String.valueOf(p.getGelombang())));
        boxRingkasan.getChildren().add(Ui.kv("Status", p == null ? "Belum mendaftar" : p.getStatus().getLabel()));

        String catatan = p == null || p.getCatatanPanitia().isBlank()
                ? "Belum ada catatan dari panitia." : p.getCatatanPanitia();
        lblCatatan.setText(catatan);
    }

    @FXML
    private void goPengumuman() {
        Navigator.go("mhs_pengumuman");
    }
}
