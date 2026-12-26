package com.se430.hms.util;

import java.math.BigDecimal;

/** Converts text typed by the user into numbers. */
public final class NumberParser {

    private NumberParser() {
    }

    public static BigDecimal decimal(String field, String text) {
        try {
            return new BigDecimal(Validator.requiredText(field, text));
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number");
        }
    }

    public static int integer(String field, String text) {
        try {
            return Integer.parseInt(Validator.requiredText(field, text));
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number");
        }
    }
}
