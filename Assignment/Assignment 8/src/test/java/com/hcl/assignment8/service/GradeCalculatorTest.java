package com.hcl.assignment8.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hcl.assignment8.domain.GradeResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GradeCalculatorTest {
    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator();
    }

    @Test
    @DisplayName("Marks at the pass threshold produce a passing result")
    void calculatesPassingResultAtThreshold() {
        assertEquals(new GradeResult(50, "C", true), calculator.calculate(50));
    }

    @Test
    @DisplayName("Marks below the pass threshold produce a failing result")
    void calculatesFailingResultBelowThreshold() {
        assertEquals(new GradeResult(49, "F", false), calculator.calculate(49));
    }

    @ParameterizedTest(name = "{0} marks produce grade {1} and passed={2}")
    @CsvSource({"0, F, false", "49, F, false", "50, C, true", "74, C, true", "75, B, true", "100, A, true"})
    @DisplayName("Grade boundaries return the expected grade and pass status")
    void calculatesBoundaryGrades(int marks, String grade, boolean passed) {
        assertEquals(new GradeResult(marks, grade, passed), calculator.calculate(marks));
    }

    @Test
    @DisplayName("Negative marks are rejected")
    void rejectsNegativeMarks() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(-1));
    }

    @Test
    @DisplayName("Marks greater than one hundred are rejected")
    void rejectsMarksAboveOneHundred() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(101));
    }
}
