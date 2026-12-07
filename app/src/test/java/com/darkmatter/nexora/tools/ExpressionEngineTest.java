package com.darkmatter.nexora.tools;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

public class ExpressionEngineTest {
    @Test
    public void evaluatesArithmetic() {
        assertEquals(14.0, ExpressionEngine.evaluate("(10 + 4) * 1"), 0.000001);
    }

    @Test
    public void rejectsDivisionByZero() {
        try {
            ExpressionEngine.evaluate("10 / 0");
            fail("Expected division by zero to fail");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }
}
