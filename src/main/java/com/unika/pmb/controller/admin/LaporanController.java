package com.unika.pmb.controller.admin;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.service.PmbService;
import com.unika.pmb.service.RekapRow;
import com.unika.pmb.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Rekapitulasi data PMB dan ekspor ke CSV. */
public class LaporanController extends BasePageController {

    @FXML private Label lblTotal;
    @FXML private Label lblTerverifikasi;
    @FXML private Label lblLulus;
    @FXML private Label lblTidakLulus;
    @FXML private TableView<RekapRow> tblRekap;
    @FXML private BarChart<String, Number> chartStatus;

    private List<RekapRow> rekap = new ArrayList<>();

    @Override
    protected void muatData() {
        PmbService service = new PmbService();
        rekap = service.rekapPerProdi();
        tblRekap.getItems().setAll(rekap);

        int total = 0;
        int terverifikasi = 0;
        int lulus = 0;
        int tidakLulus = 0;
        for (RekapRow r : rekap) {
            total += r.getPendaftar();
            terverifikasi += r.getTerverifikasi();
            lulus += r.getLulus();
            tidakLulus += r.getTidakLulus();
        }
        lblTotal.setText(String.valueOf(total));
        lblTerverifikasi.setText(String.valueOf(terverifikasi));
        lblLulus.setText(String.valueOf(lulus));
        lblTidakLulus.setText(String.valueOf(tidakLulus));

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        seri.setName("Jumlah");
        for (Map.Entry<StatusPendaftaran, Integer> e : service.hitungPerStatus().entrySet()) {
            seri.getData().add(new XYChart.Data<>(e.getKey().getLabel(), e.getValue()));
        }
        chartStatus.getData().clear();
        chartStatus.getData().add(seri);
    }

    @FXML
    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan laporan");
        chooser.setInitialFileName("laporan_pmb.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File CSV", "*.csv"));
        File file = chooser.showSaveDialog(tblRekap.getScene().getWindow());
        if (file == null) {
            return;
        }
        List<String> baris = new ArrayList<>();
        baris.add("Program Studi;Pendaftar;Terverifikasi;Lulus;Tidak Lulus");
        for (RekapRow r : rekap) {
            baris.add(r.getProdi() + ";" + r.getPendaftar() + ";" + r.getTerverifikasi() + ";"
                    + r.getLulus() + ";" + r.getTidakLulus());
        }
        try {
            Files.write(file.toPath(), baris, StandardCharsets.UTF_8);
            AlertUtil.info("Berhasil", "Laporan tersimpan di " + file.getAbsolutePath());
        } catch (IOException e) {
            AlertUtil.error("Gagal menyimpan", e.getMessage());
        }
    }
}
