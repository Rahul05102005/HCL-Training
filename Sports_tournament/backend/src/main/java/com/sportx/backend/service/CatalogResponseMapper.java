package com.sportx.backend.service;

import com.sportx.backend.dto.sport.SportResponseDto;
import com.sportx.backend.dto.sport.VenueResponseDto;
import com.sportx.backend.entity.SportEntity;
import com.sportx.backend.entity.VenueEntity;
import org.springframework.stereotype.Component;

/** Maps sport and venue catalog entities into response DTOs. */
@Component
public class CatalogResponseMapper {

    public SportResponseDto toSportResponse(SportEntity sport) {
        return SportResponseDto.builder()
                .id(sport.getId())
                .name(sport.getName())
                .category(sport.getCategory())
                .minSquadSize(sport.getMinSquadSize())
                .maxSquadSize(sport.getMaxSquadSize())
                .matchDurationMinutes(sport.getMatchDurationMinutes())
                .rulesConfig(sport.getRulesConfig())
                .build();
    }

    public VenueResponseDto toVenueResponse(VenueEntity venue) {
        return VenueResponseDto.builder()
                .id(venue.getId())
                .name(venue.getName())
                .location(venue.getLocation())
                .capacity(venue.getCapacity())
                .status(venue.getStatus())
                .facilities(venue.getFacilities())
                .build();
    }
}
