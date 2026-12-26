package com.se430.hms.controller;

import com.se430.hms.view.Navigator;
import com.se430.hms.view.Screen;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController extends ScreenController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmationField;

    public RegisterController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void register() {
        boolean registered = run(() -> context.auth().register(nameField.getText(), emailField.getText(),
                passwordField.getText(), confirmationField.getText()));
        if (registered) {
            navigator.show(Screen.LOGIN);
        }
    }

    @FXML
    void openLogin() {
        navigator.show(Screen.LOGIN);
    }
}
