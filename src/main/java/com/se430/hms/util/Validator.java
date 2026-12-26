package com.se430.hms.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Pattern;

/** Reusable input checks. Each method returns the cleaned value or throws a {@link ValidationException}. */
public final class Validator {

    public static final int NAME_MIN = 3;
    public static final int NAME_MAX = 50;
    public static final int EMAIL_MAX = 100;
    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 20;
    public static final int KEYWORD_MIN = 2;
    public static final int KEYWORD_MAX = 50;
    public static final int AGE_MAX = 120;

    private static final Pattern PERSON_NAME = Pattern.compile("[\\p{L} .'-]+");
    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern NATIONAL_ID = Pattern.compile("\\d{10}");
    private static final Pattern PHONE = Pattern.compile("07\\d{8}");
    private static final Pattern STRONG_PASSWORD =
            Pattern.compile("(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*");

    private Validator() {
    }

    public static <T> T required(String field, T value) {
        if (value == null) {
            throw new ValidationException(field + " is required");
        }
        return value;
    }

    public static String requiredText(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required");
        }
        return value.strip();
    }

    public static String text(String field, String value, int min, int max) {
        String text = requiredText(field, value);
        if (text.length() < min || text.length() > max) {
            throw new ValidationException(
                    "%s must be between %d and %d characters".formatted(field, min, max));
        }
        return text;
    }

    /** Accepts a missing value and stores it as an empty string. */
    public static String optionalText(String field, String value, int max) {
        if (value == null) {
            return "";
        }
        String text = value.strip();
        if (text.length() > max) {
            throw new ValidationException("%s must be at most %d characters".formatted(field, max));
        }
        return text;
    }

    public static String personName(String value) {
        String name = text("Full name", value, NAME_MIN, NAME_MAX);
        if (!PERSON_NAME.matcher(name).matches()) {
            throw new ValidationException(
                    "Full name may contain only letters, spaces, dots, apostrophes and hyphens");
        }
        return name;
    }

    public static String email(String value) {
        String email = requiredText("Email", value);
        if (email.length() > EMAIL_MAX) {
            throw new ValidationException("Email must be at most %d characters".formatted(EMAIL_MAX));
        }
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException("Email format is invalid");
        }
        return email.toLowerCase(Locale.ROOT);
    }

    /** Passwords are never trimmed: spaces are part of the secret. */
    public static String password(String value) {
        requiredText("Password", value);
        if (value.length() < PASSWORD_MIN || value.length() > PASSWORD_MAX) {
            throw new ValidationException(
                    "Password must be between %d and %d characters".formatted(PASSWORD_MIN, PASSWORD_MAX));
        }
        if (!STRONG_PASSWORD.matcher(value).matches()) {
            throw new ValidationException(
                    "Password must contain an uppercase letter, a lowercase letter, a digit and a symbol");
        }
        return value;
    }

    public static String nationalId(String value) {
        String nationalId = requiredText("National ID", value);
        if (!NATIONAL_ID.matcher(nationalId).matches()) {
            throw new ValidationException("National ID must be exactly 10 digits");
        }
        return nationalId;
    }

    public static String phone(String value) {
        String phone = requiredText("Phone number", value);
        if (!PHONE.matcher(phone).matches()) {
            throw new ValidationException("Phone number must be 10 digits starting with 07");
        }
        return phone;
    }

    public static LocalDate dateOfBirth(LocalDate value, LocalDate today) {
        required("Date of birth", value);
        if (value.isAfter(today)) {
            throw new ValidationException("Date of birth cannot be in the future");
        }
        if (value.isBefore(today.minusYears(AGE_MAX))) {
            throw new ValidationException("Patient age cannot exceed %d years".formatted(AGE_MAX));
        }
        return value;
    }

    public static String keyword(String value) {
        return text("Search keyword", value, KEYWORD_MIN, KEYWORD_MAX);
    }

    public static int range(String field, int value, int min, int max) {
        if (value < min || value > max) {
            throw new ValidationException("%s must be between %d and %d".formatted(field, min, max));
        }
        return value;
    }

    public static BigDecimal amount(String field, BigDecimal value, BigDecimal min, BigDecimal max) {
        required(field, value);
        if (value.stripTrailingZeros().scale() > Money.SCALE) {
            throw new ValidationException(field + " must have at most 2 decimal places");
        }
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new ValidationException("%s must be between %s and %s"
                    .formatted(field, Money.format(min), Money.format(max)));
        }
        return Money.of(value);
    }
}
