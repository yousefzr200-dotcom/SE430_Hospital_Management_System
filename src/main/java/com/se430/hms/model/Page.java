package com.se430.hms.model;

import com.se430.hms.util.ValidationException;
import java.util.List;
import java.util.function.IntFunction;

/** One page of a longer list. Page numbers start at 1 and an empty list still has one empty page. */
public record Page<T>(List<T> items, int number, int totalPages, long totalItems) {

    public static final int SIZE = 10;

    /** @param loader loads the rows that start at the given offset */
    public static <T> Page<T> load(int number, long totalItems, IntFunction<List<T>> loader) {
        int totalPages = (int) Math.max(1, Math.ceilDiv(totalItems, (long) SIZE));
        if (number < 1 || number > totalPages) {
            throw new ValidationException("Page number must be between 1 and " + totalPages);
        }
        return new Page<>(loader.apply((number - 1) * SIZE), number, totalPages, totalItems);
    }
}
