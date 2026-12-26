package com.se430.hms.controller;

import com.se430.hms.model.User;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Screen;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The frame around every signed-in screen: sidebar, current user and content area. */
public class MainController extends ScreenController {

    private static final List<Screen> MENU = List.of(Screen.DASHBOARD, Screen.PATIENTS, Screen.DOCTORS,
            Screen.DEPARTMENTS, Screen.APPOINTMENTS, Screen.PRESCRIPTIONS, Screen.MEDICAL_RECORDS,
            Screen.BILLING, Screen.PAYMENTS);

    @FXML private VBox menu;
    @FXML private StackPane content;
    @FXML private Label userName;
    @FXML private Label userRole;

    private final ToggleGroup menuGroup = new ToggleGroup();

    public MainController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        User user = context.auth().currentUser().orElseThrow();
        userName.setText(user.fullName());
        userRole.setText(user.role().name());
        MENU.forEach(screen -> menu.getChildren().add(createMenuButton(screen)));
        open(Screen.DASHBOARD);
    }

    @FXML
    void logout() {
        if (run(() -> context.auth().logout())) {
            navigator.show(Screen.LOGIN);
        }
    }

    private ToggleButton createMenuButton(Screen screen) {
        ToggleButton button = new ToggleButton(screen.title());
        button.setId("menu-" + screen.name());
        button.getStyleClass().add("menu-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setToggleGroup(menuGroup);
        button.setUserData(screen);
        button.setOnAction(event -> {
            navigator.clearNotification();
            open(screen);
        });
        return button;
    }

    private void open(Screen screen) {
        menuGroup.getToggles().forEach(toggle -> toggle.setSelected(toggle.getUserData() == screen));
        content.getChildren().setAll(navigator.load(screen));
    }
}
