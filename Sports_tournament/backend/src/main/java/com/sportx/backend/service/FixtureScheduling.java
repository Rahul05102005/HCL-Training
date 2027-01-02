package com.sportx.backend.service;

import com.sportx.backend.dto.match.FixtureCreateRequest;
import com.sportx.backend.dto.match.FixtureResponseDto;

/** Application contract for creating and validating scheduled fixtures. */
public interface FixtureScheduling {
    FixtureResponseDto createFixture(FixtureCreateRequest request);
}
