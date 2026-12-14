package com.unika.pmb.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/** Menampilkan kotak pesan. */
public final class AlertUtil {

    private AlertUtil() {
    }

    public static void info(String judul, String pesan) {
        tampil(Alert.AlertType.INFORMATION, judul, pesan);
    }

    public static void error(String judul, String pesan) {
        tampil(Alert.AlertType.ERROR, judul, pesan);
    }

    public static void peringatan(String judul, String pesan) {
        tampil(Alert.AlertType.WARNING, judul, pesan);
    }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    private static void tampil(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
