package com.sportx.backend.service;

import com.sportx.backend.entity.TeamEntity;

/** A team pairing produced by a fixture format strategy. */
public record PlannedFixture(TeamEntity homeTeam, TeamEntity awayTeam, String roundName) {
}
