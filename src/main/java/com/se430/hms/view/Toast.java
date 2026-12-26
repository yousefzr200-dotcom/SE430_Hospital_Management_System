package com.se430.hms.view;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** A short message that appears over the current screen and hides itself. */
class Toast extends Label {

    private static final Duration VISIBLE_TIME = Duration.seconds(4);

    private final PauseTransition hideTimer = new PauseTransition(VISIBLE_TIME);

    Toast() {
        setId("toast");
        setVisible(false);
        setMouseTransparent(true);
        setMinHeight(Region.USE_PREF_SIZE);
        StackPane.setAlignment(this, Pos.TOP_RIGHT);
        StackPane.setMargin(this, new Insets(24));
        hideTimer.setOnFinished(event -> setVisible(false));
    }

    void show(String message, String style) {
        setText(message);
        getStyleClass().setAll("toast", style);
        setVisible(true);
        hideTimer.playFromStart();
    }
}
