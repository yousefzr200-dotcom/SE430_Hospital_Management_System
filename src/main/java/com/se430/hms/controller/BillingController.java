package com.se430.hms.controller;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.Invoice;
import com.se430.hms.util.Money;
import com.se430.hms.util.NumberParser;
import com.se430.hms.util.Validator;
import com.se430.hms.view.Choices;
import com.se430.hms.view.Formats;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class BillingController extends FormController {

    @FXML private TableView<Invoice> table;
    @FXML private ComboBox<Appointment> appointmentBox;
    @FXML private TextField chargesField;
    @FXML private TextField discountField;

    public BillingController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "No.", 45, Invoice::id);
        Tables.addColumn(table, "Issued", 95, Invoice::issuedOn);
        Tables.addColumn(table, "Patient", 135, Invoice::patientName);
        Tables.addColumn(table, "Fee", 70, invoice -> Money.format(invoice.consultationFee()));
        Tables.addColumn(table, "Charges", 75, invoice -> Money.format(invoice.additionalCharges()));
        Tables.addColumn(table, "Discount", 75, invoice -> invoice.discountPercent() + "%");
        Tables.addColumn(table, "Total", 75, invoice -> Money.format(invoice.total()));
        Tables.addColumn(table, "Balance", 75, invoice -> Money.format(invoice.balance()));
        Tables.addStatusColumn(table, 115, Invoice::status);
        Choices.setLabels(appointmentBox, Formats::appointment);
        closeForm();
        refresh();
    }

    @FXML
    void add() {
        Choices.setItems(appointmentBox, context.appointments().findCompletedWithoutInvoice());
        appointmentBox.setValue(null);
        chargesField.setText("0");
        discountField.setText("0");
        openForm("Generate invoice");
    }

    @FXML
    void save() {
        submit(() -> context.invoices().generate(
                Validator.required("Appointment", appointmentBox.getValue()).id(),
                NumberParser.decimal("Additional charges", chargesField.getText()),
                NumberParser.integer("Discount percent", discountField.getText())));
    }

    @Override
    protected void refresh() {
        table.getItems().setAll(context.invoices().findAll());
    }
}
