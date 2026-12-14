package com.unika.pmb.controller;

import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

/** Mengatur menu samping untuk calon mahasiswa maupun admin. */
public class SidebarController {

    @FXML
    private VBox menu;

    @FXML
    public void initialize() {
        String aktif = Navigator.getHalamanAktif();
        if ("admin_detail".equals(aktif)) {
            aktif = "admin_pendaftar";
        }
        for (Node node : menu.getChildren()) {
            if (node instanceof Button && aktif != null && aktif.equals(node.getUserData())) {
                node.getStyleClass().add("active");
            }
        }
    }

    /** Semua tombol menu memakai handler ini; tujuan halaman diambil dari userData tombol. */
    @FXML
    private void navigasi(ActionEvent event) {
        Object halaman = ((Node) event.getSource()).getUserData();
        Navigator.go(String.valueOf(halaman));
    }

    @FXML
    private void logout() {
        if (AlertUtil.konfirmasi("Keluar", "Yakin ingin keluar dari aplikasi?")) {
            Session.clear();
            Navigator.go("login");
        }
    }
}
