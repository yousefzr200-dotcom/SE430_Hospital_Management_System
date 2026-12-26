package com.se430.hms.database;

import com.se430.hms.util.Money;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * SQLite has no date, enum or decimal types. This class is the single place that decides how they are
 * stored: ISO-8601 text for dates, the constant name for enums and integer cents for money.
 */
public final class SqlTypes {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private SqlTypes() {
    }

    static Object toSql(Object value) {
        return switch (value) {
            case null -> null;
            case BigDecimal money -> Money.toCents(money);
            case LocalDateTime dateTime -> DATE_TIME.format(dateTime);
            case LocalDate date -> date.toString();
            case Enum<?> constant -> constant.name();
            default -> value;
        };
    }

    public static BigDecimal money(ResultSet row, String column) throws SQLException {
        return Money.fromCents(row.getLong(column));
    }

    public static LocalDate date(ResultSet row, String column) throws SQLException {
        return LocalDate.parse(row.getString(column));
    }

    public static LocalDateTime dateTime(ResultSet row, String column) throws SQLException {
        String text = row.getString(column);
        return text == null ? null : LocalDateTime.parse(text, DATE_TIME);
    }

    public static <E extends Enum<E>> E constant(ResultSet row, String column, Class<E> type)
            throws SQLException {
        return Enum.valueOf(type, row.getString(column));
    }
}
