package com.unika.pmb.controller;

import com.unika.pmb.model.User;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Induk semua controller halaman setelah login (ABSTRACTION + INHERITANCE).
 * Alur initialize() sama untuk semua halaman, isi datanya ditentukan
 * oleh turunan lewat muatData() (POLYMORPHISM).
 */
public abstract class BasePageController {

    @FXML
    protected Label lblUser;

    @FXML
    public void initialize() {
        User user = Session.getUser();
        if (user == null) {
            Platform.runLater(() -> Navigator.go("login"));
            return;
        }
        if (lblUser != null) {
            String peran = "ADMIN".equals(user.getRole()) ? "Panitia PMB" : "Calon Mahasiswa";
            lblUser.setText(user.getNama() + "  \u2022  " + peran);
        }
        refresh();
    }

    /** Memuat ulang data halaman dengan penanganan error yang sama. */
    protected void refresh() {
        try {
            muatData();
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal memuat data",
                    "Pastikan MongoDB sudah berjalan dan database db_pmb_unika tersedia.\n\n" + e.getMessage());
        }
    }

    /** Diisi oleh setiap halaman sesuai kebutuhannya. */
    protected abstract void muatData();
}
