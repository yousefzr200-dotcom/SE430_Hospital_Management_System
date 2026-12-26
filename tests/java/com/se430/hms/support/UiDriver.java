package com.se430.hms.support;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Predicate;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import javax.imageio.ImageIO;

/** Operates the real application window the way a user does: it types, selects, clicks and reads. */
public class UiDriver {

    private static final int TIMEOUT_SECONDS = 20;
    private static final double OFF_SCREEN = -4000;

    private final Application application;
    private Stage stage;

    public UiDriver(Application application) {
        this.application = application;
    }

    public void start() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        started.await();
        Platform.setImplicitExit(false);
        onScreen(() -> {
            stage = new Stage();
            // The window opens outside the monitor, so the tests never disturb the person at the computer.
            stage.setX(OFF_SCREEN);
            stage.setY(0);
            application.start(stage);
            return null;
        });
    }

    public void stop() {
        onScreen(() -> {
            stage.close();
            application.stop();
            return null;
        });
    }

    public void click(String id) {
        onScreen(() -> {
            button(id).fire();
            return null;
        });
    }

    /** Clicks a button that opens a confirmation dialog and answers the dialog. */
    public void clickAndAnswer(String id, ButtonType answer) {
        FutureTask<Void> click = new FutureTask<>(() -> {
            button(id).fire();
            return null;
        });
        Platform.runLater(click);
        onScreen(() -> {
            DialogPane dialog = Window.getWindows().stream()
                    .map(window -> window.getScene().getRoot())
                    .filter(DialogPane.class::isInstance).map(DialogPane.class::cast)
                    .findFirst().orElseThrow();
            ((ButtonBase) dialog.lookupButton(answer)).fire();
            return null;
        });
        await(click);
    }

    public void type(String id, String text) {
        onScreen(() -> {
            TextInputControl field = find(id);
            field.setText(text);
            return null;
        });
    }

    public void pickDate(String id, LocalDate date) {
        onScreen(() -> {
            DatePicker picker = find(id);
            picker.setValue(date);
            return null;
        });
    }

    /** Chooses the first entry whose visible text contains the given text. */
    public <T> void choose(String id, String text) {
        onScreen(() -> {
            ComboBox<T> box = find(id);
            T choice = box.getItems().stream()
                    .filter(item -> label(box, item).contains(text))
                    .findFirst().orElseThrow(() -> new AssertionError("No choice '" + text + "' in " + id));
            box.setValue(choice);
            return null;
        });
    }

    public <T> void selectRow(Predicate<T> condition) {
        onScreen(() -> {
            TableView<T> table = find("table");
            T row = table.getItems().stream().filter(condition).findFirst().orElseThrow();
            table.getSelectionModel().select(row);
            return null;
        });
    }

    public int rowCount() {
        return onScreen(() -> UiDriver.this.<TableView<?>>find("table").getItems().size());
    }

    /** Text of every cell in one column of the visible table. */
    public String column(String title) {
        return onScreen(() -> {
            TableView<?> table = find("table");
            var column = table.getColumns().stream()
                    .filter(candidate -> candidate.getText().equals(title)).findFirst().orElseThrow();
            StringBuilder text = new StringBuilder();
            for (int row = 0; row < table.getItems().size(); row++) {
                text.append(column.getCellData(row)).append('\n');
            }
            return text.toString();
        });
    }

    public String text(String id) {
        return onScreen(() -> UiDriver.this.<Label>find(id).getText());
    }

    public boolean isDisabled(String id) {
        return onScreen(() -> find(id).isDisabled());
    }

    public boolean isVisible(String id) {
        return onScreen(() -> {
            Node node = stage.getScene().lookup("#" + id);
            return node != null && node.isVisible();
        });
    }

    /** Saves what the application window shows. Only the window itself is drawn, never the desktop. */
    public void capture(Path file) throws Exception {
        Thread.sleep(300);
        WritableImage image = onScreen(() -> stage.getScene().snapshot(null));
        save(image, file);
    }

    private static void save(WritableImage image, Path file) throws IOException {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        BufferedImage copy = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                copy.setRGB(x, y, image.getPixelReader().getArgb(x, y));
            }
        }
        Files.createDirectories(file.toAbsolutePath().getParent());
        ImageIO.write(copy, "png", file.toFile());
    }

    private ButtonBase button(String id) {
        ButtonBase button = find(id);
        if (button.isDisabled()) {
            throw new AssertionError("Button is disabled: " + id);
        }
        return button;
    }

    @SuppressWarnings("unchecked")
    private <N extends Node> N find(String id) {
        Node node = stage.getScene().lookup("#" + id);
        if (node == null) {
            throw new AssertionError("Not on screen: " + id);
        }
        return (N) node;
    }

    private static <T> String label(ComboBox<T> box, T item) {
        return box.getConverter() == null ? item.toString() : box.getConverter().toString(item);
    }

    private static <T> T onScreen(Callable<T> action) {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return await(task);
    }

    private static <T> T await(FutureTask<T> task) {
        try {
            return task.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            throw new AssertionError("The user interface failed: " + e.getCause(), e.getCause());
        } catch (InterruptedException | TimeoutException e) {
            throw new AssertionError("The user interface did not answer", e);
        }
    }
}
