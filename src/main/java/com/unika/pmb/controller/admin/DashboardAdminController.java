package com.unika.pmb.controller.admin;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.service.PendaftarRow;
import com.unika.pmb.service.PmbService;
import com.unika.pmb.service.RekapRow;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Ui;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;

/** Dashboard admin: statistik, grafik per prodi, dan pendaftar terbaru. */
public class DashboardAdminController extends BasePageController {

    @FXML private Label lblTotal;
    @FXML private Label lblMenunggu;
    @FXML private Label lblTerverifikasi;
    @FXML private Label lblLulus;
    @FXML private BarChart<String, Number> chartProdi;
    @FXML private VBox boxStatus;
    @FXML private TableView<PendaftarRow> tblTerbaru;

    @Override
    protected void muatData() {
        PmbService service = new PmbService();
        List<PendaftarRow> semua = service.semuaPendaftar();
        Map<StatusPendaftaran, Integer> perStatus = service.hitungPerStatus();

        int terverifikasi = perStatus.get(StatusPendaftaran.TERVERIFIKASI)
                + perStatus.get(StatusPendaftaran.LULUS) + perStatus.get(StatusPendaftaran.TIDAK_LULUS);
        lblTotal.setText(String.valueOf(semua.size()));
        lblMenunggu.setText(String.valueOf(perStatus.get(StatusPendaftaran.MENUNGGU_VERIFIKASI)));
        lblTerverifikasi.setText(String.valueOf(terverifikasi));
        lblLulus.setText(String.valueOf(perStatus.get(StatusPendaftaran.LULUS)));

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        seri.setName("Pendaftar");
        for (RekapRow r : service.rekapPerProdi()) {
            seri.getData().add(new XYChart.Data<>(r.getProdi(), r.getPendaftar()));
        }
        chartProdi.getData().clear();
        chartProdi.getData().add(seri);

        boxStatus.getChildren().clear();
        int total = Math.max(1, semua.size());
        for (Map.Entry<StatusPendaftaran, Integer> e : perStatus.entrySet()) {
            HBox atas = new HBox(8, Ui.label(e.getKey().getLabel(), "kv-value"), Ui.spacer(),
                    Ui.label(String.valueOf(e.getValue()), "tahap-judul"));
            atas.setAlignment(Pos.CENTER_LEFT);
            ProgressBar bar = new ProgressBar(e.getValue() / (double) total);
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.getStyleClass().add("bar-" + Ui.jenisBadge(e.getKey()));
            boxStatus.getChildren().add(new VBox(4, atas, bar));
        }

        tblTerbaru.getItems().setAll(semua.subList(0, Math.min(6, semua.size())));
    }

    @FXML
    private void lihatSemua() {
        Navigator.go("admin_pendaftar");
    }

    @FXML
    private void bukaDetail(MouseEvent event) {
        PendaftarRow row = tblTerbaru.getSelectionModel().getSelectedItem();
        if (event.getClickCount() == 2 && row != null) {
            Navigator.go("admin_detail", row.getPendaftaranId());
        }
    }
}
