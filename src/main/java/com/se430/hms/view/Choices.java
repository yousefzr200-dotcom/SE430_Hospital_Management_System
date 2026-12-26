package com.se430.hms.view;

import java.util.List;
import java.util.function.Function;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;

/** Fills combo boxes with domain objects. */
public final class Choices {

    private Choices() {
    }

    public static <T> void setLabels(ComboBox<T> comboBox, Function<T, String> label) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : label.apply(item);
            }

            @Override
            public T fromString(String text) {
                throw new UnsupportedOperationException("The combo box is not editable");
            }
        });
    }

    public static <T> void setItems(ComboBox<T> comboBox, List<T> items) {
        comboBox.getItems().setAll(items);
    }
}
