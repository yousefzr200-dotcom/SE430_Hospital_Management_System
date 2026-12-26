package com.se430.hms.view;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

public final class Dialogs {

    private Dialogs() {
    }

    public static boolean confirm(String question) {
        Alert alert = new Alert(AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.setTitle("Please confirm");
        return alert.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }
}
