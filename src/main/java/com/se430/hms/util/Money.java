package com.se430.hms.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Money is always handled as a {@link BigDecimal} with two decimal places. */
public final class Money {

    public static final int SCALE = 2;
    public static final BigDecimal ZERO = of(BigDecimal.ZERO);

    private Money() {
    }

    public static BigDecimal of(String value) {
        return of(new BigDecimal(value));
    }

    public static BigDecimal of(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal fromCents(long cents) {
        return BigDecimal.valueOf(cents, SCALE);
    }

    public static long toCents(BigDecimal value) {
        return of(value).unscaledValue().longValueExact();
    }

    public static String format(BigDecimal value) {
        return of(value).toPlainString();
    }
}
