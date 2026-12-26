package com.se430.hms.view;

import com.se430.hms.ApplicationContext;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Predicate;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Loads screens, switches between them and shows notifications on top of them. */
public class Navigator {

    private static final double WIDTH = 1280;
    private static final double HEIGHT = 720;

    private final Stage stage;
    private final ApplicationContext context;
    private final Predicate<String> confirmation;
    private final StackPane root = new StackPane();
    private final Toast toast = new Toast();

    /** @param confirmation asks the user a yes/no question before a destructive action */
    public Navigator(Stage stage, ApplicationContext context, Predicate<String> confirmation) {
        this.stage = stage;
        this.context = context;
        this.confirmation = confirmation;
    }

    public void start() {
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        scene.getStylesheets().add(Navigator.class.getResource("styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle(Screen.MAIN.title());
        stage.setMinWidth(1100);
        stage.setMinHeight(660);
        show(Screen.LOGIN);
        stage.show();
    }

    /** Replaces the whole window content. */
    public void show(Screen screen) {
        root.getChildren().setAll(load(screen), toast);
    }

    /** Loads a screen and passes this navigator to the constructor of its controller. */
    public Parent load(Screen screen) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(screen.fxml()));
        loader.setControllerFactory(this::createController);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Screen could not be loaded: " + screen, e);
        }
    }

    public ApplicationContext context() {
        return context;
    }

    public void clearNotification() {
        toast.setVisible(false);
    }

    public boolean confirm(String question) {
        return confirmation.test(question);
    }

    public void notifySuccess(String message) {
        toast.show(message, "toast-success");
    }

    public void notifyError(String message) {
        toast.show(message, "toast-error");
    }

    private Object createController(Class<?> type) {
        try {
            return type.getConstructor(Navigator.class).newInstance(this);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Controller could not be created: " + type.getName(), e);
        }
    }
}
