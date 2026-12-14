package com.unika.pmb.controller.mahasiswa;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.DokumenDao;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.model.Dokumen;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

/** Unggah dokumen persyaratan (CREATE / UPDATE collection dokumen). */
public class DokumenController extends BasePageController {

    private static final long MAKS_UKURAN = 2L * 1024 * 1024;

    @FXML private Label lblInfo;
    @FXML private Label lblCatatan;
    @FXML private VBox boxDokumen;
    @FXML private Button btnKirim;

    private PendaftaranDao pendaftaranDao;
    private DokumenDao dokumenDao;
    private Pendaftaran pendaftaran;

    @Override
    protected void muatData() {
        pendaftaranDao = new PendaftaranDao();
        dokumenDao = new DokumenDao();
        boxDokumen.getChildren().clear();
        lblCatatan.setText("");

        pendaftaran = pendaftaranDao.findByCalonMahasiswaId(Session.getCalonMahasiswa().getBiodataId());
        if (pendaftaran == null) {
            lblInfo.setText("Pilih program studi terlebih dahulu untuk mendapatkan nomor pendaftaran.");
            btnKirim.setDisable(true);
            return;
        }
        for (Dokumen d : dokumenDao.findByPendaftaranId(pendaftaran.getId())) {
            pendaftaran.tambahDokumen(d);
        }
        boolean bisaDiubah = bisaDiubah();
        lblInfo.setText(bisaDiubah
                ? "Format file PDF, JPG, atau PNG dengan ukuran maksimal 2 MB per dokumen."
                : "Dokumen sudah dikirim dan berstatus " + pendaftaran.getStatus().getLabel() + ".");
        btnKirim.setDisable(!bisaDiubah);
        if (pendaftaran.getStatus() == StatusPendaftaran.PERLU_REVISI) {
            lblCatatan.setText("Catatan panitia: " + pendaftaran.getCatatanPanitia());
        }

        for (String jenis : Dokumen.JENIS_WAJIB) {
            boxDokumen.getChildren().add(barisDokumen(jenis, pendaftaran.getDokumen(jenis), bisaDiubah));
        }
    }

    private boolean bisaDiubah() {
        return pendaftaran.getStatus() == StatusPendaftaran.DRAFT
                || pendaftaran.getStatus() == StatusPendaftaran.PERLU_REVISI;
    }

    private HBox barisDokumen(String jenis, Dokumen dok, boolean bisaDiubah) {
        VBox teks = new VBox(2, Ui.label(Dokumen.labelJenis(jenis), "tahap-judul"),
                Ui.label(dok == null ? "Belum diunggah" : dok.getNamaFile(), "muted"));
        if (dok != null && Dokumen.TIDAK_VALID.equals(dok.getStatusVerifikasi())) {
            teks.getChildren().add(Ui.label("Catatan: " + dok.getCatatan(), "error-text"));
        }
        HBox.setHgrow(teks, Priority.ALWAYS);
        String status = dok == null ? null : dok.getStatusVerifikasi();
        Button tombol = new Button(dok == null ? "Unggah" : "Ganti");
        tombol.getStyleClass().add(dok == null ? "btn-primary" : "btn-outline");
        tombol.setDisable(!bisaDiubah);
        tombol.setOnAction(e -> unggah(jenis));
        HBox row = new HBox(14, teks, Ui.badge(Ui.labelStatusDokumen(status), Ui.jenisBadgeDokumen(status)), tombol);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("list-item");
        return row;
    }

    private void unggah(String jenis) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih file " + Dokumen.labelJenis(jenis));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Dokumen (PDF, JPG, PNG)", "*.pdf", "*.jpg", "*.jpeg", "*.png"));
        File file = chooser.showOpenDialog(boxDokumen.getScene().getWindow());
        if (file == null) {
            return;
        }
        if (file.length() > MAKS_UKURAN) {
            AlertUtil.peringatan("File terlalu besar", "Ukuran maksimal 2 MB per dokumen.");
            return;
        }
        try {
            Path folder = Paths.get("uploads", pendaftaran.getNoPendaftaran());
            Files.createDirectories(folder);
            Path tujuan = folder.resolve(jenis.toLowerCase() + "_" + file.getName());
            Files.copy(file.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            Dokumen lama = pendaftaran.getDokumen(jenis);
            if (lama == null) {
                dokumenDao.insert(new Dokumen(pendaftaran.getId(), jenis, file.getName(), tujuan.toString()));
            } else {
                lama.setNamaFile(file.getName());
                lama.setPath(tujuan.toString());
                lama.setStatusVerifikasi(Dokumen.MENUNGGU);
                lama.setCatatan("");
                lama.setTanggalUnggah(LocalDate.now());
                dokumenDao.update(lama);
            }
            refresh();
        } catch (IOException | RuntimeException e) {
            AlertUtil.error("Gagal mengunggah", e.getMessage());
        }
    }

    @FXML
    private void kirim() {
        if (pendaftaran == null) {
            return;
        }
        if (!pendaftaran.isDokumenLengkap()) {
            AlertUtil.peringatan("Dokumen belum lengkap", "Unggah kelima dokumen persyaratan terlebih dahulu.");
            return;
        }
        boolean adaTidakValid = pendaftaran.getDokumenList().stream()
                .anyMatch(d -> Dokumen.TIDAK_VALID.equals(d.getStatusVerifikasi()));
        if (adaTidakValid) {
            AlertUtil.peringatan("Masih ada revisi", "Unggah ulang dokumen yang berstatus Tidak Valid.");
            return;
        }
        if (!AlertUtil.konfirmasi("Kirim dokumen", "Kirim dokumen untuk diverifikasi panitia? "
                + "Setelah dikirim, dokumen tidak dapat diubah.")) {
            return;
        }
        try {
            pendaftaran.ubahStatus(StatusPendaftaran.MENUNGGU_VERIFIKASI);
            pendaftaran.setCatatanPanitia("");
            pendaftaranDao.update(pendaftaran);
            AlertUtil.info("Terkirim", "Dokumen berhasil dikirim dan menunggu verifikasi panitia.");
            Navigator.go("mhs_status");
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal mengirim", e.getMessage());
        }
    }
}
