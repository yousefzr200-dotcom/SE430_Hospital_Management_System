package com.se430.hms.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.se430.hms.model.BloodType;
import com.se430.hms.service.AppointmentService;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

@DisplayName("Utilities")
class UtilitiesTest {

    @RepeatedTest(value = 3, name = "hash {currentRepetition} of {totalRepetitions} uses a new salt")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void hashesTheSamePasswordDifferently() {
        String first = PasswordHasher.hash("Secure@123");
        String second = PasswordHasher.hash("Secure@123");

        assertNotEquals(first, second);
        assertTrue(PasswordHasher.matches("Secure@123", first));
        assertFalse(PasswordHasher.matches("Secure@124", first));
    }

    static Stream<Arguments> moneyValues() {
        return Stream.of(
                Arguments.of("12", 1200L, "12.00"),
                Arguments.of("0.05", 5L, "0.05"),
                Arguments.of("2.345", 235L, "2.35"));
    }

    @ParameterizedTest(name = "{0} is stored as {1} cents")
    @MethodSource("moneyValues")
    void convertsMoneyToCentsAndBack(String text, long cents, String formatted) {
        BigDecimal amount = Money.of(text);
        assertEquals(cents, Money.toCents(amount));
        assertEquals(amount, Money.fromCents(cents));
        assertEquals(formatted, Money.format(amount));
    }

    @TestFactory
    Stream<DynamicTest> offersOneSlotEveryHalfHour() {
        List<LocalTime> slots = AppointmentService.dailySlots();
        assertEquals(16, slots.size());
        return slots.stream().map(slot ->
                dynamicTest("slot " + slot, () -> assertEquals(0, slot.getMinute() % 30)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void refusesMissingNumbers(String text) {
        ValidationException error = assertThrows(ValidationException.class,
                () -> NumberParser.integer("Duration", text));
        assertEquals("Duration is required", error.getMessage());
    }

    @ParameterizedTest
    @EnumSource(value = BloodType.class, mode = EnumSource.Mode.EXCLUDE, names = "UNKNOWN")
    void showsBloodTypesWithTheirSign(BloodType bloodType) {
        assertTrue(bloodType.toString().matches("(A|B|AB|O)[+-]"));
    }

    @Test
    void trimsOptionalText() {
        assertEquals("Irbid", Validator.optionalText("Address", "  Irbid ", 100));
    }
}
