package com.unika.pmb.controller;

import com.unika.pmb.dao.CalonMahasiswaDao;
import com.unika.pmb.dao.UserDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Registrasi akun calon mahasiswa (CREATE ke collection users dan calonMahasiswa). */
public class RegisterController {

    @FXML private TextField txtNama;
    @FXML private TextField txtEmail;
    @FXML private TextField txtNoHp;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtKonfirmasi;
    @FXML private CheckBox chkSetuju;
    @FXML private Label lblError;

    @FXML
    private void daftar() {
        lblError.setText("");
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim().toLowerCase();
        String noHp = txtNoHp.getText().trim();
        String password = txtPassword.getText();

        if (nama.isEmpty() || email.isEmpty() || noHp.isEmpty() || password.isEmpty()) {
            lblError.setText("Semua kolom wajib diisi.");
            return;
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            lblError.setText("Format email tidak valid.");
            return;
        }
        if (!noHp.matches("[0-9+\\- ]{9,16}")) {
            lblError.setText("Nomor HP hanya boleh berisi angka (9-16 digit).");
            return;
        }
        if (password.length() < 8) {
            lblError.setText("Password minimal 8 karakter.");
            return;
        }
        if (!password.equals(txtKonfirmasi.getText())) {
            lblError.setText("Konfirmasi password tidak sama.");
            return;
        }
        if (!chkSetuju.isSelected()) {
            lblError.setText("Centang persetujuan syarat dan ketentuan.");
            return;
        }
        try {
            UserDao userDao = new UserDao();
            if (userDao.emailSudahAda(email)) {
                lblError.setText("Email sudah terdaftar. Silakan masuk.");
                return;
            }
            CalonMahasiswa calon = new CalonMahasiswa(nama, email, password, noHp);
            userDao.insert(calon);
            new CalonMahasiswaDao().insert(calon);
            AlertUtil.info("Registrasi Berhasil", "Akun berhasil dibuat. Silakan masuk dengan email dan password Anda.");
            Navigator.go("login");
        } catch (RuntimeException e) {
            lblError.setText("Gagal menyimpan data. Pastikan MongoDB berjalan. (" + e.getMessage() + ")");
        }
    }

    @FXML
    private void goLogin() {
        Navigator.go("login");
    }

    @FXML
    private void goLanding() {
        Navigator.go("landing");
    }
}
