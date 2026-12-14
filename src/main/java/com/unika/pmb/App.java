package com.unika.pmb;

import com.unika.pmb.db.DatabaseConnection;
import com.unika.pmb.util.Navigator;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.stage.Stage;

/** Titik awal aplikasi JavaFX. Jalankan dengan: mvn clean javafx:run */
public class App extends Application {

    private static HostServices hostServices;

    @Override
    public void start(Stage stage) {
        hostServices = getHostServices();
        Navigator.init(stage);
        stage.setTitle("SI PMB - Universitas Katolik Santo Thomas Medan");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        // Jaring pengaman: error tak terduga ditampilkan sebagai pesan, bukan hanya di terminal
        Thread.currentThread().setUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
            Throwable akar = e;
            while (akar.getCause() != null) akar = akar.getCause();
            com.unika.pmb.util.AlertUtil.error("Terjadi kesalahan",
                    akar.getClass().getSimpleName() + ": " + akar.getMessage());
        });
        Navigator.go("landing");
        stage.show();
    }

    @Override
    public void stop() {
        try {
            DatabaseConnection.getInstance().close();
        } catch (RuntimeException ignored) {
            // koneksi mungkin belum pernah dibuat
        }
    }

    /** Dipakai untuk membuka file dokumen dengan aplikasi bawaan komputer. */
    public static HostServices hostServices() {
        return hostServices;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
