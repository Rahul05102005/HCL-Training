package com.sportx.backend.dto.tournament;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TournamentCreateRequest {

    @NotBlank(message = "Tournament name is required")
    @Size(max = 150, message = "Tournament name must not exceed 150 characters")
    private String name;

    @NotNull(message = "Sport ID is required")
    @Positive(message = "Sport ID must be positive")
    private Long sportId;

    @NotBlank(message = "Format is required (ROUND_ROBIN, KNOCKOUT, HYBRID)")
    @Size(max = 30, message = "Format must not exceed 30 characters")
    private String format;

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Tournament start date cannot be in the past")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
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
}
