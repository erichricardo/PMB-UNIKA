package com.unika.pmb.controller;

import com.unika.pmb.util.Navigator;
import javafx.fxml.FXML;

/** Halaman utama PMB. */
public class LandingController {

    @FXML
    private void goLogin() {
        Navigator.go("login");
    }

    @FXML
    private void goRegister() {
        Navigator.go("register");
    }

    @FXML
    private void goInfo() {
        Navigator.go("info");
    }
}
