package com.unika.pmb.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/** Berpindah halaman dengan memuat file FXML. */
public final class Navigator {

    private static Stage stage;
    private static String halamanAktif;
    private static Object parameter;

    private Navigator() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void go(String halaman) {
        go(halaman, null);
    }

    /** Membuka halaman dan mengirim data (misalnya id pendaftaran) ke halaman tersebut. */
    public static void go(String halaman, Object data) {
        halamanAktif = halaman;
        parameter = data;
        try {
            URL lokasi = Navigator.class.getResource("/com/unika/pmb/view/" + halaman + ".fxml");
            if (lokasi == null) {
                throw new IOException("File " + halaman + ".fxml tidak ditemukan");
            }
            Parent root = new FXMLLoader(lokasi).load();
            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root, 1280, 800);
                URL css = Navigator.class.getResource("/com/unika/pmb/css/style.css");
                if (css != null) {
                    scene.getStylesheets().add(css.toExternalForm());
                }
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            AlertUtil.error("Gagal membuka halaman", halaman + ": " + e.getMessage());
        }
    }

    public static String getHalamanAktif() {
        return halamanAktif;
    }

    public static Object getParameter() {
        return parameter;
    }
}
