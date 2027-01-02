package com.sportx.backend.service;

import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Case-normalized registry used to select fixture algorithms without a central switch statement. */
@Component
@Slf4j
public class FixtureFormatStrategyRegistry {
    private final Map<String, FixtureFormatStrategy> strategies = new ConcurrentHashMap<>();

    public void register(FixtureFormatStrategy strategy) {
        String key = normalize(strategy.format());
        if (strategies.putIfAbsent(key, strategy) != null) {
            throw new IllegalStateException("Fixture strategy already registered for format: " + key);
        }
    }

    public List<PlannedFixture> buildSchedule(String format, List<TeamEntity> teams) {
        String key = normalize(format);
        FixtureFormatStrategy strategy = strategies.get(key);
        if (strategy == null) {
            log.warn("Fixture generation rejected because no strategy is registered");
            throw new BadRequestException("Unsupported tournament format: " + key);
        }
        log.trace("Resolved fixture generation strategy for format={}", key);
        return strategy.buildSchedule(teams);
    }

    private String normalize(String format) {
        if (format == null || format.isBlank()) {
            throw new BadRequestException("Tournament format is required");
        }
        return format.trim().toUpperCase(Locale.ROOT);
    }
}
