package com.sportx.backend.dto.tournament;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Fields to update on a tournament. Omitted fields keep their current values.")
public class TournamentPatchRequest {

    @Size(min = 1, max = 150, message = "Tournament name must be between 1 and 150 characters")
    private String name;

    @Positive(message = "Sport ID must be positive")
    private Long sportId;

    @Size(min = 1, max = 30, message = "Format must be between 1 and 30 characters")
    private String format;

    @FutureOrPresent(message = "Tournament start date cannot be in the past")
    private LocalDate startDate;

    @FutureOrPresent(message = "Tournament end date cannot be in the past")
    private LocalDate endDate;

    @Min(value = 2, message = "At least two teams are required")
    @Max(value = 256, message = "Minimum team count must not exceed 256")
    private Integer minTeams;

    @Min(value = 2, message = "At least two teams are required")
    @Max(value = 256, message = "Maximum team count must not exceed 256")
    private Integer maxTeams;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @JsonIgnore
    @AssertTrue(message = "At least one tournament field must be provided")
    public boolean isUpdateRequested() {
        return name != null || sportId != null || format != null || startDate != null
                || endDate != null || minTeams != null || maxTeams != null || description != null;
    }
}
