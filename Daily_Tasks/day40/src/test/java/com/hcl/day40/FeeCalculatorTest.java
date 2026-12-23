package com.hcl.day40;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FeeCalculator - JUnit 5 examples")
class FeeCalculatorTest {
    private static int createdCalculators;
    private FeeCalculator calculator;

    @BeforeAll
    static void startSuite() {
        createdCalculators = 0;
    }

    @BeforeEach
    void arrangeCalculator() {
        calculator = new FeeCalculator();
        createdCalculators++;
    }

    @AfterEach
    void releaseCalculator() {
        calculator = null;
    }

    @AfterAll
    static void finishSuite() {
        // The counter demonstrates suite-level cleanup without external state.
        Assertions.assertTrue(createdCalculators > 0);
    }

    @Test
    @DisplayName("calculates the normal registration fee")
    void calculatesNormalFee() {
        // Arrange
        int participants = 5;

        // Act
        int fee = calculator.calculateFee(participants, false);

        // Assert
        assertEquals(1_000, fee);
    }

    @Test
    @DisplayName("returns zero for an empty registration")
    void acceptsZeroParticipants() {
        assertEquals(0, calculator.calculateFee(0, false));
        assertTrue(calculator.calculateFee(0, true) == 0);
    }

    @Test
    @DisplayName("supports the maximum participant boundary")
    void acceptsMaximumParticipants() {
        assertEquals(10_500, calculator.calculateFee(FeeCalculator.MAX_PARTICIPANTS, false));
        assertFalse(calculator.calculateFee(FeeCalculator.MAX_PARTICIPANTS, false) < 0);
    }

    @Test
    @DisplayName("rejects negative participants")
    void rejectsNegativeParticipants() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateFee(-1, false));
    }

    @Test
    @DisplayName("rejects participants above the supported maximum")
    void rejectsTooManyParticipants() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateFee(FeeCalculator.MAX_PARTICIPANTS + 1, true));
    }

    @Test
    @DisplayName("checks related fee results together")
    void checksFeeInvariants() {
        assertAll(
                () -> assertEquals(600, calculator.calculateFee(1, false)),
                () -> assertEquals(540, calculator.calculateFee(1, true)),
                () -> assertTrue(calculator.calculateFee(10, true) < calculator.calculateFee(10, false)),
                () -> assertFalse(calculator.calculateFee(10, false) <= 0)
        );
    }

    @ParameterizedTest(name = "{0} participants, earlyBird={1} => {2}")
    @CsvSource({
            "1, false, 600",
            "1, true, 540",
            "5, false, 1000",
            "5, true, 900",
            "10, false, 1500",
            "10, true, 1350",
            "50, false, 5500",
            "100, true, 9450"
    })
    @DisplayName("calculates meaningful participant and booking combinations")
    void calculatesCsvCombinations(int participants, boolean earlyBird, int expected) {
        assertEquals(expected, calculator.calculateFee(participants, earlyBird));
    }

    @ParameterizedTest(name = "invalid participants={0}")
    @MethodSource("invalidParticipantCounts")
    @DisplayName("rejects every invalid participant boundary")
    void rejectsInvalidCounts(int participants) {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateFee(participants));
    }

    static Stream<Integer> invalidParticipantCounts() {
        return Stream.of(-100, -1, FeeCalculator.MAX_PARTICIPANTS + 1, 1_000);
    }
}
