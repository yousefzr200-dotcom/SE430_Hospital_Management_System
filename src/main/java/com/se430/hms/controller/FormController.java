package com.se430.hms.controller;

import com.se430.hms.service.OperationResult;
import com.se430.hms.util.HospitalException;
import com.se430.hms.view.Navigator;
import java.util.function.Supplier;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** A screen with a table and a side form that opens for adding or editing. */
abstract class FormController extends ScreenController {

    @FXML private VBox form;
    @FXML private Label formTitle;
    @FXML private Label formError;

    protected FormController(Navigator navigator) {
        super(navigator);
    }

    /** Reloads the table after the data changed. */
    protected abstract void refresh();

    protected void openForm(String title) {
        formTitle.setText(title);
        showFormError("");
        setFormVisible(true);
    }

    @FXML
    protected void closeForm() {
        setFormVisible(false);
    }

    /** Closes the form when the operation succeeds; otherwise keeps it open and explains the problem. */
    protected void submit(Supplier<OperationResult<?>> operation) {
        try {
            String message = operation.get().message();
            closeForm();
            refresh();
            navigator.notifySuccess(message);
        } catch (HospitalException e) {
            showFormError(e.getMessage());
        }
    }

    private void showFormError(String message) {
        formError.setText(message);
        formError.setVisible(!message.isEmpty());
        formError.setManaged(!message.isEmpty());
    }

    private void setFormVisible(boolean visible) {
        form.setVisible(visible);
        form.setManaged(visible);
        // A disabled form cannot be submitted by pressing Enter while it is hidden.
        form.setDisable(!visible);
    }
}
