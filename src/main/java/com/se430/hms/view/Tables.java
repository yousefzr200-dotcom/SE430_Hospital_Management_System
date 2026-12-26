package com.se430.hms.view;

import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Adds columns to tables whose rows are records. */
public final class Tables {

    private Tables() {
    }

    public static <T> void addColumn(TableView<T> table, String title, double width, Function<T, ?> value) {
        table.getColumns().add(column(title, width, value));
    }

    /** Shows the value as a coloured badge; the style class comes from the enum constant name. */
    public static <T> void addStatusColumn(TableView<T> table, double width, Function<T, Enum<?>> value) {
        TableColumn<T, Object> column = column("Status", width, value);
        column.setCellFactory(ignored -> new BadgeCell<>());
        table.getColumns().add(column);
    }

    public static Label badge(Enum<?> status) {
        Label badge = new Label(status.toString());
        badge.getStyleClass().addAll("badge", "badge-" + status.name().toLowerCase().replace('_', '-'));
        return badge;
    }

    private static <T> TableColumn<T, Object> column(String title, double width, Function<T, ?> value) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(value.apply(row.getValue())));
        return column;
    }

    private static class BadgeCell<T> extends TableCell<T, Object> {

        @Override
        protected void updateItem(Object item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(item instanceof Enum<?> status && !empty ? badge(status) : null);
        }
    }
}
