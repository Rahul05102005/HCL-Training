package com.sportx.backend.dto.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload to add a player to a team roster")
public class PlayerCreateRequest {

    @Schema(description = "Full name of the student athlete", example = "Ramesh Kannan")
    @NotBlank(message = "Player full name is required")
    @Size(max = 120, message = "Player full name must not exceed 120 characters")
    private String fullName;

    @Schema(description = "Jersey number within the team (1 to 99)", example = "10")
    @Min(value = 1, message = "Jersey number must be between 1 and 99")
    @Max(value = 99, message = "Jersey number must be between 1 and 99")
    private Integer jerseyNumber;

    @Schema(description = "Playing position or role", example = "Midfielder")
    @Size(max = 50, message = "Position must not exceed 50 characters")
    private String position;

    @Schema(description = "College student roll number", example = "22CS301")
    @Size(max = 50, message = "Student roll number must not exceed 50 characters")
    private String studentRollNo;

    @Schema(description = "Student contact email", example = "ramesh.k@college.edu")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 100, message = "Contact email must not exceed 100 characters")
    private String contactEmail;

    @Schema(description = "Whether the player is designated team captain", example = "false")
    private Boolean isCaptain;
}
