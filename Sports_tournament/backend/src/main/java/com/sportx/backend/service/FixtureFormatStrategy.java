package com.sportx.backend.service;

import com.sportx.backend.entity.TeamEntity;
import java.util.List;

/** Pairing algorithm for one tournament fixture format. */
public interface FixtureFormatStrategy {
    String format();
    List<PlannedFixture> buildSchedule(List<TeamEntity> teams);
}
