package com.unika.pmb.controller.admin;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.service.PendaftarRow;
import com.unika.pmb.service.PmbService;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;
import java.util.List;

/** Daftar semua pendaftar dengan pencarian, filter, detail, dan hapus (READ + DELETE). */
public class DataPendaftarController extends BasePageController {

    private static final String SEMUA = "Semua Status";

    @FXML private TextField txtCari;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TableView<PendaftarRow> tblPendaftar;
    @FXML private Label lblJumlah;

    private PmbService service;
    private List<PendaftarRow> semua = new ArrayList<>();

    @Override
    protected void muatData() {
        service = new PmbService();
        if (cbStatus.getItems().isEmpty()) {
            cbStatus.getItems().add(SEMUA);
            for (StatusPendaftaran s : StatusPendaftaran.values()) {
                cbStatus.getItems().add(s.getLabel());
            }
            cbStatus.setValue(SEMUA);
        }
        semua = service.semuaPendaftar();
        cari();
    }

    @FXML
    private void cari() {
        String kata = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase();
        String status = cbStatus.getValue();
        List<PendaftarRow> hasil = new ArrayList<>();
        for (PendaftarRow r : semua) {
            boolean cocokKata = kata.isEmpty() || r.getNama().toLowerCase().contains(kata)
                    || r.getNoPendaftaran().toLowerCase().contains(kata);
            boolean cocokStatus = status == null || SEMUA.equals(status) || status.equals(r.getStatus());
            if (cocokKata && cocokStatus) {
                hasil.add(r);
            }
        }
        tblPendaftar.getItems().setAll(hasil);
        lblJumlah.setText("Menampilkan " + hasil.size() + " dari " + semua.size() + " pendaftar");
    }

    @FXML
    private void klikTabel(MouseEvent event) {
        if (event.getClickCount() == 2) {
            lihatDetail();
        }
    }

    @FXML
    private void lihatDetail() {
        PendaftarRow row = tblPendaftar.getSelectionModel().getSelectedItem();
        if (row == null) {
            AlertUtil.peringatan("Pilih data", "Pilih salah satu pendaftar pada tabel.");
            return;
        }
        Navigator.go("admin_detail", row.getPendaftaranId());
    }

    @FXML
    private void hapus() {
        PendaftarRow row = tblPendaftar.getSelectionModel().getSelectedItem();
        if (row == null) {
            AlertUtil.peringatan("Pilih data", "Pilih pendaftar yang akan dihapus.");
            return;
        }
        if (!AlertUtil.konfirmasi("Hapus pendaftaran", "Hapus pendaftaran " + row.getNoPendaftaran()
                + " atas nama " + row.getNama() + " beserta dokumen dan nilai seleksinya?")) {
            return;
        }
        try {
            service.hapusPendaftaran(row.getPendaftaranId());
            AlertUtil.info("Terhapus", "Data pendaftaran berhasil dihapus.");
            refresh();
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal menghapus", e.getMessage());
        }
    }
}
