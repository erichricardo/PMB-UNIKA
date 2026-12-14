package com.unika.pmb.controller.mahasiswa;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.dao.PengumumanDao;
import com.unika.pmb.dao.SeleksiDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.Pengumuman;
import com.unika.pmb.model.Seleksi;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.util.FormatUtil;
import com.unika.pmb.util.Session;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

import java.util.List;

/** Hasil seleksi dan daftar pengumuman (READ). */
public class PengumumanMhsController extends BasePageController {

    @FXML private VBox boxHasil;
    @FXML private VBox boxPengumuman;

    @Override
    protected void muatData() {
        CalonMahasiswa cm = Session.getCalonMahasiswa();
        Pendaftaran p = new PendaftaranDao().findByCalonMahasiswaId(cm.getBiodataId());
        boxHasil.getChildren().clear();
        boxHasil.getStyleClass().removeAll("hasil-lulus", "hasil-gagal", "hasil-tunggu");

        if (p != null && p.getStatus() == StatusPendaftaran.LULUS) {
            Seleksi s = new SeleksiDao().findByPendaftaranId(p.getId());
            boxHasil.getStyleClass().add("hasil-lulus");
            boxHasil.getChildren().addAll(
                    Ui.label("HASIL SELEKSI PMB 2027/2028", "hasil-kecil"),
                    Ui.label("Selamat, " + cm.getNama() + "!", "hasil-judul"),
                    Ui.label("Anda dinyatakan LULUS seleksi pada Program Studi "
                            + p.getPilihan1().getNama() + ". Silakan lakukan daftar ulang sesuai jadwal.", "hasil-teks"),
                    Ui.label("No. Pendaftaran " + p.getNoPendaftaran()
                            + (s == null ? "" : "   \u2022   Nilai total " + FormatUtil.angka(s.hitungNilaiTotal())),
                            "hasil-teks"));
        } else if (p != null && p.getStatus() == StatusPendaftaran.TIDAK_LULUS) {
            boxHasil.getStyleClass().add("hasil-gagal");
            boxHasil.getChildren().addAll(
                    Ui.label("HASIL SELEKSI PMB 2027/2028", "hasil-kecil"),
                    Ui.label("Mohon maaf, " + cm.getNama(), "hasil-judul"),
                    Ui.label("Anda belum dinyatakan lulus pada seleksi ini. Tetap semangat dan coba gelombang berikutnya.",
                            "hasil-teks"));
        } else {
            boxHasil.getStyleClass().add("hasil-tunggu");
            boxHasil.getChildren().addAll(
                    Ui.label("Hasil seleksi belum diumumkan", "hasil-judul-gelap"),
                    Ui.label("Hasil akan tampil di sini setelah panitia menetapkan hasil seleksi.", "muted"));
        }

        boxPengumuman.getChildren().clear();
        List<Pengumuman> daftar = new PengumumanDao().findTerbit();
        if (daftar.isEmpty()) {
            boxPengumuman.getChildren().add(Ui.label("Belum ada pengumuman.", "muted"));
        }
        for (Pengumuman item : daftar) {
            boxPengumuman.getChildren().add(Ui.itemPengumuman(item, true));
        }
    }
}
