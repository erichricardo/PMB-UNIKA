package com.unika.pmb.controller.admin;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.CalonMahasiswaDao;
import com.unika.pmb.dao.DokumenDao;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.model.Admin;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Dokumen;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.service.PendaftarRow;
import com.unika.pmb.service.PmbService;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Session;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

/** Verifikasi dokumen pendaftar (UPDATE collection dokumen dan pendaftaran). */
public class VerifikasiController extends BasePageController {

    @FXML private TableView<PendaftarRow> tblAntrian;
    @FXML private Label lblPendaftar;
    @FXML private Label lblInfo;
    @FXML private VBox boxDokumen;
    @FXML private TextArea txtCatatan;
    @FXML private Button btnSetujui;
    @FXML private Button btnRevisi;

    private PendaftaranDao pendaftaranDao;
    private DokumenDao dokumenDao;
    private Pendaftaran terpilih;
    private final List<CheckBox> daftarCek = new ArrayList<>();

    @Override
    protected void muatData() {
        pendaftaranDao = new PendaftaranDao();
        dokumenDao = new DokumenDao();
        List<PendaftarRow> antrian = new ArrayList<>();
        for (PendaftarRow r : new PmbService().semuaPendaftar()) {
            if (StatusPendaftaran.MENUNGGU_VERIFIKASI.getLabel().equals(r.getStatus())) {
                antrian.add(r);
            }
        }
        tblAntrian.getItems().setAll(antrian);

        Object param = com.unika.pmb.util.Navigator.getParameter();
        if (param instanceof ObjectId && terpilih == null) {
            tampilkan((ObjectId) param);
        } else if (terpilih != null) {
            tampilkan(terpilih.getId());
        } else {
            kosongkan(antrian.isEmpty() ? "Tidak ada pendaftar yang menunggu verifikasi."
                    : "Pilih pendaftar pada daftar antrean.");
        }
    }

    private void kosongkan(String pesan) {
        terpilih = null;
        lblPendaftar.setText("Belum ada pendaftar dipilih");
        lblInfo.setText(pesan);
        boxDokumen.getChildren().clear();
        daftarCek.clear();
        txtCatatan.clear();
        btnSetujui.setDisable(true);
        btnRevisi.setDisable(true);
    }

    @FXML
    private void pilih() {
        PendaftarRow row = tblAntrian.getSelectionModel().getSelectedItem();
        if (row != null) {
            tampilkan(row.getPendaftaranId());
        }
    }

    private void tampilkan(ObjectId id) {
        terpilih = pendaftaranDao.findById(id);
        if (terpilih == null) {
            kosongkan("Data pendaftaran tidak ditemukan.");
            return;
        }
        for (Dokumen d : dokumenDao.findByPendaftaranId(id)) {
            terpilih.tambahDokumen(d);
        }
        CalonMahasiswa cm = new CalonMahasiswaDao().findById(terpilih.getCalonMahasiswaId());
        lblPendaftar.setText((cm == null ? "-" : cm.getNama()) + "  (" + terpilih.getNoPendaftaran() + ")");
        boolean bisaDiproses = terpilih.getStatus() == StatusPendaftaran.MENUNGGU_VERIFIKASI;
        lblInfo.setText(bisaDiproses
                ? "Centang dokumen yang valid. Dokumen yang tidak dicentang akan diminta untuk direvisi."
                : "Pendaftaran ini berstatus " + terpilih.getStatus().getLabel() + ", tidak dapat diverifikasi ulang.");

        boxDokumen.getChildren().clear();
        daftarCek.clear();
        for (String jenis : Dokumen.JENIS_WAJIB) {
            Dokumen d = terpilih.getDokumen(jenis);
            CheckBox cek = new CheckBox(Dokumen.labelJenis(jenis));
            cek.setUserData(d);
            cek.setSelected(d != null && Dokumen.VALID.equals(d.getStatusVerifikasi()));
            cek.setDisable(d == null || !bisaDiproses);
            HBox.setHgrow(cek, Priority.ALWAYS);
            Label file = Ui.label(d == null ? "Belum diunggah" : d.getNamaFile(), "muted");
            HBox row = new HBox(12, cek, file);
            if (d != null) {
                Button buka = new Button("Buka");
                buka.getStyleClass().add("btn-small");
                buka.setOnAction(e -> DetailPendaftarController.bukaFile(d));
                row.getChildren().add(buka);
                daftarCek.add(cek);
            }
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("list-item");
            boxDokumen.getChildren().add(row);
        }
        txtCatatan.setText(terpilih.getCatatanPanitia());
        btnSetujui.setDisable(!bisaDiproses);
        btnRevisi.setDisable(!bisaDiproses);
    }

    @FXML
    private void setujui() {
        if (terpilih == null) {
            return;
        }
        if (!terpilih.isDokumenLengkap()) {
            AlertUtil.peringatan("Dokumen belum lengkap", "Pendaftar belum mengunggah kelima dokumen.");
            return;
        }
        for (CheckBox cek : daftarCek) {
            if (!cek.isSelected()) {
                AlertUtil.peringatan("Belum semua valid",
                        "Centang semua dokumen untuk menyetujui. Jika ada yang tidak valid, gunakan Minta Revisi.");
                return;
            }
        }
        Admin admin = Session.getAdmin();
        try {
            for (CheckBox cek : daftarCek) {
                Dokumen d = (Dokumen) cek.getUserData();
                admin.verifikasiDokumen(d, true, "");
                dokumenDao.update(d);
            }
            terpilih.ubahStatus(StatusPendaftaran.TERVERIFIKASI);
            terpilih.setCatatanPanitia("");
            pendaftaranDao.update(terpilih);
            AlertUtil.info("Terverifikasi", "Pendaftaran " + terpilih.getNoPendaftaran() + " berhasil diverifikasi.");
            terpilih = null;
            refresh();
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal menyimpan", e.getMessage());
        }
    }

    @FXML
    private void mintaRevisi() {
        if (terpilih == null) {
            return;
        }
        String catatan = txtCatatan.getText() == null ? "" : txtCatatan.getText().trim();
        if (catatan.isEmpty()) {
            AlertUtil.peringatan("Catatan kosong", "Tulis catatan agar pendaftar tahu dokumen apa yang harus diperbaiki.");
            return;
        }
        boolean adaYangTidakValid = daftarCek.stream().anyMatch(c -> !c.isSelected());
        if (!adaYangTidakValid && terpilih.isDokumenLengkap()) {
            AlertUtil.peringatan("Tidak ada revisi", "Hapus centang pada dokumen yang tidak valid.");
            return;
        }
        Admin admin = Session.getAdmin();
        try {
            for (CheckBox cek : daftarCek) {
                Dokumen d = (Dokumen) cek.getUserData();
                admin.verifikasiDokumen(d, cek.isSelected(), catatan);
                dokumenDao.update(d);
            }
            terpilih.ubahStatus(StatusPendaftaran.PERLU_REVISI);
            terpilih.setCatatanPanitia(catatan);
            pendaftaranDao.update(terpilih);
            AlertUtil.info("Revisi diminta", "Pendaftar akan melihat catatan revisi di akunnya.");
            terpilih = null;
            refresh();
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal menyimpan", e.getMessage());
        }
    }
}
