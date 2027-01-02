package com.sportx.backend;

import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.service.FixtureFormatStrategy;
import com.sportx.backend.service.FixtureFormatStrategyRegistry;
import com.sportx.backend.service.PlannedFixture;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FixtureFormatStrategyRegistryTest {
    @Test
    void allowsRegistrationAndNormalizesFormatName() {
        FixtureFormatStrategyRegistry registry = new FixtureFormatStrategyRegistry();
        FixtureFormatStrategy strategy = strategy("CUP", List.of());
        registry.register(strategy);
        assertEquals(List.of(), registry.buildSchedule(" cup ", List.of()));
    }

    @Test
    void rejectsDuplicateAndUnsupportedFormatsClearly() {
        FixtureFormatStrategyRegistry registry = new FixtureFormatStrategyRegistry();
        registry.register(strategy("CUP", List.of()));
        assertThrows(IllegalStateException.class, () -> registry.register(strategy("cup", List.of())));
        assertThrows(BadRequestException.class, () -> registry.buildSchedule("UNKNOWN", List.of()));
    }

    private FixtureFormatStrategy strategy(String format, List<PlannedFixture> planned) {
        return new FixtureFormatStrategy() {
            @Override public String format() { return format; }
            @Override public List<PlannedFixture> buildSchedule(List<TeamEntity> teams) { return planned; }
        };
    }
}
