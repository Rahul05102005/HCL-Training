package com.sportx.backend.dto.match;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinalizeMatchRequest {

    @NotNull(message = "Home score is required")
    @PositiveOrZero(message = "Home score cannot be negative")
    private Integer homeScore;

    @NotNull(message = "Away score is required")
    @PositiveOrZero(message = "Away score cannot be negative")
    private Integer awayScore;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}
