package com.unika.pmb.controller;

import com.unika.pmb.util.Navigator;
import javafx.fxml.FXML;

/** Halaman informasi persyaratan dan jadwal PMB. */
public class InfoController {

    @FXML
    private void goLanding() {
        Navigator.go("landing");
    }

    @FXML
    private void goLogin() {
        Navigator.go("login");
    }

    @FXML
    private void goRegister() {
        Navigator.go("register");
    }
}
