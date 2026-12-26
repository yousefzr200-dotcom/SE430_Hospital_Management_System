package com.se430.hms.controller;

import com.se430.hms.model.Page;
import com.se430.hms.util.HospitalException;
import com.se430.hms.view.Navigator;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** A form screen whose table is shown page by page and can be searched. */
abstract class PagedController<T> extends FormController {

    @FXML protected TableView<T> table;
    @FXML private TextField searchField;
    @FXML private Label pageLabel;
    @FXML private Button previousButton;
    @FXML private Button nextButton;

    private int pageNumber = 1;

    protected PagedController(Navigator navigator) {
        super(navigator);
    }

    protected abstract Page<T> loadPage(int number);

    protected abstract List<T> findMatches(String keyword);

    @Override
    protected void refresh() {
        try {
            showPage(loadPage(pageNumber));
        } catch (HospitalException e) {
            // The last row of the last page was deleted, so that page no longer exists.
            pageNumber = 1;
            showPage(loadPage(pageNumber));
        }
    }

    @FXML
    void search() {
        try {
            List<T> matches = findMatches(searchField.getText());
            table.getItems().setAll(matches);
            pageLabel.setText(matches.size() + " match(es)");
            previousButton.setDisable(true);
            nextButton.setDisable(true);
        } catch (HospitalException e) {
            navigator.notifyError(e.getMessage());
        }
    }

    @FXML
    void clearSearch() {
        searchField.clear();
        refresh();
    }

    @FXML
    void showPreviousPage() {
        pageNumber--;
        refresh();
    }

    @FXML
    void showNextPage() {
        pageNumber++;
        refresh();
    }

    private void showPage(Page<T> page) {
        table.getItems().setAll(page.items());
        pageLabel.setText("Page %d of %d (%d records)".formatted(
                page.number(), page.totalPages(), page.totalItems()));
        previousButton.setDisable(page.number() == 1);
        nextButton.setDisable(page.number() == page.totalPages());
    }
}
