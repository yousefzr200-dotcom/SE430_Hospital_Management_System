package com.se430.hms;

import javafx.application.Application;

/** Plain entry point, so the application also starts from an IDE without JavaFX module options. */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(HospitalApp.class, args);
    }
}
