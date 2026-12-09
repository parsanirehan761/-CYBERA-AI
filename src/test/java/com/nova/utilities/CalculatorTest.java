package com.nova.utilities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculatorTest {

    @Test
    void evaluatesBasicAndPrecedenceExpressions() {
        assertEquals(11250.0, Calculator.evaluate("250 * 45"), 1e-9);
        assertEquals(14.0, Calculator.evaluate("2 + 3 * 4"), 1e-9);
        assertEquals(20.0, Calculator.evaluate("(2 + 3) * 4"), 1e-9);
        assertEquals(12.0, Calculator.evaluate("sqrt(144)"), 1e-9);
        assertEquals(8.0, Calculator.evaluate("2 ^ 3"), 1e-9);
        assertEquals(1.0, Calculator.evaluate("10 % 3"), 1e-9);
        assertEquals(12.5, Calculator.percentage(250, 5), 1e-9);
    }

    @Test
    void formatsNumbersCleanly() {
        assertEquals("11250", Calculator.formatResult(11250.0));
        assertEquals("2.5", Calculator.formatResult(2.5));
        assertEquals("0", Calculator.formatResult(-0.0));
    }

    @Test
    void rejectsDivisionByZeroAndInvalidExpressions() {
        assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("10 / 0"));
        assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("10 % 0"));
        assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("sqrt(-9)"));
        assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("(2 + 3"));
        assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("   "));
        assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("abc + 1"));
    }
}
