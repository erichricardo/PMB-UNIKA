package com.unika.pmb.controller.admin;

import com.unika.pmb.App;
import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.CalonMahasiswaDao;
import com.unika.pmb.dao.DokumenDao;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.dao.SeleksiDao;
import com.unika.pmb.dao.UserDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Dokumen;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.Seleksi;
import com.unika.pmb.model.User;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.FormatUtil;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.bson.types.ObjectId;

import java.io.File;

/** Detail lengkap satu pendaftar (READ dari beberapa collection). */
public class DetailPendaftarController extends BasePageController {

    @FXML private Label lblNama;
    @FXML private Label lblInfo;
    @FXML private Label lblStatus;
    @FXML private VBox boxBiodata;
    @FXML private VBox boxPendidikan;
    @FXML private VBox boxPilihan;
    @FXML private VBox boxDokumen;
    @FXML private VBox boxSeleksi;

    private ObjectId pendaftaranId;

    @Override
    protected void muatData() {
        pendaftaranId = (ObjectId) Navigator.getParameter();
        Pendaftaran p = pendaftaranId == null ? null : new PendaftaranDao().findById(pendaftaranId);
        if (p == null) {
            lblNama.setText("Data tidak ditemukan");
            return;
        }
        CalonMahasiswa cm = new CalonMahasiswaDao().findById(p.getCalonMahasiswaId());
        User akun = cm == null ? null : new UserDao().findById(cm.getId());

        lblNama.setText(cm == null ? "-" : cm.getNama());
        lblInfo.setText(p.getNoPendaftaran() + "   \u2022   Jalur " + p.getJalur()
                + "   \u2022   Mendaftar " + FormatUtil.tanggal(p.getTanggalDaftar()));
        Ui.setBadge(lblStatus, p.getStatus());

        boxBiodata.getChildren().clear();
        boxPendidikan.getChildren().clear();
        if (cm != null) {
            boxBiodata.getChildren().addAll(
                    Ui.kv("Nama Lengkap", cm.getNama()),
                    Ui.kv("NIK", cm.getNik()),
                    Ui.kv("Tempat, Tgl Lahir", FormatUtil.teks(cm.getTempatLahir()) + ", "
                            + FormatUtil.tanggal(cm.getTanggalLahir())),
                    Ui.kv("Jenis Kelamin", cm.getJenisKelamin()),
                    Ui.kv("Agama", cm.getAgama()),
                    Ui.kv("Email", akun == null ? "-" : akun.getEmail()),
                    Ui.kv("No. HP", cm.getNoHp()),
                    Ui.kv("Alamat", cm.getAlamat()));
            boxPendidikan.getChildren().addAll(
                    Ui.kv("Asal Sekolah", cm.getAsalSekolah()),
                    Ui.kv("Jurusan", cm.getJurusan()),
                    Ui.kv("Tahun Lulus", cm.getTahunLulus() > 0 ? String.valueOf(cm.getTahunLulus()) : "-"),
                    Ui.kv("Rata-rata Rapor", FormatUtil.angka(cm.getNilaiRapor())));
        }

        boxPilihan.getChildren().setAll(
                Ui.kv("Pilihan 1", p.getPilihan1() == null ? "-" : p.getPilihan1().getNama()),
                Ui.kv("Pilihan 2", p.getPilihan2() == null ? "-" : p.getPilihan2().getNama()),
                Ui.kv("Jalur", p.getJalur()),
                Ui.kv("Gelombang", String.valueOf(p.getGelombang())));

        boxDokumen.getChildren().clear();
        for (Dokumen d : new DokumenDao().findByPendaftaranId(p.getId())) {
            p.tambahDokumen(d);
        }
        for (String jenis : Dokumen.JENIS_WAJIB) {
            Dokumen d = p.getDokumen(jenis);
            Label nama = Ui.label(Dokumen.labelJenis(jenis), "kv-value");
            HBox.setHgrow(nama, Priority.ALWAYS);
            String status = d == null ? null : d.getStatusVerifikasi();
            HBox row = new HBox(10, nama, Ui.badge(Ui.labelStatusDokumen(status), Ui.jenisBadgeDokumen(status)));
            if (d != null) {
                Button buka = new Button("Buka");
                buka.getStyleClass().add("btn-small");
                buka.setOnAction(e -> bukaFile(d));
                row.getChildren().add(buka);
            }
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("list-item");
            boxDokumen.getChildren().add(row);
        }

        Seleksi s = new SeleksiDao().findByPendaftaranId(p.getId());
        boxSeleksi.getChildren().clear();
        if (s == null) {
            boxSeleksi.getChildren().add(Ui.label("Belum dinilai.", "muted"));
        } else {
            boxSeleksi.getChildren().addAll(
                    Ui.kv("Nilai Tes", FormatUtil.angka(s.getNilaiTes())),
                    Ui.kv("Nilai Rapor", FormatUtil.angka(s.getNilaiRapor())),
                    Ui.kv("Nilai Total", FormatUtil.angka(s.hitungNilaiTotal())),
                    Ui.kv("Hasil", "LULUS".equals(s.getHasil()) ? "Lulus" : "Tidak Lulus"));
        }
    }

    static void bukaFile(Dokumen d) {
        File file = d.getPath() == null ? null : new File(d.getPath());
        if (file == null || !file.exists()) {
            AlertUtil.peringatan("File tidak ditemukan",
                    "File " + d.getNamaFile() + " tidak ada di komputer ini (data simulasi).");
            return;
        }
        try {
            App.hostServices().showDocument(file.toURI().toString());
        } catch (RuntimeException e) {
            AlertUtil.peringatan("Tidak dapat membuka file", e.getMessage());
        }
    }

    @FXML
    private void kembali() {
        Navigator.go("admin_pendaftar");
    }

    @FXML
    private void keVerifikasi() {
        Navigator.go("admin_verifikasi", pendaftaranId);
    }
}
