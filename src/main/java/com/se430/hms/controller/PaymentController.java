package com.se430.hms.controller;

import com.se430.hms.model.Invoice;
import com.se430.hms.model.InvoiceStatus;
import com.se430.hms.model.Payment;
import com.se430.hms.model.PaymentMethod;
import com.se430.hms.util.NumberParser;
import com.se430.hms.util.Validator;
import com.se430.hms.view.Choices;
import com.se430.hms.view.Formats;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class PaymentController extends FormController {

    @FXML private TableView<Payment> table;
    @FXML private ComboBox<Invoice> filterBox;
    @FXML private ComboBox<Invoice> invoiceBox;
    @FXML private TextField amountField;
    @FXML private ComboBox<PaymentMethod> methodBox;

    public PaymentController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "Payment", 80, Payment::id);
        Tables.addColumn(table, "Date and time", 160, payment -> Formats.dateTime(payment.paidAt()));
        Tables.addColumn(table, "Invoice", 80, Payment::invoiceId);
        Tables.addColumn(table, "Patient", 180, Payment::patientName);
        Tables.addColumn(table, "Method", 110, Payment::method);
        Tables.addColumn(table, "Amount", 120, payment -> Formats.money(payment.amount()));
        Choices.setLabels(filterBox, invoice -> "#%d  %s".formatted(invoice.id(), invoice.patientName()));
        filterBox.valueProperty().addListener((property, oldInvoice, invoice) -> showPaymentsOf(invoice));
        Choices.setLabels(invoiceBox, Formats::invoice);
        methodBox.getItems().setAll(PaymentMethod.values());
        closeForm();
        refresh();
    }

    @FXML
    void add() {
        List<Invoice> openInvoices = context.invoices().findAll().stream()
                .filter(invoice -> invoice.status() != InvoiceStatus.PAID)
                .toList();
        Choices.setItems(invoiceBox, openInvoices);
        invoiceBox.setValue(null);
        amountField.clear();
        methodBox.setValue(null);
        openForm("Record payment");
    }

    @FXML
    void save() {
        submit(() -> context.payments().record(
                Validator.required("Invoice", invoiceBox.getValue()).id(),
                NumberParser.decimal("Payment amount", amountField.getText()),
                methodBox.getValue()));
    }

    private void showPaymentsOf(Invoice invoice) {
        if (invoice != null) {
            table.getItems().setAll(context.payments().findByInvoice(invoice.id()));
        }
    }

    @FXML
    void showAll() {
        refresh();
    }

    @Override
    protected void refresh() {
        Choices.setItems(filterBox, context.invoices().findAll());
        filterBox.setValue(null);
        table.getItems().setAll(context.payments().findAll());
    }
}
