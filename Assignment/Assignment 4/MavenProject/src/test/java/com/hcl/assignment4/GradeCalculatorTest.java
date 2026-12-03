package com.hcl.assignment4;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradeCalculatorTest {
    @Test
    void calculatesAverageWithoutTruncatingTheDecimalPart() {
        int[] marks = {80, 90, 75};

        assertEquals(245.0 / 3, GradeCalculator.calculateAverage(marks), 0.001);
    }

    @Test
    void rejectsAnEmptyListOfMarks() {
        assertThrows(IllegalArgumentException.class,
                () -> GradeCalculator.calculateAverage(new int[0]));
    }

    @Test
    void rejectsNullMarks() {
        assertThrows(IllegalArgumentException.class,
                () -> GradeCalculator.calculateAverage(null));
    }
}
