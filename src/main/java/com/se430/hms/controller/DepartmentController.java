package com.se430.hms.controller;

import com.se430.hms.model.Department;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class DepartmentController extends FormController {

    @FXML private TableView<Department> table;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;

    private long editedId;

    public DepartmentController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "ID", 60, Department::id);
        Tables.addColumn(table, "Name", 200, Department::name);
        Tables.addColumn(table, "Description", 400, Department::description);

        BooleanBinding nothingSelected = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(nothingSelected);
        deleteButton.disableProperty().bind(nothingSelected);
        closeForm();
        refresh();
    }

    @FXML
    void add() {
        fillForm(new Department(0, "", ""));
        openForm("Add department");
    }

    @FXML
    void edit() {
        fillForm(table.getSelectionModel().getSelectedItem());
        openForm("Edit department");
    }

    @FXML
    void save() {
        String name = nameField.getText();
        String description = descriptionField.getText();
        submit(() -> editedId == 0
                ? context.departments().add(name, description)
                : context.departments().update(editedId, name, description));
    }

    @FXML
    void delete() {
        Department department = table.getSelectionModel().getSelectedItem();
        if (navigator.confirm("Delete department " + department.name() + "?")
                && run(() -> context.departments().delete(department.id()))) {
            closeForm();
            refresh();
        }
    }

    @Override
    protected void refresh() {
        table.getItems().setAll(context.departments().findAll());
    }

    private void fillForm(Department department) {
        editedId = department.id();
        nameField.setText(department.name());
        descriptionField.setText(department.description());
    }
}
