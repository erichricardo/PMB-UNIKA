package com.unika.pmb.controller.mahasiswa;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.dao.ProgramStudiDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.ProgramStudi;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

import java.util.List;

/** Memilih jalur dan program studi (CREATE / UPDATE collection pendaftaran). */
public class ProdiController extends BasePageController {

    @FXML private ComboBox<String> cbJalur;
    @FXML private ComboBox<Integer> cbGelombang;
    @FXML private ComboBox<ProgramStudi> cbPilihan1;
    @FXML private ComboBox<ProgramStudi> cbPilihan2;
    @FXML private FlowPane paneProdi;
    @FXML private Label lblInfo;
    @FXML private Button btnSimpan;

    private PendaftaranDao pendaftaranDao;
    private Pendaftaran pendaftaran;

    @Override
    protected void muatData() {
        pendaftaranDao = new PendaftaranDao();
        cbJalur.getItems().setAll("Reguler", "Prestasi", "Beasiswa");
        cbGelombang.getItems().setAll(1, 2);

        List<ProgramStudi> daftarProdi = new ProgramStudiDao().findAll();
        cbPilihan1.getItems().setAll(daftarProdi);
        cbPilihan2.getItems().setAll(daftarProdi);
        paneProdi.getChildren().clear();
        for (ProgramStudi p : daftarProdi) {
            paneProdi.getChildren().add(Ui.kartuProdi(p));
        }

        CalonMahasiswa cm = Session.getCalonMahasiswa();
        pendaftaran = pendaftaranDao.findByCalonMahasiswaId(cm.getBiodataId());
        lblInfo.setText("Pilih jalur pendaftaran dan maksimal dua program studi.");

        if (pendaftaran != null) {
            cbJalur.setValue(pendaftaran.getJalur());
            cbGelombang.setValue(pendaftaran.getGelombang());
            pilih(cbPilihan1, pendaftaran.getPilihan1());
            pilih(cbPilihan2, pendaftaran.getPilihan2());
            boolean bisaDiubah = pendaftaran.getStatus() == StatusPendaftaran.DRAFT
                    || pendaftaran.getStatus() == StatusPendaftaran.PERLU_REVISI;
            if (!bisaDiubah) {
                kunci("Pilihan tidak dapat diubah karena pendaftaran berstatus "
                        + pendaftaran.getStatus().getLabel() + ".");
            } else {
                lblInfo.setText("Nomor pendaftaran: " + pendaftaran.getNoPendaftaran()
                        + ". Pilihan masih bisa diubah sebelum dokumen dikirim.");
            }
        }
        if (!cm.isBiodataLengkap()) {
            kunci("Lengkapi formulir biodata terlebih dahulu sebelum memilih program studi.");
        }
    }

    private void pilih(ComboBox<ProgramStudi> combo, ProgramStudi target) {
        if (target == null) {
            return;
        }
        for (ProgramStudi p : combo.getItems()) {
            if (p.getId().equals(target.getId())) {
                combo.setValue(p);
            }
        }
    }

    private void kunci(String pesan) {
        lblInfo.setText(pesan);
        btnSimpan.setDisable(true);
        cbJalur.setDisable(true);
        cbGelombang.setDisable(true);
        cbPilihan1.setDisable(true);
        cbPilihan2.setDisable(true);
    }

    @FXML
    private void simpan() {
        if (cbJalur.getValue() == null || cbGelombang.getValue() == null || cbPilihan1.getValue() == null) {
            AlertUtil.peringatan("Data belum lengkap", "Pilih jalur, gelombang, dan program studi pilihan 1.");
            return;
        }
        if (cbPilihan2.getValue() != null && cbPilihan2.getValue().getId().equals(cbPilihan1.getValue().getId())) {
            AlertUtil.peringatan("Pilihan sama", "Program studi pilihan 1 dan pilihan 2 harus berbeda.");
            return;
        }
        try {
            boolean baru = pendaftaran == null;
            if (baru) {
                pendaftaran = new Pendaftaran();
                pendaftaran.setNoPendaftaran(pendaftaranDao.buatNomorBaru());
                pendaftaran.setCalonMahasiswaId(Session.getCalonMahasiswa().getBiodataId());
            }
            pendaftaran.setJalur(cbJalur.getValue());
            pendaftaran.setGelombang(cbGelombang.getValue());
            pendaftaran.setPilihan1(cbPilihan1.getValue());
            pendaftaran.setPilihan2(cbPilihan2.getValue());
            if (baru) {
                pendaftaranDao.insert(pendaftaran);
            } else {
                pendaftaranDao.update(pendaftaran);
            }
            AlertUtil.info("Tersimpan", "Pilihan program studi tersimpan.\nNomor pendaftaran Anda: "
                    + pendaftaran.getNoPendaftaran());
            Navigator.go("mhs_dokumen");
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal menyimpan", e.getMessage());
        }
    }

    @FXML
    private void kembali() {
        Navigator.go("mhs_formulir");
    }
}
