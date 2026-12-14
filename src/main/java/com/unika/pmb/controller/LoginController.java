package com.unika.pmb.controller;

import com.unika.pmb.dao.CalonMahasiswaDao;
import com.unika.pmb.dao.UserDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.User;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Login untuk calon mahasiswa dan admin. */
public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    @FXML
    private void masuk() {
        lblError.setText("");
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText();
        if (email.isEmpty() || password.isEmpty()) {
            lblError.setText("Email dan password wajib diisi.");
            return;
        }
        try {
            User user = new UserDao().findByEmail(email);
            if (user == null || !user.cekPassword(password)) {
                lblError.setText("Email atau password salah.");
                return;
            }
            if (user instanceof CalonMahasiswa) {
                new CalonMahasiswaDao().lengkapiBiodata((CalonMahasiswa) user);
            }
            Session.setUser(user);
            // POLYMORPHISM: Admin dan CalonMahasiswa membuka dashboard masing-masing
            Navigator.go(user.getDashboardPath());
        } catch (RuntimeException e) {
            lblError.setText("Tidak dapat terhubung ke database. Pastikan MongoDB berjalan. (" + e.getMessage() + ")");
        }
    }

    @FXML
    private void goRegister() {
        Navigator.go("register");
    }

    @FXML
    private void goLanding() {
        Navigator.go("landing");
    }
}
