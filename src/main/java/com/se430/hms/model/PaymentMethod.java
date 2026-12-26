package com.se430.hms.model;

public enum PaymentMethod {
    CASH("Cash"),
    CARD("Card"),
    INSURANCE("Insurance");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
