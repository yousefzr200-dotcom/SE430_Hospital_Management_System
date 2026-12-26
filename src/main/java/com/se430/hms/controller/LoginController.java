package com.se430.hms.controller;

import com.se430.hms.view.Navigator;
import com.se430.hms.view.Screen;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController extends ScreenController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    public LoginController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void login() {
        if (run(() -> context.auth().login(emailField.getText(), passwordField.getText()))) {
            navigator.show(Screen.MAIN);
        } else {
            passwordField.clear();
        }
    }

    @FXML
    void openRegistration() {
        navigator.show(Screen.REGISTER);
    }
}
